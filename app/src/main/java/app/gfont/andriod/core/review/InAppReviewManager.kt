package app.gfont.andriod.core.review

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class InAppReviewManager(private val context: Context) {

    companion object {
        private const val PREF_KEY_LAST_REVIEW = "last_review_timestamp"
        private const val PREF_KEY_SESSION_COUNT = "session_count"
        private const val PREF_KEY_ACTION_COUNT = "user_action_count"
        private const val REVIEW_COOLDOWN_MS = 14L * 24 * 60 * 60 * 1000L // 14 days
        private const val TARGET_ACTIONS = 3
    }

    private val prefs = context.getSharedPreferences("gfont_review_prefs", Context.MODE_PRIVATE)

    fun incrementSession() {
        val count = prefs.getInt(PREF_KEY_SESSION_COUNT, 0)
        prefs.edit().putInt(PREF_KEY_SESSION_COUNT, count + 1).apply()
    }

    fun incrementAction() {
        val count = prefs.getInt(PREF_KEY_ACTION_COUNT, 0)
        prefs.edit().putInt(PREF_KEY_ACTION_COUNT, count + 1).apply()
    }

    fun incrementFontsViewed() {
        incrementAction()
    }

    fun shouldShowReview(): Boolean {
        val lastReview = prefs.getLong(PREF_KEY_LAST_REVIEW, 0L)
        val cooldownPassed = System.currentTimeMillis() - lastReview > REVIEW_COOLDOWN_MS
        val actions = prefs.getInt(PREF_KEY_ACTION_COUNT, 0)
        return cooldownPassed && (actions >= TARGET_ACTIONS)
    }

    suspend fun requestReview(activity: Activity): Boolean = suspendCancellableCoroutine { cont ->
        if (!shouldShowReview()) {
            cont.resume(false)
            return@suspendCancellableCoroutine
        }

        try {
            val manager = ReviewManagerFactory.create(context)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result
                    val flow = manager.launchReviewFlow(activity, reviewInfo)
                    flow.addOnCompleteListener {
                        prefs.edit().putLong(PREF_KEY_LAST_REVIEW, System.currentTimeMillis()).apply()
                        cont.resume(true)
                    }
                } else {
                    Log.w("InAppReview", "Review request failed: ${task.exception?.message}")
                    cont.resume(false)
                }
            }
        } catch (e: Exception) {
            Log.e("InAppReview", "Review flow error", e)
            cont.resume(false)
        }
    }
}
