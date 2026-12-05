package app.gfont.andriod.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.ElectricIndigo
import app.gfont.andriod.core.theme.GlassBorder

@Composable
fun PangramSelector(
    selectedPangram: String,
    onPangramSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pangrams = listOf(
        "English" to "Sphinx of black quartz, judge my vow.",
        "Hindi (Devanagari)" to "सारे जहाँ से अच्छा, हिन्दोस्ताँ हमारा।",
        "Alphabet" to "ABCDEFGHIJKLMNOPQRSTUVWXYZ abcdefghijklmnopqrstuvwxyz",
        "Numerals" to "0123456789 $(€£¥)",
        "Paragraph" to "Typography is the craft of endowing human language with a durable visual form.",
        "French" to "Portez ce vieux whisky au juge blond qui fume.",
        "German" to "Zwölf Boxkämpfer jagen Viktor quer über den großen Sylter Deich."
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pangrams.forEach { (label, text) ->
            val isSelected = selectedPangram == text
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) ElectricIndigo else Color(0xFF191D26))
                    .border(1.dp, if (isSelected) Color.White.copy(alpha = 0.5f) else GlassBorder, RoundedCornerShape(16.dp))
                    .clickable { onPangramSelected(text) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }
        }
    }
}
