package com.charan.officetracker.ui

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
import com.charan.officetracker.R
import com.charan.officetracker.finance.ui.FinanceRoot
import com.charan.officetracker.finance.ui.Section
import com.charan.officetracker.security.AppLock
import com.charan.officetracker.ui.theme.HeroGradient
import java.time.LocalDate

private enum class Destination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Dashboard),
    MONEY("Money", Icons.Filled.CurrencyRupee),
    CALENDAR("Calendar", Icons.Filled.CalendarMonth),
    INSIGHTS("Insights", Icons.Filled.Insights),
    FRIENDS("Friends", Icons.Filled.Group),
    PROFILE("Profile", Icons.Filled.Person),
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

/** Bottom bar on phones; switches to a navigation rail on tablets / landscape automatically. */
@Composable
private fun MainNavigation(
    onAuthenticated: () -> Unit,
    pendingMarkDate: LocalDate?,
    onMarkDateConsumed: () -> Unit,
    pendingImport: Uri?,
    onImportConsumed: () -> Unit,
) {
    var current by rememberSaveable { mutableStateOf(Destination.HOME) }
    var moneySection by remember { mutableStateOf<Section?>(null) }
    val friendsViewModel: FriendsViewModel = viewModel()
    BackHandler(enabled = current != Destination.HOME) { current = Destination.HOME }

    // A friend's file opened from WhatsApp / Files → import it and show the Friends tab.
    LaunchedEffect(pendingImport) {
        if (pendingImport != null) {
            current = Destination.FRIENDS
            friendsViewModel.importFile(pendingImport)
            onImportConsumed()
        }
    }
    // "Leave…" on a reminder → open that day in the calendar.
    LaunchedEffect(pendingMarkDate) {
        if (pendingMarkDate != null) current = Destination.CALENDAR
    }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Destination.entries.forEach { d ->
                item(
                    selected = current == d,
                    onClick = { current = d },
                    icon = { Icon(d.icon, contentDescription = null) },
                    label = { NavLabel(d.label) },
                )
            }
        },
    ) {
        // Tabs slide in the direction of travel along the bar.
        SlideSwitch(current, forward = { old, new -> new.ordinal > old.ordinal }) { tab ->
            when (tab) {
                Destination.HOME -> HomeScreen(
                    onOpenCalendar = { current = Destination.CALENDAR },
                    onOpenInsights = { current = Destination.INSIGHTS },
                )
                Destination.CALENDAR -> CalendarScreen(openDate = pendingMarkDate, onOpenDateConsumed = onMarkDateConsumed)
                Destination.INSIGHTS -> InsightsScreen()
                Destination.FRIENDS -> FriendsScreen(friendsViewModel)
                Destination.MONEY -> FinanceRoot(openSection = moneySection, onSectionConsumed = { moneySection = null })
                Destination.PROFILE -> ProfileScreen(onAuthenticated, onOpenBackup = { moneySection = Section.BACKUP; current = Destination.MONEY })
            }
        }
    }
}

/**
 * Six tabs share a phone-width bar, so keep labels on one line and stop very large system font sizes
 * from overflowing them (the rest of the app still follows the user's font size).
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
    Box(modifier.clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF014C9F), Color(0xFF191164))))) {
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
                if (name.isNullOrBlank()) "Office Day Tracker is locked" else "Welcome back, ${name.substringBefore(' ')}",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center,
            )
            Text("Unlock to see your office days.", color = Color.White.copy(alpha = 0.85f))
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
            "Create your profile to start tracking office days.",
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
