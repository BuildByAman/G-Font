package app.gfont.andriod.core.engine

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface as ComposeTypeface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class TypefaceLoader(private val context: Context) {
    private val typefaceCache = ConcurrentHashMap<String, FontFamily>()

    suspend fun loadTypeface(fontFile: File): FontFamily = withContext(Dispatchers.IO) {
        val key = fontFile.absolutePath
        typefaceCache[key]?.let { return@withContext it }

        val androidTypeface = Typeface.createFromFile(fontFile)
        val composeFontFamily = FontFamily(ComposeTypeface(androidTypeface))
        typefaceCache[key] = composeFontFamily
        composeFontFamily
    }

    suspend fun createVariableTypeface(fontFile: File, variationSettings: String): FontFamily = withContext(Dispatchers.IO) {
        val key = "${fontFile.absolutePath}_$variationSettings"
        typefaceCache[key]?.let { return@withContext it }

        val builder = Typeface.Builder(fontFile)
        builder.setFontVariationSettings(variationSettings)
        val androidTypeface = builder.build()
        val composeFontFamily = FontFamily(ComposeTypeface(androidTypeface))
        typefaceCache[key] = composeFontFamily
        composeFontFamily
    }
}
