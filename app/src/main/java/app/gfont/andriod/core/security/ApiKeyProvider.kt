package app.gfont.andriod.core.security

import app.gfont.andriod.BuildConfig

object ApiKeyProvider {
    val googleFontsKey: String get() = BuildConfig.GOOGLE_FONTS_API_KEY
}
