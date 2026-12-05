package app.gfont.andriod.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FontDao {
    @Query("SELECT * FROM fonts ORDER BY popularityRank ASC")
    fun getAllFonts(): Flow<List<FontEntity>>

    @Query("SELECT * FROM fonts WHERE family = :family LIMIT 1")
    suspend fun getFontByFamily(family: String): FontEntity?

    @Query("""
        SELECT * FROM fonts 
        WHERE (:category = '' OR category = :category)
        AND (:searchQuery = '' OR family LIKE '%' || :searchQuery || '%' OR designer LIKE '%' || :searchQuery || '%')
        ORDER BY 
            CASE WHEN :sortBy = 'alpha' THEN family END ASC,
            CASE WHEN :sortBy = 'date' THEN lastModified END DESC,
            popularityRank ASC
    """)
    fun filterFonts(
        searchQuery: String,
        category: String,
        sortBy: String
    ): Flow<List<FontEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFonts(fonts: List<FontEntity>)

    @Query("SELECT COUNT(*) FROM fonts")
    suspend fun getFontsCount(): Int
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedTimestamp DESC")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites")
    suspend fun getFavoritesList(): List<FavoriteEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE family = :family)")
    fun isFavorite(family: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE family = :family")
    suspend fun removeFavorite(family: String)
}
