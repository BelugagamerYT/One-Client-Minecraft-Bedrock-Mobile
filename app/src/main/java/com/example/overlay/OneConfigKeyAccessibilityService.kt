package com.example.overlay

import android.accessibilityservice.AccessibilityService
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Minimal opt-in key filter service that listens strictly for hardware Right Shift
 * (and Escape while OneConfig / HUD Editor is open). Does not read screen content.
 */
class OneConfigKeyAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        OverlayStateBus.setKeybindServiceEnabled(true)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) {
            return false
        }

        if (event.keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            if (OverlayStateBus.isLauncherForeground.value) {
                OverlayStateBus.emitRightShiftPressed()
                return true
            }
            if (Settings.canDrawOverlays(this)) {
                OverlayService.toggleMenu(this)
                return true
            }
            return false
        }

        if (event.keyCode == KeyEvent.KEYCODE_ESCAPE && OverlayStateBus.isMenuOrEditorOpen.value) {
            if (OverlayStateBus.isLauncherForeground.value) {
                OverlayStateBus.emitEscapePressed()
            } else {
                OverlayService.closeOverlayUi(this)
            }
            return true
        }

        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        OverlayStateBus.setKeybindServiceEnabled(false)
    }
}
