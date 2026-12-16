package com.example.network

import com.example.data.AppError
import com.example.data.DetectionSource
import com.example.data.PortalDetectionResult
import com.example.portal.HtmlRedirectParser
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Abstraction for executing a captive-portal probe over an active Wi-Fi network.
 * Separated from Android ConnectivityManager so detection logic can be thoroughly unit tested.
 */
interface CaptivePortalProbe {
    suspend fun probeAdvertisedApi(apiUrl: String, connectionOpener: (URL) -> HttpURLConnection): String?
    suspend fun probeRedirect(connectionOpener: (URL) -> HttpURLConnection): PortalDetectionResult
}

class DefaultCaptivePortalProbe : CaptivePortalProbe {

    companion object {
        // Standard Android connectivity check endpoint that hotspots intercept with 302/200 redirects
        const val CONNECTIVITY_CHECK_URL = "http://connectivitycheck.gstatic.com/generate_204"
        private const val CONNECT_TIMEOUT_MS = 4500
        private const val READ_TIMEOUT_MS = 4500
        private const val MAX_BODY_CHARS = 8192
    }

    override suspend fun probeAdvertisedApi(
        apiUrl: String,
        connectionOpener: (URL) -> HttpURLConnection,
    ): String? = withContext(Dispatchers.IO) {
        if (PortalUrlValidator.validate(apiUrl) !is PortalValidationResult.Valid) {
            return@withContext null
        }
        var connection: HttpURLConnection? = null
        try {
            connection = connectionOpener(URL(apiUrl)).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/captive+json, text/html")
            }
            val code = connection.responseCode
            val contentType = connection.contentType.orEmpty().lowercase()
            if (code in 200..299 && contentType.contains("json")) {
                val body = readLimitedBody(connection)
                val json = JSONObject(body)
                val userPortalUrl = json.optString("user-portal-url", "")
                if (PortalUrlValidator.validate(userPortalUrl) is PortalValidationResult.Valid) {
                    return@withContext userPortalUrl
                }
            }
            // Fallback: if the advertised URL itself is an HTML page or redirect target
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = connection.getHeaderField("Location").orEmpty()
                if (PortalUrlValidator.validate(location) is PortalValidationResult.Valid) {
                    return@withContext location
                }
            }
            apiUrl
        } catch (_: Exception) {
            apiUrl
        } finally {
            connection?.disconnect()
        }
    }

    override suspend fun probeRedirect(
        connectionOpener: (URL) -> HttpURLConnection,
    ): PortalDetectionResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val probeUrl = URL(CONNECTIVITY_CHECK_URL)
            connection = connectionOpener(probeUrl).apply {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
            }

            val statusCode = connection.responseCode
            when {
                statusCode == HttpURLConnection.HTTP_NO_CONTENT -> {
                    PortalDetectionResult.AlreadyOnline
                }
                statusCode in listOf(301, 302, 303, 307, 308) -> {
                    val rawLocation = connection.getHeaderField("Location")?.trim().orEmpty()
                    val resolved = resolveAgainstBase(probeUrl, rawLocation)
                    if (resolved != null && PortalUrlValidator.validate(resolved) is PortalValidationResult.Valid) {
                        PortalDetectionResult.PortalFound(
                            url = resolved,
                            source = DetectionSource.HTTP_REDIRECT_PROBE,
                        )
                    } else {
                        PortalDetectionResult.NotDetected(AppError.CaptivePortalNotDetected)
                    }
                }
                statusCode in 200..299 -> {
                    val body = readLimitedBody(connection)
                    val extractedUrl = HtmlRedirectParser.extractRedirectUrl(body)
                    if (extractedUrl != null) {
                        PortalDetectionResult.PortalFound(
                            url = extractedUrl,
                            source = DetectionSource.HTTP_REDIRECT_PROBE,
                        )
                    } else {
                        PortalDetectionResult.NotDetected(AppError.CaptivePortalNotDetected)
                    }
                }
                else -> PortalDetectionResult.NotDetected(AppError.CaptivePortalNotDetected)
            }
        } catch (_: Exception) {
            PortalDetectionResult.NotDetected(AppError.CaptivePortalNotDetected)
        } finally {
            connection?.disconnect()
        }
    }

    private fun resolveAgainstBase(base: URL, location: String): String? {
        if (location.isBlank()) return null
        return try {
            URL(base, location).toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun readLimitedBody(connection: HttpURLConnection): String {
        val stream = connection.errorStream ?: connection.inputStream ?: return ""
        return BufferedReader(InputStreamReader(stream)).use { reader ->
            val buffer = CharArray(MAX_BODY_CHARS)
            val count = reader.read(buffer, 0, MAX_BODY_CHARS)
            if (count > 0) String(buffer, 0, count) else ""
        }
    }
}
