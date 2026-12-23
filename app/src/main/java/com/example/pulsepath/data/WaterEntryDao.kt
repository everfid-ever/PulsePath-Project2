package com.example.pulsepath.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WaterEntryEntity)

    @Query("SELECT * FROM water_entries ORDER BY id DESC")
    fun getAll(): Flow<List<WaterEntryEntity>>

    @Delete
    suspend fun delete(entry: WaterEntryEntity)
}
