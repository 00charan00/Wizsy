@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.charan.officetracker.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.officetracker.data.DayPlan
import com.charan.officetracker.data.DayStatus
import com.charan.officetracker.data.DriveApi
import com.charan.officetracker.data.FriendEntity
import com.charan.officetracker.data.Labels
import com.charan.officetracker.data.label
import com.charan.officetracker.ui.theme.HeroGradient
import com.charan.officetracker.ui.theme.LocalStatusColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FriendsScreen(viewModel: FriendsViewModel = viewModel()) {
    val selected by viewModel.selected.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val drive = rememberDriveAuthorizer(onError = { scope.launch { snackbar.showSnackbar(it) } })
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() } }

    BackHandler(enabled = selected != null) { viewModel.close() }
    SlideSwitch(selected != null, forward = { _, open -> open }) { open ->
        if (!open) FriendsList(viewModel, snackbar, drive) else FriendDetailScreen(viewModel, snackbar, drive)
    }
}

/** Upload your calendar to your own shared Drive folder, and link friends by their folder link. */
@Composable
private fun DriveCard(viewModel: FriendsViewModel, drive: DriveAuthorizer, onAddFriend: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val busy by viewModel.busy.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val folderId = settings.myDriveFolderId
    val uploading = FriendsViewModel.ME in busy

    SettingsCard {
        SectionTitle(Icons.Filled.CloudSync, "Google Drive sync")
        if (folderId == null) {
            Text(
                "Upload your calendar to a Drive folder that you share with friends. Link their folders once, then tap Sync to get their latest plan.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = { drive.withToken(viewModel::setUpDrive) }, enabled = !uploading) {
                if (uploading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Filled.CreateNewFolder, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp)); Text("Set up my Drive folder")
            }
        } else {
            Text(
                settings.lastDriveUploadMillis?.let { "Your calendar was last uploaded ${relativeDays(it)}." } ?: "Not uploaded yet.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Share this folder (Viewer) with your friends' Google accounts, then send them the link.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { drive.withToken(viewModel::uploadNow) }, enabled = !uploading) {
                    if (uploading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Filled.CloudUpload, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp)); Text("Upload now")
                }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DriveApi.folderUrl(folderId))))
                }) { Icon(Icons.Filled.FolderShared, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Open to share") }
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(DriveApi.folderUrl(folderId)))
                }) { Icon(Icons.Filled.Link, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Copy link") }
            }
            SwitchRow(
                title = "Upload automatically every day",
                subtitle = "Keeps the file in your folder current for friends who tap Sync.",
                checked = settings.driveAutoUpload,
                onCheckedChange = viewModel::setDriveAutoUpload,
            )
            SwitchRow(
                title = "Include attendance",
                subtitle = "Off = friends see only your plans.",
                checked = settings.driveIncludeAttendance,
                onCheckedChange = viewModel::setDriveIncludeAttendance,
            )
        }
        HorizontalDivider()
        OutlinedButton(onClick = onAddFriend, enabled = FriendsViewModel.ADDING !in busy, modifier = Modifier.fillMaxWidth()) {
            if (FriendsViewModel.ADDING in busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Filled.PersonAdd, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp)); Text("Add friend from Drive folder link")
        }
    }
}

