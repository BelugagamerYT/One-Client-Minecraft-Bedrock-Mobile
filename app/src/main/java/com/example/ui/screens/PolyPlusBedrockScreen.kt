package com.example.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.res.painterResource
import com.example.R

/**
 * Android implementation of the OneLauncher Home composition, following the upstream
 * AppNavbar, ActiveClusterPanel, Home::home_page and RecentsRow geometry and styling.
 * Original Caves & Cliffs art and Poppins typefaces are loaded from bundled upstream assets.
 *
 * Android/Bedrock-specific account, social, cosmetics and cluster services remain separate
 * integrations; this screen does not pretend desktop Freya or Java Edition services run here.
 */
@Composable
fun OneLauncherHomeScreen(
    bedrockVersion: String?,
    installed: Boolean,
    onPlay: () -> Unit,
    onOpenVersions: () -> Unit,
    onOpenMods: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val backgroundArt = remember(context) { OneLauncherAssets.background(context) }
    val poppins = remember(context) { OneLauncherAssets.poppins(context) }
    val page = Color(0xFF11171C)
    val pageElevated = Color(0xFF171F24)
    val card = Color(0xFF1A2229)
    val component = Color(0xFF1E262B)
    val borderColor = Color(0x2EFFFFFF)
    val primaryText = Color(0xFFD5DBFF)
    val secondaryText = Color(0xFF757883)
    val accent = Color(0xFF2B4BFF)
    val version = bedrockVersion?.takeIf { it.isNotBlank() } ?: "Bedrock Edition"
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600
    var selectedNav by remember { mutableStateOf("Home") }
    var notice by remember { mutableStateOf<String?>(null) }

    val intro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(440, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherHomeIntro"
    )
    val cardsIntro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(460, delayMillis = 80, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherRecentCardsIntro"
    )

    Box(Modifier.fillMaxSize().background(page)) {
        if (backgroundArt != null) {
            Image(
                bitmap = backgroundArt,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    scaleX = 1.10f
                    scaleY = 1.10f
                }
            )
        }
        // Upstream home art is full-window artwork with a dark radial vignette and a
        // page-colour fade below the active cluster and recent-instance cards.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x2211171C),
                        0.34f to Color(0x3311171C),
                        0.60f to Color(0x9911171C),
                        0.82f to Color(0xF211171C),
                        1.0f to page
                    )
                )
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x4411171C)),
                    radius = 1150f
                )
            )
        )

        Column(Modifier.fillMaxSize()) {
            // AppNavbar: 80dp height, compact Polyfrost mark, centered route links and account controls.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = if (compact) 16.dp else 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.onelauncher_logo_mark),
                    contentDescription = "OneLauncher",
                    modifier = Modifier.size(32.dp)
                )
                if (!compact) {
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "OneClient",
                        color = primaryText,
                        fontFamily = poppins,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.width(if (compact) 10.dp else 24.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = if (compact) Arrangement.Start else Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeNavLink("Home", selectedNav == "Home", compact, pageElevated, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Home"
                    }
                    HomeNavLink("Versions", selectedNav == "Versions", compact, pageElevated, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Versions"
                        onOpenVersions()
                    }
                    HomeNavLink("Browse", selectedNav == "Browse", compact, pageElevated, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Browse"
                        onOpenMods()
                    }
                    HomeNavLink("Wardrobe", selectedNav == "Wardrobe", compact, pageElevated, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Wardrobe"
                        notice = "The official Wardrobe screen is part of OneLauncher. Its Bedrock cosmetics integration has not been ported yet."
                    }
                }
                Spacer(Modifier.width(if (compact) 4.dp else 16.dp))
                // The official desktop right-side controls are account/social/notifications.
                // Only the settings destination is wired in this Bedrock launcher at present.
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x1AFFFFFF))
                        .border(1.dp, borderColor, CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.onelauncher_settings),
                        contentDescription = "Settings",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ActiveClusterPanel: centered vertically in the flexible home area.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 24.dp else 48.dp)
                    .graphicsLayer {
                        translationX = (1f - intro) * -48.dp.toPx()
                        alpha = intro
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "OneClient",
                        color = Color(0xFFD5DBFF),
                        fontFamily = poppins,
                        fontSize = if (compact) 42.sp else 56.sp,
                        lineHeight = if (compact) 48.sp else 61.6.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Minecraft Bedrock · $version",
                        color = Color(0xFFD5DBFF).copy(alpha = 0.78f),
                        fontFamily = poppins,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPlay,
                            enabled = installed,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF303944),
                                disabledContentColor = secondaryText
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text(
                                text = "Play",
                                color = Color.White,
                                fontFamily = poppins,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x18FFFFFF))
                        ) {
                            Image(
                                painter = painterResource(R.drawable.onelauncher_settings),
                                contentDescription = "Instance settings",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // RecentsRow: 208dp cards, 24dp gap, 300dp minimum card width and 96dp More tile.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(208.dp)
                    .padding(start = if (compact) 24.dp else 48.dp, end = if (compact) 24.dp else 48.dp, bottom = 0.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                RecentInstanceCard(
                    title = "Minecraft Bedrock",
                    subtitle = version,
                    image = backgroundArt,
                    active = true,
                    page = page,
                    card = card,
                    borderColor = borderColor,
                    accent = accent,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    poppins = poppins,
                    progress = cardsIntro,
                    width = if (compact) 300.dp else 420.dp
                )
                OtherVersionsTile(
                    pageElevated = pageElevated,
                    borderColor = borderColor,
                    primaryText = primaryText,
                    poppins = poppins,
                    onClick = onOpenVersions,
                    progress = cardsIntro
                )
            }
            Spacer(Modifier.height(if (compact) 20.dp else 32.dp))
        }
    }

    if (notice != null) {
        AlertDialog(
            onDismissRequest = { notice = null },
            containerColor = pageElevated,
            titleContentColor = primaryText,
            textContentColor = secondaryText,
            title = { Text("OneLauncher", fontFamily = poppins, fontWeight = FontWeight.SemiBold) },
            text = { Text(notice!!, fontFamily = poppins) },
            confirmButton = {
                TextButton(onClick = { notice = null }) {
                    Text("OK", color = primaryText, fontFamily = poppins)
                }
            }
        )
    }
}

