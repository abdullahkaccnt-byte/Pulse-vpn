package com.example.data.repository

import com.example.data.local.ServerDao
import com.example.data.local.ServerEntity
import com.example.data.local.SessionDao
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.SettingsDao
import com.example.data.local.SettingsEntity
import com.example.data.local.SpeedTestDao
import com.example.data.local.SpeedTestEntity
import com.example.data.model.VpnServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class VpnRepository(
    private val serverDao: ServerDao,
    private val sessionDao: SessionDao,
    private val speedTestDao: SpeedTestDao,
    private val settingsDao: SettingsDao,
    scope: CoroutineScope
) {
    init {
        // Initialize default servers and default settings on first run
        scope.launch(Dispatchers.IO) {
            val existingServers = serverDao.getAllServers().firstOrNull()
            if (existingServers.isNullOrEmpty()) {
                val entities = DefaultServers.initialServers.map { ServerEntity.fromDomain(it) }
                serverDao.insertServers(entities)
            }
            val existingSettings = settingsDao.getSettings().firstOrNull()
            if (existingSettings == null) {
                settingsDao.insertOrUpdateSettings(SettingsEntity())
            }
        }
    }

    val allServers: Flow<List<VpnServer>> = serverDao.getAllServers().map { list ->
        list.map { it.toDomain() }
    }

    val allSessions: Flow<List<SessionHistoryEntity>> = sessionDao.getAllSessions()
    val totalDownloaded: Flow<Long?> = sessionDao.getTotalDownloaded()
    val totalUploaded: Flow<Long?> = sessionDao.getTotalUploaded()

    val speedTestHistory: Flow<List<SpeedTestEntity>> = speedTestDao.getRecentSpeedTests()
    val userSettings: Flow<SettingsEntity?> = settingsDao.getSettings()

    suspend fun toggleFavorite(serverId: String, isFavorite: Boolean) {
        serverDao.updateFavorite(serverId, isFavorite)
    }

    suspend fun addCustomServer(server: VpnServer) {
        serverDao.insertServer(ServerEntity.fromDomain(server.copy(isCustom = true)))
    }

    suspend fun deleteCustomServer(serverId: String) {
        serverDao.deleteCustomServer(serverId)
    }

    suspend fun recordSession(
        serverId: String,
        serverLocation: String,
        flagEmoji: String,
        startTime: Long,
        durationSeconds: Long,
        bytesDownloaded: Long,
        bytesUploaded: Long,
        protocol: String
    ) {
        sessionDao.insertSession(
            SessionHistoryEntity(
                serverId = serverId,
                serverLocation = serverLocation,
                flagEmoji = flagEmoji,
                startTime = startTime,
                durationSeconds = durationSeconds,
                bytesDownloaded = bytesDownloaded,
                bytesUploaded = bytesUploaded,
                protocol = protocol
            )
        )
    }

    suspend fun clearSessionHistory() {
        sessionDao.clearAllSessions()
    }

    suspend fun saveSpeedTest(
        serverLocation: String,
        downloadMbps: Double,
        uploadMbps: Double,
        pingMs: Int,
        jitterMs: Int,
        grade: String
    ) {
        speedTestDao.insertSpeedTest(
            SpeedTestEntity(
                serverLocation = serverLocation,
                downloadSpeedMbps = downloadMbps,
                uploadSpeedMbps = uploadMbps,
                pingMs = pingMs,
                jitterMs = jitterMs,
                grade = grade
            )
        )
    }

    suspend fun clearSpeedTestHistory() {
        speedTestDao.clearHistory()
    }

    suspend fun updateSettings(settings: SettingsEntity) {
        settingsDao.insertOrUpdateSettings(settings)
    }
}
