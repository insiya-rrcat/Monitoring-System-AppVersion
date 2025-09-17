package com.example.reefermonitoring.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.reefermonitoring.viewmodel.MainViewModel

@Composable
fun GraphScreen(viewModel: MainViewModel) {
    val trips = viewModel.trips.collectAsState().value

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (trips.isNotEmpty()) {
            val width = size.width
            val height = size.height
            val maxTemp = trips.maxOfOrNull { maxOf(it.shipmentTemp, it.reeferTemp) }?.toFloat() ?: 100f
            val maxHumidity = trips.maxOfOrNull { it.reeferHumidity }?.toFloat() ?: 100f

            trips.forEachIndexed { index, trip ->
                val x = (index / (trips.size - 1).toFloat()) * width
                val shipmentTempY = height - (trip.shipmentTemp / maxTemp) * height
                val reeferTempY = height - (trip.reeferTemp / maxTemp) * height
                val humidityY = height - (trip.reeferHumidity / maxHumidity) * height

                if (index > 0) {
                    val prevTrip = trips[index - 1]
                    val prevX = ((index - 1) / (trips.size - 1).toFloat()) * width
                    val prevShipmentTempY = height - (prevTrip.shipmentTemp / maxTemp) * height
                    val prevReeferTempY = height - (prevTrip.reeferTemp / maxTemp) * height
                    val prevHumidityY = height - (prevTrip.reeferHumidity / maxHumidity) * height

                    drawLine(
                        color = Color.Red,
                        start = Offset(prevX, prevShipmentTempY),
                        end = Offset(x, shipmentTempY),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = Color.Blue,
                        start = Offset(prevX, prevHumidityY),
                        end = Offset(x, humidityY),
                        strokeWidth = 5f
                    )
                }
            }
        }
    }
}