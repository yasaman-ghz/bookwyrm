package com.example.bookwyrm.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.bookwyrm.data.entity.Point
import kotlinx.coroutines.flow.Flow

@Dao
interface PointDao {
    @Query("SELECT * FROM points ORDER BY title ASC")
    fun getAllPoints(): Flow<List<Point>>

    @Query("SELECT * FROM points WHERE category = :category ORDER BY title ASC")
    fun getPointsByCategory(category: String): Flow<List<Point>>

    @Query("SELECT * FROM points WHERE id = :id LIMIT 1")
    suspend fun getPointById(id: Int): Point?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg points: Point)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(point: Point)

    @Delete
    suspend fun delete(point: Point)
}
