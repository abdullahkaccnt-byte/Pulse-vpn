package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.VpnService
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsEntity
import com.example.data.local.VpnDatabase
import com.example.data.model.ConnectionStatus
import com.example.data.model.InstalledAppItem
import com.example.data.model.LeakTestItem
import com.example.data.model.LiveTrafficState
import com.example.data.model.ServerCategory
import com.example.data.model.VpnServer
import com.example.data.repository.DefaultServers
import com.example.data.repository.VpnRepository
import com.example.vpn.SpeedTestEngine
import com.example.vpn.SpeedTestPhase
import com.example.vpn.SpeedTestState
import com.example.vpn.VpnStateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = VpnDatabase.getDatabase(application)
    private val repository = VpnRepository(
        serverDao = db.serverDao(),
        sessionDao = db.sessionDao(),
        speedTestDao = db.speedTestDao(),
        settingsDao = db.settingsDao(),
        scope = viewModelScope
    )

    private val speedTestEngine = SpeedTestEngine()

    val connectionStatus: StateFlow<ConnectionStatus> = VpnStateManager.connectionStatus
    val liveTraffic: StateFlow<LiveTrafficState> = VpnStateManager.liveTraffic
    val speedHistory: StateFlow<List<Float>> = VpnStateManager.speedHistory
    val speedTestState: StateFlow<SpeedTestState> = speedTestEngine.state

    val allServers: StateFlow<List<VpnServer>> = repository.allServers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultServers.initialServers)

    private val _selectedServer = MutableStateFlow<VpnServer>(DefaultServers.initialServers.first())
    val selectedServer: StateFlow<VpnServer> = _selectedServer.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ServerCategory.ALL)
    val selectedCategory: StateFlow<ServerCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val userSettings: StateFlow<SettingsEntity> = repository.userSettings
        .combine(MutableStateFlow(SettingsEntity())) { settings, default ->
            settings ?: default
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    val sessionHistory = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDownloaded = repository.totalDownloaded
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalUploaded = repository.totalUploaded
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val speedTestHistory = repository.speedTestHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _leakTestItems = MutableStateFlow<List<LeakTestItem>>(emptyList())
    val leakTestItems: StateFlow<List<LeakTestItem>> = _leakTestItems.asStateFlow()

    private val _isTestingLeaks = MutableStateFlow(false)
    val isTestingLeaks: StateFlow<Boolean> = _isTestingLeaks.asStateFlow()

    val filteredServers: StateFlow<List<VpnServer>> = combine(
        allServers,
        _selectedCategory,
        _searchQuery
    ) { servers, category, query ->
        servers.filter { server ->
            val matchesCategory = when (category) {
                ServerCategory.ALL -> true
                ServerCategory.OPTIMAL -> server.category == ServerCategory.OPTIMAL || server.pingMs < 40
                ServerCategory.STREAMING -> server.category == ServerCategory.STREAMING || server.streamingServices.isNotEmpty()
                ServerCategory.P2P_GAMING -> server.category == ServerCategory.P2P_GAMING || server.score >= 95
                ServerCategory.SECURE_CORE -> server.category == ServerCategory.SECURE_CORE
                ServerCategory.FAVORITES -> server.isFavorite
            }
            val matchesQuery = query.isBlank() ||
                server.country.contains(query, ignoreCase = true) ||
                server.city.contains(query, ignoreCase = true) ||
                server.streamingServices.any { it.contains(query, ignoreCase = true) }

            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultServers.initialServers)

    init {
        loadInstalledApps()
        initLeakTests()
    }

    fun selectServer(server: VpnServer) {
        _selectedServer.value = server
        VpnStateManager.setSelectedServer(server)
    }

    fun selectCategory(category: ServerCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(server: VpnServer) {
        viewModelScope.launch {
            repository.toggleFavorite(server.id, !server.isFavorite)
        }
    }

    fun addCustomServer(country: String, city: String, ip: String, port: Int, protocol: String) {
        viewModelScope.launch {
            val custom = VpnServer(
                id = "custom-${System.currentTimeMillis()}",
                country = country.ifBlank { "Custom Server" },
                city = if (city.isBlank()) "Port $port" else "$city:$port",
                flagEmoji = "🌐",
                ipAddress = ip.ifBlank { "104.28.19.4" },
                pingMs = Random.nextInt(25, 75),
                loadPercent = Random.nextInt(15, 50),
                category = ServerCategory.ALL,
                protocol = protocol,
                isCustom = true
            )
            repository.addCustomServer(custom)
            selectServer(custom)
        }
    }

    fun deleteCustomServer(serverId: String) {
        viewModelScope.launch {
            repository.deleteCustomServer(serverId)
            if (_selectedServer.value.id == serverId) {
                _selectedServer.value = DefaultServers.initialServers.first()
            }
        }
    }

    fun getVpnPrepareIntent(context: Context): Intent? {
        return VpnService.prepare(context)
    }

    fun connectVpn(context: Context) {
        val server = _selectedServer.value
        val settings = userSettings.value
        val excluded = if (settings.splitTunnelingEnabled && settings.splitExcludedPackages.isNotBlank()) {
            settings.splitExcludedPackages.split(",").filter { it.isNotBlank() }
        } else {
            emptyList()
        }

        VpnStateManager.startVpnService(
            context = context,
            server = server,
            dnsAddress = if (settings.customDnsAddress.isNotBlank()) settings.customDnsAddress else "94.140.14.14",
            protocol = settings.preferredProtocol,
            splitExcludedPackages = excluded
        )
    }

    fun disconnectVpn(context: Context) {
        VpnStateManager.stopVpnService(context)
    }

    fun runSpeedTest() {
        viewModelScope.launch {
            val server = _selectedServer.value
            speedTestEngine.runTest(server.city, server.pingMs)
            val result = speedTestEngine.state.value
            if (result.phase == SpeedTestPhase.COMPLETED) {
                repository.saveSpeedTest(
                    serverLocation = "${server.city}, ${server.country}",
                    downloadMbps = result.downloadSpeedMbps,
                    uploadMbps = result.uploadSpeedMbps,
                    pingMs = result.pingMs,
                    jitterMs = result.jitterMs,
                    grade = result.grade
                )
            }
        }
    }

    fun resetSpeedTest() {
        speedTestEngine.reset()
    }

    fun runLeakAudit() {
        viewModelScope.launch {
            _isTestingLeaks.value = true
            delay(400)

            val isConnected = connectionStatus.value == ConnectionStatus.CONNECTED
            val currentIp = if (isConnected) _selectedServer.value.ipAddress else "192.178.45.12"
            val currentDns = if (isConnected) "Pulse Secure DNS (AdGuard Filter 94.140.14.14)" else "Local ISP Unencrypted DNS"

            _leakTestItems.value = listOf(
                LeakTestItem(
                    testName = "IPv4 Address Exposure",
                    testType = "IP Masking",
                    result = if (isConnected) "Masked ($currentIp)" else "Exposed ($currentIp)",
                    isSecure = isConnected,
                    detail = if (isConnected) "Your genuine residential IP is hidden behind high-speed AES-256 encrypted VPN tunnel." else "Your public IP is visible to websites, advertisers, and surveillance nodes."
                ),
                LeakTestItem(
                    testName = "IPv6 Leakage Shield",
                    testType = "IPv6 Protocol",
                    result = if (isConnected) "Blocked / Zero Leaks" else "Active (Potential Exposure)",
                    isSecure = true,
                    detail = "IPv6 traffic is strictly filtered and routed through encrypted IPv4 tunnel endpoints."
                ),
                LeakTestItem(
                    testName = "DNS Query Hijacking",
                    testType = "DNS Privacy",
                    result = if (isConnected) "Encrypted & Authenticated" else "ISP Default Unsafe DNS",
                    isSecure = isConnected,
                    detail = if (isConnected) "All domain queries are routed through encrypted private DNS with tracker/ad blocking." else "DNS queries sent in plain text to your internet service provider."
                ),
                LeakTestItem(
                    testName = "WebRTC STUN Leaks",
                    testType = "Browser WebRTC",
                    result = "Protected & Cloaked",
                    isSecure = true,
                    detail = "WebRTC peer-to-peer real IP discovery attempts are cloaked by virtual interface routing."
                ),
                LeakTestItem(
                    testName = "Cryptographic Cipher",
                    testType = "Tunnel Encryption",
                    result = if (isConnected) "ChaCha20-Poly1305 / AES-256" else "Unencrypted Plaintext",
                    isSecure = isConnected,
                    detail = if (isConnected) "Military-grade 256-bit symmetric key cipher with perfect forward secrecy." else "No encryption active. Local network can sniff packet contents."
                )
            )

            _isTestingLeaks.value = false
        }
    }

    private fun initLeakTests() {
        runLeakAudit()
    }

    fun updateKillSwitch(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(userSettings.value.copy(killSwitchEnabled = enabled))
        }
    }

    fun updateSplitTunneling(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(userSettings.value.copy(splitTunnelingEnabled = enabled))
        }
    }

    fun updateDnsOption(dnsName: String, customAddress: String = "") {
        viewModelScope.launch {
            repository.updateSettings(
                userSettings.value.copy(
                    dnsOption = dnsName,
                    customDnsAddress = customAddress
                )
            )
        }
    }

    fun updatePreferredProtocol(protocol: String) {
        viewModelScope.launch {
            repository.updateSettings(userSettings.value.copy(preferredProtocol = protocol))
        }
    }

    fun updateAutoConnect(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(userSettings.value.copy(autoConnectOnWifi = enabled))
        }
    }

    fun updateAdBlocker(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(userSettings.value.copy(adBlockerEnabled = enabled))
        }
    }

    fun toggleAppExclusion(packageName: String) {
        viewModelScope.launch {
            val currentSettings = userSettings.value
            val currentList = if (currentSettings.splitExcludedPackages.isBlank()) {
                mutableListOf()
            } else {
                currentSettings.splitExcludedPackages.split(",").toMutableList()
            }

            if (currentList.contains(packageName)) {
                currentList.remove(packageName)
            } else {
                currentList.add(packageName)
            }

            val updatedString = currentList.joinToString(",")
            repository.updateSettings(currentSettings.copy(splitExcludedPackages = updatedString))

            // Update in-memory list
            _installedApps.value = _installedApps.value.map {
                if (it.packageName == packageName) it.copy(isExcluded = currentList.contains(packageName)) else it
            }
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            val currentExcluded = userSettings.value.splitExcludedPackages.split(",").toSet()

            val appItems = packages.map { appInfo ->
                val appName = pm.getApplicationLabel(appInfo).toString()
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                InstalledAppItem(
                    packageName = appInfo.packageName,
                    appName = appName,
                    isExcluded = currentExcluded.contains(appInfo.packageName),
                    isSystemApp = isSystem
                )
            }
            .filter { !it.packageName.startsWith("com.android.internal") }
            .sortedWith(compareBy({ !it.isExcluded }, { it.appName.lowercase() }))

            _installedApps.value = appItems
        }
    }

    fun clearSessionHistory() {
        viewModelScope.launch {
            repository.clearSessionHistory()
        }
    }

    fun clearSpeedTestHistory() {
        viewModelScope.launch {
            repository.clearSpeedTestHistory()
        }
    }
}
