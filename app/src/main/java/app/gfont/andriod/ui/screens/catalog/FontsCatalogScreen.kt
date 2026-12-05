package app.gfont.andriod.ui.screens.catalog

import androidx.compose.foundation.Image

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.ui.res.painterResource
import app.gfont.andriod.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.core.network.FontLoaderHelper
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.domain.model.FontCategory
import app.gfont.andriod.domain.model.FontItem
import app.gfont.andriod.domain.model.FontSort
import app.gfont.andriod.ui.components.DynamicIslandBar
import app.gfont.andriod.ui.components.FontComparatorModal
import app.gfont.andriod.ui.components.GoogleStyleSearchBar
import app.gfont.andriod.ui.components.InlineBannerAd
import app.gfont.andriod.ui.components.LiquidGlassCard

sealed interface CatalogGridItem {
    data class Font(val font: FontItem) : CatalogGridItem
    data class Ad(val position: Int) : CatalogGridItem
}

data class LanguageOption(
    val displayName: String,
    val subsetKeys: List<String>,
    val nativeSampleText: String
)

val LANGUAGE_OPTIONS = listOf(
    LanguageOption("All Languages", emptyList(), "The quick brown fox jumps over the lazy dog"),
    LanguageOption("Arabic", listOf("arabic"), "الخط العربي فن أصيل يعبر عن الجمال والإبداع"),
    LanguageOption("Armenian", listOf("armenian"), "Բոլոր մարդիկ ծնվում են ազատ ու հավասար"),
    LanguageOption("Bengali", listOf("bengali"), "সকল মানুষ সমান মর্যাদা এবং অধিকার নিয়ে জন্মগ্রহণ করে"),
    LanguageOption("Chinese (Simplified)", listOf("chinese-simplified"), "天地玄黄，宇宙洪荒。日月盈昃，辰宿列张。"),
    LanguageOption("Chinese (Traditional)", listOf("chinese-traditional", "chinese-hongkong"), "天地玄黃，宇宙洪荒。日月盈昃，辰宿列張。"),
    LanguageOption("Cyrillic", listOf("cyrillic", "cyrillic-ext"), "Съешь же ещё этих мягких французских булок, да выпей чаю"),
    LanguageOption("Devanagari (Hindi)", listOf("devanagari"), "सभी मनुष्यों को गौरव और अधिकारों के मामले में जन्मजात स्वतन्त्रता प्राप्त है"),
    LanguageOption("Ethiopic", listOf("ethiopic"), "የሰው ልጅ ሁሉ ሲወለድ ነፃና በክብርና በመብትም እኩል ነው"),
    LanguageOption("Georgian", listOf("georgian"), "ყველა ადამიანი იბადება თავისუფალი და თანასწორი"),
    LanguageOption("Greek", listOf("greek", "greek-ext"), "Όλοι οι άνθρωποι γεννιούνται ελεύθεροι και ίσοι"),
    LanguageOption("Gujarati", listOf("gujarati"), "બધા માનવીઓ જન્મથી સ્વતંત્ર અને સમાન છે"),
    LanguageOption("Gurmukhi (Punjabi)", listOf("gurmukhi"), "ਸਾਰੇ ਮਨੁੱਖ ਆਜ਼ਾਦ ਅਤੇ ਸਨਮਾਨ ਵਿੱਚ ਬਰਾਬਰ ਪੈਦਾ ਹੋਏ ਹਨ"),
    LanguageOption("Hebrew", listOf("hebrew"), "כל בני אדם נולדו בני חורין ושווים"),
    LanguageOption("Japanese", listOf("japanese"), "すべての人間は、生まれながらにして自由であり、尊厳と権利とについて平等である"),
    LanguageOption("Kannada", listOf("kannada"), "ಎಲ್ಲಾ ಮಾನವರೂ ಜನ್ಮತಃ ಸ್ವತಂತ್ರರೂ ಸಮಾನರೂ ಆಗಿದ್ದಾರೆ"),
    LanguageOption("Khmer", listOf("khmer"), "មនុស្សទាំងអស់កើតមកមានសេរីភាព និងសមភាព"),
    LanguageOption("Korean", listOf("korean"), "모든 인간은 태어날 때부터 자유로우며 동등하다"),
    LanguageOption("Lao", listOf("lao"), "ມະນຸດທຸກຄົນເກີດມາມີອິດສະຫຼະພາບ ແລະ ຄວາມສະເໝີພາບ"),
    LanguageOption("Latin", listOf("latin", "latin-ext"), "The quick brown fox jumps over the lazy dog"),
    LanguageOption("Malayalam", listOf("malayalam"), "മനുഷ്യരെല്ലാവരും തുല്യാവകാശങ്ങളോടും സ്വതന്ത്രരായും ജനിച്ചവരാണ്"),
    LanguageOption("Myanmar", listOf("myanmar"), "မြန်မာဘာသာ အလှစာလုံးပုံစံ"),
    LanguageOption("Oriya", listOf("oriya"), "ସବୁ ମଣିଷ ଜନ୍ମରୁ ସ୍ୱାଧୀନ ଏବଂ ସମାନ"),
    LanguageOption("Sinhala", listOf("sinhala"), "සියලු මනුෂ්‍යයෝ නිදහස්ව උපත ලබා ඇත"),
    LanguageOption("Tamil", listOf("tamil", "tamil-supplement"), "மனிதப் பிறவியினர் அனைவரும் சுதந்திரமாகவே பிறக்கின்றனர்"),
    LanguageOption("Telugu", listOf("telugu"), "ప్రతిపత్తిస్వత్వముల విషయమున మానవులెల్లరును స్వతంత్రులు"),
    LanguageOption("Thai", listOf("thai"), "มนุษย์ทุกคนเกิดมามีอิสระและเสมอภาคกัน"),
    LanguageOption("Tibetan", listOf("tibetan"), "འགྲོ་བ་མིའི་རིགས་རྒྱུད་ཡོངས་རྫོགས་རང་དབང་འདྲ་མཉམ་ཡིན།"),
    LanguageOption("Vietnamese", listOf("vietnamese"), "Tất cả mọi người sinh ra đều được tự do và bình đẳng")
)

