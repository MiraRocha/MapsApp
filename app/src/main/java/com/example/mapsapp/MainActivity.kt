package com.example.mapsapp

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mapsapp.ui.theme.MapsAppTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GroundOverlay
import com.google.maps.android.compose.GroundOverlayPosition
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MapsAppTheme {
                // Singapore Coordinates
                // LatLng: Represents a geographic location with latitude
                // and longitude coordinates
                val singapore = LatLng(1.35, 103.87)

                // Zoom Level:
                // val cameraPositionState = rememberCameraPositionState {
                //     position = CameraPosition.fromLatLngZoom(singapore, 10f)
                // }

                val myCameraPosition = remember {
                    CameraPosition(
                        singapore,  // GooglePlex Coordinates (Target)
                        15f,        // Close-up View (Zoom)
                        30f,        // 30-degree Angle View (Tilt)
                        45f         // Rotated 45 Degrees (Bearing)
                    )
                }

                // Google Maps Types:
                // 1. Normal
                // 2. Stellite
                // 4. Hybrid
                // 5. Terrain

                var mapType by remember {
                    mutableStateOf(MapType.HYBRID)
                }

                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(singapore, 4f)
                }

                // State to hold the list of markers
                // Use mutableStateListOf to trigger recomposition when items are added
                val markers = remember {
                    mutableStateListOf<LatLng>()
                }

                val longClickedMarkers = remember {
                    mutableStateListOf<LatLng>()
                }

                // Map Overlay: is an image that's fixed to a map at specific geographic
                // coordinates

                val manhattanBounds = LatLngBounds(
                    LatLng(40.7000, -74.0200), // SW Corner
                    LatLng(40.7800, -73.9600)   // NE Corner
                )

                // Coroutine Scope for Camera Animation
                val scope =  rememberCoroutineScope()

                // Selected Marker
                var selectedMarker by remember {mutableStateOf<LatLng?>(null)}

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    GoogleMap(
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            compassEnabled = true,
                            myLocationButtonEnabled = true,
                            //rotationGesturesEnabled = false,
                            tiltGesturesEnabled = true
                        ),
                        properties = MapProperties(
                            //latLngBoundsForCameraTarget = manhattanBounds,
                            mapType = mapType,
                            //minZoomPreference = 10f,
                            //maxZoomPreference = 20f
                        ),
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,

                        // The camera position consists of:
                        // Target, Zoom, Tilt, Bearing


                        onMapClick = { latLng ->
                            Log.v("TAGY", "You clicked $latLng")
                            markers.add(latLng)
                            selectedMarker = latLng
                        },
                        onMapLongClick = { latLng ->
                            Log.v("TAGY", "You long clicked $latLng")
                            longClickedMarkers.add(latLng)

                            selectedMarker = latLng

                            // Animate the camera to the newly created marker
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newCameraPosition(
                                        CameraPosition(
                                            latLng,
                                            8f,    // Street-Level Zoom
                                            30f,       // Straight Down
                                            30f    // North Up
                                        )
                                    ),
                                    1000
                                )
                            }
                        },
                    ) {

                        // Displaying the clicked markers [Single-Tap MARKERS]
                        markers.forEach { location ->
                            Marker(
                                state = rememberMarkerState(position = location),
                                title = "Marker At: $location",

                                onClick = {singleSelectedMarker ->
                                    selectedMarker = singleSelectedMarker.position
                                    true // consume the event
                                }
                            )
                        }

                        // Displaying the long clicked markers
                        longClickedMarkers.forEach { location ->
                            Marker(
                                state = rememberMarkerState(position = location),
                                title = "Long Click At: $location",
                                icon = BitmapDescriptorFactory.defaultMarker(
                                    BitmapDescriptorFactory.HUE_RED
                                ),
                                onInfoWindowLongClick = { marker ->
                                    longClickedMarkers.remove(marker.position)
                                },
                                onClick = {longSelectedMarker ->
                                    selectedMarker = longSelectedMarker.position
                                    true // consume the event
                                }
                            )
                        }

                        val customIcon =
                            BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)

                        val customIcon2 = BitmapFactory.decodeResource(
                            applicationContext.resources,
                            R.drawable.pointer
                        )

                        // PolyLine:
                        val kualaLumpur = LatLng(3.14, 101.69)
                        val bangkok = LatLng(13.75, 100.50)

                        val routePointes = listOf(singapore, kualaLumpur, bangkok)

                        Polyline(
                            points = routePointes,
                            color = Color.Red,
                            width = 5f,
                            clickable = true,
                            onClick = {
                                Log.v("TAGY", "You clicked Polyline")
                            },
                            geodesic = true

                        )

                        Marker(
                            state = rememberMarkerState(position = singapore),
                            title = "Singapore",
                            snippet = "Marker in Singapore",
                            icon = customIcon,
                            onClick = { _ ->
                                Log.v("TAGY", "You clicked Singapore Marker")
                                false
                            }
                        )

                        // Polygon
                        val trianglePoints = listOf(
                            LatLng(34.0522, -118.2437), // LA
                            LatLng(37.7749, -122.4194), // SF
                            LatLng(32.7157, -117.1611)  // SD

                        )

                        Polygon(
                            points = trianglePoints,
                            fillColor = Color.Red.copy(alpha = 0.5f),
                            strokeColor = Color.Blue,
                            strokeWidth = 5f,
                            clickable = true,
                            onClick = {
                                Log.v("TAGY", "You clicked Polygon")
                            }
                        )

                        val positionOverLay = GroundOverlayPosition.create(manhattanBounds)

                        GroundOverlay(
                            position = positionOverLay,
                            image = BitmapDescriptorFactory.fromResource(
                                R.drawable.nyc
                            ),
                            transparency = 0.3f,
                            bearing = 30.0f
                        )
                    }

                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp, start = 16.dp, end = 16.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        tonalElevation = 4.dp
                    ){
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Map Type Selector
                            IconToggleButton(
                                checked = mapType == MapType.NORMAL,
                                onCheckedChange = { checked ->
                                    mapType = if (checked) MapType.SATELLITE else MapType.NORMAL
                                }
                            ) {
                                Icon(
                                    imageVector = if(mapType == MapType.SATELLITE) Icons.Default.Place else Icons.Default.Warning,
                                    contentDescription = "Toggle Map Type"
                                )
                            }

                            // Current Location Button
                            IconButton(
                                onClick = {
                                    // Implement Location Request Logic
                                }
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Current Location")
                            }

                            // Reset Camera and Bearing Button
                            IconButton(
                                onClick = {
                                    scope.launch{
                                        val newPosition = CameraPosition(
                                            LatLng(0.0, 0.0),
                                            1f,
                                            0f,
                                            0f
                                        )
                                        cameraPositionState.animate(
                                            CameraUpdateFactory.newCameraPosition(newPosition),
                                            2000
                                        )
                                    }
                                }
                            ){
                                Icon(Icons.Default.Favorite, contentDescription = "Reset Camera")
                            }
                        }
                    }

                    FloatingActionButton(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                        onClick = {
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newCameraPosition(
                                        CameraPosition(
                                            LatLng(48.8547, 2.3490),
                                            10f, 0f, 0f
                                        )
                                    ),
                                    5000
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Go to Paris")
                    }

                    // Custom Info Window
                    selectedMarker?.let{ position ->
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .widthIn(max = 250.dp),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(text = "Selected Marker", style = MaterialTheme.typography.headlineMedium)
                                Text(text = "Latitude: ${position.latitude}")
                                Text(text = "Longitude: ${position.longitude}")

                                Button(onClick = {
                                    if(markers.contains(position)){
                                        markers.remove(position)
                                    } else {
                                        longClickedMarkers.remove(position)
                                    }
                                    selectedMarker = null
                                },
                                    modifier = Modifier.align(Alignment.End)
                                ){
                                    Text(text = "Remove Marker")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
