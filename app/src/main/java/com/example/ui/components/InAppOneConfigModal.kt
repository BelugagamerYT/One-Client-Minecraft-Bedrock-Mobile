package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrosshairStyle
import com.example.data.FpsTargetMode
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.ModDefinition
import com.example.data.ModProfile
import com.example.data.OneClientAccent
import com.example.data.OneConfigNative
import com.example.data.OverlayPreferences
import com.example.data.PolyThemeStyle
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.IceWhite
import kotlin.math.roundToInt

// Exact charcoal-slate & electric-blue palette matching the reference OneConfig screenshot
private object OneConfigPalette {
    val WindowBg = Color(0xEB20242B)
    val SidebarBg = Color(0xF01A1D23)
    val Divider = Color(0xFF2F3540)
    val Border = Color(0xFF39404D)
    val InputBg = Color(0xFF171A20)
    val ChipBg = Color(0xFF2B313B)
    val CardTopBg = Color(0xFF2F353F)
    val CardTopSelected = Color(0xFF353D49)
    val CardFooterOff = Color(0xFF252A33)
    val TextPrimary = Color(0xFFF3F6FA)
    val TextSecondary = Color(0xFFB5BDC9)
    val TextMuted = Color(0xFF798290)
    val ActiveBlue = Color(0xFF3178F6)
}

private enum class OfficialConfigTab(val label: String, val section: String, val icon: ImageVector) {
    MODS("Mods", "MODS & OPTIONS", Icons.Rounded.GridView),
    PROFILES("Profiles", "MODS & OPTIONS", Icons.Rounded.Layers),
    KEYBINDS("Keybinds", "MODS & OPTIONS", Icons.Rounded.Keyboard),
    THEMES("Themes", "PERSONALIZATION", Icons.Rounded.Brush),
    PREFERENCES("Preferences", "PERSONALIZATION", Icons.Rounded.Settings),
    CHANGELOG("Changelog", "ONECONFIG", Icons.Rounded.History),
    FEEDBACK("Feedback", "ONECONFIG", Icons.Rounded.Feedback),
}

/**
 * In-launcher OneConfig modal matching the reference screenshot:
 * charcoal-slate frosted window, electric-blue active sidebar pill,
 * 4-column mod cards with centered icon thumbnails + solid blue enabled footer strip,
 * global search, Edit HUD trigger, and bottom player profile bar.
 */
