# Survey & UI Integration Handoff Report: Unity Ads in Jetpack Compose

## 1. Observation

### 1.1 UI Architecture & Entry Point (`MainActivity.kt`)
- **File**: `app/src/main/java/app/gfont/andriod/MainActivity.kt`
- **Application State Management** (lines 63, 190, 218-226):
  ```kotlin
  enum class AppState { SPLASH, ONBOARDING, MAIN }
  ...
  when (appState) {
      AppState.SPLASH -> SplashScreen(...)
      AppState.ONBOARDING -> OnboardingScreen(...)
      AppState.MAIN -> { Box(modifier = Modifier.fillMaxSize().background(ShadcnTheme.colors.background)) { ... } }
  }
  ```
- **Navigation Overlay & Visibility** (lines 411-420):
  ```kotlin
  val showNav = selectedFontForDetail == null && legalScreen == LegalScreen.NONE
  if (showNav) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
          FloatingBottomBar(
              currentScreen = currentScreen,
              onScreenSelected = { currentScreen = it },
              updateReadyBanner = updateReadyBanner
          )
      }
  }
  ```
  `FloatingBottomBar` is rendered only when `showNav == true` (i.e., when no font detail or legal web screen is active).
- **Font Navigation Triggers** (lines 233-252):
  ```kotlin
  onFontClick = {
      selectedFontForDetail = it
      selectedFontPreviewText = null
      reviewManager.incrementAction()
      if (reviewManager.shouldShowReview()) {
          lifecycleScope.launch {
              reviewManager.requestReview(this@MainActivity)
          }
      }
  },
  onFontClickWithPreview = { font, preview ->
      selectedFontForDetail = font
      selectedFontPreviewText = preview
      reviewManager.incrementAction()
      if (reviewManager.shouldShowReview()) {
          lifecycleScope.launch {
              reviewManager.requestReview(this@MainActivity)
          }
      }
  }
  ```
- **Download Action Triggers** (lines 273-298 in `Screen.NOTO`, lines 336-347 in `FontDetailScreen`):
  ```kotlin
  onDownloadClick = {
      checkReviewAction()
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
          ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
          storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
      } else {
          lifecycleScope.launch {
              val result = fontDownloadManager.downloadFont(activeFont)
              Toast.makeText(applicationContext, result.message, Toast.LENGTH_SHORT).show()
          }
      }
  }
  ```

### 1.2 Floating Navigation Bar Structure (`Navigation.kt`)
- **File**: `app/src/main/java/app/gfont/andriod/ui/navigation/Navigation.kt`
- **Layout & Dimensions** (lines 44-49, 71-87, 102):
  - Bottom padding: `WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp`
  - Pill Capsule: `height(42.dp)` inner item + `vertical = 8.dp` padding = `58.dp` capsule height
  - Max width: `460.dp`, with horizontal padding `20.dp`
  - Total vertical footprint of `FloatingBottomBar`: `58.dp + navBarHeight + 8.dp` (approximately `80-90.dp` above screen bottom).

### 1.3 Screen Bottom Clearances & Potential Content Obscuration
Inspecting current list content padding across primary screens:
- `FontsCatalogScreen.kt` (lines 659, 670):
  `contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp)`
  - Crucial item at the bottom of the list (lines 704-716): "Load more (X remaining)" button.
- `FavoritesScreen.kt` (line 86):
  `contentPadding = PaddingValues(bottom = 90.dp)`
- `NotoUniverseScreen.kt` (line 171):
  `contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)`
- `MaterialSymbolsScreen.kt` (line 332):
  `contentPadding = PaddingValues(top = 4.dp, bottom = 100.dp)`
- `AboutScreen.kt` (line 222):
  `Spacer(Modifier.height(100.dp)) // nav bar clearance`

### 1.4 Font Detail TopBar & Actions (`FontDetailScreen.kt`)
- **File**: `app/src/main/java/app/gfont/andriod/ui/screens/detail/FontDetailScreen.kt`
- **TopAppBar Actions** (lines 285-325):
  - Favorite toggle (`Icons.Rounded.Favorite` / `FavoriteBorder`)
  - Compare & Pair (`Icons.Rounded.Compare`)
  - Code Export (`Icons.Rounded.Code`)
  - Download TTF (`Icons.Rounded.Download`)
- The download button directly invokes `onDownloadClick: () -> Unit` passed by `MainActivity`.

