package com.example.data

enum class LauncherTab(val label: String) {
    HOME("Home"),
    CLUSTERS("Clusters"),
    BROWSER("Browser"),
    HUD("HUD"),
    SETTINGS("Settings"),
}

enum class PolyThemeStyle(val label: String, val subtitle: String) {
    POLYGLASS("PolyGlass", "Frosted dark-blue glass panels"),
    POLYFROST("Polyfrost", "Classic solid slate-blue UI"),
    PIXEL("Pixel", "Crisp minimal edges & grid feel"),
}

enum class ModCategory(val label: String) {
    ALL("All"),
    HUD("HUD"),
    VISUAL("Visual"),
    CONTROL("Control"),
}

enum class CrosshairStyle(val label: String) {
    PLUS("Plus"),
    DOT("Dot"),
    T_SHAPE("T-Shape"),
    CIRCLE("Circle"),
}

enum class PillLabelStyle(val label: String) {
    R_SHIFT("R-SHIFT"),
    ONE("ONE"),
    MODS("MODS"),
}

enum class FpsTargetMode(val label: String, val targetHz: Float) {
    DISPLAY_MAX("Max Hz", 0f),
    HZ_144("144 Hz", 144f),
    HZ_120("120 Hz", 120f),
    HZ_90("90 Hz", 90f),
    HZ_60("60 Hz", 60f),
}

enum class OneClientAccent(val label: String, val primaryHex: Int, val brightHex: Int) {
    AZURE("Electric Azure", 0xFF3B82F6.toInt(), 0xFF60A5FA.toInt()),
    CYAN("Arctic Cyan", 0xFF0EA5E9.toInt(), 0xFF38BDF8.toInt()),
    INDIGO("Indigo Pulse", 0xFF6366F1.toInt(), 0xFF818CF8.toInt()),
    COBALT("Deep Cobalt", 0xFF2563EB.toInt(), 0xFF60A5FA.toInt()),
}

enum class ModProfile(
    val id: String,
    val label: String,
    val subtitle: String,
    val defaultModIds: Set<String>,
) {
    PVP(
        id = "pvp",
        label = "PvP Ready",
        subtitle = "FPS + Ping + CPS + Crosshair + Timer",
        defaultModIds = setOf("fps_hud", "ping_hud", "cps_hud", "crosshair", "session_timer", "keybind_badge"),
    ),
    SURVIVAL(
        id = "survival",
        label = "Survival Clean",
        subtitle = "Clock + Battery + Compass + Fullbright",
        defaultModIds = setOf("clock_hud", "battery_hud", "compass_hud", "fullbright", "session_timer"),
    ),
    CREATOR(
        id = "creator",
        label = "Creator HUD",
        subtitle = "FPS + RAM + Battery + Clock + Keystrokes",
        defaultModIds = setOf("fps_hud", "memory_hud", "battery_hud", "session_timer", "clock_hud", "keystrokes"),
    ),
}

enum class LaunchMode(val label: String, val subtitle: String) {
    DIRECT("Direct Package", "Launch com.mojang.minecraftpe activity"),
    DEEP_LINK("URI Deep Link", "Open via minecraft:// protocol"),
}

enum class LaunchTarget(val label: String, val subtitle: String) {
    NORMAL("LAUNCH GAME", "Minecraft Bedrock"),
    SINGLEPLAYER("SINGLEPLAYER", "Local Worlds & Add-ons"),
    MULTIPLAYER("MULTIPLAYER", "Official Bedrock Servers"),
}

enum class NametagRank(val label: String, val badgeText: String, val badgeHex: Int) {
    NONE("None", "", 0xFF647B9E.toInt()),
    ONE("ONE", "ONE", 0xFF38BDF8.toInt()),
    VIP("VIP", "VIP", 0xFF22C55E.toInt()),
    MVP("MVP+", "MVP+", 0xFF60A5FA.toInt()),
    DEV("DEV", "DEV", 0xFFF59E0B.toInt()),
}

enum class NametagColor(val label: String, val hex: Int) {
    ICE("Ice White", 0xFFEAF2FF.toInt()),
    CYAN("Cyan Glow", 0xFF38BDF8.toInt()),
    AZURE("Azure Blue", 0xFF60A5FA.toInt()),
    EMERALD("Emerald", 0xFF4ADE80.toInt()),
    GOLD("Gold", 0xFFFACC15.toInt()),
}

