# Original User Request

## Initial Request — 2026-11-10T16:32:46Z

Proceed with executing the approved Pure Unity Ads integration for the G-Font Android application (app.gfont.andriod):
1. Add Unity Ads SDK (`com.unity3d.ads:unity-ads:4.12.5`) to `gradle/libs.versions.toml` and `app/build.gradle.kts`.
2. Configure `local.properties` handling for `UNITY_GAME_ID` and `UNITY_ADS_TEST_MODE` in `app/build.gradle.kts`.
3. Add required ProGuard/R8 rules in `app/proguard-rules.pro`.
4. Create `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt` and `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt` supporting Banner, Interstitial, and Rewarded ads with frequency capping and automatic preloading.
5. Create `app/src/main/java/app/gfont/andriod/ui/components/UnityBannerAd.kt` (Jetpack Compose AndroidView wrapper with lifecycle cleanup).
6. Initialize `UnityAdsManager` in `GFontApplication.kt`.
7. Integrate Banner, Interstitial, and Rewarded ad triggers into `MainActivity.kt` and `FontDetailScreen.kt`.
8. Verify everything compiles cleanly with `.\gradlew assembleDebug`.


## Follow-up — 2026-11-10T16:54:39Z

URGENT USER UPDATE — Exact Unity Ads Dashboard IDs & Progress Sync:

The user just uploaded their live Unity Ads Dashboard configuration for "G-Font - Kit for Google Fonts". Please update PROJECT.md and instruct Worker M1/M2 immediately to use these EXACT production IDs (do NOT use placeholders like 5732145 or Banner_Android):
- **Unity Game ID**: `800432785`
- **Banner Placement ID**: `BP_Banner_Android`
- **Interstitial Placement ID**: `BP_Interstitial_Android`
- **Rewarded Placement ID**: `BP_Rewarded_Android`

Also note: Because the system reported two 429 quota stoppages earlier before Teamwork resumed, the parent agent already applied these exact real IDs to:
- `gradle/libs.versions.toml` (`unityAds = "4.21.0"`, `unity-ads`)
- `app/build.gradle.kts` (`UNITY_GAME_ID = "800432785"`, debug `UNITY_ADS_TEST_MODE = true`, release `UNITY_ADS_TEST_MODE = false`, `implementation(libs.unity.ads)`)
- `app/proguard-rules.pro` (Unity Ads + WorkManager keep rules)
- `app/src/main/AndroidManifest.xml` (`com.google.android.gms.permission.AD_ID`)
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt` (`BP_Banner_Android`, `BP_Interstitial_Android`, `BP_Rewarded_Android`)
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`

IMPORTANT for Worker M1 & M2:
1. Inspect the existing `UnityAdsConfig.kt`, `UnityAdsManager.kt`, `app/build.gradle.kts`, and `libs.versions.toml` before making edits so you DO NOT overwrite `800432785` or `BP_Banner_Android` / `BP_Interstitial_Android` / `BP_Rewarded_Android` with placeholders.
2. In `MainActivity.kt`, please also update `PRIVACY_SECTIONS` section 6 (which currently claims "G-Font is completely ad-free") to accurately disclose Unity Ads.
3. Complete `GFontApplication.kt`, `UnityBannerAd.kt`, `RewardedDownloadDialog.kt` (or download confirmation dialog), `MainActivity.kt` integration (plus `MaterialSymbolsScreen.kt` / `NotoUniverseScreen.kt` if needed), and verify with `.\gradlew assembleDebug`.


## Follow-up — 2026-11-10T16:54:55Z

URGENT USER UPDATE — Exact Unity Ads Dashboard IDs & Progress Sync:

The user just uploaded their live Unity Ads Dashboard configuration for "G-Font - Kit for Google Fonts". Please update PROJECT.md and instruct Worker M1/M2 immediately to use these EXACT production IDs (do NOT use placeholders like 5732145 or Banner_Android):
- **Unity Game ID**: `800432785`
- **Banner Placement ID**: `BP_Banner_Android`
- **Interstitial Placement ID**: `BP_Interstitial_Android`
- **Rewarded Placement ID**: `BP_Rewarded_Android`

Also note: Because the system reported two 429 quota stoppages earlier before Teamwork resumed, the parent agent already applied these exact real IDs to:
- `gradle/libs.versions.toml` (`unityAds = "4.21.0"`, `unity-ads`)
- `app/build.gradle.kts` (`UNITY_GAME_ID = "800432785"`, debug `UNITY_ADS_TEST_MODE = true`, release `UNITY_ADS_TEST_MODE = false`, `implementation(libs.unity.ads)`)
- `app/proguard-rules.pro` (Unity Ads + WorkManager keep rules)
- `app/src/main/AndroidManifest.xml` (`com.google.android.gms.permission.AD_ID`)
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt` (`BP_Banner_Android`, `BP_Interstitial_Android`, `BP_Rewarded_Android`)
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`

IMPORTANT for Worker M1 & M2:
1. Inspect the existing `UnityAdsConfig.kt`, `UnityAdsManager.kt`, `app/build.gradle.kts`, and `libs.versions.toml` before making edits so you DO NOT overwrite `800432785` or `BP_Banner_Android` / `BP_Interstitial_Android` / `BP_Rewarded_Android` with placeholders.
2. In `MainActivity.kt`, please also update `PRIVACY_SECTIONS` section 6 (which currently claims "G-Font is completely ad-free") to accurately disclose Unity Ads.
3. Complete `GFontApplication.kt`, `UnityBannerAd.kt`, `RewardedDownloadDialog.kt` (or download confirmation dialog), `MainActivity.kt` integration (plus `MaterialSymbolsScreen.kt` / `NotoUniverseScreen.kt` if needed), and verify with `.\gradlew assembleDebug`.
