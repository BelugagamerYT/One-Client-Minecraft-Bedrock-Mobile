package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.OneClientAccent
import com.example.data.PolyThemeStyle

val LocalOneClientThemeStyle = staticCompositionLocalOf { PolyThemeStyle.POLYGLASS }

private fun shapesFor(style: PolyThemeStyle): Shapes = when (style) {
    PolyThemeStyle.POLYGLASS -> Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(22.dp),
    )
    PolyThemeStyle.POLYFROST -> Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(9.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(14.dp),
        extraLarge = RoundedCornerShape(18.dp),
    )
    PolyThemeStyle.PIXEL -> Shapes(
        extraSmall = RoundedCornerShape(2.dp),
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(5.dp),
        large = RoundedCornerShape(6.dp),
        extraLarge = RoundedCornerShape(8.dp),
    )
}

@Composable
fun OneClientTheme(
    accent: OneClientAccent = OneClientAccent.AZURE,
    themeStyle: PolyThemeStyle = PolyThemeStyle.POLYGLASS,
    content: @Composable () -> Unit,
) {
    val (primary, primaryBright, primaryContainer) = when (accent) {
        OneClientAccent.AZURE -> Triple(AzurePrimary, AzureBright, AzureContainer)
        OneClientAccent.CYAN -> Triple(CyanPrimary, CyanBright, CyanContainer)
        OneClientAccent.INDIGO -> Triple(IndigoPrimary, IndigoBright, IndigoContainer)
        OneClientAccent.COBALT -> Triple(CobaltPrimary, CobaltBright, CobaltContainer)
    }

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = IceWhite,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primaryBright,
        secondary = CyanBright,
        onSecondary = VoidBlack,
        secondaryContainer = CyanContainer,
        onSecondaryContainer = CyanBright,
        tertiary = IndigoPrimary,
        onTertiary = IceWhite,
        tertiaryContainer = IndigoContainer,
        onTertiaryContainer = IndigoBright,
        background = MidnightBg,
        onBackground = IceWhite,
        surface = NavySurface,
        onSurface = IceWhite,
        surfaceVariant = NavySurfaceElevated,
        onSurfaceVariant = SlateBlueText,
        surfaceContainerLowest = VoidBlack,
        surfaceContainerLow = NavySurface,
        surfaceContainer = NavySurfaceElevated,
        surfaceContainerHigh = NavySurfaceHigh,
        surfaceContainerHighest = ColorMixHigh,
        outline = NavyOutline,
        outlineVariant = NavyOutlineSubtle,
        error = CoralError,
        onError = IceWhite,
        errorContainer = CoralContainer,
        onErrorContainer = CoralError,
    )

    CompositionLocalProvider(LocalOneClientThemeStyle provides themeStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OneClientTypography,
            shapes = shapesFor(themeStyle),
            content = content,
        )
    }
}

private val ColorMixHigh = androidx.compose.ui.graphics.Color(0xFF213457)