data class ServerPreset(
    val name: String,
    val host: String,
    val port: Int = 19132,
    val region: String,
    val mode: String,
)

object FeaturedServers {
    val list: List<ServerPreset> = listOf(
        ServerPreset("The Hive", "geo.hivebedrock.network", 19132, "GLOBAL", "Mini-Games"),
        ServerPreset("CubeCraft", "mco.cubecraft.net", 19132, "NA / EU", "SkyWars & EggWars"),
        ServerPreset("Lifeboat", "mco.lbsg.net", 19132, "GLOBAL", "Survival & BedWars"),
        ServerPreset("Mineville", "play.inpvp.net", 19132, "NA / EU", "Arcade & Roleplay"),
        ServerPreset("Galaxite", "play.galaxite.net", 19132, "NA / EU", "Chronos & Rush"),
    )
}

data class ModDefinition(
    val id: String,
    val name: String,
    val description: String,
    val category: ModCategory,
    val badge: String,
    val supportsCrosshairConfig: Boolean = false,
)

object ModCatalog {
    const val MOD_FPS = "fps_hud"
    const val MOD_PING = "ping_hud"
    const val MOD_CPS = "cps_hud"
    const val MOD_SESSION_TIMER = "session_timer"
    const val MOD_BATTERY = "battery_hud"
    const val MOD_MEMORY = "memory_hud"
    const val MOD_ARMOR = "armor_hud"
    const val MOD_REACH = "reach_hud"
    const val MOD_COMBO = "combo_hud"
    const val MOD_CROSSHAIR = "crosshair"
    const val MOD_KEYSTROKES = "keystrokes"
    const val MOD_CLOCK = "clock_hud"
    const val MOD_FULLBRIGHT = "fullbright"
    const val MOD_ZOOM = "zoom_helper"
    const val MOD_NO_HURT_CAM = "no_hurt_cam"
    const val MOD_MOTION_BLUR = "motion_blur"
    const val MOD_COMPASS = "compass_hud"
    const val MOD_KEYBIND_BADGE = "keybind_badge"
    const val MOD_TOGGLE_SPRINT = "toggle_sprint"
    const val MOD_AUTO_GG = "auto_gg"
    const val MOD_FPS_UNCAPPER = "fps_uncapper"

    val allMods: List<ModDefinition> = listOf(
        // HUD (9)
        ModDefinition(MOD_FPS, "FPS Monitor", "Live frame pacing readout powered by Choreographer.", ModCategory.HUD, "LIVE"),
        ModDefinition(MOD_PING, "Ping Display", "Compact network latency indicator for featured servers.", ModCategory.HUD, "NET"),
        ModDefinition(MOD_CPS, "CPS Counter", "Clicks-per-second tracker badge synced to OneConfig.", ModCategory.HUD, "PVP"),
        ModDefinition(MOD_SESSION_TIMER, "Session Timer", "Minimal elapsed clock tracking your Bedrock session.", ModCategory.HUD, "CLOCK"),
        ModDefinition(MOD_BATTERY, "Battery & Temp", "Real-time battery charge and thermal status badge.", ModCategory.HUD, "THERMAL"),
        ModDefinition(MOD_MEMORY, "RAM Telemetry", "System memory usage readout updated live in HUD.", ModCategory.HUD, "SYS"),
        ModDefinition(MOD_ARMOR, "Armor Status", "OneConfig armor layout slot preset for PvP HUD.", ModCategory.HUD, "PRESET"),
        ModDefinition(MOD_REACH, "Reach Display", "Combat reach display module preset in OneConfig.", ModCategory.HUD, "PVP"),
        ModDefinition(MOD_COMBO, "Combo Counter", "Hit-streak counter slot preset in OneConfig.", ModCategory.HUD, "PVP"),
        // Visual (7)
        ModDefinition(MOD_CROSSHAIR, "Custom Crosshair", "Non-touchable center reticle drawn over gameplay.", ModCategory.VISUAL, "RETICLE", supportsCrosshairConfig = true),
        ModDefinition(MOD_KEYSTROKES, "Keystrokes HUD", "Minimal movement keybind layout badge overlay.", ModCategory.VISUAL, "HUD"),
        ModDefinition(MOD_CLOCK, "System Clock", "Clean 12h or 24h overlay clock for in-game play.", ModCategory.VISUAL, "TIME"),
        ModDefinition(MOD_FULLBRIGHT, "Fullbright Profile", "OneConfig brightness guide preset for dark caves.", ModCategory.VISUAL, "PRESET"),
        ModDefinition(MOD_ZOOM, "Zoom Guide", "OneConfig zoom magnification slot and keybind.", ModCategory.VISUAL, "PRESET"),
        ModDefinition(MOD_NO_HURT_CAM, "No Hurt Cam", "OneConfig camera-shake reduction preference flag.", ModCategory.VISUAL, "PRESET"),
        ModDefinition(MOD_MOTION_BLUR, "Motion Blur", "OneConfig motion blur intensity profile flag.", ModCategory.VISUAL, "PRESET"),
        // Control (5)
        ModDefinition(MOD_COMPASS, "Heading Compass", "Live cardinal heading indicator from device sensors.", ModCategory.CONTROL, "SENSOR"),
        ModDefinition(MOD_KEYBIND_BADGE, "R-SHIFT Keybind Bar", "Corner badge displaying active OneConfig profile.", ModCategory.CONTROL, "HUD"),
        ModDefinition(MOD_TOGGLE_SPRINT, "Toggle Sprint", "OneConfig sprint preference keybind entry.", ModCategory.CONTROL, "PRESET"),
        ModDefinition(MOD_AUTO_GG, "Auto GG", "OneConfig post-match GG quick-message preset.", ModCategory.CONTROL, "PRESET"),
        ModDefinition(MOD_FPS_UNCAPPER, "FPS Uncapper", "Requests max display Hz & provides Bedrock gfx_vsync:0 helper.", ModCategory.CONTROL, "MAX HZ"),
    )
}

