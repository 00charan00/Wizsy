package com.charan.wizsy.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.R
import com.charan.wizsy.finance.ui.FinanceRoot
import com.charan.wizsy.finance.ui.Section
import com.charan.wizsy.security.AppLock
import com.charan.wizsy.ui.theme.HeroGradient
import java.time.LocalDate

/** Top-level areas: the greeting hub, the two trackers, and the profile. */
private enum class Area { HUB, OFFICE, MONEY, PROFILE, SYNC }

/** Tabs inside the office tracker. */
private enum class OfficeTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Filled.Today),
    CALENDAR("Calendar", Icons.Filled.CalendarMonth),
    INSIGHTS("Insights", Icons.Filled.Insights),
    FRIENDS("Friends", Icons.Filled.Group),
}

/**
 * Top-level gate: loading → biometric lock → create profile → main app.
 * [locked] is owned by the activity so it survives tab changes and is re-armed after time in the background.
 */
@Composable
fun AppRoot(
    locked: Boolean,
    onUnlockRequest: () -> Unit,
    onAuthenticated: () -> Unit,
    pendingMarkDate: LocalDate? = null,
    onMarkDateConsumed: () -> Unit = {},
    pendingImport: Uri? = null,
    onImportConsumed: () -> Unit = {},
) {
    val profileViewModel: ProfileViewModel = viewModel()
    val settings by profileViewModel.settings.collectAsState()
    val s = settings
    val gate = when {
        s == null -> 0
        s.biometricEnabled && locked -> 1
        !s.hasProfile -> 2
        else -> 3
    }
    // Fade between loading / lock / onboarding / app.
    Crossfade(gate, animationSpec = Motion.tween(400), label = "gate") { screen ->
        when (screen) {
            0 -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            1 -> LockScreen(s?.profileName, onUnlockRequest)
            2 -> CreateProfileScreen(onAuthenticated, profileViewModel)
            else -> MainNavigation(onAuthenticated, pendingMarkDate, onMarkDateConsumed, pendingImport, onImportConsumed)
        }
    }
}

/**
 * Home hub → Office tracker (its own bottom bar / rail) or Money tracker (its own drawer), plus Profile.
 * Back always steps towards the hub.
 */
@Composable
private fun MainNavigation(
    onAuthenticated: () -> Unit,
    pendingMarkDate: LocalDate?,
    onMarkDateConsumed: () -> Unit,
    pendingImport: Uri?,
    onImportConsumed: () -> Unit,
) {
    var area by rememberSaveable { mutableStateOf(Area.HUB) }
    var officeTab by rememberSaveable { mutableStateOf(OfficeTab.TODAY) }
    var moneySection by remember { mutableStateOf<Section?>(null) }
    val friendsViewModel: FriendsViewModel = viewModel()
    // Money handles back itself (sections → overview → hub).
    BackHandler(enabled = area == Area.OFFICE && officeTab != OfficeTab.TODAY) { officeTab = OfficeTab.TODAY }
    BackHandler(enabled = (area == Area.OFFICE && officeTab == OfficeTab.TODAY) || area == Area.PROFILE || area == Area.SYNC) { area = Area.HUB }

    // A friend's file opened from WhatsApp / Files → import it and show the Friends tab.
    LaunchedEffect(pendingImport) {
        if (pendingImport != null) {
            area = Area.OFFICE; officeTab = OfficeTab.FRIENDS
            friendsViewModel.importFile(pendingImport)
            onImportConsumed()
        }
    }
    // "Leave…" on a reminder → open that day in the calendar.
    LaunchedEffect(pendingMarkDate) {
        if (pendingMarkDate != null) { area = Area.OFFICE; officeTab = OfficeTab.CALENDAR }
    }
    val goHome = { area = Area.HUB }
    SlideSwitch(area, forward = { old, new -> new.ordinal > old.ordinal }) { a ->
        when (a) {
            Area.HUB -> HubScreen(
                onOpenOffice = { officeTab = OfficeTab.TODAY; area = Area.OFFICE },
                onOpenMoney = { area = Area.MONEY },
                onOpenProfile = { area = Area.PROFILE },
                onOpenSync = { area = Area.SYNC },
            )
            Area.OFFICE -> OfficeTracker(officeTab, { officeTab = it }, goHome, friendsViewModel, pendingMarkDate, onMarkDateConsumed)
            Area.MONEY -> FinanceRoot(openSection = moneySection, onSectionConsumed = { moneySection = null }, onExit = goHome)
            Area.PROFILE -> ProfileScreen(onAuthenticated, onOpenBackup = { moneySection = Section.BACKUP; area = Area.MONEY }, onBack = goHome)
            Area.SYNC -> SyncScreen(onBack = goHome)
        }
    }
}

