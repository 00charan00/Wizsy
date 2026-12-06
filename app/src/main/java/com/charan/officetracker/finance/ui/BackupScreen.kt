package com.charan.officetracker.finance.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.officetracker.data.AutoBackup
import com.charan.officetracker.finance.backup.MergeConflict
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val stamp = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a")
private fun Long.show() = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(stamp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupScreen(vm: BackupViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    val files by vm.files.collectAsState()
    val busy by vm.busy.collectAsState()
    val message by vm.message.collectAsState()
    val pending by vm.pending.collectAsState()
    val report by vm.report.collectAsState()
    val hasPass by vm.hasPassphrase.collectAsState()
    var passDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<com.charan.officetracker.finance.backup.BackupFile?>(null) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it, withDismissAction = true); vm.clearMessage() } }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { it?.let(vm::setFolder) }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { it?.let(vm::exportTo) }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { vm.open(it, it.lastPathSegment ?: "backup.json") } }

    val s = settings ?: return
    Box(Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (s.autoBackupFolder == null) item {
                FinCard {
                    Text("Automatic backups can't be guaranteed", fontWeight = FontWeight.SemiBold, color = NegativeColor)
                    Text("No backup folder is selected. Choose a folder outside the app (e.g. Documents or a synced Drive folder) so backups survive uninstalling the app or changing phones.",
                        style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { folderPicker.launch(null) }) { Text("Choose backup folder") }
                }
            }
            item {
                FinCard {
                    SectionHeader("Automatic backup")
                    SwitchLine("Monthly full backup", s.autoBackupEnabled && s.autoBackupFolder != null, { on ->
                        if (on && s.autoBackupFolder == null) folderPicker.launch(null) else vm.setAutoEnabled(on)
                    }, "Office tracking + money + all settings, in one JSON file.")
                    TextRow("Frequency", "Monthly")
                    Selector("Preferred backup day", s.backupDay, (1..28).map { it to "Day $it of every month" }, { if (it != null) vm.setBackupDay(it) })
                    Selector("Keep automatic backups", s.backupKeep, listOf(12, 18, 24, 36).map { it to "Last $it" }, { if (it != null) vm.setKeep(it) },
                        supporting = "Older ones are deleted only after a newer backup is verified.")
                    TextRow("Storage location", AutoBackup.folderName(s.autoBackupFolder) ?: "Not selected")
                    TextRow("Last successful backup", s.lastAutoBackupMillis?.show() ?: "Never")
                    TextRow("Next scheduled backup", if (s.autoBackupEnabled && s.autoBackupFolder != null) com.charan.officetracker.finance.domain.Dates.show(AutoBackup.nextDate(s.lastAutoBackupMillis, s.backupDay)) else "Off")
                    TextRow("Last status", s.lastBackupStatus?.let { if (it == "SUCCESS") "Success" else it } ?: "—")
                    TextRow("Last file", s.lastBackupFile?.let { "$it (${(s.lastBackupSizeBytes ?: 0) / 1024} KB)" } ?: "—")
                    TextRow("Backups in folder", files.size.toString())
                }
            }
            item {
                FinCard {
                    SectionHeader("Encryption")
                    Text(
                        if (hasPass) "Backups are encrypted with AES-256 using your passphrase. You need the passphrase to restore on a new phone — the app can't recover it for you."
                        else "Backups are NOT encrypted. They contain your financial records; set a passphrase to protect them.",
                        style = MaterialTheme.typography.bodySmall, color = if (hasPass) MaterialTheme.colorScheme.onSurfaceVariant else NegativeColor,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { passDialog = true }) { Text(if (hasPass) "Change passphrase" else "Set passphrase") }
                        if (hasPass) TextButton(onClick = { vm.setPassphrase(null) }) { Text("Remove", color = NegativeColor) }
                    }
                }
            }
            item {
                FinCard {
                    SectionHeader("Actions")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(onClick = vm::backupNow, enabled = s.autoBackupFolder != null && busy == null) { Text("Backup now") }
                        OutlinedButton(onClick = { importPicker.launch(arrayOf("application/json", "application/octet-stream", "text/*")) }, enabled = busy == null) { Text("Restore backup") }
                        OutlinedButton(onClick = { folderPicker.launch(null) }) { Text("Change backup location") }
                        OutlinedButton(onClick = { exportPicker.launch("office-days-backup-${LocalDate.now()}.json") }, enabled = busy == null) { Text("Export JSON") }
                        OutlinedButton(onClick = { importPicker.launch(arrayOf("application/json", "application/octet-stream", "text/*")) }, enabled = busy == null) { Text("Import / validate JSON") }
                    }
                }
            }
            if (files.isNotEmpty()) item { SectionHeader("Backups in folder") { TextButton(onClick = { vm.refreshFiles() }) { Text("Refresh") } } }
            items(files, key = { it.uri.toString() }) { f ->
                FinCard {
                    Text(f.name, fontWeight = FontWeight.Medium)
                    Text("${f.modifiedMillis.show()} · ${f.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row {
                        TextButton(onClick = { vm.open(f.uri, f.name) }) { Text("Validate / restore") }
                        TextButton(onClick = { confirmDelete = f }) { Text("Delete", color = NegativeColor) }
                    }
                }
            }
        }
        busy?.let {
            Surface(Modifier.align(Alignment.BottomCenter).padding(16.dp), shape = MaterialTheme.shapes.large, tonalElevation = 6.dp, shadowElevation = 6.dp) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp); Spacer(Modifier.width(12.dp)); Text(it) }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }

    if (passDialog) PassphraseDialog(onDismiss = { passDialog = false }) { vm.setPassphrase(it); passDialog = false }
    confirmDelete?.let { f ->
        ConfirmDialog("Delete backup?", "${f.name} will be permanently deleted from the folder.", "Delete", destructive = true, onDismiss = { confirmDelete = null }) { vm.delete(f) }
    }
    pending?.let { RestoreDialog(it, vm) }
    report?.let { (r, _) -> ReportDialog(r, vm) }
}

