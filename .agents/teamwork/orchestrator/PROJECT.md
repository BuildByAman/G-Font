# Project: Pure Unity Ads Integration for G-Font (app.gfont.andriod)

## Architecture
- **Dependency & Build Layer**:
  - `gradle/libs.versions.toml`: Declares `unityAds = "4.21.0"` and `unity-ads` library coordinate from Maven Central.
  - `app/build.gradle.kts`: Includes `libs.unity.ads`, loads `UNITY_GAME_ID = "800432785"`, debug `UNITY_ADS_TEST_MODE = true`, release `UNITY_ADS_TEST_MODE = false`.
  - `app/proguard-rules.pro`: Protects Unity Ads classes, WebView JavaScriptInterface, reflection annotations, and WorkManager classes from R8 repackaging.
  - `app/src/main/AndroidManifest.xml`: Declares `com.google.android.gms.permission.AD_ID`.
- **Core Ads Infrastructure Layer**:
  - `app.gfont.andriod.core.ads.UnityAdsConfig`: Exact production IDs: Game ID `800432785`, Banner `BP_Banner_Android`, Interstitial `BP_Interstitial_Android`, Rewarded `BP_Rewarded_Android`. Frequency capping: 45s cooldown, 3 action count.
  - `app.gfont.andriod.core.ads.UnityAdsManager`: Central thread-safe singleton managing initialization, automatic preloading, frequency capping, rewarded completion validation, and main thread dispatch.
  - `app.gfont.andriod.GFontApplication`: Early async initialization in `onCreate()` passing `BuildConfig.UNITY_GAME_ID` and `BuildConfig.UNITY_ADS_TEST_MODE`.
- **UI & Jetpack Compose Integration Layer**:
  - `app.gfont.andriod.ui.components.UnityBannerAd`: Jetpack Compose `AndroidView` wrapper for `BannerView(320, 50)` with `DisposableEffect` cleanup and animated 0.dp/50.dp collapse on empty/load.
  - `app.gfont.andriod.MainActivity`: Positions `UnityBannerAd` centered above `FloatingBottomBar`, wires interstitial ads to font selection navigation, and presents rewarded ad dialog for font downloads. Updates `PRIVACY_SECTIONS` section 6 to accurately disclose Unity Ads monetization.
  - Primary Catalog Screens: Bottom content padding adjusted to 160.dp so bottom list items ("Load more" button) are never obscured.

## Feature Inventory
| # | Feature | Description | Milestone | Source | Status |
|---|---------|-------------|-----------|--------|--------|
| 1 | Unity Ads Dependency | Add `com.unity3d.ads:unity-ads:4.21.0` to version catalog and app dependencies | M1 | Dashboard Sync | DONE |
| 2 | BuildConfig & local.properties | Configure `UNITY_GAME_ID = "800432785"`, debug testMode=true, release testMode=false | M1 | Dashboard Sync | DONE |
| 3 | ProGuard / R8 Rules | Add keep rules for Unity Ads SDK, JavaScript interfaces, reflection, and WorkManager | M1 | Dashboard Sync | DONE |
| 4 | AD_ID Permission | Merge `com.google.android.gms.permission.AD_ID` in AndroidManifest.xml | M1 | Dashboard Sync | DONE |
| 5 | UnityAdsConfig Live IDs | Configure live production IDs: `800432785`, `BP_Banner_Android`, `BP_Interstitial_Android`, `BP_Rewarded_Android` | M1 | Dashboard Sync | DONE |
| 6 | UnityAdsManager Singleton | Implement thread-safe initialization, automatic preloading, atomic state, and fail-safe callbacks | M1 | Dashboard Sync | DONE |
| 7 | Application Initialization | Initialize `UnityAdsManager` in `GFontApplication.onCreate()` | M1 | Dashboard Sync | DONE |
| 8 | UnityBannerAd Composable | Compose `AndroidView` wrapper for `BannerView` with lifecycle cleanup and 0.dp collapse | M2 | Survey E3 | DONE |
| 9 | Banner Layout in MainActivity | Position `UnityBannerAd` centered above `FloatingBottomBar` in `AppState.MAIN` | M2 | Survey E3 | DONE |
| 10 | Interstitial Ad Navigation Hook | Wire `showInterstitial` into font selection clicks in `MainActivity.kt` with frequency capping | M2 | Survey E3 | DONE |
| 11 | Rewarded Ad Download Hook | Provide Rewarded ad confirmation dialog before font download execution | M2 | Survey E3 | DONE |
| 12 | Privacy Policy Disclosure | Update `MainActivity.kt` `PRIVACY_SECTIONS[5]` from "completely ad-free" to disclose Unity Ads | M2 | User Request | DONE |
| 13 | Screen Bottom Clearance | Expand bottom content padding to 160.dp across catalog screens to prevent UI obstruction | M2 | Survey E3 | DONE |
| 14 | End-to-End Build & Compilation | Compile app cleanly with `.\gradlew assembleDebug` | M3 | User Request | DONE |

## Milestones
| # | Name | Scope | Dependencies | Status |
|---|------|-------|-------------|--------|
| 1 | Ads Engine & Build Foundation (Synced with Dashboard) | Dependencies, BuildConfig, ProGuard, `UnityAdsConfig.kt`, `UnityAdsManager.kt`, `GFontApplication.kt` | None | DONE |
| 2 | UI & Jetpack Compose Integration | `UnityBannerAd.kt`, `MainActivity.kt` (banner, interstitial, rewarded, privacy disclosure), screen padding | M1 | DONE |
| 3 | E2E Build Validation & Assembly | Clean build verification via `.\gradlew assembleDebug` | M1, M2 | DONE |

## Interface Contracts
### `app/build.gradle.kts` ↔ `BuildConfig`
- `BuildConfig.UNITY_GAME_ID: String` (`"800432785"`)
- `BuildConfig.UNITY_ADS_TEST_MODE: Boolean` (Debug: `true`, Release: `false`)

### `GFontApplication` ↔ `UnityAdsManager`
- `UnityAdsManager.initialize(context: Context, gameId: String, testMode: Boolean)`

### `MainActivity` / UI ↔ `UnityAdsManager`
- `UnityAdsManager.recordActionAndMaybeShowInterstitial(activity: Activity, onProceed: () -> Unit)` / `showInterstitial`
- `UnityAdsManager.showRewarded(activity: Activity, onRewardEarned: () -> Unit, onUnavailable: () -> Unit)`
- `UnityBannerAd(modifier: Modifier, placementId: String)`

## Code Layout
- `gradle/libs.versions.toml`: Version catalog
- `app/build.gradle.kts`: Module build script
- `app/proguard-rules.pro`: ProGuard / R8 rules
- `app/src/main/AndroidManifest.xml`: Manifest with AD_ID permission
- `app/src/main/java/app/gfont/andriod/GFontApplication.kt`: Application class
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`: Ad constants (Live IDs)
- `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`: Ad manager singleton
- `app/src/main/java/app/gfont/andriod/ui/components/UnityBannerAd.kt`: Banner Composable
- `app/src/main/java/app/gfont/andriod/MainActivity.kt`: Main UI orchestration & Privacy policy disclosure
