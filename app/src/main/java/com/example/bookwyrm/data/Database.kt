package com.example.bookwyrm.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.bookwyrm.data.dao.PointDao
import com.example.bookwyrm.data.entity.Point

@Database(
    entities = [Point::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pointDao(): PointDao

}
