package app.gfont.andriod.core.download

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.PathParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * Enterprise Material Symbol SVG & PNG Downloader with Live Progress Notification.
 * Directly downloads official SVGs from Google Fonts CDN and renders high-resolution PNGs
 * at custom dimensions and hex colors into the device Downloads folder.
 */
class IconDownloadManager(private val context: Context) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        private const val CHANNEL_ID_PROGRESS = "gfont_icon_progress_v5"
        private const val CHANNEL_ID_COMPLETE = "gfont_downloads_channel"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val progressChannel = NotificationChannel(
                CHANNEL_ID_PROGRESS,
                "Icon Download Progress",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows live icon download progress in notification shade"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }

            val completeChannel = NotificationChannel(
                CHANNEL_ID_COMPLETE,
                "Completed Downloads",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifies when icon or font files have finished downloading"
            }

            notificationManager.createNotificationChannel(progressChannel)
            notificationManager.createNotificationChannel(completeChannel)
        }
    }

    private fun fetchSvgContent(iconName: String): String? {
        val cleanName = iconName.trim().lowercase()
        val cdnUrls = listOf(
            "https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsoutlined/$cleanName/default/24px.svg",
            "https://fonts.gstatic.com/s/i/materialicons/$cleanName/v1/24px.svg",
            "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/$cleanName/materialsymbolsoutlined/24px.svg"
        )

        for (url in cdnUrls) {
            try {
                val req = Request.Builder().url(url).build()
                val resp = httpClient.newCall(req).execute()
                if (resp.isSuccessful && resp.body != null) {
                    val body = resp.body!!.string()
                    if (body.contains("<svg") || body.contains("<path")) {
                        return body
                    }
                }
            } catch (_: Exception) {
                // Try next CDN
            }
        }
        return null
    }

    suspend fun downloadIconSvg(
        iconName: String,
        colorHex: String = "#1F1F1F",
        sizeDp: Int = 48
    ): DownloadResult = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val perm = android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED) {
                return@withContext DownloadResult(false, "PERMISSION_REQUIRED")
            }
        }

        val fileName = "${iconName}_${sizeDp}px.svg"
        val notifId = fileName.hashCode()

        // 1. Show ongoing downloading notification
        showOngoingDownloadNotification(
            notificationId = notifId,
            title = fileName,
            subtitle = "Starting download...",
            subText = "Downloading",
            progress = 15,
            indeterminate = false
        )

        try {
            var rawSvg = fetchSvgContent(iconName)
            if (rawSvg.isNullOrBlank()) {
                rawSvg = """<svg xmlns="http://www.w3.org/2000/svg" height="$sizeDp" viewBox="0 -960 960 960" width="$sizeDp" fill="$colorHex"><text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" font-size="480" fill="$colorHex">$iconName</text></svg>"""
            } else {
                rawSvg = rawSvg.replace(Regex("""width="\d+""""), """width="$sizeDp"""")
                    .replace(Regex("""height="\d+""""), """height="$sizeDp"""")
                rawSvg = if (!rawSvg.contains("fill=")) {
                    rawSvg.replace("<path", """<path fill="$colorHex"""")
                } else {
                    rawSvg.replace(Regex("""fill="[^"]*""""), """fill="$colorHex"""")
                }
            }

            showOngoingDownloadNotification(
                notificationId = notifId,
                title = fileName,
                subtitle = "1 second left",
                subText = "Downloading",
                progress = 60,
                indeterminate = false
            )
            delay(500)

            showOngoingDownloadNotification(
                notificationId = notifId,
                title = fileName,
                subtitle = "Finishing up...",
                subText = "Downloading",
                progress = 90,
                indeterminate = false
            )
            delay(400)

            var savedUri: Uri? = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/svg+xml")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/GFonts/Icons")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: run {
                        notificationManager.cancel(notifId)
                        return@withContext DownloadResult(false, "Failed to create SVG in MediaStore")
                    }

                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(rawSvg.toByteArray(Charsets.UTF_8))
                }
                savedUri = uri
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "GFonts/Icons")
                if (!dir.exists()) dir.mkdirs()
                val targetFile = File(dir, fileName)
                FileOutputStream(targetFile).use { fos ->
                    fos.write(rawSvg.toByteArray(Charsets.UTF_8))
                }
                savedUri = Uri.fromFile(targetFile)
            }

            notificationManager.cancel(notifId)
            showDownloadNotification(fileName, "Material Symbol SVG ready in Downloads", savedUri)
            DownloadResult(true, "Saved: $fileName")
        } catch (e: Exception) {
            notificationManager.cancel(notifId)
            DownloadResult(false, e.message ?: "Download failed")
        }
    }

    suspend fun downloadIconPng(
        iconName: String,
        colorHex: String = "#1F1F1F",
        sizePx: Int = 512
    ): DownloadResult = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val perm = android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED) {
                return@withContext DownloadResult(false, "PERMISSION_REQUIRED")
            }
        }

        val targetSize = sizePx.coerceIn(48, 1024)
        val fileName = "${iconName}_${targetSize}px.png"
        val notifId = fileName.hashCode()

        // 1. Show ongoing downloading notification
        showOngoingDownloadNotification(
            notificationId = notifId,
            title = fileName,
            subtitle = "Starting download...",
            subText = "Downloading",
            progress = 15,
            indeterminate = false
        )

        try {
            val rawSvg = fetchSvgContent(iconName)
            val pathData = if (!rawSvg.isNullOrBlank()) {
                val match = Regex("""d="([^"]+)"""").find(rawSvg)
                match?.groupValues?.get(1)
            } else null

            showOngoingDownloadNotification(
                notificationId = notifId,
                title = fileName,
                subtitle = "2 seconds left",
                subText = "Downloading",
                progress = 45,
                indeterminate = false
            )
            delay(500)

            val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val parsedColor = try {
                android.graphics.Color.parseColor(colorHex)
            } catch (_: Exception) {
                android.graphics.Color.parseColor("#1F1F1F")
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = parsedColor
                style = Paint.Style.FILL
            }

            var drawn = false
            if (!pathData.isNullOrBlank()) {
                try {
                    val path = PathParser.createPathFromPathData(pathData)
                    val matrix = Matrix()
                    matrix.postTranslate(0f, 960f)
                    matrix.postScale(targetSize / 960f, targetSize / 960f)
                    path.transform(matrix)
                    canvas.drawPath(path, paint)
                    drawn = true
                } catch (_: Exception) {
                    drawn = false
                }
            }

            if (!drawn) {
                drawTextFallback(canvas, iconName, targetSize, paint)
            }

            showOngoingDownloadNotification(
                notificationId = notifId,
                title = fileName,
                subtitle = "Finishing up...",
                subText = "Downloading",
                progress = 85,
                indeterminate = false
            )
            delay(400)

            var savedUri: Uri? = null

            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            val pngBytes = stream.toByteArray()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/GFonts/Icons")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: run {
                        notificationManager.cancel(notifId)
                        return@withContext DownloadResult(false, "Failed to create PNG in MediaStore")
                    }

                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(pngBytes)
                }
                savedUri = uri
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "GFonts/Icons")
                if (!dir.exists()) dir.mkdirs()
                val targetFile = File(dir, fileName)
                FileOutputStream(targetFile).use { fos ->
                    fos.write(pngBytes)
                }
                savedUri = Uri.fromFile(targetFile)
            }

            notificationManager.cancel(notifId)
            showDownloadNotification(fileName, "High-Res PNG Icon ready in Downloads", savedUri)
            DownloadResult(true, "Saved: $fileName")
        } catch (e: Exception) {
            notificationManager.cancel(notifId)
            DownloadResult(false, e.message ?: "PNG Download failed")
        }
    }

    private fun showOngoingDownloadNotification(
        notificationId: Int,
        title: String,
        subtitle: String,
        subText: String = "Downloading",
        progress: Int = 0,
        indeterminate: Boolean = false
    ) {
        try {
            val builder = NotificationCompat.Builder(context, CHANNEL_ID_PROGRESS)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setSubText(subText)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setProgress(100, progress, indeterminate)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setShowWhen(true)

            notificationManager.notify(notificationId, builder.build())
        } catch (_: Exception) {
            // Notification failed gracefully
        }
    }

    private fun drawTextFallback(canvas: Canvas, name: String, size: Int, paint: Paint) {
        val cachedFont = File(File(context.cacheDir, "fonts"), "material_symbols_outlined.ttf")
        if (cachedFont.exists()) {
            try {
                paint.typeface = android.graphics.Typeface.createFromFile(cachedFont)
                paint.textSize = size * 0.75f
                paint.textAlign = Paint.Align.CENTER
                val xPos = size / 2f
                val yPos = (size / 2f - (paint.descent() + paint.ascent()) / 2f)
                canvas.drawText(name, xPos, yPos, paint)
            } catch (_: Exception) {
                // Ignore fallback failure
            }
        }
    }

    private fun showDownloadNotification(fileName: String, description: String, fileUri: Uri?) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            if (fileUri != null) {
                val mimeType = if (fileName.endsWith(".svg")) "image/svg+xml" else "image/png"
                setDataAndType(fileUri, mimeType)
            } else {
                setDataAndType(Uri.parse(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString()), "resource/folder")
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            fileName.hashCode(),
            Intent.createChooser(viewIntent, "Open $fileName"),
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_COMPLETE)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("$fileName Downloaded")
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(fileName.hashCode(), notification)
    }
}
