package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ViewAgenda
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeaturedServers
import com.example.data.ModCatalog
import com.example.data.ModProfile
import com.example.data.OneConfigNative
import com.example.data.ServerPreset
import com.example.ui.LauncherUiState
import com.example.ui.components.OneClientCard
import com.example.ui.components.StatusPill
import com.example.ui.components.modIconFor
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavyOutlineSubtle
import com.example.ui.theme.NavySurfaceElevated

/**
 * OneLauncher-style Clusters screen managing isolated Bedrock mod profiles
 * backed by the OneConfig C++ engine specification.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClustersScreen(
    state: LauncherUiState,
    onActivateCluster: (ModProfile) -> Unit,
    onLaunchCluster: (ModProfile) -> Unit,
    onOpenBrowser: () -> Unit,
    onJoinServer: (ServerPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Clusters",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IceWhite,
                    )
                    Text(
                        text = "Switch pre-configured OneConfig Bedrock bundles synced with your R-SHIFT menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    label = OneConfigNative.engineLabel(),
                    dotColor = CyanBright,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }
        }

        items(ModProfile.entries, key = { it.id }) { profile ->
            val active = profile == state.prefs.activeProfile
            val bundledMods = ModCatalog.allMods.filter { profile.defaultModIds.contains(it.id) }
            val clusterVersion = state.bedrockStatus.versionName ?: "Bedrock"

            OneClientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cluster_card_${profile.id}"),
                accentBorder = active,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer
                                else NavySurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else NavyOutline,
                                MaterialTheme.shapes.small,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewAgenda,
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = profile.label,
                                style = MaterialTheme.typography.titleLarge,
                                color = IceWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            if (active) {
                                StatusPill(
                                    label = "ACTIVE",
                                    dotColor = EmeraldActive,
                                    containerColor = EmeraldContainer,
                                )
                            }
                        }
                        Text(
                            text = "MC $clusterVersion • ${profile.defaultModIds.size} bundled modules • ${profile.subtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Activate button
                    if (!active) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(NavySurfaceElevated)
                                .border(1.dp, NavyOutline, MaterialTheme.shapes.small)
                                .clickable { onActivateCluster(profile) }
                                .padding(horizontal = 14.dp)
                                .testTag("activate_cluster_${profile.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Activate ${profile.label}",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "USE",
                                style = MaterialTheme.typography.labelMedium,
                                color = IceWhite,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // Play Cluster button (Launches Bedrock with this profile active)
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { onLaunchCluster(profile) }
                            .padding(horizontal = 16.dp)
                            .testTag("launch_cluster_${profile.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Launch ${profile.label}",
                            tint = IceWhite,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PLAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = IceWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    bundledMods.forEach { mod ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceElevated.copy(alpha = 0.72f))
                                .border(1.dp, NavyOutlineSubtle, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = modIconFor(mod.id),
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = mod.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = IceWhite,
                                fontSize = 10.sp,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .heightIn(min = 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Transparent)
                            .border(1.dp, NavyOutline, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenBrowser)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "EDIT IN BROWSER →",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 9.5.sp,
                        )
                    }
                }
            }
        }

        // Quick Official Bedrock Server Join strip
        item {
            OneClientCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Dns,
                        contentDescription = null,
                        tint = CyanBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Quick Join Official Servers",
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "PORT 19132",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FeaturedServers.list.forEach { server ->
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(NavySurfaceElevated)
                                .border(1.dp, NavyOutline, MaterialTheme.shapes.small)
                                .clickable { onJoinServer(server) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldActive)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = server.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = IceWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}
