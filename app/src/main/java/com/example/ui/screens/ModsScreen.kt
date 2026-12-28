package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CrosshairStyle
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.ModDefinition
import com.example.data.ModProfile
import com.example.ui.LauncherUiState
import com.example.ui.components.OneClientCard
import com.example.ui.components.OneClientToggle
import com.example.ui.components.StatusPill
import com.example.ui.components.modIconFor
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import kotlin.math.roundToInt

@Composable
fun ModsScreen(
    state: LauncherUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ModCategory) -> Unit,
    onToggleMod: (String, Boolean) -> Unit,
    onSelectProfile: (ModProfile) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit,
    onCrosshairSizeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredMods = remember(state.selectedModCategory, state.modSearchQuery) {
        val query = state.modSearchQuery.trim().lowercase()
        ModCatalog.allMods.filter { mod ->
            val catMatch = state.selectedModCategory == ModCategory.ALL || mod.category == state.selectedModCategory
            val queryMatch = query.isEmpty() ||
                mod.name.lowercase().contains(query) ||
                mod.description.lowercase().contains(query) ||
                mod.badge.lowercase().contains(query)
            catMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mod Browser",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IceWhite,
                    )
                    Text(
                        text = "All 21 OneConfig modules synced live to your R-SHIFT menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    label = "${state.prefs.enabledMods.size}/${ModCatalog.allMods.size} ON",
                    dotColor = EmeraldActive,
                    containerColor = EmeraldContainer,
                )
            }
        }

        // Search Field
        item {
            OutlinedTextField(
                value = state.modSearchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mods_search_input"),
                placeholder = {
                    Text(
                        text = "Search FPS, Crosshair, Compass…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                },
                trailingIcon = {
                    if (state.modSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = NavyOutline,
                    focusedContainerColor = NavySurface,
                    unfocusedContainerColor = NavySurface,
                    focusedTextColor = IceWhite,
                    unfocusedTextColor = IceWhite,
                ),
            )
        }

        // Profile Presets
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModProfile.entries.forEach { profile ->
                    val selected = state.prefs.activeProfile == profile
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else NavySurface
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else NavyOutline,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { onSelectProfile(profile) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = profile.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Category Filter Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModCategory.entries.forEach { category ->
                    val selected = category == state.selectedModCategory
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else NavyOutline,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { onSelectCategory(category) }
                            .testTag("category_chip_${category.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (filteredMods.isEmpty()) {
            item {
                OneClientCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No matching modules",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Text(
                            text = "Try a different keyword or switch back to All.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredMods, key = { it.id }) { mod ->
                val enabled = state.prefs.enabledMods.contains(mod.id)
                ModItemCard(
                    mod = mod,
                    enabled = enabled,
                    crosshairStyle = state.prefs.crosshairStyle,
                    crosshairSizeDp = state.prefs.crosshairSizeDp,
                    onToggle = { onToggleMod(mod.id, it) },
                    onCrosshairStyleChange = onCrosshairStyleChange,
                    onCrosshairSizeChange = onCrosshairSizeChange,
                )
            }
        }
    }
}

@Composable
private fun ModItemCard(
    mod: ModDefinition,
    enabled: Boolean,
    crosshairStyle: CrosshairStyle,
    crosshairSizeDp: Float,
    onToggle: (Boolean) -> Unit,
    onCrosshairStyleChange: (CrosshairStyle) -> Unit,
    onCrosshairSizeChange: (Float) -> Unit,
) {
    OneClientCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mod_card_${mod.id}"),
        accentBorder = enabled,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (enabled) MaterialTheme.colorScheme.primaryContainer
                        else NavySurfaceElevated
                    )
                    .border(
                        1.dp,
                        if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        else NavyOutline,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = modIconFor(mod.id),
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mod.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (enabled) EmeraldContainer else NavySurfaceElevated
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = mod.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (enabled) EmeraldActive
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = mod.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OneClientToggle(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("mod_toggle_${mod.id}"),
            )
        }

        // Inline Reticle Customizer for Custom Crosshair module
        AnimatedVisibility(visible = mod.supportsCrosshairConfig && enabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavySurfaceElevated)
                    .border(1.dp, NavyOutline, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Reticle Style",
                        style = MaterialTheme.typography.titleSmall,
                        color = IceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    CrosshairPreviewBox(
                        style = crosshairStyle,
                        sizeDp = crosshairSizeDp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CrosshairStyle.entries.forEach { style ->
                        val active = style == crosshairStyle
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else NavySurface
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                    else NavyOutline,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onCrosshairStyleChange(style) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SIZE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = crosshairSizeDp,
                        onValueChange = onCrosshairSizeChange,
                        valueRange = 10f..36f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color(0xFF0E1729),
                        ),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${crosshairSizeDp.roundToInt()}dp",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrosshairPreviewBox(
    style: CrosshairStyle,
    sizeDp: Float,
    color: Color,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF090E1A))
            .border(1.dp, NavyOutline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(36.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val half = ((sizeDp / 36f) * (size.minDimension * 0.42f)).coerceIn(4f, size.minDimension * 0.44f)
            val gap = 3.dp.toPx()
            val stroke = 2.dp.toPx()

            when (style) {
                CrosshairStyle.PLUS -> {
                    drawLine(color, Offset(cx - half, cy), Offset(cx - gap, cy), stroke, StrokeCap.Round)
                    drawLine(color, Offset(cx + gap, cy), Offset(cx + half, cy), stroke, StrokeCap.Round)
                    drawLine(color, Offset(cx, cy - half), Offset(cx, cy - gap), stroke, StrokeCap.Round)
                    drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + half), stroke, StrokeCap.Round)
                    drawCircle(color, radius = 1.6.dp.toPx(), center = Offset(cx, cy))
                }
                CrosshairStyle.DOT -> {
                    drawCircle(color, radius = (half * 0.35f).coerceIn(2.5.dp.toPx(), 6.dp.toPx()), center = Offset(cx, cy))
                }
                CrosshairStyle.T_SHAPE -> {
                    drawLine(color, Offset(cx - half, cy), Offset(cx - gap, cy), stroke, StrokeCap.Round)
                    drawLine(color, Offset(cx + gap, cy), Offset(cx + half, cy), stroke, StrokeCap.Round)
                    drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + half), stroke, StrokeCap.Round)
                    drawCircle(color, radius = 1.4.dp.toPx(), center = Offset(cx, cy))
                }
                CrosshairStyle.CIRCLE -> {
                    drawCircle(color, radius = half * 0.78f, center = Offset(cx, cy), style = Stroke(width = stroke))
                    drawCircle(color, radius = 1.4.dp.toPx(), center = Offset(cx, cy))
                }
            }
        }
    }
}
