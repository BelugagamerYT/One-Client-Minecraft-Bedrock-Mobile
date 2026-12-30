package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Android adaptation of the official OneLauncher home composition.
 * Layout references: app_navbar.rs, view/app/home/index.rs,
 * active_cluster_panel.rs and recents_row.rs in Polyfrost/OneLauncher.
 * Desktop Freya widgets and Java Edition services require native Android/Bedrock ports.
 */
@Composable
fun OneLauncherHomeScreen(
    bedrockVersion: String?,
    installed: Boolean,
    onPlay: () -> Unit,
    onOpenVersions: () -> Unit,
    onOpenMods: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selected by remember { mutableStateOf("Home") }
    val page = Color(0xFF11171C)
    val elevated = Color(0xFF171F24)
    val card = Color(0xFF1A2229)
    val component = Color(0xFF1E262B)
    val line = Color(0x2EFFFFFF)
    val fg = Color(0xFFD5DBFF)
    val muted = Color(0xFF9299A8)
    val accent = Color(0xFF2B4BFF)
    val version = bedrockVersion ?: if (installed) "Bedrock Edition" else "Not installed"

    Column(Modifier.fillMaxSize().background(page)) {
        // OneLauncher's navbar: wordmark, Home / Versions / Browse, account control.
        Row(
            Modifier.fillMaxWidth().height(64.dp).background(page.copy(alpha = .96f)).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ONECLIENT", color = fg, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Spacer(Modifier.width(16.dp))
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeNavLink("Home", selected == "Home", elevated, line, fg, muted) { selected = "Home" }
                HomeNavLink("Versions", selected == "Versions", elevated, line, fg, muted) {
                    selected = "Versions"; onOpenVersions()
                }
                HomeNavLink("Browse", selected == "Browse", elevated, line, fg, muted) {
                    selected = "Browse"; onOpenMods()
                }
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(38.dp).clip(CircleShape).background(component).border(1.dp, line, CircleShape)
            ) {
                Icon(Icons.Rounded.Person, "Account and settings", tint = fg)
            }
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Active-instance hero, following ActiveClusterPanel's title / subtitle / launch hierarchy.
            Box(
                Modifier.fillMaxWidth().heightIn(min = 340.dp, max = 430.dp).padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF263B4B), Color(0xFF1A2B36), Color(0xFF111B22), page)))
                    .border(1.dp, line, RoundedCornerShape(12.dp))
            ) {
                Box(
                    Modifier.fillMaxWidth().height(210.dp).align(Alignment.TopCenter)
                        .background(Brush.radialGradient(listOf(Color(0x553D6B83), Color.Transparent), radius = 620f))
                )
                Column(
                    Modifier.align(Alignment.CenterStart).fillMaxWidth().padding(horizontal = 26.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text("MINECRAFT BEDROCK", color = Color(0xFFB5C5D2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("OneClient", color = Color.White, fontSize = 42.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Spacer(Modifier.height(5.dp))
                    Text(version, color = Color(0xFFB7C4CF), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlay, enabled = installed, shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White,
                                disabledContainerColor = Color(0xFF303944), disabledContentColor = muted),
                            contentPadding = PaddingValues(horizontal = 25.dp, vertical = 13.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Play", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenSettings, shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, Color(0x66D5DBFF)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, "Settings", tint = fg, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Surface(
                    Modifier.align(Alignment.BottomStart).padding(start = 22.dp, bottom = 18.dp),
                    color = Color(0x3311171C), shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, Color(0x26FFFFFF))
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(if (installed) Color(0xFF4CC38A) else Color(0xFFDBA44B)))
                        Spacer(Modifier.width(7.dp))
                        Text(if (installed) "Ready to launch" else "Minecraft not detected", color = Color(0xFFC5D0D8), fontSize = 10.sp)
                    }
                }
            }

            // OneLauncher's recent-instance card row, adapted to the Bedrock installation.
            Column(Modifier.fillMaxWidth().padding(top = 23.dp, bottom = 26.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent instances", color = fg, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onOpenVersions, contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Text("View all", color = Color(0xFF9EACFF), fontSize = 12.sp)
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF9EACFF), modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        Modifier.width(270.dp).height(148.dp).clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF293D4B), card)))
                            .border(1.dp, line, RoundedCornerShape(12.dp)).clickable(onClick = onPlay).padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(color = accent.copy(alpha = .18f), shape = RoundedCornerShape(5.dp)) {
                            Text("ACTIVE", color = Color(0xFFB8C4FF), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
                        }
                        Column {
                            Text("Minecraft Bedrock", color = fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(3.dp))
                            Text(version, color = muted, fontSize = 11.sp)
                        }
                    }
                    Column(
                        Modifier.width(150.dp).height(148.dp).clip(RoundedCornerShape(12.dp)).background(elevated)
                            .border(1.dp, line, RoundedCornerShape(12.dp)).clickable(onClick = onOpenVersions).padding(14.dp),
                        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CloudDownload, null, tint = muted, modifier = Modifier.size(25.dp))
                        Spacer(Modifier.height(9.dp))
                        Text("Browse", color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Versions", color = muted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNavLink(
    label: String, selected: Boolean, elevated: Color, line: Color, fg: Color, muted: Color, onClick: () -> Unit
) {
    Box(
        Modifier.clip(RoundedCornerShape(9.dp)).background(if (selected) elevated else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, line, RoundedCornerShape(9.dp)) else Modifier)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) fg else muted, fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
    }
}
