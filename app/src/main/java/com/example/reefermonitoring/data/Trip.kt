package com.example.reefermonitoring.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val shipmentTemp: Long,
    val shipmentHumidity: String,
    val reeferTemp: Long,
    val reeferHumidity: Long,
    val timestamp: String,
    val latitude: Double,
    val longitude: Double
)