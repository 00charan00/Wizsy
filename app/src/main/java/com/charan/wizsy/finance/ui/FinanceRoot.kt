@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.finance.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.security.AppLock
import com.charan.wizsy.sync.DeviceRole
import kotlinx.coroutines.launch

enum class Section(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Filled.Dashboard),
    ACCOUNTS("Accounts", Icons.Filled.AccountBalance),
    TRANSACTIONS("Transactions", Icons.AutoMirrored.Filled.ReceiptLong),
    SMS("SMS Inbox", Icons.Filled.Sms),
    CARDS("Credit Cards", Icons.Filled.CreditCard),
    SCHEDULED("Scheduled Payments", Icons.Filled.EventRepeat),
    RD("Recurring Deposits", Icons.Filled.Savings),
    FD("Fixed Deposits", Icons.Filled.Lock),
    PF("Provident Fund", Icons.Filled.Work),
    REPORTS("Reports", Icons.Filled.BarChart),
    CALCULATORS("Calculators", Icons.Filled.Calculate),
    CALENDAR("Financial Calendar", Icons.Filled.CalendarMonth),
    BACKUP("Backup & Restore", Icons.Filled.Backup),
    SETTINGS("Money Settings", Icons.Filled.Settings),
    CATEGORIES("Categories & Rules", Icons.Filled.Category),
}

/** Drawer sections in labelled groups (Categories is reached from Transactions / SMS). */
private val DrawerGroups = listOf(
    "Everyday" to listOf(Section.OVERVIEW, Section.TRANSACTIONS, Section.SMS, Section.ACCOUNTS, Section.CARDS, Section.SCHEDULED),
    "Savings" to listOf(Section.RD, Section.FD, Section.PF),
    "Plan & analyse" to listOf(Section.REPORTS, Section.CALENDAR, Section.CALCULATORS),
    "Settings" to listOf(Section.BACKUP, Section.SETTINGS),
)

/**
 * Entry point of the Money tracker: device-authentication gate, then a drawer with the grouped finance sections.
 * [openSection] lets other screens deep-link (e.g. Profile → Backup & Restore); [onExit] returns to the home hub.
 */
@Composable
fun FinanceRoot(openSection: Section? = null, onSectionConsumed: () -> Unit = {}, onExit: () -> Unit = {}, vm: FinanceViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    var unlocked by rememberSaveable { mutableStateOf(false) }
    val authAvailable = remember { AppLock.isAvailable(context) }
    val needsAuth = settings.requireAuth && authAvailable && !unlocked

    if (needsAuth) {
        val activity = context as? FragmentActivity
        fun unlock() { activity?.let { AppLock.authenticate(it, "Unlock Money", onSuccess = { unlocked = true }) } }
        LaunchedEffect(Unit) { unlock() }
        BackHandler(onBack = onExit)
        Box(Modifier.fillMaxSize().systemBarsPadding().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Filled.Lock, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                Text("Money is locked", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Your financial data is protected with your fingerprint, face or screen lock.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = ::unlock) { Icon(Icons.Filled.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text("Unlock") }
                TextButton(onClick = onExit) { Text("Back to home") }
            }
        }
        return
    }

    var section by rememberSaveable { mutableStateOf(Section.OVERVIEW) }
    LaunchedEffect(openSection) { if (openSection != null) { section = openSection; onSectionConsumed() } }
    BackHandler(enabled = section == Section.OVERVIEW, onBack = onExit)
    BackHandler(enabled = section != Section.OVERVIEW) { section = if (section == Section.CATEGORIES) Section.TRANSACTIONS else Section.OVERVIEW }

    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val message by vm.message.collectAsState()
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it, withDismissAction = true); vm.clearMessage() } }
    val snapshot by vm.snapshot.collectAsState()
    val role by vm.role.collectAsState()
    val companion = role == DeviceRole.COMPANION
    val pending = if (companion) 0 else snapshot?.pendingSms?.size ?: 0
    LaunchedEffect(companion, section) { if (companion && section == Section.SMS) section = Section.OVERVIEW }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
                    Text("Money tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp))
                    NavigationDrawerItem(
                        label = { Text("Wizsy home") },
                        icon = { Icon(Icons.Filled.Home, null) },
                        selected = false,
                        onClick = { scope.launch { drawer.close() }; onExit() },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    DrawerGroups.forEach { (title, sections) ->
                        HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 28.dp, vertical = 6.dp))
                        sections.filter { !(companion && it == Section.SMS) }.forEach { s ->
                            NavigationDrawerItem(
                                label = { Text(s.label) },
                                icon = { Icon(s.icon, null) },
                                badge = { if (s == Section.SMS && pending > 0) Badge { Text("$pending") } },
                                selected = s == section,
                                onClick = { section = s; scope.launch { drawer.close() } },
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                        }
                    }
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(section.label, fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Filled.Menu, "Money sections") } },
                    actions = {
                        if (pending > 0 && section != Section.SMS) {
                            IconButton(onClick = { section = Section.SMS }) { BadgedBox(badge = { Badge { Text("$pending") } }) { Icon(Icons.Filled.Sms, "SMS to review") } }
                        }
                        IconButton(onClick = onExit) { Icon(Icons.Filled.Home, "Wizsy home") }
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            val s = snapshot
            val loadError by vm.loadError.collectAsState()
            Box(Modifier.padding(top = padding.calculateTopPadding()).fillMaxSize()) {
                if (s == null && loadError != null && section != Section.BACKUP) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Money data couldn't be opened", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        Text("Nothing has been deleted. Restore your latest backup, or contact support with this message:\n$loadError", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { section = Section.BACKUP }) { Text("Open Backup & Restore") }
                    }
                } else if (s == null && section == Section.BACKUP) {
                    BackupScreen()
                } else if (s == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    val nav: (Section) -> Unit = { section = it }
                    when (section) {
                        Section.OVERVIEW -> OverviewScreen(vm, s, nav)
                        Section.ACCOUNTS -> AccountsScreen(vm, s)
                        Section.TRANSACTIONS -> TransactionsScreen(vm, s, nav)
                        Section.SMS -> SmsInboxScreen(vm, s, nav)
                        Section.CARDS -> CardsScreen(vm, s)
                        Section.SCHEDULED -> ScheduledScreen(vm, s)
                        Section.RD -> RdScreen(vm, s)
                        Section.FD -> FdScreen(vm, s)
                        Section.PF -> PfScreen(vm, s)
                        Section.REPORTS -> ReportsScreen(s)
                        Section.CALCULATORS -> CalculatorsScreen(vm, s)
                        Section.CALENDAR -> FinanceCalendarScreen(s)
                        Section.BACKUP -> BackupScreen()
                        Section.SETTINGS -> FinanceSettingsScreen(vm)
                        Section.CATEGORIES -> CategoriesScreen(vm, s)
                    }
                }
            }
        }
    }
}

/** Standard list padding for section screens. */
val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp)
