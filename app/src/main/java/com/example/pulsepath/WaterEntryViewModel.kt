package com.example.pulsepath

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulsepath.data.PulsePathDatabase
import com.example.pulsepath.data.WaterEntryEntity
import com.example.pulsepath.data.WaterEntryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterEntryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WaterEntryRepository(
        PulsePathDatabase.getDatabase(application).waterEntryDao()
    )

    val waterEntries: StateFlow<List<WaterEntryEntity>> = repository.allEntries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun addWaterEntry(glasses: Int, note: String) {
        val createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.insert(
                WaterEntryEntity(
                    glasses = glasses,
                    note = if (note.isBlank()) "Water log" else note,
                    createdAt = createdAt
                )
            )
        }
    }

    fun deleteWaterEntry(entry: WaterEntryEntity) {
        viewModelScope.launch {
            repository.delete(entry)
        }
    }
}
