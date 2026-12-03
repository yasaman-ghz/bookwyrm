package com.example.bookwyrm.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import com.example.bookwyrm.data.entity.Point
import kotlinx.coroutines.flow.Flow

@Dao
interface PointDao {
    @Query("SELECT * FROM points")  // will be used to show a pin for each point of interest
    fun getAllPoints(): Flow<List<Point>>

}