@Composable
private fun FriendsList(viewModel: FriendsViewModel, snackbar: SnackbarHostState, drive: DriveAuthorizer) {
    val friends by viewModel.friends.collectAsState()
    val busy by viewModel.busy.collectAsState()
    var showAddFromDrive by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showShare by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<FriendEntity?>(null) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFile(uri)
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Friends", fontWeight = FontWeight.Bold) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(HeroGradient)).padding(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Plan together", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            "Send your calendar to a friend on WhatsApp. When they send theirs, tap the file in WhatsApp and open it with Office Day Tracker (or use Import).",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { showShare = true }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = HeroGradient.first())) {
                                Icon(Icons.Filled.Share, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Share mine")
                            }
                            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/*")) }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                                Icon(Icons.Filled.FileDownload, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Import")
                            }
                        }
                    }
                }
            }
            item { DriveCard(viewModel, drive, onAddFriend = { showAddFromDrive = true }) }
            if (friends.isEmpty()) {
                item {
                    Text(
                        "No friends yet. Ask a friend to share their calendar from this tab.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                }
            }
            items(friends, key = { it.shareId }) { friend ->
                Card(
                    onClick = { viewModel.open(friend.shareId) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(Brush.linearGradient(HeroGradient)), contentAlignment = Alignment.Center) {
                            Avatar(friend.name, Modifier.size(48.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(friend.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                listOfNotNull(
                                    friend.company.takeIf { it.isNotBlank() },
                                    if (friend.includesAttendance) "Plan + attendance" else "Plan only",
                                    "updated ${relativeDays(friend.importedAt)}",
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (friend.driveFolderId != null) {
                            if (friend.shareId in busy) {
                                CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = { drive.withToken { viewModel.syncFriend(it, friend.shareId) } }) {
                                    Icon(Icons.Filled.Sync, "Sync ${friend.name} from Drive")
                                }
                            }
                        }
                        IconButton(onClick = { confirmDelete = friend }) { Icon(Icons.Filled.DeleteOutline, "Remove ${friend.name}") }
                    }
                }
            }
        }
    }

    if (showShare) {
        var includeAttendance by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showShare = false },
            icon = { Icon(Icons.Filled.Share, null) },
            title = { Text("Share your calendar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Your friend will see your plans (mandatory office, your office plan, WFH, holidays, prod support and deployments).")
                    SwitchRow(
                        title = "Include attendance",
                        subtitle = "Also share where you actually worked (office / WFH / leave and leave type).",
                        checked = includeAttendance,
                        onCheckedChange = { includeAttendance = it },
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showShare = false
                    scope.launch {
                        val file = viewModel.createShareFile(includeAttendance)
                        CalendarShare.shareFile(
                            context, file, "application/json",
                            "My Office Day Tracker calendar. Open this file with the Office Day Tracker app to view or compare.",
                            "Share calendar",
                        )
                    }
                }) { Text("Share on WhatsApp") }
            },
            dismissButton = { TextButton(onClick = { showShare = false }) { Text("Cancel") } },
        )
    }
    if (showAddFromDrive) {
        var link by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddFromDrive = false },
            icon = { Icon(Icons.Filled.PersonAdd, null) },
            title = { Text("Add friend from Drive") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Paste the link of the Drive folder your friend shared with you.")
                    OutlinedTextField(
                        value = link,
                        onValueChange = { link = it.take(500) },
                        label = { Text("Folder link") },
                        singleLine = true,
                        isError = link.isNotBlank() && DriveApi.parseFolderId(link) == null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAddFromDrive = false
                        val value = link
                        drive.withToken { viewModel.addFromDrive(it, value) }
                    },
                    enabled = DriveApi.parseFolderId(link) != null,
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddFromDrive = false }) { Text("Cancel") } },
        )
    }
    confirmDelete?.let { friend ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Remove ${friend.name}?") },
            text = { Text("Their shared calendar will be deleted from this phone.") },
            confirmButton = { Button(onClick = { viewModel.delete(friend.shareId); confirmDelete = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Cancel") } },
        )
    }
}

private enum class FriendView { PLAN, COMPARE }

@Composable
private fun FriendDetailScreen(viewModel: FriendsViewModel, snackbar: SnackbarHostState, drive: DriveAuthorizer) {
    val detail by viewModel.detail.collectAsState()
    val busy by viewModel.busy.collectAsState()
    var view by remember { mutableStateOf(FriendView.PLAN) }
    val d = detail

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(d?.friend?.name ?: "", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = viewModel::close) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    val friend = d?.friend
                    if (friend?.driveFolderId != null) {
                        if (friend.shareId in busy) CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
                        else IconButton(onClick = { drive.withToken { viewModel.syncFriend(it, friend.shareId) } }) {
                            Icon(Icons.Filled.Sync, "Sync from Drive")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (d == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = viewModel::previousMonth) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") }
                    Text(
                        d.month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    )
                    FilledTonalIconButton(onClick = viewModel::nextMonth) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") }
                }
            }
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(selected = view == FriendView.PLAN, onClick = { view = FriendView.PLAN }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Their calendar") }
                    SegmentedButton(selected = view == FriendView.COMPARE, onClick = { view = FriendView.COMPARE }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Compare") }
                }
            }
            if (view == FriendView.PLAN) {
                item {
                    val mode = if (d.friend.includesAttendance) CalendarMode.MARK else CalendarMode.PLAN
                    DashboardCard(if (d.friend.includesAttendance) "Plan + attendance" else "Plan") {
                        MonthCalendar(d.month, d.today, d.theirDays, mode, onDayClick = null)
                        CalendarLegend(mode)
                    }
                }
            } else {
                item { CompareCalendarCard(d) }
                item { CompareTable(d) }
            }
        }
    }
}

@Composable
private fun CompareCalendarCard(d: FriendDetail) {
    val c = LocalStatusColors.current
    val scheme = MaterialTheme.colorScheme
    DashboardCard("Office days side by side") {
        MonthGrid(d.month) { date, modifier ->
            val mine = isOfficeDayOn(date, d.myDays[date])
            val theirs = isOfficeDayOn(date, d.theirDays[date])
            // Neutral styles here so no plan/attendance colour takes on a second meaning.
            val (bg, fg) = when {
                mine && theirs -> c.office to c.onOffice
                mine -> scheme.inverseSurface to scheme.inverseOnSurface
                theirs -> Color.Transparent to scheme.onSurface
                else -> Color.Transparent to scheme.onSurfaceVariant.copy(alpha = 0.6f)
            }
            Box(
                modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(bg)
                    .then(if (theirs && !mine) Modifier.border(2.dp, scheme.onSurface, RoundedCornerShape(12.dp)) else Modifier),
                contentAlignment = Alignment.Center,
            ) { Text("${date.dayOfMonth}", color = fg, fontWeight = if (mine || theirs) FontWeight.Bold else FontWeight.Normal) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendItem(c.office, null, "Both in office")
            LegendItem(scheme.inverseSurface, null, "Only you")
            LegendItem(Color.Transparent, scheme.onSurface, "Only ${d.friend.name.substringBefore(' ')}")
        }
        Text(
            if (d.together.isEmpty()) "No shared office days this month."
            else "Together on: " + d.together.joinToString(", ") { it.format(DateTimeFormatter.ofPattern("EEE d")) },
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "Office day = marked Office, or planned for office and not marked yet.",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CompareTable(d: FriendDetail) {
    val me = d.myStats
    val them = d.theirStats
    val rows = buildList {
        add(DayPlan.MANDATORY_OFFICE.label() to (me.mandatoryPlanned to them.mandatoryPlanned))
        add(DayPlan.SELF_OFFICE.label() to (me.selfPlanned to them.selfPlanned))
        add(DayPlan.WFH.label() to (me.wfhPlanned to them.wfhPlanned))
        add(DayPlan.HOLIDAY.label() to (me.holidays to them.holidays))
        add(Labels.PROD_SUPPORT to (me.prodSupport to them.prodSupport))
        add(Labels.PROD_DEPLOYMENT to (me.deployments to them.deployments))
        if (d.friend.includesAttendance) {
            add(DayStatus.OFFICE.label() to (me.totalOffice to them.totalOffice))
            add(DayStatus.WFH.label() to (me.wfh to them.wfh))
            add(DayStatus.LEAVE.label() to (me.leave to them.leave))
            add(DayStatus.HOLIDAY_WORK.label() to (me.holidayWork to them.holidayWork))
        }
    }
    DashboardCard("This month") {
        Row {
            Spacer(Modifier.weight(1.6f))
            Text("You", Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(d.friend.name.substringBefore(' '), Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        rows.forEach { (label, values) ->
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1.6f), style = MaterialTheme.typography.bodyMedium)
                Text("${values.first}", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                Text("${values.second}", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            }
        }
        if (!d.friend.includesAttendance) {
            Text("${d.friend.name} shared plans only.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun relativeDays(epochMillis: Long): String {
    val days = java.time.temporal.ChronoUnit.DAYS.between(
        java.time.Instant.ofEpochMilli(epochMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate(), LocalDate.now(),
    )
    return when (days) {
        0L -> "today"
        1L -> "yesterday"
        else -> "$days days ago"
    }
}
