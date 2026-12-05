package app.gfont.andriod.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.liquidGlass(
    shape: Shape = GlassCardShape,
    backgroundColor: Color = GlassSurfaceDark,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 12.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color(0x40000000),
        spotColor = Color(0x60000000)
    )
    .clip(shape)
    .background(backgroundColor)
    .border(borderWidth, borderColor, shape)

fun Modifier.liquidGlassGradientBorder(
    shape: Shape = GlassCardShape,
    backgroundColor: Color = GlassSurfaceDark,
    borderBrush: Brush = IridescentGradient,
    borderWidth: Dp = 1.2.dp,
    elevation: Dp = 16.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = ElectricIndigo.copy(alpha = 0.3f),
        spotColor = HyperViolet.copy(alpha = 0.4f)
    )
    .clip(shape)
    .background(backgroundColor)
    .border(borderWidth, borderBrush, shape)
