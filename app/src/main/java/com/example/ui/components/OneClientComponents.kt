package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrosshairStyle
import com.example.data.FpsTargetMode
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.ModDefinition
import com.example.data.ModProfile
import com.example.data.OneConfigNative
import com.example.data.OverlayPreferences
import com.example.data.PolyThemeStyle
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LocalOneClientThemeStyle
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.VoidBlack
import kotlin.math.roundToInt

private enum class OneConfigTab(val label: String) {
    GENERAL("General"),
    HUD("HUD"),
    MODS("Mods"),
    PROFILES("Profiles"),
    FPS("FPS"),
}

fun modIconFor(modId: String): ImageVector = when (modId) {
    ModCatalog.MOD_FPS -> Icons.Rounded.Speed
    ModCatalog.MOD_PING -> Icons.Rounded.NetworkCheck
    ModCatalog.MOD_CPS -> Icons.Rounded.TouchApp
    ModCatalog.MOD_SESSION_TIMER -> Icons.Rounded.Timer
    ModCatalog.MOD_BATTERY -> Icons.Rounded.BatteryChargingFull
    ModCatalog.MOD_MEMORY -> Icons.Rounded.Memory
    ModCatalog.MOD_ARMOR -> Icons.Rounded.Shield
    ModCatalog.MOD_REACH -> Icons.Rounded.Straighten
    ModCatalog.MOD_COMBO -> Icons.Rounded.Bolt
    ModCatalog.MOD_CROSSHAIR -> Icons.Rounded.CenterFocusStrong
    ModCatalog.MOD_KEYSTROKES -> Icons.Rounded.Keyboard
    ModCatalog.MOD_CLOCK -> Icons.Rounded.Schedule
    ModCatalog.MOD_FULLBRIGHT -> Icons.Rounded.WbSunny
    ModCatalog.MOD_ZOOM -> Icons.Rounded.ZoomIn
    ModCatalog.MOD_NO_HURT_CAM -> Icons.Rounded.VideocamOff
    ModCatalog.MOD_MOTION_BLUR -> Icons.Rounded.BlurOn
    ModCatalog.MOD_COMPASS -> Icons.Rounded.Explore
    ModCatalog.MOD_KEYBIND_BADGE -> Icons.Rounded.Keyboard
    ModCatalog.MOD_TOGGLE_SPRINT -> Icons.Rounded.DirectionsRun
    ModCatalog.MOD_AUTO_GG -> Icons.Rounded.AutoAwesome
    ModCatalog.MOD_FPS_UNCAPPER -> Icons.Rounded.Speed
    else -> Icons.Rounded.FlashOn
}

@Composable
fun OneClientCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val themeStyle = LocalOneClientThemeStyle.current
    val surfaceAlpha = when (themeStyle) {
        PolyThemeStyle.POLYGLASS -> 0.84f
        PolyThemeStyle.POLYFROST -> 0.98f
        PolyThemeStyle.PIXEL -> 0.96f
    }
    val borderWidth = if (themeStyle == PolyThemeStyle.PIXEL) 1.5.dp else 1.dp
    val borderColor = if (accentBorder) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    } else if (themeStyle == PolyThemeStyle.POLYGLASS) {
        Color(0xFF28416C).copy(alpha = 0.82f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = NavySurface.copy(alpha = surfaceAlpha),
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = if (themeStyle == PolyThemeStyle.POLYGLASS) 3.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    dotColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .border(1.dp, dotColor.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = IceWhite,
            maxLines = 1,
        )
    }
}

@Composable
fun OneClientToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else Color(0xFF1B2A46),
        label = "toggleTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toggleThumb",
    )
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 48.dp)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 26.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                    else NavyOutline,
                    shape = RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(IceWhite)
            )
        }
    }
}

/**
 * Interactive in-app draggable R-SHIFT floating pill & expandable mod menu overlay.
 * Allows immediate testing inside the launcher before granting SYSTEM_ALERT_WINDOW.
 */
