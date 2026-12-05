package app.gfont.andriod

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import app.gfont.andriod.core.ads.UnityAdsManager
import app.gfont.andriod.core.crash.CrashHandler
import app.gfont.andriod.core.database.AppDatabase
import app.gfont.andriod.core.download.FontDownloadManager
import app.gfont.andriod.core.network.CdnFontStreamer
import app.gfont.andriod.core.network.NetworkMonitor
import app.gfont.andriod.core.network.RetrofitClient
import app.gfont.andriod.core.review.InAppReviewManager
import app.gfont.andriod.core.theme.GFontTheme
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.core.theme.ThemeState
import app.gfont.andriod.core.update.InAppUpdateManager
import app.gfont.andriod.core.update.UpdateState
import app.gfont.andriod.domain.model.FontItem
import app.gfont.andriod.domain.repository.FontRepository
import app.gfont.andriod.domain.repository.NotoRepository
import app.gfont.andriod.ui.components.CodeExportBottomSheet
import app.gfont.andriod.ui.components.Ios17ToastHUD
import app.gfont.andriod.ui.components.IosToastData
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.ui.components.RevenueCatPaywall
import app.gfont.andriod.ui.components.UnityBannerAd
import app.gfont.andriod.ui.components.LocalIosToast
import kotlinx.coroutines.delay
import app.gfont.andriod.ui.navigation.FloatingBottomBar
import app.gfont.andriod.ui.navigation.Screen
import app.gfont.andriod.ui.screens.about.AboutScreen
import app.gfont.andriod.ui.screens.about.LegalWebScreen
import app.gfont.andriod.ui.screens.catalog.FontsCatalogScreen
import app.gfont.andriod.ui.screens.detail.FontDetailScreen
import app.gfont.andriod.ui.screens.favorites.FavoritesScreen
import app.gfont.andriod.ui.screens.icons.MaterialSymbolsScreen
import app.gfont.andriod.ui.screens.noto.NotoUniverseScreen
import app.gfont.andriod.ui.screens.onboarding.OnboardingScreen
import app.gfont.andriod.ui.screens.splash.SplashScreen
import kotlinx.coroutines.launch

enum class AppState { SPLASH, ONBOARDING, MAIN }
enum class LegalScreen { NONE, PRIVACY, TERMS }

// In-app Comprehensive Privacy Policy
private val PRIVACY_SECTIONS = listOf(
    true  to "1. Overview & Effective Date",
    false to "Effective Date: {CURRENT_DATE}. This Privacy Policy explains how G-Font processes information. We are committed to absolute user privacy and transparent open-source typography delivery.",
    true  to "2. Zero Personal Data Collection",
    false to "G-Font does NOT collect, store, transmit, or monetize any personally identifiable information (PII). There are no user registrations, no passwords, no phone number requirements, and no social media logins. You can use 100% of G-Font completely anonymously.",
    true  to "3. Network Communication with Google CDN",
    false to "Font catalog listings, preview glyphs, and downloadable font packages are retrieved directly from Google Fonts public servers (fonts.googleapis.com and fonts.gstatic.com). When you browse or download a font, your device establishes a direct encrypted HTTPS connection with Google. G-Font does not run any intermediate tracking servers and never logs your search queries or download activity.",
    true  to "4. Local Sandboxed Storage",
    false to "Your bookmarked favorite fonts and customized preview settings are saved strictly on your local device using a private, sandboxed SQLite Room database. This data never leaves your device and is never uploaded anywhere.",
    true  to "5. Device Permissions Explained",
    false to "INTERNET: Essential to query font metadata and download font files directly from Google's CDN. WRITE_EXTERNAL_STORAGE (Android 9 and below): Only required on legacy Android versions to write ZIP archives into your public Downloads folder. POST_NOTIFICATIONS (Android 13+): Used exclusively to inform you when a font package ZIP has finished downloading or when an app update is available. We never send advertising notifications.",
    true  to "6. Advertising & Monetization",
    false to "To keep G-Font free and support ongoing maintenance and font package delivery, G-Font displays non-intrusive advertisements (banner, interstitial, and opt-in rewarded video ads) provided by Unity Ads (Unity Technologies). Unity Ads may process device technical data (such as IP address, device identifiers, and ad interaction events) in accordance with Unity's Privacy Policy (https://unity.com/legal/game-player-and-app-user-privacy-policy). G-Font does not sell personal data or track users across unrelated third-party apps.",
    true  to "7. GDPR & CCPA Compliance",
    false to "Because G-Font collects zero personal information, your rights under the European Union General Data Protection Regulation (GDPR) and California Consumer Privacy Act (CCPA) are inherently protected by design.",
    true  to "8. Contact & Legal Inquiries",
    false to "For any privacy questions, security disclosures, or concerns, please contact our official developer team at: support@amanblaze.in"
)