val LANGUAGE_SUBSETS = LANGUAGE_OPTIONS.map { it.displayName }


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontsCatalogScreen(
    fonts: List<FontItem>,
    onFontClick: (FontItem) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onFontClickWithPreview: ((FontItem, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value

    var searchQuery by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(FontCategory.ALL.name) }
    val selectedCategory = remember(selectedCategoryName) {
        try { FontCategory.valueOf(selectedCategoryName) } catch (e: Exception) { FontCategory.ALL }
    }

    var selectedSortName by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(FontSort.POPULARITY.name) }
    val selectedSort = remember(selectedSortName) {
        try { FontSort.valueOf(selectedSortName) } catch (e: Exception) { FontSort.POPULARITY }
    }

    var selectedLanguage by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("All Languages") }
    var onlyVariable by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var samplePreviewText by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("The quick brown fox") }
    var fontSize by androidx.compose.runtime.saveable.rememberSaveable { mutableFloatStateOf(40f) }
    var searchMode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("search") } // "search" or "live_text"

    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showComparatorModal by remember { mutableStateOf(false) }

    val currentLanguageOption = remember(selectedLanguage) {
        LANGUAGE_OPTIONS.firstOrNull { it.displayName == selectedLanguage } ?: LANGUAGE_OPTIONS.first()
    }

    val filteredFonts = remember(fonts, searchQuery, selectedCategory, selectedSort, selectedLanguage, onlyVariable) {
        fonts.filter { font ->
            // Filter out icon fonts (Material Icons/Symbols belong in the Icons tab, not typography)
            val isIconFont = font.family.contains("Material Icons", ignoreCase = true) ||
                             font.family.contains("Material Symbols", ignoreCase = true)
            if (isIconFont) return@filter false

            val matchesCategory = (selectedCategory == FontCategory.ALL) || (font.category == selectedCategory)
            val matchesQuery = searchQuery.isBlank() || font.family.contains(searchQuery, ignoreCase = true)
            val matchesLanguage = currentLanguageOption.subsetKeys.isEmpty() ||
                font.subsets.any { sub -> currentLanguageOption.subsetKeys.contains(sub) }
            val matchesVariable = !onlyVariable || font.isVariable
            matchesCategory && matchesQuery && matchesLanguage && matchesVariable
        }.let { list ->
            when (selectedSort) {
                FontSort.TRENDING -> list.sortedBy { it.popularityRank }.take((list.size * 0.3f).toInt().coerceAtLeast(50)) + list.drop((list.size * 0.3f).toInt().coerceAtLeast(50))
                FontSort.POPULARITY -> list.sortedBy { it.popularityRank }
                FontSort.DATE -> list.sortedByDescending { it.lastModified }
                FontSort.ALPHABETICAL -> list.sortedBy { it.family }
                FontSort.STYLES -> list.sortedByDescending { it.variants.size }
            }
        }
    }

    val activeFiltersCount = remember(selectedCategory, selectedLanguage, onlyVariable) {
        listOf(
            selectedCategory != FontCategory.ALL,
            selectedLanguage != "All Languages",
            onlyVariable
        ).count { it }
    }

    val isAdFree by RevenueCatManager.isAdFree.collectAsState()
    var displayCount by remember(filteredFonts.size) { mutableIntStateOf(20.coerceAtMost(filteredFonts.size)) }
    val displayedFonts = remember(filteredFonts, displayCount) { filteredFonts.take(displayCount) }
    val catalogItems = remember(displayedFonts, isAdFree) {
        val list = ArrayList<CatalogGridItem>(displayedFonts.size + if (isAdFree) 0 else (displayedFonts.size / 5))
        displayedFonts.forEachIndexed { index, font ->
            list.add(CatalogGridItem.Font(font))
            if (!isAdFree && (index + 1) % 5 == 0) {
                list.add(CatalogGridItem.Ad(position = (index + 1) / 5))
            }
        }
        list
    }
    val gridState = rememberLazyGridState()
    val isLoading = fonts.isEmpty()

    LaunchedEffect(gridState.canScrollForward) {
        if (!gridState.canScrollForward && displayCount < filteredFonts.size) {
            displayCount = (displayCount + 30).coerceAtMost(filteredFonts.size)
        }
    }

    // ─── Sort Bottom Sheet ───────────────────────────────────────────────────
    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = if (isDark) Color(0xFF111113) else Color(0xFFFAFAFA),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8))
                )
            }
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp)) {
                Text(
                    "Sort by",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ShadcnTheme.colors.foreground,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                FontSort.values().forEach { sort ->
                    val isSelected = sort == selectedSort
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedSortName = sort.name; showSortSheet = false }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sort.displayName,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) ShadcnTheme.colors.primary else ShadcnTheme.colors.foreground
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = ShadcnTheme.colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (sort != FontSort.values().last()) {
                        HorizontalDivider(
                            color = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5),
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }

    // ─── Filter Bottom Sheet ─────────────────────────────────────────────────
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = if (isDark) Color(0xFF111113) else Color(0xFFFAFAFA),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8))
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ShadcnTheme.colors.foreground)
                        if (activeFiltersCount > 0) {
                            TextButton(onClick = {
                                selectedCategoryName = FontCategory.ALL.name
                                selectedLanguage = "All Languages"
                                samplePreviewText = "The quick brown fox"
                                onlyVariable = false
                            }) {
                                Text("Clear all", color = ShadcnTheme.colors.primary, fontSize = 14.sp)
                            }
                        }
                    }
                }

                // Category
                item {
                    Text("Type", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.padding(bottom = 10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FontCategory.values()) { cat ->
                            val sel = cat == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary)
                                    .clickable { selectedCategoryName = cat.name }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    cat.displayName,
                                    color = if (sel) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                                    fontSize = 13.sp,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Language / Subset
                item {
                    Text("Language", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ShadcnTheme.colors.foreground, modifier = Modifier.padding(bottom = 10.dp))
                    var langExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = langExpanded,
                        onExpandedChange = { langExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedLanguage,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = langExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7),
                                focusedBorderColor = ShadcnTheme.colors.primary,
                                unfocusedTextColor = ShadcnTheme.colors.foreground,
                                focusedTextColor = ShadcnTheme.colors.foreground,
                                unfocusedContainerColor = ShadcnTheme.colors.secondary,
                                focusedContainerColor = ShadcnTheme.colors.secondary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = langExpanded,
                            onDismissRequest = { langExpanded = false },
                            modifier = Modifier.background(if (isDark) Color(0xFF18181B) else Color.White)
                        ) {
                            LANGUAGE_OPTIONS.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.displayName, color = ShadcnTheme.colors.foreground) },
                                    onClick = {
                                        selectedLanguage = opt.displayName
                                        samplePreviewText = opt.nativeSampleText
                                        langExpanded = false
                                    },
                                    trailingIcon = if (opt.displayName == selectedLanguage) {{
                                        Icon(Icons.Rounded.Check, null, tint = ShadcnTheme.colors.primary, modifier = Modifier.size(16.dp))
                                    }} else null
                                )
                            }
                        }
                    }
                }

                // Variable fonts toggle
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ShadcnTheme.colors.secondary)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Variable fonts only", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ShadcnTheme.colors.foreground)
                            Text("Show fonts with variable axes", fontSize = 12.sp, color = ShadcnTheme.colors.mutedForeground)
                        }
                        Switch(
                            checked = onlyVariable,
                            onCheckedChange = { onlyVariable = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShadcnTheme.colors.primary
                            )
                        )
                    }
                }

                // Apply button
                item {
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadcnTheme.colors.primary)
                    ) {
                        Text(
                            "Show ${filteredFonts.size} fonts",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = ShadcnTheme.colors.primaryForeground
                        )
                    }
                }
            }
        }
    }

    val themeState = LocalThemeState.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShadcnTheme.colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
    ) {
        // ── Top Header Row: G-Font Branding + Theme Switcher ─────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = if (isDark) R.drawable.ic_gfont_white else R.drawable.ic_gfont_black),
                    contentDescription = "G-Font Logo",
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "G-Font",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ShadcnTheme.colors.foreground
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${filteredFonts.size} families",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ShadcnTheme.colors.mutedForeground
                    )
                }
            }

            // ── One-Tap Dark / Light Mode Switcher ───────────────────────
            IconButton(
                onClick = { themeState.toggleTheme() },
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF1E1E24) else Color(0xFFF1F3F4))
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle Dark/Light Mode",
                    tint = if (isDark) Color(0xFFF0F0F5) else Color(0xFF202124),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // ── Google-Style Search Bar with Circular Tune Filter ──────────
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (searchMode == "search") {
                GoogleStyleSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search fonts...",
                    activeFiltersCount = activeFiltersCount,
                    onFilterClick = { showFilterSheet = true }
                )
            } else {
                // Live Text Custom Typing Bar
                GoogleStyleSearchBar(
                    query = samplePreviewText,
                    onQueryChange = { samplePreviewText = it },
                    placeholder = "Type custom preview text...",
                    activeFiltersCount = activeFiltersCount,
                    onFilterClick = { showFilterSheet = true }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Segmented Tabs: [Find Font] | [Live Text] ──────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) Color(0xFF18181B) else Color(0xFFE4E4E7))
                .padding(3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (searchMode == "search") (if (isDark) Color(0xFF27272A) else Color.White) else Color.Transparent)
                    .clickable { searchMode = "search" }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (searchMode == "search") ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Find Font",
                        color = if (searchMode == "search") ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground,
                        fontSize = 12.sp,
                        fontWeight = if (searchMode == "search") FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (searchMode == "live_text") (if (isDark) Color(0xFF27272A) else Color.White) else Color.Transparent)
                    .clickable { searchMode = "live_text" }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.TextFields,
                        contentDescription = null,
                        tint = if (searchMode == "live_text") ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Live Text Preview",
                        color = if (searchMode == "live_text") ShadcnTheme.colors.foreground else ShadcnTheme.colors.mutedForeground,
                        fontSize = 12.sp,
                        fontWeight = if (searchMode == "live_text") FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // ─── Sort & Filter Toolbar (horizontal scrollable) ─────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sort button (left pill)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ShadcnTheme.colors.secondary)
                    .clickable { showSortSheet = true }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = "Sort", tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(16.dp))
                    Text(
                        selectedSort.displayName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ShadcnTheme.colors.foreground,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = ShadcnTheme.colors.mutedForeground, modifier = Modifier.size(16.dp))
                }
            }

            // Compare button (comparator studio)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ShadcnTheme.colors.secondary)
                    .clickable { showComparatorModal = true }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Compare, contentDescription = "Compare", tint = ShadcnTheme.colors.foreground, modifier = Modifier.size(16.dp))
                    Text(
                        "Compare",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ShadcnTheme.colors.foreground,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Filter active indicator pill if filters active
            if (activeFiltersCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isDark) Color.White else Color(0xFF18181B))
                        .clickable { showFilterSheet = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "$activeFiltersCount filtered",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF18181B) else Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear Filters",
                            tint = if (isDark) Color(0xFF18181B) else Color.White,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    selectedCategoryName = FontCategory.ALL.name
                                    selectedLanguage = "All Languages"
                                    onlyVariable = false
                                }
                        )
                    }
                }
            }
        }

        // ─── Preview Text Size Slider ─────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${fontSize.toInt()}px", fontSize = 11.sp, color = ShadcnTheme.colors.mutedForeground, fontWeight = FontWeight.Medium)
            Slider(
                value = fontSize,
                onValueChange = { fontSize = it },
                valueRange = 16f..96f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = if (isDark) Color.White else Color.Black,
                    activeTrackColor = if (isDark) Color.White else Color.Black,
                    inactiveTrackColor = if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7)
                )
            )
        }

        HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5), thickness = 0.5.dp)

        if (isLoading) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(8) {
                    Box(modifier = Modifier.padding(bottom = 16.dp)) {
                        FontCardSkeleton()
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 340.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(
                    items = catalogItems,
                    key = { item ->
                        when (item) {
                            is CatalogGridItem.Font -> "font_${item.font.id}"
                            is CatalogGridItem.Ad -> "ad_${item.position}"
                        }
                    },
                    span = { item ->
                        when (item) {
                            is CatalogGridItem.Font -> GridItemSpan(1)
                            is CatalogGridItem.Ad -> GridItemSpan(maxLineSpan)
                        }
                    }
                ) { item ->
                    when (item) {
                        is CatalogGridItem.Font -> {
                            val font = item.font
                            val cardSampleText = remember(font.id, selectedLanguage, samplePreviewText, searchMode) {
                                if (searchMode == "live_text" && samplePreviewText.isNotBlank()) {
                                    samplePreviewText
                                } else if (currentLanguageOption.subsetKeys.isNotEmpty()) {
                                    currentLanguageOption.nativeSampleText
                                } else if (!font.subsets.contains("latin")) {
                                    val matched = LANGUAGE_OPTIONS.firstOrNull { opt ->
                                        opt.subsetKeys.isNotEmpty() && opt.subsetKeys.any { k -> font.subsets.contains(k) }
                                    }
                                    matched?.nativeSampleText ?: samplePreviewText
                                } else {
                                    samplePreviewText
                                }
                            }
                            FontCard(
                                font = font,
                                sampleText = cardSampleText,
                                fontSize = fontSize,
                                onClick = {
                                    if (onFontClickWithPreview != null) {
                                        onFontClickWithPreview(font, cardSampleText)
                                    } else {
                                        onFontClick(font)
                                    }
                                },
                                onFavoriteToggle = { onFavoriteToggle(font.id) },
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }
                        is CatalogGridItem.Ad -> {
                            InlineBannerAd(
                                adIndex = item.position,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (displayCount < filteredFonts.size) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Button(
                                onClick = { displayCount = (displayCount + 30).coerceAtMost(filteredFonts.size) },
                                colors = ButtonDefaults.buttonColors(containerColor = ShadcnTheme.colors.secondary, contentColor = ShadcnTheme.colors.foreground),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Load more (${filteredFonts.size - displayCount} remaining)", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComparatorModal && fonts.isNotEmpty()) {
        FontComparatorModal(
            initialFontA = filteredFonts.firstOrNull() ?: fonts.first(),
            allFonts = fonts,
            onDismissRequest = { showComparatorModal = false }
        )
    }
}

@Composable
fun FontCardSkeleton() {
    val shimmerTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -1.5f, targetValue = 2.0f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "shimmerOffset"
    )
    val isDark = LocalThemeState.current.isDark.value
    val baseColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFEFEFEF)
    val shineColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFFFFFFF)

    @Composable
    fun shimmerBrush(): Brush {
        val width = 400f
        return Brush.linearGradient(listOf(baseColor, shineColor, baseColor), start = Offset(shimmerOffset * width, 0f), end = Offset(shimmerOffset * width + width * 0.6f, 0f))
    }
    LiquidGlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.height(16.dp).fillMaxWidth(0.55f).clip(RoundedCornerShape(8.dp)).background(shimmerBrush()))
                    Spacer(Modifier.height(6.dp))
                    Box(modifier = Modifier.height(12.dp).fillMaxWidth(0.38f).clip(RoundedCornerShape(6.dp)).background(shimmerBrush()))
                }
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(shimmerBrush()))
            }
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.height(28.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(shimmerBrush()))
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.height(28.dp).fillMaxWidth(0.7f).clip(RoundedCornerShape(8.dp)).background(shimmerBrush()))
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.height(22.dp).fillMaxWidth(0.25f).clip(RoundedCornerShape(6.dp)).background(shimmerBrush()))
        }
    }
}

