package app.gfont.andriod.core.crash

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import app.gfont.andriod.BuildConfig
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CrashHandler(
    private val context: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?
) : Thread.UncaughtExceptionHandler {

    companion object {
        private const val CRASH_FILE = "last_crash.txt"
        const val PREF_CRASHED = "app_crashed"
        const val PREF_LAST_CRASH_TIME = "last_crash_time"

        fun install(context: Context) {
            val default = Thread.getDefaultUncaughtExceptionHandler()
            if (default !is CrashHandler) {
                Thread.setDefaultUncaughtExceptionHandler(CrashHandler(context.applicationContext, default))
                Log.d("CrashHandler", "CrashHandler installed globally")
            }
        }

        fun getLastCrash(context: Context): String? {
            val file = File(context.filesDir, CRASH_FILE)
            return if (file.exists() && file.length() > 0) file.readText() else null
        }

        fun hasCrash(context: Context): Boolean {
            val file = File(context.filesDir, CRASH_FILE)
            return file.exists() && file.length() > 0
        }

        fun clearLastCrash(context: Context) {
            try {
                File(context.filesDir, CRASH_FILE).delete()
                context.getSharedPreferences("gfont_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .remove(PREF_CRASHED)
                    .apply()
                Log.d("CrashHandler", "Crash report cleared")
            } catch (e: Exception) {
                Log.e("CrashHandler", "Failed to clear crash report", e)
            }
        }
    }

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        val now = System.currentTimeMillis()
        val prefs = context.getSharedPreferences("gfont_prefs", Context.MODE_PRIVATE)
        val lastCrashTime = prefs.getLong(PREF_LAST_CRASH_TIME, 0L)
        val isCrashLoop = (now - lastCrashTime) in 1..10000L

        try {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val crashReport = buildString {
                appendLine("==========================================")
                appendLine("           G-FONT CRASH REPORT            ")
                appendLine("==========================================")
                appendLine("Timestamp:  $timestamp")
                appendLine("Version:    ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                appendLine("Device:     ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("Android:    ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Thread:     ${thread.name}")
                appendLine("Exception:  ${throwable.javaClass.name}")
                appendLine("Message:    ${throwable.message ?: "No error message"}")
                appendLine("------------------------------------------")
                appendLine("Stack Trace:")
                appendLine(sw.toString())
                appendLine("==========================================")
            }
            File(context.filesDir, CRASH_FILE).writeText(crashReport)
            prefs.edit()
                .putBoolean(PREF_CRASHED, true)
                .putLong(PREF_LAST_CRASH_TIME, now)
                .commit()
            Log.e("CrashHandler", "Crash successfully logged:\n" + crashReport)
        } catch (e: Exception) {
            Log.e("CrashHandler", "Failed to save crash log", e)
        }

        // Auto-recover if not caught in rapid crash loop
        if (!isCrashLoop) {
            try {
                val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    putExtra("recovered_from_crash", true)
                }
                if (launchIntent != null) {
                    context.startActivity(launchIntent)
                    android.os.Process.killProcess(android.os.Process.myPid())
                    System.exit(10)
                    return
                }
            } catch (e: Exception) {
                Log.e("CrashHandler", "Auto-recovery failed, falling back to default handler", e)
            }
        }

        defaultHandler?.uncaughtException(thread, throwable)
    }
}
