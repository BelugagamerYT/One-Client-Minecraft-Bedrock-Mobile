package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.oneClientDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "oneclient_preferences"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val ENABLED_MODS = stringSetPreferencesKey("enabled_mods")
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val CROSSHAIR_SIZE = floatPreferencesKey("crosshair_size_dp")
        val PILL_LABEL = stringPreferencesKey("pill_label")
        val PILL_OPACITY = floatPreferencesKey("pill_opacity")
        val PILL_SCALE = floatPreferencesKey("pill_scale")
        val PILL_X = intPreferencesKey("pill_x")
        val PILL_Y = intPreferencesKey("pill_y")
        val SNAP_TO_EDGE = booleanPreferencesKey("snap_to_edge")
        val LOCK_POSITION = booleanPreferencesKey("lock_position")
        val AUTO_OVERLAY = booleanPreferencesKey("auto_overlay_on_launch")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val ACCENT = stringPreferencesKey("accent_theme")
        val LAUNCH_MODE = stringPreferencesKey("launch_mode")
        val LAST_LAUNCH_MS = longPreferencesKey("last_launch_epoch_ms")
        val CUSTOM_NAMETAG = stringPreferencesKey("custom_nametag")
        val NAMETAG_RANK = stringPreferencesKey("nametag_rank")
        val NAMETAG_COLOR = stringPreferencesKey("nametag_color")
        val SHOW_NAMETAG_OVERLAY = booleanPreferencesKey("show_nametag_overlay")
        val SERVER_NAME = stringPreferencesKey("server_name")
        val SERVER_HOST = stringPreferencesKey("server_host")
        val SERVER_PORT = intPreferencesKey("server_port")
        val THEME_STYLE = stringPreferencesKey("poly_theme_style")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HAS_COMPLETED_TOUR = booleanPreferencesKey("has_completed_tour")
        val WATERMARK_OVERLAY = booleanPreferencesKey("watermark_overlay")
        val BOTTOM_RIGHT_BRAND_TEXT = booleanPreferencesKey("bottom_right_brand_text")
        val FPS_TARGET_MODE = stringPreferencesKey("fps_target_mode")
        val SHOW_FLOATING_PILL = booleanPreferencesKey("show_floating_pill")
        val HUD_POSITIONS = stringPreferencesKey("hud_module_positions")
        val HUD_EDITOR_SNAP = booleanPreferencesKey("hud_editor_snap")
        val HUD_SCALE = floatPreferencesKey("hud_scale")
    }

    val preferencesFlow: Flow<OverlayPreferences> = context.oneClientDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            OverlayPreferences(
                enabledMods = prefs[Keys.ENABLED_MODS] ?: ModProfile.PVP.defaultModIds,
                activeProfile = enumOrDefault(prefs[Keys.ACTIVE_PROFILE], ModProfile.PVP),
                crosshairStyle = enumOrDefault(prefs[Keys.CROSSHAIR_STYLE], CrosshairStyle.PLUS),
                crosshairSizeDp = (prefs[Keys.CROSSHAIR_SIZE] ?: 18f).coerceIn(10f, 36f),
                pillLabel = enumOrDefault(prefs[Keys.PILL_LABEL], PillLabelStyle.R_SHIFT),
                pillOpacity = (prefs[Keys.PILL_OPACITY] ?: 0.92f).coerceIn(0.35f, 1.0f),
                pillScale = (prefs[Keys.PILL_SCALE] ?: 1.0f).coerceIn(0.8f, 1.35f),
                pillX = prefs[Keys.PILL_X] ?: 24,
                pillY = prefs[Keys.PILL_Y] ?: 280,
                snapToEdge = prefs[Keys.SNAP_TO_EDGE] ?: true,
                lockPosition = prefs[Keys.LOCK_POSITION] ?: false,
                autoStartOverlayOnLaunch = prefs[Keys.AUTO_OVERLAY] ?: true,
                use24HourClock = prefs[Keys.CLOCK_24H] ?: false,
                accent = enumOrDefault(prefs[Keys.ACCENT], OneClientAccent.AZURE),
                launchMode = enumOrDefault(prefs[Keys.LAUNCH_MODE], LaunchMode.DIRECT),
                lastLaunchEpochMs = prefs[Keys.LAST_LAUNCH_MS] ?: 0L,
                customNametag = (prefs[Keys.CUSTOM_NAMETAG] ?: "OnePlayer").ifBlank { "OnePlayer" },
                nametagRank = enumOrDefault(prefs[Keys.NAMETAG_RANK], NametagRank.ONE),
                nametagColor = enumOrDefault(prefs[Keys.NAMETAG_COLOR], NametagColor.CYAN),
                showNametagInOverlay = prefs[Keys.SHOW_NAMETAG_OVERLAY] ?: true,
                selectedServerName = prefs[Keys.SERVER_NAME] ?: FeaturedServers.list.first().name,
                selectedServerHost = prefs[Keys.SERVER_HOST] ?: FeaturedServers.list.first().host,
                selectedServerPort = prefs[Keys.SERVER_PORT] ?: FeaturedServers.list.first().port,
                themeStyle = enumOrDefault(prefs[Keys.THEME_STYLE], PolyThemeStyle.POLYGLASS),
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                hasCompletedTour = prefs[Keys.HAS_COMPLETED_TOUR] ?: false,
                showWatermarkInOverlay = prefs[Keys.WATERMARK_OVERLAY] ?: false,
                showBottomRightBrandText = prefs[Keys.BOTTOM_RIGHT_BRAND_TEXT] ?: true,
                fpsTargetMode = enumOrDefault(prefs[Keys.FPS_TARGET_MODE], FpsTargetMode.DISPLAY_MAX),
                showFloatingPill = prefs[Keys.SHOW_FLOATING_PILL] ?: false,
                hudModulePositions = HudLayoutDefaults.decode(prefs[Keys.HUD_POSITIONS]),
                hudEditorSnap = prefs[Keys.HUD_EDITOR_SNAP] ?: true,
                hudScale = (prefs[Keys.HUD_SCALE] ?: 1.0f).coerceIn(0.75f, 1.45f),
            )
        }

    suspend fun setModEnabled(modId: String, enabled: Boolean) {
        context.oneClientDataStore.edit { prefs ->
            val current = (prefs[Keys.ENABLED_MODS] ?: ModProfile.PVP.defaultModIds).toMutableSet()
            if (enabled) current.add(modId) else current.remove(modId)
            prefs[Keys.ENABLED_MODS] = current
        }
    }

    suspend fun applyProfile(profile: ModProfile) {
        context.oneClientDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE] = profile.name
            prefs[Keys.ENABLED_MODS] = profile.defaultModIds
        }
    }

    suspend fun setCrosshairStyle(style: CrosshairStyle) {
        context.oneClientDataStore.edit { it[Keys.CROSSHAIR_STYLE] = style.name }
    }

    suspend fun setCrosshairSize(sizeDp: Float) {
        context.oneClientDataStore.edit { it[Keys.CROSSHAIR_SIZE] = sizeDp.coerceIn(10f, 36f) }
    }

    suspend fun setPillLabel(label: PillLabelStyle) {
        context.oneClientDataStore.edit { it[Keys.PILL_LABEL] = label.name }
    }

    suspend fun setPillOpacity(opacity: Float) {
        context.oneClientDataStore.edit { it[Keys.PILL_OPACITY] = opacity.coerceIn(0.35f, 1.0f) }
    }

    suspend fun setPillScale(scale: Float) {
        context.oneClientDataStore.edit { it[Keys.PILL_SCALE] = scale.coerceIn(0.8f, 1.35f) }
    }

    suspend fun setPillPosition(x: Int, y: Int) {
        context.oneClientDataStore.edit { prefs ->
            prefs[Keys.PILL_X] = x
            prefs[Keys.PILL_Y] = y
        }
    }

    suspend fun resetPillPosition() {
        setPillPosition(24, 280)
    }

    suspend fun setSnapToEdge(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.SNAP_TO_EDGE] = enabled }
    }

    suspend fun setLockPosition(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.LOCK_POSITION] = enabled }
    }

    suspend fun setAutoStartOverlay(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.AUTO_OVERLAY] = enabled }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.CLOCK_24H] = enabled }
    }

    suspend fun setAccent(accent: OneClientAccent) {
        context.oneClientDataStore.edit { it[Keys.ACCENT] = accent.name }
    }

    suspend fun setLaunchMode(mode: LaunchMode) {
        context.oneClientDataStore.edit { it[Keys.LAUNCH_MODE] = mode.name }
    }

    suspend fun recordLaunchTimestamp() {
        context.oneClientDataStore.edit { it[Keys.LAST_LAUNCH_MS] = System.currentTimeMillis() }
    }

    suspend fun setCustomNametag(name: String) {
        val sanitized = name.trim().take(16).ifBlank { "OnePlayer" }
        context.oneClientDataStore.edit { it[Keys.CUSTOM_NAMETAG] = sanitized }
    }

    suspend fun setNametagRank(rank: NametagRank) {
        context.oneClientDataStore.edit { it[Keys.NAMETAG_RANK] = rank.name }
    }

    suspend fun setNametagColor(color: NametagColor) {
        context.oneClientDataStore.edit { it[Keys.NAMETAG_COLOR] = color.name }
    }

    suspend fun setShowNametagInOverlay(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.SHOW_NAMETAG_OVERLAY] = enabled }
    }

    suspend fun setSelectedServer(name: String, host: String, port: Int) {
        context.oneClientDataStore.edit { prefs ->
            prefs[Keys.SERVER_NAME] = name
            prefs[Keys.SERVER_HOST] = host
            prefs[Keys.SERVER_PORT] = port
        }
    }

    suspend fun setThemeStyle(style: PolyThemeStyle) {
        context.oneClientDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setTourCompleted(completed: Boolean) {
        context.oneClientDataStore.edit { it[Keys.HAS_COMPLETED_TOUR] = completed }
    }

    suspend fun setShowWatermarkInOverlay(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.WATERMARK_OVERLAY] = enabled }
    }

    suspend fun setShowBottomRightBrandText(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.BOTTOM_RIGHT_BRAND_TEXT] = enabled }
    }

    suspend fun setFpsTargetMode(mode: FpsTargetMode) {
        context.oneClientDataStore.edit { it[Keys.FPS_TARGET_MODE] = mode.name }
    }

    suspend fun setShowFloatingPill(show: Boolean) {
        context.oneClientDataStore.edit { it[Keys.SHOW_FLOATING_PILL] = show }
    }

    suspend fun setHudModulePosition(moduleKey: String, x: Float, y: Float) {
        context.oneClientDataStore.edit { prefs ->
            val map = HudLayoutDefaults.decode(prefs[Keys.HUD_POSITIONS]).toMutableMap()
            map[moduleKey] = HudNormalizedPos(x.coerceIn(0f, 0.96f), y.coerceIn(0f, 0.95f))
            prefs[Keys.HUD_POSITIONS] = HudLayoutDefaults.encode(map)
        }
    }

    suspend fun resetHudModulePosition(moduleKey: String) {
        val def = HudLayoutDefaults.defaults[moduleKey] ?: return
        setHudModulePosition(moduleKey, def.x, def.y)
    }

    suspend fun resetAllHudPositions() {
        context.oneClientDataStore.edit { prefs ->
            prefs[Keys.HUD_POSITIONS] = HudLayoutDefaults.encode(HudLayoutDefaults.defaults)
        }
    }

    suspend fun setHudEditorSnap(enabled: Boolean) {
        context.oneClientDataStore.edit { it[Keys.HUD_EDITOR_SNAP] = enabled }
    }

    suspend fun setHudScale(scale: Float) {
        context.oneClientDataStore.edit { it[Keys.HUD_SCALE] = scale.coerceIn(0.75f, 1.45f) }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
