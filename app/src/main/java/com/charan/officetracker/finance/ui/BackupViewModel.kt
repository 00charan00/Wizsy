package com.charan.officetracker.finance.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charan.officetracker.data.AppSettings
import com.charan.officetracker.data.AutoBackup
import com.charan.officetracker.data.SettingsRepository
import com.charan.officetracker.finance.backup.*
import com.charan.officetracker.finance.data.FinanceDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** A backup file opened for validation / restore. Nothing on the phone changes until [BackupViewModel.restore]. */
data class PendingRestore(
    val name: String,
    val text: String,
    val info: BackupInfo?,
    val error: String? = null,
    val validated: BackupData? = null,
)

enum class RestoreMode { FULL, MERGE }

class BackupViewModel(app: Application) : AndroidViewModel(app) {
    private val engine by lazy { BackupEngine(app) }
    private val settingsRepo = SettingsRepository(app)
    val settings: StateFlow<AppSettings?> = settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _files = MutableStateFlow<List<BackupFile>>(emptyList())
    val files: StateFlow<List<BackupFile>> = _files
    private val _busy = MutableStateFlow<String?>(null)
    val busy: StateFlow<String?> = _busy
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message
    private val _pending = MutableStateFlow<PendingRestore?>(null)
    val pending: StateFlow<PendingRestore?> = _pending
    private val _report = MutableStateFlow<Pair<RestoreReport, BackupData>?>(null)
    val report: StateFlow<Pair<RestoreReport, BackupData>?> = _report
    private val _hasPassphrase = MutableStateFlow(false)
    val hasPassphrase: StateFlow<Boolean> = _hasPassphrase

    fun clearMessage() { _message.value = null }
    fun dismissPending() { _pending.value = null }
    fun dismissReport() { _report.value = null }

    init {
        viewModelScope.launch {
            _hasPassphrase.value = runCatching { engine.hasPassphrase() }.getOrDefault(false)
            AutoBackup.schedule(app, settingsRepo.settings.first().autoBackupEnabled)
            refreshFiles()
        }
    }

    private fun work(label: String, block: suspend () -> Unit) = viewModelScope.launch {
        _busy.value = label
        try { block() } catch (e: Exception) { _message.value = e.message ?: e.javaClass.simpleName } finally { _busy.value = null }
    }

    fun refreshFiles() = viewModelScope.launch {
        val folder = settingsRepo.settings.first().autoBackupFolder ?: run { _files.value = emptyList(); return@launch }
        _files.value = runCatching { engine.listBackups(Uri.parse(folder)) }.getOrDefault(emptyList())
    }

    fun setFolder(uri: Uri) = work("Saving folder…") {
        getApplication<Application>().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        settingsRepo.setAutoBackup(true, uri.toString())
        AutoBackup.schedule(getApplication(), true)
        val s = settingsRepo.settings.first()
        _message.value = if (AutoBackup.isDue(s.lastAutoBackupMillis, s.backupDay)) {
            runCatching { AutoBackup.runNow(getApplication()) }.fold({ "Automatic backups on. First backup saved and verified: $it" }, { "Folder saved, but the first backup failed: ${it.message}" })
        } else "Backup folder updated."
        refreshFiles()
    }

    fun setAutoEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setAutoBackup(enabled)
        AutoBackup.schedule(getApplication(), enabled)
    }

    fun setBackupDay(day: Int) = viewModelScope.launch { settingsRepo.setBackupDay(day) }
    fun setKeep(count: Int) = viewModelScope.launch { settingsRepo.setBackupKeep(count) }

    fun setPassphrase(pass: CharArray?) = work("Saving…") {
        engine.setPassphrase(pass)
        _hasPassphrase.value = engine.hasPassphrase()
        _message.value = if (pass == null) "Backups will NOT be encrypted." else "Passphrase saved. New backups are encrypted — keep the passphrase somewhere safe."
    }

    fun backupNow() = work("Backing up…") {
        val name = AutoBackup.runNow(getApplication())
        _message.value = "Backup saved and verified: $name"
        refreshFiles()
    }

    fun exportTo(uri: Uri) = work("Exporting…") {
        val size = engine.writeVerified(uri)
        _message.value = "Exported and verified (${size / 1024} KB)."
    }

    fun delete(file: BackupFile) = work("Deleting…") {
        val others = _files.value.filter { it.uri != file.uri }
        require(others.isNotEmpty()) { "This is your only backup in the folder, so it can't be deleted. Create a newer backup first." }
        engine.delete(file)
        refreshFiles()
        _message.value = "Deleted ${file.name}"
    }

    /** Opens a file and reads its metadata (no passphrase needed). */
    fun open(uri: Uri, name: String) = work("Reading backup…") {
        val text = engine.readText(uri)
        _pending.value = try {
            PendingRestore(name, text, engine.inspect(text))
        } catch (e: BackupException) {
            PendingRestore(name, text, null, e.message)
        }
    }

    /** Full validation: structure, version, checksum, counts, required fields. */
    fun validate(passphrase: CharArray?) = work("Validating…") {
        val p = _pending.value ?: return@work
        _pending.value = try {
            p.copy(validated = engine.open(p.text, passphrase), error = null)
        } catch (e: Exception) {
            p.copy(validated = null, error = e.message)
        }
    }

    fun restore(mode: RestoreMode) = work("Restoring…") {
        val p = _pending.value ?: return@work
        val data = p.validated ?: error("Validate the backup first")
        // Safety copy of the current state before anything is replaced.
        val safety = engine.safetyBackup()
        val report = when (mode) {
            RestoreMode.FULL -> engine.restoreFull(data, officeOnly = p.info?.legacy == true)
            RestoreMode.MERGE -> engine.restoreMerge(data)
        }
        FinanceDatabase.clearKeyLost(getApplication())
        _pending.value = null
        _report.value = report.copy(warnings = report.warnings + "Safety backup of your previous data: $safety") to data
        refreshFiles()
    }

    fun applyConflicts(selected: List<MergeConflict>) = work("Applying…") {
        val (_, data) = _report.value ?: return@work
        engine.applyConflicts(data, selected)
        _report.value = null
        _message.value = "${selected.size} records replaced with the backup version."
    }
}
