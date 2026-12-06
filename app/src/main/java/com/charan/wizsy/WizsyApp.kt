package com.charan.wizsy

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.core.content.pm.PackageInfoCompat
import com.charan.wizsy.data.TrackerDatabase
import com.charan.wizsy.finance.data.FinanceDatabase
import java.io.File

class WizsyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MigrationGuard.snapshotIfUpgraded(this)
        // After the snapshot, so the pre-update copy has the files under their original name.
        TrackerDatabase.renameLegacyFile(this)
    }
}

/**
 * Before any database is opened after an app update, copy the raw database files aside. If a migration ever
 * goes wrong, the pre-update data still exists (in no-backup storage, kept for the last 3 updates).
 * Runs synchronously but only copies files, and only once per version change.
 */
object MigrationGuard {
    private const val PREFS = "migration_guard"
    private const val KEY_VERSION = "last_version_code"
    private const val KEEP = 3

    fun snapshotIfUpgraded(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = runCatching { PackageInfoCompat.getLongVersionCode(context.packageManager.getPackageInfo(context.packageName, 0)) }.getOrDefault(0L)
        val last = prefs.getLong(KEY_VERSION, -1L)
        if (last == current) return
        if (last != -1L) {
            runCatching {
                val dir = File(context.noBackupFilesDir, "pre-upgrade/v$last-to-v$current-${System.currentTimeMillis()}").apply { mkdirs() }
                listOf(TrackerDatabase.NAME, TrackerDatabase.LEGACY_NAME, FinanceDatabase.NAME).forEach { name ->
                    listOf("", "-wal", "-shm").forEach { suffix ->
                        val f = context.getDatabasePath(name + suffix)
                        if (f.exists()) f.copyTo(File(dir, name + suffix), overwrite = true)
                    }
                }
                File(context.noBackupFilesDir, "pre-upgrade").listFiles()?.sortedByDescending { it.lastModified() }?.drop(KEEP)?.forEach { it.deleteRecursively() }
            }.onFailure { Log.w("MigrationGuard", "Pre-upgrade snapshot failed", it) }
        }
        prefs.edit().putLong(KEY_VERSION, current).apply()
    }
}
