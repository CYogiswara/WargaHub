package org.umn.wargahub.util

import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.umn.wargahub.data.LaporanItem
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.view.doOnPreDraw
import android.graphics.PointF

@Composable
fun ReportsMapPreview(
    reports: List<LaporanItem>,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(Modifier.fillMaxWidth().height(220.dp)) {
            ReportsMapView(reports = reports, interactive = false, modifier = Modifier.fillMaxSize())
            // Leave the attribution controls at the bottom of the native map accessible.
            Box(
                Modifier.matchParentSize().padding(bottom = 40.dp)
                    .clickable(onClickLabel = "Buka peta laporan", onClick = onOpenMap)
            )
            FilledTonalButton(
                onClick = onOpenMap,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("Buka peta")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsMapView(
    reports: List<LaporanItem>,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    onOpenReport: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val savedStateOwner = LocalSavedStateRegistryOwner.current
    val compositionContext = rememberCompositionContext()
    val locatedReports = remember(reports) {
        reports.filter {
            val lat = it.latitude
            val lng = it.longitude
            lat != null && lng != null && lat.isFinite() && lng.isFinite() &&
                lat in -90.0..90.0 && lng in -180.0..180.0
        }
    }
    val reportsByMarker = remember { mutableMapOf<Long, LaporanItem>() }
    var loadedMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    var loadFailed by remember { mutableStateOf(false) }
    var reportsAtLocation by remember { mutableStateOf<List<LaporanItem>>(emptyList()) }
    val currentInteractive by rememberUpdatedState(interactive)
    val currentOnOpenReport by rememberUpdatedState(onOpenReport)

    var selectedReportId by rememberSaveable { mutableStateOf<Int?>(null) }
    val mapView = remember(context, lifecycleOwner, savedStateOwner, compositionContext, interactive) {
        MapLibre.getInstance(context)
        MapView(context).apply {
            onCreate(null)
            addOnDidFinishRenderingFrameListener { _, _, _ ->
                if (width > 0 && height > 0) mapSize = IntSize(width, height)
            }
            addOnDidFailLoadingMapListener { loadFailed = true }
            getMapAsync { map ->
                map.uiSettings.setAllGesturesEnabled(interactive)
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(-6.2, 106.816666)).zoom(10.0).build()
                if (interactive) {
                    map.setInfoWindowAdapter(object : MapLibreMap.InfoWindowAdapter {
                        override fun getInfoWindow(marker: Marker): View? {
                            val report = reportsByMarker[marker.id] ?: return null
                            val lat = report.latitude ?: return null
                            val lng = report.longitude ?: return null
                            selectedReportId = report.idLaporan
                            val window = createReportMapInfoWindowView(
                                context, map, marker, compositionContext,
                                lifecycleOwner, savedStateOwner
                            ) {
                                ReportMapInfoWindow(
                                    reporter = report.reporter,
                                    title = report.title,
                                    latitude = lat,
                                    longitude = lng,
                                    locationName = report.location,
                                    tags = report.tags,
                                    timestamp = report.createdAt ?: report.timestamp,
                                    onOpenGoogleMaps = { openReportInGoogleMaps(context, lat, lng) },
                                    onOpenReport = currentOnOpenReport?.let { callback -> { callback(report.idLaporan) } },
                                    showVotePlaceholder = true
                                )
                            }

                            window.doOnPreDraw {
                                if (
                                    window.isAttachedToWindow &&
                                    selectedReportId == report.idLaporan &&
                                    mapSize.height > 0
                                ) {
                                    val markerPoint =
                                        map.projection.toScreenLocation(marker.position)

                                    val verticalOffset = mapSize.height * 0.20f

                                    val cameraTarget = map.projection.fromScreenLocation(
                                        PointF(
                                            markerPoint.x,
                                            markerPoint.y - verticalOffset
                                        )
                                    )

                                    map.animateCamera(
                                        CameraUpdateFactory.newLatLng(cameraTarget),
                                        450
                                    )
                                }
                            }

                            return window
                        }
                    })
                }
                map.setOnMarkerClickListener { marker ->
                    if (!currentInteractive) {
                        true
                    } else {
                        val report = reportsByMarker[marker.id]
                        val overlapping = reportsByMarker.values.filter {
                            report != null && it.latitude == report.latitude &&
                                it.longitude == report.longitude
                        }
                        if (overlapping.size > 1) {
                            reportsAtLocation = overlapping
                            true
                        } else {
                            false
                        }
                    }
                }

                map.addOnMapClickListener {
                    selectedReportId = null
                    false
                }

                map.setStyle("https://tiles.openfreemap.org/styles/liberty") {
                    loadFailed = false
                    loadedMap = map
                }
            }
        }
    }

    var hasFramedReports by remember(mapView) { mutableStateOf(false) }
    LaunchedEffect(loadedMap, locatedReports, mapSize) {
        val map = loadedMap ?: return@LaunchedEffect

        if (mapSize.width <= 0 || mapSize.height <= 0) {
            return@LaunchedEffect
        }

        val reportIdToRestore = selectedReportId

        reportsAtLocation = emptyList()
        map.clear()
        reportsByMarker.clear()
        locatedReports.forEach { report ->
            val marker = map.addMarker(
                MarkerOptions().position(LatLng(report.latitude!!, report.longitude!!))
                    .title(report.title)
            )
            reportsByMarker[marker.id] = report
        }

        if (!hasFramedReports && locatedReports.isNotEmpty() &&
            mapSize.width > 0 && mapSize.height > 0
        ) {
            val positions = locatedReports.map { LatLng(it.latitude!!, it.longitude!!) }
                .distinctBy { it.latitude to it.longitude }
            if (interactive || positions.size == 1) {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(positions.first(), 14.0))
            } else {
                val bounds = LatLngBounds.Builder().includes(positions).build()
                val padding = minOf(
                    48 * context.resources.displayMetrics.density,
                    mapSize.width / 4f,
                    mapSize.height / 4f
                ).toInt()
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
            }
            hasFramedReports = true

            if (interactive && reportIdToRestore != null) {
                val selectedMarker = map.markers.firstOrNull { marker ->
                    reportsByMarker[marker.id]?.idLaporan == reportIdToRestore
                }

                if (selectedMarker != null) {
                    map.selectMarker(selectedMarker)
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
            loadedMap = null
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    Box(modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )
        if (loadFailed || locatedReports.isEmpty()) {
            Surface(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Text(
                    text = if (loadFailed) "Peta belum bisa dimuat. Periksa koneksi internet."
                        else "Belum ada laporan dengan lokasi.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else if (interactive && locatedReports.size < reports.size) {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Text(
                    "${reports.size - locatedReports.size} laporan belum memiliki koordinat valid.",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (reportsAtLocation.isNotEmpty()) {
        ModalBottomSheet(onDismissRequest = { reportsAtLocation = emptyList() }) {
            Text(
                "Laporan di lokasi ini",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge
            )
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp).padding(bottom = 24.dp)) {
                items(reportsAtLocation, key = { it.idLaporan }) { report ->
                    ListItem(
                        headlineContent = { Text(report.title) },
                        supportingContent = {
                            ReportUploadTimeText(report.createdAt, report.timestamp)
                        },
                        modifier = Modifier.clickable {
                            reportsAtLocation = emptyList()
                            val map = loadedMap
                            val marker = map?.markers?.firstOrNull {
                                reportsByMarker[it.id]?.idLaporan == report.idLaporan
                            }
                            if (map != null && marker != null) map.selectMarker(marker)
                        }
                    )
                }
            }
        }
    }
}