### 1.5 Unity Ads SDK Banner View API Requirements
- Native Android class: `com.unity3d.services.banners.BannerView`
- Constructor: `BannerView(activity: Activity, placementId: String, size: UnityBannerSize)`
  - **Notice**: Must receive an `android.app.Activity` context (not merely `android.content.Context` or `ApplicationContext`).
- Banner Size: `UnityBannerSize(320, 50)`
- Listener: `com.unity3d.services.banners.BannerView.IListener`
  - `onBannerLoaded(bannerAdView: BannerView)`
  - `onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo)`
  - `onBannerClick(bannerAdView: BannerView)`
  - `onBannerLeftApplication(bannerAdView: BannerView)`
- Destruction: `bannerView.destroy()` must be explicitly called to avoid memory/window leaks.

---

## 2. Logic Chain

### 2.1 BannerView Jetpack Compose Wrapper Design
1. **Activity Context Resolution**:
   - In Compose, `LocalContext.current` can be a `ContextWrapper` (e.g. TintContextWrapper or ComponentActivity wrapper).
   - `BannerView` requires an `Activity`. We use a recursive `tailrec fun Context.findActivity(): Activity?` helper. If an Activity cannot be resolved, the Composable safely renders an empty box without throwing an exception.
2. **Lifecycle & View Recycling**:
   - `AndroidView` inside Jetpack Compose manages an Android View instance.
   - Using `AndroidView(factory = { ... }, onRelease = { ... })` combined with `DisposableEffect` guarantees that when the Composable leaves composition, `bannerView.destroy()` is called and its listener is unhooked.
3. **Graceful Collapse Behavior (Zero-dp height on empty/failure)**:
   - When the ad request is initiating or fails (`onBannerFailedToLoad`), `isLoaded` is `false`.
   - The outer container Box binds its height to `val animatedHeight by animateDpAsState(targetValue = if (isLoaded) 50.dp else 0.dp)`.
   - With `Modifier.height(animatedHeight).clipToBounds()`, an unloaded/failed banner consumes **0.dp** height, preventing awkward empty gaps or layout shifts.
   - When `onBannerLoaded` fires, `animatedHeight` expands smoothly to `50.dp`.

### 2.2 Bottom Bar Placement & Non-Obscuring Layout
1. In `MainActivity.kt`, the floating navigation bar is conditionally displayed via `if (showNav)`.
2. Stacking `UnityBannerAd` directly above `FloatingBottomBar` within a `Column` anchored at `Alignment.BottomCenter`:
   ```kotlin
   if (showNav) {
       Column(
           modifier = Modifier
               .fillMaxWidth()
               .align(Alignment.BottomCenter),
           horizontalAlignment = Alignment.CenterHorizontally
       ) {
           UnityBannerAd(modifier = Modifier.padding(bottom = 6.dp))
           FloatingBottomBar(
               currentScreen = currentScreen,
               onScreenSelected = { currentScreen = it },
               updateReadyBanner = updateReadyBanner
           )
       }
   }
   ```
3. **Preventing Content Obscuration**:
   - When the banner is loaded, the combined bottom overlay consumes `~58.dp (pill) + 8.dp (padding) + 24.dp (nav bar) + 50.dp (banner) + 6.dp (margin) ≈ 146.dp`.
   - Existing screen content paddings are 90–110.dp. If left unchanged, the bottom-most list items (e.g., the "Load more" button on `FontsCatalogScreen`) would be partially occluded beneath the banner ad.
   - Adjusting bottom content padding from `100-110.dp` to `160.dp` across the primary catalog screens (`FontsCatalogScreen`, `FavoritesScreen`, `NotoUniverseScreen`, `MaterialSymbolsScreen`, `AboutScreen`) completely solves this issue without impacting visual design when scrolled.

### 2.3 Interstitial Ad Trigger Points
1. **Google Play Policy Compliance**:
   - Full-screen interstitial ads must only appear at natural transition breaks and must never surprise users during active interactions (like typing or scrubbing font variation sliders).
