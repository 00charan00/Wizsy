package com.charan.officetracker.ui

import android.annotation.SuppressLint
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.charan.officetracker.data.*
import com.charan.officetracker.location.OfficeGeofence
import com.charan.officetracker.notify.Reminders
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Plan-mode "brush": what tapping a date adds or removes. */
enum class PlanBrush(val plan: DayPlan?) {
    MANDATORY(DayPlan.MANDATORY_OFFICE),
    SELF(DayPlan.SELF_OFFICE),
    WFH(DayPlan.WFH),
    HOLIDAY(DayPlan.HOLIDAY),
    PROD_SUPPORT(null),
    DEPLOYMENT(null);

    val label: String get() = plan?.label() ?: if (this == PROD_SUPPORT) Labels.PROD_SUPPORT else Labels.PROD_DEPLOYMENT
}

/** Toggles [brush] on this day. Base plans replace each other; prod tags are independent of plans and attendance. */
fun DayEntity.toggle(brush: PlanBrush): DayEntity = when (brush) {
    PlanBrush.PROD_SUPPORT -> copy(prodSupport = !prodSupport)
    PlanBrush.DEPLOYMENT -> copy(prodDeployment = !prodDeployment)
    else -> {
        val p = brush.plan!!.name
        copy(plan = if (plan == p) null else p)
    }
}

/** Marked office, or not yet marked but planned for office. Used when comparing with friends. */
fun isOfficeDayOn(date: LocalDate, day: DayEntity?): Boolean =
    day?.dayStatus() == DayStatus.OFFICE || (day?.status == null && isOfficePlanOn(date, day))

data class MonthStats(
    val target: Int?,
    val officeMandatory: Int = 0,
    val officeSelf: Int = 0,
    val extraOffice: Int = 0,
    val wfh: Int = 0,
    val leave: Int = 0,
    /** Weekends + planned holidays (whole month when the month is known). */
    val holidays: Int = 0,
    /** Days worked on a weekend or holiday (not office, not WFH). */
    val holidayWork: Int = 0,
    val mandatoryPlanned: Int = 0,
    val selfPlanned: Int = 0,
    val wfhPlanned: Int = 0,
    val prodSupport: Int = 0,
    val deployments: Int = 0,
    /** Office-planned days from today on that aren't marked yet. */
    val upcoming: Int = 0,
) {
    val officeOnPlanned: Int get() = officeMandatory + officeSelf
    val totalOffice: Int get() = officeOnPlanned + extraOffice
    val planned: Int get() = mandatoryPlanned + selfPlanned
    val remaining: Int get() = ((target ?: 0) - totalOffice).coerceAtLeast(0)
    val projected: Int get() = totalOffice + upcoming

    companion object {
        /** With [month], holidays include every weekend day of that month, even ones with no stored entry. */
        fun from(days: Map<LocalDate, DayEntity>, target: Int?, today: LocalDate, month: YearMonth? = null): MonthStats {
            var officeMandatory = 0; var officeSelf = 0; var extra = 0; var wfh = 0; var leave = 0; var holidayWork = 0
            var holidays = 0; var mandatory = 0; var self = 0; var wfhPlanned = 0; var support = 0; var deploy = 0; var upcoming = 0
            days.forEach { (date, d) ->
                val plan = effectivePlan(date, d)
                when (plan) {
                    DayPlan.MANDATORY_OFFICE -> mandatory++
                    DayPlan.SELF_OFFICE -> self++
                    DayPlan.WFH -> wfhPlanned++
                    DayPlan.HOLIDAY -> if (month == null) holidays++
                    null -> {}
                }
                if (d.prodSupport) support++
                if (d.prodDeployment) deploy++
                when (d.dayStatus()) {
                    DayStatus.OFFICE -> when (plan) {
                        DayPlan.MANDATORY_OFFICE -> officeMandatory++
                        DayPlan.SELF_OFFICE -> officeSelf++
                        else -> extra++
                    }
                    DayStatus.WFH -> wfh++
                    DayStatus.LEAVE -> leave++
                    DayStatus.HOLIDAY_WORK -> holidayWork++
                    null -> if (isOfficePlanOn(date, d) && !date.isBefore(today)) upcoming++
                }
            }
            if (month != null) holidays = (1..month.lengthOfMonth()).count { isHolidayDate(month.atDay(it), days[month.atDay(it)]) }
            return MonthStats(target, officeMandatory, officeSelf, extra, wfh, leave, holidays, holidayWork, mandatory, self, wfhPlanned, support, deploy, upcoming)
        }
    }
}

