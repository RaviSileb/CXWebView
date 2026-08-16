package com.ravisileb.cxwebview

import android.content.pm.ActivityInfo

class DisplayRotationController(private var currentOrientation: Int) {
    fun nextOrientation(): Int {
        currentOrientation = if (currentOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        return currentOrientation
    }
}