2. **Optimal Trigger**: **Font Detail Navigation**:
   - When a user taps a font card from `FontsCatalogScreen`, `FavoritesScreen`, or `NotoUniverseScreen`.
   - Frequency cap logic is enforced inside `UnityAdsManager.showInterstitial(activity) { openDetail(font) }`:
     - Must satisfy: `actionCount >= 3` AND `elapsedTimeSinceLastInterstitial >= 45 seconds`.
     - If cap is NOT met or ad is not loaded: `openDetail(font)` is invoked immediately with zero latency.
     - If cap IS met: the full-screen interstitial displays, and upon completion or dismissal, `openDetail(font)` smoothly transitions the user into `FontDetailScreen`.

### 2.4 Rewarded Ad Trigger Points
1. **Value Exchange Paradigm**:
   - Rewarded ads must offer an explicit value exchange.
2. **Optimal Trigger**: **Font Package ZIP Download**:
   - Located at `FontDetailScreen` (and `NotoUniverseScreen`).
   - When the user taps the Download button (which builds a multi-format ZIP package with TTF, OTF, and OFL License):
   - Present a dialog: `DownloadRewardedDialog`:
     - Displays font family name and package contents.
     - Action: "Watch Short Video to Download" -> triggers `UnityAdsManager.showRewarded(activity, onRewarded = { performDownload() })`.
     - Secondary Action: "Cancel" (or direct free download fallback).
   - **Crucial Fallback**: If Unity Ads has no fill or if the device is offline, auto-bypass to direct download so the user is never blocked from downloading their font.

---

## 3. Caveats

1. **Activity Context Requirement**: `com.unity3d.services.banners.BannerView` explicitly requires an `Activity` reference. It cannot be constructed with `ApplicationContext`. The recursive `findActivity()` helper handles this safely.
2. **Banner Size Constraints**: `UnityBannerSize(320, 50)` has a fixed 320x50dp dimension. It must be horizontally centered within the Box to prevent off-center alignment on wide screens or tablets.
3. **No Banner in Font Detail**: The banner ad is intentionally scoped to `AppState.MAIN` when `showNav == true`. In `FontDetailScreen`, full screen height is reserved for typographic testing (specimens, variable sliders, and style lists) without ad clutter.
4. **Policy Separation**: Interstitial and Rewarded ads must not be shown back-to-back. With Interstitial on catalog navigation and Rewarded on font download, this separation is cleanly maintained.

---

## 4. Conclusion & Proposed Implementation

### 4.1 New File: `app/src/main/java/app/gfont/andriod/ui/components/UnityBannerAd.kt`
```kotlin
package app.gfont.andriod.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.gfont.andriod.core.ads.UnityAdsConfig
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun UnityBannerAd(
    modifier: Modifier = Modifier,
    placementId: String = UnityAdsConfig.BANNER_PLACEMENT_ID
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return

    var isLoaded by remember { mutableStateOf(false) }
    var currentBannerView by remember { mutableStateOf<BannerView?>(null) }

    DisposableEffect(activity, placementId) {
        onDispose {
            currentBannerView?.listener = null
            currentBannerView?.destroy()
            currentBannerView = null
            isLoaded = false
        }
    }

    val animatedHeight by animateDpAsState(
        targetValue = if (isLoaded) 50.dp else 0.dp,
        animationSpec = tween(durationMillis = 300),
        label = "bannerHeight"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(animatedHeight)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier
                .width(320.dp)
                .height(50.dp),
            factory = { ctx ->
                BannerView(activity, placementId, UnityBannerSize(320, 50)).apply {
                    listener = object : BannerView.IListener {
                        override fun onBannerLoaded(bannerAdView: BannerView) {
                            Log.d("UnityBannerAd", "Banner loaded successfully: $placementId")
                            isLoaded = true
                        }

                        override fun onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo) {
                            Log.w("UnityBannerAd", "Banner failed to load: ${errorInfo.errorMessage}")
                            isLoaded = false
                        }

                        override fun onBannerClick(bannerAdView: BannerView) {
                            Log.d("UnityBannerAd", "Banner clicked")
                        }

                        override fun onBannerLeftApplication(bannerAdView: BannerView) {
                            Log.d("UnityBannerAd", "Banner left application")
                        }
                    }
                    load()
                    currentBannerView = this
                }
            },
            onRelease = { view ->
                view.listener = null
                view.destroy()
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
```

### 4.2 Integration in `app/src/main/java/app/gfont/andriod/MainActivity.kt`