@Composable
fun FontCard(
    font: FontItem,
    sampleText: String,
    fontSize: Float = 40f,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadedFontFamily by remember(font.id) {
        mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily(font.family, context))
    }
    LaunchedEffect(font.id, font.ttfUrl) {
        if (loadedFontFamily == null) {
            loadedFontFamily = FontLoaderHelper.loadFontAsync(context, font.family, font.ttfUrl, font.category)
        }
    }
    val displayFamily = loadedFontFamily ?: FontLoaderHelper.getCategoryFallback(font.category)
    val isDark = LocalThemeState.current.isDark.value

    LiquidGlassCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = font.family, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = ShadcnTheme.colors.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                    Text(text = "${font.designer} • ${font.variants.size} styles", fontSize = 11.sp, color = ShadcnTheme.colors.mutedForeground)
                }
                IconButton(onClick = onFavoriteToggle, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (font.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (font.isFavorite) Color.Red else ShadcnTheme.colors.mutedForeground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = sampleText,
                fontFamily = displayFamily,
                fontSize = (fontSize * 0.6f).sp,
                color = ShadcnTheme.colors.foreground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = (fontSize * 0.75f).sp
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(ShadcnTheme.colors.secondary).padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(font.category.displayName, fontSize = 10.sp, color = ShadcnTheme.colors.secondaryForeground)
                }
                if (font.isVariable) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(ShadcnTheme.colors.primary).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("Variable", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ShadcnTheme.colors.primaryForeground)
                    }
                }
            }
        }
    }
}