@Composable
private fun PassphraseDialog(onDismiss: () -> Unit, onSave: (CharArray) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var understood by remember { mutableStateOf(false) }
    EditorDialog("Backup passphrase", onDismiss, saveEnabled = a.length >= 10 && a == b && understood, onSave = { onSave(a.toCharArray()) }) {
        OutlinedTextField(a, { a = it }, label = { Text("Passphrase (10+ characters)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(b, { b = it }, label = { Text("Repeat passphrase") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth(),
            isError = b.isNotEmpty() && a != b)
        Text("This passphrase is your recovery key. Write it down or keep it in a password manager. Without it, encrypted backups cannot be restored on another phone.",
            style = MaterialTheme.typography.bodySmall, color = EstimateColor)
        SwitchLine("I've saved the passphrase somewhere safe", understood, { understood = it })
    }
}

@Composable
private fun RestoreDialog(p: PendingRestore, vm: BackupViewModel) {
    var pass by remember(p.name) { mutableStateOf("") }
    var confirm by remember(p.name) { mutableStateOf<RestoreMode?>(null) }
    val info = p.info
    AlertDialog(
        onDismissRequest = vm::dismissPending,
        title = { Text("Backup details") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(p.name, style = MaterialTheme.typography.bodySmall)
                if (info != null) {
                    TextRow("Created", info.createdAt.ifBlank { "—" })
                    TextRow("App version", info.appVersion)
                    TextRow("Format", "v${info.formatVersion}" + if (info.legacy) " (older office-only backup)" else "")
                    TextRow("Modules", info.modules.joinToString())
                    TextRow("Encrypted", if (info.encrypted) "Yes" else "No")
                    TextRow("Total records", info.totalRecords.toString())
                    info.recordCounts.filterValues { it > 0 }.forEach { (k, v) -> TextRow(k.substringAfter('.'), v.toString()) }
                    info.incompatibleReason?.let { Text(it, color = NegativeColor, fontWeight = FontWeight.SemiBold) }
                    if (info.encrypted && info.incompatibleReason == null && p.validated == null) {
                        OutlinedTextField(pass, { pass = it }, label = { Text("Backup passphrase") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
                p.error?.let { Text(it, color = NegativeColor) }
                if (p.validated != null) {
                    Text("✓ Structure, version, checksum, record counts and required fields verified.", color = PositiveColor, style = MaterialTheme.typography.bodySmall)
                    Text("Before restoring, a safety backup of your current data is created automatically.", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { confirm = RestoreMode.FULL }) { Text("Full restore") }
                        if (info?.legacy != true) OutlinedButton(onClick = { confirm = RestoreMode.MERGE }) { Text("Merge") }
                    }
                    Text("Full: replace everything on this phone with the backup.\nMerge: add records missing on this phone; keep yours where they differ and show the conflicts.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            if (p.validated == null && info != null && info.incompatibleReason == null)
                Button(onClick = { vm.validate(pass.takeIf { it.isNotEmpty() }?.toCharArray()) }, enabled = !info.encrypted || pass.isNotEmpty()) { Text("Validate") }
        },
        dismissButton = { TextButton(onClick = vm::dismissPending) { Text("Close") } },
    )
    confirm?.let { mode ->
        ConfirmDialog(
            if (mode == RestoreMode.FULL) "Replace all data?" else "Merge backup?",
            if (mode == RestoreMode.FULL) "All office days, money records and settings on this phone will be replaced with the backup from ${info?.createdAt}. A safety backup is saved first."
            else "Records missing on this phone will be added. Nothing on this phone is overwritten; conflicts are shown for review. A safety backup is saved first.",
            if (mode == RestoreMode.FULL) "Replace" else "Merge", destructive = mode == RestoreMode.FULL,
            onDismiss = { confirm = null },
        ) { vm.restore(mode) }
    }
}

@Composable
private fun ReportDialog(r: com.charan.officetracker.finance.backup.RestoreReport, vm: BackupViewModel) {
    val selected = remember { mutableStateListOf<MergeConflict>() }
    AlertDialog(
        onDismissRequest = vm::dismissReport,
        title = { Text("Restore complete") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${r.restored} records restored" + if (r.skipped > 0) ", ${r.skipped} already identical" else "", fontWeight = FontWeight.SemiBold, color = PositiveColor)
                Text("Balances, reports and net worth were recalculated from the restored transactions.", style = MaterialTheme.typography.bodySmall)
                r.warnings.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                if (r.conflicts.isNotEmpty()) {
                    Text("${r.conflicts.size} conflicts — your version was kept. Tick any to use the backup version instead:", fontWeight = FontWeight.SemiBold)
                    r.conflicts.take(200).forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(c in selected, { on -> if (on) selected += c else selected -= c })
                            Text("${c.table}: ${c.summary}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selected.isNotEmpty()) Button(onClick = { vm.applyConflicts(selected.toList()) }) { Text("Use backup for ${selected.size}") }
            else Button(onClick = vm::dismissReport) { Text("Done") }
        },
        dismissButton = { if (selected.isNotEmpty()) TextButton(onClick = vm::dismissReport) { Text("Keep mine") } },
    )
}
