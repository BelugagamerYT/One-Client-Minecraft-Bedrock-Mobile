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
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherTab
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.VoidBlack

private data class TourStep(
    val badge: String,
    val title: String,
    val body: String,
    val highlight: String,
    val icon: ImageVector,
    val targetTab: LauncherTab,
)

private val tourSteps = listOf(
    TourStep(
        badge = "CLIENT ONLY",
        title = "Welcome to OneClient Launcher",
        body = "This app is a companion client and launcher only — not a copy of Minecraft. It launches the official Minecraft Bedrock Edition installed on your device.",
        highlight = "Requires official Minecraft Bedrock (com.mojang.minecraftpe)",
        icon = Icons.Rounded.VerifiedUser,
        targetTab = LauncherTab.HOME,
    ),
    TourStep(
        badge = "PLAY & SERVERS",
        title = "Launch Bedrock or Join Servers",
        body = "Use the bottom LAUNCH button to start normal Minecraft Bedrock, SINGLEPLAYER for local worlds, or JOIN for official partner servers like The Hive and CubeCraft.",
        highlight = "The Hive • CubeCraft • Lifeboat • Mineville • Galaxite",
        icon = Icons.Rounded.RocketLaunch,
        targetTab = LauncherTab.HOME,
    ),
    TourStep(
        badge = "CLUSTERS & BROWSER",
        title = "Clusters & 21 OneConfig Mods",
        body = "Switch between PvP Ready, Survival Clean, and Creator HUD clusters in one tap. Open Browser to toggle all 21 overlay modules including FPS Uncapper and crosshair.",
        highlight = "Synced to your floating overlay in real time",
        icon = Icons.Rounded.Extension,
        targetTab = LauncherTab.CLUSTERS,
    ),
    TourStep(
        badge = "R-SHIFT OVERLAY",
        title = "Floating Menu & Custom Nametag",
        body = "Grant Display Over Other Apps in the HUD tab to float the draggable R-SHIFT pill over real Minecraft Bedrock. Tap it anytime to open the two-pane OneConfig menu.",
        highlight = "Non-intrusive overlay • Does not modify game files",
        icon = Icons.Rounded.Layers,
        targetTab = LauncherTab.HUD,
    ),
)

/**
 * First-launch guided tour styled after OneClient / OneLauncher.
 * Walks the user through the client-only launcher workflow and navigates tabs as steps change.
 */
@Composable
fun WelcomeTourOverlay(
    visible: Boolean,
    reducedMotion: Boolean,
    onStepNavigate: (LauncherTab) -> Unit,
    onFinish: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.94f),
        exit = if (reducedMotion) fadeOut() else fadeOut() + scaleOut(targetScale = 0.95f),
        modifier = Modifier.fillMaxSize(),
    ) {
        var stepIndex by remember { mutableIntStateOf(0) }
        val step = tourSteps[stepIndex]
        val isFirst = stepIndex == 0
        val isLast = stepIndex == tourSteps.lastIndex

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            MidnightBg.copy(alpha = 0.88f),
                            VoidBlack.copy(alpha = 0.94f),
                        ),
                        radius = 1100f,
                    )
                )
                .clickable(enabled = false) {}
                .testTag("welcome_tour_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = MaterialTheme.shapes.large,
                color = NavySurface.copy(alpha = 0.97f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                shadowElevation = 28.dp,
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Header row: logo + step badge + skip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OneClientLogoMark(size = 30.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "QUICK TOUR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isFirst) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = step.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFirst) EmeraldActive else CyanBright,
                                        fontSize = 8.5.sp,
                                    )
                                }
                            }
                            Text(
                                text = "Step ${stepIndex + 1} of ${tourSteps.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onFinish)
                                .padding(horizontal = 12.dp)
                                .testTag("tour_skip_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "SKIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    // Body card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(NavySurfaceElevated.copy(alpha = 0.72f))
                            .border(1.dp, NavyOutline, MaterialTheme.shapes.medium)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(
                                    if (isFirst) EmeraldContainer
                                    else MaterialTheme.colorScheme.primaryContainer
                                )
                                .border(
                                    1.dp,
                                    if (isFirst) EmeraldActive.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    MaterialTheme.shapes.small,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = if (isFirst) EmeraldActive else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = IceWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = step.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0B1324))
                                    .border(1.dp, NavyOutline, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (stepIndex == 1) Icons.Rounded.Dns else Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (isFirst) EmeraldActive else CyanBright,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = step.highlight,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceWhite,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }

                    // Footer: progress dots + Back / Next (or Finish)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            tourSteps.forEachIndexed { idx, _ ->
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (idx == stepIndex) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (idx == stepIndex) MaterialTheme.colorScheme.primary
                                            else NavyOutline
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        if (!isFirst) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavySurfaceElevated)
                                    .border(1.dp, NavyOutline, RoundedCornerShape(10.dp))
                                    .clickable {
                                        val prev = stepIndex - 1
                                        stepIndex = prev
                                        onStepNavigate(tourSteps[prev].targetTab)
                                    }
                                    .padding(horizontal = 16.dp)
                                    .testTag("tour_back_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "BACK",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IceWhite,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    if (isLast) {
                                        onStepNavigate(LauncherTab.HOME)
                                        onFinish()
                                    } else {
                                        val next = stepIndex + 1
                                        stepIndex = next
                                        onStepNavigate(tourSteps[next].targetTab)
                                    }
                                }
                                .padding(horizontal = 20.dp)
                                .testTag(if (isLast) "tour_finish_button" else "tour_next_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isLast) "GET STARTED" else "NEXT",
                                style = MaterialTheme.typography.labelMedium,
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
