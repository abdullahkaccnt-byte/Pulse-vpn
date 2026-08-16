package com.example.vpn

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.example.data.model.ConnectionStatus
import com.example.data.model.LiveTrafficState
import com.example.data.model.VpnServer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object VpnStateManager {
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _currentServer = MutableStateFlow<VpnServer?>(null)
    val currentServer: StateFlow<VpnServer?> = _currentServer.asStateFlow()

    private val _liveTraffic = MutableStateFlow(LiveTrafficState())
    val liveTraffic: StateFlow<LiveTrafficState> = _liveTraffic.asStateFlow()

    private val _speedHistory = MutableStateFlow<List<Float>>(listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f))
    val speedHistory: StateFlow<List<Float>> = _speedHistory.asStateFlow()

    fun updateStatus(status: ConnectionStatus) {
        _connectionStatus.value = status
        if (status == ConnectionStatus.DISCONNECTED) {
            _liveTraffic.update {
                it.copy(
                    downloadSpeedBps = 0L,
                    uploadSpeedBps = 0L,
                    connectionDurationSeconds = 0L
                )
            }
            _speedHistory.value = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        }
    }

    fun setSelectedServer(server: VpnServer) {
        _currentServer.value = server
    }

    fun updateTraffic(
        downloadBps: Long,
        uploadBps: Long,
        totalDown: Long,
        totalUp: Long,
        durationSec: Long,
        maskedIp: String,
        threatsBlocked: Int
    ) {
        _liveTraffic.update {
            it.copy(
                downloadSpeedBps = downloadBps,
                uploadSpeedBps = uploadBps,
                totalDownloadedBytes = totalDown,
                totalUploadedBytes = totalUp,
                connectionDurationSeconds = durationSec,
                maskedIp = maskedIp,
                threatsBlockedCount = threatsBlocked
            )
        }

        // Add speed point to sparkline history (in MB/s)
        val currentSpeedMbps = (downloadBps * 8f) / (1024f * 1024f)
        _speedHistory.update { current ->
            val updated = current.toMutableList()
            if (updated.size >= 15) {
                updated.removeAt(0)
            }
            updated.add(currentSpeedMbps)
            updated
        }
    }

    fun startVpnService(
        context: Context,
        server: VpnServer,
        dnsAddress: String = "94.140.14.14",
        protocol: String = "WireGuard®",
        splitExcludedPackages: List<String> = emptyList()
    ) {
        _currentServer.value = server
        _connectionStatus.value = ConnectionStatus.CONNECTING

        val intent = Intent(context, AppVpnService::class.java).apply {
            action = AppVpnService.ACTION_CONNECT
            putExtra(AppVpnService.EXTRA_SERVER_ID, server.id)
            putExtra(AppVpnService.EXTRA_SERVER_NAME, "${server.city}, ${server.country}")
            putExtra(AppVpnService.EXTRA_FLAG, server.flagEmoji)
            putExtra(AppVpnService.EXTRA_IP, server.ipAddress)
            putExtra(AppVpnService.EXTRA_DNS, dnsAddress)
            putExtra(AppVpnService.EXTRA_PROTOCOL, protocol)
            putStringArrayListExtra(AppVpnService.EXTRA_EXCLUDED_PACKAGES, ArrayList(splitExcludedPackages))
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopVpnService(context: Context) {
        _connectionStatus.value = ConnectionStatus.DISCONNECTING
        val intent = Intent(context, AppVpnService::class.java).apply {
            action = AppVpnService.ACTION_DISCONNECT
        }
        context.startService(intent)
    }
}
