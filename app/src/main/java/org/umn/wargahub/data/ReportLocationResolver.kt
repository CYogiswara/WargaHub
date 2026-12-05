package org.umn.wargahub.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.LruCache
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Resolves report coordinates and shares successful results across screens. */
object ReportLocationResolver {
    private data class LocationKey(
        val latitude: Double,
        val longitude: Double,
        val languageTag: String
    )

    private val cache = LruCache<LocationKey, String>(256)
    private val mutex = Mutex()

    suspend fun resolve(
        context: Context,
        latitude: Double?,
        longitude: Double?,
        locale: Locale = Locale.getDefault()
    ): String? {
        if (latitude == null || longitude == null ||
            !latitude.isFinite() || !longitude.isFinite() ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) return null

        val key = LocationKey(latitude, longitude, locale.toLanguageTag())
        cache.get(key)?.let { return it }

        return withTimeoutOrNull(8_000L) {
            mutex.withLock {
                cache.get(key)?.let { return@withLock it }
                if (!Geocoder.isPresent()) return@withLock null

                val address = try {
                    findAddress(Geocoder(context.applicationContext, locale), latitude, longitude)
                } catch (_: IOException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }

                val areaName = address?.let {
                    listOfNotNull(it.subLocality, it.locality, it.subAdminArea, it.adminArea)
                        .filter(String::isNotBlank)
                        .distinct()
                        .take(3)
                        .joinToString(", ")
                        .takeIf(String::isNotBlank)
                }
                if (areaName != null) cache.put(key, areaName)
                areaName
            }
        }
    }

    private suspend fun findAddress(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double
    ): Address? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (continuation.isActive) continuation.resume(addresses.firstOrNull())
                    }

                    override fun onError(errorMessage: String?) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                })
            }
        }

        return withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }
    }
}
