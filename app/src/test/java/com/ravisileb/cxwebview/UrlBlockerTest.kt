package com.ravisileb.cxwebview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlBlockerTest {
    @Test
    fun blocksMalvertisingRedirectDomains() {
        assertTrue(UrlBlocker.isBlocked("https://doubleclick.net/ads"))
        assertTrue(UrlBlocker.isBlocked("https://www.googleadservices.com/pagead"))
        assertTrue(UrlBlocker.isBlocked("https://tracking.example.com/redirect"))
    }

    @Test
    fun allowsFirstPartyContent() {
        assertFalse(UrlBlocker.isBlocked("https://www.xvideos.com/video123"))
        assertFalse(UrlBlocker.isBlocked("https://m.xvideos.com/video123"))
    }
}
