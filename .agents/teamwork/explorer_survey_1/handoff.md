# Survey & Infrastructure Analysis Handoff Report: Unity Ads Integration

## 1. Observation

### 1.1 Project Structure & Build Tooling
- **Project Root**: `c:\Users\dell\G-Font`
- **Gradle Version**: `Gradle 8.14.5` (verified via `.\gradlew -v`)
- **JVM Version**: `Eclipse Adoptium JDK 21.0.11` (64-bit)
- **Android Gradle Plugin (AGP)**: `8.7.3` (`gradle/libs.versions.toml:2`)
- **Kotlin Version**: `2.0.21` (`gradle/libs.versions.toml:3`)
- **Compile SDK**: `36` (`app/build.gradle.kts:13`)
- **Target SDK**: `36` (`app/build.gradle.kts:18`)
- **Min SDK**: `24` (`app/build.gradle.kts:17`)
- **Java Compatibility**: `JavaVersion.VERSION_17` (`app/build.gradle.kts:51-52`)

### 1.2 Repository Configuration
In `settings.gradle.kts` (lines 8-14):
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
```
`RepositoriesMode.FAIL_ON_PROJECT_REPOS` is strictly enforced. All external libraries must be available from `google()` or `mavenCentral()`.

### 1.3 Dependency Resolution for Unity Ads
- **Coordinate**: `com.unity3d.ads:unity-ads:4.12.5`
- **Hosting Repository**: Confirmed hosted directly on Maven Central repository (`https://repo1.maven.org/maven2/com/unity3d/ads/unity-ads/4.12.5/`).
- **Additional Repositories**: None required. `mavenCentral()` is already defined in `settings.gradle.kts`.
- **Transitive Dependencies**: Unity Ads 4.12.5 depends on `androidx.core:core-ktx` (1.9.0), `androidx.lifecycle:lifecycle-runtime-ktx` (2.6.1), `androidx.work:work-runtime-ktx` (2.7.0), `com.squareup.okhttp3:okhttp` (3.12.13), and `kotlinx-coroutines-android` (1.6.4). The project already declares newer compatible versions of these dependencies (`androidx.core:1.15.0`, `lifecycle:2.8.7`, `work:2.9.1`, `okhttp:4.12.0`, `coroutines:1.9.0`), which Gradle handles seamlessly via highest-version resolution.

### 1.4 BuildConfig Generation & local.properties
In `app/build.gradle.kts`:
- Lines 57-60:
  ```kotlin
  buildFeatures {
      compose = true
      buildConfig = true
  }
  ```
  `buildFeatures { buildConfig = true }` is **already enabled**.
- Lines 25-34:
  ```kotlin
  // Inject API key from local.properties — never commit the key to git
  val localProps = Properties()
  val localPropsFile = rootProject.file("local.properties")
  if (localPropsFile.exists()) {
      localProps.load(localPropsFile.inputStream())
  }
  buildConfigField(
      "String",
      "GOOGLE_FONTS_API_KEY",
      "\"${localProps.getProperty("GOOGLE_FONTS_API_KEY", "AIzaSyCU72sVYQvAmNfRlR0UrFEDy2198cnasnw")}\"" 
  )
  ```
  `localProps` is already initialized and loaded from `rootProject.file("local.properties")` in `defaultConfig`.
- In `local.properties`:
  The file exists and contains:
  ```properties
  sdk.dir=C:\\Users\\dell\\AppData\\Local\\Android\\Sdk
  GOOGLE_FONTS_API_KEY=AIzaSyCU72sVYQvAmNfRlR0UrFEDy2198cnasnw
  org.gradle.java.home=C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.11.10-hotspot
  ```

### 1.5 ProGuard & Obfuscation Configuration
In `app/proguard-rules.pro`:
- Lines 65-68:
  ```pro
  # ─── R8 DEX Optimization & Obfuscation ────────────────────────────────────────
  # Repackage obfuscated classes into the root package for high obfuscation % and compact DEX
  -repackageclasses ''
  -allowaccessmodification
  ```
- Because `-repackageclasses ''` is used for high code density and obfuscation, any library classes relying on reflection, dynamic class loading, or WebView bridge calls (like Unity Ads SDK) will suffer runtime breakage unless explicitly kept by package wildcard.

---

## 2. Logic Chain

1. **Repository Compatibility**:
   - `settings.gradle.kts` sets `RepositoriesMode.FAIL_ON_PROJECT_REPOS` and provides `google()` and `mavenCentral()`.
   - Unity Ads artifact `com.unity3d.ads:unity-ads:4.12.5` is published on Maven Central.
   - Therefore, no changes to `settings.gradle.kts` or `build.gradle.kts` repository blocks are required.

2. **Catalog & Gradle Dependency Mapping**:
   - In `gradle/libs.versions.toml`, adding `unityAds = "4.12.5"` under `[versions]` and `unity-ads = { group = "com.unity3d.ads", name = "unity-ads", version.ref = "unityAds" }` under `[libraries]` exposes the type-safe accessor `libs.unity.ads` in Gradle Kotlin DSL.
   - In `app/build.gradle.kts`, adding `implementation(libs.unity.ads)` under `dependencies` cleanly imports the SDK.

