package app.gfont.andriod.domain.model

data class MaterialSymbolItem(
    val name: String,
    val category: String,
    val codepoint: String,
    val tags: List<String> = emptyList(),
    val fill: Float = 0f,
    val weight: Int = 400,
    val grade: Int = 0,
    val opticalSize: Int = 24
)

enum class IconStyle(val displayName: String) {
    OUTLINED("Outlined"),
    ROUNDED("Rounded"),
    SHARP("Sharp")
}
