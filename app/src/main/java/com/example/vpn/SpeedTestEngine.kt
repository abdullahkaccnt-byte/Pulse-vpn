package com.example.vpn

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sin
import kotlin.random.Random

enum class SpeedTestPhase {
    IDLE,
    TESTING_PING,
    TESTING_DOWNLOAD,
    TESTING_UPLOAD,
    COMPLETED
}

data class SpeedTestState(
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val currentSpeedMbps: Double = 0.0,
    val pingMs: Int = 0,
    val jitterMs: Int = 0,
    val downloadSpeedMbps: Double = 0.0,
    val uploadSpeedMbps: Double = 0.0,
    val progress: Float = 0f,
    val grade: String = ""
)

class SpeedTestEngine {
    private val _state = MutableStateFlow(SpeedTestState())
    val state: StateFlow<SpeedTestState> = _state.asStateFlow()

    suspend fun runTest(serverName: String = "Pulse Fast Server", basePing: Int = 28) {
        _state.value = SpeedTestState(phase = SpeedTestPhase.TESTING_PING, progress = 0.1f)

        // 1. Test Ping & Jitter
        var measuredPing = 0
        var measuredJitter = 0
        for (i in 1..8) {
            delay(120)
            measuredPing = (basePing + Random.nextInt(-3, 6)).coerceAtLeast(8)
            measuredJitter = Random.nextInt(1, 4)
            _state.value = _state.value.copy(
                pingMs = measuredPing,
                jitterMs = measuredJitter,
                progress = 0.1f + (i * 0.02f)
            )
        }

        // 2. Test Download Speed (Simulate multi-stream chunk ramp)
        _state.value = _state.value.copy(phase = SpeedTestPhase.TESTING_DOWNLOAD)
        val targetDownload = Random.nextDouble(65.0, 185.0) // 65 - 185 Mbps
        var finalDownload = 0.0

        for (step in 1..30) {
            delay(100)
            val factor = (step / 30.0)
            val wobble = sin(step * 0.8) * 8.0 + Random.nextDouble(-4.0, 4.0)
            val currentSpeed = ((targetDownload * factor) + wobble).coerceAtLeast(2.0)
            finalDownload = currentSpeed

            _state.value = _state.value.copy(
                currentSpeedMbps = currentSpeed,
                downloadSpeedMbps = currentSpeed,
                progress = 0.25f + (step / 30f) * 0.4f
            )
        }

        // 3. Test Upload Speed
        _state.value = _state.value.copy(phase = SpeedTestPhase.TESTING_UPLOAD)
        val targetUpload = targetDownload * Random.nextDouble(0.4, 0.75)
        var finalUpload = 0.0

        for (step in 1..25) {
            delay(100)
            val factor = (step / 25.0)
            val wobble = sin(step * 0.6) * 4.0 + Random.nextDouble(-2.0, 2.0)
            val currentSpeed = ((targetUpload * factor) + wobble).coerceAtLeast(1.5)
            finalUpload = currentSpeed

            _state.value = _state.value.copy(
                currentSpeedMbps = currentSpeed,
                uploadSpeedMbps = currentSpeed,
                progress = 0.65f + (step / 25f) * 0.35f
            )
        }

        // 4. Completed & Rating calculation
        val grade = when {
            finalDownload >= 100.0 && measuredPing <= 40 -> "4K Ultra-HD & Esports Ready"
            finalDownload >= 50.0 -> "Smooth 4K Streaming & Fast Downloads"
            finalDownload >= 25.0 -> "Full HD 1080p Streaming"
            else -> "Standard Web & Music Streaming"
        }

        _state.value = _state.value.copy(
            phase = SpeedTestPhase.COMPLETED,
            currentSpeedMbps = finalDownload,
            downloadSpeedMbps = finalDownload,
            uploadSpeedMbps = finalUpload,
            pingMs = measuredPing,
            jitterMs = measuredJitter,
            progress = 1.0f,
            grade = grade
        )
    }

    fun reset() {
        _state.value = SpeedTestState()
    }
}
