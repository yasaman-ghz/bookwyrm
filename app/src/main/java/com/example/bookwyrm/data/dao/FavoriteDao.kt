package com.example.bookwyrm.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import com.example.bookwyrm.data.entity.Favorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites")  // FavoritesScreen updates automatically on add/edit/delete
    fun getAllFavorites(): Flow<List<Favorite>>

    @Insert
    suspend fun addFavorite(favorite: Favorite)

    @Delete
    suspend fun deleteFavorite(favorite: Favorite)

    @Query("UPDATE favorites SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Int, note: String?)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE title = :title)")  // for the map popup's "Add to Favorites" button
    fun isFavorite(title: String): Flow<Boolean>
}
