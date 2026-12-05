package app.gfont.andriod.ui.screens.detail

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.engine.VariableAxisEngine
import app.gfont.andriod.core.network.FontLoaderHelper
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.core.theme.rememberWindowInfo
import app.gfont.andriod.domain.model.FontItem
import app.gfont.andriod.domain.model.FontStyleItem
import app.gfont.andriod.ui.components.NativeAdCard
import app.gfont.andriod.ui.components.UnityBannerAd
import app.gfont.andriod.domain.model.getSortedStyleItems
import app.gfont.andriod.ui.components.CodeExportBottomSheet
import app.gfont.andriod.ui.components.FontComparatorModal
import app.gfont.andriod.ui.components.GlyphInspectorModal
import app.gfont.andriod.ui.components.LiquidGlassCard
import app.gfont.andriod.ui.components.LocalIosToast
import app.gfont.andriod.ui.components.VariableAxisSlider
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontDetailScreen(
    font: FontItem,
    allFonts: List<FontItem> = emptyList(),
    initialPreviewText: String? = null,
    onBackClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onFavoriteToggle: (() -> Unit)? = null,
    isFavorite: Boolean = false,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackClick)
    val isDark = LocalThemeState.current.isDark.value
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val showIosToast = LocalIosToast.current
    val windowInfo = rememberWindowInfo()

    val isEmojiFont = remember(font.family) { font.family.contains("Emoji", ignoreCase = true) }

    val hasLatin = remember(font.subsets) {
        font.subsets.any { it.contains("latin", ignoreCase = true) }
    }

    // Check if the font is specifically and explicitly intended for a non-Latin script
    val isExplicitNonLatin = remember(font.family, font.subsets, hasLatin) {
        val nonLatinInName = font.family.contains("Devanagari", ignoreCase = true) ||
                font.family.contains("Hindi", ignoreCase = true) ||
                font.family.contains("Arabic", ignoreCase = true) ||
                font.family.contains("Nastaliq", ignoreCase = true) ||
                font.family.contains("Japanese", ignoreCase = true) ||
                font.family.contains("Korean", ignoreCase = true) ||
                font.family.contains("Chinese", ignoreCase = true) ||
                font.family.contains("Bengali", ignoreCase = true) ||
                font.family.contains("Tamil", ignoreCase = true) ||
                font.family.contains("Telugu", ignoreCase = true) ||
                font.family.contains("Gujarati", ignoreCase = true) ||
                font.family.contains("Gurmukhi", ignoreCase = true) ||
                font.family.contains("Thai", ignoreCase = true) ||
                font.family.contains("Hebrew", ignoreCase = true) ||
                font.family.contains("Tibetan", ignoreCase = true) ||
                font.family.contains("Khmer", ignoreCase = true) ||
                font.family.contains("Myanmar", ignoreCase = true) ||
                font.family.contains("Sinhala", ignoreCase = true) ||
                font.family.contains("Ethiopic", ignoreCase = true) ||
                font.family.endsWith(" SC", ignoreCase = true) ||
                font.family.endsWith(" TC", ignoreCase = true) ||
                font.family.endsWith(" HK", ignoreCase = true) ||
                font.family.endsWith(" JP", ignoreCase = true) ||
                font.family.endsWith(" KR", ignoreCase = true)

        nonLatinInName || (!hasLatin && font.subsets.isNotEmpty())
    }

    val defaultSentence = remember(font.family, font.subsets, isExplicitNonLatin, hasLatin, initialPreviewText) {
        when {
            isEmojiFont ->
                "😀 😃 😄 😁 😆 😅 😂 🤣 😊 😇 🙂 🙃 😉 😌 😍 🥰 😘 😗 😙 😚 😋 😛 😝 😜 🤪 🤨 🧐 🤓 😎 🤩 🥳"
            !initialPreviewText.isNullOrBlank() ->
                initialPreviewText
            isExplicitNonLatin -> {
                when {
                    font.family.contains("Devanagari", ignoreCase = true) || font.family.contains("Hindi", ignoreCase = true) || (!hasLatin && font.subsets.contains("devanagari")) ->
                        "सभी मनुष्यों को गौरव और अधिकारों के मामले में जन्मजात स्वतन्त्रता प्राप्त है।"
                    font.family.contains("Arabic", ignoreCase = true) || font.family.contains("Nastaliq", ignoreCase = true) || (!hasLatin && font.subsets.contains("arabic")) ->
                        "الخط العربي فن أصيل يعبر عن الجمال والإبداع."
                    font.family.contains("Japanese", ignoreCase = true) || font.family.endsWith(" JP", ignoreCase = true) || (!hasLatin && font.subsets.contains("japanese")) ->
                        "すべての人間は、生まれながらにして自由であり、尊厳と権利とについて平等である。"
                    font.family.contains("Korean", ignoreCase = true) || font.family.endsWith(" KR", ignoreCase = true) || (!hasLatin && font.subsets.contains("korean")) ->
                        "모든 인간은 태어날 때부터 자유로우며 그 존엄과 권리에 있어 동등하다."
                    font.family.contains("Chinese", ignoreCase = true) || font.family.endsWith(" SC", ignoreCase = true) || font.family.endsWith(" TC", ignoreCase = true) || font.family.endsWith(" HK", ignoreCase = true) || (!hasLatin && font.subsets.any { it.startsWith("chinese") }) ->
                        "人人生而自由，在尊严和权利上一律平等。"
                    font.family.contains("Bengali", ignoreCase = true) || (!hasLatin && font.subsets.contains("bengali")) ->
                        "সকল মানুষ সমান মর্যাদা এবং অধিকার নিয়ে জন্মগ্রহণ করে।"
                    font.family.contains("Tamil", ignoreCase = true) || (!hasLatin && font.subsets.contains("tamil")) ->
                        "மனிதப் பிறவியினர் அனைவரும் சுதந்திரமாகவே பிறக்கின்றனர்."
                    font.family.contains("Telugu", ignoreCase = true) || (!hasLatin && font.subsets.contains("telugu")) ->
                        "ప్రతిపత్తిస్వత్వముల విషయమున మానవులెల్లరును స్వతంత్రులు."
                    font.family.contains("Gujarati", ignoreCase = true) || (!hasLatin && font.subsets.contains("gujarati")) ->
                        "બધા માનવીઓ જન્મથી સ્વતંત્ર અને સમાન છે."
                    font.family.contains("Gurmukhi", ignoreCase = true) || (!hasLatin && font.subsets.contains("gurmukhi")) ->
                        "ਸਾਰੇ ਮਨੁੱਖ ਆਜ਼ਾਦ ਅਤੇ ਸਨਮਾਨ ਵਿੱਚ ਬਰਾਬਰ ਪੈਦਾ ਹੋਏ ਹਨ।"
                    font.family.contains("Thai", ignoreCase = true) || (!hasLatin && font.subsets.contains("thai")) ->
                        "มนุษย์ทุกคนเกิดมามีอิสระและเสมอภาคกันในศักดิ์ศรีและสิทธิ"
                    font.family.contains("Hebrew", ignoreCase = true) || (!hasLatin && font.subsets.contains("hebrew")) ->
                        "כל בני אדם נולדו בני חורין ושווים בערכם ובזכויותיהם."
                    !hasLatin && font.subsets.contains("cyrillic") ->
                        "Съешь же ещё этих мягких французских булок, да выпей чаю."
                    else ->
                        "The quick brown fox jumps over the lazy dog"
                }
            }
            font.samplePangram.isNotBlank() && font.samplePangram != "Sphinx of black quartz judge my vow." ->
                font.samplePangram
            else ->
                "The quick brown fox jumps over the lazy dog"
        }
    }

    var customSentence by remember(font.id) { mutableStateOf(defaultSentence) }
    var stylesPreviewText by remember(font.id) { mutableStateOf(defaultSentence) }
    var stylesFontSize by remember { mutableFloatStateOf(36f) }
    var selectedDetailTab by remember { mutableIntStateOf(1) } // Default to 1 (Styles) as requested!

    val sortedStyles = remember(font.id) { font.getSortedStyleItems() }

    var axes by remember { mutableStateOf(VariableAxisEngine.parseAvailableAxes(font.family)) }
    var isBreathingAnimationActive by remember { mutableStateOf(false) }
    var showGlyphModal by remember { mutableStateOf(false) }
    var showCodeModal by remember { mutableStateOf(false) }
    var showComparatorModal by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val animatedWeight by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weightBreathing"
    )

    val currentWeight = if (isBreathingAnimationActive) animatedWeight else (axes.firstOrNull { it.tag == "wght" }?.currentValue ?: 400f)
    val currentWidth = axes.firstOrNull { it.tag == "wdth" }?.currentValue ?: 100f
    val currentSlant = axes.firstOrNull { it.tag == "slnt" }?.currentValue ?: 0f
    val currentOpsz = axes.firstOrNull { it.tag == "opsz" }?.currentValue ?: 14f

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = if (isDark) Color.Black else Color.White,
        checkedTrackColor = if (isDark) Color.White else Color.Black,
        uncheckedThumbColor = if (isDark) Color(0xFF71717A) else Color(0xFFA1A1AA),
        uncheckedTrackColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
    )

    // Cached file in disk
    val safeName = remember(font.family) { font.family.replace(" ", "_").lowercase() + ".ttf" }
    val cachedFontFile = remember(font.family) { File(File(context.cacheDir, "fonts"), safeName) }

    var loadedFontFamily by remember(font.id) {
        mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily(font.family, context))
    }
    LaunchedEffect(font.id, font.ttfUrl) {
        if (loadedFontFamily == null) {
            loadedFontFamily = FontLoaderHelper.loadFontAsync(context, font.family, font.ttfUrl, font.category)
        }
    }

    val variationSettings = remember(currentWeight, currentWidth, currentSlant, currentOpsz) {
        FontVariation.Settings(
            FontVariation.weight(currentWeight.toInt().coerceIn(100, 900)),
            FontVariation.width(currentWidth.coerceIn(25f, 200f)),
            FontVariation.slant(currentSlant.coerceIn(-90f, 90f)),
            FontVariation.Setting("opsz", currentOpsz.coerceIn(6f, 144f))
        )
    }

    val variableFontFamily = remember(font.id, variationSettings, loadedFontFamily) {
        if (cachedFontFile.exists() && cachedFontFile.length() > 500) {
            try {
                FontFamily(Font(cachedFontFile, variationSettings = variationSettings))
            } catch (e: Exception) {
                null
            }
        } else null
    }

    val realFontFamily = variableFontFamily ?: loadedFontFamily ?: FontLoaderHelper.getCategoryFallback(font.category)

    val emojiCategories = remember {
        listOf(
            "Smileys" to "😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 😉 😇 🥰 😍 🤩 😘 😋 😛 😜 🤪 😎 🥳 🤠 🥺 😭 😱",
            "Gestures" to "👋 🤚 🖐️ ✋ 🖖 🫱 🫲 👌 🤌 🤏 ✌️ 🤞 🫰 🤟 🤘 🤙 👍 👎 👏 🙌 🫶 🙏 💪",
            "Hearts & Vibes" to "❤️ 🧡 💛 💚 💙 💜 🖤 🤍 💔 ❤️‍🔥 💖 💗 💓 💞 💕 ✨ 🌟 💫 🔥 💥 💯 🎉 🎈",
            "Objects & Fun" to "🍕 🍔 🍟 🍿 🍩 🍦 🍰 ☕ 🧋 🚀 🛸 🚗 🏎️ 📱 💻 🎮 🎯 ⚽ 🏀 🎸 🎹 🎨 🎭"
        )
    }

    Scaffold(
        containerColor = ShadcnTheme.colors.background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ShadcnTheme.colors.background)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                UnityBannerAd(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    val titleFontSize = remember(font.family) {
                        when {
                            font.family.length > 22 -> 14.sp
                            font.family.length > 15 -> 15.5.sp
                            font.family.length > 11 -> 16.5.sp
                            else -> 18.sp
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth().padding(end = 4.dp)) {
                        Text(
                            text = font.family,
                            color = ShadcnTheme.colors.foreground,
                            fontWeight = FontWeight.Bold,
                            fontSize = titleFontSize,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${sortedStyles.size} Styles • ${font.category.displayName}",
                            color = ShadcnTheme.colors.mutedForeground,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = ShadcnTheme.colors.foreground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        if (onFavoriteToggle != null) {
                            IconButton(
                                onClick = onFavoriteToggle,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) Color.Red else ShadcnTheme.colors.foreground,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showComparatorModal = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.Compare, contentDescription = "Compare & Pair", tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = { showCodeModal = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = "Code", tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = "Download TTF", tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(20.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ShadcnTheme.colors.background)
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Google Fonts Style Navigation Pills: [ Specimen | Styles (18) | Glyphs | Pairing & About ]
            val tabs = listOf(
                "Specimen",
                "Styles (${sortedStyles.size})",
                "Glyphs",
                "Pairing & About"
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.indices.toList()) { index ->
                    val isSelected = selectedDetailTab == index
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary)
                            .clickable { selectedDetailTab = index }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tabs[index],
                            color = if (isSelected) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))

            // Tab Content
            when (selectedDetailTab) {
                0 -> {
                    // SPECIMEN & VARIABLE AXES
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Live Specimen Card
                        LiquidGlassCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (isEmojiFont) "Live Emoji Specimen" else "Live Specimen",
                                        color = ShadcnTheme.colors.mutedForeground,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Breathing", color = ShadcnTheme.colors.foreground, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = isBreathingAnimationActive,
                                            onCheckedChange = { isBreathingAnimationActive = it },
                                            colors = switchColors
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = customSentence,
                                        color = ShadcnTheme.colors.foreground,
                                        fontFamily = realFontFamily,
                                        fontSize = (30f * (currentOpsz / 14f).coerceIn(0.8f, 1.35f)).sp,
                                        fontWeight = FontWeight(currentWeight.toInt().coerceIn(100, 900)),
                                        fontStyle = if (currentSlant <= -4f) FontStyle.Italic else FontStyle.Normal,
                                        letterSpacing = ((currentWidth - 100f) / 100f * 1.5f).sp,
                                        lineHeight = (38f * (currentOpsz / 14f).coerceIn(0.8f, 1.35f)).sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                scaleX = (currentWidth / 100f).coerceIn(0.6f, 1.4f)
                                                transformOrigin = TransformOrigin(0f, 0.5f)
                                            }
                                    )
                                }

                                if (isEmojiFont) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(emojiCategories) { (label, sample) ->
                                            val isSelected = customSentence == sample
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary)
                                                    .clickable { customSentence = sample }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    label,
                                                    color = if (isSelected) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Variable Axes Card (4 Sliders)
                        LiquidGlassCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Variable Axes Sliders", color = ShadcnTheme.colors.foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = { axes = VariableAxisEngine.parseAvailableAxes(font.family) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Reset", fontSize = 12.sp, color = ShadcnTheme.colors.primary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                axes.forEachIndexed { index, axis ->
                                    VariableAxisSlider(
                                        axis = axis,
                                        onValueChange = { newVal ->
                                            val updated = axes.toMutableList()
                                            updated[index] = axis.copy(currentValue = newVal)
                                            axes = updated
                                        }
                                    )
                                }
                            }
                        }

                        // Sponsored Typography Card
                        NativeAdCard(
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Jump to Styles Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ShadcnTheme.colors.secondary)
                                .clickable { selectedDetailTab = 1 }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Explore all ${sortedStyles.size} Styles",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = ShadcnTheme.colors.foreground
                                    )
                                    Text(
                                        "Thin, Light, Regular, Medium, Bold, Black & Italics",
                                        fontSize = 11.sp,
                                        color = ShadcnTheme.colors.mutedForeground
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF0B57D0)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }

                1 -> {
                    // GOOGLE FONTS OFFICIAL STYLES VIEW
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Title Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Styles",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = ShadcnTheme.colors.foreground
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "${sortedStyles.size} Styles",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ShadcnTheme.colors.foreground
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Preview text input field (just like Google Fonts: "Type here to preview text")
                        OutlinedTextField(
                            value = stylesPreviewText,
                            onValueChange = { stylesPreviewText = it },
                            placeholder = {
                                Text(
                                    "Type here to preview text",
                                    color = ShadcnTheme.colors.mutedForeground,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF0B57D0),
                                unfocusedBorderColor = if (isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8),
                                focusedContainerColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5),
                                unfocusedContainerColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
                            ),
                            trailingIcon = {
                                if (stylesPreviewText.isNotBlank()) {
                                    IconButton(onClick = { stylesPreviewText = "" }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Clear",
                                            tint = ShadcnTheme.colors.mutedForeground,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                        )

                        Spacer(Modifier.height(12.dp))

                        // Font size control row (Stepper + slider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${stylesFontSize.toInt()}px",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ShadcnTheme.colors.foreground
                            )

                            Slider(
                                value = stylesFontSize,
                                onValueChange = { stylesFontSize = it },
                                valueRange = 18f..64f,
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF0B57D0),
                                    activeTrackColor = Color(0xFF0B57D0),
                                    inactiveTrackColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
                                )
                            )

                            // Quick preset pills
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(24f, 36f, 48f).forEach { sizePreset ->
                                    val isSel = stylesFontSize.toInt() == sizePreset.toInt()
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) Color(0xFF0B57D0) else if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                                            .clickable { stylesFontSize = sizePreset }
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "${sizePreset.toInt()}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) Color.White else ShadcnTheme.colors.foreground
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))

                        // All Styles List (Sorted Thin 100 to Black 900 + Italics)
                        val textToRender = if (stylesPreviewText.isBlank()) "Whereas recognition of the inherent dignity" else stylesPreviewText

                        sortedStyles.forEach { styleItem ->
                            FontStyleRowItem(
                                font = font,
                                styleItem = styleItem,
                                previewText = textToRender,
                                fontSize = stylesFontSize,
                                baseFontFamily = loadedFontFamily,
                                cachedFontFile = cachedFontFile,
                                onCopyCss = {
                                    val cssSnippet = "font-family: '${font.family}', ${font.category.apiValue};\nfont-weight: ${styleItem.weight};\nfont-style: ${if (styleItem.isItalic) "italic" else "normal"};"
                                    clipboardManager.setText(AnnotatedString(cssSnippet))
                                    showIosToast("Copied CSS", "${styleItem.displayName} CSS copied")
                                }
                            )
                        }

                        Spacer(Modifier.height(60.dp))
                    }
                }

                2 -> {
                    // GLYPHS VIEW
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LiquidGlassCard(onClick = { showGlyphModal = true }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        if (isEmojiFont) "Emoji Glyphs & Symbols" else "Unicode Glyphs & CharMap",
                                        color = ShadcnTheme.colors.foreground,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        if (isEmojiFont) "Browse hundreds of emojis & symbols" else "Inspect unicode ranges & character glyphs",
                                        color = ShadcnTheme.colors.mutedForeground,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ShadcnTheme.colors.mutedForeground)
                            }
                        }
                    }
                }

                3 -> {
                    // ABOUT & PAIRING
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LiquidGlassCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Font Pairing & Side-by-Side Studio",
                                            color = ShadcnTheme.colors.foreground,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            "Compare ${font.family} side-by-side or test headline + body pairing with 1,500+ fonts.",
                                            color = ShadcnTheme.colors.mutedForeground,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { showComparatorModal = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ShadcnTheme.colors.primary,
                                        contentColor = ShadcnTheme.colors.primaryForeground
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Compare, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Font Comparator Studio", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
                            }
                        }

                        LiquidGlassCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("About ${font.family}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ShadcnTheme.colors.foreground)
                                Text("Designer: ${font.designer}", fontSize = 13.sp, color = ShadcnTheme.colors.mutedForeground)
                                Text("Category: ${font.category.displayName}", fontSize = 13.sp, color = ShadcnTheme.colors.mutedForeground)
                                Text("Available Styles: ${sortedStyles.size}", fontSize = 13.sp, color = ShadcnTheme.colors.mutedForeground)
                                Text("License: Open Font License (OFL)", fontSize = 13.sp, color = ShadcnTheme.colors.mutedForeground)
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }

    if (showGlyphModal) {
        GlyphInspectorModal(
            onDismissRequest = { showGlyphModal = false },
            isEmoji = isEmojiFont
        )
    }

    if (showCodeModal) {
        CodeExportBottomSheet(family = font.family, onDismissRequest = { showCodeModal = false })
    }

    if (showComparatorModal) {
        FontComparatorModal(
            initialFontA = font,
            allFonts = allFonts,
            onDismissRequest = { showComparatorModal = false }
        )
    }
}