/** Leave entitlement vs. leave marked in the calendar for one year. */
data class LeaveSummary(
    val year: Int,
    val allowance: LeaveAllowanceEntity?,
    val usedByType: Map<LeaveType, Int>,
    /** Leave days marked before leave types existed. */
    val untyped: Int,
) {
    fun allowed(type: LeaveType): Int? = allowance?.let {
        when (type) {
            LeaveType.ANNUAL -> it.annual
            LeaveType.SICK -> it.sick
            LeaveType.CASUAL -> it.casual
        }
    }
    fun used(type: LeaveType): Int = usedByType[type] ?: 0
    fun remaining(type: LeaveType): Int? = allowed(type)?.minus(used(type))

    companion object {
        fun build(year: Int, allowances: List<LeaveAllowanceEntity>, days: Collection<DayEntity>): LeaveSummary {
            val leaves = days.filter { it.date.startsWith("$year-") && it.dayStatus() == DayStatus.LEAVE }
            return LeaveSummary(
                year = year,
                allowance = allowances.firstOrNull { it.year == year },
                usedByType = leaves.mapNotNull { it.leave() }.groupingBy { it }.eachCount(),
                untyped = leaves.count { it.leave() == null },
            )
        }
    }
}

data class TrackerUiState(
    val month: YearMonth,
    val today: LocalDate,
    val days: Map<LocalDate, DayEntity> = emptyMap(),
    val target: Int? = null,
    val loaded: Boolean = false,
) {
    val stats: MonthStats = MonthStats.from(days, target, today, month)
    /** Working days up to today with a plan or prod tag and no Office/WFH/Leave entry yet (never weekends/holidays). */
    val needsMarking: List<LocalDate> = days.filter { (date, d) ->
        d.status == null && !date.isAfter(today) && !isHolidayDate(date, d) && (d.plan != null || d.prodSupport || d.prodDeployment)
    }.keys.sorted()
}

