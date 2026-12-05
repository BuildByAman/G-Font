package app.gfont.andriod.domain.model

data class NotoItem(
    val id: String,
    val scriptName: String,
    val nativeGreeting: String,
    val region: String,
    val sampleText: String,
    val ttfUrl: String = "",
    val scriptType: ScriptCategory = ScriptCategory.LIVING
)

data class NotoEmojiItem(
    val id: String,
    val name: String,
    val lottieUrl: String,
    val category: String,
    val hexCode: String = "",
    val unicode: String = ""
)

enum class ScriptCategory {
    LIVING,
    HISTORICAL,
    EMOJI_SYMBOLS
}
