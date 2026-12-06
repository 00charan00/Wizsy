@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.data.AppSettings
import com.charan.wizsy.data.AutoBackup
import com.charan.wizsy.security.AppLock
import com.charan.wizsy.ui.theme.HeroGradient
import java.time.LocalDate

@Composable
fun ProfileScreen(
    onAuthenticated: () -> Unit,
    onOpenBackup: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    profileViewModel: ProfileViewModel = viewModel(),
    trackerViewModel: TrackerViewModel = viewModel(),
) {
    val context = LocalContext.current
    val settings by profileViewModel.settings.collectAsState()
    val profileMessage by profileViewModel.message.collectAsState()
    val trackerMessage by trackerViewModel.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf(false) }
    val biometricAvailable = remember { AppLock.isAvailable(context) }
    val leaveSummaries by trackerViewModel.leaveSummaries.collectAsState()
    var leaveYear by remember { mutableIntStateOf(LocalDate.now().year) }
    var editLeave by remember { mutableStateOf(false) }
    val leave = leaveSummaries[leaveYear] ?: LeaveSummary(leaveYear, null, emptyMap(), 0)

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) trackerViewModel.importCsv(uri)
    }

    LaunchedEffect(profileMessage) { profileMessage?.let { snackbar.showSnackbar(it); profileViewModel.clearMessage() } }
    LaunchedEffect(trackerMessage) { trackerMessage?.let { snackbar.showSnackbar(it); trackerViewModel.clearMessage() } }

    val s = settings ?: AppSettings()
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = { onBack?.let { IconButton(onClick = it) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { ProfileHeader(s, onEdit = { editing = true }) }
            item {
                SettingsCard {
                    SectionTitle(Icons.Filled.Fingerprint, "Security")
                    SwitchRow(
                        title = "Biometric lock",
                        subtitle = if (biometricAvailable) "Unlock with fingerprint, face or screen lock when opening the app."
                        else "Set up a screen lock or fingerprint in your phone's settings to use this.",
                        checked = s.biometricEnabled,
                        enabled = biometricAvailable || s.biometricEnabled,
                        onCheckedChange = { on ->
                            val activity = context as? FragmentActivity
                            if (activity == null) return@SwitchRow
                            // Confirm it's really the owner before changing the lock either way.
                            AppLock.authenticate(activity, if (on) "Turn on biometric lock" else "Turn off biometric lock", onSuccess = {
                                onAuthenticated()
                                profileViewModel.setBiometricEnabled(on)
                            })
                        },
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Leave balance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { leaveYear-- }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous year") }
                        Text("$leaveYear", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { leaveYear++ }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next year") }
                    }
                    LeaveBalanceCard(leave, onEdit = { editLeave = true }, title = "Annual · Sick · Casual")
                }
            }
            item { ReminderAndLocationSettingsColumn(trackerViewModel) }
            item {
                SettingsCard {
                    SectionTitle(Icons.Filled.Backup, "Backup & data")
                    Text(
                        if (s.autoBackupEnabled) "Monthly backup to ${AutoBackup.folderName(s.autoBackupFolder) ?: "your folder"} is on. " +
                            "Backups include office days, money data and settings."
                        else "One backup file covers office days, money data and all settings. Turn on monthly backups to a folder you choose.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onOpenBackup, Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Backup, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Backup & Restore")
                    }
                    OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/*")) }, Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.FileUpload, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Import office days (CSV)")
                    }
                }
            }
            item {
                Text(
                    "All data stays on this device unless you create a backup. Android's own phone backup (Google account) includes office data only — money data is never uploaded automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (editLeave) {
        LeaveAllowanceDialog(
            leave,
            onDismiss = { editLeave = false },
            onSave = { a, sick, casual -> trackerViewModel.setLeaveAllowance(leaveYear, a, sick, casual); editLeave = false },
        )
    }
    if (editing) {
        ProfileDialog(
            initial = s,
            onDismiss = { editing = false },
            onSave = { name, company, role -> profileViewModel.updateProfile(name, company, role); editing = false },
        )
    }
}

/** The reminder/location cards stacked with the same spacing as the rest of the page. */
@Composable
private fun ReminderAndLocationSettingsColumn(viewModel: TrackerViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { ReminderAndLocationSettings(viewModel) }
}

@Composable
private fun ProfileHeader(settings: AppSettings, onEdit: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(HeroGradient)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(settings.profileName.orEmpty(), Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(settings.profileName.orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                val subtitle = listOf(settings.role, settings.company).filter { it.isNotBlank() }.joinToString(" · ")
                if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit profile", tint = Color.White) }
        }
    }
}

@Composable
internal fun Avatar(name: String, modifier: Modifier = Modifier) {
    val initials = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
    Box(modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
        if (initials.isEmpty()) Icon(Icons.Filled.Person, null, tint = Color.White)
        else Text(initials, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun ProfileDialog(initial: AppSettings, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf(initial.profileName.orEmpty()) }
    var company by remember { mutableStateOf(initial.company) }
    var role by remember { mutableStateOf(initial.role) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Person, null) },
        title = { Text("Edit profile") },
        text = { ProfileFields(name, { name = it }, company, { company = it }, role, { role = it }) },
        confirmButton = { Button(onClick = { onSave(name, company, role) }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
internal fun ProfileFields(
    name: String, onName: (String) -> Unit,
    company: String, onCompany: (String) -> Unit,
    role: String, onRole: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(name, onName, label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(company, onCompany, label = { Text("Company (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(role, onRole, label = { Text("Role / team (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    }
}
