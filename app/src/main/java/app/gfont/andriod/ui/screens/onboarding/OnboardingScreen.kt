package app.gfont.andriod.ui.screens.onboarding

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme

data class OnboardingSlide(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val previewSpecimen: String
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value

    val slides = listOf(
        OnboardingSlide(
            badge = "1,955 FONTS",
            title = "The Google Fonts\nUniverse at Hand",
            subtitle = "Explore every open-source typeface with instant offline caching and real-time on-device vector rendering.",
            icon = Icons.Rounded.FormatColorText,
            previewSpecimen = "Ag"
        ),
        OnboardingSlide(
            badge = "DYNAMIC ISLAND & AXES",
            title = "Master Fluid Variable\nTypography in Real-Time",
            subtitle = "Fine-tune Weight, Width, Slant, and Optical Size with tactile iOS spring sliders and live breathing animations.",
            icon = Icons.Rounded.Tune,
            previewSpecimen = "Ww"
        ),
        OnboardingSlide(
            badge = "1-TAP EXPORT",
            title = "Production Code in\n5 Modern Frameworks",
            subtitle = "Export instant production snippets for Jetpack Compose, Android XML, Flutter, CSS, and SwiftUI with zero friction.",
            icon = Icons.Rounded.Code,
            previewSpecimen = "</>"
        )
    )

    var currentSlide by remember { mutableStateOf(0) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = ShadcnTheme.colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color.White else Color.Black)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "G-Font",
                        color = ShadcnTheme.colors.mutedForeground,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (currentSlide < slides.size - 1) {
                    TextButton(onClick = onFinished) {
                        Text(
                            text = "Skip",
                            color = ShadcnTheme.colors.mutedForeground,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(36.dp))
                }
            }

            val slide = slides[currentSlide]

            // Center Dynamic iPhone 17 Glass Specimen Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                // Glass Morphic Visual Centerpiece
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(36.dp),
                            spotColor = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.15f)
                        )
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            if (isDark) Color(0xFF18181B).copy(alpha = 0.9f) else Color(0xFFFFFFFF).copy(alpha = 0.95f)
                        )
                        .border(
                            1.5.dp,
                            if (isDark) Color(0x44FFFFFF) else Color(0x22000000),
                            RoundedCornerShape(36.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = slide.previewSpecimen,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = ShadcnTheme.colors.foreground
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Pill Tag
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ShadcnTheme.colors.secondary)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = slide.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = ShadcnTheme.colors.secondaryForeground
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = slide.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ShadcnTheme.colors.foreground,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = slide.subtitle,
                    fontSize = 14.sp,
                    color = ShadcnTheme.colors.mutedForeground,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Bottom Navigation & Squircle Action Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // iPhone Dynamic Pagination Indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { index ->
                        val isSelected = index == currentSlide
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 28.dp else 8.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            label = "indicator"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) ShadcnTheme.colors.foreground else ShadcnTheme.colors.border
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        if (currentSlide < slides.size - 1) {
                            currentSlide++
                        } else {
                            onFinished()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShadcnTheme.colors.primary,
                        contentColor = ShadcnTheme.colors.primaryForeground
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (currentSlide < slides.size - 1) "Continue" else "Get Started",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (currentSlide < slides.size - 1) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
