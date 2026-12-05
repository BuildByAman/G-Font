# Enterprise Product Requirements Document (PRD)

**Product Name:** TypeCraft Enterprise (All-in-One Google Fonts, Noto & Material Symbols Engine for Android)  
**Document Version:** 2.0.0 (Enterprise Comprehensive Edition)  
**Status:** Approved for Architecture & Implementation  
**Target Platform:** Native Android (Kotlin 2.0+, Jetpack Compose, Material Design 3)  
**Infrastructure Strategy:** 100% Client-Side / Zero-Cloud Backend ($0.00/month operational cost)

---

## 1. Executive Summary & Vision

### 1.1 Product Vision
**TypeCraft Enterprise** is an all-in-one, offline-first mobile typography suite and design engine for Android. It fully replicates and natively extends **Google Fonts (`fonts.google.com`)**, bringing the entire ecosystem—**1,950+ Font Families, Worldwide Noto Language Scripts, Noto Color & Animated Emojis, and 3,000+ Material Symbols Icons**—directly onto mobile hardware.

### 1.2 Target Personas
1. **Android & Mobile App Developers:** Need instant access to typography tokens, downloadable font providers (`com.google.android.gms.fonts`), Jetpack Compose snippets, and Material Vector Drawables (`<vector>` XML).
2. **UI/UX Designers & Typographers:** Need on-device variable axis testing (`wght`, `wdth`, `slnt`, `opsz`, `GRAD`), character map inspection, and font pairing validation on real mobile screens.
3. **Content Creators & Digital Artists:** Need direct `.ttf`/`.otf` downloads, SVG icon exports, custom text card generators, and animated emoji downloads.

### 1.3 Strategic Value & Key Metrics
- **Zero Cloud Operating Cost:** $0.00/month infrastructure cost by leveraging Google's free public APIs, Google Cloud CDN (`gstatic`), and on-device Room SQLite caching.
- **Sub-Second Performance:** Cold start to interactive catalog in `< 400ms`. Instant local search in `< 16ms` via SQLite FTS5.
- **Full Offline Resilience:** Complete metadata, search indexes, saved favorites, and cached Typefaces functional with 0% network connectivity.
- **Reliability Target:** `> 99.9%` crash-free user sessions.

---

## 2. Complete A-to-Z Feature Matrix (Audited from Google Fonts)

```
┌───────────────────────────────────────────────────────────────────────────────────┐
│                      📱 TypeCraft Enterprise Android Suite                        │
├───────────────────┬───────────────────┬───────────────────┬───────────────────────┤
│ 🔤 Google Fonts   │ 🌐 Noto Universe  │ 🎨 Material Icons │ 🛠️ Dev & Export Suite │
│ • 1,950+ Families │ • 100+ Scripts    │ • 3,000+ Symbols  │ • Compose Snippets    │
│ • Variable Sliders│ • Noto Color Emoji│ • Outlined/Round  │ • Android Vector XML  │
│ • Feeling/Tags    │ • Animated Lottie │ • Fill/Weight/Opsz│ • Direct TTF/SVG Export│
│ • Glyph CharMap   │ • Ancient Scripts │ • Grade Contrast  │ • Offline Bookmarks   │
└───────────────────┴───────────────────┴───────────────────┴───────────────────────┘
```

---

## 3. Detailed Functional Module Specifications

### Module 1: Fonts Catalog & Discovery Engine (`/`)

#### 1.1 Live Interactive Top Playground
- **Global Sample Text Input:** Sticky top bar allowing custom user string input (e.g. *"Design is intelligence made visible"* or custom regional text). Real-time state propagation across all visible font cards via Compose StateFlow.
- **Preset Buttons:** 1-tap toggles for *Sentence*, *Alphabet (A-Z, a-z)*, *Numerals (0-9)*, *Paragraph*, and *Regional Pangrams* (English, Hindi, Arabic, Japanese, Spanish, etc.).
- **Font Size Controller:** Quick preset selector (e.g., 20sp, 32sp, 40sp, 64sp) + continuous smooth slider from `8sp` to `144sp`.
- **Layout Switcher:** Toggle between *Vertical List (Row View)*, *2-Column Grid View*, and *Specimen Preview Card View*.

