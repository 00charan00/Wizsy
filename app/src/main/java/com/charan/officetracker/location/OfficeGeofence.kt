package com.charan.officetracker.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.charan.officetracker.data.AppSettings
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Task

/** A single geofence around the office; dwelling inside it marks today as an office day. */
object OfficeGeofence {
    private const val ID = "office"
    private const val DWELL_MS = 10 * 60 * 1000 // ignore brief drive-bys

    fun hasForegroundPermission(context: Context) = granted(context, Manifest.permission.ACCESS_FINE_LOCATION)

    fun hasBackgroundPermission(context: Context) =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || granted(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION)

    /** Returns null when permissions are missing, otherwise the Play services task. */
    @SuppressLint("MissingPermission") // checked above
    fun register(context: Context, settings: AppSettings): Task<Void>? {
        val lat = settings.officeLatitude ?: return null
        val lng = settings.officeLongitude ?: return null
        if (!hasForegroundPermission(context) || !hasBackgroundPermission(context)) return null
        val geofence = Geofence.Builder()
            .setRequestId(ID)
            .setCircularRegion(lat, lng, settings.officeRadiusMeters.toFloat())
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_DWELL)
            .setLoiteringDelay(DWELL_MS)
            .build()
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_DWELL)
            .addGeofence(geofence)
            .build()
        return LocationServices.getGeofencingClient(context).addGeofences(request, pendingIntent(context))
    }

    fun unregister(context: Context) {
        LocationServices.getGeofencingClient(context).removeGeofences(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 0,
        Intent(context, GeofenceReceiver::class.java),
        // Play services fills in the transition extras, so the intent must be mutable.
        PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0),
    )

    private fun granted(context: Context, permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
