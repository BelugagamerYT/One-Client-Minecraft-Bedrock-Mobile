package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FpsTargetMode
import com.example.data.ModCatalog
import com.example.data.NametagColor
import com.example.data.NametagRank
import com.example.data.PillLabelStyle
import com.example.ui.LauncherUiState
import com.example.ui.components.MinecraftNametag
import com.example.ui.components.OneClientCard
import com.example.ui.components.OneClientLogoMark
import com.example.ui.components.OneClientToggle
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import kotlin.math.roundToInt

@Composable
fun OverlayScreen(
    state: LauncherUiState,
    onToggleSystemOverlay: () -> Unit,
    onRequestPermission: () -> Unit,
    onToggleInAppPreview: (Boolean) -> Unit,
    onOpenInAppMenu: () -> Unit,
    onOpenHudEditor: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onShowFloatingPillChange: (Boolean) -> Unit,
    onPillLabelChange: (PillLabelStyle) -> Unit,
    onPillOpacityChange: (Float) -> Unit,
    onPillScaleChange: (Float) -> Unit,
    onSnapToEdgeChange: (Boolean) -> Unit,
    onLockPositionChange: (Boolean) -> Unit,
    onAutoStartChange: (Boolean) -> Unit,
    onResetPosition: () -> Unit,
    onNametagChange: (String) -> Unit,
    onNametagRankChange: (NametagRank) -> Unit,
    onNametagColorChange: (NametagColor) -> Unit,
    onShowNametagInOverlayChange: (Boolean) -> Unit,
    onShowWatermarkChange: (Boolean) -> Unit,
    onShowBottomRightBrandTextChange: (Boolean) -> Unit,
    onToggleFpsUncapper: (Boolean) -> Unit,
    onFpsTargetModeChange: (FpsTargetMode) -> Unit,
    onCopyVsyncSnippet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewBackdrop = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_overlay_preview_1798437123909)
    } else null
    var nametagDraft by remember(state.prefs.customNametag) { mutableStateOf(state.prefs.customNametag) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OneConfig HUD",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IceWhite,
                    )
                    Text(
                        text = "Customize the draggable R-SHIFT overlay & custom nametag over Bedrock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    label = if (state.isOverlayServiceRunning) "ACTIVE" else "IDLE",
                    dotColor = if (state.isOverlayServiceRunning) EmeraldActive
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = if (state.isOverlayServiceRunning) EmeraldContainer
                    else NavySurfaceElevated,
                )
            }
        }

        // Visual Stage Preview
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clickable(onClick = onOpenInAppMenu)
                            .testTag("overlay_stage_preview"),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_overlay_preview_1798437123909,
                            contentDescription = stringResource(R.string.cd_overlay_backdrop),
                            placeholder = previewBackdrop,
                            error = previewBackdrop,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MidnightBg.copy(alpha = 0.25f),
                                            MidnightBg.copy(alpha = 0.65f),
                                        )
                                    )
                                )
                        )
                        // Mini sample HUD strip in top-left
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MiniHudChip("FPS", if (state.telemetry.fps > 0) "${state.telemetry.fps}" else "60")
                            MiniHudChip("BAT", "${state.telemetry.batteryPercent}%")
                        }

                        // Live Styled R-SHIFT Pill Preview centered
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .alpha(state.prefs.pillOpacity)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xE60B1426))
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(
                                    horizontal = 16.dp * state.prefs.pillScale,
                                    vertical = 10.dp * state.prefs.pillScale,
                                ),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OneClientLogoMark(size = 20.dp * state.prefs.pillScale)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp * state.prefs.pillScale)
                                        .clip(CircleShape)
                                        .background(EmeraldActive)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = state.prefs.pillLabel.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IceWhite,
                                    fontSize = (13f * state.prefs.pillScale).sp,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${state.prefs.enabledMods.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xB8090E1A))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tap stage to open interactive R-SHIFT menu",
                                style = MaterialTheme.typography.labelSmall,
                                color = IceWhite,
                            )
                        }

                        if (state.prefs.showBottomRightBrandText) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 14.dp, bottom = 10.dp),
                            ) {
                                OneClientLogoMark(size = 20.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ONECLIENT",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite.copy(alpha = 0.9f),
                                    letterSpacing = 2.sp,
                                )
                            }
                        }
                    }

                    // Primary Service CTA Row
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (state.isOverlayServiceRunning) CoralContainer
                                    else MaterialTheme.colorScheme.primary
                                )
                                .border(
                                    1.dp,
                                    if (state.isOverlayServiceRunning) CoralError.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.45f),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable(onClick = onToggleSystemOverlay)
                                .testTag("overlay_primary_toggle_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (state.isOverlayServiceRunning) Icons.Rounded.StopCircle
                                    else Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = if (state.isOverlayServiceRunning) CoralError else IceWhite,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        state.isOverlayServiceRunning -> stringResource(R.string.action_stop_overlay)
                                        state.canDrawOverlays -> stringResource(R.string.action_enable_overlay)
                                        else -> stringResource(R.string.action_grant_permission)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (state.isOverlayServiceRunning) CoralError else IceWhite,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(NavySurfaceElevated)
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenHudEditor)
                                .padding(horizontal = 16.dp)
                                .testTag("open_hud_editor_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenWith,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EDIT HUD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IceWhite,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Permission Card
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.canDrawOverlays) EmeraldContainer else AmberContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.canDrawOverlays) Icons.Rounded.CheckCircle
                            else Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (state.canDrawOverlays) EmeraldActive else AmberWarn,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Display Over Other Apps",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Text(
                            text = if (state.canDrawOverlays) {
                                "Granted • R-SHIFT pill can float over Minecraft Bedrock."
                            } else {
                                "Required to draw the draggable pill outside this app."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!state.canDrawOverlays) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(onClick = onRequestPermission)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "ALLOW",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        // Hardware Right Shift Keybind Service Card
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth(), accentBorder = state.isRightShiftServiceEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.isRightShiftServiceEnabled) EmeraldContainer else AmberContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isRightShiftServiceEnabled) Icons.Rounded.CheckCircle
                            else Icons.Rounded.Keyboard,
                            contentDescription = null,
                            tint = if (state.isRightShiftServiceEnabled) EmeraldActive else AmberWarn,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Right Shift Keybind (In-Game)",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Text(
                            text = if (state.isRightShiftServiceEnabled) {
                                "Active • Press Right Shift anywhere over Bedrock to toggle OneConfig (no screen reading)."
                            } else {
                                "Optional Accessibility key filter to detect physical Right Shift in game. Does not read screen content."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (state.isRightShiftServiceEnabled) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer)
                            .clickable(onClick = onOpenAccessibilitySettings)
                            .padding(horizontal = 12.dp)
                            .testTag("enable_rshift_service_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (state.isRightShiftServiceEnabled) "ENABLED" else "ENABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isRightShiftServiceEnabled) EmeraldActive else MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Custom Nametag Studio
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Custom Nametag",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    MinecraftNametag(
                        name = nametagDraft,
                        rank = state.prefs.nametagRank,
                        color = state.prefs.nametagColor,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = nametagDraft,
                    onValueChange = { value ->
                        val capped = value.take(16)
                        nametagDraft = capped
                        onNametagChange(capped)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nametag_input"),
                    label = { Text("GamerTag / In-Game Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = NavyOutline,
                        focusedContainerColor = NavySurfaceElevated,
                        unfocusedContainerColor = NavySurfaceElevated,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite,
                    ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "RANK PREFIX",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NametagRank.entries.forEach { rank ->
                        val active = rank == state.prefs.nametagRank
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(rank.badgeHex).copy(alpha = 0.25f)
                                    else NavySurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (active) Color(rank.badgeHex) else NavyOutline,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onNametagRankChange(rank) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = rank.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color(rank.badgeHex) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "NAMETAG COLOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    NametagColor.entries.forEach { color ->
                        val selected = color == state.prefs.nametagColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onNametagColorChange(color) }
                                .testTag("nametag_color_${color.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(color.hex))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) IceWhite else NavyOutline,
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OverlayToggleRow(
                    title = "Show Nametag in Overlay HUD",
                    subtitle = "Include your rank & nametag chip on screen in game",
                    checked = state.prefs.showNametagInOverlay,
                    onCheckedChange = onShowNametagInOverlayChange,
                )
                OverlayToggleRow(
                    title = "OneClient Corner Logo Watermark",
                    subtitle = "Float the OneClient badge in the top corner over Bedrock (cannot replace Bedrock's internal icon)",
                    checked = state.prefs.showWatermarkInOverlay,
                    onCheckedChange = onShowWatermarkChange,
                )
                OverlayToggleRow(
                    title = "In-Game & Pause Menu Logo + ONECLIENT",
                    subtitle = "Float your uploaded OneClient logo + large ONECLIENT text over Bedrock gameplay and pause menu",
                    checked = state.prefs.showBottomRightBrandText,
                    onCheckedChange = onShowBottomRightBrandTextChange,
                )
            }
        }

        // FPS Uncapper & Display Refresh Mode Card
        item {
            val uncapEnabled = state.prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)
            OneClientCard(modifier = Modifier.fillMaxWidth(), accentBorder = uncapEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FPS Uncapper & Refresh Mode",
                            style = MaterialTheme.typography.titleLarge,
                            color = IceWhite,
                        )
                        Text(
                            text = "Supported display modes: ${state.supportedRefreshRatesHz.joinToString(" / ") { "${it}Hz" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(
                        label = "${state.maxRefreshRateHz}HZ MAX",
                        dotColor = if (uncapEnabled) EmeraldActive else AmberWarn,
                        containerColor = if (uncapEnabled) EmeraldContainer else AmberContainer,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OverlayToggleRow(
                    title = "Request Max Display Refresh Rate",
                    subtitle = "Uses Android WindowManager preferredRefreshRate on launcher & overlay windows",
                    checked = uncapEnabled,
                    onCheckedChange = onToggleFpsUncapper,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FpsTargetMode.entries.forEach { mode ->
                        val active = mode == state.prefs.fpsTargetMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else NavySurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                    else NavyOutline,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onFpsTargetModeChange(mode) }
                                .testTag("fps_mode_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Android prevents apps from disabling VSync inside Minecraft Bedrock directly. To unlock frames inside official Bedrock, copy these options.txt settings:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onCopyVsyncSnippet)
                        .testTag("copy_vsync_options_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "COPY  gfx_vsync:0  &  gfx_max_framerate:0",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Pill Appearance Customization
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Pill Customization",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite,
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "BADGE LABEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PillLabelStyle.entries.forEach { label ->
                        val active = label == state.prefs.pillLabel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else NavySurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                    else NavyOutline,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { onPillLabelChange(label) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Opacity Slider
                SliderSettingRow(
                    label = "OPACITY",
                    valueText = "${(state.prefs.pillOpacity * 100).roundToInt()}%",
                    value = state.prefs.pillOpacity,
                    range = 0.35f..1.0f,
                    onValueChange = onPillOpacityChange,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Scale Slider
                SliderSettingRow(
                    label = "SCALE",
                    valueText = "${(state.prefs.pillScale * 100).roundToInt()}%",
                    value = state.prefs.pillScale,
                    range = 0.8f..1.35f,
                    onValueChange = onPillScaleChange,
                )
            }
        }

        // Behavior Toggles
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Overlay Behavior",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite,
                )
                Spacer(modifier = Modifier.height(8.dp))

                OverlayToggleRow(
                    title = "Show Floating Trigger Pill",
                    subtitle = "Off by default so OneConfig opens strictly via Right Shift (or notification)",
                    checked = state.prefs.showFloatingPill,
                    onCheckedChange = onShowFloatingPillChange,
                )
                OverlayToggleRow(
                    title = "In-App Draggable Preview",
                    subtitle = "Preview the optional pill inside this launcher",
                    checked = state.isInAppPreviewEnabled,
                    onCheckedChange = onToggleInAppPreview,
                    icon = Icons.Rounded.Visibility,
                )
                OverlayToggleRow(
                    title = "Auto-Start on Launch",
                    subtitle = "Start overlay service automatically when launching Bedrock",
                    checked = state.prefs.autoStartOverlayOnLaunch,
                    onCheckedChange = onAutoStartChange,
                )
                OverlayToggleRow(
                    title = "Snap Pill to Screen Edge",
                    subtitle = "Smoothly dock pill to left or right edge on release",
                    checked = state.prefs.snapToEdge,
                    onCheckedChange = onSnapToEdgeChange,
                )
                OverlayToggleRow(
                    title = "Lock Pill Position",
                    subtitle = "Prevent accidental drags during intense PvP",
                    checked = state.prefs.lockPosition,
                    onCheckedChange = onLockPositionChange,
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavySurfaceElevated)
                        .border(1.dp, NavyOutline, RoundedCornerShape(12.dp))
                        .clickable(onClick = onResetPosition)
                        .testTag("reset_pill_position_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RESET PILL POSITION",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniHudChip(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xC0090E1A))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = "$label ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = IceWhite,
        )
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.onPrimaryContainer,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = NavySurfaceElevated,
            ),
        )
    }
}

@Composable
private fun OverlayToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = IceWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OneClientToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}
