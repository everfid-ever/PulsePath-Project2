package com.example.pulsepath.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_entries")
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val glasses: Int,
    val note: String,
    val createdAt: String
)
