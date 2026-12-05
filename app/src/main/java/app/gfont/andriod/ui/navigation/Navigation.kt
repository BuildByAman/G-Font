package app.gfont.andriod.ui.navigation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.*

enum class Screen(val title: String, val icon: ImageVector) {
    FONTS("Fonts", Icons.Rounded.FormatColorText),
    NOTO("Noto", Icons.Rounded.Language),
    ICONS("Icons", Icons.Rounded.Category),
    FAVORITES("Saved", Icons.Rounded.Favorite),
    ABOUT("About", Icons.Rounded.Info)
}

@Composable
fun FloatingBottomBar(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    updateReadyBanner: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value
    val haptic = LocalHapticFeedback.current
    val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = (navBarHeight + 8.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Update-ready snackbar banner
        if (updateReadyBanner) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp, start = 32.dp, end = 32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6366F1))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Update downloaded. Restart to apply.",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .padding(horizontal = 20.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = RoundedCornerShape(40.dp),
                    spotColor = if (isDark) Color.Black.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.12f),
                    ambientColor = if (isDark) Color.Black.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.06f)
                )
                .clip(RoundedCornerShape(40.dp))
                .background(if (isDark) Color(0xF0101014) else Color(0xF5FFFFFF))
                .border(
                    width = 0.5.dp,
                    color = if (isDark) Color(0x28FFFFFF) else Color(0x18000000),
                    shape = RoundedCornerShape(40.dp)
                )
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Screen.values().forEach { screen ->
                val isSelected = currentScreen == screen
                val itemWidth by animateDpAsState(
                    targetValue = if (isSelected) 96.dp else 44.dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 350f),
                    label = "navW"
                )

                Box(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(42.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            if (isSelected)
                                (if (isDark) Color(0xFFFFFFFF) else Color(0xFF09090B))
                            else Color.Transparent
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onScreenSelected(screen)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title,
                            tint = if (isSelected)
                                (if (isDark) Color(0xFF09090B) else Color(0xFFFFFFFF))
                            else
                                (if (isDark) Color(0xFF888CA0) else Color(0xFF888CA0)),
                            modifier = Modifier.size(20.dp)
                        )
                        if (isSelected) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = screen.title,
                                color = if (isDark) Color(0xFF09090B) else Color(0xFFFFFFFF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
