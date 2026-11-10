package org.umn.wargahub.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale


//TODO: nanti tambahin opsi biar bisa lgsg tambahin di interactive map (kalo memungkinkan)
fun fetchRoadName(context: Context, latitude: Double, longitude: Double): String? {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.thoroughfare ?: address.subThoroughfare ?: address.subLocality ?: address.getAddressLine(0)
            } else null
        } else {
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.thoroughfare ?: address.subThoroughfare ?: address.subLocality ?: address.getAddressLine(0)
            } else null
        }
    } catch (e: Exception) {
        null
    }
}

@Composable
fun IncidentLocationSelector(
    locationValue: String,
    onLocationChanged: (locationString: String, lat: Double?, lng: Double?, roadName: String?) -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLocating by remember { mutableStateOf(false) }
    var locationPermissionError by remember { mutableStateOf<String?>(null) }
    var detectedRoadName by remember { mutableStateOf<String?>(null) }

    fun processLocation(loc: Location) {
        val lat = loc.latitude
        val lng = loc.longitude
        val formattedCoords = String.format(Locale.US, "%.6f, %.6f", lat, lng)
        val road = fetchRoadName(context, lat, lng)

        detectedRoadName = road
        onLocationChanged(formattedCoords, lat, lng, road)
        isLocating = false
    }

    fun fetchCurrentLocation() {
        val hasFinePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFinePermission) {
            locationPermissionError = "wargaHub needs your precise device location permission"
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            locationPermissionError = "Location service is unavailable on this device"
            return
        }

        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            locationPermissionError = "Please turn on GPS / Location Services on your device"
            return
        }

        isLocating = true
        locationPermissionError = null

        // Try last known location first if available and recent
        var lastKnown: Location? = null
        if (isGpsEnabled) {
            lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        }
        if (lastKnown == null && isNetworkEnabled) {
            lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        }

        if (lastKnown != null && (System.currentTimeMillis() - lastKnown.time) < 60_000) {
            processLocation(lastKnown)
            return
        }

        // Request single location update via LocationManager
        val provider = if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager.removeUpdates(this)
                processLocation(location)
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            locationManager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())

            // Timeout safety (10 seconds)
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    locationManager.removeUpdates(listener)
                } catch (_: Exception) {}
                if (isLocating) {
                    if (lastKnown != null) {
                        processLocation(lastKnown)
                    } else {
                        locationPermissionError = "Unable to fetch current GPS fix. Please try again."
                        isLocating = false
                    }
                }
            }, 10_000L)
        } catch (e: SecurityException) {
            locationPermissionError = "wargaHub needs your precise device location permission"
            isLocating = false
        } catch (e: Exception) {
            locationPermissionError = "Failed to obtain GPS location"
            isLocating = false
        }
    }

    // Permission launcher for Precise Location ONLY (ACCESS_FINE_LOCATION)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            locationPermissionError = null
            fetchCurrentLocation()
        } else {
            locationPermissionError = "wargaHub needs your precise device location permission"
        }
    }

    fun onLocationButtonClicked() {
        val hasFinePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFinePermission) {
            fetchCurrentLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = locationValue,
                onValueChange = { /* Disabled / Read-only: cannot be written manually */ },
                readOnly = true,
                placeholder = {
                    Text(
                        text = if (isLocating) "Fetching GPS coordinates..." else "Tap button to detect location...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                },
                isError = errorMessage != null || locationPermissionError != null,
                supportingText = (errorMessage ?: locationPermissionError)?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    errorBorderColor = MaterialTheme.colorScheme.error
                ),
                singleLine = true
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.shapes.medium
                    )
                    .clickable(enabled = !isLocating) { onLocationButtonClicked() },
                contentAlignment = Alignment.Center
            ) {
                if (isLocating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Detect Precise GPS Location",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Show Road Name text below input field if available
        if (!detectedRoadName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Road: $detectedRoadName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
