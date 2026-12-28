package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NametagColor
import com.example.data.NametagRank
import com.example.ui.theme.IceWhite

/**
 * Single unified OneClient logo mark rendered from crisp vector drawable.
 */
@Composable
fun OneClientLogoMark(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.ic_oneclient_mark),
        contentDescription = "OneClient logo",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun OneClientLogoLockup(
    logoSize: Dp = 34.dp,
    showSubtitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OneClientLogoMark(size = logoSize)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ONE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    letterSpacing = 1.2.sp,
                )
                Text(
                    text = "CLIENT",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    letterSpacing = 1.2.sp,
                )
            }
            if (showSubtitle) {
                Text(
                    text = "BEDROCK EDITION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                )
            }
        }
    }
}

/**
 * Minimal translucent Minecraft-style nametag badge with optional rank prefix and color.
 */
@Composable
fun MinecraftNametag(
    name: String,
    rank: NametagRank,
    color: NametagColor,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 4.dp else 6.dp))
            .background(Color(0xCC060A14))
            .border(
                width = 1.dp,
                color = Color(color.hex).copy(alpha = 0.4f),
                shape = RoundedCornerShape(if (compact) 4.dp else 6.dp),
            )
            .padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.dp else 4.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (rank != NametagRank.NONE) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(rank.badgeHex).copy(alpha = 0.22f))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = rank.badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(rank.badgeHex),
                    fontSize = if (compact) 8.sp else 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
        }
        Text(
            text = name.ifBlank { "OnePlayer" },
            style = MaterialTheme.typography.labelMedium,
            color = Color(color.hex),
            fontSize = if (compact) 10.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
