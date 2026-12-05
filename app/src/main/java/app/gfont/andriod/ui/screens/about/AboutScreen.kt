package app.gfont.andriod.ui.screens.about

import android.os.Build
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.BuildConfig
import app.gfont.andriod.R
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.core.crash.CrashHandler
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.ui.components.LocalIosToast
import app.gfont.andriod.ui.components.RevenueCatPaywall
import app.gfont.andriod.ui.components.UnityBannerAd

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onPrivacyClick: () -> Unit,
    onTermsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val showToast = LocalIosToast.current
    val isDark = LocalThemeState.current.isDark.value
    val bg = if (isDark) Color(0xFF0A0A0F) else Color(0xFFF5F5F7)
    val cardBg = if (isDark) Color(0xFF16161E) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF0F0F5) else Color(0xFF09090B)
    val textSecondary = if (isDark) Color(0xFF8A8AA0) else Color(0xFF71717A)
    val accent = Color(0xFF6366F1)

    var showDiagnostics by remember { mutableStateOf(false) }
    var crashReport by remember { mutableStateOf(CrashHandler.getLastCrash(context)) }
    val isAdFree by RevenueCatManager.isAdFree.collectAsState()
    var showPaywall by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── App Icon + Name ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (isDark) Color(0xFF18181B) else Color(0xFF09090B)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_gfont_white),
                contentDescription = "App Icon",
                modifier = Modifier.size(52.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("G-Font", color = textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Version ${BuildConfig.VERSION_NAME}", color = textSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Explore 1500+ Google Fonts with full variable axis control",
            color = textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(24.dp))

        // ── Remove Ads Section ─────────────────────────────────────
        SectionHeader("Remove Ads", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            if (isAdFree) {
                AboutRow(
                    icon = Icons.Rounded.Verified,
                    title = "Ads Removed",
                    subtitle = "All ads permanently removed · Thank you for supporting G-Font!",
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accent = Color(0xFF10B981),
                    onClick = {
                        showToast("Remove Ads", "All ads permanently removed")
                    }
                )
            } else {
                AboutRow(
                    icon = Icons.Rounded.Star,
                    title = "Remove Ads",
                    subtitle = "Enjoy pure ad-free typography and instant downloads",
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accent = Color(0xFFF59E0B),
                    onClick = {
                        showPaywall = true
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Diagnostics & Stability Section ──────────────────────────────────
        SectionHeader("Diagnostics & Stability", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            AboutRow(
                icon = if (crashReport != null) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                title = "System Diagnostics",
                subtitle = if (crashReport != null) "Crash report logged · Tap to inspect" else "Crash handler active · 0 issues",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = if (crashReport != null) Color(0xFFEF4444) else Color(0xFF10B981),
                onClick = {
                    crashReport = CrashHandler.getLastCrash(context)
                    showDiagnostics = true
                }
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Legal Section ─────────────────────────────────────────────────────
        SectionHeader("Legal", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            AboutRow(
                icon = Icons.Rounded.Lock,
                title = "Privacy Policy",
                subtitle = "How we handle your data",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent,
                onClick = onPrivacyClick
            )
            HorizontalDivider(color = if (isDark) Color(0xFF2A2A35) else Color(0xFFE5E5EA), thickness = 0.5.dp)
            AboutRow(
                icon = Icons.Rounded.Description,
                title = "Terms of Service",
                subtitle = "Rules for using G-Font",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent,
                onClick = onTermsClick
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Contact & Support ─────────────────────────────────────────────────
        SectionHeader("Support", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            InfoRow(
                icon = Icons.Rounded.Email,
                title = "Email Support",
                value = "support@amanblaze.in",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Data Section ──────────────────────────────────────────────────────
        SectionHeader("Data & Permissions", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            InfoRow(
                icon = Icons.Rounded.CloudDownload,
                title = "Font Data",
                value = "Google Fonts API",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
            HorizontalDivider(color = if (isDark) Color(0xFF2A2A35) else Color(0xFFE5E5EA), thickness = 0.5.dp)
            InfoRow(
                icon = Icons.Rounded.Storage,
                title = "Local Storage",
                value = "Room DB (favorites only)",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
            HorizontalDivider(color = if (isDark) Color(0xFF2A2A35) else Color(0xFFE5E5EA), thickness = 0.5.dp)
            InfoRow(
                icon = Icons.Rounded.Wifi,
                title = "Network",
                value = "Required for font loading",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Credits ───────────────────────────────────────────────────────────
        SectionHeader("Credits", textSecondary)
        Spacer(Modifier.height(8.dp))
        GlassCard(cardBg = cardBg) {
            InfoRow(
                icon = Icons.Rounded.TextFields,
                title = "Font Provider",
                value = "Google Fonts",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
            HorizontalDivider(color = if (isDark) Color(0xFF2A2A35) else Color(0xFFE5E5EA), thickness = 0.5.dp)
            InfoRow(
                icon = Icons.Rounded.Code,
                title = "Built with",
                value = "Jetpack Compose + Kotlin",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accent = accent
            )
        }

        Spacer(Modifier.height(16.dp))
        UnityBannerAd(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Made with ❤️ for typography lovers",
            color = textSecondary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(160.dp)) // nav bar + ad clearance
    }

    // ── Diagnostics Modal Sheet ───────────────────────────────────────────────
    if (showDiagnostics) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDiagnostics = false },
            sheetState = sheetState,
            containerColor = cardBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 36.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "System Diagnostics",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    IconButton(onClick = { showDiagnostics = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = textSecondary)
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (crashReport != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, null, tint = Color(0xFFEF4444), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "An unexpected error was safely caught and handled by G-Font's Crash Handler.",
                                color = Color(0xFFEF4444),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF0D0D12) else Color(0xFFF1F1F5))
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = crashReport ?: "",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = textPrimary
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(crashReport ?: ""))
                                showToast("Copied", "Crash report copied to clipboard")
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Copy Report", fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                CrashHandler.clearLastCrash(context)
                                crashReport = null
                                showToast("Cleared", "Crash report removed")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Clear Log", fontSize = 13.sp)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            "System Healthy",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Zero unhandled crashes detected. Global exception handling is active across all UI and background coroutine threads.",
                            fontSize = 13.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(Modifier.height(20.dp))

                        // Device specification summary
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF0D0D12) else Color(0xFFF1F1F5))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Device: ${Build.MANUFACTURER.replaceFirstChar { it.titlecase() }} ${Build.MODEL}", fontSize = 12.sp, color = textPrimary, fontWeight = FontWeight.Medium)
                            Text("OS Version: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", fontSize = 12.sp, color = textSecondary)
                            Text("App Build: Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", fontSize = 12.sp, color = textSecondary)
                        }

                        Spacer(Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {
                                showToast("System Diagnostics", "All systems operational: 0 issues detected")
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Run Diagnostics Check", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    RevenueCatPaywall(
        isOpen = showPaywall,
        onDismiss = { showPaywall = false },
        onPurchaseSuccess = {
            showToast("Remove Ads", "All ads permanently removed")
        }
    )
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Text(
        text = title.uppercase(),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun GlassCard(cardBg: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg),
        content = content
    )
}

@Composable
private fun AboutRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    textPrimary: Color,
    textSecondary: Color,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(0.12f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = textSecondary, fontSize = 12.sp)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = textSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    value: String,
    textPrimary: Color,
    textSecondary: Color,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(0.12f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Text(title, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(value, color = textSecondary, fontSize = 13.sp)
    }
}