#### 1.2 Advanced Multi-Dimensional Filtering System
- **Categories:** Multi-select chips for `Sans Serif`, `Serif`, `Display`, `Handwriting`, and `Monospace`.
- **Writing Systems & Languages:** 35+ Scripts including `Devanagari` (Hindi/Marathi/Sanskrit), `Latin`, `Latin Extended`, `Arabic`, `Cyrillic`, `Tamil`, `Bengali`, `Telugu`, `Greek`, `Hebrew`, `Chinese (Simplified & Traditional)`, `Japanese`, `Korean`, `Thai`, `Vietnamese`.
- **Feelings & Tags Matrix:**
  - *Mood:* `Business`, `Fancy`, `Calm`, `Playful`, `Cute`, `Artistic`, `Vintage`, `Loud`, `Sophisticated`, `Futuristic`, `Active`, `Stiff`, `Innovative`, `Happy`, `Childlike`, `Rugged`, `Awkward`, `Excited`.
  - *Appearance:* `Techno`, `Monospaced`, `Blobby`, `Marker`, `Art Deco`, `Art Nouveau`, `Distressed`, `Stencil`, `Geometric`.
- **Variable Properties Sliders:**
  - *Number of Styles:* Filter fonts with `1` to `18+` weights.
  - *Slant / Italic Filter:* Upright vs. Slanted fonts.
  - *Width Range:* Ultra Condensed to Ultra Expanded.
  - *Weight Range:* Thin (100) to Black (900).
- **Sorting Orders:** `Trending`, `Most Popular`, `Newest Additions`, `Alphabetical (A-Z)`.

---

### Module 2: Font Specimen, Typography Playground & Inspector

#### 2.1 Variable Axes Live Scrubber
- Full hardware-accelerated slider controls for variable font axes:
  - `wght` (Font Weight): Range `100` to `900` in step increments of `1`.
  - `wdth` (Font Width): Range `75%` to `125%`.
  - `slnt` (Slant Angle): Range `-10°` to `0°`.
  - `ital` (Italic Toggle): Binary `0.0` to `1.0`.
  - `opsz` (Optical Size): Range `6pt` to `72pt`.
  - Custom font-specific axes (e.g., `CASL` Casual, `CRSV` Cursive, `GRAD` Grade).
- **Auto-Play Loop Animation:** Interactive "Play" button that smoothly animates the variable axes in a continuous visual breathing loop.

#### 2.2 Glyph & Unicode Character Map Inspector
- Interactive virtualized grid displaying all supported Unicode codepoints.
- Unicode Block Filter: `Basic Latin`, `Latin-1 Supplement`, `Currency Symbols`, `Mathematical Operators`, `Arrows`, `Box Drawing`, `Regional Scripts`.
- **Glyph Detail Modal:** Tapping any glyph opens a zoom inspector showing:
  - High-resolution vector preview of the glyph.
  - Unicode Hexadecimal (e.g., `U+0915`), Decimal (`2325`), and HTML Entity (`&#2325;`).
  - One-tap "Copy Glyph" and "Copy Unicode" actions.

#### 2.3 Font Pairing Engine
- Curated AI/heuristic pairings (e.g., *Heading in 'Playfair Display' + Body in 'Source Sans 3'*).
- Custom Dual-Font Tester: Split-screen simulated blog article where the user can pick any Heading font and Body font to test harmony, line height, and readability.

#### 2.4 License & Foundry Information
- Full in-app reader for Open Font License (SIL OFL 1.1) and Apache 2.0.
- Foundry/Designer details, historical context, and official repository links.

---

### Module 3: Noto Global Fonts & Emoji Suite (`/noto`)

#### 3.1 Noto World Script Coverage
- Comprehensive directory of Google Noto (*"No more tofu"*) fonts covering 100+ global writing systems, including modern living scripts and historical/ancient alphabets (Hieroglyphs, Cuneiform, Brahmi, Kharosthi).
- Script comparison tool showing identical sample text across 20+ world languages.

#### 3.2 Noto Color Emoji & Typography
- Full Unicode 15.1+ Emoji Matrix.
- Support for COLRv1 / CPAL color font tables and SVG glyph rendering.
- Category filtering: *Smileys & Emotion*, *People & Body*, *Animals & Nature*, *Food & Drink*, *Travel & Places*, *Activities*, *Objects*, *Symbols*, *Flags*.

#### 3.3 Noto Animated Emojis (Lottie & Vector)
- Interactive playback gallery of Google's official animated emojis.
- Export options: Animated Lottie (`.json`), WebM video clip, and static high-resolution PNG.

---

### Module 4: Material Symbols & Icons Engine (`/icons`)

#### 4.1 Icon Taxonomy & Instant Search
- 3,000+ Material Symbols indexed across categories: *Action*, *Alert*, *Audio & Video*, *Communication*, *Content*, *Device*, *Editor*, *File*, *Hardware*, *Home*, *Maps*, *Navigation*, *Places*, *Privacy*, *Social*, *Toggle*.
- Fuzzy keyword search (e.g. searching *"cart"* returns `shopping_cart`, `add_shopping_cart`, `shopping_bag`).

