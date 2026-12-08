package org.umn.wargahub.Pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.view.View
import androidx.compose.runtime.rememberCompositionContext
import org.maplibre.android.annotations.Marker
import org.maplibre.android.maps.MapLibreMap
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import org.umn.wargahub.util.ReportMapInfoWindow
import org.umn.wargahub.util.createReportMapInfoWindowView
import org.umn.wargahub.util.openReportInGoogleMaps
import org.umn.wargahub.data.Reporter
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

private const val MAP_STYLE_URL =
    "https://tiles.openfreemap.org/styles/liberty"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportMapPage(
    reporter: Reporter,
    latitude: Double,
    longitude: Double,
    title: String,
    locationName: String,
    tags: List<String>,
    timestamp: String,
    onOpenReport: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val savedStateOwner = LocalSavedStateRegistryOwner.current
    val reportMetadata = listOf(
        locationName,
        tags.joinToString(" • "),
        timestamp
    ).filter { it.isNotBlank() }
        .joinToString("\n")
    val compositionContext = rememberCompositionContext()
    val currentReporter by rememberUpdatedState(reporter)
    val currentOnOpenReport by rememberUpdatedState(onOpenReport)

    val mapView = remember(context, latitude, longitude, title, reportMetadata, compositionContext) {
        MapLibre.getInstance(context)

        MapView(context).apply {
            onCreate(null)

            getMapAsync { map ->
                val reportPosition = LatLng(latitude, longitude)

                map.cameraPosition = CameraPosition.Builder()
                    .target(reportPosition)
                    .zoom(16.0)
                    .build()

                map.setInfoWindowAdapter(
                    object : MapLibreMap.InfoWindowAdapter {
                        override fun getInfoWindow(marker: Marker): View {
                            return createReportMapInfoWindowView(
                                context, map, marker, compositionContext,
                                lifecycleOwner, savedStateOwner
                            ) {
                                ReportMapInfoWindow(
                                    reporter = currentReporter,
                                    title = title,
                                    latitude = latitude,
                                    longitude = longitude,
                                    locationName = locationName,
                                    tags = tags,
                                    timestamp = timestamp,
                                    onOpenReport = { currentOnOpenReport() },
                                    onOpenGoogleMaps = {
                                        openReportInGoogleMaps(context, latitude, longitude)
                                    }
                                )
                            }
                        }
                    }
                )

                map.setStyle(MAP_STYLE_URL) {
                    val marker = map.addMarker(
                        MarkerOptions()
                            .position(reportPosition)
                            .title(title)
                            .snippet(reportMetadata)
                    )

                    map.selectMarker(marker)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }

    ) { innerPadding ->
        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportLocationUnavailablePage(
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Lokasi laporan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(18.dp)
                                .size(32.dp)
                        )
                    }

                    Text(
                        text = "Lokasi belum tersedia",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Peta laporan ini belum tersedia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = onBackClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text("Kembali ke laporan")
                    }
                }
            }
        }
    }
}
