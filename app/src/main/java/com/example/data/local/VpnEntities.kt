package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ServerCategory
import com.example.data.model.VpnServer

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey val id: String,
    val country: String,
    val city: String,
    val flagEmoji: String,
    val ipAddress: String,
    val pingMs: Int,
    val loadPercent: Int,
    val category: String, // ServerCategory name
    val streamingServices: String, // comma separated
    val isPremium: Boolean,
    val isFavorite: Boolean,
    val protocol: String,
    val score: Int,
    val isCustom: Boolean = false
) {
    fun toDomain(): VpnServer {
        return VpnServer(
            id = id,
            country = country,
            city = city,
            flagEmoji = flagEmoji,
            ipAddress = ipAddress,
            pingMs = pingMs,
            loadPercent = loadPercent,
            category = try {
                ServerCategory.valueOf(category)
            } catch (_: Exception) {
                ServerCategory.ALL
            },
            streamingServices = if (streamingServices.isBlank()) emptyList() else streamingServices.split(","),
            isPremium = isPremium,
            isFavorite = isFavorite,
            protocol = protocol,
            score = score,
            isCustom = isCustom
        )
    }

    companion object {
        fun fromDomain(server: VpnServer): ServerEntity {
            return ServerEntity(
                id = server.id,
                country = server.country,
                city = server.city,
                flagEmoji = server.flagEmoji,
                ipAddress = server.ipAddress,
                pingMs = server.pingMs,
                loadPercent = server.loadPercent,
                category = server.category.name,
                streamingServices = server.streamingServices.joinToString(","),
                isPremium = server.isPremium,
                isFavorite = server.isFavorite,
                protocol = server.protocol,
                score = server.score,
                isCustom = server.isCustom
            )
        }
    }
}

@Entity(tableName = "session_history")
data class SessionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serverId: String,
    val serverLocation: String,
    val flagEmoji: String,
    val startTime: Long,
    val durationSeconds: Long,
    val bytesDownloaded: Long,
    val bytesUploaded: Long,
    val protocol: String
)

@Entity(tableName = "speed_tests")
data class SpeedTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val serverLocation: String,
    val downloadSpeedMbps: Double,
    val uploadSpeedMbps: Double,
    val pingMs: Int,
    val jitterMs: Int,
    val grade: String
)

@Entity(tableName = "user_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val killSwitchEnabled: Boolean = true,
    val splitTunnelingEnabled: Boolean = false,
    val splitExcludedPackages: String = "", // Comma-separated package names
    val dnsOption: String = "ADGUARD",
    val customDnsAddress: String = "",
    val preferredProtocol: String = "WireGuard®",
    val autoConnectOnWifi: Boolean = true,
    val adBlockerEnabled: Boolean = true,
    val darkTheme: Boolean = true
)
