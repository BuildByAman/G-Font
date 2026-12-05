package app.gfont.andriod.ui.screens.icons

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import android.widget.Toast
import app.gfont.andriod.core.ads.UnityAdsManager
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.ui.components.RevenueCatPaywall
import app.gfont.andriod.ui.components.UnityBannerAd
import app.gfont.andriod.core.download.IconDownloadManager
import app.gfont.andriod.core.network.FontLoaderHelper
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.domain.model.FontCategory
import app.gfont.andriod.domain.model.MaterialSymbolItem
import app.gfont.andriod.domain.repository.MaterialIconRepository
import app.gfont.andriod.ui.components.GoogleStyleSearchBar
import app.gfont.andriod.ui.components.LiquidGlassCard
import app.gfont.andriod.ui.components.LocalIosToast
import app.gfont.andriod.ui.components.findActivity
import kotlinx.coroutines.launch

data class IconDownloadRequest(
    val format: String, // "SVG" or "PNG"
    val iconName: String,
    val colorHex: String,
    val size: Int
)

private const val SYMBOLS_CDN_URL = "https://fonts.gstatic.com/s/materialsymbolsoutlined/v368/kJF1BvYX7BgnkSrUwT8OhrdQw4oELdPIeeII9v6oDMzByHX9rA6RzaxHMPdY43zj-jCxv3fzvRNU22ZXGJpEpjC_1v-p_4MrImHCIJIZrDCvHOem.ttf"

