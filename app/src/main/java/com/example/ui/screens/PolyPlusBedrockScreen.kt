package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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

/** Android/Bedrock Compose port of the GPL-3.0 PolyPlus main-menu structure.
 * Java Edition screen hooks are not imported; Bedrock actions are supplied by the launcher.
 */
@Composable
fun PolyPlusBedrockScreen(
    bedrockVersion: String?, installed: Boolean,
    onPlay: () -> Unit, onSingleplayer: () -> Unit, onMultiplayer: () -> Unit,
    onOpenMods: () -> Unit, onOpenSettings: () -> Unit,
) {
    var page by remember { mutableStateOf("Play") }
    val pages = listOf("Play", "Wardrobe", "Marketplace", "Social", "Stats", "News")
    val blue = Color(0xFF398BFF)
    val panel = Color(0xE9142035)
    Row(
        Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF07111F), Color(0xFF0D1D32), Color(0xFF081321)))).padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.width(142.dp).fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(panel).border(1.dp, Color(0xFF263B56), RoundedCornerShape(18.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("POLYPLUS", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(10.dp))
            HorizontalDivider(color = Color(0xFF2B405A))
            pages.forEach { item ->
                val selected = page == item
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (selected) blue.copy(alpha = .22f) else Color.Transparent).clickable { page = item }.padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(when(item) {
                        "Play" -> Icons.Rounded.PlayArrow
                        "Wardrobe" -> Icons.Rounded.Checkroom
                        "Marketplace" -> Icons.Rounded.Storefront
                        "Social" -> Icons.Rounded.Groups
                        "Stats" -> Icons.Rounded.BarChart
                        else -> Icons.Rounded.Newspaper
                    }, null, tint = if (selected) Color.White else Color(0xFF9BAFC8), modifier = Modifier.size(18.dp))
                    Text(item, color = if (selected) Color.White else Color(0xFFB7C5D8), fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
            Spacer(Modifier.weight(1f))
            Text("ONE CLIENT • BEDROCK", color = Color(0xFF8298B5), fontSize = 9.sp, modifier = Modifier.padding(8.dp))
        }
        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(Color(0xFF142B45), Color(0xFF0B1727), Color(0xFF101F32)))).border(1.dp, Color(0xFF29435F), RoundedCornerShape(20.dp))) {
            Column(Modifier.align(Alignment.TopStart).padding(24.dp)) {
                Text(page.uppercase(), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(when(page) {
                    "Play" -> "Choose how you want to play"
                    "Wardrobe" -> "Your character and appearance"
                    "Marketplace" -> "Discover content"
                    "Social" -> "Friends and parties"
                    "Stats" -> "Your play statistics"
                    else -> "Latest updates"
                }, color = Color(0xFFAFC1D7), fontSize = 12.sp)
            }
            if (page == "Play") {
                Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.ViewInAr, null, tint = Color(0xFF6E9DCC), modifier = Modifier.size(72.dp))
                    Text("BEDROCK LOBBY", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Native 3D lobby renderer is not integrated yet", color = Color(0xFF91A8C2), fontSize = 11.sp)
                }
            } else {
                Text("${page} integration is not connected yet", color = Color(0xFFB8C8DB), modifier = Modifier.align(Alignment.Center), fontSize = 14.sp)
            }
            Row(Modifier.align(Alignment.BottomStart).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF1B3049)) {
                    Text(" ${bedrockVersion ?: if (installed) "BEDROCK" else "NOT INSTALLED"} ", color = Color(0xFFBBD0E8), fontSize = 10.sp, modifier = Modifier.padding(8.dp))
                }
            }
        }
        Column(Modifier.width(250.dp).fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(panel).border(1.dp, Color(0xFF263B56), RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("PLAY", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("Select a game mode", color = Color(0xFF9FB2CA), fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Button(onClick = onSingleplayer, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                Icon(Icons.Rounded.Person, null); Spacer(Modifier.width(8.dp)); Text("Singleplayer")
            }
            OutlinedButton(onClick = onMultiplayer, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp)) {
                Icon(Icons.Rounded.Public, null); Spacer(Modifier.width(8.dp)); Text("Multiplayer")
            }
            HorizontalDivider(color = Color(0xFF2B405A), modifier = Modifier.padding(vertical = 6.dp))
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = blue), shape = RoundedCornerShape(11.dp)) {
                Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("PLAY", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Text("QUICK ACCESS", color = Color(0xFF8298B5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onOpenMods, modifier = Modifier.fillMaxWidth()) { Text("OneConfig / Mods") }
            TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Settings") }
        }
    }
}
