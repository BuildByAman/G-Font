package app.gfont.andriod.ui.screens.splash

import app.gfont.andriod.core.network.FontLoaderHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.R
import app.gfont.andriod.core.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value

    val infiniteTransition = rememberInfiniteTransition(label = "splashPulse")
    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        // Pre-cache top diverse fonts so the catalog looks distinct immediately
        launch(Dispatchers.IO) {
            val topFonts = listOf(
                "Roboto" to "https://fonts.gstatic.com/s/roboto/v51/regular.ttf",
                "Open Sans" to "https://fonts.gstatic.com/s/open-sans/v44/regular.ttf",
                "Montserrat" to "https://fonts.gstatic.com/s/montserrat/v29/regular.ttf",
                "Poppins" to "https://fonts.gstatic.com/s/poppins/v22/regular.ttf",
                "Playfair Display" to "https://fonts.gstatic.com/s/playfairdisplay/v37/regular.ttf",
                "Oswald" to "https://fonts.gstatic.com/s/oswald/v53/regular.ttf",
                "Lobster" to "https://fonts.gstatic.com/s/lobster/v30/regular.ttf",
                "Pacifico" to "https://fonts.gstatic.com/s/pacifico/v22/regular.ttf",
                "Caveat" to "https://fonts.gstatic.com/s/caveat/v18/regular.ttf",
                "Roboto Mono" to "https://fonts.gstatic.com/s/robotomono/v23/regular.ttf"
            )
            topFonts.forEach { (family, url) ->
                try {
                    FontLoaderHelper.loadFontAsync(context, family, url, app.gfont.andriod.domain.model.FontCategory.ALL)
                } catch (e: Exception) { /* silent */ }
            }
        }
        delay(2000) // Brief cinematic splash delay
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF000000)), // Deep black background for iOS style
        contentAlignment = Alignment.Center
    ) {
        // Multi-color Google Spectrum Radial Ambient Glow
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scaleAnim)
                .blur(80.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A73E8).copy(alpha = glowAlpha * 0.5f),
                            Color(0xFFEA4335).copy(alpha = glowAlpha * 0.3f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Transparent Google Fonts Signature Icon with iOS Scale Animation
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scaleAnim),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_gfont_white),
                    contentDescription = "G-Font Logo",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "G-Font",
                color = if (isDark) Color.White else Color(0xFF09090B),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Typography • Noto Universe • Material Symbols",
                color = if (isDark) Color(0xFFA1A1AA) else Color(0xFF71717A),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp
            )
        }
    }
}
