package app.gfont.andriod.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.engine.CodeGenerator
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeExportBottomSheet(
    family: String,
    onDismissRequest: () -> Unit
) {
    val isDark = LocalThemeState.current.isDark.value
    val tabs = listOf("Compose", "XML", "Flutter", "HTML/CSS", "SwiftUI")
    var selectedTab by remember { mutableStateOf("Compose") }
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    val snippet = remember(family, selectedTab) {
        when (selectedTab) {
            "Compose" -> CodeGenerator.generateComposeSnippet(family)
            "XML" -> CodeGenerator.generateXmlSnippet(family)
            "Flutter" -> CodeGenerator.generateFlutterSnippet(family)
            "HTML/CSS" -> CodeGenerator.generateCssSnippet(family)
            "SwiftUI" -> CodeGenerator.generateSwiftSnippet(family)
            else -> ""
        }
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Get Font Embed Code",
                    color = ShadcnTheme.colors.foreground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(snippet))
                        isCopied = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShadcnTheme.colors.primary,
                        contentColor = ShadcnTheme.colors.primaryForeground
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isCopied) "Copied!" else "Copy", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Language Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary
                            )
                            .clickable {
                                selectedTab = tab
                                isCopied = false
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Code Display Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp, max = 340.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) Color(0xFF09090B) else Color(0xFFF1F5F9))
                    .border(1.dp, ShadcnTheme.colors.border, RoundedCornerShape(16.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = snippet,
                    color = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