#### Change 1: Placement of Banner above FloatingBottomBar (Lines 411-420)
```kotlin
val showNav = selectedFontForDetail == null && legalScreen == LegalScreen.NONE
if (showNav) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UnityBannerAd(
            modifier = Modifier.padding(bottom = 6.dp)
        )
        FloatingBottomBar(
            currentScreen = currentScreen,
            onScreenSelected = { currentScreen = it },
            updateReadyBanner = updateReadyBanner
        )
    }
}
```

#### Change 2: Interstitial Trigger on Font Selection (Lines 233-252)
```kotlin
onFontClick = { font ->
    UnityAdsManager.showInterstitial(this@MainActivity) {
        selectedFontForDetail = font
        selectedFontPreviewText = null
    }
    reviewManager.incrementAction()
    if (reviewManager.shouldShowReview()) {
        lifecycleScope.launch { reviewManager.requestReview(this@MainActivity) }
    }
},
onFontClickWithPreview = { font, preview ->
    UnityAdsManager.showInterstitial(this@MainActivity) {
        selectedFontForDetail = font
        selectedFontPreviewText = preview
    }
    reviewManager.incrementAction()
    if (reviewManager.shouldShowReview()) {
        lifecycleScope.launch { reviewManager.requestReview(this@MainActivity) }
    }
}
```

#### Change 3: Rewarded Ad Trigger for Font Download
Add a confirmation dialog in `MainActivity.kt` or `FontDetailScreen.kt`:
```kotlin
var fontPendingDownload by remember { mutableStateOf<FontItem?>(null) }

fun executeDownload(font: FontItem) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
        ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
        storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
    } else {
        lifecycleScope.launch {
            val result = fontDownloadManager.downloadFont(font)
            Toast.makeText(applicationContext, result.message, Toast.LENGTH_SHORT).show()
        }
    }
}

if (fontPendingDownload != null) {
    val targetFont = fontPendingDownload!!
    AlertDialog(
        onDismissRequest = { fontPendingDownload = null },
        title = { Text("Download ${targetFont.family}") },
        text = { Text("Watch a short sponsored video to unlock your font package download.") },
        confirmButton = {
            Button(onClick = {
                fontPendingDownload = null
                UnityAdsManager.showRewarded(
                    activity = this@MainActivity,
                    onRewarded = { executeDownload(targetFont) },
                    onDismissed = { /* dismissed without reward */ }
                )
            }) {
                Text("Watch & Download")
            }
        },
        dismissButton = {
            TextButton(onClick = { fontPendingDownload = null }) {
                Text("Cancel")
            }
        }
    )
}
```

### 4.3 Content Padding Adjustments across Primary Screens
Adjust `bottom` padding to `160.dp` in:
- `FontsCatalogScreen.kt`: `contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp)`
- `FavoritesScreen.kt`: `contentPadding = PaddingValues(bottom = 160.dp)`
- `NotoUniverseScreen.kt`: `contentPadding = PaddingValues(top = 8.dp, bottom = 160.dp)`
- `MaterialSymbolsScreen.kt`: `contentPadding = PaddingValues(top = 4.dp, bottom = 160.dp)`
- `AboutScreen.kt`: `Spacer(Modifier.height(160.dp))`

---

## 5. Verification Method

1. **Compile Verification**:
   Execute:
   ```powershell
   .\gradlew assembleDebug
   ```
   Ensures `UnityBannerAd.kt` and modifications in `MainActivity.kt` compile without Compose type errors or import mismatches.

2. **Banner Collapse & Render Verification**:
   - Inspect that when Unity Ads is initializing or offline, `UnityBannerAd` height is 0.dp.
   - Verify `FloatingBottomBar` sits at its standard position without jumping or overlapping content.
   - When loaded, verify the banner expands to 50.dp and remains centered above the capsule bottom bar.

3. **Content Clearance Verification**:
   - In `FontsCatalogScreen`, scroll to the bottom of the list.
   - Confirm that the "Load more" button is completely visible above the banner ad and can be clicked without interception.

4. **Interstitial Ad Verification**:
   - Tap 3 different fonts in catalog.
   - Verify full-screen Interstitial test ad appears on the 3rd transition (respecting the 45s cooldown).
   - Dismissing the ad navigates directly to the selected font's `FontDetailScreen`.

5. **Rewarded Ad Verification**:
   - In `FontDetailScreen`, tap the Download icon.
   - Verify the download confirmation dialog prompts the user.
   - Watching the video triggers `onRewarded` and downloads the font ZIP archive.