#### 4.2 Material Variable Vector Sliders
- **Styles:** `Outlined`, `Rounded`, `Sharp`.
- **Variable Axes:**
  - **Fill:** Binary toggle (`0` = Outline, `1` = Solid Fill).
  - **Weight:** Slider from `100` (Hairline) to `700` (Bold) with default `400` (Regular).
  - **Grade (`GRAD`):** Slider from `-25` (Low Contrast / Fine) to `200` (High Emphasis).
  - **Optical Size (`opsz`):** Slider from `20dp` to `48dp` adjusting vector stroke density for target screen sizes.

#### 4.3 Icon Styling & Export Formats
- **Live Color Picker:** Custom hex input (`#RRGGBB`) + Material 3 dynamic color palette chips.
- **Export Matrix:**
  1. **Android Vector Drawable (`.xml`):** Production-ready `<vector>` file with `android:pathData` and theme attribute integration.
  2. **SVG Vector (`.svg`):** Clean, scalable vector graphic file.
  3. **Raster PNG (`.png`):** 1x, 2x, 3x, 4x density export.
  4. **Compose Icon Code:** Ready-to-paste `Icon(imageVector = ..., contentDescription = ...)` snippet.
  5. **Web Font Snippet:** `<span class="material-symbols-outlined">...</span>`.

---

### Module 5: Selection Drawer, Code Generator & Export Suite

#### 5.1 Selection Basket ("Get Font" Cart)
- Floating action drawer accumulating selected font families, specific weights, and icons.
- Batch action: *"Download All Selected (.zip)"* or *"Generate Combined Project Embed"*.

#### 5.2 Multi-Platform Developer Code Generator
The app dynamically generates 100% syntactically correct code snippets in 5 formats:
1. **Jetpack Compose (Modern Android):**
   ```kotlin
   val provider = GoogleFont.Provider(
       providerAuthority = "com.google.android.gms.fonts",
       providerPackage = "com.google.android.gms",
       certificates = R.array.com_google_android_gms_fonts_certs
   )
   val fontFamily = FontFamily(
       Font(googleFont = GoogleFont("Outfit"), fontProvider = provider, weight = FontWeight.SemiBold)
   )
   ```
2. **Android XML Resource (`res/font/` & Downloadable Fonts):**
   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <font-family xmlns:app="http://schemas.android.com/apk/res-auto"
       app:fontProviderAuthority="com.google.android.gms.fonts"
       app:fontProviderPackage="com.google.android.gms"
       app:fontProviderQuery="name=Outfit&amp;weight=600"
       app:fontProviderCerts="@array/com_google_android_gms_fonts_certs" />
   ```
3. **Flutter (`google_fonts` package):**
   ```dart
   Text('Hello', style: GoogleFonts.outfit(fontWeight: FontWeight.w600));
   ```
4. **Web Embed (`<link>` & CSS `@import`):**
   ```html
   <link rel="preconnect" href="https://fonts.googleapis.com">
   <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@600&display=swap" rel="stylesheet">
   ```
5. **iOS Swift (`UIFont` / `SwiftUI`):**
   ```swift
   Text("Hello").font(.custom("Outfit-SemiBold", size: 24))
   ```

#### 5.3 Local Storage & MediaStore File Exporter
- Direct background download of `.ttf` / `.otf` files to device `Downloads/TypeCraft/` folder using Android `MediaStore` API.
- Offline Favorites System: Local SQLite bookmarking of fonts and icons with user custom tags (e.g., *"My Startup Project"*, *"Poster Design"*).

---

## 4. Zero-Cloud Architecture & Technical Implementation

```
                                  [ Android Smartphone ]
                                             │
      ┌──────────────────────────────────────┴──────────────────────────────────────┐
      ▼                                                                             ▼
┌──────────────────────────────────────────┐                   ┌──────────────────────────────────────────┐
│             Data Layer (Local)           │                   │           Data Layer (Remote)            │
├──────────────────────────────────────────┤                   ├──────────────────────────────────────────┤
│ • Room SQLite with FTS5 Full Text Search │                   │ • Google Fonts Developer REST API (Free) │
│ • SharedPreferences / Proto DataStore    │                   │ • Google Fonts CDN (fonts.gstatic.com)   │
│ • Internal Disk Cache (LRU Typefaces)    │                   │ • Material Symbols Raw Vector Repository │
│ • MediaStore Public Download Pipeline    │                   │ • Noto Animated Lottie CDN Endpoints     │
└──────────────────────────────────────────┘                   └──────────────────────────────────────────┘
                                             │
                                             ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                       Domain & Typography Engine Layer                                  │
├─────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│ • TypefaceFactory (Bytecode -> android.graphics.Typeface -> Compose FontFamily)                         │
│ • VariableAxisInterceptor (FontVariationAxis parsing & Android 8.0+ OREO Render Pipeline)               │
│ • UnicodeMapParser (TrueType CMap Table decoder for real-time glyph extraction)                         │
│ • CodeGenerationService (Template-driven Compose / XML / Flutter / CSS generator)                       │
└─────────────────────────────────────────────────────────────────────────────────────────────────────────┘
                                             │
                                             ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                      Presentation Layer (UI/UX)                                         │
