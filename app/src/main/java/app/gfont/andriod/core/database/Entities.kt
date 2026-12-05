package app.gfont.andriod.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fonts")
data class FontEntity(
    @PrimaryKey val family: String,
    val category: String,
    val variants: List<String>,
    val subsets: List<String>,
    val version: String,
    val lastModified: String,
    val files: Map<String, String>,
    val isVariable: Boolean,
    val designer: String = "Google Fonts Community",
    val popularityRank: Int = 0
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val family: String,
    val addedTimestamp: Long = System.currentTimeMillis(),
    val customTag: String = "General"
)
