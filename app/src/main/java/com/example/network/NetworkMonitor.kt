package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import com.example.data.AppError
import com.example.data.DetectionSource
import com.example.data.PortalDetectionResult
import com.example.data.WifiConnectionState
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.net.HttpURLConnection
import java.net.URL

interface NetworkMonitor {
    fun observeWifiState(): Flow<WifiConnectionState>
    suspend fun detectCaptivePortal(): PortalDetectionResult
    fun bindProcessToWifi(bind: Boolean): Boolean
}

/**
 * Android ConnectivityManager-backed network monitor & captive portal detector.
 * - Uses official NetworkCallback for Wi-Fi transport changes without background polling.
 * - Avoids requesting location permissions; gracefully surfaces when Android hides SSID.
 * - Uses network-bound HTTP probes only when explicitly triggered by the user.
 */
class AndroidNetworkMonitor(
    context: Context,
    private val probe: CaptivePortalProbe = DefaultCaptivePortalProbe(),
) : NetworkMonitor {

    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    override fun observeWifiState(): Flow<WifiConnectionState> = callbackFlow {
        fun emitSnapshot() {
            trySend(readCurrentWifiState())
        }

        emitSnapshot()

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = emitSnapshot()
            override fun onLost(network: Network) = emitSnapshot()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) = emitSnapshot()

            override fun onLinkPropertiesChanged(
                network: Network,
                linkProperties: LinkProperties,
            ) = emitSnapshot()
        }

        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (_: Exception) {
                // Already unregistered
            }
        }
    }

    override suspend fun detectCaptivePortal(): PortalDetectionResult {
        val wifiNetwork = findActiveWifiNetwork() ?: return PortalDetectionResult.WifiDisconnected

        val linkProperties = connectivityManager.getLinkProperties(wifiNetwork)
        val advertisedUrl = extractAdvertisedPortalUrl(linkProperties)

        if (advertisedUrl != null) {
            val resolvedPortal = probe.probeAdvertisedApi(advertisedUrl) { url ->
                openWifiBoundConnection(wifiNetwork, url)
            }
            if (resolvedPortal != null &&
                PortalUrlValidator.validate(resolvedPortal) is PortalValidationResult.Valid
            ) {
                return PortalDetectionResult.PortalFound(
                    url = resolvedPortal,
                    source = DetectionSource.ANDROID_ADVERTISED_API,
                )
            }
        }

        return probe.probeRedirect { url ->
            openWifiBoundConnection(wifiNetwork, url)
        }
    }

    override fun bindProcessToWifi(bind: Boolean): Boolean {
        return try {
            if (!bind) {
                connectivityManager.bindProcessToNetwork(null)
            } else {
                val wifiNetwork = findActiveWifiNetwork() ?: return false
                connectivityManager.bindProcessToNetwork(wifiNetwork)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun openWifiBoundConnection(network: Network, url: URL): HttpURLConnection {
        return network.openConnection(url) as HttpURLConnection
    }

    private fun readCurrentWifiState(): WifiConnectionState {
        val wifiNetwork = findActiveWifiNetwork() ?: return WifiConnectionState.Disconnected
        val caps = connectivityManager.getNetworkCapabilities(wifiNetwork)
            ?: return WifiConnectionState.Disconnected

        if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return WifiConnectionState.Disconnected
        }

        val linkProperties = connectivityManager.getLinkProperties(wifiNetwork)
        val advertisedUrl = extractAdvertisedPortalUrl(linkProperties)
        val rawSsid = extractSsid(caps)
        val isHidden = rawSsid == null
        val hasPortalCap = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
        val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

        return WifiConnectionState.Connected(
            ssid = rawSsid,
            isSsidHidden = isHidden,
            hasCaptivePortalCapability = hasPortalCap,
            isValidated = isValidated,
            advertisedPortalUrl = advertisedUrl,
            networkHandle = wifiNetwork.networkHandle,
        )
    }

    private fun findActiveWifiNetwork(): Network? {
        val active = connectivityManager.activeNetwork
        if (active != null) {
            val activeCaps = connectivityManager.getNetworkCapabilities(active)
            if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                return active
            }
        }

        @Suppress("DEPRECATION")
        val allNetworks = connectivityManager.allNetworks
        return allNetworks.firstOrNull { network ->
            val caps = connectivityManager.getNetworkCapabilities(network)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }

    private fun extractAdvertisedPortalUrl(linkProperties: LinkProperties?): String? {
        if (linkProperties == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return null
        }
        return try {
            val method = LinkProperties::class.java.getMethod("getCaptivePortalApiUrl")
            val apiUrl = method.invoke(linkProperties)?.toString()
            if (!apiUrl.isNullOrBlank() &&
                PortalUrlValidator.validate(apiUrl) is PortalValidationResult.Valid
            ) {
                apiUrl
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractSsid(caps: NetworkCapabilities): String? {
        // API 29+ transportInfo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val info = caps.transportInfo as? WifiInfo
            val cleaned = cleanSsid(info?.ssid)
            if (cleaned != null) return cleaned
        }

        // Legacy fallback when permitted by OS
        return try {
            @Suppress("DEPRECATION")
            val info = wifiManager?.connectionInfo
            cleanSsid(info?.ssid)
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun cleanSsid(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            val unquoted = raw.trim().removeSurrounding("\"")
            if (unquoted.isBlank() || unquoted.equals("<unknown ssid>", ignoreCase = true)) {
                return null
            }
            return unquoted
        }
    }
}
