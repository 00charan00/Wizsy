package com.charan.officetracker.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.*
import com.charan.officetracker.finance.backup.BackupEngine
import com.charan.officetracker.notify.Notifications
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Monthly automatic FULL backup (office tracking + personal finance + settings) into a folder the user picked
 * with the Storage Access Framework, so it survives uninstalling the app or changing phones.
 *
 * A daily WorkManager check runs the backup on/after the preferred day each month. Failures are retried with
 * backoff; after the last attempt the user is notified. Every backup is a new file, verified after writing, and
 * old automatic backups are pruned only once newer verified ones exist (default: keep 12).
 */
object AutoBackup {
    private const val WORK = "auto_backup"
    private const val MAX_ATTEMPTS = 4

    fun schedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(WORK)
            return
        }
        workManager.enqueueUniquePeriodicWork(
            WORK, ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<Worker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build(),
        )
    }

    /** This month's backup date for [day] (clamped, e.g. 31 → 30 Apr). */
    fun scheduledDate(month: YearMonth, day: Int): LocalDate = month.atDay(day.coerceIn(1, month.lengthOfMonth()))

    private fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Due when today is on/after this month's backup day and no successful backup happened since that day. */
    fun isDue(lastMillis: Long?, day: Int, today: LocalDate = LocalDate.now()): Boolean {
        val scheduled = scheduledDate(YearMonth.from(today), day)
        if (today.isBefore(scheduled)) {
            // Before this month's day: still due if last month's backup was missed.
            val previous = scheduledDate(YearMonth.from(today).minusMonths(1), day)
            return lastMillis == null || lastMillis.toLocalDate().isBefore(previous)
        }
        return lastMillis == null || lastMillis.toLocalDate().isBefore(scheduled)
    }

    fun nextDate(lastMillis: Long?, day: Int, today: LocalDate = LocalDate.now()): LocalDate {
        if (isDue(lastMillis, day, today)) return today
        val thisMonth = scheduledDate(YearMonth.from(today), day)
        return if (today.isBefore(thisMonth)) thisMonth else scheduledDate(YearMonth.from(today).plusMonths(1), day)
    }

    /** "Documents/OfficeDays" from a tree URI like primary:Documents/OfficeDays. */
    fun folderName(treeUri: String?): String? = treeUri?.let {
        runCatching { DocumentsContract.getTreeDocumentId(Uri.parse(it)).substringAfter(':').ifEmpty { "Internal storage" } }.getOrNull()
    }

    /** Writes and verifies a full backup into the chosen folder now. Returns the file name. */
    suspend fun runNow(context: Context): String {
        val repository = SettingsRepository(context)
        val settings = repository.settings.first()
        val tree = settings.autoBackupFolder?.let(Uri::parse)
        if (tree == null) {
            repository.recordBackupResult(false, "No backup folder chosen", null, null)
            error("No backup folder chosen")
        }
        val engine = BackupEngine(context)
        return try {
            val file = engine.backupToFolder(tree, BackupEngine.AUTO_PREFIX)
            repository.recordBackupResult(true, "", file.name, file.sizeBytes)
            runCatching { engine.prune(tree, settings.backupKeep) }
            file.name
        } catch (e: Exception) {
            repository.recordBackupResult(false, e.message ?: e.javaClass.simpleName, null, null)
            throw e
        }
    }

    class Worker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val settings = SettingsRepository(applicationContext).settings.first()
            if (!settings.autoBackupEnabled) return Result.success()
            if (settings.autoBackupFolder == null) {
                Notifications.backupFailed(applicationContext, "No backup folder is selected, so automatic backups can't run.")
                return Result.success()
            }
            if (!isDue(settings.lastAutoBackupMillis, settings.backupDay)) return Result.success()
            return runCatching { runNow(applicationContext) }.fold(
                onSuccess = { name ->
                    Notifications.backupSucceeded(applicationContext, name)
                    Result.success()
                },
                onFailure = { e ->
                    if (runAttemptCount + 1 < MAX_ATTEMPTS) Result.retry()
                    else {
                        // Usually the folder was deleted or access was revoked; older backups are untouched.
                        Notifications.backupFailed(applicationContext, e.message ?: "Unknown error")
                        Result.success()
                    }
                },
            )
        }
    }
}
