@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.charan.officetracker.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charan.officetracker.data.*
import com.charan.officetracker.ui.theme.HeroGradient
import com.charan.officetracker.ui.theme.LocalStatusColors
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val MonthName = DateTimeFormatter.ofPattern("MMMM")
private val MonthYear = DateTimeFormatter.ofPattern("MMMM yyyy")
private val ShortDate = DateTimeFormatter.ofPattern("EEE, d MMM")
private val LongDate = DateTimeFormatter.ofPattern("EEEE, d MMMM")

@Composable
fun CalendarScreen(
    openDate: LocalDate? = null,
    onOpenDateConsumed: () -> Unit = {},
    viewModel: TrackerViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val message by viewModel.message.collectAsState()
    val leave by viewModel.leaveSummaries.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var mode by rememberSaveable { mutableStateOf(CalendarMode.MARK) }
    var brush by rememberSaveable { mutableStateOf(PlanBrush.MANDATORY) }
    var sheetDate by remember { mutableStateOf<LocalDate?>(null) }
    var targetDialogMonth by remember { mutableStateOf<YearMonth?>(null) }
    var showPattern by remember { mutableStateOf(false) }
    val askedMonths = remember { mutableSetOf<YearMonth>() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Opened from a notification ("Leave…") → jump to that day's marking sheet.
    LaunchedEffect(openDate) {
        if (openDate != null) {
            viewModel.showMonth(YearMonth.from(openDate))
            mode = CalendarMode.MARK
            sheetDate = openDate
            onOpenDateConsumed()
        }
    }
    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    // Ask for the month's office-day target the first time a current/future month without one is shown.
    LaunchedEffect(state.month, state.loaded, state.target) {
        if (state.loaded && state.target == null && state.month >= YearMonth.from(state.today) && askedMonths.add(state.month)) {
            targetDialogMonth = state.month
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Calendar", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { scope.launch { CalendarShare.share(context, state) } }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share month on WhatsApp")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AnimatedEntrance(0) {
                    MonthSwitcher(
                        month = state.month,
                        isCurrent = state.month == YearMonth.from(state.today),
                        onPrevious = viewModel::previousMonth,
                        onNext = viewModel::nextMonth,
                        onToday = viewModel::goToCurrentMonth,
                    )
                }
            }
            item { AnimatedEntrance(1) { SummaryCard(state.month, state.stats, onEditTarget = { targetDialogMonth = state.month }) } }
            item {
                AnimatedEntrance(2) {
                CalendarCard(
                    state = state,
                    mode = mode,
                    onModeChange = { mode = it },
                    brush = brush,
                    onBrushChange = { brush = it },
                    onDayClick = { date -> if (mode == CalendarMode.PLAN) viewModel.applyBrush(date, brush) else sheetDate = date },
                    onPatternClick = { showPattern = true },
                )
                }
            }
            if (state.needsMarking.isNotEmpty()) {
                item(key = "needsMarking") {
                    NeedsMarkingCard(
                        state.needsMarking,
                        onMark = { date, status -> viewModel.setStatus(date, status) },
                        onLeave = { sheetDate = it },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            item(key = "stats") { AnimatedEntrance(3, Modifier.animateItem()) { StatsGrid(state.stats) } }
        }
    }

    sheetDate?.let { date ->
        MarkDaySheet(
            date = date,
            day = state.days[date],
            leave = leave[date.year],
            onDismiss = { sheetDate = null },
            onMark = { status, type -> viewModel.setStatus(date, status, type); sheetDate = null },
        )
    }
    targetDialogMonth?.let { ym ->
        TargetDialog(
            month = ym,
            current = state.target.takeIf { state.month == ym },
            planned = if (state.month == ym) state.stats.planned else 0,
            onDismiss = { targetDialogMonth = null },
            onSave = { viewModel.setTarget(ym, it); targetDialogMonth = null },
        )
    }
    if (showPattern) {
        PatternDialog(
            month = state.month,
            initialPlan = if (brush == PlanBrush.SELF) DayPlan.SELF_OFFICE else DayPlan.MANDATORY_OFFICE,
            onDismiss = { showPattern = false },
            onApply = { a, b, firstIsA, plan -> viewModel.applyPattern(state.month, a, b, firstIsA, plan); showPattern = false },
        )
    }
}

@Composable
private fun MonthSwitcher(month: YearMonth, isCurrent: Boolean, onPrevious: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = onPrevious) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            SlideSwitch(month, forward = { old, new -> new > old }) {
                Text(it.format(MonthName), style = MaterialTheme.typography.headlineSmall)
            }
            if (isCurrent) {
                Text("${month.year}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                TextButton(onClick = onToday, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("${month.year} · Back to today") }
            }
        }
        FilledTonalIconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") }
    }
}