// In-app Comprehensive Terms of Service
private val TERMS_SECTIONS = listOf(
    true  to "1. Acceptance of Terms",
    false to "Effective Date: {CURRENT_DATE}. By downloading, installing, or using G-Font, you agree to comply with these Terms of Service. If you do not agree to these terms, please discontinue using and uninstall the application.",
    true  to "2. Open Source Font Licensing (OFL 1.1 & Apache 2.0)",
    false to "All font families delivered through G-Font are licensed under recognized open-source licenses, primarily the SIL Open Font License (OFL Version 1.1) or the Apache License Version 2.0. Each ZIP archive downloaded via G-Font contains the full license file (OFL.txt). You are permitted to use these fonts in personal, commercial, digital, and print projects in accordance with each typeface's individual open-source license.",
    true  to "3. Independent Tool & Trademark Disclaimer",
    false to "G-Font is an independent open-source utility developed for designers and developers. G-Font is NOT affiliated with, sponsored by, or endorsed by Google LLC. 'Google Fonts', 'Material Symbols', and 'Android' are trademarks of Google LLC.",
    true  to "4. Permitted Use & ZIP Archive Packages",
    false to "You may use G-Font to browse, test variable font axes, inspect typographic weights, and download font packages (containing both TTF and OTF formats) for legitimate design and software development purposes. You agree not to attempt to reverse engineer, decompile, or launch automated Denial-of-Service attacks against font servers.",
    true  to "5. Disclaimer of Warranties",
    false to "G-Font is provided on an 'AS IS' and 'AS AVAILABLE' basis without warranties of any kind, whether express or implied. We do not guarantee uninterrupted server availability or typographic perfection across all global scripts.",
    true  to "6. Limitation of Liability",
    false to "To the maximum extent permitted under applicable law, G-Font and its contributors shall not be liable for any direct, indirect, incidental, or consequential damages arising out of the use or inability to use the application or downloaded font files.",
    true  to "7. Contact & Support",
    false to "For licensing inquiries, bug reports, or legal inquiries, please reach out to: support@amanblaze.in"
)

class MainActivity : ComponentActivity() {

