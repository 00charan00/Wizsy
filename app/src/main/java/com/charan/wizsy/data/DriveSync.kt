package com.charan.wizsy.data

import android.content.Context
import androidx.work.*
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Friends sync through Google Drive:
 * - Your calendar is uploaded as one JSON file into a folder the app creates in *your* Drive; you share that
 *   folder (Viewer) with friends from the Drive app.
 * - A friend is linked to their shared folder; Sync downloads the newest copy of their file.
 *
 * Scopes (least privilege): drive.file = only files/folders this app created (your folder + file);
 * drive.readonly = read files friends shared with you.
 */
object DriveSync {
    private const val WORK = "drive_upload"
    private val SCOPES = listOf(
        "https://www.googleapis.com/auth/drive.file",
        "https://www.googleapis.com/auth/drive.readonly",
    )

    fun authorizationRequest(): AuthorizationRequest =
        AuthorizationRequest.builder().setRequestedScopes(SCOPES.map { Scope(it) }).build()

    /** Token without any UI (background work); null when the user must sign in / consent in the app first. */
    suspend fun silentToken(context: Context): String? = suspendCancellableCoroutine { cont ->
        Identity.getAuthorizationClient(context).authorize(authorizationRequest())
            .addOnSuccessListener { result -> cont.resume(if (result.hasResolution()) null else result.accessToken) }
            .addOnFailureListener { cont.resume(null) }
    }

    /** Creates our Drive folder the first time; returns its id. */
    suspend fun ensureMyFolder(context: Context, token: String): String {
        val repository = SettingsRepository(context)
        val settings = repository.settings.first()
        settings.myDriveFolderId?.let { return it }
        val name = "Wizsy – ${settings.profileName ?: "my calendar"}"
        return DriveApi.createFolder(token, name).also { repository.setMyDriveFolder(it) }
    }

    suspend fun uploadMine(context: Context, token: String) {
        val repository = SettingsRepository(context)
        val folder = ensureMyFolder(context, token)
        val json = FriendShare.buildShareJson(context, repository.settings.first().driveIncludeAttendance)
        DriveApi.upload(token, folder, FriendShare.driveFileName(repository.shareId()), json)
        repository.setLastDriveUpload(System.currentTimeMillis())
    }

    /** Imports every friend file found in a shared folder (usually one). Returns the friends' names. */
    suspend fun addFriendsFromFolder(context: Context, token: String, folderId: String): List<String> {
        val mine = SettingsRepository(context).shareId()
        val files = DriveApi.listShareFiles(token, folderId).filter { FriendShare.shareIdOf(it.name).let { id -> id != null && id != mine } }
        require(files.isNotEmpty()) { "No Wizsy data in that folder yet. Ask your friend to tap Upload." }
        // Newest first: if a file was duplicated, only the latest copy per person is imported.
        return files.distinctBy { FriendShare.shareIdOf(it.name) }.map { FriendShare.importJson(context, DriveApi.download(token, it.id), folderId) }
    }

    /** Downloads the friend's latest file from their folder. */
    suspend fun syncFriend(context: Context, token: String, friend: FriendEntity): String {
        val folder = friend.driveFolderId ?: error("${friend.name} isn't linked to a Drive folder")
        val file = DriveApi.listShareFiles(token, folder).firstOrNull { FriendShare.shareIdOf(it.name) == friend.shareId }
            ?: error("${friend.name} hasn't uploaded to that folder yet")
        return FriendShare.importJson(context, DriveApi.download(token, file.id), folder)
    }

    fun schedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(WORK)
            return
        }
        workManager.enqueueUniquePeriodicWork(
            WORK, ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<UploadWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build(),
        )
    }

    class UploadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val settings = SettingsRepository(applicationContext).settings.first()
            if (!settings.driveAutoUpload || settings.myDriveFolderId == null) return Result.success()
            // If Google needs the user to sign in again, skip quietly; the Friends tab shows the last upload time.
            val token = silentToken(applicationContext) ?: return Result.success()
            return runCatching { uploadMine(applicationContext, token) }
                .fold({ Result.success() }, { if (runAttemptCount < 2) Result.retry() else Result.success() })
        }
    }
}
