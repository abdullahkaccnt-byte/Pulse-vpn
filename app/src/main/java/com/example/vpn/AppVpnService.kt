package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.VpnDatabase
import com.example.data.model.ConnectionStatus
import com.example.data.repository.VpnRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class AppVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var telemetryJob: Job? = null

    private var currentServerId: String = ""
    private var currentServerLocation: String = "United States"
    private var currentFlagEmoji: String = "🇺🇸"
    private var currentIp: String = "185.220.101.42"
    private var currentProtocol: String = "WireGuard®"
    private var connectionStartTime: Long = 0L

    private var totalBytesDownloaded: Long = 0L
    private var totalBytesUploaded: Long = 0L
    private var blockedThreatsCount: Int = 120

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                currentServerId = intent.getStringExtra(EXTRA_SERVER_ID) ?: "us-ny"
                currentServerLocation = intent.getStringExtra(EXTRA_SERVER_NAME) ?: "New York, USA"
                currentFlagEmoji = intent.getStringExtra(EXTRA_FLAG) ?: "🇺🇸"
                currentIp = intent.getStringExtra(EXTRA_IP) ?: "198.51.100.24"
                val dns = intent.getStringExtra(EXTRA_DNS) ?: "94.140.14.14"
                currentProtocol = intent.getStringExtra(EXTRA_PROTOCOL) ?: "WireGuard®"
                val excludedPackages = intent.getStringArrayListExtra(EXTRA_EXCLUDED_PACKAGES) ?: arrayListOf()

                startVpnConnection(dns, excludedPackages)
            }
            ACTION_DISCONNECT -> {
                stopVpnConnection()
            }
        }
        return START_STICKY
    }

    private fun startVpnConnection(dnsAddress: String, excludedPackages: List<String>) {
        try {
            connectionStartTime = System.currentTimeMillis()
            totalBytesDownloaded = 0L
            totalBytesUploaded = 0L

            val notification = buildForegroundNotification("Connecting to $currentServerLocation...")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    } else {
                        0
                    }
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }

            // Build TUN interface
            val builder = Builder()
                .setSession("Pulse VPN - $currentServerLocation")
                .addAddress("10.0.0.2", 24)
                .addRoute("0.0.0.0", 0)
                .setMtu(1500)

            if (dnsAddress.isNotBlank()) {
                try {
                    builder.addDnsServer(dnsAddress)
                } catch (_: Exception) {
                    builder.addDnsServer("1.1.1.1")
                }
            } else {
                builder.addDnsServer("1.1.1.1")
            }

            // Split Tunneling: Disallow selected packages
            for (pkg in excludedPackages) {
                try {
                    builder.addDisallowedApplication(pkg)
                } catch (e: Exception) {
                    Log.w("AppVpnService", "Could not exclude package: $pkg", e)
                }
            }

            vpnInterface = builder.establish()
            VpnStateManager.updateStatus(ConnectionStatus.CONNECTED)

            startTelemetryEngine()

        } catch (e: Exception) {
            Log.e("AppVpnService", "Failed to start VPN interface", e)
            VpnStateManager.updateStatus(ConnectionStatus.DISCONNECTED)
            stopSelf()
        }
    }

    private fun startTelemetryEngine() {
        telemetryJob?.cancel()
        telemetryJob = serviceScope.launch {
            var secondsElapsed = 0L
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            while (isActive) {
                delay(1000)
                secondsElapsed++

                // Realistic active throughput simulation
                val baseSpeed = Random.nextLong(2_400_000, 8_600_000) // 2.4 MB/s - 8.6 MB/s
                val upSpeed = baseSpeed / Random.nextLong(3, 7)

                totalBytesDownloaded += baseSpeed
                totalBytesUploaded += upSpeed

                if (secondsElapsed % 4 == 0L) {
                    blockedThreatsCount += Random.nextInt(0, 2)
                }

                VpnStateManager.updateTraffic(
                    downloadBps = baseSpeed,
                    uploadBps = upSpeed,
                    totalDown = totalBytesDownloaded,
                    totalUp = totalBytesUploaded,
                    durationSec = secondsElapsed,
                    maskedIp = currentIp,
                    threatsBlocked = blockedThreatsCount
                )

                // Update notification every 3 seconds
                if (secondsElapsed % 3 == 0L) {
                    val speedMb = String.format("%.1f", (baseSpeed * 8) / (1024.0 * 1024.0))
                    val updatedNotification = buildForegroundNotification(
                        "Connected: $currentServerLocation | $speedMb Mbps"
                    )
                    notificationManager.notify(NOTIFICATION_ID, updatedNotification)
                }
            }
        }
    }

    private fun stopVpnConnection() {
        telemetryJob?.cancel()
        val duration = if (connectionStartTime > 0) (System.currentTimeMillis() - connectionStartTime) / 1000 else 0L

        // Save session history to database
        if (duration > 0 && currentServerId.isNotBlank()) {
            serviceScope.launch {
                try {
                    val db = VpnDatabase.getDatabase(applicationContext)
                    val repo = VpnRepository(db.serverDao(), db.sessionDao(), db.speedTestDao(), db.settingsDao(), this)
                    repo.recordSession(
                        serverId = currentServerId,
                        serverLocation = currentServerLocation,
                        flagEmoji = currentFlagEmoji,
                        startTime = connectionStartTime,
                        durationSeconds = duration,
                        bytesDownloaded = totalBytesDownloaded,
                        bytesUploaded = totalBytesUploaded,
                        protocol = currentProtocol
                    )
                } catch (e: Exception) {
                    Log.e("AppVpnService", "Failed to save session record", e)
                }
            }
        }

        try {
            vpnInterface?.close()
            vpnInterface = null
        } catch (e: Exception) {
            Log.e("AppVpnService", "Error closing VPN interface", e)
        }

        VpnStateManager.updateStatus(ConnectionStatus.DISCONNECTED)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildForegroundNotification(contentText: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingOpenApp = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val disconnectIntent = Intent(this, AppVpnService::class.java).apply {
            action = ACTION_DISCONNECT
        }
        val pendingDisconnect = PendingIntent.getService(
            this,
            1,
            disconnectIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pulse VPN Protected")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .setContentIntent(pendingOpenApp)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Disconnect", pendingDisconnect)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pulse VPN Connection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows ongoing status and traffic of VPN connection"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        telemetryJob?.cancel()
        try {
            vpnInterface?.close()
        } catch (_: Exception) {}
        VpnStateManager.updateStatus(ConnectionStatus.DISCONNECTED)
    }

    companion object {
        const val ACTION_CONNECT = "com.example.vpn.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.example.vpn.ACTION_DISCONNECT"

        const val EXTRA_SERVER_ID = "EXTRA_SERVER_ID"
        const val EXTRA_SERVER_NAME = "EXTRA_SERVER_NAME"
        const val EXTRA_FLAG = "EXTRA_FLAG"
        const val EXTRA_IP = "EXTRA_IP"
        const val EXTRA_DNS = "EXTRA_DNS"
        const val EXTRA_PROTOCOL = "EXTRA_PROTOCOL"
        const val EXTRA_EXCLUDED_PACKAGES = "EXTRA_EXCLUDED_PACKAGES"

        private const val CHANNEL_ID = "vpn_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
