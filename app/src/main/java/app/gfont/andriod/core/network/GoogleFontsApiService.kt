package app.gfont.andriod.core.network

import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleFontsApiService {
    @GET("webfonts/v1/webfonts")
    suspend fun getFontCatalog(
        @Query("key") apiKey: String,
        @Query("sort") sort: String = "popularity",
        @Query("capability") capability: String? = null
    ): GoogleFontsCatalogResponse
}
