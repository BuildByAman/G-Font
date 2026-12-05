package app.gfont.andriod.ui.screens.noto

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.core.network.FontLoaderHelper
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.domain.model.FontCategory
import app.gfont.andriod.domain.repository.NotoRepository
import app.gfont.andriod.ui.components.GoogleStyleSearchBar
import app.gfont.andriod.ui.components.InlineBannerAd
import app.gfont.andriod.ui.components.LiquidGlassCard

sealed interface NotoGridItem {
    data class Font(val font: NotoFontEntry) : NotoGridItem
    data class Ad(val position: Int) : NotoGridItem
}

data class NotoFontEntry(
    val name: String,
    val script: String,
    val sampleText: String,
    val region: String,
    val isSerif: Boolean = false,
    val hasCondensed: Boolean = false,
    val googleFontName: String = name
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotoUniverseScreen(
    repository: NotoRepository,
    onScriptClick: (app.gfont.andriod.domain.model.NotoItem) -> Unit,
    onFontClick: ((String) -> Unit)? = null,
    onDownloadClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeState.current.isDark.value
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("All Scripts", "Sans", "Serif", "Emoji")

    val allNotoFonts = remember { buildNotoFontList() }
    val allScripts = allNotoFonts
    val sansFonts = remember(allNotoFonts) { allNotoFonts.filter { !it.isSerif && it.script != "Emoji" } }
    val serifFonts = remember(allNotoFonts) { allNotoFonts.filter { it.isSerif } }
    val emojiFonts = remember(allNotoFonts) { allNotoFonts.filter { it.script == "Emoji" } }

    val displayList = when (selectedTab) {
        0 -> allScripts
        1 -> sansFonts
        2 -> serifFonts
        else -> emojiFonts
    }

    val filtered = remember(displayList, searchQuery, allNotoFonts) {
        if (searchQuery.isBlank()) displayList
        else allNotoFonts.filter {
            it.name.contains(searchQuery, true) ||
            it.script.contains(searchQuery, true) ||
            it.region.contains(searchQuery, true)
        }
    }

    val isAdFree by RevenueCatManager.isAdFree.collectAsState()

    val notoGridItems = remember(filtered, isAdFree) {
        val list = ArrayList<NotoGridItem>(filtered.size + if (isAdFree) 0 else (filtered.size / 5))
        filtered.forEachIndexed { index, font ->
            list.add(NotoGridItem.Font(font))
            if (!isAdFree && (index + 1) % 5 == 0) {
                list.add(NotoGridItem.Ad(position = (index + 1) / 5))
            }
        }
        list
    }

    Scaffold(
        containerColor = ShadcnTheme.colors.background,
        topBar = {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Noto Fonts", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = ShadcnTheme.colors.foreground)
                        Text(
                            "${filtered.size} fonts • Zero Tofu — every language",
                            fontSize = 12.sp,
                            color = ShadcnTheme.colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${allNotoFonts.size} Total",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ShadcnTheme.colors.foreground
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                GoogleStyleSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search 210+ Noto scripts, languages..."
                )
                Spacer(Modifier.height(12.dp))

                // Tab row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(tabs.indices.toList()) { idx ->
                        val sel = idx == selectedTab
                        val count = when(idx) {
                            0 -> allScripts.size
                            1 -> sansFonts.size
                            2 -> serifFonts.size
                            else -> emojiFonts.size
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary)
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "${tabs[idx]} ($count)",
                                color = if (sel) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                                fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 160.dp),
            verticalArrangement = Arrangement.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = notoGridItems,
                key = { item ->
                    when (item) {
                        is NotoGridItem.Font -> "noto_${item.font.name}"
                        is NotoGridItem.Ad -> "noto_ad_${item.position}"
                    }
                },
                span = { item ->
                    when (item) {
                        is NotoGridItem.Font -> GridItemSpan(1)
                        is NotoGridItem.Ad -> GridItemSpan(maxLineSpan)
                    }
                }
            ) { item ->
                when (item) {
                    is NotoGridItem.Font -> {
                        NotoFontCard(
                            font = item.font,
                            onClick = { onFontClick?.invoke(item.font.googleFontName) },
                            onDownloadClick = { onDownloadClick?.invoke(item.font.googleFontName) },
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    is NotoGridItem.Ad -> {
                        InlineBannerAd(
                            adIndex = item.position + 1000,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotoFontCard(
    font: NotoFontEntry,
    onClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var loadedFamily by remember(font.name) {
        mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily(font.googleFontName, context))
    }

    LaunchedEffect(font.name) {
        if (loadedFamily == null) {
            val category = if (font.isSerif) FontCategory.SERIF else FontCategory.SANS_SERIF
            loadedFamily = FontLoaderHelper.loadFontAsync(context, font.googleFontName, "", category)
        }
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = font.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ShadcnTheme.colors.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${font.script} • ${font.region}",
                        fontSize = 12.sp,
                        color = ShadcnTheme.colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Copy sample text button
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(font.sampleText))
                            Toast.makeText(context, "Copied ${font.name} text!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Text",
                            tint = ShadcnTheme.colors.mutedForeground,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Download ZIP package button
                    IconButton(
                        onClick = onDownloadClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Download,
                            contentDescription = "Download Font",
                            tint = ShadcnTheme.colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ShadcnTheme.colors.secondary)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            if (font.script == "Emoji") "Emoji" else if (font.isSerif) "Serif" else "Sans",
                            fontSize = 10.sp,
                            color = ShadcnTheme.colors.secondaryForeground
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = font.sampleText,
                fontFamily = loadedFamily ?: (if (font.isSerif) FontFamily.Serif else FontFamily.Default),
                fontSize = 20.sp,
                color = ShadcnTheme.colors.foreground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 28.sp
            )
        }
    }
}

fun buildNotoFontList(): List<NotoFontEntry> = listOf(
    NotoFontEntry("Monoton", "Monoton", "Monoton Script Sample", "Global", false, false, "Monoton"),
    NotoFontEntry("Noto Kufi Arabic", "Arabic", "الخط العربي جميل وأصيل", "Middle East", false, false, "Noto Kufi Arabic"),
    NotoFontEntry("Noto Music", "Music Notation", "𝄞 𝅘𝅥𝅮 𝅗𝅥 𝅝", "Global", false, false, "Noto Music"),
    NotoFontEntry("Noto Naskh Arabic", "Arabic", "الخط العربي جميل وأصيل", "Middle East", false, false, "Noto Naskh Arabic"),
    NotoFontEntry("Noto Nastaliq Urdu", "Urdu Nastaliq", "اردو زبان کی خوبصورتی", "South Asia", false, false, "Noto Nastaliq Urdu"),
    NotoFontEntry("Noto Rashi Hebrew", "Rashi Hebrew", "כתב רש״י מסורתי", "Middle East", false, false, "Noto Rashi Hebrew"),
    NotoFontEntry("Noto Sans", "Latin", "The quick brown fox jumps over the lazy dog", "Global", false, true, "Noto Sans"),
    NotoFontEntry("Noto Sans Adlam", "Adlam", "𞤀𞤣𞤤𞤢𞤥 𞤆𞤵𞤤𞤢𞤪", "West Africa", false, false, "Noto Sans Adlam"),
    NotoFontEntry("Noto Sans Adlam Unjoined", "Adlam", "𞤀𞤣𞤤𞤢𞤥 𞤆𞤵𞤤𞤢𞤪", "West Africa", false, false, "Noto Sans Adlam Unjoined"),
    NotoFontEntry("Noto Sans Anatolian Hieroglyphs", "Hieroglyphs", "𔐀𔐁𔐂𔐃", "Ancient Anatolia", false, false, "Noto Sans Anatolian Hieroglyphs"),
    NotoFontEntry("Noto Sans Arabic", "Arabic", "الخط العربي جميل وأصيل", "Middle East & North Africa", false, false, "Noto Sans Arabic"),
    NotoFontEntry("Noto Sans Armenian", "Armenian", "Հայ լեզու", "Caucasus", false, false, "Noto Sans Armenian"),
    NotoFontEntry("Noto Sans Avestan", "Avestan", "𐬀𐬁𐬂𐬃", "Ancient Persia", false, false, "Noto Sans Avestan"),
    NotoFontEntry("Noto Sans Balinese", "Balinese", "ᬩᬵᬲᬩᬮᬶ", "Southeast Asia", false, false, "Noto Sans Balinese"),
    NotoFontEntry("Noto Sans Bamum", "Bamum", "ꚨꚫꛑꚩ", "Africa", false, false, "Noto Sans Bamum"),
    NotoFontEntry("Noto Sans Bassa Vah", "Bassa Vah", "𖫐𖫑𖫒𖫓", "West Africa", false, false, "Noto Sans Bassa Vah"),
    NotoFontEntry("Noto Sans Batak", "Batak", "ᯅᯖᯂ᯲ ᯖᯬᯅ", "Southeast Asia", false, false, "Noto Sans Batak"),
    NotoFontEntry("Noto Sans Bengali", "Bengali", "বাংলা ভাষায় লেখা", "South Asia", false, false, "Noto Sans Bengali"),
    NotoFontEntry("Noto Sans Bhaiksuki", "Bhaiksuki", "𑰤𑰹𑰎𑰿𑰬𑰲𑰎𑰱", "Ancient India", false, false, "Noto Sans Bhaiksuki"),
    NotoFontEntry("Noto Sans Brahmi", "Brahmi", "𑀅𑀰𑁄𑀓 𑀮𑀺𑀧𑀺", "Ancient India", false, false, "Noto Sans Brahmi"),
    NotoFontEntry("Noto Sans Buginese", "Buginese", "ᨅᨔ ᨕᨘᨁᨗ", "Southeast Asia", false, false, "Noto Sans Buginese"),
    NotoFontEntry("Noto Sans Buhid", "Buhid", "ᝊᝓᝑᝒ", "Southeast Asia", false, false, "Noto Sans Buhid"),
    NotoFontEntry("Noto Sans Canadian Aboriginal", "Canadian Aboriginal", "ᐊᓂᔑᓈᐯᒧᐎᓐ", "North America", false, false, "Noto Sans Canadian Aboriginal"),
    NotoFontEntry("Noto Sans Carian", "Carian", "𐊀𐊁𐊂𐊃", "Ancient Anatolia", false, false, "Noto Sans Carian"),
    NotoFontEntry("Noto Sans Caucasian Albanian", "Caucasian Albanian", "𐕰𐕱𐕲𐕳", "Ancient Caucasus", false, false, "Noto Sans Caucasian Albanian"),
    NotoFontEntry("Noto Sans Chakma", "Chakma", "𑄌𑄋𑄴𑄟𑄳𑄦", "South Asia", false, false, "Noto Sans Chakma"),
    NotoFontEntry("Noto Sans Cham", "Cham", "ꨌꩌ", "Southeast Asia", false, false, "Noto Sans Cham"),
    NotoFontEntry("Noto Sans Cherokee", "Cherokee", "ᏣᎳᎩ ᎦᏬᏂᎯᏍᏗ", "North America", false, false, "Noto Sans Cherokee"),
    NotoFontEntry("Noto Sans Chorasmian", "Chorasmian", "𐾰𐾱𐾲𐾳", "Ancient Central Asia", false, false, "Noto Sans Chorasmian"),
    NotoFontEntry("Noto Sans Coptic", "Coptic", "Ⲕⲟⲡⲧⲓⲕ", "North Africa", false, false, "Noto Sans Coptic"),
    NotoFontEntry("Noto Sans Cuneiform", "Cuneiform", "𒀀𒀁𒀂𒀃", "Ancient Mesopotamia", false, false, "Noto Sans Cuneiform"),
    NotoFontEntry("Noto Sans Cypriot", "Cypriot", "𐠀𐠁𐠂𐠃", "Ancient Mediterranean", false, false, "Noto Sans Cypriot"),
    NotoFontEntry("Noto Sans Cypro Minoan", "Cypro Minoan", "𐠀𐠁𐠂𐠃", "Ancient Mediterranean", false, false, "Noto Sans Cypro Minoan"),
    NotoFontEntry("Noto Sans Deseret", "Deseret", "𐐔𐐯𐑅𐐨𐑉𐐯𐐻", "North America", false, false, "Noto Sans Deseret"),
    NotoFontEntry("Noto Sans Devanagari", "Devanagari", "हिन्दी भाषा का उदाहरण", "South Asia", false, false, "Noto Sans Devanagari"),
    NotoFontEntry("Noto Sans Display", "Latin Display", "Harmonic Display Typography", "Global", false, false, "Noto Sans Display"),
    NotoFontEntry("Noto Sans Duployan", "Duployan Shorthand", "𛰀𛰁𛰂𛰃", "Europe", false, false, "Noto Sans Duployan"),
    NotoFontEntry("Noto Sans Egyptian Hieroglyphs", "Egyptian Hieroglyphs", "𓀀𓀁𓀂𓀃𓅃", "Ancient Egypt", false, false, "Noto Sans Egyptian Hieroglyphs"),
    NotoFontEntry("Noto Sans Elbasan", "Elbasan", "𐔀𐔁𐔂𐔃", "Albania", false, false, "Noto Sans Elbasan"),
    NotoFontEntry("Noto Sans Elymaic", "Elymaic", "𐿠𐿡𐿢𐿣", "Ancient Middle East", false, false, "Noto Sans Elymaic"),
    NotoFontEntry("Noto Sans Ethiopic", "Ethiopic", "የኢትዮጵያ ቋንቋ", "Africa", false, false, "Noto Sans Ethiopic"),
    NotoFontEntry("Noto Sans Georgian", "Georgian", "ქართული ენა", "Caucasus", false, false, "Noto Sans Georgian"),
    NotoFontEntry("Noto Sans Glagolitic", "Glagolitic", "ⰃⰋⰑⰃⰖⰙⰊⱔⰹⱌⰰ", "Eastern Europe", false, false, "Noto Sans Glagolitic"),
    NotoFontEntry("Noto Sans Gothic", "Gothic", "Gothic Script Sample", "Global", false, false, "Noto Sans Gothic"),
    NotoFontEntry("Noto Sans Grantha", "Grantha", "𑌗𑍍𑌰𑌨𑍍𑌥", "South Asia", false, false, "Noto Sans Grantha"),
    NotoFontEntry("Noto Sans Gujarati", "Gujarati", "ગુજરાતી ભાષા", "South Asia", false, false, "Noto Sans Gujarati"),
    NotoFontEntry("Noto Sans Gunjala Gondi", "Gondi", "𑵠𑵡𑵢𑵣", "South Asia", false, false, "Noto Sans Gunjala Gondi"),
    NotoFontEntry("Noto Sans Gurmukhi", "Gurmukhi", "ਪੰਜਾਬੀ ਭਾਸ਼ਾ", "South Asia", false, false, "Noto Sans Gurmukhi"),
    NotoFontEntry("Noto Sans HK", "Chinese HK", "香港繁體字體範例展示", "East Asia", false, false, "Noto Sans HK"),
    NotoFontEntry("Noto Sans Hanifi Rohingya", "Rohingya", "𐴌𐴟𐴇𐴥𐴝𐴚𐴒𐴙𐴝", "Southeast Asia", false, false, "Noto Sans Hanifi Rohingya"),
    NotoFontEntry("Noto Sans Hanunoo", "Hanunoo", "ᜱᜨᜳᜨᜳᜢ", "Southeast Asia", false, false, "Noto Sans Hanunoo"),
    NotoFontEntry("Noto Sans Hatran", "Hatran", "𐣠𐣡𐣢𐣣", "Ancient Mesopotamia", false, false, "Noto Sans Hatran"),
    NotoFontEntry("Noto Sans Hebrew", "Hebrew", "עברית שפה יפה ועתיקה", "Middle East", false, false, "Noto Sans Hebrew"),
    NotoFontEntry("Noto Sans Imperial Aramaic", "Aramaic", "𐡀𐡁𐡂𐡃", "Ancient Middle East", false, false, "Noto Sans Imperial Aramaic"),
    NotoFontEntry("Noto Sans Indic Siyaq Numbers", "Indic Siyaq", "𞱐𞱑𞱒𞱓", "South Asia", false, false, "Noto Sans Indic Siyaq Numbers"),
    NotoFontEntry("Noto Sans Inscriptional Pahlavi", "Pahlavi", "𐭠𐭡𐭢𐭣", "Ancient Persia", false, false, "Noto Sans Inscriptional Pahlavi"),
    NotoFontEntry("Noto Sans Inscriptional Parthian", "Parthian", "𐭀𐭁𐭂𐭃", "Ancient Persia", false, false, "Noto Sans Inscriptional Parthian"),
    NotoFontEntry("Noto Sans JP", "Japanese", "日本語のフォントサンプル", "East Asia", false, false, "Noto Sans JP"),
    NotoFontEntry("Noto Sans Javanese", "Javanese", "ꦧꦱꦗꦮ", "Southeast Asia", false, false, "Noto Sans Javanese"),
    NotoFontEntry("Noto Sans KR", "Korean", "한국어 폰트 샘플입니다", "East Asia", false, false, "Noto Sans KR"),
    NotoFontEntry("Noto Sans Kaithi", "Kaithi", "𑂍𑂶𑂟𑂲 𑂪𑂱𑂎𑂰𑂅", "South Asia", false, false, "Noto Sans Kaithi"),
    NotoFontEntry("Noto Sans Kannada", "Kannada", "ಕನ್ನಡ ಭಾಷೆಯ ಅಕ್ಷರಗಳು", "South Asia", false, false, "Noto Sans Kannada"),
    NotoFontEntry("Noto Sans Kawi", "Kawi", "Kawi Script Sample", "Global", false, false, "Noto Sans Kawi"),
    NotoFontEntry("Noto Sans Kayah Li", "Kayah Li", "ꤊꤢꤦꤢꤩ ꤜꤢꤤ", "Southeast Asia", false, false, "Noto Sans Kayah Li"),
    NotoFontEntry("Noto Sans Kharoshthi", "Kharoshthi", "𐨐𐨱𐨪𐨆𐨮𐨮𐨁", "South Asia", false, false, "Noto Sans Kharoshthi"),
    NotoFontEntry("Noto Sans Khmer", "Khmer", "ភាសាខ្មែរ", "Southeast Asia", false, false, "Noto Sans Khmer"),
    NotoFontEntry("Noto Sans Khojki", "Khojki", "𑈈𑈱𑈑𑈫𑈮", "South Asia", false, false, "Noto Sans Khojki"),
    NotoFontEntry("Noto Sans Khudawadi", "Khudawadi", "𑋠𑋡𑋢𑋣", "South Asia", false, false, "Noto Sans Khudawadi"),
    NotoFontEntry("Noto Sans Lao", "Lao", "ພາສາລາວ", "Southeast Asia", false, false, "Noto Sans Lao"),
    NotoFontEntry("Noto Sans Lao Looped", "Lao", "ຕົວຢ່າງຕົວອັກສອນລາວ", "Southeast Asia", false, false, "Noto Sans Lao Looped"),
    NotoFontEntry("Noto Sans Lepcha", "Lepcha", "ᰛᰧᰵᰤᰶᰶ", "South Asia", false, false, "Noto Sans Lepcha"),
    NotoFontEntry("Noto Sans Limbu", "Limbu", "ᤕᤰᤌᤢᤴ", "South Asia", false, false, "Noto Sans Limbu"),
    NotoFontEntry("Noto Sans Linear A", "Linear A", "𐘀𐘁𐘂𐘃", "Ancient Mediterranean", false, false, "Noto Sans Linear A"),
    NotoFontEntry("Noto Sans Linear B", "Linear B", "𐀀𐀁𐀂𐀃", "Ancient Mediterranean", false, false, "Noto Sans Linear B"),
    NotoFontEntry("Noto Sans Lisu", "Lisu", "ꓡꓲ-ꓢꓴ ꓥꓳꓽ", "East Asia", false, false, "Noto Sans Lisu"),
    NotoFontEntry("Noto Sans Lycian", "Lycian", "𐊀𐊁𐊂𐊃", "Ancient Anatolia", false, false, "Noto Sans Lycian"),
    NotoFontEntry("Noto Sans Lydian", "Lydian", "𐤠𐤡𐤢𐤣", "Ancient Anatolia", false, false, "Noto Sans Lydian"),
    NotoFontEntry("Noto Sans Mahajani", "Mahajani", "𑅐𑅑𑅒𑅓", "South Asia", false, false, "Noto Sans Mahajani"),
    NotoFontEntry("Noto Sans Malayalam", "Malayalam", "മലയാളം ഭാഷ", "South Asia", false, false, "Noto Sans Malayalam"),
    NotoFontEntry("Noto Sans Mandaic", "Mandaic", "ࡌࡀࡍࡃࡀ", "Middle East", false, false, "Noto Sans Mandaic"),
    NotoFontEntry("Noto Sans Manichaean", "Manichaean", "𐫀𐫁𐫂𐫃", "Ancient Central Asia", false, false, "Noto Sans Manichaean"),
    NotoFontEntry("Noto Sans Marchen", "Marchen", "𑱲𑱳𑱴𑱵", "Tibet", false, false, "Noto Sans Marchen"),
    NotoFontEntry("Noto Sans Masaram Gondi", "Gondi", "𑴀𑴁𑴂𑴃", "South Asia", false, false, "Noto Sans Masaram Gondi"),
    NotoFontEntry("Noto Sans Math", "Math", "∑ ∫ ∂ ∇ √ ∞", "Global", false, false, "Noto Sans Math"),
    NotoFontEntry("Noto Sans Mayan Numerals", "Mayan Numerals", "Mayan Numerals Script Sample", "Global", false, false, "Noto Sans Mayan Numerals"),
    NotoFontEntry("Noto Sans Medefaidrin", "Medefaidrin", "𖹀𖹁𖹂𖹃", "West Africa", false, false, "Noto Sans Medefaidrin"),
    NotoFontEntry("Noto Sans Meetei Mayek", "Meetei Mayek", "ꯃꯤꯇꯩ ꯃꯌꯦꯛ", "South Asia", false, false, "Noto Sans Meetei Mayek"),
    NotoFontEntry("Noto Sans Mende Kikakui", "Mende", "𞠀𞠁𞠂𞠃", "West Africa", false, false, "Noto Sans Mende Kikakui"),
    NotoFontEntry("Noto Sans Meroitic", "Meroitic", "𐦠𐦡𐦢𐦣", "Ancient Nubia", false, false, "Noto Sans Meroitic"),
    NotoFontEntry("Noto Sans Miao", "Pollard Miao", "𖼀𖼁𖼂𖼃", "East Asia", false, false, "Noto Sans Miao"),
    NotoFontEntry("Noto Sans Modi", "Modi", "𑘦𑘻𑘚𑘲 𑘩𑘱𑘢𑘲", "South Asia", false, false, "Noto Sans Modi"),
    NotoFontEntry("Noto Sans Mongolian", "Mongolian", "ᠮᠣᠩᠭᠣᠯ ᠬᠡᠯᠡ", "Central Asia", false, false, "Noto Sans Mongolian"),
    NotoFontEntry("Noto Sans Mono", "Mono", "Mono Script Sample", "Global", false, false, "Noto Sans Mono"),
    NotoFontEntry("Noto Sans Mro", "Mro", "𖩀𖩁𖩂𖩃", "South Asia", false, false, "Noto Sans Mro"),
    NotoFontEntry("Noto Sans Multani", "Multani", "𑊀𑊁𑊂𑊃", "South Asia", false, false, "Noto Sans Multani"),
    NotoFontEntry("Noto Sans Myanmar", "Myanmar", "မြန်မာဘာသာ", "Southeast Asia", false, false, "Noto Sans Myanmar"),
    NotoFontEntry("Noto Sans NKo", "NKo", "ߒߞߏ ߘߏ߲߬", "West Africa", false, false, "Noto Sans NKo"),
    NotoFontEntry("Noto Sans NKo Unjoined", "NKo", "ߒߞߏ ߘߏ߲߬", "West Africa", false, false, "Noto Sans NKo Unjoined"),
    NotoFontEntry("Noto Sans Nabataean", "Nabataean", "𐢀𐢁𐢂𐢃", "Ancient Middle East", false, false, "Noto Sans Nabataean"),
    NotoFontEntry("Noto Sans Nag Mundari", "Nag Mundari", "𞓐𞓑𞓒𞓓", "South Asia", false, false, "Noto Sans Nag Mundari"),
    NotoFontEntry("Noto Sans Nandinagari", "Nandinagari", "𑧁𑧂𑧃𑧄", "South Asia", false, false, "Noto Sans Nandinagari"),
    NotoFontEntry("Noto Sans New Tai Lue", "Tai Lue", "ᦑᦍᦹᦶᦑᦲᦰ", "Southeast Asia", false, false, "Noto Sans New Tai Lue"),
    NotoFontEntry("Noto Sans Newa", "Newar Nepal", "𑐣𑐾𑐥𑐵𑐮 𑐮𑐶𑐥𑐶", "South Asia", false, false, "Noto Sans Newa"),
    NotoFontEntry("Noto Sans Nushu", "Nushu", "𛅰𛅱𛅲𛅳", "East Asia", false, false, "Noto Sans Nushu"),
    NotoFontEntry("Noto Sans Ogham", "Ogham", "᚛ᚑᚌᚐᚋ᚜", "British Isles", false, false, "Noto Sans Ogham"),
    NotoFontEntry("Noto Sans Ol Chiki", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ ᱚᱞ ᱪᱤᱠᱤ", "South Asia", false, false, "Noto Sans Ol Chiki"),
    NotoFontEntry("Noto Sans Old Hungarian", "Old Hungarian", "𐲀𐲁𐲂𐲃", "Ancient Europe", false, false, "Noto Sans Old Hungarian"),
    NotoFontEntry("Noto Sans Old Italic", "Old Italic", "𐌀𐌁𐌂𐌃", "Ancient Italy", false, false, "Noto Sans Old Italic"),
    NotoFontEntry("Noto Sans Old North Arabian", "North Arabian", "𐪀𐪁𐪂𐪃", "Ancient Arabia", false, false, "Noto Sans Old North Arabian"),
    NotoFontEntry("Noto Sans Old Permic", "Old Permic", "𐍐𐍑𐍒𐍓", "Ancient Russia", false, false, "Noto Sans Old Permic"),
    NotoFontEntry("Noto Sans Old Persian", "Old Persian", "𐎠𐎡𐎢𐎣", "Ancient Persia", false, false, "Noto Sans Old Persian"),
    NotoFontEntry("Noto Sans Old Sogdian", "Old Sogdian", "𐼀𐼁𐼂𐼃", "Ancient Central Asia", false, false, "Noto Sans Old Sogdian"),
    NotoFontEntry("Noto Sans Old South Arabian", "Old South Arabian", "𐩠𐩡𐩢𐩣", "Ancient Arabia", false, false, "Noto Sans Old South Arabian"),
    NotoFontEntry("Noto Sans Old Turkic", "Old Turkic", "𐰀𐰁𐰂𐰃", "Central Asia", false, false, "Noto Sans Old Turkic"),
    NotoFontEntry("Noto Sans Oriya", "Oriya", "ଓଡ଼ିଆ ଭାଷା", "South Asia", false, false, "Noto Sans Oriya"),
    NotoFontEntry("Noto Sans Osage", "Osage", "𐓏𐓘𐓓𐓘", "Native North America", false, false, "Noto Sans Osage"),
    NotoFontEntry("Noto Sans Osmanya", "Somali Osmanya", "𐒀𐒁𐒂𐒃", "Horn of Africa", false, false, "Noto Sans Osmanya"),
    NotoFontEntry("Noto Sans Pahawh Hmong", "Pahawh Hmong", "𖬀𖬁𖬂𖬃", "Southeast Asia", false, false, "Noto Sans Pahawh Hmong"),
    NotoFontEntry("Noto Sans Palmyrene", "Palmyrene", "𐡠𐡡𐡢𐡣", "Ancient Syria", false, false, "Noto Sans Palmyrene"),
    NotoFontEntry("Noto Sans Pau Cin Hau", "Pau Cin Hau", "𑫀𑫁𑫂𑫃", "Southeast Asia", false, false, "Noto Sans Pau Cin Hau"),
    NotoFontEntry("Noto Sans PhagsPa", "PhagsPa", "PhagsPa Script Sample", "Global", false, false, "Noto Sans PhagsPa"),
    NotoFontEntry("Noto Sans Phoenician", "Phoenician", "𐤀𐤁𐤂𐤃", "Ancient Middle East", false, false, "Noto Sans Phoenician"),
    NotoFontEntry("Noto Sans Psalter Pahlavi", "Psalter Pahlavi", "𐮀𐮁𐮂𐮃", "Ancient Persia", false, false, "Noto Sans Psalter Pahlavi"),
    NotoFontEntry("Noto Sans Rejang", "Rejang", "ꤷꤥꤺꤣꤽ", "Indonesia", false, false, "Noto Sans Rejang"),
    NotoFontEntry("Noto Sans Runic", "Runic", "ᚱᚢᚾᚨᚱ", "Scandinavia", false, false, "Noto Sans Runic"),
    NotoFontEntry("Noto Sans SC", "Chinese Simplified", "简体中文字体示例展示", "East Asia", false, false, "Noto Sans SC"),
    NotoFontEntry("Noto Sans Samaritan", "Samaritan", "ࠔࠌࠓࠉ", "Middle East", false, false, "Noto Sans Samaritan"),
    NotoFontEntry("Noto Sans Saurashtra", "Saurashtra", "ꢱꣃꢬꢵꢰ꣄ꢜ꣄ꢬ", "South Asia", false, false, "Noto Sans Saurashtra"),
    NotoFontEntry("Noto Sans Sharada", "Sharada", "𑆯𑆳𑆫𑆢𑆳", "Kashmir", false, false, "Noto Sans Sharada"),
    NotoFontEntry("Noto Sans Shavian", "Shavian", "𐑖𐑱𐑝𐑾𐑯", "United Kingdom", false, false, "Noto Sans Shavian"),
    NotoFontEntry("Noto Sans Siddham", "Siddham", "𑖭𑖰𑖟𑖿𑖠𑖦𑖿", "Ancient India", false, false, "Noto Sans Siddham"),
    NotoFontEntry("Noto Sans SignWriting", "SignWriting", "𝠀𝠁𝠂𝠃", "Global", false, false, "Noto Sans SignWriting"),
    NotoFontEntry("Noto Sans Sinhala", "Sinhala", "සිංහල භාෂාව", "South Asia", false, false, "Noto Sans Sinhala"),
    NotoFontEntry("Noto Sans Sogdian", "Sogdian", "𐼰𐼱𐼲𐼳", "Ancient Silk Road", false, false, "Noto Sans Sogdian"),
    NotoFontEntry("Noto Sans Sora Sompeng", "Sora", "𑃐𑃑𑃒𑃓", "South Asia", false, false, "Noto Sans Sora Sompeng"),
    NotoFontEntry("Noto Sans Soyombo", "Soyombo", "𑩐𑩑𑩒𑩓", "Mongolia", false, false, "Noto Sans Soyombo"),
    NotoFontEntry("Noto Sans Sundanese", "Sundanese", "ᮘᮞᮞᮥᮔ᮪ᮓ", "Southeast Asia", false, false, "Noto Sans Sundanese"),
    NotoFontEntry("Noto Sans Sunuwar", "Sunuwar", "Sunuwar Script Sample", "Global", false, false, "Noto Sans Sunuwar"),
    NotoFontEntry("Noto Sans Syloti Nagri", "Syloti Nagri", "ꠍꠤꠟꠐꠤ", "South Asia", false, false, "Noto Sans Syloti Nagri"),
    NotoFontEntry("Noto Sans Symbols", "Symbols", "♠ ♣ ♥ ♦ ★ ☆", "Global", false, false, "Noto Sans Symbols"),
    NotoFontEntry("Noto Sans Symbols 2", "Symbols 2", "🜁 🜂 🜃 🜄 ᚛ ᚜", "Global", false, false, "Noto Sans Symbols 2"),
    NotoFontEntry("Noto Sans Syriac", "Syriac", "ܠܫܢܐ ܣܘܪܝܝܐ", "Middle East", false, false, "Noto Sans Syriac"),
    NotoFontEntry("Noto Sans Syriac Eastern", "Syriac", "ܣܘܪܝܝܐ", "Middle East", false, false, "Noto Sans Syriac Eastern"),
    NotoFontEntry("Noto Sans Syriac Western", "Syriac", "ܣܘܪܝܝܐ", "Middle East", false, false, "Noto Sans Syriac Western"),
    NotoFontEntry("Noto Sans TC", "Chinese Traditional", "繁體中文數位字型範例", "East Asia", false, false, "Noto Sans TC"),
    NotoFontEntry("Noto Sans Tagalog", "Tagalog", "ᜊᜌ᜔ᜊᜌᜒᜈ᜔", "Southeast Asia", false, false, "Noto Sans Tagalog"),
    NotoFontEntry("Noto Sans Tagbanwa", "Tagbanwa", "ᝦᝰᝪᝯ", "Southeast Asia", false, false, "Noto Sans Tagbanwa"),
    NotoFontEntry("Noto Sans Tai Le", "Tai Le", "ᥖᥭᥰ ᥖᥬᥲ ᥑᥨᥒᥰ", "Southeast Asia", false, false, "Noto Sans Tai Le"),
    NotoFontEntry("Noto Sans Tai Tham", "Tai Tham", "ᨣᩤᩡᨡᩣᩡ", "Southeast Asia", false, false, "Noto Sans Tai Tham"),
    NotoFontEntry("Noto Sans Tai Viet", "Tai Viet", "ꪛꪖꪫ ꪲꪫꪩ꫁ꪮꪫ", "Southeast Asia", false, false, "Noto Sans Tai Viet"),
    NotoFontEntry("Noto Sans Takri", "Korean", "한국어 글꼴 샘플입니다", "East Asia", false, false, "Noto Sans Takri"),
    NotoFontEntry("Noto Sans Tamil", "Tamil", "தமிழ் மொழி எழுத்து", "South Asia", false, false, "Noto Sans Tamil"),
    NotoFontEntry("Noto Sans Tamil Supplement", "Tamil", "தமிழ் எழுத்துருவின் அழகு", "South Asia", false, false, "Noto Sans Tamil Supplement"),
    NotoFontEntry("Noto Sans Tangsa", "Tangsa", "𖩰𖩱𖩲𖩳", "South Asia", false, false, "Noto Sans Tangsa"),
    NotoFontEntry("Noto Sans Telugu", "Telugu", "తెలుగు భాష అక్షరాలు", "South Asia", false, false, "Noto Sans Telugu"),
    NotoFontEntry("Noto Sans Thaana", "Thaana", "ދިވެހި ބަސް", "South Asia", false, false, "Noto Sans Thaana"),
    NotoFontEntry("Noto Sans Thai", "Thai", "ภาษาไทยสวยงาม", "Southeast Asia", false, false, "Noto Sans Thai"),
    NotoFontEntry("Noto Sans Thai Looped", "Thai", "ภาษาไทย ตัวหนังสือวง", "Southeast Asia", false, false, "Noto Sans Thai Looped"),
    NotoFontEntry("Noto Sans Tifinagh", "Tifinagh", "ⵜⵉⴼⵉⵏⴰⵖ", "North Africa", false, false, "Noto Sans Tifinagh"),
    NotoFontEntry("Noto Sans Tirhuta", "Maithili Tirhuta", "𑒞𑒲𑒩𑒯𑒳𑒞𑒰", "South Asia", false, false, "Noto Sans Tirhuta"),
    NotoFontEntry("Noto Sans Ugaritic", "Ugaritic", "𐎀𐎁𐎂𐎃", "Ancient Middle East", false, false, "Noto Sans Ugaritic"),
    NotoFontEntry("Noto Sans Vai", "Vai", "ꕙꔤ", "West Africa", false, false, "Noto Sans Vai"),
    NotoFontEntry("Noto Sans Vithkuqi", "Chinese HK", "香港繁體字體範例展示", "East Asia", false, false, "Noto Sans Vithkuqi"),
    NotoFontEntry("Noto Sans Wancho", "Wancho", "𞋀𞋁𞋂𞋃", "South Asia", false, false, "Noto Sans Wancho"),
    NotoFontEntry("Noto Sans Warang Citi", "Ho Warang Citi", "𑢹𑣉𑣉 𑣎𑣋𑣜", "South Asia", false, false, "Noto Sans Warang Citi"),
    NotoFontEntry("Noto Sans Yi", "Yi", "ꆈꌠ꒿ ꃀꆴꌠꌊꌦ", "China", false, false, "Noto Sans Yi"),
    NotoFontEntry("Noto Sans Zanabazar Square", "Zanabazar", "𑨀𑨁𑨂𑨃", "Mongolia", false, false, "Noto Sans Zanabazar Square"),
    NotoFontEntry("Noto Traditional Nushu", "Nushu", "𛅰𛅱𛅲𛅳", "East Asia", false, false, "Noto Traditional Nushu"),
    NotoFontEntry("Noto Znamenny Musical Notation", "Znamenny Musical Notation", "Znamenny Musical Notation Script Sample", "Global", false, false, "Noto Znamenny Musical Notation"),
    NotoFontEntry("Noto Serif", "Latin", "The quick brown fox jumps over the lazy dog", "Global", true, false, "Noto Serif"),
    NotoFontEntry("Noto Serif Ahom", "Ahom", "𑜣𑜤𑜥𑜦", "South Asia", true, false, "Noto Serif Ahom"),
    NotoFontEntry("Noto Serif Armenian", "Armenian", "Հայ սերիֆ", "Caucasus", true, false, "Noto Serif Armenian"),
    NotoFontEntry("Noto Serif Balinese", "Balinese", "Balinese Script Sample", "Global", true, false, "Noto Serif Balinese"),
    NotoFontEntry("Noto Serif Bengali", "Bengali", "বাংলা সেরিফ ফন্ট", "South Asia", true, false, "Noto Serif Bengali"),
    NotoFontEntry("Noto Serif Devanagari", "Devanagari", "हिन्दी सेरिफ़ फ़ॉन्ट", "South Asia", true, false, "Noto Serif Devanagari"),
    NotoFontEntry("Noto Serif Display", "Latin Display", "Harmonic Display Typography", "Global", true, false, "Noto Serif Display"),
    NotoFontEntry("Noto Serif Dives Akuru", "Dives Akuru", "Dives Akuru Script Sample", "Global", true, false, "Noto Serif Dives Akuru"),
    NotoFontEntry("Noto Serif Dogra", "Dogra", "𑠖𑠵𑠌𑠤𑠒", "South Asia", true, false, "Noto Serif Dogra"),
    NotoFontEntry("Noto Serif Ethiopic", "Ethiopic", "ሰሪፍ ጽሑፍ", "Africa", true, false, "Noto Serif Ethiopic"),
    NotoFontEntry("Noto Serif Georgian", "Georgian", "ქართული სერიფი", "Caucasus", true, false, "Noto Serif Georgian"),
    NotoFontEntry("Noto Serif Grantha", "Grantha", "𑌅𑌆𑌇𑌈", "South Asia", true, false, "Noto Serif Grantha"),
    NotoFontEntry("Noto Serif Gujarati", "Gujarati", "ગુજરાતી સેરિફ", "South Asia", true, false, "Noto Serif Gujarati"),
    NotoFontEntry("Noto Serif Gurmukhi", "Gurmukhi", "ਪੰਜਾਬੀ ਸੇਰਿਫ਼", "South Asia", true, false, "Noto Serif Gurmukhi"),
    NotoFontEntry("Noto Serif HK", "Chinese HK", "香港繁體字體範例展示", "East Asia", true, false, "Noto Serif HK"),
    NotoFontEntry("Noto Serif Hebrew", "Hebrew", "עברית בגופן סריף", "Middle East", true, false, "Noto Serif Hebrew"),
    NotoFontEntry("Noto Serif Hentaigana", "Hentaigana", "Hentaigana Script Sample", "Global", true, false, "Noto Serif Hentaigana"),
    NotoFontEntry("Noto Serif JP", "Japanese", "日本語セリフフォント", "East Asia", true, false, "Noto Serif JP"),
    NotoFontEntry("Noto Serif KR", "Korean", "한국어 세리프 폰트", "East Asia", true, false, "Noto Serif KR"),
    NotoFontEntry("Noto Serif Kannada", "Kannada", "ಕನ್ನಡ ಸೆರಿಫ್", "South Asia", true, false, "Noto Serif Kannada"),
    NotoFontEntry("Noto Serif Khitan Small Script", "Chinese Simplified", "简体中文字体示例展示", "East Asia", true, false, "Noto Serif Khitan Small Script"),
    NotoFontEntry("Noto Serif Khmer", "Khmer", "ខ្មែរ ស៊េរីហ្វ", "Southeast Asia", true, false, "Noto Serif Khmer"),
    NotoFontEntry("Noto Serif Khojki", "Khojki", "𑈈𑈱𑈑𑈫𑈮", "South Asia", true, false, "Noto Serif Khojki"),
    NotoFontEntry("Noto Serif Lao", "Lao", "ຕົວຢ່າງຕົວອັກສອນລາວ", "Southeast Asia", true, false, "Noto Serif Lao"),
    NotoFontEntry("Noto Serif Makasar", "Makasar", "𑻠𑻡𑻢𑻣", "Southeast Asia", true, false, "Noto Serif Makasar"),
    NotoFontEntry("Noto Serif Malayalam", "Malayalam", "മലയാളം സെരിഫ്", "South Asia", true, false, "Noto Serif Malayalam"),
    NotoFontEntry("Noto Serif Myanmar", "Myanmar", "မြန်မာစာ နမူနာ", "Southeast Asia", true, false, "Noto Serif Myanmar"),
    NotoFontEntry("Noto Serif NP Hmong", "NP Hmong", "NP Hmong Script Sample", "Global", true, false, "Noto Serif NP Hmong"),
    NotoFontEntry("Noto Serif Old Uyghur", "Old Uyghur", "Old Uyghur Script Sample", "Global", true, false, "Noto Serif Old Uyghur"),
    NotoFontEntry("Noto Serif Oriya", "Odia", "ଓଡ଼ିଆ ଭାଷା ନମୁନା", "South Asia", true, false, "Noto Serif Oriya"),
    NotoFontEntry("Noto Serif Ottoman Siyaq", "Ottoman Siyaq", "Ottoman Siyaq Script Sample", "Global", true, false, "Noto Serif Ottoman Siyaq"),
    NotoFontEntry("Noto Serif SC", "Chinese Simplified", "中文衬线字体示例", "East Asia", true, false, "Noto Serif SC"),
    NotoFontEntry("Noto Serif Sinhala", "Sinhala", "සිංහල සෙරිෆ්", "South Asia", true, false, "Noto Serif Sinhala"),
    NotoFontEntry("Noto Serif TC", "Chinese Traditional", "繁體中文襯線字體示例", "East Asia", true, false, "Noto Serif TC"),
    NotoFontEntry("Noto Serif Tamil", "Tamil", "தமிழ் எழுத்துரு", "South Asia", true, false, "Noto Serif Tamil"),
    NotoFontEntry("Noto Serif Tangut", "Tangut", "𗿢𘁥𘃎𘃿", "China", true, false, "Noto Serif Tangut"),
    NotoFontEntry("Noto Serif Telugu", "Telugu", "తెలుగు సెరిఫ్", "South Asia", true, false, "Noto Serif Telugu"),
    NotoFontEntry("Noto Serif Thai", "Thai", "ภาษาไทยซีริฟ", "Southeast Asia", true, false, "Noto Serif Thai"),
    NotoFontEntry("Noto Serif Tibetan", "Tibetan", "བོད་ཡིག་སེ་རིཕ་", "Central Asia", true, false, "Noto Serif Tibetan"),
    NotoFontEntry("Noto Serif Todhri", "Todhri", "Todhri Script Sample", "Global", true, false, "Noto Serif Todhri"),
    NotoFontEntry("Noto Serif Toto", "Toto", "𑤌𑤧𑤯𑤢𑤰", "South Asia", true, false, "Noto Serif Toto"),
    NotoFontEntry("Noto Serif Vithkuqi", "Vithkuqi", "𐕰𐕱𐕲𐕳", "Europe", true, false, "Noto Serif Vithkuqi"),
    NotoFontEntry("Noto Serif Yezidi", "Yezidi", "𐺀𐺁𐺂𐺃", "Middle East", true, false, "Noto Serif Yezidi"),
    NotoFontEntry("Noto Color Emoji", "Emoji", "😀😂🥹😍🤩😎🥳🤯🥺😱", "Global", false, false, "Noto Color Emoji"),
    NotoFontEntry("Noto Emoji", "Emoji", "😀 😁 😂 🤣 😃 😄 😅", "Global", false, false, "Noto Emoji"),
)
