package com.charan.officetracker.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.charan.officetracker.data.SettingsRepository
import com.charan.officetracker.notify.Reminders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Geofences don't survive a reboot or app update, so register the office geofence again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(context).settings.first()
                if (settings.autoMarkEnabled) OfficeGeofence.register(context, settings)
                // Moves users of older versions onto the new reminder schedule after an update.
                Reminders.sync(context, settings)
            } finally {
                pending.finish()
            }
        }
    }
}