@Composable
internal fun SummaryCard(month: YearMonth, stats: MonthStats, onEditTarget: () -> Unit) {
    val target = stats.target
    val onHero = Color.White
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(HeroGradient))
            .animateContentSize(Motion.tween())
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Office days in ${month.format(MonthName)}", style = MaterialTheme.typography.titleMedium, color = onHero.copy(alpha = 0.9f), modifier = Modifier.weight(1f))
                if (target != null) {
                    IconButton(onClick = onEditTarget) { Icon(Icons.Filled.Edit, "Edit target", tint = onHero) }
                }
            }
            if (target == null) {
                Text("${stats.totalOffice} days so far", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = onHero)
                Text("How many days do you need to be in office this month?", style = MaterialTheme.typography.bodyMedium, color = onHero.copy(alpha = 0.85f))
                Button(onClick = onEditTarget, colors = ButtonDefaults.buttonColors(containerColor = onHero, contentColor = HeroGradient.first())) {
                    Icon(Icons.Filled.Flag, null); Spacer(Modifier.width(6.dp)); Text("Set monthly target")
                }
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedNumber(stats.totalOffice, style = MaterialTheme.typography.displayMedium, color = onHero)
                    Text(" / $target days", style = MaterialTheme.typography.titleLarge, color = onHero.copy(alpha = 0.85f), modifier = Modifier.padding(bottom = 8.dp))
                }
                val progress by animateFloatAsState(
                    if (target == 0) 1f else (stats.totalOffice.toFloat() / target).coerceIn(0f, 1f),
                    Motion.tween(700), label = "targetProgress",
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                    color = onHero,
                    trackColor = onHero.copy(alpha = 0.25f),
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
                if (stats.remaining == 0) {
                    Text("Target reached — nice work!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = onHero)
                } else {
                    Text("${stats.remaining} more office day(s) to go", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = onHero)
                    val shortfall = target - stats.projected
                    Text(
                        if (shortfall > 0) "${stats.upcoming} office day(s) planned ahead — plan $shortfall more to hit your target"
                        else "${stats.upcoming} office day(s) planned ahead — you're on track",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onHero.copy(alpha = 0.85f),
                    )
                }
            }
            if (stats.mandatoryPlanned > 0) {
                Text(
                    "Mandatory days: ${stats.officeMandatory} of ${stats.mandatoryPlanned} attended",
                    style = MaterialTheme.typography.labelLarge,
                    color = onHero.copy(alpha = 0.9f),
                )
            }
        }
    }
}