data class HudNormalizedPos(
    val x: Float,
    val y: Float,
)

object HudModuleKeys {
    const val NAMETAG = "nametag"
    const val BRAND_TEXT = "brand_text"
    const val FPS = ModCatalog.MOD_FPS
    const val PING = ModCatalog.MOD_PING
    const val CPS = ModCatalog.MOD_CPS
    const val SESSION_TIMER = ModCatalog.MOD_SESSION_TIMER
    const val BATTERY = ModCatalog.MOD_BATTERY
    const val MEMORY = ModCatalog.MOD_MEMORY
    const val CLOCK = ModCatalog.MOD_CLOCK
    const val COMPASS = ModCatalog.MOD_COMPASS
    const val KEYBIND_BADGE = ModCatalog.MOD_KEYBIND_BADGE
    const val KEYSTROKES = ModCatalog.MOD_KEYSTROKES
    const val ARMOR = ModCatalog.MOD_ARMOR
    const val REACH = ModCatalog.MOD_REACH
    const val COMBO = ModCatalog.MOD_COMBO
}

object HudLayoutDefaults {
    val defaults: Map<String, HudNormalizedPos> = linkedMapOf(
        HudModuleKeys.NAMETAG to HudNormalizedPos(0.02f, 0.04f),
        HudModuleKeys.KEYBIND_BADGE to HudNormalizedPos(0.02f, 0.14f),
        HudModuleKeys.FPS to HudNormalizedPos(0.02f, 0.24f),
        HudModuleKeys.PING to HudNormalizedPos(0.14f, 0.24f),
        HudModuleKeys.CPS to HudNormalizedPos(0.26f, 0.24f),
        HudModuleKeys.SESSION_TIMER to HudNormalizedPos(0.02f, 0.34f),
        HudModuleKeys.BATTERY to HudNormalizedPos(0.02f, 0.44f),
        HudModuleKeys.MEMORY to HudNormalizedPos(0.02f, 0.54f),
        HudModuleKeys.CLOCK to HudNormalizedPos(0.86f, 0.04f),
        HudModuleKeys.COMPASS to HudNormalizedPos(0.45f, 0.04f),
        HudModuleKeys.KEYSTROKES to HudNormalizedPos(0.02f, 0.66f),
        HudModuleKeys.ARMOR to HudNormalizedPos(0.82f, 0.44f),
        HudModuleKeys.REACH to HudNormalizedPos(0.82f, 0.24f),
        HudModuleKeys.COMBO to HudNormalizedPos(0.82f, 0.34f),
        HudModuleKeys.BRAND_TEXT to HudNormalizedPos(0.73f, 0.84f),
    )

