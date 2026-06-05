package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryEmerald,
    onPrimary = DeepBlack,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = AccentMint,
    secondary = AccentMint,
    onSecondary = DeepBlack,
    background = DeepBlack,
    onBackground = TextWhite,
    surface = DarkGreenSurface,
    onSurface = TextWhite,
    surfaceVariant = CardGreenBorder,
    onSurfaceVariant = TextGray,
    outline = CardGreenBorder,
    error = ExpenseRed
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669), // emerald-600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5), // emerald-100
    onPrimaryContainer = Color(0xFF065F46),
    secondary = PrimaryEmerald,
    onSecondary = Color.White,
    background = Color(0xFFFAFAFA), // zinc off-white
    onBackground = Color(0xFF18181B), // zinc-900
    surface = Color.White,
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFF4F4F5), // zinc-100
    onSurfaceVariant = Color(0xFF71717A), // zinc-500
    outline = Color(0xFFE4E4E7), // zinc-200
    error = ExpenseRed
)

@Composable
fun HisabKitabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
