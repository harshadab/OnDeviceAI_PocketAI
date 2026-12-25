
package com.pocketai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PocketColorScheme = darkColorScheme(
    primary = PocketPrimary,
    secondary = PocketSecondary,
    tertiary = PocketAccent,
    background = PocketBackground,
    surface = PocketSurface,
    onPrimary = PocketTextPrimary,
    onSecondary = PocketTextPrimary,
    onTertiary = PocketTextPrimary,
    onBackground = PocketTextPrimary,
    onSurface = PocketTextPrimary
)

@Composable
fun PocketAITheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PocketColorScheme,
        typography = Typography,
        content = content
    )
}