class TrackerViewModel(app: Application) : AndroidViewModel(app) {
    private val db = TrackerDatabase.get(app)
    private val dao = db.dao()
    private val today = LocalDate.now()
    private val month = MutableStateFlow(YearMonth.from(today))
    private val settingsRepository = SettingsRepository(app)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    /** Leave balances for every year that has an allowance or leave marked, plus the current year. */
    val leaveSummaries: StateFlow<Map<Int, LeaveSummary>> = combine(dao.allowances(), dao.leaveDays()) { allowances, leaves ->
        (allowances.map { it.year } + leaves.mapNotNull { it.date.take(4).toIntOrNull() } + today.year)
            .distinct()
            .associateWith { year -> LeaveSummary.build(year, allowances, leaves) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    init {
        // Re-sync background work with saved settings (corrects reminder drift, restores geofence).
        viewModelScope.launch {
            val saved = settingsRepository.settings.first()
            Reminders.sync(app, saved)
            if (saved.autoMarkEnabled) OfficeGeofence.register(app, saved)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<TrackerUiState> = month.flatMapLatest { ym ->
        combine(
            dao.daysBetween(ym.atDay(1).toString(), ym.atEndOfMonth().toString()),
            dao.target(ym.toString())
        ) { days, target ->
            TrackerUiState(
                month = ym,
                today = today,
                days = days.mapNotNull { d -> runCatching { LocalDate.parse(d.date) }.getOrNull()?.let { it to d } }.toMap(),
                target = target?.targetDays,
                loaded = true,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrackerUiState(YearMonth.from(today), today))

    fun previousMonth() = month.update { it.minusMonths(1) }
    fun nextMonth() = month.update { it.plusMonths(1) }
    fun goToCurrentMonth() { month.value = YearMonth.from(today) }
    fun showMonth(ym: YearMonth) { month.value = ym }
    fun clearMessage() { _message.value = null }

    /** Manual marking always clears the "auto-marked" flag. Leave type is only kept for LEAVE. */
    fun setStatus(date: LocalDate, status: DayStatus?, leaveType: LeaveType? = null) = updateDay(date) {
        it.copy(status = status?.name, leaveType = leaveType?.name?.takeIf { status == DayStatus.LEAVE }, autoMarked = false)
    }

    fun applyBrush(date: LocalDate, brush: PlanBrush) {
        if (brush.plan != null && isWeekend(date)) {
            _message.value = "Saturdays and Sundays are holidays. You can still plan prod support or deployments on them."
            return
        }
        updateDay(date) { it.toggle(brush) }
    }

    fun setTarget(ym: YearMonth, days: Int) = viewModelScope.launch {
        dao.upsertTarget(MonthTargetEntity(ym.toString(), days))
    }

    fun setLeaveAllowance(year: Int, annual: Int, sick: Int, casual: Int) = viewModelScope.launch {
        dao.upsertAllowance(LeaveAllowanceEntity(year, annual, sick, casual))
        _message.value = "Leave balance for $year saved."
    }

    fun setRemindersEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setRemindersEnabled(enabled)
        Reminders.sync(getApplication<Application>(), settingsRepository.settings.first())
    }

    fun setAutoMarkEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoMarkEnabled(enabled)
        applyGeofence()
        Reminders.sync(getApplication<Application>(), settingsRepository.settings.first())
    }

    fun setOfficeRadius(meters: Int) = viewModelScope.launch {
        settingsRepository.setOfficeRadius(meters)
        applyGeofence()
    }

    fun useCurrentLocationAsOffice() = saveCurrentLocation(home = false)
    fun useCurrentLocationAsHome() = saveCurrentLocation(home = true)

    /** Saves the phone's current position as office or home. Caller must hold location permission. */
    @SuppressLint("MissingPermission")
    private fun saveCurrentLocation(home: Boolean) {
        val app = getApplication<Application>()
        if (!OfficeGeofence.hasForegroundPermission(app)) return
        _message.value = "Getting your location…"
        LocationServices.getFusedLocationProviderClient(app)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { location ->
                if (location == null) {
                    _message.value = "Couldn't get your location. Make sure Location is turned on."
                } else viewModelScope.launch {
                    if (home) settingsRepository.setHomeLocation(location.latitude, location.longitude)
                    else settingsRepository.setOfficeLocation(location.latitude, location.longitude)
                    applyGeofence()
                    _message.value = if (home) "Home location saved." else "Office location saved."
                }
            }
            .addOnFailureListener { _message.value = "Couldn't get your location." }
    }

    private suspend fun applyGeofence() {
        val app = getApplication<Application>()
        val current = settingsRepository.settings.first()
        if (!current.autoMarkEnabled || !current.hasOffice) {
            OfficeGeofence.unregister(app)
            return
        }
        val task = OfficeGeofence.register(app, current)
        if (task == null) {
            _message.value = "Allow location access \"All the time\" to auto-mark office days."
        } else {
            task.addOnFailureListener { _message.value = "Couldn't start auto-mark. Make sure Location is turned on." }
        }
    }

    /**
     * Replaces the month's [plan] days with an alternating two-week pattern (e.g. 3 days, then 4 days).
     * Weeks start on Sunday. Dates that already carry a different plan (holiday, WFH, …) are left alone.
     */
    fun applyPattern(ym: YearMonth, weekA: Set<DayOfWeek>, weekB: Set<DayOfWeek>, firstWeekIsA: Boolean, plan: DayPlan) = viewModelScope.launch {
        val start = ym.atDay(1)
        val end = ym.atEndOfMonth()
        val offset = start.dayOfWeek.value % 7
        val planned = db.withTransaction {
            dao.clearPlan(plan.name, start.toString(), end.toString())
            val existing = dao.daysBetweenOnce(start.toString(), end.toString()).associateBy { it.date }
            val dates = (1..ym.lengthOfMonth()).map { ym.atDay(it) }.filter { date ->
                val isWeekA = ((date.dayOfMonth - 1 + offset) / 7 % 2 == 0) == firstWeekIsA
                date.dayOfWeek in (if (isWeekA) weekA else weekB) && !isWeekend(date) && existing[date.toString()]?.plan == null
            }
            dao.upsertDays(dates.map { (existing[it.toString()] ?: DayEntity(it.toString())).copy(plan = plan.name) })
            dao.deleteEmptyDays()
            dates
        }
        _message.value = "Planned ${planned.size} ${plan.label().lowercase()} day(s) this month."
    }

    /** CSV dates become Mandatory office days (unless the date already has another plan). */
    fun importCsv(uri: Uri) = viewModelScope.launch {
        val dates = runCatching {
            withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.useLines { lines ->
                    lines.mapNotNull { line -> runCatching { LocalDate.parse(line.trim().substringBefore(',').trim()) }.getOrNull() }
                        .distinct().toList()
                } ?: emptyList()
            }
        }.getOrElse {
            _message.value = "Couldn't read that file."
            return@launch
        }
        db.withTransaction {
            dates.map { it.toString() }.chunked(500).forEach { chunk ->
                val existing = dao.daysIn(chunk).associateBy { it.date }
                dao.upsertDays(chunk.map { date ->
                    val day = existing[date] ?: DayEntity(date)
                    if (day.plan == null) day.copy(plan = DayPlan.MANDATORY_OFFICE.name) else day
                })
            }
        }
        _message.value = "Imported ${dates.size} mandatory office day(s)."
    }

    private fun updateDay(date: LocalDate, change: (DayEntity) -> DayEntity) = viewModelScope.launch {
        db.updateDay(date, change)
    }
}
