package app.gfont.andriod.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

data class IosToastData(
    val title: String,
    val subtitle: String? = null,
    val id: Long = System.currentTimeMillis()
)

val LocalIosToast = staticCompositionLocalOf<(title: String, subtitle: String?) -> Unit> {
    { _, _ -> }
}

@Composable
fun Ios17ToastHUD(
    toast: IosToastData?,
    modifier: Modifier = Modifier,
    includeStatusBarPadding: Boolean = true
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f)
        ) + fadeIn() + scaleIn(initialScale = 0.85f),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f)
        ) + fadeOut() + scaleOut(targetScale = 0.85f),
        modifier = modifier
            .then(if (includeStatusBarPadding) Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) else Modifier)
            .padding(top = 10.dp)
            .zIndex(9999f)
    ) {
        if (toast != null) {
            Box(
                modifier = Modifier
                    .shadow(20.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.7f))
                    .clip(CircleShape)
                    .background(Color(0xFF0C0C0E).copy(alpha = 0.96f))
                    .border(1.dp, Color(0xFF27272A), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    Column {
                        Text(
                            text = toast.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!toast.subtitle.isNullOrBlank()) {
                            Text(
                                text = toast.subtitle,
                                color = Color(0xFFA1A1AA),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
