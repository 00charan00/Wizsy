package com.charan.wizsy.sync

import android.Manifest
import android.content.Context
import android.os.Build
import com.charan.wizsy.data.TrackerDatabase
import com.charan.wizsy.finance.backup.BackupCodec
import com.charan.wizsy.finance.backup.BackupEngine
import com.charan.wizsy.finance.data.FinanceDatabase
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

sealed interface SyncUi {
    data object Idle : SyncUi
    /** Main: advertising and waiting; companion: discovering. */
    data class Searching(val role: DeviceRole) : SyncUi
    /** Both screens show the same code; the user confirms it on both devices. */
    data class Confirm(val endpointId: String, val peerName: String, val code: String) : SyncUi
    data class Working(val step: String) : SyncUi
    data class Done(val peerName: String, val received: SideChanges, val sent: SideChanges, val conflicts: Int, val adopted: Boolean) : SyncUi
    data class Failed(val message: String) : SyncUi
}

/**
 * One phone ↔ tablet sync over Nearby Connections (Bluetooth / Wi-Fi, encrypted, no internet).
 *
 * Protocol — the MAIN device advertises and merges, the COMPANION discovers:
 *  1. Both users confirm the same 4-digit code (protects against connecting to a stranger's device).
 *  2. Companion → main: DATA (all its records + the sync ids of its last syncs).
 *  3. Main merges against the base it shares with that companion ([SyncMerge]), applies the result locally and
 *     sends RESULT (the merged records, or nothing if the companion is already up to date).
 *  4. Companion applies RESULT, stores the new base and replies ACK; main then stores the same base.
 * If anything fails before the ACK, the next sync simply has no shared base and unions both sides — no data is lost.
 * Settings are never synced: they are per device (SMS, location, locks, Drive).
 */
class DeviceSync(private val context: Context, private val scope: CoroutineScope) {
    private val client = Nearby.getConnectionsClient(context)
    private val store = SyncStore.get(context)
    private val engine = BackupEngine(context)

    private val _state = MutableStateFlow<SyncUi>(SyncUi.Idle)
    val state: StateFlow<SyncUi> = _state

    private var peerName = ""
    private var finished = false
    /** Companion: the tables it sent, reused as its base if the main device had nothing new for it. */
    private var sentTables: Tables? = null
    /** Main: base waiting for the companion's ACK. */
    private var pending: Triple<String, String, PeerState>? = null
    private var mainSummary: SyncUi.Done? = null

    private val localName get() = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".trim()

    fun start() {
        stop()
        finished = false; pending = null; sentTables = null; mainSummary = null
        val role = store.role.value
        _state.value = SyncUi.Searching(role)
        if (role == DeviceRole.MAIN) {
            client.startAdvertising(localName, SERVICE_ID, lifecycle, AdvertisingOptions.Builder().setStrategy(STRATEGY).build())
                .addOnFailureListener { fail(it) }
        } else {
            client.startDiscovery(SERVICE_ID, discovery, DiscoveryOptions.Builder().setStrategy(STRATEGY).build())
                .addOnFailureListener { fail(it) }
        }
    }

    fun accept() {
        val c = _state.value as? SyncUi.Confirm ?: return
        client.acceptConnection(c.endpointId, payloads).addOnFailureListener { fail(it) }
        _state.value = SyncUi.Working("Waiting for $peerName to confirm the code…")
    }

    fun reject() {
        (_state.value as? SyncUi.Confirm)?.let { client.rejectConnection(it.endpointId) }
        stop(); _state.value = SyncUi.Idle
    }

    fun cancel() { stop(); _state.value = SyncUi.Idle }

    fun stop() {
        client.stopAdvertising(); client.stopDiscovery(); client.stopAllEndpoints()
    }

    // ------------------------------------------------------------------ Nearby callbacks (main thread)

