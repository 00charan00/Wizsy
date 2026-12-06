package com.charan.officetracker.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.charan.officetracker.data.AppSettings
import com.charan.officetracker.data.DayStatus
import com.charan.officetracker.data.TrackerDatabase
import com.charan.officetracker.data.dayStatus
import com.charan.officetracker.data.isHolidayDate
import com.charan.officetracker.data.updateDay
import com.charan.officetracker.notify.Notifications
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.LocalDate
import kotlin.coroutines.resume

/**
 * Location-based marking.
 * - Office: geofence (instant, ~10 min dwell) or the hourly check → Office. Overrides an earlier auto-WFH.
 * - Home: hourly check from [HOME_FROM_HOUR] → WFH, only if today isn't marked yet.
 */
object AutoMark {
    /** Don't call it WFH before midday; people are often still at home before commuting. */
    private const val HOME_FROM_HOUR = 12

    suspend fun checkCurrentLocation(context: Context, settings: AppSettings, today: LocalDate, hour: Int) {
        if (!OfficeGeofence.hasForegroundPermission(context) || !OfficeGeofence.hasBackgroundPermission(context)) return
        val location = currentLocation(context) ?: return
        when {
            settings.hasOffice && location.within(settings.officeLatitude!!, settings.officeLongitude!!, settings.officeRadiusMeters) ->
                mark(context, today, DayStatus.OFFICE)
            settings.hasHome && hour >= HOME_FROM_HOUR && location.within(settings.homeLatitude!!, settings.homeLongitude!!, settings.officeRadiusMeters) ->
                mark(context, today, DayStatus.WFH)
        }
    }

    /** Marks [date] unless the user already marked it; an auto-WFH may be upgraded to Office. */
    suspend fun mark(context: Context, date: LocalDate, status: DayStatus) {
        var changed = false
        var applied = status
        TrackerDatabase.get(context).updateDay(date) { day ->
            // Going to the office on a weekend/holiday is Holiday work, not an office day.
            applied = if (status == DayStatus.OFFICE && isHolidayDate(date, day)) DayStatus.HOLIDAY_WORK else status
            val canOverride = day.status == null ||
                (day.autoMarked && day.dayStatus() == DayStatus.WFH && applied == DayStatus.OFFICE)
            if (canOverride) {
                changed = true
                day.copy(status = applied.name, leaveType = null, autoMarked = true)
            } else day
        }
        if (changed) Notifications.autoMarked(context, applied)
    }

    /** One-off, low-power fix (Wi-Fi / cell); no continuous GPS. */
    @SuppressLint("MissingPermission") // checked by caller
    private suspend fun currentLocation(context: Context): Location? = suspendCancellableCoroutine { cont ->
        val cancel = CancellationTokenSource()
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancel.token)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
        cont.invokeOnCancellation { cancel.cancel() }
    }

    private fun Location.within(lat: Double, lng: Double, radiusMeters: Int): Boolean {
        val result = FloatArray(1)
        Location.distanceBetween(latitude, longitude, lat, lng, result)
        return result[0] <= radiusMeters + accuracy.coerceAtMost(150f)
    }
}
