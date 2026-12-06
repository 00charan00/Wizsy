@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.officetracker.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.officetracker.data.*
import com.charan.officetracker.ui.theme.LocalStatusColors
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onOpenCalendar: () -> Unit,
    onOpenInsights: () -> Unit,
    insightsViewModel: InsightsViewModel = viewModel(),
    trackerViewModel: TrackerViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
) {
    val state by insightsViewModel.state.collectAsState()
    val settings by profileViewModel.settings.collectAsState()
    val leaveSummaries by trackerViewModel.leaveSummaries.collectAsState()
    val home = state.home
    val leave = leaveSummaries[state.today.year] ?: LeaveSummary(state.today.year, null, emptyMap(), 0)
    var editTarget by remember { mutableStateOf(false) }
    var editLeave by remember { mutableStateOf(false) }
    var markDate by remember { mutableStateOf<java.time.LocalDate?>(null) }
    var askedLeave by rememberSaveable { mutableStateOf(false) }

    // Ask for this year's leave entitlement once per session if it hasn't been entered.
    LaunchedEffect(state.loaded, leave.allowance) {
        if (state.loaded && leave.allowance == null && !askedLeave) {
            askedLeave = true
            editLeave = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(greeting(settings?.profileName), fontWeight = FontWeight.Bold)
                        Text(
                            state.today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { AnimatedEntrance(0) { SummaryCard(home.currentMonth, home.current, onEditTarget = { editTarget = true }) } }
            item {
                AnimatedEntrance(1) {
                    TodayCard(
                        date = state.today,
                        today = home.today,
                        onMark = { trackerViewModel.setStatus(state.today, it) },
                        onLeave = { markDate = state.today },
                    )
                }
            }
            if (home.needsMarking.isNotEmpty()) {
                item(key = "needsMarking") {
                    NeedsMarkingCard(home.needsMarking, onMark = { d, s -> trackerViewModel.setStatus(d, s) }, onLeave = { markDate = it }, modifier = Modifier.animateItem())
                }
            }
            item(key = "breakdown") { AnimatedEntrance(2, Modifier.animateItem()) { MonthBreakdownCard(home.current, onOpenCalendar) } }
            item(key = "recent") { AnimatedEntrance(3, Modifier.animateItem()) { RecentMonthsCard(home.recentMonths, home.currentMonth, onOpenInsights) } }
            item(key = "leave") { AnimatedEntrance(4, Modifier.animateItem()) { LeaveBalanceCard(leave, onEdit = { editLeave = true }) } }
        }
    }

    if (editTarget) {
        TargetDialog(
            month = home.currentMonth,
            current = home.current.target,
            planned = home.current.planned,
            onDismiss = { editTarget = false },
            onSave = { trackerViewModel.setTarget(home.currentMonth, it); editTarget = false },
        )
    }
    if (editLeave) {
        LeaveAllowanceDialog(
            leave,
            onDismiss = { editLeave = false },
            onSave = { a, s, c -> trackerViewModel.setLeaveAllowance(leave.year, a, s, c); editLeave = false },
        )
    }
    markDate?.let { date ->
        MarkDaySheet(
            date = date,
            day = if (date == state.today) home.today else null,
            leave = leaveSummaries[date.year],
            onDismiss = { markDate = null },
            onMark = { status, type -> trackerViewModel.setStatus(date, status, type); markDate = null },
        )
    }
}

private fun greeting(name: String?): String {
    val hour = LocalTime.now().hour
    val part = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val first = name?.trim()?.substringBefore(' ').orEmpty()
    return if (first.isEmpty()) part else "$part, $first"
}

@Composable
internal fun officeChartLegend(): List<Pair<Color, String>> {
    val c = LocalStatusColors.current
    return listOf(
        c.mandatory to "Office on ${DayPlan.MANDATORY_OFFICE.label().lowercase()}",
        c.selfOffice to "Office on ${DayPlan.SELF_OFFICE.label().lowercase()}",
        c.extra to Labels.EXTRA_OFFICE,
        MaterialTheme.colorScheme.onSurface to "- - Target",
    )
}

@Composable
internal fun DashboardCard(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Professional look: flat surface with a hairline border instead of shadows.
    OutlinedCard(
        modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp).animateContentSize(Motion.tween()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                action?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun TodayCard(date: java.time.LocalDate, today: DayEntity?, onMark: (DayStatus?) -> Unit, onLeave: () -> Unit) {
    val c = LocalStatusColors.current
    val status = today?.dayStatus()
    DashboardCard("Today") {
        PlanTags(today, date, emptyText = "Nothing planned for today")
        if (isHolidayDate(date, today)) {
            // Weekend / holiday: only Holiday work applies (tap again to clear).
            val working = status == DayStatus.HOLIDAY_WORK
            Text(
                if (working) "You're marked as working on this holiday." else "Enjoy your holiday. Working today (e.g. a deployment)? Mark it as Holiday work.",
                style = MaterialTheme.typography.bodyMedium,
            )
            StatusPill(
                label = (if (working) "✓ " else "") + DayStatus.HOLIDAY_WORK.label(),
                color = if (working) c.holidayWork else c.holidayWork.copy(alpha = 0.16f),
                onColor = if (working) c.onHolidayWork else c.holidayWork,
            ) { onMark(if (working) null else DayStatus.HOLIDAY_WORK) }
            return@DashboardCard
        }
        Text(
            when {
                status == DayStatus.LEAVE -> "You're on ${today.leave()?.label()?.plus(" ")?.lowercase() ?: ""}leave today."
                status != null -> "You're marked as ${status.label()} today" + if (today.autoMarked) " (from location)." else "."
                else -> "Where are you working today?"
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple(DayStatus.OFFICE, c.office, c.onOffice),
                Triple(DayStatus.WFH, c.wfh, c.onWfh),
                Triple(DayStatus.LEAVE, c.leave, c.onLeave),
            ).forEach { (s, color, onColor) ->
                val selected = status == s
                StatusPill(
                    label = (if (selected) "✓ " else "") + s.label() + if (s == DayStatus.LEAVE) "…" else "",
                    color = if (selected) color else color.copy(alpha = 0.16f),
                    onColor = if (selected) onColor else color,
                ) { if (s == DayStatus.LEAVE) onLeave() else onMark(s) }
            }
        }
    }
}

@Composable
private fun MonthBreakdownCard(stats: MonthStats, onOpenCalendar: () -> Unit) {
    val c = LocalStatusColors.current
    val segments = listOf(
        ChartSegment(stats.officeMandatory.toFloat(), c.mandatory, "Office on ${DayPlan.MANDATORY_OFFICE.label().lowercase()}"),
        ChartSegment(stats.officeSelf.toFloat(), c.selfOffice, "Office on ${DayPlan.SELF_OFFICE.label().lowercase()}"),
        ChartSegment(stats.extraOffice.toFloat(), c.extra, Labels.EXTRA_OFFICE),
        ChartSegment(stats.wfh.toFloat(), c.wfh, DayStatus.WFH.label()),
        ChartSegment(stats.leave.toFloat(), c.leave, DayStatus.LEAVE.label()),
        ChartSegment(stats.holidayWork.toFloat(), c.holidayWork, DayStatus.HOLIDAY_WORK.label()),
    )
    DashboardCard(
        "This month",
        action = { TextButton(onClick = onOpenCalendar) { Text("Calendar"); Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) } },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            DonutChart(segments, Modifier.width(130.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedNumber(stats.totalOffice + stats.wfh + stats.leave + stats.holidayWork, style = MaterialTheme.typography.headlineMedium)
                    Text("days logged", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                segments.forEach { s -> LegendValue(s.color, s.label, s.value.toInt()) }
                LegendValue(c.holiday, DayPlan.HOLIDAY.label(), stats.holidays)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendValue(c.prodSupport, Labels.PROD_SUPPORT, stats.prodSupport)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendValue(c.prodDeployment, Labels.PROD_DEPLOYMENT, stats.deployments)
        }
    }
}

@Composable
private fun LegendValue(color: Color, label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(10.dp), shape = RoundedCornerShape(3.dp), color = color) {}
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.widthIn(min = 100.dp))
        Text("$value", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RecentMonthsCard(months: List<MonthSummary>, current: YearMonth, onOpenInsights: () -> Unit) {
    val c = LocalStatusColors.current
    DashboardCard(
        "Last 6 months",
        action = { TextButton(onClick = onOpenInsights) { Text("Insights"); Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) } },
    ) {
        StackedBarChart(
            bars = months.map { m ->
                BarGroup(
                    label = m.month.format(DateTimeFormatter.ofPattern("MMM")),
                    segments = listOf(
                        ChartSegment(m.stats.officeMandatory.toFloat(), c.mandatory),
                        ChartSegment(m.stats.officeSelf.toFloat(), c.selfOffice),
                        ChartSegment(m.stats.extraOffice.toFloat(), c.extra),
                    ),
                    target = m.stats.target,
                    highlighted = m.month == current,
                )
            },
        )
        ChartLegend(officeChartLegend())
    }
}
