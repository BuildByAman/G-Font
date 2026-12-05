package app.gfont.andriod.domain.repository

import android.content.Context
import app.gfont.andriod.domain.model.MaterialSymbolItem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object MaterialIconRepository {
    private var cachedIcons: List<MaterialSymbolItem>? = null

    // Curated top widely recognized and used Google Material Symbols
    val POPULAR_ICON_NAMES: List<String> = listOf(
        "search", "home", "settings", "favorite", "menu", "close", "share", "download",
        "person", "account_circle", "mail", "notifications", "edit", "delete", "check",
        "add", "arrow_forward", "arrow_back", "refresh", "star", "visibility", "visibility_off",
        "lock", "lock_open", "image", "photo_camera", "videocam", "mic", "play_arrow", "pause",
        "volume_up", "volume_off", "shopping_cart", "shopping_bag", "location_on", "map",
        "call", "chat", "send", "thumb_up", "bookmark", "bookmark_border", "folder", "description",
        "calendar_today", "schedule", "filter_list", "sort", "tune", "link", "content_copy",
        "content_paste", "info", "help", "warning", "error", "language", "palette", "dark_mode",
        "light_mode", "code", "terminal", "cloud", "cloud_download", "cloud_upload", "upload",
        "sync", "fingerprint", "security", "verified", "thumb_down", "sentiment_satisfied",
        "sentiment_very_satisfied", "bolt", "battery_charging_full", "wifi", "bluetooth",
        "dashboard", "apps", "more_vert", "more_horiz", "expand_more", "expand_less", "chevron_right",
        "chevron_left", "arrow_upward", "arrow_downward", "login", "logout", "explore", "trending_up",
        "assessment", "insights", "leaderboard", "pie_chart", "bar_chart", "timeline", "tag",
        "qr_code", "flash_on", "wb_sunny", "bedtime", "alarm", "timer", "speed", "history",
        "flag", "label", "attach_file", "save", "print", "face", "group", "support",
        "headset", "credit_card", "account_balance", "payments", "receipt", "local_shipping",
        "flight", "hotel", "restaurant", "local_cafe", "fitness_center", "directions_car",
        "directions_bike", "directions_walk", "navigation", "pin_drop", "my_location", "layers",
        "music_note", "movie", "live_tv", "headset_mic", "equalizer", "mic_off", "camera_alt",
        "zoom_in", "zoom_out", "crop", "brush", "colorize", "format_bold", "format_italic",
        "format_underlined", "format_size", "format_align_left", "format_align_center", "format_align_right"
    )

    private val POPULAR_MAP: Map<String, Int> = POPULAR_ICON_NAMES.mapIndexed { idx, name -> name.lowercase() to idx }.toMap()

    fun getPopularRank(name: String): Int {
        val lower = name.lowercase().trim()
        val directRank = POPULAR_MAP[lower]
        if (directRank != null) return directRank

        // Deprioritize icons starting with digits heavily (e.g. 10k, 10mp, 123)
        if (lower.firstOrNull()?.isDigit() == true) {
            return 10000 + (lower.hashCode() and 0x7FFF)
        }

        // Standard named icon
        return 1000 + (lower.firstOrNull()?.code ?: 0)
    }

    fun getIcons(context: Context? = null): List<MaterialSymbolItem> {
        cachedIcons?.let { return it }

        if (context != null) {
            try {
                val jsonString = context.assets.open("material_symbols_catalog.json").bufferedReader().use { it.readText() }
                val root = Json.parseToJsonElement(jsonString).jsonArray
                val list = root.map { elem ->
                    val obj = elem.jsonObject
                    val name = obj["name"]?.jsonPrimitive?.content ?: "category"
                    val rawCat = obj["category"]?.jsonPrimitive?.content ?: "action"
                    val cat = rawCat.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    val tags = obj["tags"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                    val codepoint = obj["codepoint"]?.jsonPrimitive?.content ?: "e8b6"
                    MaterialSymbolItem(
                        name = name,
                        category = cat,
                        codepoint = codepoint,
                        tags = tags
                    )
                }
                if (list.isNotEmpty()) {
                    cachedIcons = list
                    return list
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return getDefaultFallbackIcons()
    }

    private fun getDefaultFallbackIcons(): List<MaterialSymbolItem> {
        return listOf(
            MaterialSymbolItem("home", "Action", "e88a", listOf("house", "main")),
            MaterialSymbolItem("search", "Action", "e8b6", listOf("find", "magnifier")),
            MaterialSymbolItem("settings", "Action", "e8b8", listOf("gear", "preferences")),
            MaterialSymbolItem("favorite", "Action", "e87d", listOf("heart", "like"))
        )
    }
}
