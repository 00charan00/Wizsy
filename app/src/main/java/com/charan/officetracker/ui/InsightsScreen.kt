@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.officetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.officetracker.data.DayPlan
import com.charan.officetracker.data.DayStatus
import com.charan.officetracker.data.Labels
import com.charan.officetracker.data.label
import com.charan.officetracker.ui.theme.LocalStatusColors
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun InsightsScreen(viewModel: InsightsViewModel = viewModel(), trackerViewModel: TrackerViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val year = state.year
    val c = LocalStatusColors.current
    val currentMonth = YearMonth.from(state.today)

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Insights", fontWeight = FontWeight.Bold) }) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = viewModel::previousYear) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous year") }
                    SlideSwitch(year.year, forward = { old, new -> new > old }, modifier = Modifier.weight(1f)) {
                        Text("$it", Modifier.fillMaxWidth(), style = MaterialTheme.typography.headlineSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    FilledTonalIconButton(onClick = viewModel::nextYear) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next year") }
                }
            }
            item {
                AnimatedEntrance(1) {
                    val primary = MaterialTheme.colorScheme.primary
                    val onPrimary = MaterialTheme.colorScheme.onPrimary
                    TileGrid(
                        listOf(
                            { m -> MetricTile("Office days", "${year.office}", Icons.Filled.Business, c.office, c.onOffice, m) },
                            { m -> MetricTile("Avg / month", year.averagePerMonth?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "–", Icons.Filled.Insights, primary, onPrimary, m) },
                            { m -> MetricTile("Targets met", if (year.monthsWithTarget == 0) "–" else "${year.monthsMet}/${year.monthsWithTarget}", Icons.Filled.Flag, c.extra, c.onExtra, m) },
                            { m -> MetricTile("${DayPlan.MANDATORY_OFFICE.label()} attended", year.mandatoryPercent?.let { "$it%" } ?: "–", Icons.Filled.EventAvailable, c.mandatory, c.onMandatory, m) },
                            { m -> MetricTile(DayStatus.HOLIDAY_WORK.label(), "${year.holidayWork}", Icons.Filled.WorkHistory, c.holidayWork, c.onHolidayWork, m) },
                            { m -> MetricTile("${DayPlan.HOLIDAY.label()}s (incl. weekends)", "${year.holidays}", Icons.Filled.Celebration, c.holiday, c.onHoliday, m) },
                            { m -> MetricTile(Labels.PROD_SUPPORT, "${year.prodSupport}", Icons.Filled.SupportAgent, c.prodSupport, Color.White, m) },
                            { m -> MetricTile(Labels.PROD_DEPLOYMENT, "${year.deployments}", Icons.Filled.RocketLaunch, c.prodDeployment, Color.White, m) },
                        )
                    )
                }
            }
            item {
                AnimatedEntrance(2) {
                DashboardCard("Office days by month") {
                    StackedBarChart(
                        bars = year.months.map { m ->
                            BarGroup(
                                label = m.month.month.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                segments = listOf(
                                    ChartSegment(m.stats.officeMandatory.toFloat(), c.mandatory),
                                    ChartSegment(m.stats.officeSelf.toFloat(), c.selfOffice),
                                    ChartSegment(m.stats.extraOffice.toFloat(), c.extra),
                                ),
                                target = m.stats.target,
                                highlighted = m.month == currentMonth,
                            )
                        },
                        chartHeight = 190.dp,
                    )
                    ChartLegend(officeChartLegend())
                }
                }
            }
            item {
                AnimatedEntrance(3) {
                DashboardCard("Where you worked") {
                    StackedBarChart(
                        bars = year.months.map { m ->
                            BarGroup(
                                label = m.month.month.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                segments = listOf(
                                    ChartSegment(m.stats.totalOffice.toFloat(), c.office),
                                    ChartSegment(m.stats.wfh.toFloat(), c.wfh),
                                    ChartSegment(m.stats.leave.toFloat(), c.leave),
                                    ChartSegment(m.stats.holidayWork.toFloat(), c.holidayWork),
                                ),
                                highlighted = m.month == currentMonth,
                            )
                        },
                        chartHeight = 160.dp,
                    )
                    ChartLegend(listOf(c.office to DayStatus.OFFICE.label(), c.wfh to DayStatus.WFH.label(), c.leave to DayStatus.LEAVE.label(), c.holidayWork to DayStatus.HOLIDAY_WORK.label()))
                }
                }
            }
            item {
                AnimatedEntrance(4) {
                DashboardCard("Work mix") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        val total = year.office + year.wfh + year.leaveDays
                        DonutChart(
                            listOf(
                                ChartSegment(year.office.toFloat(), c.office),
                                ChartSegment(year.wfh.toFloat(), c.wfh),
                                ChartSegment(year.leaveDays.toFloat(), c.leave),
                                ChartSegment(year.holidayWork.toFloat(), c.holidayWork),
                            ),
                            Modifier.width(130.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (total == 0) "–" else "${year.office * 100 / total}%", style = MaterialTheme.typography.headlineSmall)
                                Text("in office", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MixRow(c.office, "Office", year.office)
                            MixRow(c.wfh, "WFH", year.wfh)
                            MixRow(c.leave, "Leave", year.leaveDays)
                            MixRow(c.holidayWork, DayStatus.HOLIDAY_WORK.label(), year.holidayWork)
                            MixRow(c.holiday, DayPlan.HOLIDAY.label() + "s", year.holidays)
                        }
                    }
                }
                }
            }
            item {
                AnimatedEntrance(5) {
                DashboardCard("Office days by weekday") {
                    val rows = year.officeByWeekday.filter { (dow, count) ->
                        count > 0 || (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY)
                    }
                    HorizontalBars(rows.map { (dow, count) -> dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()) to count }, color = c.office)
                }
                }
            }
            item {
                var editLeave by remember { mutableStateOf(false) }
                AnimatedEntrance(6) { LeaveBalanceCard(year.leave, onEdit = { editLeave = true }, title = "Leave used in ${year.year}") }
                if (editLeave) {
                    LeaveAllowanceDialog(
                        year.leave,
                        onDismiss = { editLeave = false },
                        onSave = { a, s, cas -> trackerViewModel.setLeaveAllowance(year.year, a, s, cas); editLeave = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun MixRow(color: Color, label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(10.dp), shape = RoundedCornerShape(3.dp), color = color) {}
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.widthIn(min = 80.dp))
        Text("$value", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
