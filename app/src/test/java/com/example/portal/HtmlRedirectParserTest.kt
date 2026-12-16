package com.example.portal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HtmlRedirectParserTest {

    @Test
    fun `extracts url from mikrotik meta refresh html`() {
        val html = """
            <html>
            <head>
            <meta http-equiv="refresh" content="0; url=http://10.5.50.1/login?dst=http://connectivitycheck.gstatic.com/generate_204">
            </head>
            </html>
        """.trimIndent()
        assertEquals(
            "http://10.5.50.1/login?dst=http://connectivitycheck.gstatic.com/generate_204",
            HtmlRedirectParser.extractRedirectUrl(html),
        )
    }

    @Test
    fun `extracts url from form action redirect`() {
        val html = """<form name="redirect" action="https://portal.local/login" method="post"></form>"""
        assertEquals("https://portal.local/login", HtmlRedirectParser.extractRedirectUrl(html))
    }

    @Test
    fun `returns null when no valid redirect url exists`() {
        val html = "<html><body><h1>Welcome</h1></body></html>"
        assertNull(HtmlRedirectParser.extractRedirectUrl(html))
    }
}
