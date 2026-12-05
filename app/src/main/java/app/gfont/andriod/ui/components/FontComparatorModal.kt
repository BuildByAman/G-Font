package app.gfont.andriod.ui.components

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.gfont.andriod.core.network.FontLoaderHelper
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.domain.model.FontCategory
import app.gfont.andriod.domain.model.FontItem

enum class ComparatorViewMode(val title: String) {
    SIDE_BY_SIDE("Side-by-Side"),
    HEADING_BODY("Heading + Body")
}

data class CuratedTypographyPair(
    val name: String,
    val headingFamily: String,
    val bodyFamily: String,
    val description: String
)

val CURATED_PAIRS = listOf(
    CuratedTypographyPair("Editorial Elegance", "Playfair Display", "Source Sans 3", "Serif headline + clean humanist body"),
    CuratedTypographyPair("Modern Tech", "Montserrat", "Roboto", "Geometric display + readable neo-grotesque"),
    CuratedTypographyPair("Clean Corporate", "Inter", "Open Sans", "Modern UI system font + open geometric sans"),
    CuratedTypographyPair("Warm Literary", "Lora", "Inter", "Calligraphic serif + digital sans"),
    CuratedTypographyPair("Bold Impact", "Oswald", "Lato", "Condensed display + balanced sans"),
    CuratedTypographyPair("Minimalist Luxury", "Cinzel", "Montserrat", "Roman proportions + geometric body"),
    CuratedTypographyPair("Friendly Creative", "Fraunces", "Outfit", "Vintage serif + rounded modern sans"),
    CuratedTypographyPair("Book & Article", "Merriweather", "Work Sans", "Sturdy book serif + versatile grotesque")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontComparatorModal(
    initialFontA: FontItem,
    allFonts: List<FontItem>,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val showToast = LocalIosToast.current
    val isDark = LocalThemeState.current.isDark.value
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current

    var localToastData by remember { mutableStateOf<IosToastData?>(null) }
    LaunchedEffect(localToastData?.id) {
        if (localToastData != null) {
            kotlinx.coroutines.delay(2200)
            localToastData = null
        }
    }
    val triggerToast: (String, String?) -> Unit = { title, subtitle ->
        localToastData = IosToastData(title = title, subtitle = subtitle)
    }

    var fontA by remember { mutableStateOf(initialFontA) }
    var fontB by remember {
        val typographyCandidates = allFonts.filter { font ->
            !font.family.contains("Material Icons", ignoreCase = true) &&
            !font.family.contains("Material Symbols", ignoreCase = true)
        }
        val fallback = typographyCandidates.firstOrNull { it.family != initialFontA.family && it.category != initialFontA.category }
            ?: typographyCandidates.firstOrNull { it.family != initialFontA.family }
            ?: initialFontA
        mutableStateOf(fallback)
    }

    var viewMode by remember { mutableStateOf(ComparatorViewMode.SIDE_BY_SIDE) }

    var sampleText by remember {
        mutableStateOf("Whereas recognition of the inherent dignity of all members of the human family is the foundation of freedom, justice and peace.")
    }
    var articleHeadline by remember {
        mutableStateOf("Design Is Intelligence Made Visible In Form & Typography")
    }
    var articleBody by remember {
        mutableStateOf("Good typography establishes an effortless visual hierarchy, ensuring harmonic reading flow and typographic delight across all modern viewports.")
    }

    var fontSizeA by remember { mutableFloatStateOf(28f) }
    var fontSizeB by remember { mutableFloatStateOf(16f) }
    var weightA by remember { mutableStateOf(FontWeight.Bold) }
    var weightB by remember { mutableStateOf(FontWeight.Normal) }

    var familyA by remember(fontA.family) { mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily(fontA.family, context)) }
    var familyB by remember(fontB.family) { mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily(fontB.family, context)) }

    LaunchedEffect(fontA.family) {
        if (familyA == null) {
            val ttfUrl = fontA.files["regular"] ?: fontA.files.values.firstOrNull() ?: ""
            familyA = FontLoaderHelper.loadFontAsync(context, fontA.family, ttfUrl, fontA.category)
        }
    }

    LaunchedEffect(fontB.family) {
        if (familyB == null) {
            val ttfUrl = fontB.files["regular"] ?: fontB.files.values.firstOrNull() ?: ""
            familyB = FontLoaderHelper.loadFontAsync(context, fontB.family, ttfUrl, fontB.category)
        }
    }

    var pickingForA by remember { mutableStateOf(false) }
    var pickingForB by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = ShadcnTheme.colors.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
            // ── Top Bar Header ───────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Font Pair & Comparator Studio",
                        color = ShadcnTheme.colors.foreground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Compare glyphs side-by-side or evaluate Heading & Body pairs",
                        color = ShadcnTheme.colors.mutedForeground,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShadcnTheme.colors.mutedForeground)
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── View Mode Switcher [ Side-by-Side | Heading + Body ] ─────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ShadcnTheme.colors.secondary)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ComparatorViewMode.values().forEach { mode ->
                    val isSel = viewMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSel) ShadcnTheme.colors.background else Color.Transparent)
                            .clickable {
                                viewMode = mode
                                if (mode == ComparatorViewMode.SIDE_BY_SIDE) {
                                    fontSizeA = 28f
                                    fontSizeB = 28f
                                    weightA = FontWeight.Normal
                                    weightB = FontWeight.Normal
                                } else {
                                    fontSizeA = 30f
                                    fontSizeB = 15f
                                    weightA = FontWeight.Bold
                                    weightB = FontWeight.Normal
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (mode == ComparatorViewMode.SIDE_BY_SIDE) Icons.Rounded.ViewColumn else Icons.AutoMirrored.Rounded.Article,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSel) ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                mode.title,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Font Selector Bar with 1-Tap Swap ────────────────────────────
            LiquidGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Font A Card Button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Color(0xFF1E1E28) else Color(0xFFF1F1F5))
                            .clickable { pickingForA = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            if (viewMode == ComparatorViewMode.SIDE_BY_SIDE) "FONT A" else "HEADING FONT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6366F1),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            fontA.family,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShadcnTheme.colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            fontA.category.displayName,
                            fontSize = 11.sp,
                            color = ShadcnTheme.colors.mutedForeground
                        )
                    }

                    // Swap Button
                    IconButton(
                        onClick = {
                            val temp = fontA
                            fontA = fontB
                            fontB = temp
                            showToast("Swapped", "${fontA.family} ⇄ ${fontB.family}")
                        },
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ShadcnTheme.colors.secondary)
                    ) {
                        Icon(
                            Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap Fonts",
                            tint = ShadcnTheme.colors.foreground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Font B Card Button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Color(0xFF1E1E28) else Color(0xFFF1F1F5))
                            .clickable { pickingForB = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            if (viewMode == ComparatorViewMode.SIDE_BY_SIDE) "FONT B" else "BODY FONT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            fontB.family,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShadcnTheme.colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            fontB.category.displayName,
                            fontSize = 11.sp,
                            color = ShadcnTheme.colors.mutedForeground
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Curated Pairing Recommendations ───────────────────────────────
            Text(
                "CURATED PAIR PRESETS",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.mutedForeground,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CURATED_PAIRS) { pair ->
                    val isCurrent = (fontA.family == pair.headingFamily && fontB.family == pair.bodyFamily)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isCurrent) Color(0xFF6366F1).copy(alpha = 0.2f)
                                else ShadcnTheme.colors.secondary
                            )
                            .border(
                                width = if (isCurrent) 1.5.dp else 0.dp,
                                color = if (isCurrent) Color(0xFF6366F1) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                val matchA = allFonts.firstOrNull { it.family.equals(pair.headingFamily, ignoreCase = true) }
                                val matchB = allFonts.firstOrNull { it.family.equals(pair.bodyFamily, ignoreCase = true) }
                                if (matchA != null) fontA = matchA
                                if (matchB != null) fontB = matchB
                                triggerToast("Pair Applied", "${pair.headingFamily} + ${pair.bodyFamily}")
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Column {
                            Text(
                                pair.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) Color(0xFF6366F1) else ShadcnTheme.colors.foreground
                            )
                            Text(
                                "${pair.headingFamily} + ${pair.bodyFamily}",
                                fontSize = 10.sp,
                                color = ShadcnTheme.colors.mutedForeground
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            // ── Sample Text & Sliders Control Box ─────────────────────────────
            LiquidGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (viewMode == ComparatorViewMode.SIDE_BY_SIDE) {
                        Text(
                            "Sample Text (Shared Across Both Fonts)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ShadcnTheme.colors.mutedForeground
                        )
                        OutlinedTextField(
                            value = sampleText,
                            onValueChange = { sampleText = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = ShadcnTheme.colors.foreground),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = false,
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )

                        // Quick sample presets
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val presets = listOf(
                                "Fox Sentence" to "The quick brown fox jumps over the lazy dog.",
                                "Alphabet" to "Aa Bb Cc Dd Ee Ff Gg Hh Ii Jj Kk Ll Mm Nn Oo Pp Qq Rr Ss Tt Uu Vv Ww Xx Yy Zz",
                                "Numbers" to "0 1 2 3 4 5 6 7 8 9 !@#$%^&*()_+",
                                "Headline" to "Digital Experiences Crafted With Care & Craftsmanship",
                                "Human Rights" to "Whereas recognition of the inherent dignity of all members of the human family is the foundation of freedom."
                            )
                            items(presets) { (title, text) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                                        .clickable { sampleText = text }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(title, fontSize = 11.sp, color = ShadcnTheme.colors.foreground)
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // Sliders for Font A & B
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Font A Size: ${fontSizeA.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.width(110.dp))
                            Slider(
                                value = fontSizeA,
                                onValueChange = { fontSizeA = it },
                                valueRange = 16f..56f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Font B Size: ${fontSizeB.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.width(110.dp))
                            Slider(
                                value = fontSizeB,
                                onValueChange = { fontSizeB = it },
                                valueRange = 16f..56f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        // Heading + Body Mode Controls
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Heading: ${fontSizeA.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.width(100.dp))
                            Slider(
                                value = fontSizeA,
                                onValueChange = { fontSizeA = it },
                                valueRange = 22f..48f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Body: ${fontSizeB.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.width(100.dp))
                            Slider(
                                value = fontSizeB,
                                onValueChange = { fontSizeB = it },
                                valueRange = 13f..22f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── LIVE CANVAS VIEW ─────────────────────────────────────────────
            Text(
                "LIVE TYPOGRAPHY PREVIEW",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.mutedForeground,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))

            if (viewMode == ComparatorViewMode.SIDE_BY_SIDE) {
                // Card A
                LiquidGlassCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Font A: ${fontA.family}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF6366F1)
                            )
                            Text("${fontSizeA.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.mutedForeground)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = sampleText,
                            fontSize = fontSizeA.sp,
                            fontWeight = weightA,
                            fontFamily = familyA ?: FontLoaderHelper.getCategoryFallback(fontA.category),
                            color = ShadcnTheme.colors.foreground,
                            lineHeight = (fontSizeA * 1.35f).sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Card B
                LiquidGlassCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Font B: ${fontB.family}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF10B981)
                            )
                            Text("${fontSizeB.toInt()}sp", fontSize = 12.sp, color = ShadcnTheme.colors.mutedForeground)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = sampleText,
                            fontSize = fontSizeB.sp,
                            fontWeight = weightB,
                            fontFamily = familyB ?: FontLoaderHelper.getCategoryFallback(fontB.category),
                            color = ShadcnTheme.colors.foreground,
                            lineHeight = (fontSizeB * 1.35f).sp
                        )
                    }
                }
            } else {
                // HEADING + BODY ARTICLE CARD
                LiquidGlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF6366F1).copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "EDITORIAL TYPOGRAPHY PAIR",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6366F1)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = articleHeadline,
                            fontSize = fontSizeA.sp,
                            fontWeight = weightA,
                            fontFamily = familyA ?: FontLoaderHelper.getCategoryFallback(fontA.category),
                            color = ShadcnTheme.colors.foreground,
                            lineHeight = (fontSizeA * 1.25f).sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "By Typography Studio • 5 min read",
                                fontSize = 12.sp,
                                fontFamily = familyB ?: FontLoaderHelper.getCategoryFallback(fontB.category),
                                color = ShadcnTheme.colors.mutedForeground
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), thickness = 0.5.dp)
                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = articleBody,
                            fontSize = fontSizeB.sp,
                            fontWeight = weightB,
                            fontFamily = familyB ?: FontLoaderHelper.getCategoryFallback(fontB.category),
                            color = ShadcnTheme.colors.foreground,
                            lineHeight = (fontSizeB * 1.6f).sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF1E1E28) else Color(0xFFF1F1F5))
                                .padding(12.dp)
                        ) {
                            Text(
                                "“Type is a beautiful group of letters, not a group of beautiful letters.”",
                                fontSize = (fontSizeB * 1.05f).sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = familyA ?: FontLoaderHelper.getCategoryFallback(fontA.category),
                                color = ShadcnTheme.colors.foreground
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(115.dp))
        }

        // ── iPhone 18 Glassmorphic Bottom Action Dock ────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            (if (isDark) Color(0xFF09090B) else Color(0xFFFFFFFF)).copy(alpha = 0f),
                            (if (isDark) Color(0xFF09090B) else Color(0xFFFFFFFF)).copy(alpha = 0.88f),
                            if (isDark) Color(0xFF09090B) else Color(0xFFFFFFFF)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.28f))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (isDark) Color(0xFF18181B).copy(alpha = 0.95f)
                        else Color(0xFFF4F4F6).copy(alpha = 0.97f)
                    )
                    .border(
                        1.dp,
                        if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val cssSnippet = buildString {
                                appendLine("/* G-Font Typography Pairing */")
                                appendLine("h1, h2, h3 {")
                                appendLine("  font-family: '${fontA.family}', ${fontA.category.apiValue};")
                                appendLine("  font-weight: 700;")
                                appendLine("}")
                                appendLine()
                                appendLine("body, p {")
                                appendLine("  font-family: '${fontB.family}', ${fontB.category.apiValue};")
                                appendLine("  font-weight: 400;")
                                appendLine("  line-height: 1.6;")
                                appendLine("}")
                            }
                            clipboardManager.setText(AnnotatedString(cssSnippet))
                            triggerToast("CSS Copied", "${fontA.family} + ${fontB.family} rules copied")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color.White else Color(0xFF18181B),
                            contentColor = if (isDark) Color(0xFF18181B) else Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Code, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        AutoFitSingleLineText(
                            text = "Copy CSS Pair",
                            targetFontSize = 12.sp,
                            minFontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val composeSnippet = buildString {
                                appendLine("// Jetpack Compose Typography Pair")
                                appendLine("val HeadingFont = FontFamily(Font(R.font.${fontA.family.lowercase().replace(" ", "_")}))")
                                appendLine("val BodyFont = FontFamily(Font(R.font.${fontB.family.lowercase().replace(" ", "_")}))")
                                appendLine()
                                appendLine("val Typography = Typography(")
                                appendLine("    headlineMedium = TextStyle(fontFamily = HeadingFont, fontWeight = FontWeight.Bold, fontSize = 28.sp),")
                                appendLine("    bodyLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 16.sp)")
                                appendLine(")")
                            }
                            clipboardManager.setText(AnnotatedString(composeSnippet))
                            triggerToast("Compose Copied", "Typography snippet copied")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isDark) Color.White else Color(0xFF18181B)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8)
                        )
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        AutoFitSingleLineText(
                            text = "Copy Compose",
                            targetFontSize = 12.sp,
                            minFontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // ── iOS 17/18 Dynamic Island Pill Toast inside ModalBottomSheet ──
        Ios17ToastHUD(
            toast = localToastData,
            modifier = Modifier.align(Alignment.TopCenter),
            includeStatusBarPadding = false
        )
    }
}
    // ── Font Picker Dialog ───────────────────────────────────────────────────
    if (pickingForA || pickingForB) {
        val isSelectingA = pickingForA
        FontSearchPickerDialog(
            allFonts = allFonts,
            currentSelected = if (isSelectingA) fontA else fontB,
            title = if (isSelectingA) "Select Font A (Heading)" else "Select Font B (Body)",
            onSelect = { selected ->
                if (isSelectingA) {
                    fontA = selected
                } else {
                    fontB = selected
                }
                pickingForA = false
                pickingForB = false
                triggerToast("Font Selected", selected.family)
            },
            onDismiss = {
                pickingForA = false
                pickingForB = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSearchPickerDialog(
    allFonts: List<FontItem>,
    currentSelected: FontItem,
    title: String,
    onSelect: (FontItem) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalThemeState.current.isDark.value
    var query by remember { mutableStateOf("") }
    val typographyFonts = remember(allFonts) {
        allFonts.filter { font ->
            !font.family.contains("Material Icons", ignoreCase = true) &&
            !font.family.contains("Material Symbols", ignoreCase = true)
        }
    }
    val filtered = remember(query, typographyFonts) {
        if (query.isBlank()) typographyFonts.take(80)
        else typographyFonts.filter { it.family.contains(query, ignoreCase = true) || it.category.displayName.contains(query, ignoreCase = true) }.take(80)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .background(ShadcnTheme.colors.background)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ShadcnTheme.colors.foreground)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, null, tint = ShadcnTheme.colors.mutedForeground)
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search font family...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = ShadcnTheme.colors.mutedForeground) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.family }) { font ->
                        val isSel = font.family == currentSelected.family
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) Color(0xFF6366F1).copy(alpha = 0.15f) else ShadcnTheme.colors.secondary)
                                .clickable { onSelect(font) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    font.family,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color(0xFF6366F1) else ShadcnTheme.colors.foreground
                                )
                                Text(
                                    "${font.category.displayName} • ${font.variants.size} styles",
                                    fontSize = 11.sp,
                                    color = ShadcnTheme.colors.mutedForeground
                                )
                            }
                            if (isSel) {
                                Icon(Icons.Rounded.Check, null, tint = Color(0xFF6366F1), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoFitSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    targetFontSize: TextUnit = 12.sp,
    minFontSize: TextUnit = 9.sp,
    fontWeight: FontWeight? = FontWeight.SemiBold,
    color: Color = Color.Unspecified
) {
    var fontSizeValue by remember(text) { mutableFloatStateOf(targetFontSize.value) }
    var readyToDraw by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
        maxLines = 1,
        softWrap = false,
        fontSize = fontSizeValue.sp,
        fontWeight = fontWeight,
        color = color,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSizeValue > minFontSize.value) {
                fontSizeValue = (fontSizeValue - 0.5f).coerceAtLeast(minFontSize.value)
            } else {
                readyToDraw = true
            }
        }
    )
}
