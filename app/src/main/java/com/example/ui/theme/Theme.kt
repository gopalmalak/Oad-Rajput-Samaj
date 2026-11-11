package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RajputLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftGoldCream,
    onPrimaryContainer = RoyalMaroon,
    secondary = RoyalMaroon,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECB3),
    onSecondaryContainer = DeepMaroon,
    tertiary = HeritageGold,
    onTertiary = DeepMaroon,
    background = IvoryBackground,
    onBackground = TextDarkBrown,
    surface = CardPureWhite,
    onSurface = TextDarkBrown,
    surfaceVariant = SoftGoldCream,
    onSurfaceVariant = TextMutedBrown,
    outline = HeritageGold
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RajputLightColorScheme,
        typography = Typography,
        content = content
    )
}
