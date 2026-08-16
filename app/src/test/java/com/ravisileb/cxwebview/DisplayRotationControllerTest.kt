package com.ravisileb.cxwebview

import android.content.pm.ActivityInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayRotationControllerTest {
    @Test
    fun portraitTogglesToLandscape() {
        val controller = DisplayRotationController(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, controller.nextOrientation())
    }

    @Test
    fun landscapeTogglesToPortrait() {
        val controller = DisplayRotationController(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, controller.nextOrientation())
    }
}
