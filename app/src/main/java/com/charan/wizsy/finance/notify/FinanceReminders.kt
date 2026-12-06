package com.charan.wizsy.finance.notify

import android.content.Context
import androidx.work.*
import com.charan.wizsy.finance.data.FinanceDatabase
import com.charan.wizsy.finance.data.FinanceRepository
import com.charan.wizsy.finance.data.FinanceSettingsRepository
import com.charan.wizsy.finance.domain.*
import com.charan.wizsy.finance.model.*
import com.charan.wizsy.notify.Notifications
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Daily local reminders for the finance module. Everything is computed on the device. */
object FinanceReminders {
    private const val WORK = "finance_reminders"
    private const val ID_PAYMENTS = 101
    private const val ID_CARDS = 102
    private const val ID_UTIL = 103
    private const val ID_RD = 104
    private const val ID_FD = 105
    private const val ID_LOW = 106
    private const val ID_SMS = 107

    /** Re-enqueues only if the user already has finance reminders (after an update renamed the worker class). Blocking. */
    fun rescheduleIfScheduled(context: Context) {
        val existing = runCatching { WorkManager.getInstance(context).getWorkInfosForUniqueWork(WORK).get() }.getOrNull().orEmpty()
        if (existing.any { !it.state.isFinished }) schedule(context)
    }

    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            // UPDATE (not KEEP) so a renamed worker class replaces work enqueued by an older version.
            WORK, ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<Worker>(1, TimeUnit.DAYS).build(),
        )
    }

    suspend fun notifyPendingSms(context: Context) {
        if (!FinanceSettingsRepository(context).current().notifySms) return
        // Pending SMS synced from the main phone are reviewed there, not on a companion.
        if (com.charan.wizsy.sync.SyncStore.get(context).role.value == com.charan.wizsy.sync.DeviceRole.COMPANION) return
        val count = FinanceDatabase.get(context).dao().pendingSmsCount()
        if (count > 0) Notifications.finance(context, ID_SMS, "$count bank transaction${if (count == 1) "" else "s"} to review",
            "Open Money → SMS Inbox to confirm. Pending items don't change your balances until you confirm them.")
    }

    suspend fun runChecks(context: Context, today: LocalDate = LocalDate.now()) {
        val settings = FinanceSettingsRepository(context).current()
        val repo = FinanceRepository(context)
        val s = repo.snapshot.first()
        repo.snapshotNetWorth(s)
        val window = DateRange(today, today.plusDays(settings.reminderDays.toLong()))
        val events = Ledger.events(s, DateRange(today.minusDays(10), window.end), today)

        if (settings.notifyPayments) {
            val due = events.filter { it.kind == EventKind.PAYMENT && (it.status == EventStatus.OVERDUE || it.date in window) }
            if (due.isNotEmpty()) Notifications.finance(context, ID_PAYMENTS, "Upcoming payments",
                due.joinToString("\n") { "${it.title} · ${it.amount?.let(Money::format) ?: ""} · ${if (it.status == EventStatus.OVERDUE) "overdue" else Dates.showShort(it.date)}" })
        }
        if (settings.notifyCards) {
            val due = events.filter { it.kind == EventKind.CARD_DUE && it.status != EventStatus.COMPLETED && (it.date in window || it.status == EventStatus.OVERDUE) }
            if (due.isNotEmpty()) Notifications.finance(context, ID_CARDS, "Credit card bill due",
                due.joinToString("\n") { "${it.title} · ${it.amount?.let(Money::format) ?: ""} · ${Dates.showShort(it.date)}" })
        }
        if (settings.notifyUtilization) {
            val high = s.cards.filter { it.status == RecordStatus.ACTIVE.name && it.creditLimit > 0 }.mapNotNull { c ->
                val pct = Ledger.cardOutstanding(c, s.transactions) * 100.0 / c.creditLimit
                if (pct >= settings.utilizationThresholdPct) "${c.name}: ${pct.toInt()}% used" else null
            }
            if (high.isNotEmpty()) Notifications.finance(context, ID_UTIL, "High credit utilization", high.joinToString("\n"))
        }
        if (settings.notifyRd) {
            val due = events.filter { it.kind == EventKind.RD_INSTALLMENT && it.status != EventStatus.COMPLETED && (it.date in window || it.status == EventStatus.OVERDUE) }
            if (due.isNotEmpty()) Notifications.finance(context, ID_RD, "RD installments",
                due.joinToString("\n") { "${it.title} · ${it.amount?.let(Money::format)} · ${if (it.status == EventStatus.OVERDUE) "missed" else Dates.showShort(it.date)}" })
        }
        if (settings.notifyFd) {
            val due = events.filter { (it.kind == EventKind.FD_MATURITY || it.kind == EventKind.FD_PAYOUT) && it.status != EventStatus.COMPLETED &&
                it.date in DateRange(today.minusDays(7), today.plusDays(maxOf(7, settings.reminderDays).toLong())) }
            if (due.isNotEmpty()) Notifications.finance(context, ID_FD, "Fixed deposits",
                due.joinToString("\n") { "${it.title} · ${Dates.showShort(it.date)} (estimated ${it.amount?.let(Money::format)})" })
        }
        if (settings.notifyLowBalance) {
            val low = s.accounts.filter { it.status == RecordStatus.ACTIVE.name && it.type != AccountType.CASH.name }.mapNotNull { a ->
                val bal = Ledger.accountBalance(a, s.transactions)
                if (bal < (a.lowBalanceThreshold ?: settings.lowBalanceThreshold)) "${a.name}: ${Money.format(bal)}" else null
            }
            if (low.isNotEmpty()) Notifications.finance(context, ID_LOW, "Low account balance", low.joinToString("\n"))
        }
        notifyPendingSms(context)
    }

    class Worker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result = runCatching { runChecks(applicationContext) }.fold({ Result.success() }, { Result.retry() })
    }
}
