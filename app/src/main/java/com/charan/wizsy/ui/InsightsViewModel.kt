package com.charan.wizsy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charan.wizsy.data.*
import kotlinx.coroutines.flow.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class MonthSummary(val month: YearMonth, val stats: MonthStats)

data class HomeData(
    val currentMonth: YearMonth,
    val current: MonthStats,
    val today: DayEntity?,
    val needsMarking: List<LocalDate>,
    val recentMonths: List<MonthSummary>,
    /** Next working day after today with an office plan (for "Next office day" on the home hub). */
    val nextOfficeDay: LocalDate? = null,
)

data class YearInsights(
    val year: Int,
    val months: List<MonthSummary>,
    val officeByWeekday: List<Pair<DayOfWeek, Int>>,
    val leave: LeaveSummary,
    val office: Int = 0,
    val wfh: Int = 0,
    val leaveDays: Int = 0,
    val holidays: Int = 0,
    val holidayWork: Int = 0,
    val prodSupport: Int = 0,
    val deployments: Int = 0,
    /** Mandatory office days that are in the past (or today and already marked). */
    val mandatoryDue: Int = 0,
    val mandatoryAttended: Int = 0,
    val monthsWithTarget: Int = 0,
    val monthsMet: Int = 0,
    val monthsElapsed: Int = 0,
) {
    val mandatoryPercent: Int? get() = if (mandatoryDue == 0) null else mandatoryAttended * 100 / mandatoryDue
    val averagePerMonth: Float? get() = if (monthsElapsed == 0) null else office.toFloat() / monthsElapsed
}

data class InsightsUiState(
    val today: LocalDate,
    val home: HomeData,
    val year: YearInsights,
    val loaded: Boolean = false,
)

/** Read-only, cross-month view of the data for the Home dashboard and Insights charts. */
class InsightsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = TrackerDatabase.get(app).dao()
    private val today = LocalDate.now()
    private val selectedYear = MutableStateFlow(today.year)

    val state: StateFlow<InsightsUiState> = combine(dao.allDays(), dao.allTargets(), dao.allowances(), selectedYear) { days, targets, allowances, year ->
        build(days, targets, allowances, year).copy(loaded = true)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), build(emptyList(), emptyList(), emptyList(), today.year))

    fun previousYear() = selectedYear.update { it - 1 }
    fun nextYear() = selectedYear.update { it + 1 }

    private fun build(days: List<DayEntity>, targets: List<MonthTargetEntity>, allowances: List<LeaveAllowanceEntity>, year: Int): InsightsUiState {
        val byDate = days.mapNotNull { d -> runCatching { LocalDate.parse(d.date) }.getOrNull()?.let { it to d } }.toMap()
        val byMonth = byDate.entries.groupBy({ YearMonth.from(it.key) }, { it.key to it.value }).mapValues { it.value.toMap() }
        val targetByMonth = targets.associate { it.yearMonth to it.targetDays }
        fun summary(ym: YearMonth) = MonthSummary(ym, MonthStats.from(byMonth[ym].orEmpty(), targetByMonth[ym.toString()], today, ym))

        val currentMonth = YearMonth.from(today)
        val home = HomeData(
            currentMonth = currentMonth,
            current = summary(currentMonth).stats,
            today = byDate[today],
            needsMarking = byDate.filter { (date, d) ->
                d.status == null && !isHolidayDate(date, d) && (d.plan != null || d.prodSupport || d.prodDeployment) &&
                    date.isBefore(today) && date.isAfter(today.minusDays(31))
            }.keys.sorted(),
            recentMonths = (5 downTo 0).map { summary(currentMonth.minusMonths(it.toLong())) },
            nextOfficeDay = (1L..31L).map { today.plusDays(it) }.firstOrNull { isOfficePlanOn(it, byDate[it]) },
        )

        val months = (1..12).map { summary(YearMonth.of(year, it)) }
        val yearDays = byDate.filterKeys { it.year == year }
        val officeDates = yearDays.filterValues { it.dayStatus() == DayStatus.OFFICE }.keys
        val elapsedMonths = months.filter { !it.month.isAfter(currentMonth) }
        val withTarget = elapsedMonths.filter { it.stats.target != null }
        val mandatory = yearDays.filter { (date, d) -> effectivePlan(date, d) == DayPlan.MANDATORY_OFFICE }
        val insights = YearInsights(
            year = year,
            months = months,
            officeByWeekday = SundayFirst.map { dow -> dow to officeDates.count { it.dayOfWeek == dow } },
            leave = LeaveSummary.build(year, allowances, yearDays.values),
            office = officeDates.size,
            wfh = yearDays.values.count { it.dayStatus() == DayStatus.WFH },
            leaveDays = yearDays.values.count { it.dayStatus() == DayStatus.LEAVE },
            holidays = months.sumOf { it.stats.holidays },
            holidayWork = yearDays.values.count { it.dayStatus() == DayStatus.HOLIDAY_WORK },
            prodSupport = yearDays.values.count { it.prodSupport },
            deployments = yearDays.values.count { it.prodDeployment },
            mandatoryDue = mandatory.count { (date, d) -> date.isBefore(today) || (date == today && d.status != null) },
            mandatoryAttended = mandatory.values.count { it.dayStatus() == DayStatus.OFFICE },
            monthsWithTarget = withTarget.size,
            monthsMet = withTarget.count { it.stats.totalOffice >= (it.stats.target ?: 0) },
            monthsElapsed = elapsedMonths.size,
        )
        return InsightsUiState(today, home, insights)
    }
}