@Composable
private fun HomeNavLink(
    label: String,
    selected: Boolean,
    compact: Boolean,
    pageElevated: Color,
    borderColor: Color,
    primaryText: Color,
    secondaryText: Color,
    poppins: FontFamily,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .height(36.dp)
            .clip(shape)
            .background(if (selected) Color.White.copy(alpha = 0.075f) else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, borderColor, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 10.dp else 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) primaryText else if (compact) primaryText.copy(alpha = 0.72f) else secondaryText,
            fontFamily = poppins,
            fontSize = if (compact) 13.sp else 16.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun RecentInstanceCard(
    title: String,
    subtitle: String,
    image: ImageBitmap?,
    active: Boolean,
    page: Color,
    card: Color,
    borderColor: Color,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    poppins: FontFamily,
    progress: Float,
    width: androidx.compose.ui.unit.Dp
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .width(width.coerceIn(300.dp, 480.dp))
            .height(208.dp)
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 48.dp.toPx()
            }
            .clip(shape)
            .background(card)
            .border(if (active) 2.dp else 1.dp, if (active) accent else borderColor, shape)
    ) {
        if (image != null) {
            Image(bitmap = image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x66111115), Color(0xD9111115)),
                    startY = 30f,
                    endY = 720f
                )
            )
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Text(
                title,
                color = Color.White,
                fontFamily = poppins,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.78f),
                fontFamily = poppins,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OtherVersionsTile(
    pageElevated: Color,
    borderColor: Color,
    primaryText: Color,
    poppins: FontFamily,
    onClick: () -> Unit,
    progress: Float
) {
    Box(
        modifier = Modifier
            .width(96.dp)
            .height(208.dp)
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 48.dp.toPx()
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x1AFFFFFF))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(50.dp)) {
            val cell = 9.dp.toPx()
            val gap = 7.dp.toPx()
            for (row in 0..2) {
                for (column in 0..2) {
                    drawRoundRect(
                        color = primaryText,
                        topLeft = Offset(column * (cell + gap), row * (cell + gap)),
                        size = Size(cell, cell),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                    )
                }
            }
        }
    }
}
