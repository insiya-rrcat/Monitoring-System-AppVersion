package com.example.reefermonitoring.ui.theme

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import com.example.reefermonitoring.R
import com.example.reefermonitoring.data.Trip
import com.example.reefermonitoring.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val trips = viewModel.trips.collectAsState().value

    if (trips.isEmpty()) {
        Text(text = stringResource(R.string.no_data))
    } else {
        LazyColumn {
            items(trips) { trip ->
                Text(text = stringResource(R.string.shipment_temp, trip.shipmentTemp))
                Text(text = stringResource(R.string.shipment_humidity, trip.shipmentHumidity))
                Text(text = stringResource(R.string.reefer_temp, trip.reeferTemp))
                Text(text = stringResource(R.string.reefer_humidity, trip.reeferHumidity))
                Text(text = stringResource(R.string.timestamp, trip.timestamp))
            }
        }
    }
}