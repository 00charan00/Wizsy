package com.charan.wizsy.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.charan.wizsy.data.AutoBackup
import com.charan.wizsy.data.DriveSync
import com.charan.wizsy.data.SettingsRepository
import com.charan.wizsy.finance.notify.FinanceReminders
import com.charan.wizsy.notify.Reminders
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
                // WorkManager stores worker class names; re-enqueue so work queued by an older version
                // (e.g. before the package rename to Wizsy) points at the current classes.
                if (settings.autoBackupEnabled) AutoBackup.schedule(context, true)
                if (settings.driveAutoUpload) DriveSync.schedule(context, true)
                FinanceReminders.rescheduleIfScheduled(context)
            } finally {
                pending.finish()
            }
        }
    }
}
