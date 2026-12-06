package com.charan.officetracker.notify

import android.content.Context
import androidx.work.*
import com.charan.officetracker.data.*
import com.charan.officetracker.location.AutoMark
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Background work:
 * - Hourly (9 AM–9 PM): if today isn't marked, try location auto-mark, then remind to mark it.
 * - 9:30 PM: tomorrow's plan.
 */
object Reminders {
    private const val HOURLY = "hourly_mark"
    private const val TOMORROW = "tomorrow_plan"
    private val LEGACY = listOf("reminder_morning", "reminder_evening")
    private val TOMORROW_TIME: LocalTime = LocalTime.of(21, 30)
    private const val FIRST_HOUR = 9
    private const val LAST_HOUR = 21

    /** Brings scheduled work in line with [settings]. Safe to call repeatedly. */
    fun sync(context: Context, settings: AppSettings) {
        val workManager = WorkManager.getInstance(context)
        LEGACY.forEach { workManager.cancelUniqueWork(it) }

        // The hourly job also drives home/office location checks, so keep it while auto-mark is on.
        if (settings.remindersEnabled || settings.autoMarkEnabled) {
            workManager.enqueueUniquePeriodicWork(
                HOURLY, ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<HourlyWorker>(1, TimeUnit.HOURS).build(),
            )
        } else workManager.cancelUniqueWork(HOURLY)

        if (settings.remindersEnabled) {
            workManager.enqueueUniquePeriodicWork(
                TOMORROW, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                PeriodicWorkRequestBuilder<TomorrowWorker>(1, TimeUnit.DAYS)
                    .setInitialDelay(delayUntil(TOMORROW_TIME).toMillis(), TimeUnit.MILLISECONDS)
                    .build(),
            )
        } else workManager.cancelUniqueWork(TOMORROW)
    }

    private fun delayUntil(time: LocalTime): Duration {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(time)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next)
    }

    /** "Mandatory office · Prod deployment", or null when nothing is planned. */
    fun planSummary(day: DayEntity?): String? {
        if (day == null) return null
        val parts = buildList {
            day.dayPlan()?.let { add(it.label()) }
            if (day.prodSupport) add("Prod issue support")
            if (day.prodDeployment) add("Prod deployment")
        }
        return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
    }

    /**
     * A day worth nagging about: Mon–Fri and not a planned holiday. Weekends/holidays are skipped even with prod
     * tags — working then is optional and recorded as Holiday work from the calendar.
     */
    fun isWorkingDay(date: LocalDate, day: DayEntity?): Boolean = !isHolidayDate(date, day)

    class HourlyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val now = LocalDateTime.now()
            if (now.hour !in FIRST_HOUR..LAST_HOUR) return Result.success()
            val today = now.toLocalDate()
            val dao = TrackerDatabase.get(applicationContext).dao()
            val settings = SettingsRepository(applicationContext).settings.first()
            var day = dao.day(today.toString())
            if (!isWorkingDay(today, day) || day?.status != null) return Result.success()

            if (settings.autoMarkEnabled) {
                AutoMark.checkCurrentLocation(applicationContext, settings, today, now.hour)
                day = dao.day(today.toString())
            }
            if (settings.remindersEnabled && day?.status == null) {
                Notifications.markToday(applicationContext, today, planSummary(day))
            }
            return Result.success()
        }
    }

    class TomorrowWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val tomorrow = LocalDate.now().plusDays(1)
            val day = TrackerDatabase.get(applicationContext).dao().day(tomorrow.toString())
            planSummary(day)?.let { Notifications.tomorrowPlan(applicationContext, tomorrow, it) }
            return Result.success()
        }
    }
}
