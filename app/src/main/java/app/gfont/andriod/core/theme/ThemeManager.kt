package app.gfont.andriod.core.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf

class ThemeState(initialDark: Boolean = true) {
    var isDark = mutableStateOf(initialDark)
    
    fun toggleTheme() {
        isDark.value = !isDark.value
    }
}

val LocalThemeState = compositionLocalOf { ThemeState() }