@Composable
fun FontStyleRowItem(
    font: FontItem,
    styleItem: FontStyleItem,
    previewText: String,
    fontSize: Float,
    baseFontFamily: FontFamily?,
    cachedFontFile: File?,
    onCopyCss: () -> Unit
) {
    val isDark = LocalThemeState.current.isDark.value

    // Build specific variation settings per style row for true variable rendering
    val styleFontFamily = remember(font.id, styleItem.variantKey, cachedFontFile?.exists()) {
        if (cachedFontFile != null && cachedFontFile.exists() && cachedFontFile.length() > 500) {
            try {
                val varSettings = FontVariation.Settings(
                    FontVariation.weight(styleItem.weight),
                    FontVariation.slant(if (styleItem.isItalic) -10f else 0f),
                    FontVariation.Setting("opsz", 24f)
                )
                FontFamily(Font(cachedFontFile, variationSettings = varSettings))
            } catch (_: Exception) {
                baseFontFamily
            }
        } else {
            baseFontFamily
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Style Header Line (Thin 100, Light 300, Bold 700, etc.)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = styleItem.displayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.mutedForeground
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Copy CSS",
                    fontSize = 11.sp,
                    color = Color(0xFF0B57D0),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onCopyCss)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Render sample text in this exact font weight and italic style
        Text(
            text = previewText,
            fontFamily = styleFontFamily ?: FontFamily.Default,
            fontSize = fontSize.sp,
            fontWeight = FontWeight(styleItem.weight),
            fontStyle = if (styleItem.isItalic) FontStyle.Italic else FontStyle.Normal,
            color = ShadcnTheme.colors.foreground,
            lineHeight = (fontSize * 1.25f).sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
    }
}
