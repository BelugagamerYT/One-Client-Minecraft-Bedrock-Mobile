package com.example.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val accountAvatar = remember(context) { OneLauncherAssets.avatar(context) }
    val poppins = remember(context) { OneLauncherAssets.poppins(context) }
    val page = Color(0xFF11171C)
    val pageElevated = Color(0xFF151C22)
    val card = Color(0xFF1A2229)
    val borderColor = Color(0x1AFFFFFF)
    val primaryText = Color(0xFFD5DBFF)
    val secondaryText = Color(0xFF757883)
    val accent = Color(0xFF2B4BFF)
    val version = bedrockVersion?.takeIf { it.isNotBlank() } ?: "Bedrock Edition"
    val configuration = LocalConfiguration.current
    val compact = configuration.screenWidthDp < 600
    val recentCardWidth = (configuration.screenWidthDp.dp - (if (compact) 48.dp else 96.dp) - 96.dp - 24.dp).coerceIn(160.dp, 480.dp)
    var selectedNav by remember { mutableStateOf("Home") }
    var notice by remember { mutableStateOf<String?>(null) }

    val intro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(440, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherHomeIntro"
    )
    val backgroundIntro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(520, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherBackgroundFade"
    )
    val navIntro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(460, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherNavbarIntro"
    )
    val moreTileIntro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(460, delayMillis = 85, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
        label = "oneLauncherMoreTileIntro"
    )
    val cardsIntro by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(460, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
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
                    alpha = backgroundIntro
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
                    .graphicsLayer {
                        translationY = (1f - navIntro) * -80.dp.toPx()
                        alpha = navIntro
                    }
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
                    HomeNavLink("Home", selectedNav == "Home", compact, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Home"
                    }
                    HomeNavLink("Versions", selectedNav == "Versions", compact, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Versions"
                        onOpenVersions()
                    }
                    HomeNavLink("Browse", selectedNav == "Browse", compact, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Browse"
                        onOpenMods()
                    }
                    HomeNavLink("Wardrobe", selectedNav == "Wardrobe", compact, borderColor, primaryText, secondaryText, poppins) {
                        selectedNav = "Wardrobe"
                        notice = "The official Wardrobe screen is part of OneLauncher. Its Bedrock cosmetics integration has not been ported yet."
                    }
                }
                Spacer(Modifier.width(if (compact) 4.dp else 16.dp))
                IconButton(
                    onClick = { notice = "OneLauncher Social is shown in the official navbar. Bedrock social and party services are not connected yet." },
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(painter = painterResource(R.drawable.onelauncher_social), contentDescription = "Social", modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { notice = "Notifications will be connected when the Android notification center is ported." },
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(painter = painterResource(R.drawable.onelauncher_bell), contentDescription = "Notifications", modifier = Modifier.size(20.dp))
                }
                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    if (accountAvatar != null) {
                        Image(
                            bitmap = accountAvatar,
                            contentDescription = "Account avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(28.dp).clip(CircleShape)
                        )
                    } else {
                        Image(painter = painterResource(R.drawable.onelauncher_logo_mark), contentDescription = "Account", modifier = Modifier.size(28.dp))
                    }
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(16.dp).clip(RoundedCornerShape(6.dp))
                            .background(pageElevated).border(1.dp, borderColor, RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painter = painterResource(R.drawable.onelauncher_settings_gear), contentDescription = "Account settings", modifier = Modifier.size(11.dp))
                    }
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
                        text = version,
                        color = Color(0xFFD5DBFF),
                        fontFamily = poppins,
                        fontSize = if (compact) 42.sp else 56.sp,
                        lineHeight = if (compact) 48.sp else 61.6.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "OneClient · Minecraft Bedrock",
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

            // RecentsRow: 208dp cards, 24dp gap, flexible card width and 96dp More tile.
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
                    title = "OneClient",
                    image = backgroundArt,
                    active = true,
                    card = card,
                    borderColor = borderColor,
                    accent = accent,
                    poppins = poppins,
                    progress = cardsIntro,
                    width = recentCardWidth
                )
                OtherVersionsTile(
                    borderColor = borderColor,
                    primaryText = primaryText,
                    onClick = onOpenVersions,
                    progress = moreTileIntro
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
            .background(if (selected) Color(0x0CFFFFFF) else Color.Transparent)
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
    image: ImageBitmap?,
    active: Boolean,
    card: Color,
    borderColor: Color,
    accent: Color,
    poppins: FontFamily,
    progress: Float,
    width: androidx.compose.ui.unit.Dp
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .width(width.coerceIn(160.dp, 480.dp))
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
        }
    }
}

@Composable
private fun OtherVersionsTile(
    borderColor: Color,
    primaryText: Color,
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
                        cornerRadius = CornerRadius(1.5.dp.toPx())
                    )
                }
            }
        }
    }
}
