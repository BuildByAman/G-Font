package app.gfont.andriod.ui.screens.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.LocalThemeState
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fully in-app enterprise legal screen with live date formatting,
 * card styling, and polished Light/Dark theme rendering.
 */
@Composable
fun LegalWebScreen(
    title: String,
    url: String = "",
    fallbackText: String = "",
    sections: List<Pair<Boolean, String>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isDark = LocalThemeState.current.isDark.value

    val bg            = if (isDark) Color(0xFF0A0A0F) else Color(0xFFF8F9FA)
    val cardBg        = if (isDark) Color(0xFF141418) else Color(0xFFFFFFFF)
    val cardBorder    = if (isDark) Color(0xFF222228) else Color(0xFFE9ECEF)
    val textPrimary   = if (isDark) Color(0xFFF0F0F5) else Color(0xFF1A1A24)
    val textSecondary = if (isDark) Color(0xFF9898AA) else Color(0xFF495057)
    val accentColor   = Color(0xFF3B82F6)

    val currentDateStr = remember {
        SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
    ) {
        // ── Top Bar ──────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = textPrimary)
            }
            Text(title, color = textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(color = cardBorder, thickness = 0.5.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // ── Live Date & Compliance Badge ─────────────────────────────────
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Official Policy Document", color = textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Last Updated: $currentDateStr", color = textSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Policy Content Cards ─────────────────────────────────────────
            sections.forEach { (isHeading, text) ->
                if (isHeading) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = text,
                        color = textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )
                } else {
                    Surface(
                        color = cardBg,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = text.replace("{CURRENT_DATE}", currentDateStr),
                            color = textSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}
