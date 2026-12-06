@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.officetracker.finance.ui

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
import com.charan.officetracker.security.AppLock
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

/** Sections shown in the drawer (Categories is reached from Transactions / SMS). */
private val DrawerSections = Section.entries.filter { it != Section.CATEGORIES }

/**
 * Entry point of the Money tab: device-authentication gate, then a drawer with the 13 finance sections.
 * [openSection] lets other tabs deep-link (e.g. Profile → Backup & Restore).
 */
@Composable
fun FinanceRoot(openSection: Section? = null, onSectionConsumed: () -> Unit = {}, vm: FinanceViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    var unlocked by rememberSaveable { mutableStateOf(false) }
    val authAvailable = remember { AppLock.isAvailable(context) }
    val needsAuth = settings.requireAuth && authAvailable && !unlocked

    if (needsAuth) {
        val activity = context as? FragmentActivity
        fun unlock() { activity?.let { AppLock.authenticate(it, "Unlock Money", onSuccess = { unlocked = true }) } }
        LaunchedEffect(Unit) { unlock() }
        Box(Modifier.fillMaxSize().systemBarsPadding().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Filled.Lock, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                Text("Money is locked", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Your financial data is protected with your fingerprint, face or screen lock.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = ::unlock) { Icon(Icons.Filled.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text("Unlock") }
            }
        }
        return
    }

    var section by rememberSaveable { mutableStateOf(Section.OVERVIEW) }
    LaunchedEffect(openSection) { if (openSection != null) { section = openSection; onSectionConsumed() } }
    BackHandler(enabled = section != Section.OVERVIEW) { section = if (section == Section.CATEGORIES) Section.TRANSACTIONS else Section.OVERVIEW }

    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val message by vm.message.collectAsState()
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it, withDismissAction = true); vm.clearMessage() } }
    val snapshot by vm.snapshot.collectAsState()
    val pending = snapshot?.pendingSms?.size ?: 0

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
                    Text("Money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp))
                    DrawerSections.forEach { s ->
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
