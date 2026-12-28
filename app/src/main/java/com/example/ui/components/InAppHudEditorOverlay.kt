package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HudLayoutDefaults
import com.example.data.HudModuleKeys
import com.example.data.OverlayPreferences
import com.example.data.TelemetrySnapshot
import com.example.overlay.OverlayHudBuilder
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NavyOutline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-screen interactive drag-and-snap HUD Editor inside the launcher.
 * Shares the exact same normalized coordinates as the in-game OverlayService editor.
 */
@Composable
fun InAppHudEditorOverlay(
    prefs: OverlayPreferences,
    telemetry: TelemetrySnapshot,
    onMoveModule: (String, Float, Float) -> Unit,
    onToggleSnap: (Boolean) -> Unit,
    onResetSelected: (String) -> Unit,
    onResetAll: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeKeys = remember(prefs, telemetry) {
        OverlayHudBuilder.getActiveHudKeys(prefs, telemetry)
    }
    var selectedKey by remember { mutableStateOf<String?>(activeKeys.firstOrNull()) }
    var snapCenterX by remember { mutableStateOf(false) }
    var snapCenterY by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val accent = MaterialTheme.colorScheme.onPrimaryContainer

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xB8060A12))
            .testTag("in_app_hud_editor"),
    ) {
        val screenWPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val screenHPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val snapThresholdPx = with(density) { 14.dp.toPx() }

        // Background rule-of-thirds & magnetic center snap grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (!prefs.hudEditorSnap) return@Canvas
            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            val subtle = Color(0x3894B3E0)
            drawLine(subtle, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), strokeWidth = 1.5f, pathEffect = dash)
            drawLine(subtle, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), strokeWidth = 1.5f, pathEffect = dash)
            drawLine(subtle, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), strokeWidth = 1.5f, pathEffect = dash)
            drawLine(subtle, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), strokeWidth = 1.5f, pathEffect = dash)

            val centerXColor = if (snapCenterX) accent else Color(0x6660A5FA)
            val centerYColor = if (snapCenterY) accent else Color(0x6660A5FA)
            drawLine(centerXColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = if (snapCenterX) 2.5f else 1.5f)
            drawLine(centerYColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = if (snapCenterY) 2.5f else 1.5f)
        }

        // Individually draggable HUD modules
        activeKeys.forEach { key ->
            val saved = prefs.hudModulePositions[key] ?: HudLayoutDefaults.defaults[key] ?: return@forEach
            val isSelected = selectedKey == key
            var moduleWidthPx by remember(key) { mutableFloatStateOf(120f) }
            var moduleHeightPx by remember(key) { mutableFloatStateOf(44f) }
            var dragX by remember(key, saved.x, screenWPx) { mutableFloatStateOf(saved.x * screenWPx) }
            var dragY by remember(key, saved.y, screenHPx) { mutableFloatStateOf(saved.y * screenHPx) }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            dragX.roundToInt().coerceIn(0, (screenWPx - moduleWidthPx).toInt().coerceAtLeast(0)),
                            dragY.roundToInt().coerceIn(0, (screenHPx - moduleHeightPx).toInt().coerceAtLeast(0)),
                        )
                    }
                    .onSizeChanged {
                        moduleWidthPx = it.width.toFloat()
                        moduleHeightPx = it.height.toFloat()
                    }
                    .pointerInput(key, prefs.hudEditorSnap, screenWPx, screenHPx) {
                        detectDragGestures(
                            onDragStart = { selectedKey = key },
                            onDragEnd = {
                                snapCenterX = false
                                snapCenterY = false
                                onMoveModule(
                                    key,
                                    (dragX / screenWPx).coerceIn(0f, 0.96f),
                                    (dragY / screenHPx).coerceIn(0f, 0.95f),
                                )
                            },
                            onDragCancel = {
                                snapCenterX = false
                                snapCenterY = false
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                var nx = (dragX + amount.x).coerceIn(0f, (screenWPx - moduleWidthPx).coerceAtLeast(0f))
                                var ny = (dragY + amount.y).coerceIn(0f, (screenHPx - moduleHeightPx).coerceAtLeast(0f))
                                var hitX = false
                                var hitY = false
                                if (prefs.hudEditorSnap) {
                                    val cx = (screenWPx - moduleWidthPx) / 2f
                                    val cy = (screenHPx - moduleHeightPx) / 2f
                                    if (abs(nx - cx) <= snapThresholdPx) {
                                        nx = cx
                                        hitX = true
                                    }
                                    if (abs(ny - cy) <= snapThresholdPx) {
                                        ny = cy
                                        hitY = true
                                    }
                                }
                                snapCenterX = hitX
                                snapCenterY = hitY
                                dragX = nx
                                dragY = ny
                            },
                        )
                    }
                    .clickable { selectedKey = key }
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color(0x1EFFFFFF))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) accent else Color(0x8894B3E0),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(4.dp)
                    .testTag("hud_editor_module_$key"),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HudPreviewChip(key = key, prefs = prefs, telemetry = telemetry)
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = HudLayoutDefaults.displayName(key).uppercase(),
                                color = IceWhite,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Bottom HUD Editor Toolbar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xF5101522),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
            shadowElevation = 18.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (selectedKey != null) "HUD EDITOR • ${HudLayoutDefaults.displayName(selectedKey!!)}"
                    else "HUD EDITOR • Drag any module",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceWhite,
                    fontWeight = FontWeight.Bold,
                )
                EditorButton(
                    label = if (prefs.hudEditorSnap) "SNAP: ON" else "SNAP: OFF",
                    filled = false,
                    tint = if (prefs.hudEditorSnap) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { onToggleSnap(!prefs.hudEditorSnap) },
                )
                if (selectedKey != null) {
                    EditorButton(
                        label = "RESET",
                        filled = false,
                        tint = IceWhite,
                        onClick = { onResetSelected(selectedKey!!) },
                    )
                }
                EditorButton(
                    label = "RESET ALL",
                    filled = false,
                    tint = IceWhite,
                    onClick = onResetAll,
                )
                EditorButton(
                    label = "DONE",
                    filled = true,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onDone,
                    modifier = Modifier.testTag("hud_editor_done_button"),
                )
            }
        }
    }
}