    private lateinit var updateManager: InAppUpdateManager
    private lateinit var reviewManager: InAppReviewManager
    private lateinit var fontDownloadManager: FontDownloadManager
    private lateinit var networkMonitor: NetworkMonitor

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) Toast.makeText(this, "Storage permission needed to download fonts", Toast.LENGTH_SHORT).show()
    }

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* silent */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        CrashHandler.install(this)

        val prefs = getSharedPreferences("gfont_prefs", Context.MODE_PRIVATE)
        val didCrash = prefs.getBoolean(CrashHandler.PREF_CRASHED, false) || intent.getBooleanExtra("recovered_from_crash", false)
        if (didCrash) {
            prefs.edit().remove(CrashHandler.PREF_CRASHED).apply()
        }

        val hasCompletedOnboarding = prefs.getBoolean("onboarding_completed", false)
        val sessionCount = prefs.getInt("session_count", 0)
        prefs.edit().putInt("session_count", sessionCount + 1).apply()

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val fontStreamer = CdnFontStreamer(applicationContext)
        val notoRepo = NotoRepository()
        val retrofit = RetrofitClient.build(cacheDir)
        val apiService = retrofit.create(app.gfont.andriod.core.network.GoogleFontsApiService::class.java)
        val repository = FontRepository(
            context = applicationContext,
            fontDao = database.fontDao(),
            favoriteDao = database.favoriteDao(),
            apiService = apiService,
            cdnStreamer = fontStreamer
        )

        updateManager = InAppUpdateManager(this)
        reviewManager = InAppReviewManager(applicationContext)
        fontDownloadManager = FontDownloadManager(applicationContext)
        networkMonitor = NetworkMonitor(applicationContext)

        reviewManager.incrementSession()
        lifecycleScope.launch { repository.initializeDatabaseIfEmpty() }

        setContent {
            val themeState = remember { ThemeState(initialDark = true) }
            var iosToastData by remember { mutableStateOf<app.gfont.andriod.ui.components.IosToastData?>(null) }

            LaunchedEffect(iosToastData?.id) {
                if (iosToastData != null) {
                    kotlinx.coroutines.delay(2500)
                    iosToastData = null
                }
            }

            LaunchedEffect(Unit) {
                if (didCrash) {
                    kotlinx.coroutines.delay(600)
                    iosToastData = app.gfont.andriod.ui.components.IosToastData(
                        title = "App Recovered",
                        subtitle = "Restored safely after unexpected shutdown"
                    )
                }
            }
            val isOnline by networkMonitor.isOnline.collectAsState(initial = true)
            val updateState by updateManager.updateState.collectAsState()

            CompositionLocalProvider(LocalThemeState provides themeState,
                app.gfont.andriod.ui.components.LocalIosToast provides { title, subtitle -> iosToastData = app.gfont.andriod.ui.components.IosToastData(title, subtitle) }) {
                GFontTheme(darkTheme = themeState.isDark.value) {
                    var appState by remember { mutableStateOf(AppState.SPLASH) }
                    var currentScreen by remember { mutableStateOf(Screen.FONTS) }
                    var selectedFontForDetail by remember { mutableStateOf<FontItem?>(null) }
                    var selectedFontPreviewText by remember { mutableStateOf<String?>(null) }
                    var selectedFontForCode by remember { mutableStateOf<FontItem?>(null) }
                    var isIconSheetOpen by remember { mutableStateOf(false) }
                    var legalScreen by remember { mutableStateOf(LegalScreen.NONE) }

                    BackHandler(enabled = selectedFontForDetail != null) {
                        selectedFontForDetail = null
                        selectedFontPreviewText = null
                        UnityAdsManager.recordActionAndMaybeShowInterstitial(this@MainActivity) {}
                    }
                    BackHandler(enabled = legalScreen != LegalScreen.NONE) { legalScreen = LegalScreen.NONE }

                    val fonts by repository.getAllFonts().collectAsState(initial = emptyList())
                    val favoriteEntities by repository.getFavorites().collectAsState(initial = emptyList())

                    val fontsWithFavoriteStatus = remember(fonts, favoriteEntities) {
                        val favoriteFamilies = favoriteEntities.map { it.family }.toSet()
                        fonts.map { font ->
                            if (favoriteFamilies.contains(font.family)) font.copy(isFavorite = true) else font
                        }
                    }

                    val favoriteFontsList = remember(fontsWithFavoriteStatus) {
                        fontsWithFavoriteStatus.filter { it.isFavorite }
                    }
                    val updateReadyBanner = updateState is UpdateState.ReadyToInstall

                    when (appState) {
                        AppState.SPLASH -> SplashScreen(onSplashFinished = {
                            appState = if (hasCompletedOnboarding) AppState.MAIN else AppState.ONBOARDING
                        })
                        AppState.ONBOARDING -> OnboardingScreen(onFinished = {
                            prefs.edit().putBoolean("onboarding_completed", true).apply()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            appState = AppState.MAIN
                        })
                        AppState.MAIN -> {
                            Box(modifier = Modifier.fillMaxSize().background(ShadcnTheme.colors.background)) {

                                val isAdFree by RevenueCatManager.isAdFree.collectAsState()
                                var showPaywall by remember { mutableStateOf(false) }
                                val isDark = LocalThemeState.current.isDark.value
                                var fontPendingDownload by remember { mutableStateOf<FontItem?>(null) }

                                val executeFontDownload: (FontItem) -> Unit = { fontToDownload ->
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                                        ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                                        storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                    } else {
                                        lifecycleScope.launch {
                                            val result = fontDownloadManager.downloadFont(fontToDownload)
                                            Toast.makeText(applicationContext, result.message, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }

                                val requestFontDownload: (FontItem) -> Unit = { targetFont ->
                                    reviewManager.incrementAction()
                                    if (reviewManager.shouldShowReview()) {
                                        lifecycleScope.launch {
                                            reviewManager.requestReview(this@MainActivity)
                                        }
                                    }
                                    if (isAdFree || !isOnline || !UnityAdsManager.isRewardedLoaded.value) {
                                        executeFontDownload(targetFont)
                                    } else {
                                        fontPendingDownload = targetFont
                                    }
                                }

                                // Base screen (always preserved in composition)
                                when (currentScreen) {
                                    Screen.FONTS -> FontsCatalogScreen(
                                        fonts = fontsWithFavoriteStatus,
                                        onFontClick = { font ->
                                            selectedFontForDetail = font
                                            selectedFontPreviewText = null
                                            reviewManager.incrementAction()
                                            if (reviewManager.shouldShowReview()) {
                                                lifecycleScope.launch {
                                                    reviewManager.requestReview(this@MainActivity)
                                                }
                                            }
                                        },
                                        onFontClickWithPreview = { font, preview ->
                                            selectedFontForDetail = font
                                            selectedFontPreviewText = preview
                                            reviewManager.incrementAction()
                                            if (reviewManager.shouldShowReview()) {
                                                lifecycleScope.launch {
                                                    reviewManager.requestReview(this@MainActivity)
                                                }
                                            }
                                        },
                                        onFavoriteToggle = { fontId ->
                                            fontsWithFavoriteStatus.firstOrNull { it.id == fontId }?.let { found ->
                                                lifecycleScope.launch {
                                                    repository.toggleFavorite(found.family)
                                                    reviewManager.incrementAction()
                                                    if (reviewManager.shouldShowReview()) {
                                                        reviewManager.requestReview(this@MainActivity)
                                                    }
                                                }
                                            }
                                        }
                                    )
                                    Screen.NOTO -> NotoUniverseScreen(
                                        repository = notoRepo,
                                        onScriptClick = { Toast.makeText(applicationContext, "Selected ${it.scriptName}", Toast.LENGTH_SHORT).show() },
                                        onFontClick = { fontName ->
                                            fontsWithFavoriteStatus.firstOrNull { it.family.equals(fontName, ignoreCase = true) }?.let {
                                                selectedFontForDetail = it
                                            } ?: Toast.makeText(applicationContext, "$fontName details", Toast.LENGTH_SHORT).show()
                                        },
                                        onDownloadClick = { fontName ->
                                            val matched = fontsWithFavoriteStatus.firstOrNull { it.family.equals(fontName, ignoreCase = true) }
                                            val targetFont = matched ?: app.gfont.andriod.domain.model.FontItem(
                                                id = fontName.lowercase().replace(" ", "-"),
                                                family = fontName,
                                                category = app.gfont.andriod.domain.model.FontCategory.SANS_SERIF,
                                                variants = listOf("regular"),
                                                subsets = listOf("latin"),
                                                version = "v1.0",
                                                lastModified = "",
                                                designer = "Google Noto Team",
                                                popularityRank = 100,
                                                ttfUrl = "https://fonts.gstatic.com/s/${fontName.lowercase().replace(" ", "")}/v1/regular.ttf"
                                            )
                                            requestFontDownload(targetFont)
                                        }
                                    )
                                    Screen.ICONS -> MaterialSymbolsScreen(
                                        onSheetStateChange = { isIconSheetOpen = it }
                                    )
                                    Screen.FAVORITES -> FavoritesScreen(
                                        favoriteFonts = favoriteFontsList,
                                        onFontClick = { font ->
                                            selectedFontForDetail = font
                                        },
                                        onFavoriteToggle = { fontId ->
                                            fontsWithFavoriteStatus.firstOrNull { it.id == fontId }?.let { found ->
                                                lifecycleScope.launch { repository.toggleFavorite(found.family) }
                                            }
                                        }
                                    )
                                    Screen.ABOUT -> AboutScreen(
                                        onPrivacyClick = { legalScreen = LegalScreen.PRIVACY },
                                        onTermsClick = { legalScreen = LegalScreen.TERMS }
                                    )
                                }

                                // Detail Screen (Overlaid on top without destroying catalog state)
                                if (selectedFontForDetail != null) {
                                    val activeFont = fontsWithFavoriteStatus.firstOrNull { it.id == selectedFontForDetail!!.id } ?: selectedFontForDetail!!
                                    fun checkReviewAction() {
                                        reviewManager.incrementAction()
                                        if (reviewManager.shouldShowReview()) {
                                            lifecycleScope.launch {
                                                reviewManager.requestReview(this@MainActivity)
                                            }
                                        }
                                    }

                                    FontDetailScreen(
                                        font = activeFont,
                                        allFonts = fontsWithFavoriteStatus,
                                        initialPreviewText = selectedFontPreviewText,
                                        onBackClick = {
                                            selectedFontForDetail = null
                                            selectedFontPreviewText = null
                                            UnityAdsManager.recordActionAndMaybeShowInterstitial(this@MainActivity) {}
                                        },
                                        onDownloadClick = {
                                            requestFontDownload(activeFont)
                                        },
                                        onFavoriteToggle = {
                                            lifecycleScope.launch {
                                                repository.toggleFavorite(activeFont.family)
                                                checkReviewAction()
                                            }
                                        },
                                        isFavorite = activeFont.isFavorite
                                    )
                                }

                                // Legal Web Screens
                                if (legalScreen == LegalScreen.PRIVACY) {
                                    LegalWebScreen(
                                        title = "Privacy Policy",
                                        url = "",
                                        fallbackText = "",
                                        sections = PRIVACY_SECTIONS,
                                        onBack = { legalScreen = LegalScreen.NONE }
                                    )
                                } else if (legalScreen == LegalScreen.TERMS) {
                                    LegalWebScreen(
                                        title = "Terms of Service",
                                        url = "",
                                        fallbackText = "",
                                        sections = TERMS_SECTIONS,
                                        onBack = { legalScreen = LegalScreen.NONE }
                                    )
                                }

                                if (selectedFontForCode != null) {
                                    CodeExportBottomSheet(
                                        family = selectedFontForCode!!.family,
                                        onDismissRequest = { selectedFontForCode = null }
                                    )
                                }

                                // iOS 17 Dynamic Island Toast HUD
                                Ios17ToastHUD(
                                    toast = iosToastData,
                                    modifier = Modifier.align(Alignment.TopCenter)
                                )

                                // Offline banner
                                AnimatedVisibility(
                                    visible = !isOnline,
                                    enter = slideInVertically() + fadeIn(),
                                    exit = slideOutVertically() + fadeOut(),
                                    modifier = Modifier.align(Alignment.TopCenter)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth()
                                            .background(Color(0xFFDC2626))
                                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.WifiOff, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("No internet — showing cached data", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }

                                // Rewarded Ad Download Confirmation Dialog
                                if (fontPendingDownload != null) {
                                    val targetFont = fontPendingDownload!!
                                    AlertDialog(
                                        onDismissRequest = { fontPendingDownload = null },
                                        title = {
                                            Text(
                                                text = "Download ${targetFont.family}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = ShadcnTheme.colors.foreground
                                            )
                                        },
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Watch a short sponsored video to support G-Font and unlock the complete font package (includes TTF, OTF, and OFL license).",
                                                    fontSize = 14.sp,
                                                    color = ShadcnTheme.colors.mutedForeground
                                                )
                                                Spacer(Modifier.height(14.dp))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5))
                                                        .clickable {
                                                            fontPendingDownload = null
                                                            showPaywall = true
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Star,
                                                            contentDescription = null,
                                                            tint = Color(0xFFF59E0B),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            "Remove Ads",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = ShadcnTheme.colors.foreground
                                                        )
                                                    }
                                                    Icon(
                                                        Icons.Rounded.ChevronRight,
                                                        contentDescription = null,
                                                        tint = ShadcnTheme.colors.mutedForeground,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        confirmButton = {
                                            Button(
                                                onClick = {
                                                    fontPendingDownload = null
                                                    UnityAdsManager.showRewarded(
                                                        activity = this@MainActivity,
                                                        onRewardEarned = {
                                                            executeFontDownload(targetFont)
                                                        },
                                                        onSkipped = {
                                                            Toast.makeText(
                                                                applicationContext,
                                                                "Video was not completed. Watch full video to download.",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        },
                                                        onUnavailable = {
                                                            executeFontDownload(targetFont)
                                                        }
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ShadcnTheme.colors.primary,
                                                    contentColor = ShadcnTheme.colors.primaryForeground
                                                )
                                            ) {
                                                Text("Watch Ad & Download", fontWeight = FontWeight.SemiBold)
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                onClick = { fontPendingDownload = null }
                                            ) {
                                                Text(
                                                    "Cancel",
                                                    color = ShadcnTheme.colors.mutedForeground,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        },
                                        containerColor = ShadcnTheme.colors.surface,
                                        textContentColor = ShadcnTheme.colors.foreground
                                    )
                                }

                                val showNav = selectedFontForDetail == null && legalScreen == LegalScreen.NONE && !isIconSheetOpen && selectedFontForCode == null
                                if (showNav) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Display Bottom Banner on screens without in-feed ads (avoids Unity Ads single-placement collisions)
                                        if (currentScreen == Screen.FAVORITES) {
                                            UnityBannerAd(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp)
                                            )
                                        }
                                        FloatingBottomBar(
                                            currentScreen = currentScreen,
                                            onScreenSelected = { currentScreen = it },
                                            updateReadyBanner = updateReadyBanner
                                        )
                                    }
                                }

                                RevenueCatPaywall(
                                    isOpen = showPaywall,
                                    onDismiss = { showPaywall = false },
                                    onPurchaseSuccess = {
                                        Toast.makeText(applicationContext, "All ads removed permanently.", Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateManager.checkForUpdate(this)
        RevenueCatManager.refreshCustomerInfo()
    }

    override fun onDestroy() {
        super.onDestroy()
        updateManager.cleanup()
    }
}
