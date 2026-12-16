package com.example.network

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class ScannedWifiNetwork(
    val ssid: String,
    val bssid: String,
    val levelDbm: Int,
    val signalBars: Int,
    val isConnected: Boolean,
    val isSecured: Boolean,
)

sealed class WifiScanOutcome {
    data object Idle : WifiScanOutcome()
    data object Scanning : WifiScanOutcome()
    data class Success(
        val networks: List<ScannedWifiNetwork>,
        val isThrottledOrCached: Boolean = false,
    ) : WifiScanOutcome()
    data object PermissionRequired : WifiScanOutcome()
    data object LocationServicesDisabled : WifiScanOutcome()
    data object WifiDisabled : WifiScanOutcome()
    data object ScanFailed : WifiScanOutcome()
}

interface WifiScanner {
    fun hasScanPermission(): Boolean
    suspend fun refreshNetworks(connectedSsid: String?): WifiScanOutcome
}

/**
 * Refreshes nearby Wi-Fi networks using official Android WifiManager APIs while
 * strictly preserving the current Wi-Fi connection, saved portal URL, and session.
 */
class AndroidWifiScanner(
    context: Context,
) : WifiScanner {

    private val appContext = context.applicationContext
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    override fun hasScanPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted) return true

        // Android 8.1 and below could read scan results with coarse location
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            return ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return false
    }

    override suspend fun refreshNetworks(connectedSsid: String?): WifiScanOutcome {
        val manager = wifiManager ?: return WifiScanOutcome.ScanFailed

        if (!manager.isWifiEnabled) {
            return WifiScanOutcome.WifiDisabled
        }

        if (!hasScanPermission()) {
            return WifiScanOutcome.PermissionRequired
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !isLocationEnabled()) {
            return WifiScanOutcome.LocationServicesDisabled
        }

        return try {
            val scanUpdated = awaitWifiScanBroadcast(manager)
            @Suppress("DEPRECATION")
            val rawResults = manager.scanResults.orEmpty()
            val mapped = normalizeScanResults(rawResults, connectedSsid)
            WifiScanOutcome.Success(
                networks = mapped,
                isThrottledOrCached = !scanUpdated,
            )
        } catch (_: SecurityException) {
            WifiScanOutcome.PermissionRequired
        } catch (_: Exception) {
            WifiScanOutcome.ScanFailed
        }
    }

    private suspend fun awaitWifiScanBroadcast(manager: WifiManager): Boolean {
        val result = withTimeoutOrNull(5000L) {
            suspendCancellableCoroutine { cont ->
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                            val updated = intent.getBooleanExtra(
                                WifiManager.EXTRA_RESULTS_UPDATED,
                                false,
                            )
                            try {
                                appContext.unregisterReceiver(this)
                            } catch (_: Exception) {
                            }
                            if (cont.isActive) {
                                cont.resume(updated)
                            }
                        }
                    }
                }

                val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    appContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    @Suppress("UnspecifiedRegisterReceiverFlag")
                    appContext.registerReceiver(receiver, filter)
                }

                cont.invokeOnCancellation {
                    try {
                        appContext.unregisterReceiver(receiver)
                    } catch (_: Exception) {
                    }
                }

                @Suppress("DEPRECATION")
                val started = manager.startScan()
                if (!started) {
                    try {
                        appContext.unregisterReceiver(receiver)
                    } catch (_: Exception) {
                    }
                    if (cont.isActive) {
                        cont.resume(false)
                    }
                }
            }
        }
        return result == true
    }

    private fun isLocationEnabled(): Boolean {
        val lm = locationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }
    }

    data class RawWifiScanEntry(
        val rawSsid: String?,
        val bssid: String?,
        val levelDbm: Int,
        val capabilities: String,
    )

    companion object {
        fun normalizeScanResults(
            results: List<ScanResult>,
            connectedSsid: String?,
        ): List<ScannedWifiNetwork> {
            val entries = results.map { sr ->
                val rawSsid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    @Suppress("DEPRECATION")
                    sr.wifiSsid?.toString() ?: sr.SSID
                } else {
                    @Suppress("DEPRECATION")
                    sr.SSID
                }
                RawWifiScanEntry(
                    rawSsid = rawSsid,
                    bssid = sr.BSSID,
                    levelDbm = sr.level,
                    capabilities = sr.capabilities.orEmpty(),
                )
            }
            return normalizeRawEntries(entries, connectedSsid)
        }

        fun normalizeRawEntries(
            entries: List<RawWifiScanEntry>,
            connectedSsid: String?,
        ): List<ScannedWifiNetwork> {
            return entries
                .mapNotNull { entry ->
                    val ssid = AndroidNetworkMonitor.cleanSsid(entry.rawSsid)
                        ?: return@mapNotNull null
                    val bars = computeSignalBars(entry.levelDbm)
                    val caps = entry.capabilities
                    val isSecured = caps.contains("WEP", ignoreCase = true) ||
                        caps.contains("PSK", ignoreCase = true) ||
                        caps.contains("EAP", ignoreCase = true) ||
                        caps.contains("SAE", ignoreCase = true)
                    ScannedWifiNetwork(
                        ssid = ssid,
                        bssid = entry.bssid.orEmpty(),
                        levelDbm = entry.levelDbm,
                        signalBars = bars,
                        isConnected = !connectedSsid.isNullOrBlank() &&
                            ssid.equals(connectedSsid, ignoreCase = true),
                        isSecured = isSecured,
                    )
                }
                .groupBy { it.ssid.lowercase() }
                .values
                .map { group -> group.maxByOrNull { it.levelDbm }!! }
                .sortedWith(
                    compareByDescending<ScannedWifiNetwork> { it.isConnected }
                        .thenByDescending { it.levelDbm },
                )
        }

        fun computeSignalBars(levelDbm: Int): Int = when {
            levelDbm >= -55 -> 4
            levelDbm >= -67 -> 3
            levelDbm >= -78 -> 2
            else -> 1
        }
    }
}
