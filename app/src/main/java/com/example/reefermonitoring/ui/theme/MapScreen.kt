package com.example.reefermonitoring.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.reefermonitoring.R
import com.example.reefermonitoring.viewmodel.MainViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.runtime.collectAsState
import androidx.core.content.ContextCompat

@Composable
fun MapScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val trips = viewModel.trips.collectAsState().value

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
        }
    }

    DisposableEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        mapView.onResume()
        onDispose { mapView.onPause() }
    }

    AndroidView({ mapView }) { map ->
        if (trips.isNotEmpty()) {
            val latestTrip = trips.first()
            val geoPoint = GeoPoint(latestTrip.latitude, latestTrip.longitude)
            map.controller.setCenter(geoPoint)

            val marker = Marker(map)
            marker.position = geoPoint
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = "Shipment Location"
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_reefer)
            if (drawable != null) {
                marker.icon = drawable
            }
            map.overlays.clear()
            map.overlays.add(marker)
            map.invalidate()
        }
    }
}