fun toPascalCase(name: String): String {
    return name.split("_").joinToString("") { part ->
        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

fun toTitleCase(name: String): String {
    return name.split("_").joinToString(" ") { part ->
        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

enum class IconSortMode(val displayName: String) {
    POPULAR("Popular"),
    ALPHABETICAL("A-Z"),
    CATEGORY("Category")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialSymbolsScreen(
    modifier: Modifier = Modifier,
    onSheetStateChange: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = LocalThemeState.current.isDark.value
    val clipboardManager = LocalClipboardManager.current
    val showIosToast = LocalIosToast.current
    val scope = rememberCoroutineScope()
    val downloadManager = remember { IconDownloadManager(context) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedIcon by remember { mutableStateOf<MaterialSymbolItem?>(null) }
    var iconSize by remember { mutableFloatStateOf(32f) }
    var selectedSort by remember { mutableStateOf(IconSortMode.POPULAR) }
    val isAdFree by RevenueCatManager.isAdFree.collectAsState()
    var showPaywall by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIcon != null) {
        onSheetStateChange?.invoke(selectedIcon != null)
    }

    val allIcons = remember { MaterialIconRepository.getIcons(context) }
    val categories = remember(allIcons) { listOf("All") + allIcons.map { it.category }.distinct().sorted() }

    var symbolFontFamily by remember { mutableStateOf<FontFamily?>(FontLoaderHelper.getCachedFamily("Material Symbols Outlined", context)) }
    LaunchedEffect(Unit) {
        if (symbolFontFamily == null) {
            symbolFontFamily = FontLoaderHelper.loadFontAsync(
                context = context,
                family = "Material Symbols Outlined",
                ttfUrl = SYMBOLS_CDN_URL,
                category = FontCategory.DISPLAY
            )
        }
    }

    val filteredIcons = remember(allIcons, searchQuery, selectedCategory, selectedSort) {
        val base = allIcons.filter { icon ->
            val matchCat = selectedCategory == "All" || icon.category.equals(selectedCategory, ignoreCase = true)
            val matchQ = searchQuery.isBlank() ||
                icon.name.contains(searchQuery, ignoreCase = true) ||
                icon.tags.any { it.contains(searchQuery, ignoreCase = true) }
            matchCat && matchQ
        }

        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            base.sortedWith(
                compareBy<MaterialSymbolItem> { icon ->
                    val n = icon.name.lowercase()
                    when {
                        n == q -> 0
                        n.startsWith(q) -> 1
                        n.contains(q) -> 2
                        else -> 3
                    }
                }.thenBy { MaterialIconRepository.getPopularRank(it.name) }
            )
        } else {
            when (selectedSort) {
                IconSortMode.POPULAR -> {
                    base.sortedWith(
                        compareBy<MaterialSymbolItem> { MaterialIconRepository.getPopularRank(it.name) }
                            .thenBy { it.name }
                    )
                }
                IconSortMode.ALPHABETICAL -> {
                    base.sortedWith(
                        compareBy<MaterialSymbolItem> {
                            if (it.name.firstOrNull()?.isDigit() == true) 1 else 0
                        }.thenBy { it.name }
                    )
                }
                IconSortMode.CATEGORY -> {
                    base.sortedWith(
                        compareBy<MaterialSymbolItem> { it.category }
                            .thenBy { MaterialIconRepository.getPopularRank(it.name) }
                    )
                }
            }
        }

    }

    var displayCount by remember(filteredIcons.size) { mutableIntStateOf(100.coerceAtMost(filteredIcons.size)) }
    val displayed = remember(filteredIcons, displayCount) { filteredIcons.take(displayCount) }
    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState.canScrollForward) {
        if (!gridState.canScrollForward && displayCount < filteredIcons.size) {
            displayCount = (displayCount + 100).coerceAtMost(filteredIcons.size)
        }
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
                        Text(
                            "Material Symbols",
                            color = ShadcnTheme.colors.foreground,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${filteredIcons.size} Vector Icons • Tap to inspect & download",
                            color = ShadcnTheme.colors.mutedForeground,
                            fontSize = 12.sp,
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
                            "${allIcons.size} Total",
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
                    placeholder = "Search 2,100+ icons (e.g. home, search)..."
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val sel = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) ShadcnTheme.colors.primary else ShadcnTheme.colors.secondary)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                cat,
                                color = if (sel) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground,
                                fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            LiquidGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Icon Size: ${iconSize.toInt()}dp",
                            color = ShadcnTheme.colors.foreground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = iconSize,
                            onValueChange = { iconSize = it },
                            valueRange = 24f..56f,
                            modifier = Modifier.width(170.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = if (isDark) Color.White else Color.Black,
                                activeTrackColor = if (isDark) Color.White else Color.Black,
                                inactiveTrackColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
                            )
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), thickness = 0.5.dp)
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Sort,
                                contentDescription = null,
                                tint = ShadcnTheme.colors.mutedForeground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Sort Order",
                                color = ShadcnTheme.colors.mutedForeground,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconSortMode.values().forEach { sortMode ->
                                val isSelected = selectedSort == sortMode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) ShadcnTheme.colors.primary
                                            else if (isDark) Color(0xFF27272A)
                                            else Color(0xFFE4E4E7)
                                        )
                                        .clickable { selectedSort = sortMode }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        when (sortMode) {
                                            IconSortMode.POPULAR -> "★ Popular"
                                            IconSortMode.ALPHABETICAL -> "A-Z"
                                            IconSortMode.CATEGORY -> "Category"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) ShadcnTheme.colors.primaryForeground else ShadcnTheme.colors.foreground
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            UnityBannerAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 88.dp),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 160.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayed, key = { it.name }) { icon ->
                    IconGridCard(
                        icon = icon,
                        iconSize = iconSize,
                        fontFamily = symbolFontFamily,
                        onClick = { selectedIcon = icon }
                    )
                }
            }
        }

    }

    if (selectedIcon != null) {
        val icon = selectedIcon!!
        val title = toTitleCase(icon.name)
        val pascalName = toPascalCase(icon.name)

        var selectedSize by remember { mutableFloatStateOf(24f) }
        var selectedColorHex by remember { mutableStateOf(if (isDark) "#FFFFFF" else "#1F1F1F") }
        var showColorPicker by remember { mutableStateOf(false) }
        var showAllTags by remember { mutableStateOf(false) }
        var selectedPlatformTab by remember { mutableIntStateOf(0) } // 0: Web, 1: Android, 2: Apple
        var androidFormat by remember { mutableStateOf("XML") } // "XML" or "Compose"
        var isDownloadingSvg by remember { mutableStateOf(false) }
        var isDownloadingPng by remember { mutableStateOf(false) }
        var pendingIconDownload by remember { mutableStateOf<IconDownloadRequest?>(null) }
        var sheetToast by remember { mutableStateOf<String?>(null) }

        val executeIconDownload: (IconDownloadRequest) -> Unit = { req ->
            scope.launch {
                if (req.format == "SVG") {
                    isDownloadingSvg = true
                    val res = downloadManager.downloadIconSvg(
                        iconName = req.iconName,
                        colorHex = req.colorHex,
                        sizeDp = req.size
                    )
                    isDownloadingSvg = false
                    if (res.success) {
                        sheetToast = "Downloaded ${req.iconName}.svg to Downloads"
                        showIosToast("Downloaded SVG", "${req.iconName}_${req.size}px.svg")
                    } else {
                        sheetToast = "Download failed: ${res.message}"
                    }
                } else {
                    isDownloadingPng = true
                    val res = downloadManager.downloadIconPng(
                        iconName = req.iconName,
                        colorHex = req.colorHex,
                        sizePx = req.size
                    )
                    isDownloadingPng = false
                    if (res.success) {
                        sheetToast = "Downloaded ${req.iconName}.png to Downloads"
                        showIosToast("Downloaded PNG", "${req.iconName}.png ready")
                    } else {
                        sheetToast = "Download failed: ${res.message}"
                    }
                }
            }
        }

        LaunchedEffect(sheetToast) {
            if (sheetToast != null) {
                kotlinx.coroutines.delay(2200)
                sheetToast = null
            }
        }

        val availableColors = listOf(
            "#1F1F1F", "#FFFFFF", "#1A73E8", "#EA4335", "#34A853", "#FBBC04", "#9333EA", "#06B6D4"
        )

        val parsedIconColor = remember(selectedColorHex) {
            try {
                Color(android.graphics.Color.parseColor(selectedColorHex))
            } catch (_: Exception) {
                if (isDark) Color.White else Color(0xFF1F1F1F)
            }
        }

        ModalBottomSheet(
            onDismissRequest = {
                selectedIcon = null
                onSheetStateChange?.invoke(false)
            },
            containerColor = ShadcnTheme.colors.background,
            contentColor = ShadcnTheme.colors.foreground,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 36.dp)
            ) {
                // Top Action Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = ShadcnTheme.colors.foreground,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = {
                            selectedSize = 24f
                            selectedColorHex = if (isDark) "#FFFFFF" else "#1F1F1F"
                        }) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Reset",
                                tint = ShadcnTheme.colors.mutedForeground,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Google Fonts Material Symbol: ${icon.name}")
                                putExtra(Intent.EXTRA_TEXT, "Material Symbol: ${icon.name}\nhttps://fonts.google.com/icons?selected=Material+Symbols+Outlined:${icon.name}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Icon"))
                        }) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = "Share",
                                tint = ShadcnTheme.colors.mutedForeground,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(onClick = {
                            selectedIcon = null
                            onSheetStateChange?.invoke(false)
                        }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = ShadcnTheme.colors.mutedForeground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Toast banner if active
                if (sheetToast != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F0F12))
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = sheetToast ?: "",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Centered Preview Card + Size & Color Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Preview Card
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.dp,
                                if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7),
                                RoundedCornerShape(16.dp)
                            )
                            .background(if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = icon.name,
                            fontFamily = symbolFontFamily ?: FontFamily.Default,
                            fontSize = (selectedSize * 1.8f).coerceIn(32f, 68f).sp,
                            color = parsedIconColor,
                            textAlign = TextAlign.Center
                        )

                        // Bottom-right copy glyph icon
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(icon.name))
                                    sheetToast = "Copied icon name: ${icon.name}"
                                    showIosToast("Copied Icon Name", icon.name)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Copy glyph",
                                tint = ShadcnTheme.colors.foreground,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    // Controls Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Size Stepper
                        Column {
                            Text(
                                "Size",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ShadcnTheme.colors.foreground
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        1.dp,
                                        if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7),
                                        RoundedCornerShape(24.dp)
                                    )
                                    .background(ShadcnTheme.colors.secondary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (selectedSize > 16f) selectedSize -= 4f
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Remove,
                                        contentDescription = "Decrease size",
                                        tint = ShadcnTheme.colors.foreground,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    "${selectedSize.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = ShadcnTheme.colors.foreground
                                )

                                IconButton(
                                    onClick = {
                                        if (selectedSize < 96f) selectedSize += 4f
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Increase size",
                                        tint = ShadcnTheme.colors.foreground,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Color Picker
                        Column {
                            Text(
                                "Color",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ShadcnTheme.colors.foreground
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        1.dp,
                                        if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7),
                                        RoundedCornerShape(24.dp)
                                    )
                                    .background(ShadcnTheme.colors.secondary)
                                    .clickable { showColorPicker = !showColorPicker }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(parsedIconColor)
                                            .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Text(
                                        selectedColorHex,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ShadcnTheme.colors.foreground
                                    )
                                }
                                Icon(
                                    if (showColorPicker) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Toggle color picker",
                                    tint = ShadcnTheme.colors.mutedForeground,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Color Palette dropdown
                            AnimatedVisibility(visible = showColorPicker) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    availableColors.forEach { hex ->
                                        val c = Color(android.graphics.Color.parseColor(hex))
                                        val isSel = selectedColorHex.equals(hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(c)
                                                .border(
                                                    if (isSel) 2.5.dp else 1.dp,
                                                    if (isSel) ShadcnTheme.colors.primary else Color.Gray.copy(alpha = 0.4f),
                                                    CircleShape
                                                )
                                                .clickable {
                                                    selectedColorHex = hex
                                                    showColorPicker = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSel) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Tags Section
                val tags = icon.tags.ifEmpty { listOf(icon.category.lowercase(), icon.name, "symbol", "icon") }
                val displayTags = if (showAllTags) tags else tags.take(7)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = displayTags.joinToString(", ") + if (!showAllTags && tags.size > 7) "..." else "",
                        fontSize = 11.sp,
                        color = ShadcnTheme.colors.mutedForeground,
                        lineHeight = 16.sp
                    )
                    if (tags.size > 7) {
                        Text(
                            text = if (showAllTags) "Show less" else "Show more",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0B57D0),
                            modifier = Modifier
                                .clickable { showAllTags = !showAllTags }
                                .padding(vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Primary Blue Action Buttons: [ ⬇ SVG ] and [ ⬇ PNG ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // SVG Download Button
                    Button(
                        onClick = {
                            val req = IconDownloadRequest(
                                format = "SVG",
                                iconName = icon.name,
                                colorHex = selectedColorHex,
                                size = selectedSize.toInt()
                            )
                            if (isAdFree) {
                                executeIconDownload(req)
                            } else {
                                pendingIconDownload = req
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0B57D0),
                            contentColor = Color.White
                        ),
                        enabled = !isDownloadingSvg
                    ) {
                        if (isDownloadingSvg) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "SVG",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // PNG Download Button
                    Button(
                        onClick = {
                            val req = IconDownloadRequest(
                                format = "PNG",
                                iconName = icon.name,
                                colorHex = selectedColorHex,
                                size = (selectedSize.toInt() * 16).coerceIn(128, 1024)
                            )
                            if (isAdFree) {
                                executeIconDownload(req)
                            } else {
                                pendingIconDownload = req
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0B57D0),
                            contentColor = Color.White
                        ),
                        enabled = !isDownloadingPng
                    ) {
                        if (isDownloadingPng) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "PNG",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Segmented Tabs: Web | Android | Apple
                val tabs = listOf("Web", "Android", "Apple")
                TabRow(
                    selectedTabIndex = selectedPlatformTab,
                    containerColor = Color.Transparent,
                    contentColor = ShadcnTheme.colors.foreground,
                    divider = {
                        HorizontalDivider(
                            color = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, tabTitle ->
                        Tab(
                            selected = selectedPlatformTab == index,
                            onClick = { selectedPlatformTab = index },
                            text = {
                                Text(
                                    tabTitle,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedPlatformTab == index) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Platform Tab Content
                when (selectedPlatformTab) {
                    0 -> {
                        // WEB TAB
                        WebPlatformTabContent(
                            icon = icon,
                            selectedSize = selectedSize.toInt(),
                            onCopy = { label, text ->
                                clipboardManager.setText(AnnotatedString(text))
                                sheetToast = "Copied $label"
                                showIosToast("Copied to Clipboard", label)
                            }
                        )
                    }
                    1 -> {
                        // ANDROID TAB
                        AndroidPlatformTabContent(
                            icon = icon,
                            pascalName = pascalName,
                            selectedSize = selectedSize.toInt(),
                            selectedColorHex = selectedColorHex,
                            androidFormat = androidFormat,
                            onFormatChange = { androidFormat = it },
                            onCopy = { label, text ->
                                clipboardManager.setText(AnnotatedString(text))
                                sheetToast = "Copied $label"
                                showIosToast("Copied to Clipboard", label)
                            }
                        )
                    }
                    2 -> {
                        // APPLE TAB
                        ApplePlatformTabContent(
                            icon = icon,
                            selectedSize = selectedSize.toInt(),
                            selectedColorHex = selectedColorHex,
                            onCopy = { label, text ->
                                clipboardManager.setText(AnnotatedString(text))
                                sheetToast = "Copied $label"
                                showIosToast("Copied to Clipboard", label)
                            }
                        )
                    }
                }
            }
        }

        if (pendingIconDownload != null) {
            val req = pendingIconDownload!!
            AlertDialog(
                onDismissRequest = { pendingIconDownload = null },
                containerColor = ShadcnTheme.colors.surface,
                titleContentColor = ShadcnTheme.colors.foreground,
                textContentColor = ShadcnTheme.colors.mutedForeground,
                title = {
                    Text(
                        "Download ${req.format}",
                        fontWeight = FontWeight.Bold,
                        color = ShadcnTheme.colors.foreground
                    )
                },
                text = {
                    Column {
                        Text(
                            "Watch a short sponsored video to download ${req.iconName}.${req.format.lowercase()} for free.",
                            color = ShadcnTheme.colors.mutedForeground,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5))
                                .clickable {
                                    pendingIconDownload = null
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
                            val downloadReq = req
                            pendingIconDownload = null
                            val activity = context.findActivity()
                            if (activity != null) {
                                UnityAdsManager.showRewarded(
                                    activity = activity,
                                    onRewardEarned = {
                                        executeIconDownload(downloadReq)
                                    },
                                    onSkipped = {
                                        showIosToast("Download Cancelled", "Video was not completed. Watch full video to download.")
                                    },
                                    onUnavailable = {
                                        // If ad is temporarily unavailable, allow download so user isn't stuck
                                        executeIconDownload(downloadReq)
                                    }
                                )
                            } else {
                                executeIconDownload(downloadReq)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShadcnTheme.colors.primary,
                            contentColor = ShadcnTheme.colors.primaryForeground
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Watch Ad & Download", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { pendingIconDownload = null }
                    ) {
                        Text("Cancel", color = ShadcnTheme.colors.mutedForeground)
                    }
                }
            )
        }

        RevenueCatPaywall(
            isOpen = showPaywall,
            onDismiss = { showPaywall = false },
            onPurchaseSuccess = {
                showIosToast("Remove Ads", "All ads removed permanently")
            }
        )
    }
}

@Composable
fun WebPlatformTabContent(
    icon: MaterialSymbolItem,
    selectedSize: Int,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Instructions
        Column {
            Text(
                "Instructions",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Check the Material Symbols guide for advanced examples such as animations and font loading optimization.",
                fontSize = 11.sp,
                color = ShadcnTheme.colors.mutedForeground,
                lineHeight = 16.sp
            )
        }

        // Variable icon font
        val varLinkCode = "<link rel=\"stylesheet\" href=\"https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200&icon_names=${icon.name}\" />"
        val varCssCode = "<style>\n.material-symbols-outlined {\n  font-variation-settings:\n  'FILL' 0,\n  'wght' 400,\n  'GRAD' 0,\n  'opsz' $selectedSize\n}\n</style>"

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Variable icon font",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            Text(
                "Add the variable font stylesheet request to your head tag and the current variable axes configuration to icons using CSS.",
                fontSize = 11.sp,
                color = ShadcnTheme.colors.mutedForeground,
                lineHeight = 16.sp
            )
            CodeSnippetCard(
                code = varLinkCode,
                onCopy = { onCopy("Variable Font Link", varLinkCode) }
            )
            CodeSnippetCard(
                code = varCssCode,
                onCopy = { onCopy("Variable Font CSS", varCssCode) }
            )
        }

        // Static icon font
        val staticLinkCode = "<link rel=\"stylesheet\" href=\"https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@$selectedSize,400,0,0&icon_names=${icon.name}\" />"
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Static icon font",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            Text(
                "Alternatively, the current configuration can be loaded as a static font instead of a variable one.",
                fontSize = 11.sp,
                color = ShadcnTheme.colors.mutedForeground,
                lineHeight = 16.sp
            )
            CodeSnippetCard(
                code = staticLinkCode,
                onCopy = { onCopy("Static Font Link", staticLinkCode) }
            )
        }

        // Inserting the icon
        val insertCode = "<span class=\"material-symbols-outlined\">\n${icon.name}\n</span>"
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Inserting the icon",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            CodeSnippetCard(
                code = insertCode,
                onCopy = { onCopy("HTML Span Tag", insertCode) }
            )
        }

        // Code point
        val codepointText = icon.codepoint.ifBlank { "e8b6" }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Code point",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            CodeSnippetCard(
                code = codepointText,
                onCopy = { onCopy("Codepoint", codepointText) }
            )
        }

        // Icon name
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Icon name",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            CodeSnippetCard(
                code = icon.name,
                onCopy = { onCopy("Icon Name", icon.name) }
            )
        }

    }
}

