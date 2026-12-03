package com.example.bookwyrm.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.bookwyrm.data.dao.PointDao
import com.example.bookwyrm.data.entity.Point
import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [Point::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pointDao(): PointDao

}

object DatabaseProvider {
    @Volatile private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder<AppDatabase>(
                context = context.applicationContext,
                name = "bookwyrm.db"
            )
                // Copied on first launch only.
                .createFromAsset("points.db")
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
                .also { instance = it }
        }
}