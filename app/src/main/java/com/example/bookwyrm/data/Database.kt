package com.example.bookwyrm.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.bookwyrm.data.dao.FavoriteDao
import com.example.bookwyrm.data.dao.PointDao
import com.example.bookwyrm.data.entity.Point
import com.example.bookwyrm.data.entity.Favorite

@Database(
    entities = [Point::class, Favorite::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pointDao(): PointDao
    abstract fun favoriteDao(): FavoriteDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder<AppDatabase>(
                    context = context.applicationContext,
                    name = "bookwyrm_local.db"
                )
                    .setDriver(BundledSQLiteDriver())
                    .createFromAsset("database/bookwyrm.db")
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
