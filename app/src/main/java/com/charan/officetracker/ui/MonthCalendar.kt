@file:OptIn(ExperimentalLayoutApi::class)

package com.charan.officetracker.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.charan.officetracker.data.*
import com.charan.officetracker.ui.theme.LocalStatusColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Plan = set what you intend; Mark = record what happened. */
enum class CalendarMode { PLAN, MARK }

/** Calendar weeks start on Sunday. */
val SundayFirst: List<DayOfWeek> = listOf(DayOfWeek.SUNDAY) + DayOfWeek.entries.filter { it != DayOfWeek.SUNDAY }

/** Blank cells before day 1 in a Sunday-first grid. */
fun leadingBlanks(month: YearMonth): Int = month.atDay(1).dayOfWeek.value % 7

private val CellShape = RoundedCornerShape(12.dp)
private val PlanRingWidth = 2.5.dp

@Composable
@ReadOnlyComposable
fun planColor(plan: DayPlan): Pair<Color, Color> {
    val c = LocalStatusColors.current
    return when (plan) {
        DayPlan.MANDATORY_OFFICE -> c.mandatory to c.onMandatory
        DayPlan.SELF_OFFICE -> c.selfOffice to c.onSelfOffice
        DayPlan.WFH -> c.plannedWfh to c.onPlannedWfh
        DayPlan.HOLIDAY -> c.holiday to c.onHoliday
    }
}

@Composable
@ReadOnlyComposable
fun brushColor(brush: PlanBrush): Color {
    val c = LocalStatusColors.current
    return brush.plan?.let { planColor(it).first } ?: if (brush == PlanBrush.PROD_SUPPORT) c.prodSupport else c.prodDeployment
}

/** Fill for a marked day: Office on an office-planned day = green, Office on any other day = [Labels.EXTRA_OFFICE] yellow. */
@Composable
@ReadOnlyComposable
fun markedColor(date: LocalDate, day: DayEntity): Pair<Color, Color>? {
    val c = LocalStatusColors.current
    return when (day.dayStatus()) {
        DayStatus.OFFICE -> if (isOfficePlanOn(date, day)) c.office to c.onOffice else c.extra to c.onExtra
        DayStatus.WFH -> c.wfh to c.onWfh
        DayStatus.LEAVE -> c.leave to c.onLeave
        DayStatus.HOLIDAY_WORK -> c.holidayWork to c.onHolidayWork
        null -> null
    }
}

/** Sunday-first month grid with a weekday header; [cell] draws each date. */
@Composable
fun MonthGrid(month: YearMonth, cell: @Composable (date: LocalDate, modifier: Modifier) -> Unit) {
    val leading = leadingBlanks(month)
    val rows = (leading + month.lengthOfMonth() + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SundayFirst.forEach {
                Text(
                    it.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        for (row in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (col in 0 until 7) {
                    val dayOfMonth = row * 7 + col - leading + 1
                    if (dayOfMonth in 1..month.lengthOfMonth()) cell(month.atDay(dayOfMonth), Modifier.weight(1f))
                    else Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MonthCalendar(
    month: YearMonth,
    today: LocalDate,
    days: Map<LocalDate, DayEntity>,
    mode: CalendarMode,
    onDayClick: ((LocalDate) -> Unit)?,
) {
    MonthGrid(month) { date, modifier ->
        DayCell(date, days[date], today, mode, modifier, onDayClick?.let { click -> { click(date) } })
    }
}

/**
 * One visual language in both sections:
 * - Plan colour is the same everywhere. In Plan it fills the cell; in Mark it is the cell's outline.
 * - In Mark the fill is what you did (Office / Office (extra day) / WFH / Leave); unmarked planned days get a light tint.
 * - Prod tags are the same badges in both sections. Today has an inner ring.
 */
@Composable
private fun DayCell(date: LocalDate, day: DayEntity?, today: LocalDate, mode: CalendarMode, modifier: Modifier, onClick: (() -> Unit)?) {
    val c = LocalStatusColors.current
    val scheme = MaterialTheme.colorScheme
    // Weekends are always holidays.
    val plan = effectivePlan(date, day)
    val planC = plan?.let { planColor(it) }
    val marked = day?.let { markedColor(date, it) }
    val plainText = scheme.onSurface

    val fill: Color
    val text: Color
    var ring: Color? = null
    var ringDashed = false
    when (mode) {
        CalendarMode.PLAN -> {
            fill = planC?.first ?: Color.Transparent
            text = planC?.second ?: plainText
        }
        CalendarMode.MARK -> {
            when {
                marked != null -> { fill = marked.first; text = marked.second }
                planC != null -> { fill = planC.first.copy(alpha = 0.16f); text = planC.first }
                else -> { fill = Color.Transparent; text = plainText }
            }
            if (planC != null) {
                ring = planC.first
                // A past planned working day with no entry yet.
                ringDashed = marked == null && plan != DayPlan.HOLIDAY && date.isBefore(today)
            }
        }
    }
    val isToday = date == today
    val hasTags = day?.prodSupport == true || day?.prodDeployment == true

    // Smoothly blend between states (Plan ↔ Mark, marking a day, changing a plan).
    val emptyBorder = if (mode == CalendarMode.PLAN && plan == null) scheme.outlineVariant else Color.Transparent
    val animFill by animateColorAsState(fill, Motion.tween(), label = "cellFill")
    val animText by animateColorAsState(text, Motion.tween(), label = "cellText")
    val animRing by animateColorAsState(ring ?: emptyBorder, Motion.tween(), label = "cellRing")
    val ringWidth = if (ring != null) PlanRingWidth else 1.dp

    Box(
        modifier
            .aspectRatio(1f)
            .clip(CellShape)
            .background(animFill)
            .then(
                if (ringDashed) Modifier.dashedBorder(animRing, ringWidth)
                else Modifier.border(ringWidth, animRing, CellShape)
            )
            .then(if (isToday) Modifier.todayRing(if (fill == Color.Transparent) scheme.onSurface else text) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = describe(date, day, mode) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "${date.dayOfMonth}",
            Modifier.padding(bottom = if (hasTags) 9.dp else 0.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday || fill != Color.Transparent) FontWeight.Bold else FontWeight.Normal,
            color = animText,
        )
        if (hasTags) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (day?.prodSupport == true) TagBadge(Icons.Filled.SupportAgent, c.prodSupport)
                if (day?.prodDeployment == true) TagBadge(Icons.Filled.RocketLaunch, c.prodDeployment)
            }
        }
    }
}

@Composable
fun TagBadge(icon: ImageVector, color: Color) {
    Box(Modifier.size(13.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(9.dp))
    }
}

private fun Modifier.dashedBorder(color: Color, width: Dp) = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))),
    )
}