/** Equal-size tiles (see [MetricTile]). */
@Composable
private fun StatsGrid(stats: MonthStats) {
    val c = LocalStatusColors.current
    TileGrid(
        listOf(
            { m -> MetricTile("${DayPlan.MANDATORY_OFFICE.label()} · attended", "${stats.officeMandatory}/${stats.mandatoryPlanned}", Icons.Filled.Business, c.mandatory, c.onMandatory, m) },
            { m -> MetricTile("${DayPlan.SELF_OFFICE.label()} · attended", "${stats.officeSelf}/${stats.selfPlanned}", Icons.Filled.EditCalendar, c.selfOffice, c.onSelfOffice, m) },
            { m -> MetricTile(Labels.EXTRA_OFFICE, "${stats.extraOffice}", Icons.Filled.Star, c.extra, c.onExtra, m) },
            { m -> MetricTile(DayStatus.WFH.label(), "${stats.wfh}", Icons.Filled.Home, c.wfh, c.onWfh, m) },
            { m -> MetricTile(DayStatus.LEAVE.label(), "${stats.leave}", Icons.Filled.BeachAccess, c.leave, c.onLeave, m) },
            { m -> MetricTile("${DayPlan.HOLIDAY.label()}s (incl. weekends)", "${stats.holidays}", Icons.Filled.Celebration, c.holiday, c.onHoliday, m) },
            { m -> MetricTile(DayStatus.HOLIDAY_WORK.label(), "${stats.holidayWork}", Icons.Filled.WorkHistory, c.holidayWork, c.onHolidayWork, m) },
            { m -> MetricTile(Labels.PROD_SUPPORT, "${stats.prodSupport}", Icons.Filled.SupportAgent, c.prodSupport, Color.White, m) },
            { m -> MetricTile(Labels.PROD_DEPLOYMENT, "${stats.deployments}", Icons.Filled.RocketLaunch, c.prodDeployment, Color.White, m) },
        )
    )
}

