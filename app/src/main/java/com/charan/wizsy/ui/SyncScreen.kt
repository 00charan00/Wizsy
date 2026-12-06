@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.ui

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.finance.data.FinanceSettingsRepository
import com.charan.wizsy.security.AppLock
import com.charan.wizsy.sync.DeviceRole
import com.charan.wizsy.sync.DeviceSync
import com.charan.wizsy.sync.PeerState
import com.charan.wizsy.sync.SideChanges
import com.charan.wizsy.sync.SyncStore
import com.charan.wizsy.sync.SyncUi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class SyncViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SyncStore.get(app)
    private val financeSettings = FinanceSettingsRepository(app)
    val sync = DeviceSync(app, viewModelScope)
    val state: StateFlow<SyncUi> = sync.state
    val role: StateFlow<DeviceRole> = store.role

    fun lastSync(): PeerState? = store.lastPeer()

    fun setRole(role: DeviceRole) {
        store.setRole(role)
        // A companion never detects SMS; the main phone's SMS transactions arrive through sync.
        if (role == DeviceRole.COMPANION) viewModelScope.launch { financeSettings.update { it.copy(smsEnabled = false) } }
    }

    suspend fun moneyLocked(): Boolean = financeSettings.current().requireAuth

    override fun onCleared() = sync.stop()
}

@Composable
fun SyncScreen(onBack: () -> Unit, vm: SyncViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.state.collectAsState()
    val role by vm.role.collectAsState()
    val scope = rememberCoroutineScope()
    var lastSync by remember { mutableStateOf(vm.lastSync()) }
    var permissionDenied by remember { mutableStateOf(false) }
    LaunchedEffect(state) { if (state is SyncUi.Done) lastSync = vm.lastSync() }

    // Keep the screen on while devices are talking, so the phone doesn't sleep mid-transfer.
    val view = LocalView.current
    DisposableEffect(state) {
        view.keepScreenOn = state !is SyncUi.Idle && state !is SyncUi.Done && state !is SyncUi.Failed
        onDispose { view.keepScreenOn = false }
    }

    fun startSync() {
        scope.launch {
            val activity = context as? FragmentActivity
            if (vm.moneyLocked() && activity != null && AppLock.isAvailable(context)) {
                AppLock.authenticate(activity, "Confirm to sync your data", onSuccess = { vm.sync.start() })
            } else vm.sync.start()
        }
    }

    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permissionDenied = result.values.any { !it }
        if (!permissionDenied) startSync()
    }

    fun onSyncNow() {
        val missing = DeviceSync.permissions.filter { ContextCompat.checkSelfPermission(context, it) != android.content.pm.PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) startSync() else permissions.launch(missing.toTypedArray())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sync devices", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { vm.sync.cancel(); onBack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DashboardCard("This device is the…") {
                DeviceRole.entries.forEach { r ->
                    Row(
                        Modifier.fillMaxWidth().selectable(selected = role == r, enabled = state is SyncUi.Idle, onClick = { vm.setRole(r) }),
                        verticalAlignment = Alignment.Top,
                    ) {
                        RadioButton(selected = role == r, onClick = { vm.setRole(r) }, enabled = state is SyncUi.Idle)
                        Column(Modifier.padding(top = 12.dp)) {
                            Text(r.label, style = MaterialTheme.typography.bodyLarge)
                            Text(r.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(
                    "Set one device as Main phone and the other as Companion.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            DashboardCard("Sync") {
                when (val s = state) {
                    SyncUi.Idle -> {
                        Text(lastSyncText(lastSync), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Open Sync on both devices and tap Sync now on each. Keep them close, with Bluetooth on.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (permissionDenied) Text(
                            "Wizsy needs the \"Nearby devices\" permission (location on older Android) to find your other device.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                        )
                        Button(onClick = ::onSyncNow, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Icon(Icons.Filled.Sync, null); Spacer(Modifier.width(8.dp)); Text("Sync now")
                        }
                    }
                    is SyncUi.Searching -> Busy(
                        if (s.role == DeviceRole.MAIN) "Waiting for your companion device…\nOn the tablet, open Sync and tap Sync now."
                        else "Looking for your main phone…\nOn the phone, open Sync and tap Sync now.",
                        onCancel = vm.sync::cancel,
                    )
                    is SyncUi.Confirm -> {
                        Text("Connect to ${s.peerName}?", style = MaterialTheme.typography.titleMedium)
                        Text("Check that both devices show this code:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            s.code, fontSize = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = vm.sync::reject, modifier = Modifier.weight(1f)) { Text("Codes differ") }
                            Button(onClick = vm.sync::accept, modifier = Modifier.weight(1f)) { Text("Codes match") }
                        }
                    }
                    is SyncUi.Working -> Busy(s.step, onCancel = null)
                    is SyncUi.Done -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Synced with ${s.peerName}", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("This device: ${describe(s.received)}", style = MaterialTheme.typography.bodyMedium)
                        Text("${s.peerName}: ${describe(s.sent)}", style = MaterialTheme.typography.bodyMedium)
                        if (s.adopted) Text("First sync: the device that was still empty took the other one's data.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (s.conflicts > 0) Text(
                            "${s.conflicts} record(s) were edited on both devices; the most recent edit was kept (or the main phone's, if unknown).",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = vm.sync::cancel, modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    }
                    is SyncUi.Failed -> {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(s.message, style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = ::onSyncNow, modifier = Modifier.fillMaxWidth()) { Text("Try again") }
                    }
                }
            }

            DashboardCard("What syncs") {
                Text("• Office days, plans, targets, leave and friends\n• All money data: accounts, transactions, SMS transactions, cards, scheduled payments, RDs, FDs, PF, assets and history",
                    style = MaterialTheme.typography.bodySmall)
                Text("Stays on each device: settings, app and Money locks, SMS detection, office location, Drive and backup setup.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Data goes directly between the two devices over an encrypted connection — no internet or cloud.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Busy(text: String, onCancel: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
    onCancel?.let { OutlinedButton(onClick = it, modifier = Modifier.fillMaxWidth()) { Text("Cancel") } }
}

private fun describe(c: SideChanges): String =
    if (c.total == 0) "already up to date"
    else listOfNotNull(
        c.added.takeIf { it > 0 }?.let { "$it added" },
        c.updated.takeIf { it > 0 }?.let { "$it updated" },
        c.removed.takeIf { it > 0 }?.let { "$it removed" },
    ).joinToString(", ")

internal fun lastSyncText(peer: PeerState?): String =
    peer?.let {
        val at = Instant.ofEpochMilli(it.lastSyncAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM, h:mm a"))
        "Last synced with ${it.name} on $at"
    } ?: "Not synced yet"
