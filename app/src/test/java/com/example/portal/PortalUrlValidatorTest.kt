package com.example.portal

import com.example.data.AppError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PortalUrlValidatorTest {

    @Test
    fun `valid http ip address passes without modification`() {
        val result = PortalUrlValidator.validate("http://192.168.1.1")
        assertTrue(result is PortalValidationResult.Valid)
        assertEquals("http://192.168.1.1", (result as PortalValidationResult.Valid).url)
    }

    @Test
    fun `valid https portal url with path and query passes`() {
        val input = "https://hotspot.example.net:8443/login?dst=http://example.com"
        val result = PortalUrlValidator.validate(input)
        assertTrue(result is PortalValidationResult.Valid)
        assertEquals(input, (result as PortalValidationResult.Valid).url)
    }

    @Test
    fun `empty url returns EmptyPortalAddress`() {
        val result = PortalUrlValidator.validate("   ")
        assertEquals(PortalValidationResult.Invalid(AppError.EmptyPortalAddress), result)
    }

    @Test
    fun `bare ip without scheme fails validation without silent modification`() {
        val result = PortalUrlValidator.validate("192.168.1.1")
        assertEquals(PortalValidationResult.Invalid(AppError.InvalidPortalAddress), result)
        assertEquals("http://192.168.1.1", PortalUrlValidator.suggestHttpPrefixIfBareHost("192.168.1.1"))
    }

    @Test
    fun `unsupported scheme like ftp or javascript fails validation`() {
        assertEquals(
            PortalValidationResult.Invalid(AppError.InvalidPortalAddress),
            PortalUrlValidator.validate("ftp://192.168.1.1"),
        )
        assertEquals(
            PortalValidationResult.Invalid(AppError.InvalidPortalAddress),
            PortalUrlValidator.validate("javascript:alert(1)"),
        )
    }

    @Test
    fun `out of range ipv4 octets fail validation`() {
        assertEquals(
            PortalValidationResult.Invalid(AppError.InvalidPortalAddress),
            PortalUrlValidator.validate("http://192.168.999.1"),
        )
        assertNull(PortalUrlValidator.suggestHttpPrefixIfBareHost("192.168.999.1"))
    }

    @Test
    fun `url with internal spaces fails validation`() {
        assertEquals(
            PortalValidationResult.Invalid(AppError.InvalidPortalAddress),
            PortalUrlValidator.validate("http://192.168.1.1/login page"),
        )
    }
}
