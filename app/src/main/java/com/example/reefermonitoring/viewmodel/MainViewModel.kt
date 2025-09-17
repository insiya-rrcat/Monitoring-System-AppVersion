package com.example.reefermonitoring.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reefermonitoring.data.AppDatabase
import com.example.reefermonitoring.data.Trip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val tripDao = AppDatabase.getDatabase(application).tripDao()
    private val _trips = MutableStateFlow<List<Trip>>(emptyList())
    val trips: StateFlow<List<Trip>> = _trips.asStateFlow()

    init {
        viewModelScope.launch {
            tripDao.getAllTrips().collect { tripList ->
                _trips.value = tripList
            }
        }
    }

    fun processSms(smsBody: String) {
        try {
            val parts = smsBody.split(",")
            if (parts.size >= 5) {
                val shipmentTemp = parts[0].substringAfter("ST:").toLongOrNull() ?: 0L
                val shipmentHumidity = parts[1].substringAfter("SH:")
                val reeferTemp = parts[2].substringAfter("RT:").toLongOrNull() ?: 0L
                val reeferHumidity = parts[3].substringAfter("RH:").toLongOrNull() ?: 0L
                val url = parts[4]
                val coords = url.substringAfter("place/").split(",").map { it.toDoubleOrNull() ?: 0.0 }

                val trip = Trip(
                    shipmentTemp = shipmentTemp,
                    shipmentHumidity = shipmentHumidity,
                    reeferTemp = reeferTemp,
                    reeferHumidity = reeferHumidity,
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                    latitude = coords.getOrElse(0) { 0.0 },
                    longitude = coords.getOrElse(1) { 0.0 }
                )

                viewModelScope.launch(Dispatchers.IO) {
                    tripDao.insert(trip)
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error processing SMS: ${e.message}")
        }
    }
}