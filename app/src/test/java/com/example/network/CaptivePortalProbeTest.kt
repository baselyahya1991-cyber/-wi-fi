package com.example.network

import com.example.data.AppError
import com.example.data.DetectionSource
import com.example.data.PortalDetectionResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class CaptivePortalProbeTest {

    private val probe = DefaultCaptivePortalProbe()

    @Test
    fun `returns AlreadyOnline when probe receives HTTP 204`() = runTest {
        val result = probe.probeRedirect { url ->
            FakeHttpURLConnection(url, code = 204)
        }
        assertEquals(PortalDetectionResult.AlreadyOnline, result)
    }

    @Test
    fun `returns PortalFound when probe receives HTTP 302 Location`() = runTest {
        val portalUrl = "http://172.16.0.1/login"
        val result = probe.probeRedirect { url ->
            FakeHttpURLConnection(
                url = url,
                code = 302,
                headers = mapOf("Location" to portalUrl),
            )
        }
        assertTrue(result is PortalDetectionResult.PortalFound)
        val found = result as PortalDetectionResult.PortalFound
        assertEquals(portalUrl, found.url)
        assertEquals(DetectionSource.HTTP_REDIRECT_PROBE, found.source)
    }

    @Test
    fun `returns PortalFound when probe receives HTTP 200 with meta refresh`() = runTest {
        val html = """<meta http-equiv="refresh" content="0; url=http://192.168.88.1/login">"""
        val result = probe.probeRedirect { url ->
            FakeHttpURLConnection(url = url, code = 200, body = html)
        }
        assertTrue(result is PortalDetectionResult.PortalFound)
        assertEquals("http://192.168.88.1/login", (result as PortalDetectionResult.PortalFound).url)
    }

    @Test
    fun `returns NotDetected when network request throws IOException`() = runTest {
        val result = probe.probeRedirect { url ->
            FakeHttpURLConnection(url = url, throwOnConnect = true)
        }
        assertEquals(
            PortalDetectionResult.NotDetected(AppError.CaptivePortalNotDetected),
            result,
        )
    }

    private class FakeHttpURLConnection(
        url: URL,
        private val code: Int = 200,
        private val headers: Map<String, String> = emptyMap(),
        private val body: String = "",
        private val throwOnConnect: Boolean = false,
    ) : HttpURLConnection(url) {
        override fun connect() {
            if (throwOnConnect) throw IOException("Simulated timeout")
        }

        override fun disconnect() {}
        override fun usingProxy(): Boolean = false

        override fun getResponseCode(): Int {
            if (throwOnConnect) throw IOException("Simulated timeout")
            return code
        }

        override fun getHeaderField(name: String?): String? = headers[name]

        override fun getInputStream(): InputStream = ByteArrayInputStream(body.toByteArray())

        override fun getErrorStream(): InputStream? = null
    }
}