/** Bottom bar on phones; switches to a navigation rail on tablets / landscape automatically. */
@Composable
private fun OfficeTracker(
    tab: OfficeTab,
    onTab: (OfficeTab) -> Unit,
    onHome: () -> Unit,
    friendsViewModel: FriendsViewModel,
    pendingMarkDate: LocalDate?,
    onMarkDateConsumed: () -> Unit,
) {
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            OfficeTab.entries.forEach { t ->
                item(
                    selected = tab == t,
                    onClick = { onTab(t) },
                    icon = { Icon(t.icon, contentDescription = null) },
                    label = { NavLabel(t.label) },
                )
            }
        },
    ) {
        // Tabs slide in the direction of travel along the bar.
        SlideSwitch(tab, forward = { old, new -> new.ordinal > old.ordinal }) { t ->
            when (t) {
                OfficeTab.TODAY -> HomeScreen(onOpenCalendar = { onTab(OfficeTab.CALENDAR) }, onBack = onHome)
                OfficeTab.CALENDAR -> CalendarScreen(openDate = pendingMarkDate, onOpenDateConsumed = onMarkDateConsumed)
                OfficeTab.INSIGHTS -> InsightsScreen()
                OfficeTab.FRIENDS -> FriendsScreen(friendsViewModel)
            }
        }
    }
}

/**
 * Keep bar labels on one line and stop very large system font sizes from overflowing them
 * (the rest of the app still follows the user's font size).
 */
@Composable
private fun NavLabel(text: String) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.15f))) {
        Text(text, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AppBadge(modifier: Modifier = Modifier) {
    // Same navy as the launcher icon background, so the logo looks identical in the app.
    Box(modifier.clip(RoundedCornerShape(28.dp)).background(Color(0xFF000521))) {
        Image(painterResource(R.mipmap.ic_launcher_foreground), contentDescription = null, Modifier.fillMaxSize())
    }
}

@Composable
private fun LockScreen(name: String?, onUnlock: () -> Unit) {
    // Prompt straight away; the button is there if the user cancels.
    LaunchedEffect(Unit) { onUnlock() }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(HeroGradient)).systemBarsPadding().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppBadge(Modifier.size(120.dp))
            Text(
                if (name.isNullOrBlank()) "Wizsy is locked" else "Welcome back, ${name.substringBefore(' ')}",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center,
            )
            Text("Unlock to continue.", color = Color.White.copy(alpha = 0.85f))
            Button(onClick = onUnlock, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = HeroGradient.first())) {
                Icon(Icons.Filled.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text("Unlock")
            }
        }
    }
}

@Composable
private fun CreateProfileScreen(onAuthenticated: () -> Unit, viewModel: ProfileViewModel) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var company by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var biometric by rememberSaveable { mutableStateOf(false) }
    val biometricAvailable = remember { AppLock.isAvailable(context) }

    fun create() = viewModel.createProfile(name, company, role, target.toIntOrNull(), biometric)

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).systemBarsPadding().imePadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppBadge(Modifier.size(96.dp).align(Alignment.CenterHorizontally))
        Text("Welcome!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(
            "Create your profile to start tracking office days and money.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
        ProfileFields(name, { name = it }, company, { company = it }, role, { role = it })
        OutlinedTextField(
            value = target,
            onValueChange = { target = it.filter(Char::isDigit).take(2) },
            label = { Text("Office days needed this month (optional)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        if (biometricAvailable) {
            SwitchRow(
                title = "Lock with biometrics",
                subtitle = "Use fingerprint, face or screen lock to open the app.",
                checked = biometric,
                onCheckedChange = { biometric = it },
            )
        }
        Button(
            onClick = {
                val activity = context as? androidx.fragment.app.FragmentActivity
                if (biometric && activity != null) {
                    AppLock.authenticate(activity, "Confirm biometric lock", onSuccess = { onAuthenticated(); create() })
                } else create()
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Create profile") }
    }
}
