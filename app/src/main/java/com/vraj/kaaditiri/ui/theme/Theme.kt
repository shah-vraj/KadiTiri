package com.vraj.kaaditiri.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

// Material3 colorScheme mapped to the redesign tokens.
// `primary` keeps the legacy meaning of "app canvas" (deep navy-black) so existing screens
// that read colorScheme.primary as background continue to work. `secondary` keeps the
// legacy meaning of "accent" (orange). `background` is the elevated surface used by
// fields and cards on the dark canvas.
private val colorScheme = darkColorScheme(
    primary = KtBg,
    onPrimary = KtOnBg,
    secondary = KtAccent,
    onSecondary = KtOnBg,
    background = KtSurface,
    onBackground = KtOnBg,
    surface = KtSurface,
    onSurface = KtOnBg,
    surfaceVariant = KtSurface2,
    onSurfaceVariant = KtOnBgMuted,
    tertiary = KtHighlight,
    onTertiary = KtBg,
    error = KtDanger,
    onError = KtOnBg,
    outline = KtBorder,
    outlineVariant = KtBorder
)

@Composable
fun KadiTiriTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = KtBg.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                show(WindowInsetsCompat.Type.statusBars())
                WindowCompat.setDecorFitsSystemWindows(window, true)
                isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PoppinsTypography,
        content = content
    )
}
