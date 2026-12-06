package com.charan.officetracker.finance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.security.AppLock
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun FinanceCalendarScreen(s: FinanceSnapshot) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    var kindFilter by remember { mutableStateOf<EventKind?>(null) }
    val events = remember(s, month) { Ledger.events(s, DateRange.month(month)) }
    val shown = events.filter { kindFilter == null || it.kind == kindFilter }
    val byDay = shown.groupBy { it.date }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.minusMonths(1); selected = null }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") }
                Text("${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { month = month.plusMonths(1); selected = null }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") }
            }
        }
        item { Selector("Show", kindFilter, EventKind.entries.map { it to it.label }, { kindFilter = it }, allowNone = true, noneLabel = "All activities") }
        item { MonthGrid(month, byDay, selected) { selected = if (selected == it) null else it } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventStatus.entries.forEach { st -> StatusChip(st.label, eventStatusColor(st)) }
            }
        }
        val list = selected?.let { d -> shown.filter { it.date == d } } ?: shown
        if (list.isEmpty()) item { EmptyState(if (selected != null) "Nothing on ${Dates.show(selected!!)}." else "Nothing scheduled this month.") }
        items(list) { EventRow(it) }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, byDay: Map<LocalDate, List<FinEvent>>, selected: LocalDate?, onSelect: (LocalDate) -> Unit) {
    val first = month.atDay(1)
    val offset = first.dayOfWeek.value - 1 // Monday first
    val cells = offset + month.lengthOfMonth()
    val today = LocalDate.now()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row { listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
        (0 until (cells + 6) / 7).forEach { week ->
            Row {
                (0 until 7).forEach { col ->
                    val index = week * 7 + col - offset
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                        if (index in 0 until month.lengthOfMonth()) {
                            val date = month.atDay(index + 1)
                            val evs = byDay[date].orEmpty()
                            val isSel = date == selected
                            Column(
                                Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                                    .then(if (date == today) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)) else Modifier)
                                    .clickable { onSelect(date) },
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                            ) {
                                Text("${index + 1}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    evs.map { it.status }.distinct().take(3).forEach { st ->
                                        Box(Modifier.size(5.dp).clip(CircleShape).background(eventStatusColor(st)))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FinanceSettingsScreen(vm: FinanceViewModel) {
    val s by vm.settings.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            FinCard {
                SectionHeader("Security & privacy")
                SwitchLine("Ask for device authentication to open Money", s.requireAuth, { on ->
                    val activity = context as? androidx.fragment.app.FragmentActivity
                    if (!on && activity != null && AppLock.isAvailable(context)) AppLock.authenticate(activity, "Turn off Money lock", onSuccess = { vm.updateSettings { it.copy(requireAuth = false) } })
                    else vm.updateSettings { it.copy(requireAuth = on) }
                })
                if (!AppLock.isAvailable(context)) Text("Set a screen lock on your phone to protect money data.", color = NegativeColor, style = MaterialTheme.typography.bodySmall)
                Text("Money data is stored in an encrypted database on this phone and is never uploaded automatically. " +
                    "UPI PINs, passwords, CVVs and OTPs are never stored.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            FinCard {
                SectionHeader("Notifications")
                SwitchLine("Upcoming scheduled payments", s.notifyPayments, { v -> vm.updateSettings { it.copy(notifyPayments = v) } })
                SwitchLine("Credit card bills", s.notifyCards, { v -> vm.updateSettings { it.copy(notifyCards = v) } })
                SwitchLine("High credit utilization", s.notifyUtilization, { v -> vm.updateSettings { it.copy(notifyUtilization = v) } })
                SwitchLine("RD installments & missed installments", s.notifyRd, { v -> vm.updateSettings { it.copy(notifyRd = v) } })
                SwitchLine("FD maturity & interest payouts", s.notifyFd, { v -> vm.updateSettings { it.copy(notifyFd = v) } })
                SwitchLine("Low account balance", s.notifyLowBalance, { v -> vm.updateSettings { it.copy(notifyLowBalance = v) } })
                SwitchLine("SMS transactions to review", s.notifySms, { v -> vm.updateSettings { it.copy(notifySms = v) } })
                var days by remember(s.reminderDays) { mutableStateOf(s.reminderDays.toString()) }
                NumberInput(days, { days = it.take(2); it.toIntOrNull()?.let { d -> vm.updateSettings { st -> st.copy(reminderDays = d.coerceIn(0, 30)) } } }, "Remind days before due")
                var util by remember(s.utilizationThresholdPct) { mutableStateOf(s.utilizationThresholdPct.toString()) }
                NumberInput(util, { util = it.take(3); it.toIntOrNull()?.let { u -> vm.updateSettings { st -> st.copy(utilizationThresholdPct = u.coerceIn(1, 100)) } } }, "High utilization above (%)")
                var low by remember(s.lowBalanceThreshold) { mutableStateOf(Money.toInput(s.lowBalanceThreshold)) }
                AmountInput(low, { low = it; it.paise()?.let { p -> vm.updateSettings { st -> st.copy(lowBalanceThreshold = p) } } }, "Low balance below")
            }
        }
        item {
            FinCard {
                SectionHeader("Retirement assumptions")
                var age by remember(s.currentAge) { mutableStateOf(s.currentAge.toString()) }
                var ret by remember(s.retirementAge) { mutableStateOf(s.retirementAge.toString()) }
                NumberInput(age, { age = it.take(2); it.toIntOrNull()?.let { a -> vm.updateSettings { st -> st.copy(currentAge = a) } } }, "Your current age")
                NumberInput(ret, { ret = it.take(2); it.toIntOrNull()?.let { a -> vm.updateSettings { st -> st.copy(retirementAge = a) } } }, "Retirement age")
            }
        }
    }
}
