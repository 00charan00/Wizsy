package com.charan.officetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charan.officetracker.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = SettingsRepository(app)
    private val dao = TrackerDatabase.get(app).dao()

    /** Null until DataStore has loaded, so the UI can avoid flashing the wrong screen (e.g. content before the lock). */
    val settings: StateFlow<AppSettings?> = repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message
    fun clearMessage() { _message.value = null }

    init {
        // Keep the monthly backup job in line with the saved setting.
        viewModelScope.launch { AutoBackup.schedule(app, repository.settings.first().autoBackupEnabled) }
    }

    fun createProfile(name: String, company: String, role: String, monthTarget: Int?, biometric: Boolean) = viewModelScope.launch {
        if (monthTarget != null) dao.upsertTarget(MonthTargetEntity(YearMonth.now().toString(), monthTarget))
        repository.setBiometricEnabled(biometric)
        repository.setProfile(name, company, role)
    }

    fun updateProfile(name: String, company: String, role: String) = viewModelScope.launch {
        repository.setProfile(name, company, role)
        _message.value = "Profile updated."
    }

    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch { repository.setBiometricEnabled(enabled) }

    // Backup & restore moved to the unified Money → Backup & Restore screen (office + finance + settings).
}