@Composable
fun AndroidPlatformTabContent(
    icon: MaterialSymbolItem,
    pascalName: String,
    selectedSize: Int,
    selectedColorHex: String,
    androidFormat: String,
    onFormatChange: (String) -> Unit,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Radio toggle: XML | Compose
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onFormatChange("XML") }
            ) {
                RadioButton(
                    selected = androidFormat == "XML",
                    onClick = { onFormatChange("XML") },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Color(0xFF0B57D0)
                    )
                )
                Text(
                    "XML",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShadcnTheme.colors.foreground
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onFormatChange("Compose") }
            ) {
                RadioButton(
                    selected = androidFormat == "Compose",
                    onClick = { onFormatChange("Compose") },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Color(0xFF0B57D0)
                    )
                )
                Text(
                    "Compose",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShadcnTheme.colors.foreground
                )
            }
        }

        if (androidFormat == "XML") {
            val xmlUsageCode = "<ImageView\n    android:layout_width=\"${selectedSize}dp\"\n    android:layout_height=\"${selectedSize}dp\"\n    android:src=\"@drawable/${icon.name}\"\n    android:contentDescription=\"${toTitleCase(icon.name)}\" />"
            val xmlVectorNotice = "<!-- Download Vector Drawable SVG above and import via -->\n<!-- File > New > Vector Asset in Android Studio -->"

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Use with Views",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ShadcnTheme.colors.foreground
                )
                Text(
                    "Download the Vector Drawable SVG above and follow the import instructions.",
                    fontSize = 11.sp,
                    color = ShadcnTheme.colors.mutedForeground,
                    lineHeight = 16.sp
                )
                CodeSnippetCard(
                    code = xmlUsageCode,
                    onCopy = { onCopy("Android View XML", xmlUsageCode) }
                )
                CodeSnippetCard(
                    code = xmlVectorNotice,
                    onCopy = { onCopy("Vector Import instructions", xmlVectorNotice) }
                )
            }
        } else {
            val composeIconsCode = "Icon(\n    imageVector = Icons.Rounded.$pascalName,\n    contentDescription = \"${toTitleCase(icon.name)}\",\n    modifier = Modifier.size(${selectedSize}.dp)\n)"
            val composePainterCode = "Icon(\n    painter = painterResource(id = R.drawable.${icon.name}),\n    contentDescription = \"${toTitleCase(icon.name)}\",\n    tint = Color(0xFF${selectedColorHex.removePrefix("#")}),\n    modifier = Modifier.size(${selectedSize}.dp)\n)"

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Use with Jetpack Compose",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ShadcnTheme.colors.foreground
                )
                Text(
                    "Use Material Icons standard vector or local drawable resource in Compose.",
                    fontSize = 11.sp,
                    color = ShadcnTheme.colors.mutedForeground,
                    lineHeight = 16.sp
                )
                CodeSnippetCard(
                    code = composeIconsCode,
                    onCopy = { onCopy("Compose Icons.Rounded", composeIconsCode) }
                )
                CodeSnippetCard(
                    code = composePainterCode,
                    onCopy = { onCopy("Compose painterResource", composePainterCode) }
                )
            }
        }

    }
}

