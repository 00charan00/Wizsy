package com.charan.officetracker.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.charan.officetracker.MainActivity
import com.charan.officetracker.R
import com.charan.officetracker.data.DayStatus
import com.charan.officetracker.data.label
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object Notifications {
    private const val CHANNEL_REMINDERS = "reminders"
    private const val CHANNEL_AUTO_MARK = "auto_mark"
    private const val CHANNEL_BACKUP = "backup"
    private const val CHANNEL_FINANCE = "finance"
    const val ID_MARK = 2
    const val ID_AUTO_MARK = 3
    const val ID_TOMORROW = 4
    const val ID_BACKUP = 5

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Hourly nudge; re-posting replaces the previous one, so they never stack up. */
    fun markToday(context: Context, date: LocalDate, planSummary: String?) = post(
        context, ID_MARK,
        builder(context, CHANNEL_REMINDERS, date)
            .setContentTitle("Where are you working today?")
            .setContentText(planSummary?.let { "Planned: $it. Tap to mark Office, WFH or Leave." } ?: "Tap to mark Office, WFH or Leave.")
            .setOnlyAlertOnce(true)
            .addAction(0, "Office", markIntent(context, date, DayStatus.OFFICE))
            .addAction(0, "WFH", markIntent(context, date, DayStatus.WFH))
            // Leave needs a leave type, so open the app on that day instead.
            .addAction(0, "Leave…", openAppIntent(context, date, requestCode = 30))
    )

    fun tomorrowPlan(context: Context, date: LocalDate, summary: String) = post(
        context, ID_TOMORROW,
        builder(context, CHANNEL_REMINDERS, date)
            .setContentTitle("Tomorrow (${date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))})")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
    )

    fun autoMarked(context: Context, status: DayStatus) = post(
        context, ID_AUTO_MARK,
        builder(context, CHANNEL_AUTO_MARK, null)
            .setContentTitle("Marked today as ${status.label()}")
            .setContentText(
                when (status) {
                    DayStatus.OFFICE -> "You were at your office location. Open the app to change it."
                    DayStatus.HOLIDAY_WORK -> "You were at the office on a holiday. Open the app to change it."
                    else -> "You were at home during the working day. Open the app to change it."
                }
            )
    )

    fun backupFailed(context: Context, reason: String) = post(
        context, ID_BACKUP,
        builder(context, CHANNEL_BACKUP, null)
            .setContentTitle("Monthly backup failed")
            .setContentText("Open Money → Backup & Restore. Older backups are untouched.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$reason\nOpen Money → Backup & Restore to fix it. Older backups are untouched."))
    )

    fun backupSucceeded(context: Context, fileName: String) = post(
        context, ID_BACKUP,
        builder(context, CHANNEL_BACKUP, null)
            .setContentTitle("Monthly backup saved")
            .setContentText("$fileName — verified")
    )

    /** Finance reminders (payments, cards, deposits, low balance, SMS to review). Grouped by a stable [id] per kind. */
    fun finance(context: Context, id: Int, title: String, text: String) = post(
        context, id,
        builder(context, CHANNEL_FINANCE, null)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setOnlyAlertOnce(true)
    )

    @SuppressLint("MissingPermission") // checked by canPost
    private fun post(context: Context, id: Int, builder: NotificationCompat.Builder) {
        if (!canPost(context)) return
        createChannels(context)
        NotificationManagerCompat.from(context).notify(id, builder.build())
    }

    private fun builder(context: Context, channel: String, date: LocalDate?) = NotificationCompat.Builder(context, channel)
        .setSmallIcon(R.drawable.ic_notification)
        .setColor(0xFF5B3FF5.toInt())
        .setAutoCancel(true)
        .setContentIntent(openAppIntent(context, date, requestCode = 0))

    /** Opens the app; with a [date], jumps to that day's marking sheet. */
    private fun openAppIntent(context: Context, date: LocalDate?, requestCode: Int): PendingIntent = PendingIntent.getActivity(
        context, requestCode,
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply { if (date != null) putExtra(MainActivity.EXTRA_MARK_DATE, date.toString()) },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun markIntent(context: Context, date: LocalDate, status: DayStatus): PendingIntent = PendingIntent.getBroadcast(
        context,
        status.ordinal + 100, // distinct request code per action
        Intent(context, MarkDayReceiver::class.java)
            .putExtra(MarkDayReceiver.EXTRA_DATE, date.toString())
            .putExtra(MarkDayReceiver.EXTRA_STATUS, status.name),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_REMINDERS, "Reminders", NotificationManager.IMPORTANCE_DEFAULT))
        manager.createNotificationChannel(NotificationChannel(CHANNEL_AUTO_MARK, "Auto-marked days", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel(CHANNEL_BACKUP, "Backups", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel(CHANNEL_FINANCE, "Money reminders", NotificationManager.IMPORTANCE_DEFAULT))
    }
}
