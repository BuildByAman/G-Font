package app.gfont.andriod.core.engine

data class GlyphInfo(
    val codepoint: Int,
    val hexCode: String,
    val character: String,
    val blockName: String
)

object UnicodeCmapParser {
    fun getStandardGlyphShowcase(): List<GlyphInfo> {
        val list = mutableListOf<GlyphInfo>()
        
        // Basic Latin (A-Z, a-z, 0-9, Punctuation)
        for (cp in 33..126) {
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%04X", cp),
                    character = cp.toChar().toString(),
                    blockName = "Basic Latin"
                )
            )
        }

        // Currency & Symbols
        listOf(0x20AC, 0x00A3, 0x00A5, 0x20B9, 0x00A9, 0x00AE, 0x2122).forEach { cp ->
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%04X", cp),
                    character = cp.toChar().toString(),
                    blockName = "Currency & Symbols"
                )
            )
        }

        // Devanagari Sample Glyphs (Hindi)
        for (cp in 0x0905..0x0939) {
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%04X", cp),
                    character = cp.toChar().toString(),
                    blockName = "Devanagari"
                )
            )
        }

        return list
    }

    fun getEmojiGlyphShowcase(): List<GlyphInfo> {
        val list = mutableListOf<GlyphInfo>()
        // Emoticons (Smileys)
        for (cp in 0x1F600..0x1F64F) {
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%05X", cp),
                    character = String(Character.toChars(cp)),
                    blockName = "Emoticons"
                )
            )
        }
        // Miscellaneous Symbols and Pictographs
        for (cp in 0x1F300..0x1F370) {
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%05X", cp),
                    character = String(Character.toChars(cp)),
                    blockName = "Symbols & Pictographs"
                )
            )
        }
        // Supplemental Symbols and Gestures
        for (cp in 0x1F910..0x1F930) {
            list.add(
                GlyphInfo(
                    codepoint = cp,
                    hexCode = String.format("U+%05X", cp),
                    character = String(Character.toChars(cp)),
                    blockName = "Gestures & People"
                )
            )
        }
        return list
    }
}
