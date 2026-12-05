package app.gfont.andriod.core.network

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class CdnFontStreamer(private val context: Context) {
    private val client = OkHttpClient.Builder().build()
    private val fontCacheDir = File(context.cacheDir, "fonts").apply {
        if (!exists()) mkdirs()
    }

    suspend fun streamFontToFile(family: String, variant: String, downloadUrl: String): File = withContext(Dispatchers.IO) {
        val safeFileName = "${family.replace(" ", "_")}_${variant}.ttf"
        val targetFile = File(fontCacheDir, safeFileName)
        if (targetFile.exists() && targetFile.length() > 0) {
            return@withContext targetFile
        }

        val request = Request.Builder().url(downloadUrl).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("Failed to stream font: ${response.code}")
            val body = response.body ?: throw IllegalStateException("Empty font body")
            body.byteStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
        targetFile
    }

    fun getCachedFile(family: String, variant: String): File? {
        val safeFileName = "${family.replace(" ", "_")}_${variant}.ttf"
        val targetFile = File(fontCacheDir, safeFileName)
        return if (targetFile.exists()) targetFile else null
    }
}
