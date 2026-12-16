package com.example.network

import android.net.TrafficStats
import android.os.SystemClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale

sealed class SpeedMeasurement {
    data class Active(
        val downloadBitsPerSec: Long,
        val uploadBitsPerSec: Long,
    ) : SpeedMeasurement()

    data object Unavailable : SpeedMeasurement()
}

object SpeedFormatter {
    fun formatBitsPerSecond(bitsPerSec: Long): String {
        val safeBps = bitsPerSec.coerceAtLeast(0L)
        return when {
            safeBps < 1_000L -> "0 Kbps"
            safeBps < 1_000_000L -> "${safeBps / 1_000L} Kbps"
            else -> String.format(Locale.US, "%.2f Mbps", safeBps / 1_000_000.0)
        }
    }

    fun calculateBitsPerSec(deltaBytes: Long, elapsedMs: Long): Long {
        if (deltaBytes <= 0L || elapsedMs <= 0L) return 0L
        return (deltaBytes * 8_000L) / elapsedMs
    }
}

interface SpeedMonitor {
    fun observeThroughput(intervalMs: Long = 1500L): Flow<SpeedMeasurement>
}

/**
 * Measures actual device network throughput using Android TrafficStats rx/tx counters.
 * Runs only while collected by the active UI and never produces simulated speed values.
 */
class TrafficStatsSpeedMonitor : SpeedMonitor {

    override fun observeThroughput(intervalMs: Long): Flow<SpeedMeasurement> = flow {
        val initialRx = TrafficStats.getTotalRxBytes()
        val initialTx = TrafficStats.getTotalTxBytes()
        val unsupported = TrafficStats.UNSUPPORTED.toLong()

        if (initialRx == unsupported || initialTx == unsupported) {
            emit(SpeedMeasurement.Unavailable)
            return@flow
        }

        var prevRx = initialRx
        var prevTx = initialTx
        var prevTime = SystemClock.elapsedRealtime()

        emit(SpeedMeasurement.Active(downloadBitsPerSec = 0L, uploadBitsPerSec = 0L))

        while (true) {
            delay(intervalMs)
            val nowRx = TrafficStats.getTotalRxBytes()
            val nowTx = TrafficStats.getTotalTxBytes()
            val nowTime = SystemClock.elapsedRealtime()

            if (nowRx == unsupported || nowTx == unsupported) {
                emit(SpeedMeasurement.Unavailable)
                return@flow
            }

            val elapsedMs = (nowTime - prevTime).coerceAtLeast(1L)
            val downBps = SpeedFormatter.calculateBitsPerSec(nowRx - prevRx, elapsedMs)
            val upBps = SpeedFormatter.calculateBitsPerSec(nowTx - prevTx, elapsedMs)

            prevRx = nowRx
            prevTx = nowTx
            prevTime = nowTime

            emit(SpeedMeasurement.Active(downloadBitsPerSec = downBps, uploadBitsPerSec = upBps))
        }
    }
}