@Composable
fun ApplePlatformTabContent(
    icon: MaterialSymbolItem,
    selectedSize: Int,
    selectedColorHex: String,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                "Use in iOS",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ShadcnTheme.colors.foreground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Follow the instructions to use symbols with UIKit or SwiftUI.",
                fontSize = 11.sp,
                color = ShadcnTheme.colors.mutedForeground,
                lineHeight = 16.sp
            )
        }

        val swiftCode = "UIImage(named: \"${icon.name}\")"
        val objcCode = "[UIImage imageNamed:@\"${icon.name}\"]"
        val swiftUiCode = "Image(\"${icon.name}\")\n    .renderingMode(.template)\n    .frame(width: $selectedSize, height: $selectedSize)"
        val flutterCode = "Icon(\n  Icons.${icon.name},\n  size: ${selectedSize}.0,\n)"

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Swift UIKit",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ShadcnTheme.colors.mutedForeground
            )
            CodeSnippetCard(
                code = swiftCode,
                onCopy = { onCopy("Swift UIImage", swiftCode) }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Objective-C",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ShadcnTheme.colors.mutedForeground
            )
            CodeSnippetCard(
                code = objcCode,
                onCopy = { onCopy("Objective-C UIImage", objcCode) }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "SwiftUI",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ShadcnTheme.colors.mutedForeground
            )
            CodeSnippetCard(
                code = swiftUiCode,
                onCopy = { onCopy("SwiftUI Image", swiftUiCode) }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Flutter",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ShadcnTheme.colors.mutedForeground
            )
            CodeSnippetCard(
                code = flutterCode,
                onCopy = { onCopy("Flutter Icon", flutterCode) }
            )
        }

    }
}

@Composable
fun CodeSnippetCard(
    code: String,
    onCopy: () -> Unit
) {
    val isDark = LocalThemeState.current.isDark.value
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isDark) Color(0xFF1E2124) else Color(0xFFF1F3F4))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = code,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = if (isDark) Color(0xFFE4E4E7) else Color(0xFF202124),
                lineHeight = 16.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onCopy)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = "Copy code",
                        tint = Color(0xFF0B57D0),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        "Copy code",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0B57D0)
                    )
                }
            }
        }

    }
}

@Composable
fun IconGridCard(
    icon: MaterialSymbolItem,
    iconSize: Float,
    fontFamily: FontFamily?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ShadcnTheme.colors.secondary)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = icon.name,
                fontFamily = fontFamily ?: FontFamily.Default,
                fontSize = iconSize.sp,
                color = ShadcnTheme.colors.foreground,
                textAlign = TextAlign.Center,
                lineHeight = iconSize.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = icon.name,
                fontSize = 10.sp,
                color = ShadcnTheme.colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

    }
}
