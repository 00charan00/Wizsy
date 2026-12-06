package com.charan.wizsy.finance.sms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.ContextCompat
import com.charan.wizsy.finance.data.FinanceRepository
import com.charan.wizsy.finance.data.FinanceSettingsRepository
import com.charan.wizsy.finance.notify.FinanceReminders
import com.charan.wizsy.sync.DeviceRole
import com.charan.wizsy.sync.SyncStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receives incoming SMS (declared with android.permission.BROADCAST_SMS so only the system can deliver).
 * Messages are parsed on the device; nothing is sent anywhere. Detected transactions go to the review queue.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        // Multi-part SMS arrive as several PDUs from the same sender: join them.
        val bySender = messages.groupBy { it.originatingAddress.orEmpty() }
            .map { (sender, parts) -> Triple(sender, parts.joinToString("") { it.messageBody.orEmpty() }, parts.first().timestampMillis) }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!FinanceSettingsRepository(context).current().smsEnabled) return@launch
                // A companion device gets SMS transactions from the main phone via sync, never by itself.
                if (SyncStore.get(context).role.value == DeviceRole.COMPANION) return@launch
                val repo = FinanceRepository(context)
                var added = 0
                bySender.forEach { (sender, body, at) -> if (repo.ingestSms(sender, body, at) != null) added++ }
                if (added > 0) FinanceReminders.notifyPendingSms(context)
            } finally {
                pending.finish()
            }
        }
    }
}

/** One-off scan of the SMS inbox (READ_SMS) so recent transactions can be reviewed after enabling the feature. */
object SmsInboxScanner {
    fun hasReadPermission(context: Context) =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    fun hasReceivePermission(context: Context) =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED

    /** Returns how many new transactions were queued for review. Duplicates are skipped by hash. */
    suspend fun scan(context: Context, days: Int = 60): Int {
        if (!hasReadPermission(context)) return 0
        val since = System.currentTimeMillis() - days * 24L * 60 * 60 * 1000
        val repo = FinanceRepository(context)
        val rows = mutableListOf<Triple<String, String, Long>>()
        context.contentResolver.query(
            Uri.parse("content://sms/inbox"),
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            "${Telephony.Sms.DATE} >= ?", arrayOf(since.toString()), "${Telephony.Sms.DATE} ASC",
        )?.use { c ->
            while (c.moveToNext()) rows += Triple(c.getString(0).orEmpty(), c.getString(1).orEmpty(), c.getLong(2))
        }
        var added = 0
        rows.forEach { (sender, body, at) -> if (repo.ingestSms(sender, body, at) != null) added++ }
        return added
    }
}
