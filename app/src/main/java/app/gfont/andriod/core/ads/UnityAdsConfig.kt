package app.gfont.andriod.core.ads

/**
 * Central configuration constants for Unity Ads monetization.
 * Placement IDs match the Unity Gaming Services dashboard for G-Font (Game ID: 800432785).
 */
object UnityAdsConfig {
    const val BANNER_PLACEMENT_ID = "BP_Banner_Android"
    const val INTERSTITIAL_PLACEMENT_ID = "BP_Interstitial_Android"
    const val REWARDED_PLACEMENT_ID = "BP_Rewarded_Android"

    /** Minimum user actions required between interstitial ads. */
    const val MIN_ACTIONS_BETWEEN_INTERSTITIALS = 3

    /** Minimum cooldown time in milliseconds between interstitial ads (45 seconds). */
    const val INTERSTITIAL_COOLDOWN_MS = 45_000L

    /** Grace period after watching a rewarded ad before another interstitial can trigger (90 seconds). */
    const val POST_REWARD_INTERSTITIAL_GRACE_MS = 90_000L

    /** Standard banner dimensions (320x50 dp) */
    const val BANNER_WIDTH = 320
    const val BANNER_HEIGHT = 50
}

