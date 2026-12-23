package com.example.pulsepath.data

import kotlinx.coroutines.flow.Flow

class WaterEntryRepository(private val waterEntryDao: WaterEntryDao) {
    val allEntries: Flow<List<WaterEntryEntity>> = waterEntryDao.getAll()

    suspend fun insert(entry: WaterEntryEntity) {
        waterEntryDao.insert(entry)
    }

    suspend fun delete(entry: WaterEntryEntity) {
        waterEntryDao.delete(entry)
    }
}
