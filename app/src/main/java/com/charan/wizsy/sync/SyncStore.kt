package com.charan.wizsy.sync

import android.content.Context
import android.content.pm.PackageManager
import com.charan.wizsy.finance.backup.BackupCodec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File
import java.util.UUID

/**
 * MAIN receives bank SMS and runs the merge; COMPANION (e.g. a tablet) has every other feature but no SMS
 * detection, and gets SMS-based transactions through sync.
 */
enum class DeviceRole(val label: String, val detail: String) {
    MAIN("Main phone", "Detects bank SMS. Waits for the companion to connect and merges both devices' data."),
    COMPANION("Companion (tablet)", "No SMS detection. Finds the main phone and syncs everything else with it."),
}

@Serializable
data class PeerState(
    val name: String,
    /** Same value on both devices after a sync; a mismatch means the stored base can't be trusted. */
    val syncId: String,
    val lastSyncAt: Long,
    val fingerprints: Map<String, Map<String, String>>,
)

@Serializable
private data class StoredState(
    val deviceId: String,
    val role: DeviceRole? = null,
    val peers: Map<String, PeerState> = emptyMap(),
)

/**
 * Device-specific sync state: a random device id, the chosen role, and per-peer fingerprints from the last sync.
 * Kept in no-backup storage so restoring a cloud/device backup on another phone can't clone the device id
 * or a stale merge base.
 */
class SyncStore private constructor(context: Context) {
    private val file = File(File(context.noBackupFilesDir, "sync").apply { mkdirs() }, "state.json")
    private val hasTelephony = context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
    private var state: StoredState = load()

    private val _role = MutableStateFlow(roleOf(state))
    val role: StateFlow<DeviceRole> = _role

    val deviceId: String get() = state.deviceId

    @Synchronized fun peer(id: String): PeerState? = state.peers[id]

    @Synchronized fun peers(): Map<String, PeerState> = state.peers

    /** Most recently synced peer, for "Last synced …" on the sync screen. */
    @Synchronized fun lastPeer(): PeerState? = state.peers.values.maxByOrNull { it.lastSyncAt }

    @Synchronized fun setRole(role: DeviceRole) { save(state.copy(role = role)); _role.value = role }

    @Synchronized fun savePeer(id: String, peer: PeerState) = save(state.copy(peers = state.peers + (id to peer)))

    private fun roleOf(s: StoredState) = s.role ?: if (hasTelephony) DeviceRole.MAIN else DeviceRole.COMPANION

    private fun load(): StoredState = runCatching {
        BackupCodec.json.decodeFromString(StoredState.serializer(), file.readText())
    }.getOrNull() ?: StoredState(UUID.randomUUID().toString()).also { write(it) }

    private fun save(s: StoredState) { state = s; write(s) }

    /** Write to a temp file and rename, so a crash mid-write can't leave a half-written state. */
    private fun write(s: StoredState) {
        val tmp = File(file.parentFile, "state.json.tmp")
        tmp.writeText(BackupCodec.json.encodeToString(StoredState.serializer(), s))
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
    }

    companion object {
        @Volatile private var instance: SyncStore? = null
        fun get(context: Context): SyncStore =
            instance ?: synchronized(this) { instance ?: SyncStore(context.applicationContext).also { instance = it } }
    }
}
