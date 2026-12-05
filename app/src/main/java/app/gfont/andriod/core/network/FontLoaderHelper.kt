package app.gfont.andriod.core.network

import android.content.Context
import android.util.Log
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.gfont.andriod.domain.model.FontCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object FontLoaderHelper {
    private val fontFamiliesCache = ConcurrentHashMap<String, FontFamily>()

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun getFontCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "fonts")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getCategoryFallback(category: FontCategory): FontFamily {
        return when (category) {
            FontCategory.SERIF -> FontFamily.Serif
            FontCategory.MONOSPACE -> FontFamily.Monospace
            FontCategory.HANDWRITING -> FontFamily.Cursive
            FontCategory.DISPLAY -> FontFamily.Serif
            FontCategory.SANS_SERIF -> FontFamily.SansSerif
            else -> FontFamily.Default
        }
    }

    /**
     * Checks memory cache or disk cache synchronously. Returns null if not cached yet.
     */
    fun getCachedFamily(family: String, context: Context): FontFamily? {
        fontFamiliesCache[family]?.let { return it }

        val safeName = family.replace(" ", "_").lowercase() + ".ttf"
        val cachedFile = File(getFontCacheDir(context), safeName)
        if (cachedFile.exists() && cachedFile.length() > 500) {
            try {
                val customFamily = FontFamily(Font(cachedFile))
                fontFamiliesCache[family] = customFamily
                return customFamily
            } catch (e: Exception) {
                Log.w("FontLoaderHelper", "Failed to load cached font $family: ${e.message}")
            }
        }
        return null
    }

    /**
     * Downloads the TTF asynchronously from Google Fonts CDN and caches it.
     */
    suspend fun loadFontAsync(
        context: Context,
        family: String,
        ttfUrl: String,
        category: FontCategory
    ): FontFamily = withContext(Dispatchers.IO) {
        getCachedFamily(family, context)?.let { return@withContext it }

        if (ttfUrl.isNotBlank()) {
            val safeName = family.replace(" ", "_").lowercase() + ".ttf"
            val targetFile = File(getFontCacheDir(context), safeName)
            val tempFile = File(getFontCacheDir(context), "$safeName.tmp")

            try {
                val url = if (ttfUrl.startsWith("http://")) ttfUrl.replace("http://", "https://") else ttfUrl
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        response.body?.byteStream()?.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        if (tempFile.exists() && tempFile.length() > 500) {
                            if (targetFile.exists()) targetFile.delete()
                            tempFile.renameTo(targetFile)
                            val loaded = FontFamily(Font(targetFile))
                            fontFamiliesCache[family] = loaded
                            return@withContext loaded
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("FontLoaderHelper", "Error streaming TTF for $family: ${e.message}")
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }

        return@withContext getCategoryFallback(category)
    }

    /**
     * Backward-compatibility synchronous helper
     */
    fun getFontFamily(family: String, cachedTtfFile: File? = null): FontFamily {
        fontFamiliesCache[family]?.let { return it }
        if (cachedTtfFile != null && cachedTtfFile.exists() && cachedTtfFile.length() > 500) {
            try {
                val customFamily = FontFamily(Font(cachedTtfFile))
                fontFamiliesCache[family] = customFamily
                return customFamily
            } catch (e: Exception) {
                // fallback
            }
        }
        return when {
            family.contains("Serif", ignoreCase = true) -> FontFamily.Serif
            family.contains("Mono", ignoreCase = true) -> FontFamily.Monospace
            family.contains("Cursive", ignoreCase = true) -> FontFamily.Cursive
            else -> FontFamily.Default
        }
    }
}
