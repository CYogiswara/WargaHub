package org.umn.wargahub.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.umn.wargahub.data.ReportLocationResolver
import kotlin.coroutines.resume
import android.os.SystemClock
import kotlin.coroutines.resumeWithException

@Composable
fun IncidentLocationSelector(
    locationValue: String,
    onLocationChanged: (
        locationString: String,
        lat: Double?,
        lng: Double?,
        roadName: String?
    ) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
    onPickLocation: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnLocationChanged by rememberUpdatedState(onLocationChanged)

    var isLocating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    fun fetchCurrentLocation() {
        if (isLocating) return

        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            locationError = "Izinkan lokasi presisi untuk mengambil lokasi HP."
            return
        }

        val manager = context.getSystemService(
            Context.LOCATION_SERVICE
        ) as? LocationManager

        if (manager == null) {
            locationError = "Layanan lokasi tidak tersedia."
            return
        }

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER
        ).filter { manager.isProviderEnabled(it) }

        if (providers.isEmpty()) {
            locationError = "Aktifkan layanan lokasi HP terlebih dahulu."
            return
        }

        isLocating = true
        locationError = null

        scope.launch {
            try {
                val location = withTimeoutOrNull(12_000L) {
                    awaitDeviceLocation(manager, providers)
                }

                if (location == null) {
                    locationError = "Lokasi belum ditemukan. Coba lagi."
                    return@launch
                }

                val name = ReportLocationResolver.resolve(
                    context = context.applicationContext,
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                currentOnLocationChanged(
                    name?.takeIf { it.isNotBlank() } ?: "Lokasi perangkat",
                    location.latitude,
                    location.longitude,
                    name
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                locationError = "Izin lokasi berubah. Izinkan lalu coba lagi."
            } catch (_: Exception) {
                locationError = "Gagal mengambil lokasi. Coba lagi."
            } finally {
                isLocating = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            fetchCurrentLocation()
        } else {
            locationError = "Izinkan lokasi presisi untuk mengambil lokasi HP."
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = locationValue,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    when {
                        isLocating -> "Mencari lokasi…"
                        else -> "Pilih lokasi kejadian"
                    }
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null
                )
            },
            isError = errorMessage != null || locationError != null,
            supportingText = {
                val message = errorMessage ?: locationError

                if (message != null) {
                    Text(message)
                }
            },
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    if (granted) {
                        fetchCurrentLocation()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                enabled = !isLocating,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                if (isLocating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(if (isLocating) "Mencari…" else "Lokasi saya")
            }

            OutlinedButton(
                onClick = { onPickLocation?.invoke() },
                enabled = !isLocating && onPickLocation != null,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("Pilih di peta")
            }
        }
    }
}

@SuppressLint("MissingPermission")
internal suspend fun awaitDeviceLocation(
    manager: LocationManager,
    providers: List<String>
): Location? {
    val now = SystemClock.elapsedRealtimeNanos()

    val recentLocation = providers
        .mapNotNull { manager.getLastKnownLocation(it) }
        .filter {
            val age = now - it.elapsedRealtimeNanos
            age in 0L..60_000_000_000L
        }
        .maxByOrNull { it.elapsedRealtimeNanos }

    if (recentLocation != null) {
        return recentLocation
    }

    return suspendCancellableCoroutine { continuation ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                manager.removeUpdates(this)

                if (continuation.isActive) {
                    continuation.resume(location)
                }
            }

            override fun onProviderDisabled(provider: String) {
                // Provider lainnya masih dapat memberikan lokasi.
            }
        }

        continuation.invokeOnCancellation {
            try {
                manager.removeUpdates(listener)
            } catch (_: SecurityException) {
                // Izin mungkin sudah dicabut.
            }
        }

        try {
            providers.forEach { provider ->
                manager.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
            }
        } catch (e: Exception) {
            runCatching { manager.removeUpdates(listener) }

            if (continuation.isActive) {
                continuation.resumeWithException(e)
            }
        }
    }
}