├─────────────────────────────────────────────────────────────────────────────────────────────────────────┤
│ • Jetpack Compose + Material 3 (Dynamic Theming / Material You)                                         │
│ • Navigation 3.0 / Compose Navigation with Deep Linking                                                 │
│ • Virtualized LazyColumn & LazyVerticalStaggeredGrid (Zero-Jank 60/120 FPS List Rendering)             │
│ • Glance App Widgets (Word of the Day / Featured Font of the Day on Android Home Screen)                │
└─────────────────────────────────────────────────────────────────────────────────────────────────────────┘
```

### 4.1 Zero-Cloud Data Pipeline Workflow
1. **Catalog Bootstrap:** On first launch, the app calls `https://www.googleapis.com/webfonts/v1/webfonts?key=API_KEY&sort=popularity`.
2. **Local Ingestion:** The JSON payload (~1.5 MB) is ingested into SQLite Room tables (`fonts`, `variants`, `subsets`, `categories`, `tags`) with FTS5 search indexing.
3. **Subsequent Launches:** 100% of queries, filter operations, sorting, and tag searches execute locally in `< 16ms` with **0 network requests**.
4. **On-Demand Font Streaming:** When a user selects or scrolls to a font, its specific lightweight `.ttf` is fetched directly from Google's high-speed global CDN (`fonts.gstatic.com`) and cached in internal storage (`/data/user/0/com.typecraft.app/cache/fonts/`).
5. **Memory Management:** An LRU (Least Recently Used) cache manager caps memory and disk usage at 120 MB, preventing device bloat.

---

## 5. Non-Functional Requirements (NFR)

| Parameter | Target Standard | Verification Metric |
| :--- | :--- | :--- |
| **Startup Performance** | Cold start < 500ms; Warm start < 150ms | Android Studio Profiler (Macrobenchmark) |
| **Frame Rendering** | Strictly 60 FPS / 120 FPS without dropped frames | SysTrace / Compose FrameMetrics |
| **Storage Footprint** | Base APK < 8.5 MB; Disk cache capped at 120 MB | Play Console App Bundle Analyzer |
| **Battery Efficiency** | < 1.5% battery drain per 30 minutes active session | Battery Historian analysis |
| **Android Compatibility**| Android 8.0 (API 26) through Android 15 (API 35+) | Automated Android Emulator Matrix |
| **Accessibility (a11y)**| 100% WCAG 2.1 AA Compliance; Full TalkBack support | Android Accessibility Scanner |
| **Security & Privacy** | 0 User Data Collection, 0 Ads, No Login required | Google Play Data Safety Compliance |

---

## 6. Implementation Milestones & Sprint Roadmap

```
Sprint 1: Core Engine & DB ────► Sprint 2: Live Playground ────► Sprint 3: Specimen & Glyphs
(Retrofit + Room FTS5)          (Compose UI + Typeface Cache)   (Variable Sliders + CharMap)
                                                                             │
Sprint 6: Production Launch ◄── Sprint 5: Export & Code Gen ◄─── Sprint 4: Noto & Material Icons
(Benchmarking + Polish)         (Compose/XML/Flutter/TTF)       (3,000+ Symbols + Animated Emojis)
```

- **Sprint 1 (Foundation):** Clean Architecture scaffolding, Room Database with FTS5, Retrofit Google Fonts API client, Local LRU Cache repository.
- **Sprint 2 (Playground & List UI):** Jetpack Compose font catalog, sticky sample text bar, dynamic font size slider, asynchronous Typeface loader.
- **Sprint 3 (Specimen & Typography Inspector):** Specimen screen, variable axis sliders (`wght`, `wdth`, `slnt`, `opsz`), Unicode CMap glyph extractor, pairing engine.
- **Sprint 4 (Noto & Material Symbols):** Noto global script catalog, Noto Color & Animated emoji browser (Lottie player), Material Symbols 3,000+ vector icon catalog with variable sliders (Fill, Weight, Grade, Optical Size).
- **Sprint 5 (Developer Tools & Export):** Code Snippet Generator (Compose, XML, Flutter, CSS), Android `MediaStore` TTF/SVG downloader, Starred/Favorites system.
- **Sprint 6 (Testing, Optimization & QA):** Macrobenchmark profiling, offline mode validation, TalkBack accessibility audit, Signed release APK generation.

---

## 7. Approval & Next Steps

This PRD represents the complete, uncompromised product specification for **TypeCraft Enterprise**. The product is ready for technical scaffolding and implementation.
