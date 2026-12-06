package com.charan.officetracker.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.charan.officetracker.data.DayStatus
import com.charan.officetracker.data.TrackerDatabase
import com.charan.officetracker.data.updateDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Handles the Office / WFH buttons on the "mark today" reminder. */
class MarkDayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val date = intent.getStringExtra(EXTRA_DATE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return
        val status = intent.getStringExtra(EXTRA_STATUS)?.let { s -> DayStatus.entries.firstOrNull { it.name == s } } ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TrackerDatabase.get(context).updateDay(date) { it.copy(status = status.name, leaveType = null, autoMarked = false) }
                NotificationManagerCompat.from(context).cancel(Notifications.ID_MARK)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_DATE = "date"
        const val EXTRA_STATUS = "status"
    }
}
