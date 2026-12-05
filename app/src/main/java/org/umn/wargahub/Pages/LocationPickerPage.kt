package org.umn.wargahub.Pages

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.umn.wargahub.data.ReportLocationResolver
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.umn.wargahub.util.awaitDeviceLocation
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerPage(
    initialLatitude: Double?,
    initialLongitude: Double?,
    onBackClick: () -> Unit,
    onConfirm: (name: String, latitude: Double, longitude: Double) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedLatitude by rememberSaveable {
        mutableStateOf(initialLatitude)
    }
    var selectedLongitude by rememberSaveable {
        mutableStateOf(initialLongitude)
    }
    var locationName by rememberSaveable {
        mutableStateOf("")
    }
    var isResolving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var isLocating by remember { mutableStateOf(false) }
    var gpsError by remember { mutableStateOf<String?>(null) }
    var resolvedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    var mapController by remember {
        mutableStateOf<MapLibreMap?>(null)
    }
    var selectedMarker by remember {
        mutableStateOf<Marker?>(null)
    }
    fun selectMapPoint(point: LatLng, moveCamera: Boolean = false) {
        val map = mapController ?: return
        val marker = selectedMarker

        if (marker == null) {
            selectedMarker = map.addMarker(MarkerOptions().position(point))
        } else {
            marker.position = point
        }

        if (selectedLatitude != point.latitude || selectedLongitude != point.longitude) {
            locationName = ""
            resolvedPoint = null
            selectedLatitude = point.latitude
            selectedLongitude = point.longitude
        }

        if (moveCamera) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(point, 16.0))
        }
    }

    fun locateDevice() {
        if (isLocating || mapController == null) return

        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            gpsError = "Izinkan lokasi presisi untuk mengambil lokasi HP."
            return
        }

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            gpsError = "Layanan lokasi tidak tersedia."
            return
        }

        isLocating = true
        gpsError = null
        scope.launch {
            try {
                val providers = listOf(
                    LocationManager.GPS_PROVIDER,
                    LocationManager.NETWORK_PROVIDER
                ).filter { manager.isProviderEnabled(it) }

                if (providers.isEmpty()) {
                    gpsError = "Aktifkan layanan lokasi HP terlebih dahulu."
                    return@launch
                }

                val location = withTimeoutOrNull(20_000L) {
                    awaitDeviceLocation(manager, providers)
                }
                if (location == null) {
                    gpsError = "Lokasi belum ditemukan. Coba lagi."
                } else {
                    selectMapPoint(LatLng(location.latitude, location.longitude), moveCamera = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                gpsError = "Izin lokasi berubah. Izinkan lalu coba lagi."
            } catch (_: Exception) {
                gpsError = "Gagal mengambil lokasi. Coba lagi."
            } finally {
                isLocating = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            locateDevice()
        } else {
            gpsError = "Izinkan lokasi presisi untuk mengambil lokasi HP."
        }
    }

    LaunchedEffect(selectedLatitude, selectedLongitude) {
        locationName = ""
        resolvedPoint = null
        val lat = selectedLatitude
        val lng = selectedLongitude
        if (lat == null || lng == null) return@LaunchedEffect

        isResolving = true
        try {
            locationName = ReportLocationResolver.resolve(
                context.applicationContext, lat, lng
            ).orEmpty()
            resolvedPoint = lat to lng
        } finally {
            isResolving = false
        }
    }

    val mapView = remember(context) {
        MapLibre.getInstance(context)

        MapView(context).apply {
            onCreate(null)

            getMapAsync { map ->
                val lat = selectedLatitude
                val lng = selectedLongitude

                val startingPosition = if (lat != null && lng != null) {
                    LatLng(lat, lng)
                } else {
                    LatLng(-6.200000, 106.816666)
                }

                map.cameraPosition = CameraPosition.Builder()
                    .target(startingPosition)
                    .zoom(if (lat != null && lng != null) 16.0 else 11.0)
                    .build()

                map.setStyle(
                    "https://tiles.openfreemap.org/styles/liberty"
                ) {
                    mapController = map

                    if (lat != null && lng != null) {
                        selectedMarker = map.addMarker(
                            MarkerOptions().position(LatLng(lat, lng))
                        )
                    }

                    map.addOnMapClickListener { point ->
                        if (!isLocating) {
                            gpsError = null
                            selectMapPoint(point)
                        }
                        true
                    }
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

    val hasSelectedPoint =
        selectedLatitude != null && selectedLongitude != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pilih lokasi kejadian") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ketuk peta untuk menentukan lokasi kejadian.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = locationName,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Lokasi terpilih") },
                        placeholder = {
                            Text("Pilih titik di peta")
                        },
                        supportingText = {
                            if (isResolving) {
                                Text("Mencari nama wilayah…")
                            } else if (
                                hasSelectedPoint && locationName.isBlank()
                            ) {
                                Text(
                                    "Nama wilayah belum tersedia. " +
                                        "Titik yang dipilih tetap dapat disimpan."
                                )
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        maxLines = 3
                    )

                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                locateDevice()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        enabled = mapController != null && !isLocating && !isResolving,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(if (isLocating) "Mencari lokasi…" else "Lokasi saya")
                    }

                    gpsError?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            val lat = selectedLatitude
                            val lng = selectedLongitude

                            if (lat != null && lng != null) {
                                onConfirm(
                                    locationName.trim().ifBlank { "Lokasi dipilih di peta" },
                                    lat,
                                    lng
                                )
                            }
                        },
                        enabled = hasSelectedPoint && !isResolving && !isLocating &&
                            resolvedPoint == (selectedLatitude to selectedLongitude),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text("Gunakan lokasi ini")
                    }
                }
            }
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