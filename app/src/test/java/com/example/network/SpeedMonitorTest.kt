package com.example.network

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedMonitorTest {

    @Test
    fun `calculateBitsPerSec returns zero for non-positive delta or elapsed time`() {
        assertEquals(0L, SpeedFormatter.calculateBitsPerSec(0L, 1000L))
        assertEquals(0L, SpeedFormatter.calculateBitsPerSec(-200L, 1000L))
        assertEquals(0L, SpeedFormatter.calculateBitsPerSec(5000L, 0L))
        assertEquals(0L, SpeedFormatter.calculateBitsPerSec(5000L, -100L))
    }

    @Test
    fun `calculateBitsPerSec computes exact bits per second from byte delta`() {
        // 125_000 bytes in 1000ms = 1_000_000 bits/sec (1.00 Mbps)
        assertEquals(1_000_000L, SpeedFormatter.calculateBitsPerSec(125_000L, 1000L))
        // 64_000 bytes in 2000ms = 256_000 bits/sec (256 Kbps)
        assertEquals(256_000L, SpeedFormatter.calculateBitsPerSec(64_000L, 2000L))
    }

    @Test
    fun `formatBitsPerSecond formats Kbps and Mbps clearly`() {
        assertEquals("0 Kbps", SpeedFormatter.formatBitsPerSecond(-10L))
        assertEquals("0 Kbps", SpeedFormatter.formatBitsPerSecond(500L))
        assertEquals("256 Kbps", SpeedFormatter.formatBitsPerSecond(256_000L))
        assertEquals("1.00 Mbps", SpeedFormatter.formatBitsPerSecond(1_000_000L))
        assertEquals("12.50 Mbps", SpeedFormatter.formatBitsPerSecond(12_500_000L))
    }
}