@Composable
fun InAppOneConfigModal(
    visible: Boolean,
    prefs: OverlayPreferences,
    maxRefreshRateHz: Int,
    onClose: () -> Unit,
    onOpenHudEditor: () -> Unit,
    onToggleMod: (String, Boolean) -> Unit,
    onSelectProfile: (ModProfile) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onHudScaleChange: (Float) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit,
    onCrosshairSizeChange: (Float) -> Unit,
    onShowNametagChange: (Boolean) -> Unit,
    onShowWatermarkChange: (Boolean) -> Unit,
    onShowBottomRightBrandTextChange: (Boolean) -> Unit,
    onShowFloatingPillChange: (Boolean) -> Unit,
    onUse24HourClockChange: (Boolean) -> Unit,
    onSnapToEdgeChange: (Boolean) -> Unit,
    onLockPositionChange: (Boolean) -> Unit,
    onAccentChange: (OneClientAccent) -> Unit,
    onThemeStyleChange: (PolyThemeStyle) -> Unit,
    onFpsModeChange: (FpsTargetMode) -> Unit,
    onCopyVsyncSnippet: () -> Unit,
    onResetAllHudPositions: () -> Unit,
    onLaunchBedrock: () -> Unit,
) {
    var activeTab by remember { mutableStateOf(OfficialConfigTab.MODS) }
    var selectedCategory by remember { mutableStateOf(ModCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var configuringModId by remember { mutableStateOf<String?>(null) }
    val searchFocusRequester = remember { FocusRequester() }
    val accentBlue = Color(prefs.accent.primaryHex)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x88080A0E))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            val activeMod = configuringModId?.let { id -> ModCatalog.allMods.firstOrNull { it.id == id } }

            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .clickable(enabled = false) {}
                    .testTag("in_app_rshift_menu"),
                shape = RoundedCornerShape(14.dp),
                color = OneConfigPalette.WindowBg,
                border = BorderStroke(1.dp, OneConfigPalette.Border),
                shadowElevation = 28.dp,
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // 1. Reference OneConfig Left Sidebar
                    Column(
                        modifier = Modifier
                            .width(164.dp)
                            .fillMaxHeight()
                            .background(OneConfigPalette.SidebarBg),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                        ) {
                            // Centered uppercase ONECONFIG brand wordmark
                            Text(
                                text = "ONECONFIG",
                                color = OneConfigPalette.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                            )

                            // Top Utility Actions: Edit HUD & Global Search
                            SidebarRow(
                                label = "Edit HUD",
                                icon = Icons.Rounded.OpenWith,
                                selected = false,
                                accentBlue = accentBlue,
                                onClick = onOpenHudEditor,
                                modifier = Modifier.testTag("oneconfig_edit_hud_button"),
                            )
                            SidebarRow(
                                label = "Global Search",
                                icon = Icons.Rounded.Search,
                                selected = false,
                                accentBlue = accentBlue,
                                onClick = {
                                    configuringModId = null
                                    activeTab = OfficialConfigTab.MODS
                                    runCatching { searchFocusRequester.requestFocus() }
                                },
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            var lastSection = ""
                            OfficialConfigTab.entries.forEach { tab ->
                                if (tab.section != lastSection) {
                                    lastSection = tab.section
                                    Text(
                                        text = lastSection,
                                        color = OneConfigPalette.TextMuted,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.7.sp,
                                        modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 4.dp),
                                    )
                                }
                                SidebarRow(
                                    label = tab.label,
                                    icon = tab.icon,
                                    selected = tab == activeTab && activeMod == null,
                                    accentBlue = accentBlue,
                                    onClick = {
                                        configuringModId = null
                                        activeTab = tab
                                    },
                                    modifier = Modifier.testTag("oneconfig_tab_${tab.name.lowercase()}"),
                                )
                            }
                        }

                        // Bottom Player Account Footer (exact screenshot style)
                        HorizontalDivider(color = OneConfigPalette.Divider, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onLaunchBedrock)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF2B313B))
                                    .border(0.8.dp, OneConfigPalette.Border, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                OneClientLogoMark(size = 18.dp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prefs.customNametag,
                                    color = OneConfigPalette.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Bedrock • ${prefs.activeProfile.label}",
                                    color = OneConfigPalette.TextMuted,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Overlay status",
                                tint = OneConfigPalette.TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    VerticalDivider(color = OneConfigPalette.Divider, thickness = 1.dp)

                    // 2. Main Right Content Area
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        // Top Navigation Header Bar: ← → Mods | Search mods... | ✕
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { if (activeMod != null) configuringModId = null },
                                enabled = activeMod != null,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = if (activeMod != null) OneConfigPalette.TextPrimary else OneConfigPalette.TextMuted,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = OneConfigPalette.TextMuted.copy(alpha = 0.6f),
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activeMod?.name ?: activeTab.label,
                                color = OneConfigPalette.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            if (activeTab == OfficialConfigTab.MODS && activeMod == null) {
                                Row(
                                    modifier = Modifier
                                        .width(172.dp)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(OneConfigPalette.InputBg)
                                        .border(0.8.dp, OneConfigPalette.Border, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = OneConfigPalette.TextMuted,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(color = OneConfigPalette.TextPrimary, fontSize = 11.sp),
                                        cursorBrush = SolidColor(accentBlue),
                                        decorationBox = { inner ->
                                            if (searchQuery.isEmpty()) {
                                                Text("Search mods...", color = OneConfigPalette.TextMuted, fontSize = 11.sp)
                                            }
                                            inner()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(searchFocusRequester),
                                    )
                                }
                            }

                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_in_app_menu_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close OneConfig",
                                    tint = OneConfigPalette.TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        // Page Body
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            if (activeMod != null) {
                                ModDetailContent(
                                    mod = activeMod,
                                    prefs = prefs,
                                    maxRefreshRateHz = maxRefreshRateHz,
                                    accentBlue = accentBlue,
                                    onToggleMod = onToggleMod,
                                    onCrosshairStyleChange = onCrosshairStyleChange,
                                    onCrosshairSizeChange = onCrosshairSizeChange,
                                    onShowNametagChange = onShowNametagChange,
                                    onShowWatermarkChange = onShowWatermarkChange,
                                    onShowBottomRightBrandTextChange = onShowBottomRightBrandTextChange,
                                    onUse24HourClockChange = onUse24HourClockChange,
                                    onFpsModeChange = onFpsModeChange,
                                    onCopyVsyncSnippet = onCopyVsyncSnippet,
                                    onOpenHudEditor = onOpenHudEditor,
                                )
                            } else {
                                when (activeTab) {
                                    OfficialConfigTab.MODS -> ModsReferenceGrid(
                                        prefs = prefs,
                                        selectedCategory = selectedCategory,
                                        searchQuery = searchQuery,
                                        accentBlue = accentBlue,
                                        onSelectCategory = { selectedCategory = it },
                                        onToggleMod = onToggleMod,
                                        onConfigureMod = { configuringModId = it },
                                    )
                                    OfficialConfigTab.PROFILES -> Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ModProfile.entries.forEach { profile ->
                                            val active = profile == prefs.activeProfile
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 54.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (active) accentBlue.copy(alpha = 0.16f) else OneConfigPalette.CardTopBg)
                                                    .border(1.dp, if (active) accentBlue else OneConfigPalette.Border, RoundedCornerShape(10.dp))
                                                    .clickable { onSelectProfile(profile) }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(profile.label, color = OneConfigPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text(profile.subtitle, color = OneConfigPalette.TextSecondary, fontSize = 10.5.sp)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(if (active) accentBlue else OneConfigPalette.CardFooterOff)
                                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                                ) {
                                                    Text(
                                                        text = if (active) "ACTIVE" else "USE",
                                                        color = if (active) IceWhite else OneConfigPalette.TextSecondary,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    OfficialConfigTab.KEYBINDS -> Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        KeybindInfoRow("Open / Close OneConfig", "Right Shift", accentBlue)
                                        KeybindInfoRow("Close Active Menu / HUD Editor", "Escape", accentBlue)
                                        KeybindInfoRow("Drag & Snap HUD Modules", "Edit HUD button", accentBlue)
                                        KeybindInfoRow("Touch Fallback Trigger", "Notification bar", accentBlue)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        ConfigToggleRow(
                                            label = "Show Optional Floating Pill",
                                            checked = prefs.showFloatingPill,
                                            accentBlue = accentBlue,
                                            onCheckedChange = onShowFloatingPillChange,
                                        )
                                    }
                                    OfficialConfigTab.THEMES -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("ACCENT COLOR", color = OneConfigPalette.TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OneClientAccent.entries.forEach { acc ->
                                                val selected = acc == prefs.accent
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (selected) Color(acc.primaryHex) else OneConfigPalette.CardTopBg)
                                                        .border(1.dp, if (selected) Color(acc.brightHex) else OneConfigPalette.Border, RoundedCornerShape(8.dp))
                                                        .clickable { onAccentChange(acc) },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(acc.label.substringAfter(" "), color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Text("UI STYLE", color = OneConfigPalette.TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            PolyThemeStyle.entries.forEach { style ->
                                                val selected = style == prefs.themeStyle
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (selected) accentBlue else OneConfigPalette.CardTopBg)
                                                        .border(1.dp, if (selected) accentBlue else OneConfigPalette.Border, RoundedCornerShape(8.dp))
                                                        .clickable { onThemeStyleChange(style) },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(style.label, color = if (selected) IceWhite else OneConfigPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    OfficialConfigTab.PREFERENCES -> Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        ConfigToggleRow("Show Floating Trigger Pill", prefs.showFloatingPill, accentBlue, onShowFloatingPillChange)
                                        ConfigToggleRow("Show Nametag Overlay", prefs.showNametagInOverlay, accentBlue, onShowNametagChange)
                                        ConfigToggleRow("Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, accentBlue, onShowBottomRightBrandTextChange)
                                        ConfigToggleRow("Corner OneClient Logo", prefs.showWatermarkInOverlay, accentBlue, onShowWatermarkChange)
                                        ConfigToggleRow("Use 24-Hour Clock", prefs.use24HourClock, accentBlue, onUse24HourClockChange)
                                        ConfigToggleRow("Snap Pill to Edge", prefs.snapToEdge, accentBlue, onSnapToEdgeChange)
                                        ConfigToggleRow("Lock Pill Position", prefs.lockPosition, accentBlue, onLockPositionChange)
                                        ConfigSliderRow("OVERLAY OPACITY", "${(prefs.pillOpacity * 100).roundToInt()}%", prefs.pillOpacity, 0.35f..1.0f, accentBlue, onOpacityChange)
                                        ConfigSliderRow("HUD MODULE SCALE", "${(prefs.hudScale * 100).roundToInt()}%", prefs.hudScale, 0.75f..1.45f, accentBlue, onHudScaleChange)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 40.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(OneConfigPalette.CardTopBg)
                                                .border(0.9.dp, OneConfigPalette.Border, RoundedCornerShape(8.dp))
                                                .clickable(onClick = onResetAllHudPositions),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("Reset All HUD Module Positions", color = OneConfigPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    OfficialConfigTab.CHANGELOG -> Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        InfoCard("OneConfig Layout Refresh", "Matched reference charcoal-slate sidebar, electric-blue active pills, and multi-column mod card grid.")
                                        InfoCard("In-Game Drag-and-Snap HUD Editor", "Added full-screen Edit HUD editor saving normalized positions across launcher and Bedrock overlay.")
                                        InfoCard("Right Shift Keybind Only", "Floating pill disabled by default. Opt-in Accessibility key filter detects physical Right Shift over Bedrock.")
                                        InfoCard("Engine Status", "${OneConfigNative.engineLabel()} • Companion client only (launches official Minecraft Bedrock).")
                                    }
                                    OfficialConfigTab.FEEDBACK -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        InfoCard(
                                            title = "Companion Client Notice",
                                            body = "This app launches official Minecraft Bedrock Edition and renders optional companion overlays. It does not inject code into Bedrock or replace its internal UI/VSync.",
                                        )
                                        InfoCard(
                                            title = "FPS Uncapper Options Helper",
                                            body = "Current display max: ${maxRefreshRateHz}Hz. Use the FPS Uncapper mod settings card to copy gfx_vsync:0 & gfx_max_framerate:0 for Bedrock options.txt.",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentBlue: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) accentBlue else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) IceWhite else OneConfigPalette.TextSecondary,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (selected) IceWhite else OneConfigPalette.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ModsReferenceGrid(
    prefs: OverlayPreferences,
    selectedCategory: ModCategory,
    searchQuery: String,
    accentBlue: Color,
    onSelectCategory: (ModCategory) -> Unit,
    onToggleMod: (String, Boolean) -> Unit,
    onConfigureMod: (String) -> Unit,
) {
    val filtered = remember(selectedCategory, searchQuery) {
        ModCatalog.allMods.filter { mod ->
            (selectedCategory == ModCategory.ALL || mod.category == selectedCategory) &&
                (searchQuery.isBlank() || mod.name.contains(searchQuery, ignoreCase = true) || mod.badge.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Reference horizontal category chip strip (solid blue "All", dark slate others)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ModCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                val catIcon = when (category) {
                    ModCategory.ALL -> null
                    ModCategory.HUD -> Icons.Rounded.SportsEsports
                    ModCategory.VISUAL -> Icons.Rounded.Visibility
                    ModCategory.CONTROL -> Icons.Rounded.Tune
                }
                Row(
                    modifier = Modifier
                        .heightIn(min = 30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) accentBlue else OneConfigPalette.ChipBg)
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (catIcon != null) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = if (selected) IceWhite else OneConfigPalette.TextSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = category.label,
                        color = if (selected) IceWhite else OneConfigPalette.TextSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Responsive 4-column mod grid matching the screenshot exactly
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val cols = if (maxWidth >= 540.dp) 4 else if (maxWidth >= 380.dp) 3 else 2
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { mod ->
                    val enabled = prefs.enabledMods.contains(mod.id)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .border(
                                width = 0.8.dp,
                                color = if (enabled) accentBlue.copy(alpha = 0.55f) else Color.Transparent,
                                shape = RoundedCornerShape(9.dp),
                            ),
                    ) {
                        // Top thumbnail area (tap to open mod config detail page)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .background(if (enabled) OneConfigPalette.CardTopSelected else OneConfigPalette.CardTopBg)
                                .clickable { onConfigureMod(mod.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (enabled) accentBlue.copy(alpha = 0.22f) else Color(0xFF232830))
                                    .border(
                                        width = 0.8.dp,
                                        color = if (enabled) accentBlue.copy(alpha = 0.65f) else OneConfigPalette.Border,
                                        shape = RoundedCornerShape(7.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = modIconFor(mod.id),
                                    contentDescription = "Configure ${mod.name}",
                                    tint = if (enabled) Color(prefs.accent.brightHex) else OneConfigPalette.TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        // Signature full-width solid blue footer strip when enabled!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 28.dp)
                                .background(if (enabled) accentBlue else OneConfigPalette.CardFooterOff)
                                .clickable { onToggleMod(mod.id, !enabled) }
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mod.name,
                                color = if (enabled) IceWhite else OneConfigPalette.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModDetailContent(
    mod: ModDefinition,
    prefs: OverlayPreferences,
    maxRefreshRateHz: Int,
    accentBlue: Color,
    onToggleMod: (String, Boolean) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit,
    onCrosshairSizeChange: (Float) -> Unit,
    onShowNametagChange: (Boolean) -> Unit,
    onShowWatermarkChange: (Boolean) -> Unit,
    onShowBottomRightBrandTextChange: (Boolean) -> Unit,
    onUse24HourClockChange: (Boolean) -> Unit,
    onFpsModeChange: (FpsTargetMode) -> Unit,
    onCopyVsyncSnippet: () -> Unit,
    onOpenHudEditor: () -> Unit,
) {
    val enabled = prefs.enabledMods.contains(mod.id)
    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(mod.description, color = OneConfigPalette.TextSecondary, fontSize = 11.5.sp)
        ConfigToggleRow("Enable ${mod.name}", enabled, accentBlue) { onToggleMod(mod.id, it) }
        when (mod.id) {
            ModCatalog.MOD_CROSSHAIR -> {
                Text("CROSSHAIR STYLE", color = OneConfigPalette.TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    CrosshairStyle.entries.forEach { style ->
                        val active = style == prefs.crosshairStyle
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (active) accentBlue else OneConfigPalette.CardTopBg)
                                .clickable { onCrosshairStyleChange(style) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(style.label, color = if (active) IceWhite else OneConfigPalette.TextSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                ConfigSliderRow("RETICLE SIZE", "${prefs.crosshairSizeDp.roundToInt()}dp", prefs.crosshairSizeDp, 10f..36f, accentBlue, onCrosshairSizeChange)
            }
            ModCatalog.MOD_FPS_UNCAPPER -> {
                Text("TARGET REFRESH (${maxRefreshRateHz}HZ MAX)", color = OneConfigPalette.TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    FpsTargetMode.entries.forEach { mode ->
                        val active = mode == prefs.fpsTargetMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (active) accentBlue else OneConfigPalette.CardTopBg)
                                .clickable { onFpsModeChange(mode) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(mode.label.replace(" Hz", ""), color = if (active) IceWhite else OneConfigPalette.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentBlue)
                        .clickable(onClick = onCopyVsyncSnippet),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("COPY gfx_vsync:0 & gfx_max_framerate:0", color = IceWhite, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            ModCatalog.MOD_CLOCK -> ConfigToggleRow("24-Hour Format", prefs.use24HourClock, accentBlue, onUse24HourClockChange)
            else -> {
                ConfigToggleRow("Show Nametag Overlay", prefs.showNametagInOverlay, accentBlue, onShowNametagChange)
                ConfigToggleRow("Corner OneClient Logo", prefs.showWatermarkInOverlay, accentBlue, onShowWatermarkChange)
                ConfigToggleRow("Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, accentBlue, onShowBottomRightBrandTextChange)
            }
        }
        if (mod.category == ModCategory.HUD || mod.id == ModCatalog.MOD_KEYSTROKES || mod.id == ModCatalog.MOD_CLOCK || mod.id == ModCatalog.MOD_COMPASS) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentBlue.copy(alpha = 0.16f))
                    .border(0.9.dp, accentBlue, RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenHudEditor),
                contentAlignment = Alignment.Center,
            ) {
                Text("Edit Position on HUD", color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KeybindInfoRow(label: String, keyBadge: String, accentBlue: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(OneConfigPalette.CardTopBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = OneConfigPalette.TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(accentBlue)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(keyBadge, color = IceWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(OneConfigPalette.CardTopBg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(title, color = OneConfigPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(body, color = OneConfigPalette.TextSecondary, fontSize = 10.5.sp)
    }
}

@Composable
private fun PillToggle(checked: Boolean, accentBlue: Color, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 36.dp, height = 20.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) accentBlue else Color(0xFF3E4552))
            .clickable(onClick = onToggle)
            .padding(2.5.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(modifier = Modifier.size(15.dp).clip(CircleShape).background(IceWhite))
    }
}

@Composable
private fun ConfigToggleRow(label: String, checked: Boolean, accentBlue: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(OneConfigPalette.CardTopBg)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = OneConfigPalette.TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        PillToggle(checked = checked, accentBlue = accentBlue, onToggle = { onCheckedChange(!checked) })
    }
}

@Composable
private fun ConfigSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accentBlue: Color,
    onValueChange: (Float) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = OneConfigPalette.TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = IceWhite,
                activeTrackColor = accentBlue,
                inactiveTrackColor = Color(0xFF3A414E),
            ),
        )
        Text(valueText, color = EmeraldActive, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
    }
}