/** Thin inner ring for today, so it never hides the plan outline. */
private fun Modifier.todayRing(color: Color) = drawBehind {
    val inset = 5.dp.toPx()
    val stroke = 1.5.dp.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(stroke),
    )
}

private fun describe(date: LocalDate, day: DayEntity?, mode: CalendarMode): String = buildList {
    add("${date.dayOfMonth}")
    day?.dayPlan()?.let { add(it.label()) }
    if (day?.prodSupport == true) add(Labels.PROD_SUPPORT)
    if (day?.prodDeployment == true) add(Labels.PROD_DEPLOYMENT)
    if (mode == CalendarMode.MARK) day?.dayStatus()?.let { s ->
        add("marked ${s.label()}" + (day.leave()?.let { " (${it.label()} leave)" } ?: ""))
    }
}.joinToString(", ")

/**
 * Same names and colours as the Plan chips. Plan: plans are solid fills.
 * Mark: plans are outlines (same colours), and fills show what you did.
 */
@Composable
fun CalendarLegend(mode: CalendarMode) {
    val c = LocalStatusColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LegendGroup(if (mode == CalendarMode.PLAN) "Plan" else "Plan (outline)") {
            DayPlan.entries.forEach { plan ->
                val color = planColor(plan).first
                val label = if (plan == DayPlan.HOLIDAY) "${plan.label()} (incl. Sat & Sun)" else plan.label()
                if (mode == CalendarMode.PLAN) LegendItem(color, null, label)
                else LegendItem(Color.Transparent, color, label)
            }
        }
        if (mode == CalendarMode.MARK) {
            LegendGroup("What you did (fill)") {
                LegendItem(c.office, null, DayStatus.OFFICE.label())
                LegendItem(c.extra, null, Labels.EXTRA_OFFICE)
                LegendItem(c.wfh, null, DayStatus.WFH.label())
                LegendItem(c.leave, null, DayStatus.LEAVE.label())
                LegendItem(c.holidayWork, null, DayStatus.HOLIDAY_WORK.label())
            }
        }
        LegendGroup("Tags") {
            LegendBadge(Icons.Filled.SupportAgent, c.prodSupport, Labels.PROD_SUPPORT)
            LegendBadge(Icons.Filled.RocketLaunch, c.prodDeployment, Labels.PROD_DEPLOYMENT)
        }
    }
}

@Composable
private fun LegendGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    }
}

@Composable
fun LegendItem(fill: Color, border: Color?, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(fill)
                .then(if (border != null) Modifier.border(2.dp, border, RoundedCornerShape(4.dp)) else Modifier)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LegendBadge(icon: ImageVector, color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TagBadge(icon, color)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
