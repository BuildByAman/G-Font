package app.gfont.andriod.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.domain.model.VariableAxis

@Composable
fun VariableAxisSlider(
    axis: VariableAxis,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${axis.name} (${axis.tag})",
                color = ShadcnTheme.colors.foreground,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = when(axis.tag) {
                    "wght" -> "${axis.currentValue.toInt()}"
                    "wdth" -> "${axis.currentValue.toInt()}%"
                    "slnt" -> "${axis.currentValue.toInt()}°"
                    "opsz" -> "${axis.currentValue.toInt()}pt"
                    else -> String.format("%.0f", axis.currentValue)
                },
                color = ShadcnTheme.colors.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = axis.currentValue,
            onValueChange = onValueChange,
            valueRange = axis.minValue..axis.maxValue,
            colors = SliderDefaults.colors(
                thumbColor = if (isDark) Color.White else Color.Black,
                activeTrackColor = if (isDark) Color.White else Color.Black,
                inactiveTrackColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
            )
        )
    }
}
