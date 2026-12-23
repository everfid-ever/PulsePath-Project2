package com.example.pulsepath.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WaterEntryEntity::class], version = 1, exportSchema = false)
abstract class PulsePathDatabase : RoomDatabase() {
    abstract fun waterEntryDao(): WaterEntryDao

    companion object {
        @Volatile
        private var INSTANCE: PulsePathDatabase? = null

        fun getDatabase(context: Context): PulsePathDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    PulsePathDatabase::class.java,
                    "pulsepath_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
