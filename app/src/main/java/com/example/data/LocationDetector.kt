package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import com.example.domain.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

object LocationDetector {

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): CityLocation? = withContext(Dispatchers.IO) {
        val location = fetchBestCoordinate(context) ?: return@withContext null
        val lat = location.latitude
        val lon = location.longitude
        val nearest = WorldCitiesCatalog.findNearest(lat, lon)

        val address = reverseGeocode(context, lat, lon)
        val cityName = address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: nearest.city
        val countryName = address?.countryName ?: nearest.country

        val tzId = TimeZone.getDefault().id

        CityLocation(
            id = "auto_${lat}_${lon}",
            city = cityName,
            country = countryName,
            latitude = lat,
            longitude = lon,
            timeZoneId = tzId,
            isAutoDetected = true
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchBestCoordinate(context: Context): Location? {
        val fused = withTimeoutOrNull(4500L) {
            suspendCancellableCoroutine<Location?> { cont ->
                runCatching {
                    val client = LocationServices.getFusedLocationProviderClient(context)
                    val cts = CancellationTokenSource()
                    cont.invokeOnCancellation { cts.cancel() }
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                        .addOnSuccessListener { loc ->
                            if (loc != null) {
                                if (cont.isActive) cont.resume(loc)
                            } else {
                                client.lastLocation
                                    .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                            }
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        if (fused != null) return fused

        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        }.getOrNull()
    }

    private suspend fun reverseGeocode(context: Context, lat: Double, lon: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(2500L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
        }
    }
}
