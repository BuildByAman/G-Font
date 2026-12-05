package app.gfont.andriod.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.engine.GlyphInfo
import app.gfont.andriod.core.engine.UnicodeCmapParser
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlyphInspectorModal(
    onDismissRequest: () -> Unit,
    isEmoji: Boolean = false
) {
    val isDark = LocalThemeState.current.isDark.value
    val glyphs = remember(isEmoji) { if (isEmoji) UnicodeCmapParser.getEmojiGlyphShowcase() else UnicodeCmapParser.getStandardGlyphShowcase() }
    var selectedGlyph by remember { mutableStateOf(glyphs.firstOrNull()) }
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = ShadcnTheme.colors.background,
        contentColor = ShadcnTheme.colors.foreground,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Unicode Glyph & Character Map",
                color = ShadcnTheme.colors.foreground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${glyphs.size} Characters supported • Tap any glyph to inspect",
                color = ShadcnTheme.colors.mutedForeground,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Zoomed Selected Glyph Hero Card
            selectedGlyph?.let { glyph ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ShadcnTheme.colors.secondary)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ShadcnTheme.colors.surface)
                            .border(1.dp, ShadcnTheme.colors.border, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = glyph.character,
                            color = ShadcnTheme.colors.foreground,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                        Text(text = glyph.hexCode, color = ShadcnTheme.colors.foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Decimal: ${glyph.codepoint}", color = ShadcnTheme.colors.mutedForeground, fontSize = 13.sp)
                        Text(text = "Block: ${glyph.blockName}", color = ShadcnTheme.colors.mutedForeground, fontSize = 11.sp)
                    }

                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(glyph.character))
                            isCopied = true
                        }
                    ) {
                        Icon(
                            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Glyph",
                            tint = ShadcnTheme.colors.foreground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Glyph Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(glyphs) { glyph ->
                    val isSelected = selectedGlyph?.codepoint == glyph.codepoint
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.surface
                            )
                            .border(
                                1.dp,
                                if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedGlyph = glyph
                                isCopied = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = glyph.character,
                            color = if (isSelected) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                            fontSize = 18.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
