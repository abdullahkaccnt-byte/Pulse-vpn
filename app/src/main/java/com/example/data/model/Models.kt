package com.example.data.model

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING
}

enum class ServerCategory(val displayName: String) {
    ALL("All Locations"),
    OPTIMAL("Fastest & Optimal"),
    STREAMING("Streaming"),
    P2P_GAMING("P2P & Gaming"),
    SECURE_CORE("Secure Multi-Hop"),
    FAVORITES("Favorites")
}

enum class DnsOption(val title: String, val address: String, val description: String) {
    CLOUDFLARE("Cloudflare 1.1.1.1", "1.1.1.1", "Fastest global DNS resolver with privacy focus"),
    GOOGLE("Google Public DNS", "8.8.8.8", "Ultra-reliable global infrastructure"),
    ADGUARD("AdGuard Ad-Shield", "94.140.14.14", "Blocks ads, banners, analytics, and malware"),
    QUAD9("Quad9 Threat Block", "9.9.9.9", "Blocks known malicious domains and phishing"),
    CUSTOM("Custom DNS Server", "", "Configure your private secure DNS server")
}

data class VpnServer(
    val id: String,
    val country: String,
    val city: String,
    val flagEmoji: String,
    val ipAddress: String,
    val pingMs: Int,
    val loadPercent: Int,
    val category: ServerCategory = ServerCategory.OPTIMAL,
    val streamingServices: List<String> = emptyList(),
    val isPremium: Boolean = false,
    val isFavorite: Boolean = false,
    val protocol: String = "WireGuard®",
    val score: Int = 98,
    val isCustom: Boolean = false
)

data class LiveTrafficState(
    val downloadSpeedBps: Long = 0L,
    val uploadSpeedBps: Long = 0L,
    val totalDownloadedBytes: Long = 0L,
    val totalUploadedBytes: Long = 0L,
    val connectionDurationSeconds: Long = 0L,
    val realIp: String = "192.178.45.12",
    val maskedIp: String = "185.220.101.42",
    val encryptionType: String = "AES-256-GCM / ChaCha20",
    val protocol: String = "WireGuard®",
    val threatsBlockedCount: Int = 142
)

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val isExcluded: Boolean = false,
    val isSystemApp: Boolean = false
)

data class LeakTestItem(
    val testName: String,
    val testType: String,
    val result: String,
    val isSecure: Boolean,
    val detail: String
)
