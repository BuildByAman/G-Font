package app.gfont.andriod.core.engine

object CodeGenerator {
    fun generateComposeSnippet(family: String, weight: Int = 400): String {
        return """
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val fontName = GoogleFont("$family")

val ${family.lowercase().replace(" ", "")}FontFamily = FontFamily(
    Font(
        googleFont = fontName,
        fontProvider = provider,
        weight = FontWeight($weight)
    )
)

// Usage in Composable:
Text(
    text = "Hello with $family",
    fontFamily = ${family.lowercase().replace(" ", "")}FontFamily
)
""".trimIndent()
    }

    fun generateXmlSnippet(family: String, weight: Int = 400): String {
        return """
<?xml version="1.0" encoding="utf-8"?>
<!-- res/font/${family.lowercase().replace(" ", "_")}.xml -->
<font-family xmlns:app="http://schemas.android.com/apk/res-auto"
    app:fontProviderAuthority="com.google.android.gms.fonts"
    app:fontProviderPackage="com.google.android.gms"
    app:fontProviderQuery="name=$family&amp;weight=$weight"
    app:fontProviderCerts="@array/com_google_android_gms_fonts_certs" />
""".trimIndent()
    }

    fun generateFlutterSnippet(family: String): String {
        val methodName = family.split(" ").mapIndexed { index, s ->
            if (index == 0) s.lowercase() else s.replaceFirstChar { it.uppercase() }
        }.joinToString("")

        return """
import 'package:google_fonts/google_fonts.dart';

Text(
  'Sample Text',
  style: GoogleFonts.$methodName(
    fontSize: 24,
    fontWeight: FontWeight.w600,
  ),
);
""".trimIndent()
    }

    fun generateCssSnippet(family: String): String {
        val encodedName = family.replace(" ", "+")
        return """
<!-- HTML Embed Link -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=$encodedName:wght@400;600;700&display=swap" rel="stylesheet">

/* CSS Rule */
font-family: '$family', sans-serif;
""".trimIndent()
    }

    fun generateSwiftSnippet(family: String): String {
        return """
import SwiftUI

Text("Typography in $family")
    .font(.custom("$family-Regular", size: 20))
""".trimIndent()
    }
}
