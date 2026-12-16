package com.example.network

import com.example.network.AndroidWifiScanner.RawWifiScanEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WifiScannerTest {

    @Test
    fun `computeSignalBars maps dBm thresholds accurately`() {
        assertEquals(4, AndroidWifiScanner.computeSignalBars(-45))
        assertEquals(3, AndroidWifiScanner.computeSignalBars(-60))
        assertEquals(2, AndroidWifiScanner.computeSignalBars(-75))
        assertEquals(1, AndroidWifiScanner.computeSignalBars(-88))
    }

    @Test
    fun `normalizeRawEntries filters hidden SSIDs, deduplicates, identifies connected, and sorts`() {
        val raw = listOf(
            RawWifiScanEntry("\"CafeNet\"", "aa:bb:cc:11:22:33", -70, "[ESS]"),
            RawWifiScanEntry("\"NewVision\"", "aa:bb:cc:11:22:44", -72, "[WPA2-PSK-CCMP][ESS]"),
            RawWifiScanEntry("\"NewVision\"", "aa:bb:cc:11:22:45", -54, "[WPA2-PSK-CCMP][ESS]"),
            RawWifiScanEntry("<unknown ssid>", "aa:bb:cc:11:22:99", -40, "[ESS]"),
            RawWifiScanEntry("", "aa:bb:cc:11:22:88", -42, "[ESS]"),
            RawWifiScanEntry("\"Sky Net\"", "aa:bb:cc:11:22:55", -65, "[ESS]"),
        )

        val normalized = AndroidWifiScanner.normalizeRawEntries(raw, connectedSsid = "CafeNet")

        assertEquals(3, normalized.size)
        // Connected network comes first even though NewVision has stronger RSSI
        assertEquals("CafeNet", normalized[0].ssid)
        assertTrue(normalized[0].isConnected)
        assertFalse(normalized[0].isSecured)

        // Deduplicated NewVision keeps the stronger RSSI (-54 dBm) and secured flag
        assertEquals("NewVision", normalized[1].ssid)
        assertEquals(-54, normalized[1].levelDbm)
        assertEquals(4, normalized[1].signalBars)
        assertTrue(normalized[1].isSecured)

        assertEquals("Sky Net", normalized[2].ssid)
        assertFalse(normalized[2].isConnected)
        assertFalse(normalized[2].isSecured)
    }
}