    fun displayName(key: String): String = when (key) {
        HudModuleKeys.NAMETAG -> "Nametag"
        HudModuleKeys.BRAND_TEXT -> "ONECLIENT Mark"
        HudModuleKeys.FPS -> "FPS Monitor"
        HudModuleKeys.PING -> "Ping Display"
        HudModuleKeys.CPS -> "CPS Counter"
        HudModuleKeys.SESSION_TIMER -> "Session Timer"
        HudModuleKeys.BATTERY -> "Battery & Temp"
        HudModuleKeys.MEMORY -> "RAM Telemetry"
        HudModuleKeys.CLOCK -> "System Clock"
        HudModuleKeys.COMPASS -> "Compass"
        HudModuleKeys.KEYBIND_BADGE -> "Keybind Bar"
        HudModuleKeys.KEYSTROKES -> "Keystrokes"
        HudModuleKeys.ARMOR -> "Armor Status"
        HudModuleKeys.REACH -> "Reach Display"
        HudModuleKeys.COMBO -> "Combo Counter"
        else -> key
    }

    fun encode(positions: Map<String, HudNormalizedPos>): String =
        positions.entries.joinToString(";") { (k, v) -> "$k:${"%.4f".format(java.util.Locale.US, v.x)},${"%.4f".format(java.util.Locale.US, v.y)}" }

    fun decode(raw: String?): Map<String, HudNormalizedPos> {
        val result = defaults.toMutableMap()
        if (raw.isNullOrBlank()) return result
        raw.split(";").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val coords = parts[1].split(",")
                if (coords.size == 2) {
                    val x = coords[0].toFloatOrNull()
                    val y = coords[1].toFloatOrNull()
                    if (x != null && y != null) {
                        result[parts[0]] = HudNormalizedPos(x.coerceIn(0f, 0.96f), y.coerceIn(0f, 0.95f))
                    }
                }
            }
        }
        return result
    }
}

data class OverlayPreferences(
    val enabledMods: Set<String> = ModProfile.PVP.defaultModIds,
    val activeProfile: ModProfile = ModProfile.PVP,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.PLUS,
    val crosshairSizeDp: Float = 18f,
    val pillLabel: PillLabelStyle = PillLabelStyle.R_SHIFT,
    val pillOpacity: Float = 0.92f,
    val pillScale: Float = 1.0f,
    val pillX: Int = 24,
    val pillY: Int = 280,
    val snapToEdge: Boolean = true,
    val lockPosition: Boolean = false,
    val autoStartOverlayOnLaunch: Boolean = true,
    val use24HourClock: Boolean = false,
    val accent: OneClientAccent = OneClientAccent.AZURE,
    val launchMode: LaunchMode = LaunchMode.DIRECT,
    val lastLaunchEpochMs: Long = 0L,
    val customNametag: String = "OnePlayer",
    val nametagRank: NametagRank = NametagRank.ONE,
    val nametagColor: NametagColor = NametagColor.CYAN,
    val showNametagInOverlay: Boolean = true,
    val selectedServerHost: String = FeaturedServers.list.first().host,
    val selectedServerPort: Int = FeaturedServers.list.first().port,
    val selectedServerName: String = FeaturedServers.list.first().name,
    val themeStyle: PolyThemeStyle = PolyThemeStyle.POLYGLASS,
    val reducedMotion: Boolean = false,
    val hasCompletedTour: Boolean = false,
    val showWatermarkInOverlay: Boolean = false,
    val showBottomRightBrandText: Boolean = true,
    val fpsTargetMode: FpsTargetMode = FpsTargetMode.DISPLAY_MAX,
    val showFloatingPill: Boolean = false,
    val hudModulePositions: Map<String, HudNormalizedPos> = HudLayoutDefaults.defaults,
    val hudEditorSnap: Boolean = true,
    val hudScale: Float = 1.0f,
)

data class BedrockStatus(
    val isInstalled: Boolean = false,
    val packageName: String = "com.mojang.minecraftpe",
    val versionName: String? = null,
    val versionCode: Long = 0L,
)

data class TelemetrySnapshot(
    val fps: Int = 0,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val isCharging: Boolean = false,
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 0L,
    val headingDegrees: Int = 0,
    val cardinal: String = "N",
    val hasCompassSensor: Boolean = false,
)
