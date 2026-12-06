package com.charan.wizsy.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.charan.wizsy.data.BackupManager.toJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate

/**
 * Sharing data between friends. The same JSON travels as a WhatsApp file ([createShareFile]) or as a file in a
 * shared Google Drive folder ([driveFileName]); [importJson] stores a received copy for viewing / comparing.
 */
object FriendShare {
    private const val TYPE = "share"
    const val DRIVE_FILE_PREFIX = "wizsy-share-"
    /** Name uploaded by versions before the rename to Wizsy; still read so friends who haven't updated keep syncing. */
    const val LEGACY_DRIVE_FILE_PREFIX = "office-days-share-"

    /** One file per person in their Drive folder, keyed by their share id so syncs always find it. */
    fun driveFileName(shareId: String) = "$DRIVE_FILE_PREFIX$shareId.json"

    /** Share id from a Drive file name (current or pre-rename), or null if it isn't a share file. */
    fun shareIdOf(fileName: String): String? =
        listOf(DRIVE_FILE_PREFIX, LEGACY_DRIVE_FILE_PREFIX).firstOrNull { fileName.startsWith(it) && fileName.endsWith(".json") }
            ?.let { fileName.removePrefix(it).removeSuffix(".json") }

    suspend fun buildShareJson(context: Context, includeAttendance: Boolean): String {
        val repository = SettingsRepository(context)
        val settings = repository.settings.first()
        val days = TrackerDatabase.get(context).dao().allDaysOnce()
        return JSONObject()
            .put("app", BackupManager.APP_ID)
            .put("type", TYPE)
            .put("version", 1)
            .put("shareId", repository.shareId())
            .put("name", settings.profileName ?: "Friend")
            .put("company", settings.company)
            .put("createdAt", Instant.now().toString())
            .put("includesAttendance", includeAttendance)
            .put("days", JSONArray().apply { days.forEach { put(it.toJson(includeAttendance)) } })
            .toString()
    }

    suspend fun createShareFile(context: Context, includeAttendance: Boolean): File {
        val json = buildShareJson(context, includeAttendance)
        val name = SettingsRepository(context).settings.first().profileName
        return withContext(Dispatchers.IO) {
            val safeName = (name ?: "my").replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifEmpty { "my" }
            File(context.cacheDir, "shared").apply { mkdirs() }
                .resolve("wizsy-$safeName-${LocalDate.now()}.json")
                .also { it.writeText(json) }
        }
    }

    /** Imports a share file picked from storage or opened from WhatsApp. */
    suspend fun import(context: Context, uri: Uri): String = importJson(context, BackupManager.readText(context, uri), driveFolderId = null)

    /**
     * Stores (or replaces) a friend's shared data and returns their name.
     * [driveFolderId] links the friend to their Drive folder; when null, an existing link is kept.
     */
    suspend fun importJson(context: Context, text: String, driveFolderId: String?): String {
        val json = JSONObject(text)
        require(json.optString("app") in BackupManager.KNOWN_APP_IDS && json.optString("type") == TYPE) {
            "This isn't a Wizsy share file"
        }
        val shareId = json.optString("shareId").ifBlank { error("Share file has no id") }
        require(shareId != SettingsRepository(context).shareId()) { "This is your own data" }

        val db = TrackerDatabase.get(context)
        val includesAttendance = json.optBoolean("includesAttendance")
        val friend = FriendEntity(
            shareId = shareId,
            name = json.optString("name").ifBlank { "Friend" }.take(80),
            company = json.optString("company").take(80),
            importedAt = System.currentTimeMillis(),
            includesAttendance = includesAttendance,
            driveFolderId = driveFolderId ?: db.dao().friendOnce(shareId)?.driveFolderId,
        )
        val days = BackupManager.parseDays(json.optJSONArray("days")).map {
            FriendDayEntity(
                shareId = shareId, date = it.date, plan = it.plan,
                status = if (includesAttendance) it.status else null,
                leaveType = if (includesAttendance) it.leaveType else null,
                prodSupport = it.prodSupport, prodDeployment = it.prodDeployment,
            )
        }
        db.withTransaction {
            db.dao().upsertFriend(friend)
            db.dao().deleteFriendDays(shareId)
            days.chunked(500).forEach { db.dao().upsertFriendDays(it) }
        }
        return friend.name
    }
}
