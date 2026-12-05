package app.gfont.andriod.domain.model

data class FontItem(
    val id: String,
    val family: String,
    val category: FontCategory,
    val variants: List<String>,
    val subsets: List<String>,
    val version: String,
    val ttfUrl: String,
    val isVariable: Boolean = false,
    val variableAxes: List<VariableAxis> = emptyList(),
    val lastModified: String = "",
    val isFavorite: Boolean = false,
    val popularityRank: Int = 0,
    val samplePangram: String = "Sphinx of black quartz judge my vow.",
    val designer: String = "Google Fonts",
    val stylesCount: Int = variants.size,
    val tags: List<String> = listOf(category.displayName),
    val files: Map<String, String> = emptyMap()
)

data class FontStyleItem(
    val variantKey: String,
    val displayName: String,
    val weight: Int,
    val isItalic: Boolean,
    val ttfUrl: String = ""
)

fun FontItem.getSortedStyleItems(): List<FontStyleItem> {
    fun parseVariant(v: String): FontStyleItem {
        val isItalic = v.endsWith("italic", ignoreCase = true) || v.equals("italic", ignoreCase = true)
        val clean = v.replace("italic", "", ignoreCase = true).trim()
        val (w, name) = when (clean.lowercase()) {
            "100" -> 100 to "Thin 100"
            "200" -> 200 to "ExtraLight 200"
            "300" -> 300 to "Light 300"
            "500" -> 500 to "Medium 500"
            "600" -> 600 to "SemiBold 600"
            "700" -> 700 to "Bold 700"
            "800" -> 800 to "ExtraBold 800"
            "900" -> 900 to "Black 900"
            else -> 400 to "Regular 400"
        }
        val fullDisplay = if (isItalic && !name.contains("Italic", ignoreCase = true)) "$name Italic" else name
        val url = files[v] ?: files[clean] ?: ttfUrl
        return FontStyleItem(
            variantKey = v,
            displayName = fullDisplay,
            weight = w,
            isItalic = isItalic,
            ttfUrl = url
        )
    }

    if (variants.isNotEmpty() && (variants.size > 1 || !isVariable)) {
        return variants.map { parseVariant(it) }.sortedWith(
            compareBy<FontStyleItem> { it.weight }.thenBy { it.isItalic }
        )
    }

    // Standard 9 full-spectrum weights for variable or single-variant fonts
    val standardWeights = listOf(
        100 to "Thin 100",
        200 to "ExtraLight 200",
        300 to "Light 300",
        400 to "Regular 400",
        500 to "Medium 500",
        600 to "SemiBold 600",
        700 to "Bold 700",
        800 to "ExtraBold 800",
        900 to "Black 900"
    )
    val list = mutableListOf<FontStyleItem>()
    for ((w, name) in standardWeights) {
        val key = if (w == 400) "regular" else w.toString()
        list.add(FontStyleItem(key, name, w, false, files[key] ?: ttfUrl))
        if (variants.any { it.contains("italic", ignoreCase = true) } || isVariable) {
            val iKey = if (w == 400) "italic" else "${w}italic"
            list.add(FontStyleItem(iKey, "$name Italic", w, true, files[iKey] ?: ttfUrl))
        }
    }
    return list
}

enum class FontCategory(val displayName: String, val apiValue: String) {
    ALL("All", "all"),
    SANS_SERIF("Sans Serif", "sans-serif"),
    SERIF("Serif", "serif"),
    DISPLAY("Display", "display"),
    HANDWRITING("Handwriting", "handwriting"),
    MONOSPACE("Monospace", "monospace")
}

enum class FontSort(val displayName: String, val queryValue: String) {
    POPULARITY("Most Popular", "popularity"),
    DATE("Newest", "date"),
    TRENDING("Trending", "trending"),
    ALPHABETICAL("Name A to Z", "alpha"),
    STYLES("Most Styles", "styles")
}

typealias FontSortOrder = FontSort
