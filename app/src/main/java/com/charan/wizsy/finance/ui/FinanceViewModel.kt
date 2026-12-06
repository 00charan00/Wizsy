package com.charan.wizsy.finance.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charan.wizsy.finance.data.FinanceDatabase
import com.charan.wizsy.finance.data.FinanceRepository
import com.charan.wizsy.finance.data.FinanceSettings
import com.charan.wizsy.finance.data.FinanceSettingsRepository
import com.charan.wizsy.finance.domain.FinanceSnapshot
import com.charan.wizsy.finance.notify.FinanceReminders
import com.charan.wizsy.finance.sms.SmsInboxScanner
import com.charan.wizsy.sync.DeviceRole
import com.charan.wizsy.sync.SyncStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Shared state + actions for all Money screens. Every write goes through [FinanceRepository]. */
@OptIn(kotlinx.coroutines.FlowPreview::class)
class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    val repo = FinanceRepository(app)
    private val settingsRepo = FinanceSettingsRepository(app)

    /** Set if the encrypted database can't be opened (e.g. corrupted); the UI offers restore instead of crashing. */
    val loadError = MutableStateFlow<String?>(null)

    /** Null until the encrypted database has loaded. */
    val snapshot: StateFlow<FinanceSnapshot?> = repo.snapshot
        .catch { loadError.value = it.message ?: it.javaClass.simpleName }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val settings: StateFlow<FinanceSettings> = settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, FinanceSettings())

    /** COMPANION devices (e.g. a tablet) hide everything SMS-related; SMS transactions arrive via sync. */
    val role: StateFlow<DeviceRole> = SyncStore.get(app).role

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message
    fun clearMessage() { _message.value = null }
    fun say(text: String) { _message.value = text }

    /** Set when the database key was lost and an unreadable database was moved aside. */
    val keyLostAt: Long get() = FinanceDatabase.keyLostAt(getApplication())
    fun dismissKeyLost() = FinanceDatabase.clearKeyLost(getApplication())

    init {
        viewModelScope.launch {
            runCatching { repo.ensureDefaults() }.onFailure { _message.value = "Couldn't open money data: ${it.message}" }
            FinanceReminders.schedule(getApplication())
        }
        // Keep the monthly net worth history current whenever data changes.
        viewModelScope.launch {
            repo.snapshot.debounce(2_000).catch { }.collect { runCatching { repo.snapshotNetWorth(it) } }
        }
    }

    /** Runs a write, reporting validation errors / success as a snackbar message. */
    fun run(success: String? = null, block: suspend FinanceRepository.() -> Unit) = viewModelScope.launch {
        runCatching { repo.block() }
            .onSuccess { if (success != null) _message.value = success }
            .onFailure { _message.value = it.message ?: "Something went wrong" }
    }

    fun updateSettings(change: (FinanceSettings) -> FinanceSettings) = viewModelScope.launch { settingsRepo.update(change) }

    fun scanInbox(days: Int = 60) = viewModelScope.launch {
        _message.value = runCatching { SmsInboxScanner.scan(getApplication(), days) }
            .fold({ if (it == 0) "No new bank transactions found in the last $days days." else "$it transactions added for review." }, { "Scan failed: ${it.message}" })
    }
}
