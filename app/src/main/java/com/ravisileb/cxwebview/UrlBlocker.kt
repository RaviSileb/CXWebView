package com.ravisileb.cxwebview

object UrlBlocker {
    private val blockedDomains = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adnxs.com",
        "tracking.example.com"
    )

    fun isBlocked(url: String): Boolean {
        val normalized = url.lowercase()
        if (normalized.contains("xvideos.com")) return false
        return blockedDomains.any { normalized.contains(it) }
    }
}
