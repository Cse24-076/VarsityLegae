package com.example.varsitylegae.ui

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class LocationHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        val cts = CancellationTokenSource()
        return try {
            withTimeoutOrNull(5000) {
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cts.token
                ).await()
            }
        } catch (e: Exception) {
            Log.e("LocationHelper", "Error getting location", e)
            null
        } finally {
            cts.cancel()
        }
    }

    suspend fun getAddressFromLocation(latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) {
            Log.w("LocationHelper", "Geocoder service is not available on this device")
            return null
        }

        return withContext(Dispatchers.IO) {
            withTimeoutOrNull(8000) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        suspendCancellableCoroutine { continuation ->
                            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                                if (continuation.isActive) {
                                    continuation.resume(addresses.firstOrNull()?.getAddressLine(0))
                                }
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                        addresses?.firstOrNull()?.getAddressLine(0)
                    }
                } catch (e: Exception) {
                    Log.e("LocationHelper", "Error geocoding address", e)
                    null
                }
            }
        }
    }
}