@Composable
private fun CalendarCard(
    state: TrackerUiState,
    mode: CalendarMode,
    onModeChange: (CalendarMode) -> Unit,
    brush: PlanBrush,
    onBrushChange: (PlanBrush) -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onPatternClick: () -> Unit,
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp).animateContentSize(Motion.tween()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(CalendarMode.PLAN to "Plan", CalendarMode.MARK to "Mark").forEachIndexed { i, (m, label) ->
                    SegmentedButton(
                        selected = mode == m,
                        onClick = { onModeChange(m) },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                        icon = { Icon(if (m == CalendarMode.PLAN) Icons.Filled.EditCalendar else Icons.Filled.TaskAlt, null, Modifier.size(18.dp)) },
                    ) { Text(label) }
                }
            }
            if (mode == CalendarMode.PLAN) {
                Text("Pick what to plan, then tap dates to add or remove it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlanBrush.entries.forEach { b ->
                        val color = brushColor(b)
                        FilterChip(
                            selected = brush == b,
                            onClick = { onBrushChange(b) },
                            label = { Text(b.label) },
                            leadingIcon = { Box(Modifier.size(12.dp).clip(CircleShape).background(color)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color.copy(alpha = 0.22f)),
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = brush == b, selectedBorderColor = color, selectedBorderWidth = 1.5.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${DayPlan.MANDATORY_OFFICE.label()}: ${state.stats.mandatoryPlanned} · ${DayPlan.SELF_OFFICE.label()}: ${state.stats.selfPlanned} · ${DayPlan.WFH.label()}: ${state.stats.wfhPlanned}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(onClick = onPatternClick) {
                        Icon(Icons.Filled.Repeat, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Weekly pattern")
                    }
                }
            } else {
                Text(
                    "Tap a date to mark Office, WFH or Leave. On Sat, Sun and holidays you can mark Holiday work (e.g. a prod deployment).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Slides only when the month changes; marking a day just animates that cell.
            SlideSwitch(state, forward = { old, new -> new.month > old.month }, contentKey = { it.month }) { s ->
                MonthCalendar(s.month, s.today, s.days, mode = mode, onDayClick = onDayClick)
            }
            CalendarLegend(mode)
            if (mode == CalendarMode.MARK) {
                Text(
                    "Outline = plan (same colours as Plan) · fill = what you did · dashed outline = past plan not marked yet",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun NeedsMarkingCard(
    dates: List<LocalDate>,
    onMark: (LocalDate, DayStatus) -> Unit,
    onLeave: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalStatusColors.current
    OutlinedCard(
        modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
    ) {
        Column(Modifier.padding(16.dp).animateContentSize(Motion.tween()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Where did you work?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("These planned days don't have an entry yet.", style = MaterialTheme.typography.bodySmall)
            dates.forEach { date ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(date.format(ShortDate), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    StatusPill("Office", c.office, c.onOffice) { onMark(date, DayStatus.OFFICE) }
                    StatusPill("WFH", c.wfh, c.onWfh) { onMark(date, DayStatus.WFH) }
                    StatusPill("Leave…", c.leave, c.onLeave) { onLeave(date) }
                }
            }
        }
    }
}

@Composable
internal fun StatusPill(label: String, color: Color, onColor: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = color, contentColor = onColor) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

/** Plan + prod tags of a day as small coloured chips. */
@Composable
internal fun PlanTags(day: DayEntity?, date: LocalDate? = null, emptyText: String? = "Nothing planned") {
    val c = LocalStatusColors.current
    val plan = if (date != null) effectivePlan(date, day) else day?.dayPlan()
    val tags = buildList {
        plan?.let { add((if (date != null && isWeekend(date)) "Weekend holiday" else it.label()) to planColor(it).first) }
        if (day?.prodSupport == true) add(Labels.PROD_SUPPORT to c.prodSupport)
        if (day?.prodDeployment == true) add(Labels.PROD_DEPLOYMENT to c.prodDeployment)
    }
    if (tags.isEmpty()) {
        if (emptyText != null) Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.forEach { (label, color) ->
            Surface(shape = CircleShape, color = color.copy(alpha = 0.16f), border = BorderStroke(1.dp, color)) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Mark Office / WFH / Leave (with leave type and remaining balance) for one day. */
@Composable
internal fun MarkDaySheet(
    date: LocalDate,
    day: DayEntity?,
    leave: LeaveSummary?,
    onDismiss: () -> Unit,
    onMark: (DayStatus?, LeaveType?) -> Unit,
) {
    val c = LocalStatusColors.current
    val status = day?.dayStatus()
    val holiday = isHolidayDate(date, day)
    var pickLeave by remember(date) { mutableStateOf(status == DayStatus.LEAVE) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp).animateContentSize(Motion.tween()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(date.format(LongDate), style = MaterialTheme.typography.headlineSmall)
            PlanTags(day, date)
            if (holiday) {
                // Weekends and holidays: work done is its own category, not office or WFH.
                Text("Did you work on this holiday?", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Holiday work (e.g. a prod deployment or support) is tracked separately and doesn't count as office or WFH.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusOption(
                    DayStatus.HOLIDAY_WORK.label(), Icons.Filled.WorkHistory, c.holidayWork, c.onHolidayWork,
                    status == DayStatus.HOLIDAY_WORK, Modifier.fillMaxWidth(),
                ) { onMark(DayStatus.HOLIDAY_WORK, null) }
            } else {
            Text("Where did you work?", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusOption("Office", Icons.Filled.Business, c.office, c.onOffice, status == DayStatus.OFFICE, Modifier.weight(1f)) { onMark(DayStatus.OFFICE, null) }
                StatusOption("WFH", Icons.Filled.Home, c.wfh, c.onWfh, status == DayStatus.WFH, Modifier.weight(1f)) { onMark(DayStatus.WFH, null) }
                StatusOption("Leave", Icons.Filled.BeachAccess, c.leave, c.onLeave, status == DayStatus.LEAVE || pickLeave, Modifier.weight(1f)) { pickLeave = true }
            }
            }
            AnimatedVisibility(pickLeave && !holiday, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
              Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Type of leave", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LeaveType.entries.forEach { type ->
                        val selected = status == DayStatus.LEAVE && day?.leave() == type
                        val remaining = leave?.remaining(type)
                        Surface(
                            onClick = { onMark(DayStatus.LEAVE, type) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) c.leave else c.leave.copy(alpha = 0.12f),
                            contentColor = if (selected) c.onLeave else MaterialTheme.colorScheme.onSurface,
                        ) {
                            Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(type.label(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    when {
                                        remaining == null -> "no balance set"
                                        remaining < 0 -> "${-remaining} over"
                                        else -> "$remaining left"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
                if (leave?.allowance == null) {
                    Text("Set your ${date.year} leave balance on Home or Profile to track what's left.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
            if (status != null) {
                TextButton(onClick = { onMark(null, null) }) { Text("Clear entry") }
            }
        }
    }
}

@Composable
private fun StatusOption(label: String, icon: ImageVector, color: Color, onColor: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val container by animateColorAsState(if (selected) color else color.copy(alpha = 0.10f), Motion.tween(), label = "option")
    val content by animateColorAsState(if (selected) onColor else color, Motion.tween(), label = "optionContent")
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, color.copy(alpha = if (selected) 0f else 0.35f)),
    ) {
        Column(Modifier.padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun TargetDialog(month: YearMonth, current: Int?, planned: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by remember(month) { mutableStateOf(current?.toString() ?: "") }
    val value = text.toIntOrNull()
    val valid = value != null && value in 0..month.lengthOfMonth()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Flag, null) },
        title = { Text("Office days for ${month.format(MonthYear)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("How many days do you need to be in office this month?")
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit).take(2) },
                    label = { Text("Number of days") },
                    singleLine = true,
                    isError = text.isNotEmpty() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (planned > 0) {
                    AssistChip(onClick = { text = planned.toString() }, label = { Text("Use planned office days ($planned)") })
                }
            }
        },
        confirmButton = { Button(onClick = { value?.let(onSave) }, enabled = valid) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Later") } },
    )
}

@Composable
private fun PatternDialog(
    month: YearMonth,
    initialPlan: DayPlan,
    onDismiss: () -> Unit,
    onApply: (Set<DayOfWeek>, Set<DayOfWeek>, Boolean, DayPlan) -> Unit,
) {
    var plan by remember { mutableStateOf(initialPlan) }
    var weekA by remember { mutableStateOf(setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY)) }
    var weekB by remember { mutableStateOf(setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY)) }
    var firstIsA by remember { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Repeat, null) },
        title = { Text("Weekly pattern") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Plan as", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(DayPlan.MANDATORY_OFFICE, DayPlan.SELF_OFFICE).forEachIndexed { i, p ->
                        SegmentedButton(selected = plan == p, onClick = { plan = p }, shape = SegmentedButtonDefaults.itemShape(i, 2)) { Text(p.label(), maxLines = 1) }
                    }
                }
                Text("Alternate between two weeks, e.g. 3 office days one week and 4 the next.", style = MaterialTheme.typography.bodyMedium)
                WeekdayPicker("Week A · ${weekA.size} days", weekA) { weekA = it }
                WeekdayPicker("Week B · ${weekB.size} days", weekB) { weekB = it }
                Text("First week of ${month.format(MonthName)} is", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(selected = firstIsA, onClick = { firstIsA = true }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Week A") }
                    SegmentedButton(selected = !firstIsA, onClick = { firstIsA = false }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Week B") }
                }
                Text(
                    "Replaces ${plan.label().lowercase()} days in ${month.format(MonthName)}. Dates with another plan (holiday, WFH, …) are skipped; marks are kept.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { Button(onClick = { onApply(weekA, weekB, firstIsA, plan) }) { Text("Apply") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun WeekdayPicker(label: String, selected: Set<DayOfWeek>, onChange: (Set<DayOfWeek>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SundayFirst.forEach { day ->
                FilterChip(
                    selected = day in selected,
                    onClick = { onChange(if (day in selected) selected - day else selected + day) },
                    label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
                )
            }
        }
    }
}
