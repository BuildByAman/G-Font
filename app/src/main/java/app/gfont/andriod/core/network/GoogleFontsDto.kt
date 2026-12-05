package app.gfont.andriod.core.network

import kotlinx.serialization.Serializable

@Serializable
data class GoogleFontsCatalogResponse(
    val kind: String = "",
    val items: List<GoogleFontDto> = emptyList()
)

@Serializable
data class GoogleFontDto(
    val family: String,
    val category: String = "sans-serif",
    val variants: List<String> = emptyList(),
    val subsets: List<String> = emptyList(),
    val version: String = "v1",
    val lastModified: String = "",
    val files: Map<String, String> = emptyMap()
)
