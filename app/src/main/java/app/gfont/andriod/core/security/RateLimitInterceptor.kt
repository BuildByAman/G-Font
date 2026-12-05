package app.gfont.andriod.core.security

import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.ConcurrentLinkedQueue
import android.util.Log

/**
 * Enforces a sliding-window rate limit of [maxCallsPerWindow] calls per [windowMs] milliseconds.
 * On HTTP 429/503 it reads Retry-After and sleeps accordingly.
 */
class RateLimitInterceptor(
    private val maxCallsPerWindow: Int = 10,
    private val windowMs: Long = 10_000L
) : Interceptor {

    private val callTimestamps = ConcurrentLinkedQueue<Long>()
    private val retryAfterMs = AtomicLong(0L)

    override fun intercept(chain: Interceptor.Chain): Response {
        // Honour server-requested back-off
        val waitUntil = retryAfterMs.get()
        if (waitUntil > System.currentTimeMillis()) {
            Thread.sleep(waitUntil - System.currentTimeMillis())
        }

        enforceLocalRateLimit()

        val response = chain.proceed(chain.request())

        when (response.code) {
            429, 503 -> {
                val retryAfter = response.header("Retry-After")?.toLongOrNull() ?: 60L
                Log.w("RateLimit", "Server rate-limited. Waiting ${retryAfter}s")
                retryAfterMs.set(System.currentTimeMillis() + retryAfter * 1_000L)
            }
        }
        return response
    }

    @Synchronized
    private fun enforceLocalRateLimit() {
        val now = System.currentTimeMillis()
        // Remove timestamps outside current window
        while (true) {
            val oldest = callTimestamps.peek() ?: break
            if (now - oldest > windowMs) {
                callTimestamps.poll()
            } else {
                break
            }
        }
        if (callTimestamps.size >= maxCallsPerWindow) {
            val oldestCall: Long = callTimestamps.peek() ?: now
            val sleepMs = windowMs - (now - oldestCall) + 50
            if (sleepMs > 0) Thread.sleep(sleepMs)
        }
        callTimestamps.add(System.currentTimeMillis())
    }
}
