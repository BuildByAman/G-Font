package app.gfont.andriod.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// shadcn / ui + iPhone 17 Monochrome Palette (Zinc & OLED Pure Black)
val ShadcnBlack = Color(0xFF000000)
val ShadcnZinc950 = Color(0xFF09090B)
val ShadcnZinc900 = Color(0xFF18181B)
val ShadcnZinc800 = Color(0xFF27272A)
val ShadcnZinc700 = Color(0xFF3F3F46)
val ShadcnZinc600 = Color(0xFF52525B)
val ShadcnZinc500 = Color(0xFF71717A)
val ShadcnZinc400 = Color(0xFFA1A1AA)
val ShadcnZinc300 = Color(0xFFD4D4D8)
val ShadcnZinc200 = Color(0xFFE4E4E7)
val ShadcnZinc100 = Color(0xFFF4F4F5)
val ShadcnZinc50 = Color(0xFFFAFAFA)
val ShadcnWhite = Color(0xFFFFFFFF)

// Surface & Glass Tokens
val TitaniumDarkBg = ShadcnBlack
val TitaniumSurface = ShadcnZinc950
val TitaniumElevated = ShadcnZinc900

val GlassBorder = Color(0x33FFFFFF)
val GlassBorderHighlight = Color(0x66FFFFFF)
val GlassBorderLight = Color(0xFFE4E4E7)
val GlassSurfaceDark = Color(0xE609090B)
val GlassSurfaceLight = Color(0xF2FFFFFF)

// Monochrome Primary & Secondary Accents (shadcn signature)
val ElectricIndigo = ShadcnWhite // On Dark: Crisp White accent
val HyperViolet = ShadcnZinc300
val CyberCyan = ShadcnZinc200
val EmeraldMint = Color(0xFF10B981)
val SunsetCoral = Color(0xFFF43F5E)
val RadiantAmber = Color(0xFFF59E0B)

// Typography Colors
val TextPrimaryDark = ShadcnWhite
val TextSecondaryDark = ShadcnZinc400
val TextTertiaryDark = ShadcnZinc600

val TextPrimaryLight = ShadcnBlack
val TextSecondaryLight = ShadcnZinc600
val TextTertiaryLight = ShadcnZinc400

// Pure Monochrome Gradients
val IridescentGradient = Brush.linearGradient(
    listOf(ShadcnWhite, ShadcnZinc400, ShadcnZinc800)
)

val TitaniumGlowGradient = Brush.radialGradient(
    listOf(Color(0x33FFFFFF), Color(0x00000000))
)

val GlassShimmerGradient = Brush.linearGradient(
    listOf(Color(0x0AFFFFFF), Color(0x24FFFFFF), Color(0x0AFFFFFF))
)
