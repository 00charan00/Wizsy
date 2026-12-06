package com.charan.officetracker.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.charan.officetracker.data.DayStatus
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Marks today as Office after dwelling at the office (unless already marked by you). */
class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError() || event.geofenceTransition != Geofence.GEOFENCE_TRANSITION_DWELL) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AutoMark.mark(context, LocalDate.now(), DayStatus.OFFICE)
            } finally {
                pending.finish()
            }
        }
    }
}
