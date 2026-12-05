package app.gfont.andriod.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowSizeClass {
    COMPACT, // Standard Phones (< 600dp)
    MEDIUM,  // Foldables / Small Tablets / Phone Landscape (600dp - 840dp)
    EXPANDED // Large Tablets / Desktop (> 840dp)
}

data class WindowInfo(
    val sizeClass: WindowSizeClass,
    val screenWidthDp: Dp,
    val screenHeightDp: Dp,
    val isTablet: Boolean,
    val gridColumnCount: Int
)

@Composable
fun rememberWindowInfo(): WindowInfo {
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp.dp
    val heightDp = configuration.screenHeightDp.dp

    val sizeClass = when {
        widthDp < 600.dp -> WindowSizeClass.COMPACT
        widthDp < 840.dp -> WindowSizeClass.MEDIUM
        else -> WindowSizeClass.EXPANDED
    }

    val isTablet = sizeClass != WindowSizeClass.COMPACT
    val columns = when (sizeClass) {
        WindowSizeClass.COMPACT -> 1
        WindowSizeClass.MEDIUM -> 2
        WindowSizeClass.EXPANDED -> 3
    }

    return WindowInfo(
        sizeClass = sizeClass,
        screenWidthDp = widthDp,
        screenHeightDp = heightDp,
        isTablet = isTablet,
        gridColumnCount = columns
    )
}
