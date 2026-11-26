package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MenuItemEntity::class, DayEntryEntity::class, BonEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GuidoDatabase : RoomDatabase() {
    abstract fun guidoDao(): GuidoDao

    companion object {
        @Volatile
        private var INSTANCE: GuidoDatabase? = null

        fun getInstance(context: Context): GuidoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GuidoDatabase::class.java,
                    "guido_cafe.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
