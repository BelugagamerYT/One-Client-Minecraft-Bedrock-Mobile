package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.WindowManager
import kotlin.math.roundToInt

/**
 * Inspects real hardware display refresh modes and applies safe WindowManager
 * high-refresh-rate hints to the launcher and overlay windows.
 */
object DisplayModeHelper {

    const val BEDROCK_VSYNC_SNIPPET = "gfx_vsync:0\ngfx_max_framerate:0"

    fun getSupportedRefreshRatesHz(context: Context): List<Int> {
        val display = context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return listOf(60)
        return display.supportedModes
            .map { it.refreshRate.roundToInt() }
            .filter { it > 0 }
            .distinct()
            .sortedDescending()
            .ifEmpty { listOf(60) }
    }

    fun getMaxRefreshRateHz(context: Context): Int =
        getSupportedRefreshRatesHz(context).maxOrNull() ?: 60

    fun applyPreferredRefreshRate(
        params: WindowManager.LayoutParams,
        context: Context,
        enabled: Boolean,
        targetMode: FpsTargetMode,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val display = context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return
        val modes = display.supportedModes
        if (modes.isEmpty()) return

        if (!enabled) {
            params.preferredDisplayModeId = 0
            params.preferredRefreshRate = 0f
            return
        }

        val chosen = when (targetMode) {
            FpsTargetMode.DISPLAY_MAX -> modes.maxByOrNull { it.refreshRate }
            else -> modes.minByOrNull { kotlin.math.abs(it.refreshRate - targetMode.targetHz) }
        }
        if (chosen != null) {
            params.preferredDisplayModeId = chosen.modeId
            params.preferredRefreshRate = chosen.refreshRate
        }
    }

    fun copyVsyncSnippet(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(
            ClipData.newPlainText("Minecraft Bedrock VSync Options", BEDROCK_VSYNC_SNIPPET)
        )
    }
}
