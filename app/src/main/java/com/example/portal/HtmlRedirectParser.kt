package com.example.portal

/**
 * Extracts redirect target URLs from common MikroTik / captive portal HTML redirect responses
 * without executing any scripts.
 */
object HtmlRedirectParser {

    private val metaRefreshRegex = Regex(
        """<meta[^>]*http-equiv\s*=\s*["']?refresh["']?[^>]*content\s*=\s*["'][^"']*url\s*=\s*([^"'>\s;]+)""",
        setOf(RegexOption.IGNORE_CASE),
    )

    private val formActionRegex = Regex(
        """<form[^>]*action\s*=\s*["'](https?://[^"']+)["']""",
        setOf(RegexOption.IGNORE_CASE),
    )

    private val locationAssignRegex = Regex(
        """(?:window\.)?location(?:\.href)?\s*=\s*["'](https?://[^"']+)["']""",
        setOf(RegexOption.IGNORE_CASE),
    )

    fun extractRedirectUrl(html: String): String? {
        if (html.isBlank()) return null
        val candidates = listOfNotNull(
            metaRefreshRegex.find(html)?.groupValues?.getOrNull(1),
            formActionRegex.find(html)?.groupValues?.getOrNull(1),
            locationAssignRegex.find(html)?.groupValues?.getOrNull(1),
        )
        return candidates.firstOrNull { candidate ->
            PortalUrlValidator.validate(candidate) is PortalValidationResult.Valid
        }
    }
}