@Composable
private fun HudPreviewChip(
    key: String,
    prefs: OverlayPreferences,
    telemetry: TelemetrySnapshot,
) {
    val scale = prefs.hudScale.coerceIn(0.75f, 1.45f)
    val accent = MaterialTheme.colorScheme.onPrimaryContainer

    when (key) {
        HudModuleKeys.BRAND_TEXT -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
            OneClientLogoMark(size = (26f * scale).dp)
            Spacer(modifier = Modifier.width((8f * scale).dp))
            Text(
                text = "ONECLIENT",
                color = IceWhite.copy(alpha = prefs.pillOpacity.coerceIn(0.45f, 0.96f)),
                fontSize = (20f * scale).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
        }
        HudModuleKeys.KEYSTROKES -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            KeyCap("W", 24f * scale)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                KeyCap("A", 24f * scale)
                KeyCap("S", 24f * scale)
                KeyCap("D", 24f * scale)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                KeyCap("LMB", 37f * scale)
                KeyCap("RMB", 37f * scale)
            }
        }
        else -> {
            val (label, value) = when (key) {
                HudModuleKeys.NAMETAG -> (if (prefs.nametagRank.badgeText.isNotEmpty()) prefs.nametagRank.badgeText else "TAG") to prefs.customNametag
                HudModuleKeys.FPS -> "FPS" to (if (telemetry.fps > 0) "${telemetry.fps}" else "60")
                HudModuleKeys.PING -> "PING" to "24ms"
                HudModuleKeys.CPS -> "CPS" to "0 | 0"
                HudModuleKeys.SESSION_TIMER -> "TIME" to "00:00"
                HudModuleKeys.BATTERY -> "BAT" to "${telemetry.batteryPercent}%"
                HudModuleKeys.MEMORY -> "RAM" to String.format(Locale.US, "%.1fG", telemetry.usedRamMb / 1024f)
                HudModuleKeys.CLOCK -> "CLK" to SimpleDateFormat(if (prefs.use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault()).format(Date())
                HudModuleKeys.COMPASS -> "DIR" to "${telemetry.cardinal} ${telemetry.headingDegrees}°"
                HudModuleKeys.KEYBIND_BADGE -> prefs.pillLabel.label to prefs.activeProfile.label.substringBefore(" ")
                HudModuleKeys.ARMOR -> "ARMOR" to "100%"
                HudModuleKeys.REACH -> "REACH" to "3.00b"
                HudModuleKeys.COMBO -> "COMBO" to "0"
                else -> "MOD" to key
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xC20B0F1A))
                    .border(1.dp, Color(0x66344C78), RoundedCornerShape(7.dp))
                    .padding(horizontal = (8f * scale).dp, vertical = (4f * scale).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = label, color = accent, fontSize = (9f * scale).sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = value, color = IceWhite, fontSize = (10.5f * scale).sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KeyCap(text: String, widthDp: Float) {
    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(width = widthDp.dp, height = 20.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xB80B0F1A))
            .border(0.8.dp, Color(0x66405988), RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = IceWhite, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EditorButton(
    label: String,
    filled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (filled) tint else Color(0xFF192236))
            .border(if (filled) 0.dp else 1.dp, if (filled) Color.Transparent else NavyOutline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (filled) IceWhite else tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
