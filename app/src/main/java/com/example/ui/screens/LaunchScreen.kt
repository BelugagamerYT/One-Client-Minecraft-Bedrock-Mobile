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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FeaturedServers
import com.example.data.LaunchTarget
import com.example.data.ModCatalog
import com.example.data.ModProfile
import com.example.data.ServerPreset
import com.example.ui.LauncherUiState
import com.example.ui.components.OneClientCard
import com.example.ui.components.OneClientLogoLockup
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavyOutlineSubtle
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import java.util.Locale

@Composable
fun LaunchScreen(
    state: LauncherUiState,
    onLaunchNormalGame: () -> Unit,
    onLaunchSingleplayer: () -> Unit,
    onLaunchMultiplayer: () -> Unit,
    onSelectServer: (ServerPreset) -> Unit,
    onJoinServer: (ServerPreset) -> Unit,
    onToggleSystemOverlay: () -> Unit,
    onSelectProfile: (ModProfile) -> Unit,
    onOpenMods: () -> Unit,
    onOpenOverlayTab: () -> Unit,
    onOpenRShiftPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewHeroPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_launcher_hero_1798437123877)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Minimalist OneClient Banner (No player character, calm dark-blue glass)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyOutline),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_launcher_hero_1798437123877,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewHeroPainter,
                        error = previewHeroPainter,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to MidnightBg.copy(alpha = 0.94f),
                                        0.58f to MidnightBg.copy(alpha = 0.72f),
                                        1.0f to MidnightBg.copy(alpha = 0.42f),
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OneClientLogoLockup(logoSize = 36.dp, showSubtitle = true)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    label = if (state.bedrockStatus.isInstalled) {
                                        "MC ${state.bedrockStatus.versionName ?: "BEDROCK"}"
                                    } else "NOT INSTALLED",
                                    dotColor = if (state.bedrockStatus.isInstalled) EmeraldActive else AmberWarn,
                                    containerColor = if (state.bedrockStatus.isInstalled) {
                                        EmeraldContainer.copy(alpha = 0.9f)
                                    } else AmberContainer.copy(alpha = 0.9f),
                                )
                                StatusPill(
                                    label = "${state.prefs.enabledMods.size}/${ModCatalog.allMods.size} MODS",
                                    dotColor = CyanBright,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                                )
                                StatusPill(
                                    label = if (state.isOverlayServiceRunning) "R-SHIFT LIVE"
                                    else com.example.data.OneConfigNative.engineLabel(),
                                    dotColor = if (state.isOverlayServiceRunning) EmeraldActive
                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = NavySurfaceElevated.copy(alpha = 0.9f),
                                )
                            }
                        }

                        // Prominent Singleplayer & Multiplayer buttons matching OneClient style
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MinimalIconAction(
                                icon = Icons.Rounded.PlayArrow,
                                label = "Singleplayer",
                                active = false,
                                highlighted = true,
                                onClick = onLaunchSingleplayer,
                                modifier = Modifier.testTag("hero_singleplayer_button"),
                            )
                            MinimalIconAction(
                                icon = Icons.Rounded.Public,
                                label = "Multiplayer",
                                active = false,
                                onClick = onLaunchMultiplayer,
                                modifier = Modifier.testTag("hero_multiplayer_button"),
                            )
                            MinimalIconAction(
                                icon = Icons.Rounded.Layers,
                                label = if (state.isOverlayServiceRunning) "Stop HUD" else "Overlay",
                                active = state.isOverlayServiceRunning,
                                onClick = onToggleSystemOverlay,
                                modifier = Modifier.testTag("toggle_overlay_button"),
                            )
                        }
                    }
                }
            }
        }

        // Permission reminder (only when needed)
        if (!state.canDrawOverlays) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AmberContainer.copy(alpha = 0.55f))
                        .border(1.dp, AmberWarn.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenOverlayTab)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("overlay_permission_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = AmberWarn,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Allow Display Over Other Apps to float the R-SHIFT menu over Minecraft Bedrock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = AmberWarn,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Main two-column minimalist workspace (Official Servers | Telemetry + Profiles)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Left: Official Featured Bedrock Servers
                OneClientCard(modifier = Modifier.weight(1.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Official Servers",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "BEDROCK PARTNERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FeaturedServers.list.forEach { server ->
                            val selected = server.host == state.prefs.selectedServerHost
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else NavySurfaceElevated.copy(alpha = 0.55f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                        else NavyOutlineSubtle,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { onSelectServer(server) }
                                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                                    .testTag("server_row_${server.name.lowercase().replace(" ", "_")}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldActive)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = server.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = IceWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = server.region,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 8.5.sp,
                                        )
                                    }
                                    Text(
                                        text = "${server.mode} • ${server.host}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 9.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else Color(0xFF1A2946)
                                        )
                                        .clickable { onJoinServer(server) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("join_server_${server.name.lowercase().replace(" ", "_")}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Join ${server.name}",
                                        tint = IceWhite,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "JOIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IceWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Right: Minimal Telemetry + Profiles
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // System Readout
                    OneClientCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "System",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CompactStat(
                                icon = Icons.Rounded.Speed,
                                label = "FPS",
                                value = if (state.telemetry.fps > 0) "${state.telemetry.fps}" else "--",
                                modifier = Modifier.weight(1f),
                            )
                            CompactStat(
                                icon = Icons.Rounded.Memory,
                                label = "RAM",
                                value = if (state.telemetry.totalRamMb > 0) {
                                    String.format(Locale.US, "%.1fG", state.telemetry.usedRamMb / 1024f)
                                } else "--",
                                modifier = Modifier.weight(1f),
                            )
                            CompactStat(
                                icon = Icons.Rounded.BatteryStd,
                                label = "BAT",
                                value = "${state.telemetry.batteryPercent}%",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // OneConfig Profiles
                    OneClientCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "OneConfig",
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "ALL MODS →",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenMods)
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModProfile.entries.forEach { profile ->
                                val active = profile == state.prefs.activeProfile
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primaryContainer
                                            else NavySurfaceElevated.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            1.dp,
                                            if (active) MaterialTheme.colorScheme.primary else NavyOutlineSubtle,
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
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = profile.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "${profile.defaultModIds.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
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

/**
 * Minimalist Windows bottom Launch Dock for normal Minecraft Bedrock Launch,
 * Singleplayer, and Official Server Multiplayer join.
 */
@Composable
fun WindowsLaunchDock(
    state: LauncherUiState,
    onLaunchNormalGame: () -> Unit,
    onLaunchSingleplayer: () -> Unit,
    onLaunchMultiplayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xF8070C17),
        border = BorderStroke(0.8.dp, NavyOutline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.bedrockStatus.isInstalled) {
                        "CLIENT ONLY • LAUNCHES OFFICIAL BEDROCK"
                    } else {
                        "CLIENT ONLY • INSTALL OFFICIAL BEDROCK"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${state.prefs.selectedServerName} • ${state.prefs.selectedServerHost}",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Normal Game LAUNCH button
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onLaunchNormalGame)
                    .padding(horizontal = 16.dp)
                    .testTag("launch_normal_game_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Launch Minecraft Bedrock",
                    tint = IceWhite,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "LAUNCH",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }

            // Quiet Singleplayer button
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavySurfaceElevated)
                    .border(1.dp, NavyOutline, RoundedCornerShape(10.dp))
                    .clickable(onClick = onLaunchSingleplayer)
                    .padding(horizontal = 14.dp)
                    .testTag("launch_singleplayer_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "SINGLEPLAYER",
                    style = MaterialTheme.typography.labelSmall,
                    color = IceWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }

            // Join Official Server / Multiplayer button
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0E2B42))
                    .border(1.dp, CyanBright.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onLaunchMultiplayer)
                    .padding(horizontal = 14.dp)
                    .testTag("launch_multiplayer_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "JOIN ${state.prefs.selectedServerName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanBright,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MinimalIconAction(
    icon: ImageVector,
    label: String,
    active: Boolean,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    active -> EmeraldContainer
                    highlighted -> MaterialTheme.colorScheme.primary
                    else -> Color(0xCC0E182B)
                }
            )
            .border(
                1.dp,
                when {
                    active -> EmeraldActive.copy(alpha = 0.55f)
                    highlighted -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.45f)
                    else -> NavyOutline
                },
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                active -> EmeraldActive
                highlighted -> IceWhite
                else -> MaterialTheme.colorScheme.onPrimaryContainer
            },
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = IceWhite,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompactStat(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NavySurfaceElevated.copy(alpha = 0.65f))
            .border(1.dp, NavyOutlineSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 8.5.sp,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = IceWhite,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
