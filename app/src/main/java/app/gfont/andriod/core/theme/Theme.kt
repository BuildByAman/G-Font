package app.gfont.andriod.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// shadcn High-Contrast Pure Black Theme
private val DarkColorScheme = darkColorScheme(
    primary = ShadcnWhite,
    secondary = ShadcnZinc800,
    tertiary = ShadcnZinc500,
    background = ShadcnBlack,
    surface = ShadcnZinc950,
    onPrimary = ShadcnBlack,
    onSecondary = ShadcnWhite,
    onBackground = ShadcnWhite,
    onSurface = ShadcnWhite,
    surfaceVariant = ShadcnZinc900,
    onSurfaceVariant = ShadcnZinc400
)

// shadcn Pure White Crisp Theme
private val LightColorScheme = lightColorScheme(
    primary = ShadcnBlack,
    secondary = ShadcnZinc100,
    tertiary = ShadcnZinc500,
    background = ShadcnWhite,
    surface = ShadcnZinc50,
    onPrimary = ShadcnWhite,
    onSecondary = ShadcnBlack,
    onBackground = ShadcnBlack,
    onSurface = ShadcnBlack,
    surfaceVariant = ShadcnZinc200,
    onSurfaceVariant = ShadcnZinc600
)

data class ShadcnColors(
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val secondaryForeground: Color,
    val background: Color,
    val foreground: Color,
    val surface: Color,
    val border: Color,
    val mutedForeground: Color
)

object ShadcnTheme {
    val colors: ShadcnColors
        @Composable
        get() {
            val isDark = LocalThemeState.current.isDark.value
            return if (isDark) {
                ShadcnColors(
                    primary = ShadcnWhite,
                    primaryForeground = ShadcnBlack,
                    secondary = ShadcnZinc800,
                    secondaryForeground = ShadcnWhite,
                    background = ShadcnBlack,
                    foreground = ShadcnWhite,
                    surface = ShadcnZinc950,
                    border = ShadcnZinc800,
                    mutedForeground = ShadcnZinc400
                )
            } else {
                ShadcnColors(
                    primary = ShadcnBlack,
                    primaryForeground = ShadcnWhite,
                    secondary = ShadcnZinc100,
                    secondaryForeground = ShadcnBlack,
                    background = ShadcnWhite,
                    foreground = ShadcnBlack,
                    surface = ShadcnZinc50,
                    border = ShadcnZinc200,
                    mutedForeground = ShadcnZinc600
                )
            }
        }
}

@Composable
fun GFontTheme(
    darkTheme: Boolean = LocalThemeState.current.isDark.value,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SquircleShapes,
        content = content
    )
}
