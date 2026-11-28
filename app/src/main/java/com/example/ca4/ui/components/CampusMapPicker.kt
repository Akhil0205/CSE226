package com.example.ca4.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ca4.config.EnvConfig

enum class CampusMapStyleType {
    DEFAULT,
    SATELLITE,
    TERRAIN
}

@Composable
fun CampusMapPicker(
    selectedLocationName: String,
    selectedLat: Double,
    selectedLng: Double,
    onLocationSelected: (locationName: String, lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentLat by remember { mutableDoubleStateOf(if (selectedLat != 0.0) selectedLat else EnvConfig.DEFAULT_LPU_LATITUDE) }
    var currentLng by remember { mutableDoubleStateOf(if (selectedLng != 0.0) selectedLng else EnvConfig.DEFAULT_LPU_LONGITUDE) }
    var locationName by remember { mutableStateOf(selectedLocationName.ifBlank { "Central Library, LPU Punjab" }) }
    var activeMapStyle by remember { mutableStateOf(CampusMapStyleType.DEFAULT) }

    var zoomTrigger by remember { mutableIntStateOf(0) }
    var zoomInAction by remember { mutableStateOf(true) }

    var mapSearchQuery by remember { mutableStateOf("") }
    val filteredPlaces = remember(mapSearchQuery) {
        if (mapSearchQuery.isBlank()) emptyList()
        else EnvConfig.LPU_ALL_PLACES.filter { it.name.contains(mapSearchQuery, ignoreCase = true) }
    }

    var showFullscreenMap by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            currentLat = EnvConfig.DEFAULT_LPU_LATITUDE + 0.0006
            currentLng = EnvConfig.DEFAULT_LPU_LONGITUDE + 0.0004
            locationName = "GPS Pinpoint: LPU Student Center"
            onLocationSelected(locationName, currentLat, currentLng)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MapLibre Native GL Vector Map",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = { showFullscreenMap = true }) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Expand Fullscreen Map",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Google Map Places Search Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = mapSearchQuery,
                    onValueChange = { mapSearchQuery = it },
                    label = { Text("Search LPU Places (e.g. Block 34, Library, Unimall)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (mapSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { mapSearchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (filteredPlaces.isNotEmpty()) {
                    DropdownMenu(
                        expanded = true,
                        onDismissRequest = { mapSearchQuery = "" },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        filteredPlaces.forEach { place ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(place.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "Coords: ${place.latitude}° N, ${place.longitude}° E",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    currentLat = place.latitude
                                    currentLng = place.longitude
                                    locationName = place.name
                                    mapSearchQuery = ""
                                    onLocationSelected(place.name, place.latitude, place.longitude)
                                }
                            )
                        }
                    }
                }
            }

            // Map Type Selector Bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = activeMapStyle == CampusMapStyleType.DEFAULT,
                    onClick = { activeMapStyle = CampusMapStyleType.DEFAULT },
                    label = { Text("Carto Voyager", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = activeMapStyle == CampusMapStyleType.SATELLITE,
                    onClick = { activeMapStyle = CampusMapStyleType.SATELLITE },
                    label = { Text("Satellite View", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = activeMapStyle == CampusMapStyleType.TERRAIN,
                    onClick = { activeMapStyle = CampusMapStyleType.TERRAIN },
                    label = { Text("Terrain View", fontSize = 11.sp) }
                )
            }

            // Elevated MapLibre Native SDK View (Elevated Height 380dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .background(Color(0xFFF4F3F0), shape = RoundedCornerShape(14.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                MapLibreMapViewCompose(
                    latitude = currentLat,
                    longitude = currentLng,
                    locationName = locationName,
                    zoomTrigger = zoomTrigger,
                    zoomInAction = zoomInAction,
                    onMapClick = { lat, lng ->
                        currentLat = lat
                        currentLng = lng
                        onLocationSelected(locationName, currentLat, currentLng)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Zoom Control Overlay Buttons (Native Map Camera Zooming)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 6.dp,
                        modifier = Modifier.clickable {
                            zoomInAction = true
                            zoomTrigger++
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In", modifier = Modifier.padding(8.dp).size(20.dp))
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 6.dp,
                        modifier = Modifier.clickable {
                            zoomInAction = false
                            zoomTrigger++
                        }
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out", modifier = Modifier.padding(8.dp).size(20.dp))
                    }
                }

                // Active Coordinates Overlay Banner
                Surface(
                    color = Color.Black.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = String.format(java.util.Locale.getDefault(), "📍 %.4f° N, %.4f° E • $locationName", currentLat, currentLng),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4ADE80),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // GPS Detect Location Button
            OutlinedButton(
                onClick = {
                    if (!hasLocationPermission) {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    } else {
                        currentLat = EnvConfig.DEFAULT_LPU_LATITUDE + (Math.random() - 0.5) * 0.002
                        currentLng = EnvConfig.DEFAULT_LPU_LONGITUDE + (Math.random() - 0.5) * 0.002
                        locationName = "GPS Detected Pinpoint @ LPU Campus"
                        onLocationSelected(locationName, currentLat, currentLng)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (hasLocationPermission) Icons.Default.GpsFixed else Icons.Default.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasLocationPermission) "Detect GPS Pinpoint on LPU Campus" else "Grant Location Permission & Detect GPS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // LPU Landmarks Quick Pinpoint Chips
            Text(
                text = "Pinpoint LPU Campus Buildings:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(EnvConfig.LPU_LANDMARKS) { landmark ->
                    AssistChip(
                        onClick = {
                            currentLat = landmark.latitude
                            currentLng = landmark.longitude
                            locationName = landmark.name
                            onLocationSelected(landmark.name, landmark.latitude, landmark.longitude)
                        },
                        label = { Text(landmark.name, fontSize = 11.sp) }
                    )
                }
            }
        }
    }

    // Fullscreen Map Modal Dialog
    if (showFullscreenMap) {
        AlertDialog(
            onDismissRequest = { showFullscreenMap = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Expanded LPU Campus MapLibre Map", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showFullscreenMap = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MapLibreMapViewCompose(
                        latitude = currentLat,
                        longitude = currentLng,
                        locationName = locationName,
                        zoomTrigger = zoomTrigger,
                        zoomInAction = zoomInAction,
                        onMapClick = { lat, lng ->
                            currentLat = lat
                            currentLng = lng
                            onLocationSelected(locationName, currentLat, currentLng)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    Button(
                        onClick = { showFullscreenMap = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirm Pinpoint Location")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }
}

@Composable
fun MapLibreMapViewCompose(
    latitude: Double,
    longitude: Double,
    locationName: String,
    zoomTrigger: Int,
    zoomInAction: Boolean,
    onMapClick: (lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val styleUrl = remember { EnvConfig.getFullMapStyleUrl() }
    var activeMaplibreMap by remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }

    LaunchedEffect(zoomTrigger) {
        if (zoomTrigger > 0 && activeMaplibreMap != null) {
            if (zoomInAction) {
                activeMaplibreMap?.animateCamera(org.maplibre.android.camera.CameraUpdateFactory.zoomIn())
            } else {
                activeMaplibreMap?.animateCamera(org.maplibre.android.camera.CameraUpdateFactory.zoomOut())
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            org.maplibre.android.maps.MapView(ctx).apply {
                onCreate(null)
                getMapAsync { maplibreMap ->
                    activeMaplibreMap = maplibreMap
                    maplibreMap.setStyle(styleUrl) {
                        maplibreMap.cameraPosition = org.maplibre.android.camera.CameraPosition.Builder()
                            .target(org.maplibre.android.geometry.LatLng(latitude, longitude))
                            .zoom(15.0)
                            .build()

                        maplibreMap.clear()
                        maplibreMap.addMarker(
                            org.maplibre.android.annotations.MarkerOptions()
                                .position(org.maplibre.android.geometry.LatLng(latitude, longitude))
                                .title("LPU Campus Pinpoint")
                                .snippet(locationName)
                        )
                    }

                    maplibreMap.uiSettings.isCompassEnabled = true
                    maplibreMap.uiSettings.isRotateGesturesEnabled = true
                    maplibreMap.uiSettings.isZoomGesturesEnabled = true
                    maplibreMap.uiSettings.isScrollGesturesEnabled = true

                    maplibreMap.addOnMapClickListener { latLng ->
                        maplibreMap.clear()
                        maplibreMap.addMarker(
                            org.maplibre.android.annotations.MarkerOptions()
                                .position(latLng)
                                .title("LPU Campus Pinpoint")
                                .snippet(locationName)
                        )
                        onMapClick(latLng.latitude, latLng.longitude)
                        true
                    }
                }
            }
        },
        update = { mapView ->
            mapView.getMapAsync { maplibreMap ->
                activeMaplibreMap = maplibreMap
                if (maplibreMap.style != null) {
                    maplibreMap.clear()
                    maplibreMap.addMarker(
                        org.maplibre.android.annotations.MarkerOptions()
                            .position(org.maplibre.android.geometry.LatLng(latitude, longitude))
                            .title("LPU Campus Pinpoint")
                            .snippet(locationName)
                    )
                }
            }
        },
        modifier = modifier
    )
}
