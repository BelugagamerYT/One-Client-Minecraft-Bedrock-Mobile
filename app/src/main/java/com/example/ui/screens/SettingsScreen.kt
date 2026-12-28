package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LaunchMode
import com.example.data.OneClientAccent
import com.example.data.OneConfigNative
import com.example.data.PolyThemeStyle
import com.example.ui.LauncherUiState
import com.example.ui.components.OneClientCard
import com.example.ui.components.OneClientToggle
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurfaceElevated

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onAccentChange: (OneClientAccent) -> Unit,
    onThemeStyleChange: (PolyThemeStyle) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onLaunchModeChange: (LaunchMode) -> Unit,
    onClockFormatChange: (Boolean) -> Unit,
    onRefreshStatus: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onReplayTour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = IceWhite,
                )
                Text(
                    text = "Tune your OneClient dark-blue theme and Bedrock launcher config.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Accent Theme Picker
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OneClient Accent",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceWhite,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OneClientAccent.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { accent ->
                                val selected = accent == state.prefs.accent
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else NavySurfaceElevated
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) Color(accent.brightHex) else NavyOutline,
                                            RoundedCornerShape(14.dp),
                                        )
                                        .clickable { onAccentChange(accent) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("accent_option_${accent.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(accent.primaryHex))
                                            .border(1.5.dp, IceWhite.copy(alpha = 0.65f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = IceWhite,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = accent.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IceWhite,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "THEME STYLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PolyThemeStyle.entries.forEach { style ->
                        val active = style == state.prefs.themeStyle
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else NavySurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else NavyOutline,
                                    MaterialTheme.shapes.small,
                                )
                                .clickable { onThemeStyleChange(style) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("theme_style_${style.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = IceWhite,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Text(
                                text = if (active) "Active" else "Style",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reduced Motion",
                            style = MaterialTheme.typography.titleSmall,
                            color = IceWhite,
                        )
                        Text(
                            text = "Minimize launch animation motion (OneConfig accessibility)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OneClientToggle(
                        checked = state.prefs.reducedMotion,
                        onCheckedChange = onReducedMotionChange,
                        modifier = Modifier.testTag("reduced_motion_toggle"),
                    )
                }
            }
        }

        // Launch Configuration
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Launch Mode",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceWhite,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LaunchMode.entries.forEach { mode ->
                    val selected = mode == state.prefs.launchMode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                else NavySurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else NavyOutline,
                                RoundedCornerShape(14.dp),
                            )
                            .clickable { onLaunchModeChange(mode) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = IceWhite,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "24-Hour HUD Clock",
                            style = MaterialTheme.typography.titleSmall,
                            color = IceWhite,
                        )
                        Text(
                            text = "Format System Clock mod as HH:mm instead of 12-hour",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OneClientToggle(
                        checked = state.prefs.use24HourClock,
                        onCheckedChange = onClockFormatChange,
                    )
                }
            }
        }

        // Bedrock Package Diagnostics
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Bedrock Diagnostics",
                        style = MaterialTheme.typography.titleLarge,
                        color = IceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(
                        label = if (state.bedrockStatus.isInstalled) "FOUND" else "MISSING",
                        dotColor = if (state.bedrockStatus.isInstalled) EmeraldActive else AmberWarn,
                        containerColor = if (state.bedrockStatus.isInstalled) EmeraldContainer else AmberContainer,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                DiagRow("Package", state.bedrockStatus.packageName)
                DiagRow("Version", state.bedrockStatus.versionName ?: "Not Installed")
                DiagRow(
                    "Overlay Permission",
                    if (state.canDrawOverlays) "Granted" else "Not Granted",
                )
                DiagRow(
                    "Notifications",
                    if (state.hasNotificationPermission) "Allowed" else "Needed for FGS banner",
                )
                DiagRow("OneConfig Engine", OneConfigNative.engineLabel())

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavySurfaceElevated)
                            .border(1.dp, NavyOutline, RoundedCornerShape(12.dp))
                            .clickable(onClick = onRefreshStatus),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RESCAN",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceWhite,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable(onClick = onOpenPlayStore),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PLAY STORE",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceWhite,
                        )
                    }
                }

                if (!state.hasNotificationPermission) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberContainer)
                            .border(1.dp, AmberWarn.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onRequestNotificationPermission),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = AmberWarn,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ALLOW OVERLAY NOTIFICATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceWhite,
                        )
                    }
                }
            }
        }

        // Transparency & Policy Note + Replay Tour
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = EmeraldActive,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Client Only — Not a Fake Copy of Minecraft",
                            style = MaterialTheme.typography.titleSmall,
                            color = IceWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "This launcher is a companion client only. It launches the official Minecraft Bedrock app (com.mojang.minecraftpe) installed on your device and renders non-intrusive Android overlay HUDs. It is not a copy or modified version of Minecraft, and does not patch binaries or game memory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .clickable(onClick = onReplayTour)
                                .padding(horizontal = 14.dp)
                                .testTag("replay_tour_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "REPLAY QUICK TOUR",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = IceWhite,
        )
    }
}
