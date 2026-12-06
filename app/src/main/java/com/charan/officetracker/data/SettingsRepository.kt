package com.charan.officetracker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.charan.officetracker.finance.data.PrefsCodec
import kotlinx.serialization.json.JsonObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

data class AppSettings(
    val remindersEnabled: Boolean = false,
    val autoMarkEnabled: Boolean = false,
    val officeLatitude: Double? = null,
    val officeLongitude: Double? = null,
    val officeRadiusMeters: Int = DEFAULT_RADIUS,
    val homeLatitude: Double? = null,
    val homeLongitude: Double? = null,
    val profileName: String? = null,
    val company: String = "",
    val role: String = "",
    val biometricEnabled: Boolean = false,
    val autoBackupEnabled: Boolean = false,
    /** Tree URI of the folder picked for automatic backups. */
    val autoBackupFolder: String? = null,
    val lastAutoBackupMillis: Long? = null,
    /** Our own Drive folder (created by the app) that we share with friends. */
    val myDriveFolderId: String? = null,
    val driveAutoUpload: Boolean = false,
    val driveIncludeAttendance: Boolean = true,
    val lastDriveUploadMillis: Long? = null,
    /** Day of month for the automatic full backup (1–28; later days are clamped to the month length). */
    val backupDay: Int = 1,
    /** How many automatic backups to keep (never fewer than 12). */
    val backupKeep: Int = 12,
    /** "SUCCESS", "FAILED: …" or null when nothing has run yet. */
    val lastBackupStatus: String? = null,
    val lastBackupSizeBytes: Long? = null,
    val lastBackupFile: String? = null,
    val lastBackupAttemptMillis: Long? = null,
) {
    val hasOffice: Boolean get() = officeLatitude != null && officeLongitude != null
    val hasHome: Boolean get() = homeLatitude != null && homeLongitude != null
    val hasProfile: Boolean get() = !profileName.isNullOrBlank()

    companion object { const val DEFAULT_RADIUS = 200 }
}

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsDataStore

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            remindersEnabled = p[REMINDERS] ?: false,
            autoMarkEnabled = p[AUTO_MARK] ?: false,
            officeLatitude = p[OFFICE_LAT],
            officeLongitude = p[OFFICE_LNG],
            officeRadiusMeters = p[OFFICE_RADIUS] ?: AppSettings.DEFAULT_RADIUS,
            homeLatitude = p[HOME_LAT],
            homeLongitude = p[HOME_LNG],
            profileName = p[PROFILE_NAME],
            company = p[PROFILE_COMPANY] ?: "",
            role = p[PROFILE_ROLE] ?: "",
            biometricEnabled = p[BIOMETRIC] ?: false,
            autoBackupEnabled = p[AUTO_BACKUP] ?: false,
            autoBackupFolder = p[AUTO_BACKUP_FOLDER],
            lastAutoBackupMillis = p[LAST_AUTO_BACKUP],
            myDriveFolderId = p[DRIVE_FOLDER],
            driveAutoUpload = p[DRIVE_AUTO_UPLOAD] ?: false,
            driveIncludeAttendance = p[DRIVE_ATTENDANCE] ?: true,
            lastDriveUploadMillis = p[LAST_DRIVE_UPLOAD],
            backupDay = p[BACKUP_DAY] ?: 1,
            backupKeep = (p[BACKUP_KEEP] ?: 12).coerceAtLeast(12),
            lastBackupStatus = p[LAST_BACKUP_STATUS],
            lastBackupSizeBytes = p[LAST_BACKUP_SIZE],
            lastBackupFile = p[LAST_BACKUP_FILE],
            lastBackupAttemptMillis = p[LAST_BACKUP_ATTEMPT],
        )
    }

    suspend fun setBackupDay(day: Int) { store.edit { it[BACKUP_DAY] = day.coerceIn(1, 28) } }
    suspend fun setBackupKeep(count: Int) { store.edit { it[BACKUP_KEEP] = count.coerceAtLeast(12) } }
    suspend fun recordBackupResult(success: Boolean, message: String, file: String?, sizeBytes: Long?) {
        store.edit {
            val now = System.currentTimeMillis()
            it[LAST_BACKUP_ATTEMPT] = now
            it[LAST_BACKUP_STATUS] = if (success) "SUCCESS" else "FAILED: $message"
            if (success) {
                it[LAST_AUTO_BACKUP] = now
                if (file != null) it[LAST_BACKUP_FILE] = file
                if (sizeBytes != null) it[LAST_BACKUP_SIZE] = sizeBytes
            }
        }
    }

    /** Every stored setting, for the full JSON backup. */
    suspend fun exportJson(): JsonObject = PrefsCodec.export(store)

    /** Restores settings from a backup, keeping device-specific values (folder permissions, backup history) as they are. */
    suspend fun importJson(json: JsonObject) = PrefsCodec.import(store, json, exclude = DEVICE_SPECIFIC)

    suspend fun setRemindersEnabled(enabled: Boolean) { store.edit { it[REMINDERS] = enabled } }
    suspend fun setAutoMarkEnabled(enabled: Boolean) { store.edit { it[AUTO_MARK] = enabled } }
    suspend fun setOfficeRadius(meters: Int) { store.edit { it[OFFICE_RADIUS] = meters } }
    suspend fun setBiometricEnabled(enabled: Boolean) { store.edit { it[BIOMETRIC] = enabled } }
    suspend fun setAutoBackup(enabled: Boolean, folder: String? = null) {
        store.edit {
            it[AUTO_BACKUP] = enabled
            if (folder != null) it[AUTO_BACKUP_FOLDER] = folder
        }
    }
    suspend fun setLastAutoBackup(millis: Long) { store.edit { it[LAST_AUTO_BACKUP] = millis } }
    suspend fun setMyDriveFolder(folderId: String) { store.edit { it[DRIVE_FOLDER] = folderId } }
    suspend fun setDriveAutoUpload(enabled: Boolean) { store.edit { it[DRIVE_AUTO_UPLOAD] = enabled } }
    suspend fun setDriveIncludeAttendance(include: Boolean) { store.edit { it[DRIVE_ATTENDANCE] = include } }
    suspend fun setLastDriveUpload(millis: Long) { store.edit { it[LAST_DRIVE_UPLOAD] = millis } }
    suspend fun setProfile(name: String, company: String, role: String) {
        store.edit {
            it[PROFILE_NAME] = name.trim()
            it[PROFILE_COMPANY] = company.trim()
            it[PROFILE_ROLE] = role.trim()
        }
    }
    suspend fun setOfficeLocation(latitude: Double, longitude: Double) {
        store.edit {
            it[OFFICE_LAT] = latitude
            it[OFFICE_LNG] = longitude
        }
    }
    suspend fun setHomeLocation(latitude: Double, longitude: Double) {
        store.edit {
            it[HOME_LAT] = latitude
            it[HOME_LNG] = longitude
        }
    }

    /** Stable random id for this install, so friends' re-imports replace (not duplicate) our data. */
    suspend fun shareId(): String {
        store.data.first()[SHARE_ID]?.let { return it }
        val id = UUID.randomUUID().toString()
        store.edit { it[SHARE_ID] = id }
        return id
    }

    private companion object {
        val REMINDERS = booleanPreferencesKey("reminders_enabled")
        val AUTO_MARK = booleanPreferencesKey("auto_mark_enabled")
        val OFFICE_LAT = doublePreferencesKey("office_lat")
        val OFFICE_LNG = doublePreferencesKey("office_lng")
        val OFFICE_RADIUS = intPreferencesKey("office_radius")
        val HOME_LAT = doublePreferencesKey("home_lat")
        val HOME_LNG = doublePreferencesKey("home_lng")
        val SHARE_ID = stringPreferencesKey("share_id")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_COMPANY = stringPreferencesKey("profile_company")
        val PROFILE_ROLE = stringPreferencesKey("profile_role")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup_enabled")
        val AUTO_BACKUP_FOLDER = stringPreferencesKey("auto_backup_folder")
        val LAST_AUTO_BACKUP = longPreferencesKey("last_auto_backup")
        val DRIVE_FOLDER = stringPreferencesKey("drive_folder_id")
        val DRIVE_AUTO_UPLOAD = booleanPreferencesKey("drive_auto_upload")
        val DRIVE_ATTENDANCE = booleanPreferencesKey("drive_include_attendance")
        val LAST_DRIVE_UPLOAD = longPreferencesKey("last_drive_upload")
        val BACKUP_DAY = intPreferencesKey("backup_day")
        val BACKUP_KEEP = intPreferencesKey("backup_keep")
        val LAST_BACKUP_STATUS = stringPreferencesKey("last_backup_status")
        val LAST_BACKUP_SIZE = longPreferencesKey("last_backup_size")
        val LAST_BACKUP_FILE = stringPreferencesKey("last_backup_file")
        val LAST_BACKUP_ATTEMPT = longPreferencesKey("last_backup_attempt")

        /** A folder permission granted on one phone means nothing on another; backup history belongs to this install. */
        val DEVICE_SPECIFIC = setOf(
            "auto_backup_folder", "auto_backup_enabled", "last_auto_backup", "last_backup_status", "last_backup_size",
            "last_backup_file", "last_backup_attempt",
        )
    }
}
