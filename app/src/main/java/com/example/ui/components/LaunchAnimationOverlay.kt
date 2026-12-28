package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LaunchTarget
import com.example.data.OverlayPreferences
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.VoidBlack
import kotlin.math.roundToInt

/**
 * Full-screen Windows-launcher-style animated launch sequence for Singleplayer & Multiplayer.
 * Automatically calls [onFinished] when the animation reaches 100%.
 */
@Composable
fun LaunchAnimationOverlay(
    target: LaunchTarget?,
    prefs: OverlayPreferences,
    onCancel: () -> Unit,
    onFinished: (LaunchTarget) -> Unit,
) {
    AnimatedVisibility(
        visible = target != null,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(200)),
        modifier = Modifier.fillMaxSize(),
    ) {
        val currentTarget = target ?: return@AnimatedVisibility
        val progress = remember(currentTarget) { Animatable(0f) }

        LaunchedEffect(currentTarget, prefs.reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (prefs.reducedMotion) 450 else 2100,
                    easing = EaseOutCubic,
                ),
            )
            onFinished(currentTarget)
        }

        val infinite = rememberInfiniteTransition(label = "launchAnim")
        val wavePhase = if (prefs.reducedMotion) 0.35f else infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave",
        ).value
        val spinY = if (prefs.reducedMotion) 0f else infinite.animateFloat(
            initialValue = -18f,
            targetValue = 18f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "spin",
        ).value

        val stageText = when (currentTarget) {
            LaunchTarget.NORMAL -> when {
                progress.value < 0.3f -> "Preparing OneClient Launcher…"
                progress.value < 0.65f -> "Syncing ${prefs.enabledMods.size} OneConfig Modules…"
                else -> "Launching Minecraft Bedrock…"
            }
            LaunchTarget.SINGLEPLAYER -> when {
                progress.value < 0.28f -> "Initializing Singleplayer Engine…"
                progress.value < 0.58f -> "Generating Local Voxel Shaders…"
                progress.value < 0.85f -> "Arming ${prefs.enabledMods.size} R-SHIFT HUD Modules…"
                else -> "Opening Minecraft Bedrock…"
            }
            LaunchTarget.MULTIPLAYER -> when {
                progress.value < 0.28f -> "Connecting to Bedrock Network…"
                progress.value < 0.58f -> "Resolving ${prefs.selectedServerName}…"
                progress.value < 0.85f -> "Syncing Nametag [${prefs.customNametag}]…"
                else -> "Joining Multiplayer Session…"
            }
        }

        val accentColor = if (currentTarget == LaunchTarget.MULTIPLAYER) CyanBright else MaterialTheme.colorScheme.primary

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            accentColor.copy(alpha = 0.24f),
                            MidnightBg.copy(alpha = 0.96f),
                            VoidBlack.copy(alpha = 0.98f),
                        ),
                        radius = 1000f,
                    )
                )
                .testTag("launch_animation_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 22.dp)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(24.dp),
                color = NavySurface.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f)),
                shadowElevation = 28.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Window-style mini top row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (currentTarget == LaunchTarget.MULTIPLAYER) {
                                Icons.Rounded.Public
                            } else {
                                Icons.Rounded.Terrain
                            },
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentTarget.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF192944))
                                .clickable(onClick = onCancel),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel launch",
                                tint = IceWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Central Animated Stage (Singleplayer Voxel Grid vs Multiplayer Radar Pulse)
                    Box(
                        modifier = Modifier.size(152.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (currentTarget == LaunchTarget.MULTIPLAYER) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val maxR = size.minDimension / 2f
                                repeat(3) { i ->
                                    val p = (wavePhase + i / 3f) % 1f
                                    drawCircle(
                                        color = accentColor.copy(alpha = (1f - p) * 0.65f),
                                        radius = 28f + (maxR - 28f) * p,
                                        center = center,
                                        style = Stroke(width = 2.5.dp.toPx()),
                                    )
                                }
                            }
                        } else {
                            // Animated 3x3 voxel chunk builder grid
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val grid = 3
                                val cell = 24.dp.toPx()
                                val gap = 6.dp.toPx()
                                val total = grid * cell + (grid - 1) * gap
                                val startX = (size.width - total) / 2f
                                val startY = (size.height - total) / 2f
                                for (row in 0 until grid) {
                                    for (col in 0 until grid) {
                                        val idx = row * grid + col
                                        val active = (progress.value * 11f) >= idx
                                        val pulse = 0.45f + 0.55f * ((wavePhase + idx * 0.11f) % 1f)
                                        drawRoundRect(
                                            color = if (active) accentColor.copy(alpha = 0.22f + pulse * 0.28f)
                                            else Color(0xFF131F36),
                                            topLeft = Offset(startX + col * (cell + gap), startY + row * (cell + gap)),
                                            size = androidx.compose.ui.geometry.Size(cell, cell),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()),
                                        )
                                    }
                                }
                            }
                        }

                        OneClientLogoMark(
                            size = 64.dp,
                            modifier = Modifier.graphicsLayer {
                                rotationY = spinY
                                cameraDistance = 12f * density
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Floating player nametag preview during launch
                    MinecraftNametag(
                        name = prefs.customNametag,
                        rank = prefs.nametagRank,
                        color = prefs.nametagColor,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stageText,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        maxLines = 1,
                    )

                    if (currentTarget == LaunchTarget.MULTIPLAYER) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldActive)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${prefs.selectedServerHost}:${prefs.selectedServerPort}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Sleek progress bar
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF16233B))
                                .border(1.dp, NavyOutline, RoundedCornerShape(50)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.value.coerceIn(0.02f, 1f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                CyanBright,
                                            )
                                        )
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "ONECLIENT v2.6.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${(progress.value * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF15223A))
                            .border(1.dp, NavyOutline, RoundedCornerShape(10.dp))
                            .clickable(onClick = onCancel)
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "CANCEL",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceWhite,
                        )
                    }
                }
            }
        }
    }
}
