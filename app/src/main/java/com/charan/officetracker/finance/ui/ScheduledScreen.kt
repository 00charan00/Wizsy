package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.*
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduledScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var editing by remember { mutableStateOf<ScheduledPaymentEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var paying by remember { mutableStateOf<ScheduledPaymentEntity?>(null) }
    var showClosed by remember { mutableStateOf(false) }
    val today = LocalDate.now().toString()
    val list = s.scheduled.filter { showClosed || it.status == ScheduleStatus.ACTIVE.name || it.status == ScheduleStatus.PAUSED.name }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { adding = true }) { Text("Add payment / income") }
                FilterChip(showClosed, { showClosed = !showClosed }, label = { Text("Show finished") })
            }
        }
        item {
            Text("Expected payments never change your balance. Use \"Mark paid\" (or confirm the matching bank SMS) when money actually moves.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (list.isEmpty()) item { EmptyState("Add rent, bills, subscriptions, EMIs or your expected salary.", Icons.Filled.EventRepeat) }
        items(list, key = { it.id }) { p ->
            val status = enumOr(p.status, ScheduleStatus.ACTIVE)
            val overdue = status == ScheduleStatus.ACTIVE && p.nextDueDate < today
            FinCard {
                Row {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold)
                        Text("${enumOr(p.kind, ScheduleKind.EXPENSE).label} · ${enumOr(p.frequency, Frequency.MONTHLY).label}" +
                            (p.categoryId?.let { " · ${s.categoryById[it]?.name}" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(Money.format(p.amount), fontWeight = FontWeight.SemiBold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (status == ScheduleStatus.ACTIVE) "Next: ${Dates.show(p.nextDueDate)}" else "", style = MaterialTheme.typography.bodySmall)
                    when {
                        overdue -> StatusChip("Overdue", NegativeColor)
                        status == ScheduleStatus.PAUSED -> StatusChip("Paused", EstimateColor)
                        status == ScheduleStatus.CANCELLED -> StatusChip("Cancelled", MaterialTheme.colorScheme.outline)
                        status == ScheduleStatus.COMPLETED -> StatusChip("Completed", PositiveColor)
                        else -> StatusChip("Expected", MaterialTheme.colorScheme.primary)
                    }
                }
                val history = s.occurrences.filter { it.paymentId == p.id }.take(3)
                history.forEach { o ->
                    Text("${Dates.show(o.dueDate)}: ${o.status.lowercase()}${o.actualDate?.takeIf { it != o.dueDate }?.let { " on ${Dates.show(it)}" } ?: ""}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (status == ScheduleStatus.ACTIVE) {
                        TextButton(onClick = { paying = p }) { Text(if (p.kind == ScheduleKind.INCOME.name) "Mark received" else "Mark paid") }
                        TextButton(onClick = { vm.run("Skipped") { skipScheduled(p) } }) { Text("Skip") }
                        if (overdue) TextButton(onClick = { vm.run("Marked missed") { skipScheduled(p, missed = true) } }) { Text("Missed") }
                        TextButton(onClick = { vm.run("Paused") { setScheduleStatus(p, ScheduleStatus.PAUSED) } }) { Text("Pause") }
                    }
                    if (status == ScheduleStatus.PAUSED) TextButton(onClick = { vm.run("Resumed") { setScheduleStatus(p, ScheduleStatus.ACTIVE) } }) { Text("Resume") }
                    if (status == ScheduleStatus.ACTIVE || status == ScheduleStatus.PAUSED)
                        TextButton(onClick = { vm.run("Cancelled") { setScheduleStatus(p, ScheduleStatus.CANCELLED) } }) { Text("Cancel", color = NegativeColor) }
                    TextButton(onClick = { editing = p }) { Text("Edit") }
                }
            }
        }
    }

    if (adding || editing != null) ScheduledDialog(editing, s, onDismiss = { adding = false; editing = null }) {
        vm.run("Saved") { saveScheduled(it) }; adding = false; editing = null
    }
    paying?.let { p ->
        var amount by remember(p.id) { mutableStateOf(Money.toInput(p.amount)) }
        var date by remember(p.id) { mutableStateOf(LocalDate.now().toString()) }
        var account by remember(p.id) { mutableStateOf(p.accountId) }
        val card = p.cardId
        EditorDialog(if (p.kind == ScheduleKind.INCOME.name) "Received ${p.name}" else "Paid ${p.name}", { paying = null },
            saveEnabled = amount.paise() != null && (account != null || card != null), onSave = {
                vm.run("Recorded") { markScheduledPaid(p, amount.paise()!!, date, account, card) }; paying = null
            }) {
            AmountInput(amount, { amount = it }, "Actual amount")
            DateInput(date, { date = it }, "Actual date")
            if (p.nextDueDate < date) Text("Paid after the due date (${Dates.show(p.nextDueDate)}).", color = EstimateColor, style = MaterialTheme.typography.bodySmall)
            Selector(if (p.kind == ScheduleKind.INCOME.name) "Into account" else "From account", account, s.accounts.map { it.id to it.name }, { account = it })
        }
    }
}

@Composable
private fun ScheduledDialog(existing: ScheduledPaymentEntity?, s: FinanceSnapshot, onDismiss: () -> Unit, onSave: (ScheduledPaymentEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var amount by remember { mutableStateOf(existing?.amount.input()) }
    var kind by remember { mutableStateOf(enumOr(existing?.kind, ScheduleKind.EXPENSE)) }
    var account by remember { mutableStateOf(existing?.accountId ?: s.accounts.firstOrNull()?.id) }
    var card by remember { mutableStateOf(existing?.cardId) }
    var toAccount by remember { mutableStateOf(existing?.toAccountId) }
    var category by remember { mutableStateOf(existing?.categoryId) }
    var freq by remember { mutableStateOf(enumOr(existing?.frequency, Frequency.MONTHLY)) }
    var start by remember { mutableStateOf(existing?.startDate ?: LocalDate.now().toString()) }
    var next by remember { mutableStateOf(existing?.nextDueDate ?: start) }
    var end by remember { mutableStateOf(existing?.endDate) }
    var reminder by remember { mutableStateOf((existing?.reminderDaysBefore ?: 2).toString()) }
    EditorDialog(if (existing == null) "Scheduled payment" else "Edit schedule", onDismiss,
        saveEnabled = name.isNotBlank() && amount.paise() != null && (kind != ScheduleKind.CARD_BILL || card != null), onSave = {
            onSave((existing ?: ScheduledPaymentEntity(name = name, amount = 0, startDate = start, nextDueDate = next)).copy(
                name = name.trim(), amount = amount.paise()!!, kind = kind.name, accountId = account, cardId = card.takeIf { kind == ScheduleKind.CARD_BILL || kind == ScheduleKind.EXPENSE },
                toAccountId = toAccount.takeIf { kind == ScheduleKind.TRANSFER }, categoryId = category.takeIf { kind == ScheduleKind.EXPENSE || kind == ScheduleKind.INCOME },
                frequency = freq.name, startDate = start, nextDueDate = if (existing == null) start else next, endDate = end, reminderDaysBefore = reminder.toIntOrNull() ?: 2,
            ))
        }) {
        TextInput(name, { name = it }, "Name", supporting = "e.g. Rent, Airtel Fiber, Salary")
        Selector("Kind", kind, ScheduleKind.entries.map { it to it.label }, { if (it != null) kind = it })
        AmountInput(amount, { amount = it }, "Expected amount")
        Selector(if (kind == ScheduleKind.INCOME) "Into account" else "From account", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = kind == ScheduleKind.EXPENSE)
        if (kind == ScheduleKind.CARD_BILL || kind == ScheduleKind.EXPENSE) Selector(if (kind == ScheduleKind.CARD_BILL) "Card to pay" else "Charged to card (optional)", card,
            s.cards.map { it.id to it.name }, { card = it }, allowNone = kind == ScheduleKind.EXPENSE)
        if (kind == ScheduleKind.TRANSFER) Selector("To account", toAccount, s.accounts.map { it.id to it.name }, { toAccount = it })
        if (kind == ScheduleKind.EXPENSE || kind == ScheduleKind.INCOME) {
            val ck = if (kind == ScheduleKind.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
            Selector("Category", category, s.categories.filter { it.kind == ck.name && !it.archived }.map { it.id to it.name }, { category = it }, allowNone = true)
        }
        Selector("Frequency", freq, Frequency.entries.map { it to it.label }, { if (it != null) freq = it })
        DateInput(start, { start = it; if (existing == null) next = it }, if (existing == null) "First due date" else "Start date")
        if (existing != null) DateInput(next, { next = it }, "Next due date")
        DateInput(end, { end = it }, "End date (optional)", allowClear = true, onClear = { end = null })
        NumberInput(reminder, { reminder = it.take(2) }, "Remind days before")
    }
}