    private val discovery = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            if (info.serviceId != SERVICE_ID) return
            client.stopDiscovery()
            _state.value = SyncUi.Working("Found ${info.endpointName}, connecting…")
            client.requestConnection(localName, endpointId, lifecycle).addOnFailureListener { fail(it) }
        }

        override fun onEndpointLost(endpointId: String) {}
    }

    private val lifecycle = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            peerName = info.endpointName
            _state.value = SyncUi.Confirm(endpointId, info.endpointName, info.authenticationDigits)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.statusCode != ConnectionsStatusCodes.STATUS_OK) {
                fail("The connection was declined or couldn't be completed. Try again on both devices.")
                return
            }
            client.stopAdvertising(); client.stopDiscovery()
            if (store.role.value == DeviceRole.COMPANION) scope.launch { guarded { sendData(endpointId) } }
            else _state.value = SyncUi.Working("Receiving data from $peerName…")
        }

        override fun onDisconnected(endpointId: String) {
            if (!finished) fail("Connection to $peerName was lost before the sync finished. Nothing was lost — try again.")
        }
    }

    private val payloads = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            when (payload.type) {
                Payload.Type.BYTES -> {
                    val text = payload.asBytes()?.toString(Charsets.UTF_8).orEmpty()
                    when {
                        text.startsWith(ACK) -> onAck(text.removePrefix(ACK))
                        text.startsWith(ERR) -> { finished = true; fail(text.removePrefix(ERR)) }
                    }
                }
                Payload.Type.STREAM -> {
                    val input = payload.asStream()?.asInputStream() ?: return
                    scope.launch {
                        guarded(endpointId) {
                            val message = withContext(Dispatchers.IO) {
                                val bytes = GZIPInputStream(input).use { it.readBytes() }
                                BackupCodec.json.parseToJsonElement(bytes.toString(Charsets.UTF_8)).jsonObject
                            }
                            when (message["type"]?.jsonPrimitive?.contentOrNull) {
                                "DATA" -> onData(endpointId, message)
                                "RESULT" -> onResult(endpointId, message)
                            }
                        }
                    }
                }
                else -> Unit
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    // ------------------------------------------------------------------ protocol

    /** Companion, step 2. */
    private suspend fun sendData(endpointId: String) {
        _state.value = SyncUi.Working("Sending this device's data…")
        val (o, f) = engine.collectModules()
        val tables = withContext(Dispatchers.Default) { SyncMerge.toTables(o, f) }
        sentTables = tables
        sendMessage(endpointId, buildJsonObject {
            put("type", "DATA")
            putHeader()
            put("bases", JsonObject(store.peers().mapValues { kotlinx.serialization.json.JsonPrimitive(it.value.syncId) }))
            put("tables", SyncMerge.encodeTables(tables))
        })
        _state.value = SyncUi.Working("Merging on $peerName…")
    }

    /** Main, step 3. */
    private suspend fun onData(endpointId: String, msg: JsonObject) {
        incompatibility(msg)?.let { reason -> sendError(endpointId, reason); finished = true; fail(reason); return }
        _state.value = SyncUi.Working("Merging…")
        val remoteId = msg.string("deviceId") ?: return sendError(endpointId, "The other device didn't identify itself.")
        val remoteName = msg.string("name") ?: peerName
        val remote = SyncMerge.decodeTables(msg["tables"]!!.jsonObject)
        val known = store.peer(remoteId)
        val theirSyncId = msg["bases"]?.jsonObject?.get(store.deviceId)?.jsonPrimitive?.contentOrNull
        val base = known?.takeIf { it.syncId == theirSyncId }?.fingerprints

        val (o, f) = engine.collectModules()
        val result = withContext(Dispatchers.Default) { SyncMerge.merge(SyncMerge.toTables(o, f), remote, base) }
        // Decode before writing anything: a record that doesn't fit this app version aborts the whole sync.
        val (mo, mf) = withContext(Dispatchers.Default) { SyncMerge.fromTables(result.tables) }
        if (result.toLocal.total > 0) {
            _state.value = SyncUi.Working("Saving changes from $remoteName…")
            engine.preSyncSnapshot()
            engine.replaceOffice(mo)
            engine.replaceFinance(mf, action = null)
        }
        val syncId = UUID.randomUUID().toString()
        val fingerprints = withContext(Dispatchers.Default) { SyncMerge.fingerprints(result.tables) }
        pending = Triple(remoteId, syncId, PeerState(remoteName, syncId, System.currentTimeMillis(), fingerprints))
        mainSummary = SyncUi.Done(remoteName, result.toLocal, result.toRemote, result.conflicts, result.adoptedFreshSide)
        _state.value = SyncUi.Working("Sending merged data to $remoteName…")
        sendMessage(endpointId, buildJsonObject {
            put("type", "RESULT")
            putHeader()
            put("syncId", syncId)
            put("conflicts", result.conflicts)
            put("adopted", result.adoptedFreshSide)
            put("received", counts(result.toRemote))
            put("sent", counts(result.toLocal))
            if (result.toRemote.total > 0) put("tables", SyncMerge.encodeTables(result.tables))
        })
    }

    /** Companion, step 4. */
    private suspend fun onResult(endpointId: String, msg: JsonObject) {
        val mainId = msg.string("deviceId") ?: return
        val syncId = msg.string("syncId") ?: return
        val mainName = msg.string("name") ?: peerName
        val tables = msg["tables"]?.jsonObject?.let { SyncMerge.decodeTables(it) }
        if (tables != null) {
            _state.value = SyncUi.Working("Saving changes from $mainName…")
            val (mo, mf) = withContext(Dispatchers.Default) { SyncMerge.fromTables(tables) }
            engine.preSyncSnapshot()
            engine.replaceOffice(mo)
            engine.replaceFinance(mf, action = null)
        }
        val base = tables ?: sentTables ?: return
        store.savePeer(mainId, PeerState(mainName, syncId, System.currentTimeMillis(), withContext(Dispatchers.Default) { SyncMerge.fingerprints(base) }))
        client.sendPayload(endpointId, Payload.fromBytes("$ACK$syncId".toByteArray()))
        finished = true
        _state.value = SyncUi.Done(
            mainName, received = counts(msg["received"]), sent = counts(msg["sent"]),
            conflicts = msg["conflicts"]?.jsonPrimitive?.intOrNull ?: 0,
            adopted = msg["adopted"]?.jsonPrimitive?.contentOrNull == "true",
        )
        // Let the ACK leave before closing the connection.
        delay(1_500); stop()
    }

    /** Main, after step 4. */
    private fun onAck(syncId: String) {
        val p = pending ?: return
        if (p.second != syncId) return
        store.savePeer(p.first, p.third)
        finished = true
        _state.value = mainSummary ?: SyncUi.Done(p.third.name, SideChanges(), SideChanges(), 0, false)
        stop()
    }

    // ------------------------------------------------------------------ helpers

    private fun kotlinx.serialization.json.JsonObjectBuilder.putHeader() {
        put("protocol", PROTOCOL)
        put("deviceId", store.deviceId)
        put("name", localName)
        put("officeSchema", TrackerDatabase.SCHEMA_VERSION)
        put("financeSchema", FinanceDatabase.VERSION)
        put("appVersion", engine.appVersion)
    }

    private fun incompatibility(msg: JsonObject): String? {
        val protocol = msg["protocol"]?.jsonPrimitive?.intOrNull
        val office = msg["officeSchema"]?.jsonPrimitive?.intOrNull
        val finance = msg["financeSchema"]?.jsonPrimitive?.intOrNull
        return if (protocol != PROTOCOL || office != TrackerDatabase.SCHEMA_VERSION || finance != FinanceDatabase.VERSION)
            "The two devices run different Wizsy versions (${msg.string("appVersion") ?: "?"} and ${engine.appVersion}). Update both, then sync."
        else null
    }

    private fun counts(c: SideChanges) = buildJsonObject { put("added", c.added); put("updated", c.updated); put("removed", c.removed) }
    private fun counts(e: kotlinx.serialization.json.JsonElement?): SideChanges {
        val o = e as? JsonObject ?: return SideChanges()
        fun n(k: String) = o[k]?.jsonPrimitive?.intOrNull ?: 0
        return SideChanges(n("added"), n("updated"), n("removed"))
    }

    private fun JsonObject.string(key: String) = this[key]?.jsonPrimitive?.contentOrNull

    private suspend fun sendMessage(endpointId: String, msg: JsonObject) {
        val bytes = withContext(Dispatchers.Default) {
            ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(msg.toString().toByteArray(Charsets.UTF_8)) } }.toByteArray()
        }
        client.sendPayload(endpointId, Payload.fromStream(ByteArrayInputStream(bytes))).addOnFailureListener { fail(it) }
    }

    private fun sendError(endpointId: String, message: String) {
        client.sendPayload(endpointId, Payload.fromBytes("$ERR$message".toByteArray()))
    }

    private suspend fun guarded(endpointId: String? = null, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: Exception) {
            val message = "Sync failed: ${e.message ?: e.javaClass.simpleName}. Nothing was changed on the other device."
            endpointId?.let { sendError(it, message) }
            finished = true
            fail(message)
        }
    }

    private fun fail(e: Exception) {
        val code = (e as? ApiException)?.statusCode
        fail(when (code) {
            ConnectionsStatusCodes.STATUS_BLUETOOTH_ERROR -> "Bluetooth error. Turn Bluetooth on (on both devices) and try again."
            ConnectionsStatusCodes.STATUS_RADIO_ERROR -> "Turn on Bluetooth and Wi-Fi on both devices, then try again."
            ConnectionsStatusCodes.MISSING_PERMISSION_BLUETOOTH, ConnectionsStatusCodes.MISSING_PERMISSION_BLUETOOTH_ADMIN,
            ConnectionsStatusCodes.MISSING_PERMISSION_ACCESS_COARSE_LOCATION, ConnectionsStatusCodes.MISSING_PERMISSION_ACCESS_FINE_LOCATION,
            ConnectionsStatusCodes.MISSING_PERMISSION_ACCESS_WIFI_STATE, ConnectionsStatusCodes.MISSING_PERMISSION_CHANGE_WIFI_STATE,
            ConnectionsStatusCodes.MISSING_PERMISSION_NEARBY_WIFI_DEVICES, ConnectionsStatusCodes.MISSING_PERMISSION_BLUETOOTH_SCAN,
            ConnectionsStatusCodes.MISSING_PERMISSION_BLUETOOTH_ADVERTISE, ConnectionsStatusCodes.MISSING_PERMISSION_BLUETOOTH_CONNECT ->
                "Allow \"Nearby devices\" (and location on older Android) for Wizsy, then try again."
            else -> "Couldn't connect: ${e.message ?: "unknown error"}. Keep both devices close with Bluetooth and Wi-Fi on."
        })
    }

    private fun fail(message: String) {
        stop()
        _state.value = SyncUi.Failed(message)
    }

    companion object {
        private const val SERVICE_ID = "com.charan.wizsy.sync"
        private val STRATEGY = Strategy.P2P_POINT_TO_POINT
        private const val PROTOCOL = 1
        private const val ACK = "ACK:"
        private const val ERR = "ERR:"

        /** Runtime permissions Nearby Connections needs on this Android version. */
        val permissions: Array<String> = when {
            Build.VERSION.SDK_INT >= 33 -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.NEARBY_WIFI_DEVICES,
            )
            Build.VERSION.SDK_INT >= 31 -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.ACCESS_FINE_LOCATION,
            )
            else -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}
