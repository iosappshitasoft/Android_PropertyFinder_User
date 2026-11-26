package com.app.propertyfinder.googlemap_helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import com.app.propertyfinder.R
import com.app.propertyfinder.api.dto.response.PropertyListItem
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow

@Composable
fun PropertyMapScreen(
    mapType: Int,
    items: List<PropertyListItem>,
    onMarkerClick: (PropertyListItem) -> Unit
) {
    val context = LocalContext.current
    val located = remember(items) { items.mapNotNull { item -> item.toLocatedProperty() } }
    val initialTarget = located.firstOrNull()?.position ?: DEFAULT_MAP_TARGET
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            initialTarget,
            if (located.size > 1) 7f else 14f
        )
    }
    // Only reframe when the set of properties changes. Panning and zooming
    // must keep the camera where the user left it.
    val itemsSignature = remember(located) {
        located.joinToString("|") { locatedProperty ->
            val position = locatedProperty.position
            "${locatedProperty.item.id}:${position.latitude}:${position.longitude}"
        }
    }
    LaunchedEffect(itemsSignature) {
        if (located.isEmpty()) return@LaunchedEffect
        val bounds = LatLngBounds.builder().apply {
            located.forEach { include(it.position) }
        }.build()
        cameraPositionState.move(
            CameraUpdateFactory.newLatLngZoom(
                if (located.size == 1) located.first().position else bounds.center,
                if (located.size == 1) 14f else zoomToFit(bounds)
            )
        )
    }

    val zoomBucket = (cameraPositionState.position.zoom * 2f).toInt()
    val pins = remember(located, zoomBucket) {
        clusterProperties(located, zoomBucket / 2f)
    }
    val mapProperties = remember(mapType) {
        MapProperties(mapType = mapType.toComposeMapType())
    }
    val uiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            compassEnabled = false,
            myLocationButtonEnabled = false,
            mapToolbarEnabled = false
        )
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = uiSettings
    ) {
        val pinIcon = remember {
            bitmapDescriptorFromVector(context, R.drawable.ic_map_marker, 100, 130)
        }
        val clusterIcons = remember { HashMap<String, BitmapDescriptor>() }
        pins.forEach { pin ->
            key(pin.key) {
                val markerState = rememberMarkerState(key = pin.key, position = pin.position)
                if (markerState.position != pin.position) {
                    markerState.position = pin.position
                }
                val count = pin.items.size
                val icon = if (count > 1) {
                    val label = clusterLabel(count)
                    clusterIcons.getOrPut(label) { clusterPinIcon(context, label) }
                } else {
                    pinIcon
                }
                Marker(
                    state = markerState,
                    icon = icon,
                    zIndex = if (count > 1) 1f else 0f,
                    onClick = {
                        val property = pin.items.firstOrNull()
                        val zoom = cameraPositionState.position.zoom
                        if (count <= 1 || zoom >= 16f) {
                            property?.let(onMarkerClick)
                        } else {
                            cameraPositionState.move(
                                CameraUpdateFactory.newLatLngZoom(
                                    pin.position,
                                    (zoom + 2f).coerceAtMost(17f)
                                )
                            )
                        }
                        true
                    }
                )
            }
        }
    }
}

private data class LocatedProperty(
    val item: PropertyListItem,
    val position: LatLng
)

private data class PropertyMapPin(
    val key: String,
    val position: LatLng,
    val items: List<PropertyListItem>
)

private fun PropertyListItem.toLocatedProperty(): LocatedProperty? {
    val coords = location?.coordinates?.coordinates.orEmpty()
    if (id.isNullOrBlank() || coords.size < 2) return null
    val lng = coords[0]
    val lat = coords[1]
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
    if (lat == 0.0 && lng == 0.0) return null
    return LocatedProperty(item = this, position = LatLng(lat, lng))
}

/**
 * Groups nearby properties into one pin while the map is zoomed out, and
 * splits them into the individual property pins as the user zooms in.
 */
private fun clusterProperties(located: List<LocatedProperty>, zoom: Float): List<PropertyMapPin> {
    if (located.isEmpty()) return emptyList()
    if (zoom >= 16f) {
        return located.map { locatedProperty ->
            PropertyMapPin(
                key = locatedProperty.item.id.orEmpty(),
                position = locatedProperty.position,
                items = listOf(locatedProperty.item)
            )
        }
    }
    val cellDegrees = 360.0 / (256.0 * 2.0.pow(zoom.toDouble())) * 70.0
    val buckets = linkedMapOf<Pair<Int, Int>, MutableList<LocatedProperty>>()
    located.forEach { locatedProperty ->
        val position = locatedProperty.position
        val bucket = floor(position.latitude / cellDegrees).toInt() to
            floor(position.longitude / cellDegrees).toInt()
        buckets.getOrPut(bucket) { mutableListOf() }.add(locatedProperty)
    }
    return buckets.map { (_, group) ->
        val latitude = group.sumOf { it.position.latitude } / group.size
        val longitude = group.sumOf { it.position.longitude } / group.size
        val key = if (group.size == 1) {
            group.first().item.id.orEmpty()
        } else {
            group.mapNotNull { it.item.id }.sorted().joinToString(",")
        }
        PropertyMapPin(
            key = key,
            position = LatLng(latitude, longitude),
            items = group.map { it.item }
        )
    }
}

private fun zoomToFit(bounds: LatLngBounds): Float {
    val latSpan = abs(bounds.northeast.latitude - bounds.southwest.latitude).coerceAtLeast(0.05)
    val lngSpan = abs(bounds.northeast.longitude - bounds.southwest.longitude).coerceAtLeast(0.05)
    val span = max(latSpan, lngSpan)
    val zoom = (ln(360.0 / span) / ln(2.0) - 1.4).toFloat()
    return zoom.coerceIn(4f, 14f)
}

private fun Int.toComposeMapType(): MapType = when (this) {
    GoogleMap.MAP_TYPE_SATELLITE -> MapType.SATELLITE
    GoogleMap.MAP_TYPE_TERRAIN -> MapType.TERRAIN
    GoogleMap.MAP_TYPE_HYBRID -> MapType.HYBRID
    GoogleMap.MAP_TYPE_NONE -> MapType.NONE
    else -> MapType.NORMAL
}

private fun clusterLabel(count: Int): String {
    return when {
        count < 1_000 -> count.toString()
        count < 1_000_000 -> {
            val value = count / 1000.0
            if (value % 1.0 == 0.0) "${value.toInt()}k" else String.format("%.1fk", value)
        }
        else -> {
            val value = count / 1_000_000.0
            if (value % 1.0 == 0.0) "${value.toInt()}M" else String.format("%.1fM", value)
        }
    }
}

/**
 * Same pin as a single property, with the group size drawn in the white circle.
 */
private fun clusterPinIcon(context: Context, text: String): BitmapDescriptor {
    val width = 100
    val height = 130
    val drawable = ContextCompat.getDrawable(context, R.drawable.ic_map_marker)!!
    drawable.setBounds(0, 0, width, height)
    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)
    drawable.draw(canvas)
    val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EA3934")
        textAlign = Paint.Align.CENTER
        textSize = if (text.length <= 2) 34f else 26f
        typeface = Typeface.DEFAULT_BOLD
    }
    val centerX = 15.291f / 31f * width
    val centerY = 15.114f / 41f * height
    val baseline = centerY - (label.descent() + label.ascent()) / 2f
    canvas.drawText(text, centerX, baseline, label)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private val DEFAULT_MAP_TARGET = LatLng(25.2, 55.27)
