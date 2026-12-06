@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.charan.officetracker.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.location.OfficeGeofence
import com.charan.officetracker.notify.Notifications
import java.util.Locale

private val RadiusOptions = listOf(100, 200, 500)

/** Reminder and GPS auto-mark settings, shown as sections on the Profile page. */
@Composable
fun ReminderAndLocationSettings(viewModel: TrackerViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    // Re-read permission state after each permission result.
    var permissionTick by remember { mutableIntStateOf(0) }
    val hasForeground = remember(permissionTick) { OfficeGeofence.hasForegroundPermission(context) }
    val hasBackground = remember(permissionTick) { OfficeGeofence.hasBackgroundPermission(context) }
    var afterForeground by remember { mutableStateOf<(() -> Unit)?>(null) }
    var explainBackground by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.setRemindersEnabled(granted)
    }
    val backgroundLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionTick++
        if (granted) viewModel.setAutoMarkEnabled(true)
    }
    val foregroundLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permissionTick++
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) afterForeground?.invoke()
        afterForeground = null
    }

    fun withForeground(action: () -> Unit) {
        if (OfficeGeofence.hasForegroundPermission(context)) action()
        else {
            afterForeground = action
            foregroundLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    fun enableAutoMark() = withForeground {
        if (OfficeGeofence.hasBackgroundPermission(context)) viewModel.setAutoMarkEnabled(true)
        else explainBackground = true
    }

    SettingsCard {
        SectionTitle(Icons.Filled.Notifications, "Reminders")
        SwitchRow(
            title = "Reminders",
            subtitle = "Every hour (9 AM–9 PM) until today is marked — on weekdays and any planned day, not holidays. " +
                "Plus 9:30 PM: tomorrow's plan.",
            checked = settings.remindersEnabled,
            onCheckedChange = { on ->
                if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.canPost(context)) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else viewModel.setRemindersEnabled(on)
            },
        )
    }

    SettingsCard {
        SectionTitle(Icons.Filled.LocationOn, "Auto-mark by location")
        Text(
            if (settings.hasOffice) "Office: ${formatLatLng(settings.officeLatitude, settings.officeLongitude)}" else "Office not set — set it while you're at the office.",
            style = MaterialTheme.typography.bodyMedium,
        )
        FilledTonalButton(onClick = { withForeground { viewModel.useCurrentLocationAsOffice() } }) {
            Icon(Icons.Filled.Business, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
            Text(if (settings.hasOffice) "I'm at office — update" else "I'm at office — save location")
        }
        Text(
            if (settings.hasHome) "Home: ${formatLatLng(settings.homeLatitude, settings.homeLongitude)}" else "Home not set — set it while you're at home.",
            style = MaterialTheme.typography.bodyMedium,
        )
        FilledTonalButton(onClick = { withForeground { viewModel.useCurrentLocationAsHome() } }) {
            Icon(Icons.Filled.Home, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
            Text(if (settings.hasHome) "I'm at home — update" else "I'm at home — save location")
        }
        Text("Detection radius", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RadiusOptions.forEach { meters ->
                FilterChip(
                    selected = settings.officeRadiusMeters == meters,
                    onClick = { viewModel.setOfficeRadius(meters) },
                    label = { Text("$meters m") },
                )
            }
        }
        SwitchRow(
            title = "Auto-mark Office / WFH",
            subtitle = "Office: after ~10 minutes there. Home: if you're home on a working day after 12 PM, marks WFH " +
                "(a later office visit changes it to Office). Never overwrites what you marked yourself.",
            checked = settings.autoMarkEnabled && hasForeground && hasBackground,
            enabled = settings.hasOffice || settings.hasHome,
            onCheckedChange = { on -> if (on) enableAutoMark() else viewModel.setAutoMarkEnabled(false) },
        )
        if (settings.autoMarkEnabled && (!hasForeground || !hasBackground)) {
            Text(
                "Location permission is missing, so auto-mark is paused. Turn the switch on again to grant it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    if (explainBackground) {
        AlertDialog(
            onDismissRequest = { explainBackground = false },
            icon = { Icon(Icons.Filled.LocationOn, null) },
            title = { Text("Allow location all the time") },
            text = {
                Text(
                    "To mark office days while the app is closed, choose \"Allow all the time\" on the next screen. " +
                        "Your location is only checked against your office area and never leaves this phone."
                )
            },
            confirmButton = {
                Button(onClick = {
                    explainBackground = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { explainBackground = false }) { Text("Not now") } },
        )
    }
}

@Composable
internal fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).animateContentSize(Motion.tween()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
internal fun SectionTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun SwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

private fun formatLatLng(lat: Double?, lng: Double?) =
    String.format(Locale.US, "%.5f, %.5f", lat, lng)
