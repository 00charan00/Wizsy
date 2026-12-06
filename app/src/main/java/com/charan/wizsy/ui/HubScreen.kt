@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.wizsy.data.DayEntity
import com.charan.wizsy.data.DayStatus
import com.charan.wizsy.data.dayStatus
import com.charan.wizsy.data.effectivePlan
import com.charan.wizsy.data.isHolidayDate
import com.charan.wizsy.data.label
import com.charan.wizsy.finance.domain.DateRange
import com.charan.wizsy.finance.domain.EventStatus
import com.charan.wizsy.finance.domain.FinEvent
import com.charan.wizsy.finance.domain.Ledger
import com.charan.wizsy.finance.domain.Money
import com.charan.wizsy.finance.domain.Period
import com.charan.wizsy.finance.ui.FinanceViewModel
import com.charan.wizsy.sync.DeviceRole
import com.charan.wizsy.sync.SyncStore
import com.charan.wizsy.ui.theme.HeroGradient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * App home: greeting, a one-line summary of the day, and the two trackers with the figures that matter today.
 * Money figures are hidden while the Money lock is on.
 */
@Composable
fun HubScreen(
    onOpenOffice: () -> Unit,
    onOpenMoney: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSync: () -> Unit,
    profileViewModel: ProfileViewModel = viewModel(),
    insightsViewModel: InsightsViewModel = viewModel(),
    trackerViewModel: TrackerViewModel = viewModel(),
    financeViewModel: FinanceViewModel = viewModel(),
) {
    val settings by profileViewModel.settings.collectAsState()
    val state by insightsViewModel.state.collectAsState()
    val financeSettings by financeViewModel.settings.collectAsState()
    val role by financeViewModel.role.collectAsState()
    val context = LocalContext.current
    val lastSync = remember { SyncStore.get(context).lastPeer() }
    val home = state.home
    val today = state.today
    val moneyLocked = financeSettings.requireAuth

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                actions = {
                    IconButton(onClick = onOpenSync) { Icon(Icons.Filled.Sync, "Sync devices") }
                    IconButton(onClick = onOpenProfile) { Icon(Icons.Filled.AccountCircle, "Profile", Modifier.size(28.dp)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---- Greeting
            AnimatedEntrance(0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(greeting(settings?.profileName), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(dayLine(today, home.today), style = MaterialTheme.typography.bodyLarge)
                }
            }

            // ---- Office tracker
            val status = home.today?.dayStatus()
            val stats = home.current
            val dayOff = isHolidayDate(today, home.today)
            AnimatedEntrance(1) {
                TrackerCard(
                    title = "Office tracker",
                    icon = Icons.Filled.Work,
                    gradient = HeroGradient,
                    headline = when {
                        status != null -> "Today: ${status.label()}"
                        dayOff -> "Day off today"
                        else -> "Today isn't marked yet"
                    },
                    onClick = onOpenOffice,
                ) {
                    val target = stats.target
                    if (target != null && target > 0) {
                        val done = stats.totalOffice
                        OnGradientText("$done of $target office days this month")
                        LinearProgressIndicator(
                            progress = { (done.toFloat() / target).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = Color.White, trackColor = Color.White.copy(alpha = 0.25f), drawStopIndicator = {},
                        )
                        OnGradientText(if (stats.remaining == 0) "Target reached — nice work!" else "${stats.remaining} more needed", dim = true)
                    } else {
                        OnGradientText("${stats.totalOffice} office days this month")
                    }
                    home.nextOfficeDay?.let { OnGradientText("Next office day: ${relativeDay(it, today)}", dim = true) }
                    home.needsMarking.size.takeIf { it > 0 }?.let { OnGradientText("$it earlier day${if (it == 1) "" else "s"} still to mark", dim = true) }
                    // Quick mark straight from home (Leave needs details, so it stays in the tracker).
                    if (status == null && !dayOff) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            listOf(DayStatus.OFFICE, DayStatus.WFH).forEach { s ->
                                FilledTonalButton(
                                    onClick = { trackerViewModel.setStatus(today, s) },
                                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                ) { Text("Mark ${s.label()}") }
                            }
                        }
                    }
                }
            }

            // ---- Money tracker
            AnimatedEntrance(2) {
                if (moneyLocked) {
                    TrackerCard(
                        title = "Money tracker", icon = Icons.Filled.CurrencyRupee, gradient = MoneyGradient,
                        headline = "Protected", trailingIcon = Icons.Filled.Lock, onClick = onOpenMoney,
                    ) { OnGradientText("Unlock to see balances, bills and deposits", dim = true) }
                } else {
                    val snapshot by financeViewModel.snapshot.collectAsState()
                    val snap = snapshot
                    val nw = remember(snap) { snap?.let { Ledger.netWorth(it) } }
                    val month = remember(snap) { snap?.let { Ledger.flow(it, DateRange.of(Period.MONTH)) } }
                    val nextDue = remember(snap) {
                        snap?.let { s -> Ledger.events(s, DateRange(today.minusDays(7), today.plusDays(30)), today).filter { it.status != EventStatus.COMPLETED }.minByOrNull { it.date } }
                    }
                    TrackerCard(
                        title = "Money tracker", icon = Icons.Filled.CurrencyRupee, gradient = MoneyGradient,
                        headline = nw?.let { "Available ${Money.format(it.available, false)}" } ?: "Accounts, bills and deposits",
                        onClick = onOpenMoney,
                    ) {
                        month?.let { OnGradientText("This month: in ${Money.compact(it.income)} · spent ${Money.compact(it.netExpense)}") }
                        nw?.let { OnGradientText("Net worth ${Money.compact(it.netWorth)}", dim = true) }
                        nextDue?.let { e ->
                            OnGradientText(
                                (if (e.status == EventStatus.OVERDUE) "Overdue: " else "Next: ") + e.title +
                                    (e.amount?.let { " · ${Money.format(it, false)}" } ?: "") + " · ${relativeDay(e.date, today)}",
                                dim = true,
                            )
                        }
                        if (role == DeviceRole.MAIN) snap?.pendingSms?.size?.takeIf { it > 0 }?.let {
                            OnGradientText("$it SMS transaction${if (it == 1) "" else "s"} to review", dim = true)
                        }
                    }
                }
            }

            // ---- Coming up (money events, only while Money is unlocked)
            if (!moneyLocked) {
                val snapshot by financeViewModel.snapshot.collectAsState()
                val upcoming = remember(snapshot) {
                    snapshot?.let { s -> Ledger.events(s, DateRange(today.minusDays(7), today.plusDays(7)), today).filter { it.status != EventStatus.COMPLETED }.sortedBy { it.date }.take(4) }.orEmpty()
                }
                if (upcoming.isNotEmpty()) AnimatedEntrance(3) {
                    DashboardCard("Coming up this week") {
                        upcoming.forEach { e -> UpcomingRow(e, today) }
                    }
                }
            }

            // ---- Device sync
            AnimatedEntrance(4) {
                OutlinedCard(onClick = onOpenSync, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Sync, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (role == DeviceRole.MAIN) "Sync with your tablet" else "Sync with your phone", style = MaterialTheme.typography.titleMedium)
                            Text(lastSyncText(lastSync), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                    }
                }
            }
        }
    }
}

