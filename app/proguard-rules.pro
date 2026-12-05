# ─── Retrofit ────────────────────────────────────────────────────────────────
-keepattributes Signature, InnerClasses, EnclosingMethod, Exceptions
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface * extends <1>
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# ─── OkHttp ──────────────────────────────────────────────────────────────────
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# ─── Kotlin Serialization ─────────────────────────────────────────────────────
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.gfont.andriod.**$$serializer { *; }
-keepclassmembers class app.gfont.andriod.** {
    *** Companion;
}
-keepclasseswithmembers class app.gfont.andriod.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers @kotlinx.serialization.Serializable class * {
    <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# ─── Room ─────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# ─── Compose (Compose AARs supply their own consumer rules) ───────────────────
-dontwarn androidx.compose.**

# ─── Google Play Core ─────────────────────────────────────────────────────────
-dontwarn com.google.android.play.core.**

# ─── Crash handler — keep class name readable in crash logs ───────────────────
-keep class app.gfont.andriod.core.crash.** { *; }

# ─── BuildConfig ──────────────────────────────────────────────────────────────
-keep class app.gfont.andriod.BuildConfig { *; }

# ─── Unity Ads SDK ───────────────────────────────────────────────────────────
-keep class com.unity3d.ads.** { *; }
-keep interface com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-keep interface com.unity3d.services.** { *; }
-keep class com.applifier.** { *; }
-dontwarn com.unity3d.ads.**
-dontwarn com.unity3d.services.**
-dontwarn com.applifier.**
-keepattributes *Annotation*, SourceFile, LineNumberTable
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class androidx.work.Worker { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.work.InputMerger {
    <init>();
}

# ─── RevenueCat (AAR ships bundled consumer rules; dontwarn handles missing optional classes) ──
-dontwarn com.revenuecat.purchases.**

# ─── R8 DEX Optimization & Obfuscation ────────────────────────────────────────
# Repackage obfuscated classes into the root package for high obfuscation % and compact DEX
-repackageclasses ''
-allowaccessmodification