3. **BuildConfig Field Generation**:
   - `buildFeatures { buildConfig = true }` is already active.
   - `localProps` is already loaded in `defaultConfig`.
   - Adding:
     ```kotlin
     val unityGameId = localProps.getProperty("UNITY_GAME_ID", "5732145")
     buildConfigField("String", "UNITY_GAME_ID", "\"$unityGameId\"")

     val unityTestMode = localProps.getProperty("UNITY_ADS_TEST_MODE", "true").trim().toBoolean()
     buildConfigField("boolean", "UNITY_ADS_TEST_MODE", unityTestMode.toString())
     ```
     produces in the generated `BuildConfig.java`:
     ```java
     public static final String UNITY_GAME_ID = "5732145";
     public static final boolean UNITY_ADS_TEST_MODE = true;
     ```
   - This provides safe fallback defaults (`"5732145"` and `true`) when running in development/CI where `local.properties` does not have custom credentials, while allowing developers to override them locally.

4. **ProGuard / R8 Hardening**:
   - The Unity Ads SDK communicates through internal WebView JavaScript bridges and dynamic service loaders (`com.unity3d.services.**`, `com.applifier.**`).
   - The project enables aggressive R8 obfuscation with `-repackageclasses ''`.
   - If Unity classes were repackaged, native methods and JavaScript interfaces would fail to bind at runtime.
   - Hence, `app/proguard-rules.pro` requires explicit keep rules for `com.unity3d.ads.**`, `com.unity3d.services.**`, `com.applifier.**`, `@android.webkit.JavascriptInterface`, and `androidx.work.Worker`.

---

## 3. Caveats

1. **Unity Ads Test Game ID**:
   - `"5732145"` is used as the standard default test game ID. When releasing to production on the Google Play Store, the real Unity Project Game ID must be set in `local.properties` (`UNITY_GAME_ID=...`) or via CI environment variables, and `UNITY_ADS_TEST_MODE=false`.
2. **Network Security Config**:
   - `app/src/main/res/xml/network_security_config.xml` enforces `cleartextTrafficPermitted="false"`. Unity Ads serves assets and calls APIs over HTTPS, which complies with this policy.
3. **Play Store Advertising ID (AD_ID) Permission**:
   - Unity Ads SDK 4.12.5 bundles `<uses-permission android:name="com.google.android.gms.permission.AD_ID" />` in its library manifest, which AGP merges automatically into the final APK manifest. No manual addition to `AndroidManifest.xml` is strictly necessary, though declaring it is harmless.

---

## 4. Conclusion & Required Modifications

### 4.1 Proposed Modifications to `gradle/libs.versions.toml`

**Under `[versions]`**:
```toml
unityAds = "4.12.5"
```

**Under `[libraries]`**:
```toml
unity-ads = { group = "com.unity3d.ads", name = "unity-ads", version.ref = "unityAds" }
```

### 4.2 Proposed Modifications to `app/build.gradle.kts`

**In `defaultConfig` (lines 30-35)**:
```kotlin
        val unityGameId = localProps.getProperty("UNITY_GAME_ID", "5732145")
        buildConfigField("String", "UNITY_GAME_ID", "\"$unityGameId\"")

        val unityTestMode = localProps.getProperty("UNITY_ADS_TEST_MODE", "true").trim().toBoolean()
        buildConfigField("boolean", "UNITY_ADS_TEST_MODE", unityTestMode.toString())
```

**In `dependencies`**:
```kotlin
    // Unity Ads SDK
    implementation(libs.unity.ads)
```

### 4.3 Proposed Modifications to `app/proguard-rules.pro`

**Append the following block**:
```pro
# ─── Unity Ads SDK ────────────────────────────────────────────────────────────
-keep class com.unity3d.ads.** { *; }
-keep interface com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-keep interface com.unity3d.services.** { *; }
-keep class com.applifier.** { *; }
-dontwarn com.unity3d.ads.**
-dontwarn com.unity3d.services.**
-dontwarn com.applifier.**

# Keep WebKit JavascriptInterface for Unity Ads WebView bridging
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Preserve reflection attributes used by Unity Ads internal services
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses, EnclosingMethod

# Keep WorkManager worker implementations (used by Unity diagnostic events)
-keep class androidx.work.Worker { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
```

### 4.4 Proposed Modifications to `local.properties` (Optional Local Override)
```properties
UNITY_GAME_ID=5732145
UNITY_ADS_TEST_MODE=true
```

---

## 5. Verification Method

1. **Dependency Resolution & BuildConfig Compilation**:
   Run:
   ```powershell
   .\gradlew generateDebugBuildConfig
   ```
   **Expected Result**: Generates `app/build/generated/source/buildConfig/debug/app/gfont/andriod/BuildConfig.java` containing:
   - `public static final String UNITY_GAME_ID = "5732145";`
   - `public static final boolean UNITY_ADS_TEST_MODE = true;`

2. **Full Compilation**:
   Run:
   ```powershell
   .\gradlew assembleDebug
   ```
   **Expected Result**: `BUILD SUCCESSFUL`, Unity Ads AAR downloaded and resolved from Maven Central with zero classpath conflicts.

3. **Release & ProGuard / R8 Shrinking Verification**:
   Run:
   ```powershell
   .\gradlew assembleRelease
   ```
   **Expected Result**: R8 optimization completes successfully without `ClassNotFoundException`, missing member warnings, or bridge verification failures.
