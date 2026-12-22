package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class CapturedLocation(
  val latitude: Double,
  val longitude: Double,
  val readableAddress: String,
)

sealed interface LocationFetchResult {
  data class Success(val location: CapturedLocation) : LocationFetchResult
  data object PermissionDenied : LocationFetchResult
  data object ProviderDisabled : LocationFetchResult
  data object Unavailable : LocationFetchResult
}

object LocationHelper {

  fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  suspend fun fetchCurrentLocation(context: Context): LocationFetchResult {
    if (!hasLocationPermission(context)) return LocationFetchResult.PermissionDenied

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      ?: return LocationFetchResult.Unavailable

    val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
    val netEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
    if (!gpsEnabled && !netEnabled) return LocationFetchResult.ProviderDisabled

    val provider = when {
      gpsEnabled -> LocationManager.GPS_PROVIDER
      else -> LocationManager.NETWORK_PROVIDER
    }

    val freshLocation: Location? = withTimeoutOrNull(8_000L) {
      suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          val signal = CancellationSignal()
          cont.invokeOnCancellation { signal.cancel() }
          runCatching {
            manager.getCurrentLocation(
              provider,
              signal,
              context.mainExecutor,
            ) { loc ->
              if (cont.isActive) cont.resume(loc)
            }
          }.onFailure {
            if (cont.isActive) cont.resume(null)
          }
        } else {
          val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
              manager.removeUpdates(this)
              if (cont.isActive) cont.resume(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
          }
          cont.invokeOnCancellation {
            runCatching { manager.removeUpdates(listener) }
          }
          runCatching {
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
          }.onFailure {
            if (cont.isActive) cont.resume(null)
          }
        }
      }
    }

    val location = freshLocation ?: findBestLastKnownLocation(manager)
      ?: return LocationFetchResult.Unavailable

    val addressText = reverseGeocode(context, location.latitude, location.longitude)
    return LocationFetchResult.Success(
      CapturedLocation(
        latitude = location.latitude,
        longitude = location.longitude,
        readableAddress = addressText,
      )
    )
  }

  @SuppressLint("MissingPermission")
  private fun findBestLastKnownLocation(manager: LocationManager): Location? {
    val candidates = listOf(
      LocationManager.GPS_PROVIDER,
      LocationManager.NETWORK_PROVIDER,
      LocationManager.PASSIVE_PROVIDER,
    ).mapNotNull { provider ->
      runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
    }
    return candidates.maxByOrNull { it.time }
  }

  private suspend fun reverseGeocode(
    context: Context,
    lat: Double,
    lng: Double,
  ): String = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext formatCoords(lat, lng)
    runCatching {
      val geocoder = Geocoder(context, Locale.getDefault())
      @Suppress("DEPRECATION")
      val results = geocoder.getFromLocation(lat, lng, 1)
      val addr = results?.firstOrNull()
      if (addr != null) {
        buildList {
          addr.subLocality?.let(::add)
          addr.thoroughfare?.let(::add)
          addr.locality?.let(::add)
          addr.adminArea?.let(::add)
        }.distinct().joinToString(", ").ifBlank {
          addr.getAddressLine(0) ?: formatCoords(lat, lng)
        }
      } else {
        formatCoords(lat, lng)
      }
    }.getOrDefault(formatCoords(lat, lng))
  }

  fun formatCoords(lat: Double, lng: Double): String =
    String.format(Locale.US, "%.5f, %.5f", lat, lng)

  fun openLocationInMaps(
    context: Context,
    latitude: Double?,
    longitude: Double?,
    address: String,
    label: String,
  ): Boolean {
    val uri = if (latitude != null && longitude != null) {
      val encodedLabel = Uri.encode(label)
      Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
    } else {
      Uri.parse("geo:0,0?q=${Uri.encode(address)}")
    }
    val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching {
      if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
        true
      } else {
        val webUri = if (latitude != null && longitude != null) {
          Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        } else {
          Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(address)}")
        }
        context.startActivity(
          Intent(Intent.ACTION_VIEW, webUri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        )
        true
      }
    }.getOrDefault(false)
  }

  fun shareLocationSummary(
    context: Context,
    orderCode: String,
    address: String,
    landmark: String,
    phone: String,
    latitude: Double?,
    longitude: Double?,
  ) {
    val coordsLine = if (latitude != null && longitude != null) {
      "\nGPS: https://maps.google.com/?q=$latitude,$longitude"
    } else {
      ""
    }
    val text = buildString {
      append("DealBazar Delivery ($orderCode)\n")
      append("Address: $address")
      if (landmark.isNotBlank()) append("\nLandmark: $landmark")
      if (phone.isNotBlank()) append("\nPhone: $phone")
      append(coordsLine)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
      context.startActivity(Intent.createChooser(intent, "Send delivery location"))
    }
  }

  fun dialBuyer(context: Context, phone: String) {
    if (phone.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
  }
}
