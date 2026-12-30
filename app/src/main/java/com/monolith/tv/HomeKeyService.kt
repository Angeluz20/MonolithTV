package com.monolith.tv

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class HomeKeyService : AccessibilityService() {
    override fun onServiceConnected() {
        if (SystemClock.elapsedRealtime() < BOOT_WINDOW_MS) openHome()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
        if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) openHome()
        return true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.className?.toString() == GOOGLE_HOME) openHome()
    }

    override fun onInterrupt() = Unit

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private companion object {
        const val BOOT_WINDOW_MS = 5 * 60_000L
        const val GOOGLE_HOME = "com.google.android.apps.tv.launcherx.home.HomeActivity"
    }
}
