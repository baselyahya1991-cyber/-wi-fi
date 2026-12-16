package com.example.portal

import com.example.data.AppError
import java.net.URI

sealed class PortalValidationResult {
    data class Valid(val url: String) : PortalValidationResult()
    data class Invalid(val error: AppError) : PortalValidationResult()
}

/**
 * Validates user-supplied portal URLs without silently modifying them.
 * Accepts only explicit http:// and https:// URLs with valid IPv4, IPv6, or hostname.
 */
object PortalUrlValidator {

    private val ipv4Regex = Regex(
        """^((25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)\.){3}(25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)$""",
    )

    private val hostnameRegex = Regex(
        """^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$""",
    )

    fun validate(rawInput: String): PortalValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return PortalValidationResult.Invalid(AppError.EmptyPortalAddress)
        }
        if (trimmed.any { it.isWhitespace() }) {
            return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }

        val schemeLower = trimmed.substringBefore("://", missingDelimiterValue = "").lowercase()
        if (schemeLower != "http" && schemeLower != "https") {
            return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }

        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }

        val host = uri.host ?: return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        if (host.isBlank()) {
            return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }

        val port = uri.port
        if (port != -1 && port !in 1..65535) {
            return PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }

        val isIpv6 = host.startsWith("[") && host.endsWith("]") && host.contains(":")
        val isIpv4 = ipv4Regex.matches(host)
        val looksNumericDot = host.all { it.isDigit() || it == '.' }

        val isValidHost = when {
            isIpv6 -> true
            looksNumericDot -> isIpv4
            else -> hostnameRegex.matches(host)
        }

        return if (isValidHost) {
            PortalValidationResult.Valid(trimmed)
        } else {
            PortalValidationResult.Invalid(AppError.InvalidPortalAddress)
        }
    }

    /**
     * Suggests an explicit http:// prefix for bare IP/host inputs so the UI can show
     * an optional chip without ever silently altering the user's input.
     */
    fun suggestHttpPrefixIfBareHost(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.contains("://") || trimmed.any { it.isWhitespace() }) {
            return null
        }
        val candidate = "http://$trimmed"
        return if (validate(candidate) is PortalValidationResult.Valid) candidate else null
    }
}
