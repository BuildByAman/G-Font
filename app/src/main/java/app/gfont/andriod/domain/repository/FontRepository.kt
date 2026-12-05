package app.gfont.andriod.domain.repository

import android.content.Context
import android.util.Log
import app.gfont.andriod.core.database.FavoriteDao
import app.gfont.andriod.core.database.FavoriteEntity
import app.gfont.andriod.core.database.FontDao
import app.gfont.andriod.core.database.FontEntity
import app.gfont.andriod.core.network.CdnFontStreamer
import app.gfont.andriod.core.network.GoogleFontDto
import app.gfont.andriod.core.network.GoogleFontsApiService
import app.gfont.andriod.domain.model.FontCategory
import app.gfont.andriod.domain.model.FontItem
import app.gfont.andriod.domain.model.VariableAxis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

class FontRepository(
    private val context: Context,
    private val fontDao: FontDao,
    private val favoriteDao: FavoriteDao,
    private val apiService: GoogleFontsApiService,
    private val cdnStreamer: CdnFontStreamer
) {
    private val jsonParser = Json { ignoreUnknownKeys = true }
    val googleApiKey = "AIzaSyCU72sVYQvAmNfRlR0UrFEDy2198cnasnw"

    suspend fun initializeDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val count = fontDao.getFontsCount()
        if (count == 0) {
            seedDatabaseFromAsset()
        }
        // Asynchronously sync latest updates from Google Fonts API
        syncWithGoogleApi()
    }

    suspend fun syncWithGoogleApi() = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFontCatalog(apiKey = googleApiKey)
            if (response.items.isNotEmpty()) {
                val entities = response.items.mapIndexed { index, dto ->
                    val categoryEnum = mapCategory(dto.category)
                    val isVar = dto.variants.contains("variable") || dto.variants.size > 8
                    FontEntity(
                        family = dto.family,
                        category = categoryEnum.apiValue,
                        variants = dto.variants,
                        subsets = dto.subsets,
                        version = dto.version,
                        lastModified = dto.lastModified,
                        files = dto.files,
                        isVariable = isVar,
                        designer = "Google Fonts Community",
                        popularityRank = index + 1
                    )
                }
                fontDao.insertFonts(entities)
                Log.d("FontRepository", "Successfully synced ${entities.size} live fonts from Google Fonts API!")
            }
        } catch (e: Exception) {
            Log.e("FontRepository", "Google Fonts API sync fallback to local database: ${e.message}")
        }
    }

    private suspend fun seedDatabaseFromAsset() = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.assets.open("fonts_catalog.json").bufferedReader().use { it.readText() }
            val items = jsonParser.decodeFromString<List<GoogleFontDto>>(jsonString)
            val entities = items.mapIndexed { index, dto ->
                val categoryEnum = mapCategory(dto.category)
                val isVar = dto.variants.contains("variable") || dto.variants.size > 8
                FontEntity(
                    family = dto.family,
                    category = categoryEnum.apiValue,
                    variants = dto.variants,
                    subsets = dto.subsets,
                    version = dto.version,
                    lastModified = dto.lastModified,
                    files = dto.files,
                    isVariable = isVar,
                    designer = "Google Fonts Community",
                    popularityRank = index + 1
                )
            }
            fontDao.insertFonts(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllFonts(): Flow<List<FontItem>> {
        return fontDao.getAllFonts().map { list -> list.map { it.toDomain() } }
    }

    fun filterFonts(searchQuery: String, category: String, sortBy: String): Flow<List<FontItem>> {
        return fontDao.filterFonts(searchQuery, category, sortBy).map { list -> list.map { it.toDomain() } }
    }

    fun getFavorites(): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavorites()
    }

    suspend fun toggleFavorite(family: String) = withContext(Dispatchers.IO) {
        val existing = favoriteDao.getFavoritesList()
        val isAlreadyFav = existing.any { it.family == family }
        if (isAlreadyFav) {
            favoriteDao.removeFavorite(family)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(family = family))
        }
    }

    suspend fun streamFontTtf(family: String, variant: String, ttfUrl: String): File {
        return cdnStreamer.streamFontToFile(family, variant, ttfUrl)
    }

    private fun mapCategory(cat: String): FontCategory {
        return when (cat.lowercase()) {
            "sans-serif" -> FontCategory.SANS_SERIF
            "serif" -> FontCategory.SERIF
            "display" -> FontCategory.DISPLAY
            "handwriting" -> FontCategory.HANDWRITING
            "monospace" -> FontCategory.MONOSPACE
            else -> FontCategory.SANS_SERIF
        }
    }

    private fun FontEntity.toDomain(): FontItem {
        val cat = mapCategory(category)
        val defaultTtf = files["regular"] ?: files.values.firstOrNull() ?: ""
        val axes = if (isVariable) {
            listOf(
                VariableAxis.weightAxis(),
                VariableAxis.widthAxis(),
                VariableAxis.slantAxis(),
                VariableAxis.opticalSizeAxis()
            )
        } else emptyList()

        return FontItem(
            id = family.lowercase().replace(" ", "_"),
            family = family,
            category = cat,
            variants = variants,
            subsets = subsets,
            version = version,
            ttfUrl = defaultTtf,
            isVariable = isVariable,
            variableAxes = axes,
            lastModified = lastModified,
            popularityRank = popularityRank,
            designer = designer,
            files = files
        )
    }
}
