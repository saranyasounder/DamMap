package com.example.dammap.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoritePlace::class],
    version = 2,
    exportSchema = false
)
abstract class DamMapDatabase : RoomDatabase() {

    abstract fun favoritePlaceDao(): FavoritePlaceDao

    companion object {
        @Volatile
        private var INSTANCE: DamMapDatabase? = null

        fun getDatabase(context: Context): DamMapDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DamMapDatabase::class.java,
                    "dammap_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}