private val MoneyGradient = listOf(Color(0xFF0F766E), Color(0xFF134E4A))

/** One friendly line about today, under the greeting. */
private fun dayLine(today: LocalDate, day: DayEntity?): String {
    val status = day?.dayStatus()
    return when {
        status == DayStatus.LEAVE -> "You're on leave today — enjoy the break."
        status == DayStatus.OFFICE -> "You're in the office today."
        status == DayStatus.WFH -> "Working from home today."
        status == DayStatus.HOLIDAY_WORK -> "Working on a holiday — it's been noted."
        isHolidayDate(today, day) -> "It's your day off. Relax!"
        effectivePlan(today, day) != null -> "You're planned for ${effectivePlan(today, day)!!.label().lowercase()} today."
        else -> "Here's your day at a glance."
    }
}

private fun relativeDay(date: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days == 0L -> "today"
        days == 1L -> "tomorrow"
        days == -1L -> "yesterday"
        days < 0 -> "${-days} days ago"
        days < 7 -> date.format(DateTimeFormatter.ofPattern("EEEE"))
        else -> date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }
}

@Composable
private fun UpcomingRow(e: FinEvent, today: LocalDate) {
    val overdue = e.status == EventStatus.OVERDUE
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                (if (overdue) "Overdue · " else "") + "${e.kind.label} · ${relativeDay(e.date, today)}",
                style = MaterialTheme.typography.bodySmall,
                color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        e.amount?.let { Text(Money.format(it, false), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun OnGradientText(text: String, dim: Boolean = false) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = if (dim) 0.85f else 1f))
}

@Composable
private fun TrackerCard(
    title: String,
    icon: ImageVector,
    gradient: List<Color>,
    headline: String,
    onClick: () -> Unit,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Column(
            Modifier.fillMaxWidth().background(Brush.linearGradient(gradient)).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    Text(headline, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Icon(trailingIcon, null, tint = Color.White)
            }
            content()
        }
    }
}
