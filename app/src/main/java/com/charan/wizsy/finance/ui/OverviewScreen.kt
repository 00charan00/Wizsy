@file:OptIn(ExperimentalMaterial3Api::class)

package com.charan.wizsy.finance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.wizsy.finance.domain.*
import com.charan.wizsy.finance.model.*
import com.charan.wizsy.ui.theme.HeroGradient
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun OverviewScreen(vm: FinanceViewModel, s: FinanceSnapshot, nav: (Section) -> Unit) {
    var period by remember { mutableStateOf(Period.MONTH) }
    var custom by remember { mutableStateOf<DateRange?>(null) }
    var pickCustom by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<ManualItemEntity?>(null) }
    var newItemKind by remember { mutableStateOf<ManualKind?>(null) }
    var showBreakdown by rememberSaveable { mutableStateOf(false) }
    var showMore by rememberSaveable { mutableStateOf(false) }
    val range = DateRange.of(period, custom = custom)
    val nw = remember(s) { Ledger.netWorth(s) }
    val flow = remember(s, range) { Ledger.flow(s, range) }
    val today = LocalDate.now()
    val upcoming = remember(s) { Ledger.events(s, DateRange(today.minusDays(7), today.plusDays(30)), today).filter { it.status != EventStatus.COMPLETED } }
    val keyLost = remember { vm.keyLostAt }
    val role by vm.role.collectAsState()
    val companion = role == com.charan.wizsy.sync.DeviceRole.COMPANION

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (keyLost > 0) item {
            FinCard {
                Text("Money data needs restoring", fontWeight = FontWeight.SemiBold, color = NegativeColor)
                Text("The encryption key for the previous money database was unavailable, so it was set aside (not deleted) and a fresh one was started. Restore your latest backup from Backup & Restore.",
                    style = MaterialTheme.typography.bodySmall)
                Row { TextButton(onClick = { nav(Section.BACKUP) }) { Text("Open Backup & Restore") }; TextButton(onClick = vm::dismissKeyLost) { Text("Dismiss") } }
            }
        }
        item { NetWorthHero(nw) }
        item {
            // Shortcuts to the most used sections, so the drawer isn't needed for everyday work.
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Section.TRANSACTIONS, Section.ACCOUNTS, Section.CARDS, Section.RD, Section.FD, Section.REPORTS).forEach { sec ->
                    AssistChip(onClick = { nav(sec) }, label = { Text(sec.label) }, leadingIcon = { Icon(sec.icon, null, Modifier.size(18.dp)) })
                }
            }
        }
        if (s.pendingSms.isNotEmpty() && !companion) item {
            FinCard(onClick = { nav(Section.SMS) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Sms, EstimateColor)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${s.pendingSms.size} SMS transactions to review", fontWeight = FontWeight.SemiBold)
                        Text("Not counted in balances until you confirm.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            FinCard(onClick = { showBreakdown = !showBreakdown }) {
                SectionHeader("Where your money is") {
                    Icon(if (showBreakdown) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, if (showBreakdown) "Hide" else "Show")
                }
                AmountRow("Total available money", nw.available, bold = true)
                if (showBreakdown) BreakdownRows(nw)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Activity")
                ChipRow(Period.entries.map { it to it.label }, period) { if (it == Period.CUSTOM) pickCustom = true else period = it }
                Text("${Dates.show(range.start)} – ${Dates.show(range.end)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            FinCard {
                AmountRow("Income", flow.income, color = PositiveColor)
                AmountRow("Expenses (after refunds)", flow.netExpense, color = NegativeColor)
                if (flow.refunds > 0) AmountRow("  of which refunds", -flow.refunds)
                AmountRow("Savings", flow.savings, bold = true, color = if (flow.savings >= 0) PositiveColor else NegativeColor,
                    suffix = if (flow.income > 0) "  (${"%.0f".format(flow.savingsPct)}%)" else null)
                HorizontalDivider()
                AmountRow("RD contributions", flow.rdContributions)
                AmountRow("FD investments", flow.fdInvestments)
                AmountRow("PF contributions (EPF)", flow.pfContributions)
                AmountRow("Interest earned (confirmed)", flow.interestEarned, color = PositiveColor)
            }
        }
        item {
            SectionHeader("Upcoming (next 30 days)") { TextButton(onClick = { nav(Section.CALENDAR) }) { Text("Calendar") } }
        }
        if (upcoming.isEmpty()) item { Text("Nothing due. Add scheduled payments, cards, RDs, FDs or PF to see them here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(upcoming.take(5)) { e -> EventRow(e) }
        if (upcoming.size > 5) item { TextButton(onClick = { nav(Section.CALENDAR) }) { Text("See all ${upcoming.size}") } }
        item {
            OutlinedButton(onClick = { showMore = !showMore }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showMore) "Hide other assets & history" else "Other assets, liabilities & history")
            }
        }
        if (showMore) item {
            SectionHeader("Other assets & liabilities") {
                Row {
                    TextButton(onClick = { newItemKind = ManualKind.ASSET }) { Text("+ Asset") }
                    TextButton(onClick = { newItemKind = ManualKind.LIABILITY }) { Text("+ Liability") }
                }
            }
        }
        if (showMore && s.manualItems.isEmpty()) item { Text("Add gold, property, loans or money you owe / lent to include them in net worth.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (showMore) items(s.manualItems, key = { it.id }) { m ->
            FinCard(onClick = { editItem = m }) {
                val cat = enumOr(m.category, ManualCategory.OTHER_ASSET)
                AmountRow("${m.name} · ${cat.label}", m.value, color = if (m.kind == ManualKind.LIABILITY.name) NegativeColor else PositiveColor)
                Text("As of ${Dates.show(m.asOfDate)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showMore) item { NetWorthGrowth(s) }
    }

    if (pickCustom) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { pickCustom = false },
            confirmButton = {
                TextButton(onClick = {
                    val a = state.selectedStartDateMillis; val b = state.selectedEndDateMillis ?: a
                    if (a != null && b != null) {
                        fun d(m: Long) = Instant.ofEpochMilli(m).atZone(ZoneOffset.UTC).toLocalDate()
                        custom = DateRange(d(a), d(b)); period = Period.CUSTOM
                    }
                    pickCustom = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { pickCustom = false }) { Text("Cancel") } },
        ) { DateRangePicker(state, Modifier.height(480.dp)) }
    }
    val kind = newItemKind
    if (kind != null || editItem != null) {
        ManualItemDialog(editItem, kind ?: enumOr(editItem!!.kind, ManualKind.ASSET),
            onDismiss = { editItem = null; newItemKind = null },
            onSave = { vm.run("Saved") { saveManualItem(it) }; editItem = null; newItemKind = null },
            onDelete = { vm.run("Deleted") { deleteManualItem(it) }; editItem = null })
    }
}

@Composable
private fun BreakdownRows(nw: NetWorth) {
    AmountRow("Bank balance", nw.bank)
    AmountRow("Cash", nw.cash)
    HorizontalDivider()
    AmountRow("RD balance (principal paid)", nw.rd)
    AmountRow("FD balance (principal)", nw.fd)
    AmountRow("EPF balance", nw.epf)
    AmountRow("EPS (pension, not withdrawable)", nw.eps, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (nw.otherAssets > 0) AmountRow("Other assets", nw.otherAssets)
    AmountRow("Total assets", nw.assets, bold = true, color = PositiveColor)
    HorizontalDivider()
    AmountRow("Credit card outstanding", nw.cardOutstanding, color = if (nw.cardOutstanding > 0) NegativeColor else Color.Unspecified)
    if (nw.loans > 0) AmountRow("Loans", nw.loans)
    if (nw.borrowings > 0) AmountRow("Personal borrowings", nw.borrowings)
    if (nw.otherLiabilities > 0) AmountRow("Other liabilities", nw.otherLiabilities)
    AmountRow("Total liabilities", nw.liabilities, bold = true, color = NegativeColor)
}

@Composable
private fun NetWorthHero(nw: NetWorth) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(HeroGradient)).padding(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Net worth", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
            Text(Money.format(nw.netWorth), color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column { Text("Available", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium); Text(Money.compact(nw.available), color = Color.White, fontWeight = FontWeight.SemiBold) }
                Column { Text("Assets", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium); Text(Money.compact(nw.assets), color = Color.White, fontWeight = FontWeight.SemiBold) }
                Column { Text("You owe", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium); Text(Money.compact(nw.liabilities), color = Color.White, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
fun EventRow(e: FinEvent) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(56.dp)) {
            Text(e.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(e.date.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall)
        }
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(e.kind.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StatusChip(e.status.label, eventStatusColor(e.status))
            }
        }
        e.amount?.let {
            if (e.kind == EventKind.FD_MATURITY || e.kind == EventKind.FD_PAYOUT) EstimateTag()
            Text(Money.format(it, showPaise = false), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun NetWorthGrowth(s: FinanceSnapshot) {
    val points = s.snapshots.sortedBy { it.yearMonth }
    if (points.size < 1) return
    FinCard {
        SectionHeader("Net worth history")
        val last = points.last()
        val prev = points.getOrNull(points.size - 2)
        val yearAgo = points.firstOrNull { it.yearMonth == java.time.YearMonth.parse(last.yearMonth).minusYears(1).toString() }
        AmountRow("This month", last.assets - last.liabilities, bold = true)
        prev?.let { AmountRow("Change vs last month", (last.assets - last.liabilities) - (it.assets - it.liabilities)) }
        yearAgo?.let { AmountRow("Change vs a year ago", (last.assets - last.liabilities) - (it.assets - it.liabilities)) }
        val max = points.maxOf { kotlin.math.abs(it.assets - it.liabilities) }.coerceAtLeast(1)
        points.takeLast(12).forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.yearMonth, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(64.dp))
                ShareBar(((p.assets - p.liabilities).toFloat() / max), modifier = Modifier.weight(1f))
                Text(Money.compact(p.assets - p.liabilities), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(72.dp).padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ManualItemDialog(existing: ManualItemEntity?, kind: ManualKind, onDismiss: () -> Unit, onSave: (ManualItemEntity) -> Unit, onDelete: (ManualItemEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var value by remember { mutableStateOf(existing?.value.input()) }
    var category by remember { mutableStateOf(existing?.category?.let { enumOr(it, ManualCategory.OTHER_ASSET) } ?: ManualCategory.entries.first { it.kind == kind }) }
    var asOf by remember { mutableStateOf(existing?.asOfDate ?: LocalDate.now().toString()) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    EditorDialog(
        title = if (kind == ManualKind.ASSET) "Asset" else "Liability",
        onDismiss = onDismiss,
        saveEnabled = name.isNotBlank() && value.paise() != null,
        onSave = {
            onSave((existing ?: ManualItemEntity(kind = kind.name, category = category.name, name = name, value = 0, asOfDate = asOf))
                .copy(category = category.name, name = name.trim(), value = value.paise() ?: 0, asOfDate = asOf, notes = notes.ifBlank { null }))
        },
        extraAction = existing?.let { { TextButton(onClick = { onDelete(it) }) { Text("Delete", color = NegativeColor) } } },
    ) {
        TextInput(name, { name = it }, "Name")
        Selector("Type", category, ManualCategory.entries.filter { it.kind == kind }.map { it to it.label }, { if (it != null) category = it })
        AmountInput(value, { value = it }, if (kind == ManualKind.ASSET) "Current value" else "Amount outstanding")
        DateInput(asOf, { asOf = it }, "As of")
        TextInput(notes, { notes = it }, "Notes (optional)", singleLine = false)
    }
}
