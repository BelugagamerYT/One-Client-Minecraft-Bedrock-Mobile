package com.example.data

import android.net.Uri
import kotlin.math.roundToInt

/**
 * JNI bridge for the full C++20 OneConfig & OneClient feature engine in `app/src/main/cpp/`.
 * Loads `liboneconfig.so` when built with the Android NDK; gracefully falls back to identical
 * Kotlin logic inside build environments without NDK/CMake installed.
 */
object OneConfigNative {
    val isNativeLoaded: Boolean = try {
        System.loadLibrary("oneconfig")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    // OneConfig JNI
    private external fun nativeSetModEnabled(modId: String, enabled: Boolean): Boolean
    private external fun nativeApplyProfile(profileId: String)
    private external fun nativeSerializeConfig(): String
    private external fun nativeGetActiveCount(): Int

    // OneClient Features JNI
    private external fun nativeRecordFrameNs(deltaNs: Long)
    private external fun nativeGetCurrentFps(): Int
    private external fun nativeRecordClickMs(nowMs: Long): Int
    private external fun nativeRecordHitMs(nowMs: Long): Int
    private external fun nativeRecordReach(blocks: Float): Float
    private external fun nativeStartSession(epochMs: Long)
    private external fun nativeFormatSession(nowMs: Long): String
    private external fun nativeCardinalForDegrees(degrees: Int): String
    private external fun nativeFormatNametag(rankBadge: String, rawName: String): String
    private external fun nativeBuildServerJoinUri(serverName: String, host: String, port: Int): String
    private external fun nativeTriggerAutoGg(nowMs: Long): String
    private external fun nativeSetKeystroke(keyBit: Int, pressed: Boolean): Int
    private external fun nativeSnapPillX(
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        screenW: Int,
        screenH: Int,
        marginPx: Int,
    ): Int

    fun setModEnabled(modId: String, enabled: Boolean) {
        if (isNativeLoaded) runCatching { nativeSetModEnabled(modId, enabled) }
    }

    fun applyProfile(profile: ModProfile) {
        if (isNativeLoaded) runCatching { nativeApplyProfile(profile.id) }
    }

    fun engineLabel(): String = if (isNativeLoaded) "ONECONFIG C++" else "C++ READY"

    fun serializeConfig(prefs: OverlayPreferences): String {
        if (isNativeLoaded) {
            val nativeJson = runCatching { nativeSerializeConfig() }.getOrNull()
            if (!nativeJson.isNullOrBlank()) return nativeJson
        }
        val modsJson = ModCatalog.allMods.joinToString(",") { mod ->
            "\"${mod.id}\":${prefs.enabledMods.contains(mod.id)}"
        }
        return "{\"profile\":\"${prefs.activeProfile.id}\",\"opacity\":${prefs.pillOpacity},\"scale\":${prefs.pillScale},\"mods\":{$modsJson}}"
    }

    fun buildServerJoinUri(serverName: String, host: String, port: Int): String {
        if (isNativeLoaded) {
            val nativeUri = runCatching { nativeBuildServerJoinUri(serverName, host, port) }.getOrNull()
            if (!nativeUri.isNullOrBlank()) return nativeUri
        }
        val safePort = if (port in 1..65535) port else 19132
        return "minecraft://?addExternalServer=${Uri.encode(serverName)}|$host:$safePort"
    }

    fun cardinalForDegrees(degrees: Int): String {
        if (isNativeLoaded) {
            val nativeCardinal = runCatching { nativeCardinalForDegrees(degrees) }.getOrNull()
            if (!nativeCardinal.isNullOrBlank()) return nativeCardinal
        }
        val normalized = ((degrees % 360) + 360) % 360
        return when {
            normalized < 23 || normalized >= 338 -> "N"
            normalized < 68 -> "NE"
            normalized < 113 -> "E"
            normalized < 158 -> "SE"
            normalized < 203 -> "S"
            normalized < 248 -> "SW"
            normalized < 293 -> "W"
            else -> "NW"
        }
    }

    fun formatNametag(rankBadge: String, rawName: String): String {
        if (isNativeLoaded) {
            val nativeTag = runCatching { nativeFormatNametag(rankBadge, rawName) }.getOrNull()
            if (!nativeTag.isNullOrBlank()) return nativeTag
        }
        val clean = rawName.filter { it.isLetterOrDigit() || it == '_' || it == '-' || it == ' ' }
            .trim()
            .take(16)
            .ifBlank { "OnePlayer" }
        return if (rankBadge.isEmpty()) clean else "[$rankBadge] $clean"
    }

    fun snapPillX(x: Int, y: Int, width: Int, height: Int, screenW: Int, screenH: Int, marginPx: Int): Int {
        if (isNativeLoaded) {
            return runCatching {
                nativeSnapPillX(x, y, width, height, screenW, screenH, marginPx)
            }.getOrElse { fallbackSnapX(x, width, screenW, marginPx) }
        }
        return fallbackSnapX(x, width, screenW, marginPx)
    }

    private fun fallbackSnapX(x: Int, width: Int, screenW: Int, marginPx: Int): Int {
        val mid = screenW / 2
        return if (x + width / 2 < mid) marginPx else (screenW - width - marginPx).coerceAtLeast(marginPx)
    }

    fun recordFrameDeltaNs(deltaNs: Long) {
        if (isNativeLoaded) runCatching { nativeRecordFrameNs(deltaNs) }
    }

    fun currentFps(): Int = if (isNativeLoaded) {
        runCatching { nativeGetCurrentFps() }.getOrDefault(0)
    } else 0

    fun recordClick(nowMs: Long): Int = if (isNativeLoaded) {
        runCatching { nativeRecordClickMs(nowMs) }.getOrDefault(0)
    } else 0

    fun recordHit(nowMs: Long): Int = if (isNativeLoaded) {
        runCatching { nativeRecordHitMs(nowMs) }.getOrDefault(0)
    } else 0

    fun recordReach(blocks: Float): Float = if (isNativeLoaded) {
        runCatching { nativeRecordReach(blocks) }.getOrDefault(blocks)
    } else blocks

    fun startSession(epochMs: Long) {
        if (isNativeLoaded) runCatching { nativeStartSession(epochMs) }
    }

    fun formatSession(startMs: Long, nowMs: Long): String {
        if (isNativeLoaded) {
            val nativeStr = runCatching { nativeFormatSession(nowMs) }.getOrNull()
            if (!nativeStr.isNullOrBlank()) return nativeStr
        }
        val elapsedSec = ((nowMs - startMs) / 1000L).coerceAtLeast(0L)
        val mins = elapsedSec / 60L
        val secs = elapsedSec % 60L
        return "%02d:%02d".format(mins, secs)
    }

    fun triggerAutoGg(nowMs: Long): String = if (isNativeLoaded) {
        runCatching { nativeTriggerAutoGg(nowMs) }.getOrDefault("gg")
    } else "gg"

    fun setKeystroke(keyBit: Int, pressed: Boolean): Int = if (isNativeLoaded) {
        runCatching { nativeSetKeystroke(keyBit, pressed) }.getOrDefault(0)
    } else 0

    fun formatReach(blocks: Float): String = "${((blocks * 100f).roundToInt() / 100f)}m"
}