@Composable
fun InAppFloatingRShiftOverlay(
    prefs: OverlayPreferences,
    maxRefreshRateHz: Int = 60,
    showPill: Boolean = false,
    isMenuOpen: Boolean,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onToggleMod: (String, Boolean) -> Unit,
    onSelectProfile: (ModProfile) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit = {},
    onShowNametagChange: (Boolean) -> Unit = {},
    onShowWatermarkChange: (Boolean) -> Unit = {},
    onShowBottomRightBrandTextChange: (Boolean) -> Unit = {},
    onSnapToEdgeChange: (Boolean) -> Unit = {},
    onLockPositionChange: (Boolean) -> Unit = {},
    onFpsModeChange: (FpsTargetMode) -> Unit = {},
    onCopyVsyncSnippet: () -> Unit = {},
    onLaunchBedrock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(ModCategory.ALL) }
    var activeConfigTab by remember { mutableStateOf(OneConfigTab.MODS) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val pillWidthPx = with(density) { (114.dp * prefs.pillScale).toPx() }
        val pillHeightPx = with(density) { 48.dp.toPx() }

        var offsetX by remember {
            mutableFloatStateOf((maxWidthPx - pillWidthPx - with(density) { 16.dp.toPx() }).coerceAtLeast(16f))
        }
        var offsetY by remember {
            mutableFloatStateOf((maxHeightPx * 0.62f).coerceIn(100f, (maxHeightPx - pillHeightPx - 120f).coerceAtLeast(100f)))
        }

        // Optional minimalist R-SHIFT preview pill (hidden by default so no floating icon sits over launcher)
        if (showPill) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        offsetX.roundToInt().coerceIn(8, (maxWidthPx - pillWidthPx).toInt().coerceAtLeast(8)),
                        offsetY.roundToInt().coerceIn(48, (maxHeightPx - pillHeightPx - 80).toInt().coerceAtLeast(48)),
                    )
                }
                .pointerInput(prefs.lockPosition, prefs.snapToEdge, maxWidthPx, maxHeightPx) {
                    detectDragGestures(
                        onDragEnd = {
                            if (prefs.snapToEdge && !prefs.lockPosition) {
                                val edgePad = with(density) { 12.dp.toPx() }
                                offsetX = if (offsetX + pillWidthPx / 2f < maxWidthPx / 2f) {
                                    edgePad
                                } else {
                                    (maxWidthPx - pillWidthPx - edgePad).coerceAtLeast(edgePad)
                                }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            if (!prefs.lockPosition) {
                                change.consume()
                                offsetX = (offsetX + dragAmount.x)
                                    .coerceIn(8f, (maxWidthPx - pillWidthPx - 8f).coerceAtLeast(8f))
                                offsetY = (offsetY + dragAmount.y)
                                    .coerceIn(48f, (maxHeightPx - pillHeightPx - 80f).coerceAtLeast(48f))
                            }
                        },
                    )
                }
                .alpha(prefs.pillOpacity.coerceIn(0.35f, 1f))
                .testTag("in_app_rshift_pill")
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary,
                )
                .clip(RoundedCornerShape(50))
                .background(
                    if (isMenuOpen) {
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(Color(0xEB0B1428), Color(0xEB10203E))
                        )
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = if (isMenuOpen) IceWhite else MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(50),
                )
                .clickable(onClick = onToggleMenu)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OneClientLogoMark(size = (20.dp * prefs.pillScale.coerceIn(0.85f, 1.25f)))
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isMenuOpen) IceWhite else EmeraldActive)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = prefs.pillLabel.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    fontSize = (11.5f * prefs.pillScale.coerceIn(0.85f, 1.25f)).sp,
                    maxLines = 1,
                )
                if (!isMenuOpen) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = prefs.enabledMods.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
        }

        // Expandable OneClient Mod Menu Modal
        AnimatedVisibility(
            visible = isMenuOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidBlack.copy(alpha = 0.58f))
                    .clickable(onClick = onCloseMenu),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    FloatingModMenuCard(
                        prefs = prefs,
                        maxRefreshRateHz = maxRefreshRateHz,
                        activeTab = activeConfigTab,
                        onSelectTab = { activeConfigTab = it },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it },
                        onToggleMod = onToggleMod,
                        onSelectProfile = onSelectProfile,
                        onOpacityChange = onOpacityChange,
                        onCrosshairStyleChange = onCrosshairStyleChange,
                        onShowNametagChange = onShowNametagChange,
                        onShowWatermarkChange = onShowWatermarkChange,
                        onShowBottomRightBrandTextChange = onShowBottomRightBrandTextChange,
                        onSnapToEdgeChange = onSnapToEdgeChange,
                        onLockPositionChange = onLockPositionChange,
                        onFpsModeChange = onFpsModeChange,
                        onCopyVsyncSnippet = onCopyVsyncSnippet,
                        onLaunchBedrock = {
                            onCloseMenu()
                            onLaunchBedrock()
                        },
                        onClose = onCloseMenu,
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingModMenuCard(
    prefs: OverlayPreferences,
    maxRefreshRateHz: Int,
    activeTab: OneConfigTab,
    onSelectTab: (OneConfigTab) -> Unit,
    selectedCategory: ModCategory,
    onSelectCategory: (ModCategory) -> Unit,
    onToggleMod: (String, Boolean) -> Unit,
    onSelectProfile: (ModProfile) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit,
    onShowNametagChange: (Boolean) -> Unit,
    onShowWatermarkChange: (Boolean) -> Unit,
    onShowBottomRightBrandTextChange: (Boolean) -> Unit,
    onSnapToEdgeChange: (Boolean) -> Unit,
    onLockPositionChange: (Boolean) -> Unit,
    onFpsModeChange: (FpsTargetMode) -> Unit,
    onCopyVsyncSnippet: () -> Unit,
    onLaunchBedrock: () -> Unit,
    onClose: () -> Unit,
) {
    val filteredMods: List<ModDefinition> = remember(selectedCategory) {
        if (selectedCategory == ModCategory.ALL) ModCatalog.allMods
        else ModCatalog.allMods.filter { it.category == selectedCategory }
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .fillMaxWidth()
            .heightIn(max = 380.dp)
            .clickable(enabled = false) {}
            .testTag("in_app_rshift_menu"),
        shape = MaterialTheme.shapes.large,
        color = Color(0xF5090E1A),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f)),
        shadowElevation = 24.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // OneConfig Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavySurface)
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OneClientLogoMark(size = 28.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ONECONFIG",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite,
                            letterSpacing = 1.sp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    RoundedCornerShape(5.dp),
                                )
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "R-SHIFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 8.5.sp,
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = OneConfigNative.engineLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldActive,
                            fontSize = 8.5.sp,
                        )
                    }
                    Text(
                        text = "${prefs.activeProfile.label} • ${prefs.enabledMods.size}/${ModCatalog.allMods.size} active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.5.sp,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_in_app_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close mod menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Two-Pane OneConfig Body (Left Sidebar | Right Panel)
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // Left OneConfig Sidebar
                Column(
                    modifier = Modifier
                        .width(108.dp)
                        .fillMaxSize()
                        .background(Color(0xEB0A1120))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    OneConfigTab.entries.forEach { tab ->
                        val active = tab == activeTab
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (active) Color(0xFF13223B)
                                    else Color.Transparent
                                )
                                .border(
                                    0.8.dp,
                                    if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    else Color.Transparent,
                                    RoundedCornerShape(7.dp),
                                )
                                .clickable { onSelectTab(tab) }
                                .padding(horizontal = 6.dp)
                                .testTag("oneconfig_tab_${tab.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                        else Color.Transparent
                                    )
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Launch Bedrock CTA pinned at sidebar bottom
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onLaunchBedrock)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Launch Bedrock",
                            tint = IceWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "PLAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Right Content Pane
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(12.dp),
                ) {
                    when (activeTab) {
                        OneConfigTab.GENERAL -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "PILL OPACITY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Slider(
                                        value = prefs.pillOpacity,
                                        onValueChange = onOpacityChange,
                                        valueRange = 0.35f..1.0f,
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            activeTrackColor = MaterialTheme.colorScheme.primary,
                                            inactiveTrackColor = Color(0xFF1B2A46),
                                        ),
                                    )
                                    Text(
                                        text = "${(prefs.pillOpacity * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                QuickToggleRow("Snap Pill to Edge", prefs.snapToEdge, onSnapToEdgeChange)
                                QuickToggleRow("Lock Pill Position", prefs.lockPosition, onLockPositionChange)
                                QuickToggleRow("Show Nametag in HUD", prefs.showNametagInOverlay, onShowNametagChange)
                                QuickToggleRow("Corner OneClient Logo", prefs.showWatermarkInOverlay, onShowWatermarkChange)
                            }
                        }

                        OneConfigTab.HUD -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Nametag Preview",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IceWhite,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MinecraftNametag(
                                        name = prefs.customNametag,
                                        rank = prefs.nametagRank,
                                        color = prefs.nametagColor,
                                        compact = true,
                                    )
                                }
                                QuickToggleRow("Render Nametag Overlay", prefs.showNametagInOverlay, onShowNametagChange)
                                QuickToggleRow("OneClient Corner Logo", prefs.showWatermarkInOverlay, onShowWatermarkChange)
                                QuickToggleRow("Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, onShowBottomRightBrandTextChange)
                                Text(
                                    text = "CROSSHAIR STYLE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    CrosshairStyle.entries.forEach { style ->
                                        val active = style == prefs.crosshairStyle
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (active) MaterialTheme.colorScheme.primary
                                                    else NavySurfaceElevated
                                                )
                                                .border(
                                                    1.dp,
                                                    if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else NavyOutline,
                                                    RoundedCornerShape(8.dp),
                                                )
                                                .clickable { onCrosshairStyleChange(style) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = style.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OneConfigTab.MODS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ModCategory.entries.forEach { category ->
                                    val selected = category == selectedCategory
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 34.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else Color.Transparent
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else NavyOutline,
                                                RoundedCornerShape(7.dp),
                                            )
                                            .clickable { onSelectCategory(category) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = category.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 9.5.sp,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                items(filteredMods, key = { it.id }) { mod ->
                                    val enabled = prefs.enabledMods.contains(mod.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                else NavySurface
                                            )
                                            .border(
                                                1.dp,
                                                if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                                else NavyOutline,
                                                RoundedCornerShape(10.dp),
                                            )
                                            .clickable { onToggleMod(mod.id, !enabled) }
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = modIconFor(mod.id),
                                            contentDescription = null,
                                            tint = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mod.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IceWhite,
                                                fontSize = 12.sp,
                                            )
                                            Text(
                                                text = mod.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 8.5.sp,
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (enabled) MaterialTheme.colorScheme.primary
                                                    else Color(0xFF1B2A46)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = if (enabled) "ON" else "OFF",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (enabled) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 9.5.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OneConfigTab.PROFILES -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModProfile.entries.forEach { profile ->
                                    val active = profile == prefs.activeProfile
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (active) MaterialTheme.colorScheme.primaryContainer
                                                else NavySurface
                                            )
                                            .border(
                                                1.dp,
                                                if (active) MaterialTheme.colorScheme.primary else NavyOutline,
                                                RoundedCornerShape(10.dp),
                                            )
                                            .clickable { onSelectProfile(profile) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = profile.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IceWhite,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = profile.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = if (active) "ACTIVE" else "${profile.defaultModIds.size} MODS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) EmeraldActive
                                            else MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        OneConfigTab.FPS -> {
                            val uncapOn = prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuickToggleRow(
                                    label = "FPS Uncapper (${maxRefreshRateHz}Hz Max)",
                                    checked = uncapOn,
                                    onCheckedChange = { onToggleMod(ModCatalog.MOD_FPS_UNCAPPER, it) },
                                )
                                Text(
                                    text = "DISPLAY REFRESH TARGET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    FpsTargetMode.entries.forEach { mode ->
                                        val active = mode == prefs.fpsTargetMode
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) MaterialTheme.colorScheme.primary else NavySurfaceElevated)
                                                .border(1.dp, if (active) MaterialTheme.colorScheme.onPrimaryContainer else NavyOutline, RoundedCornerShape(8.dp))
                                                .clickable { onFpsModeChange(mode) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = mode.label.replace(" Hz", ""),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 9.5.sp,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Android blocks apps from patching Bedrock VSync directly. Copy the official options.txt keys below:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.5.sp,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .clickable(onClick = onCopyVsyncSnippet),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "COPY gfx_vsync:0 & gfx_max_framerate:0",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IceWhite,
                                        fontWeight = FontWeight.Bold,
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

@Composable
private fun QuickToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(NavySurface)
            .border(1.dp, NavyOutline, RoundedCornerShape(9.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = IceWhite,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(if (checked) MaterialTheme.colorScheme.primary else Color(0xFF1E2D47))
                .padding(2.5.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(IceWhite)
            )
        }
    }
}
