package app.gfont.andriod.core.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object MotionTokens {
    // iOS 18 / 17 Spring Physics Curves
    val FluidSpringFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )

    val SnappySpringFloat = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )

    val DynamicIslandSpring = spring<Dp>(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    val ModalSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow
    )
}
