package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.data.TxnInput
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.*
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CardsScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var editing by remember { mutableStateOf<CreditCardEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var statementFor by remember { mutableStateOf<CreditCardEntity?>(null) }
    var payFor by remember { mutableStateOf<CreditCardEntity?>(null) }
    var chargeFor by remember { mutableStateOf<CreditCardEntity?>(null) }
    var expanded by remember { mutableStateOf<String?>(null) }
    val settings by vm.settings.collectAsState()
    val active = s.cards.filter { it.status == RecordStatus.ACTIVE.name }
    val outstanding = active.sumOf { Ledger.cardOutstanding(it, s.transactions) }
    val limit = active.sumOf { it.creditLimit }
    val month = DateRange.month(YearMonth.now())

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            FinCard {
                SectionHeader("All cards") { TextButton(onClick = { adding = true }) { Text("+ Card") } }
                AmountRow("Total outstanding", outstanding, bold = true, color = if (outstanding > 0) NegativeColor else PositiveColor)
                AmountRow("Total available credit", (limit - outstanding).coerceAtLeast(0))
                val util = if (limit > 0) outstanding * 100.0 / limit else 0.0
                Text("Utilization ${"%.1f".format(util)}%", style = MaterialTheme.typography.bodySmall)
                ShareBar((util / 100).toFloat(), if (util >= settings.utilizationThresholdPct) NegativeColor else MaterialTheme.colorScheme.primary)
                val bills = Ledger.events(s, DateRange(LocalDate.now(), LocalDate.now().plusDays(35))).filter { it.kind == EventKind.CARD_DUE }
                bills.forEach { EventRow(it) }
            }
        }
        if (s.cards.isEmpty()) item { EmptyState("Add your credit cards to track bills and utilization.", Icons.Filled.CreditCard) }
        items(s.cards, key = { it.id }) { c ->
            val out = Ledger.cardOutstanding(c, s.transactions)
            val util = if (c.creditLimit > 0) out * 100.0 / c.creditLimit else 0.0
            FinCard(onClick = { expanded = if (expanded == c.id) null else c.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.CreditCard)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontWeight = FontWeight.SemiBold)
                        Text("${c.bankName} ••${c.maskedNumber} · statement ${c.statementDay} · due ${c.dueDay}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(Money.format(out), fontWeight = FontWeight.SemiBold, color = if (out > 0) NegativeColor else PositiveColor)
                }
                ShareBar((util / 100).toFloat(), if (util >= settings.utilizationThresholdPct) NegativeColor else MaterialTheme.colorScheme.primary)
                Text("${"%.1f".format(util)}% of ${Money.format(c.creditLimit, false)} · available ${Money.format((c.creditLimit - out).coerceAtLeast(0), false)}",
                    style = MaterialTheme.typography.bodySmall)
                if (c.status != RecordStatus.ACTIVE.name) StatusChip("Closed", MaterialTheme.colorScheme.outline)
                if (expanded == c.id) {
                    HorizontalDivider()
                    AmountRow("Spent this month", Ledger.cardSpend(c, s.transactions, month))
                    if (c.annualFee > 0) AmountRow("Annual fee", c.annualFee)
                    if (c.rewardPoints > 0) TextRow("Reward points", c.rewardPoints.toString())
                    val statements = s.statements.filter { it.cardId == c.id }.sortedByDescending { it.statementDate }
                    if (statements.isNotEmpty()) Text("Statements", fontWeight = FontWeight.SemiBold)
                    statements.take(6).forEach { st ->
                        val paid = Ledger.statementPaid(st, s.statements, s.transactions)
                        val state = when { paid >= st.totalDue -> "Paid" to PositiveColor; paid >= st.minimumDue && paid > 0 -> "Partly paid" to EstimateColor
                            st.dueDate < LocalDate.now().toString() -> "Overdue" to NegativeColor; else -> "Unpaid" to MaterialTheme.colorScheme.primary }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${Dates.show(st.statementDate)} · due ${Dates.show(st.dueDate)}", style = MaterialTheme.typography.bodyMedium)
                                Text("Total ${Money.format(st.totalDue)} · min ${Money.format(st.minimumDue)} · paid ${Money.format(paid)}", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusChip(state.first, state.second)
                        }
                    }
                    val payments = Ledger.cardPayments(c, s.transactions)
                    if (payments.isNotEmpty()) Text("Payment history", fontWeight = FontWeight.SemiBold)
                    payments.take(6).forEach { TxnLine(it, s) }
                    val recent = s.transactions.filter { it.cardId == c.id && it.type != TxnType.CREDIT_CARD_PAYMENT.name }.take(8)
                    if (recent.isNotEmpty()) Text("Recent card transactions", fontWeight = FontWeight.SemiBold)
                    recent.forEach { TxnLine(it, s) }
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { payFor = c }) { Text("Pay bill") }
                        OutlinedButton(onClick = { statementFor = c }) { Text("Add statement") }
                        OutlinedButton(onClick = { chargeFor = c }) { Text("Add purchase / fee") }
                        OutlinedButton(onClick = { editing = c }) { Text("Edit") }
                    }
                }
            }
        }
    }

    if (adding || editing != null) CardDialog(editing, onDismiss = { adding = false; editing = null }) {
        vm.run("Card saved") { saveCard(it) }; adding = false; editing = null
    }
    statementFor?.let { c -> StatementDialog(c, onDismiss = { statementFor = null }) { vm.run("Statement saved") { saveStatement(it) }; statementFor = null } }
    payFor?.let { c ->
        val latest = s.statements.filter { it.cardId == c.id }.maxByOrNull { it.statementDate }
        TxnEditorDialog(s, "Pay ${c.name}", TxnInput(TxnType.CREDIT_CARD_PAYMENT, Direction.OUT,
            latest?.let { (it.totalDue - Ledger.statementPaid(it, s.statements, s.transactions)).coerceAtLeast(0) } ?: Ledger.cardOutstanding(c, s.transactions).coerceAtLeast(0),
            LocalDate.now().toString(), accountId = s.accounts.firstOrNull { it.type != AccountType.CASH.name }?.id, cardId = c.id, merchant = "${c.name} bill"),
            onDismiss = { payFor = null }, onSave = { vm.run("Payment recorded") { saveTransaction(it) }; payFor = null })
    }
    chargeFor?.let { c ->
        // Category left unassigned: the user picks Purchase category, or "Card Charges & Fees" for interest / late / annual fees.
        TxnEditorDialog(s, "Card purchase / charge", TxnInput(TxnType.EXPENSE, Direction.OUT, 0, LocalDate.now().toString(), cardId = c.id),
            onDismiss = { chargeFor = null }, onSave = { vm.run("Saved") { saveTransaction(it) }; chargeFor = null })
    }
}

@Composable
private fun CardDialog(existing: CreditCardEntity?, onDismiss: () -> Unit, onSave: (CreditCardEntity) -> Unit) {
    var bank by remember { mutableStateOf(existing?.bankName ?: "") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var last4 by remember { mutableStateOf(existing?.maskedNumber ?: "") }
    var limit by remember { mutableStateOf(existing?.creditLimit.input()) }
    var opening by remember { mutableStateOf(existing?.openingOutstanding.input()) }
    var openingDate by remember { mutableStateOf(existing?.openingDate ?: LocalDate.now().toString()) }
    var billing by remember { mutableStateOf((existing?.billingDay ?: 1).toString()) }
    var statement by remember { mutableStateOf((existing?.statementDay ?: 1).toString()) }
    var due by remember { mutableStateOf((existing?.dueDay ?: 20).toString()) }
    var fee by remember { mutableStateOf(existing?.annualFee.input()) }
    var points by remember { mutableStateOf((existing?.rewardPoints ?: 0).toString()) }
    var closed by remember { mutableStateOf(existing?.status == RecordStatus.CLOSED.name) }
    fun day(s: String) = s.toIntOrNull()?.takeIf { it in 1..31 }
    EditorDialog(if (existing == null) "Add credit card" else "Edit card", onDismiss,
        saveEnabled = name.isNotBlank() && day(statement) != null && day(due) != null && day(billing) != null,
        onSave = {
            onSave((existing ?: CreditCardEntity(bankName = bank, name = name, openingDate = openingDate)).copy(
                bankName = bank.trim(), name = name.trim(), maskedNumber = last4, creditLimit = limit.paise() ?: 0, openingOutstanding = opening.paise() ?: 0,
                openingDate = openingDate, billingDay = day(billing)!!, statementDay = day(statement)!!, dueDay = day(due)!!, annualFee = fee.paise() ?: 0,
                rewardPoints = points.toLongOrNull() ?: 0, status = if (closed) RecordStatus.CLOSED.name else RecordStatus.ACTIVE.name,
            ))
        }) {
        TextInput(bank, { bank = it }, "Bank")
        TextInput(name, { name = it }, "Card name")
        NumberInput(last4, { last4 = it.take(4) }, "Last 4 digits", supporting = "Used to match SMS. CVV and full number are never stored.")
        AmountInput(limit, { limit = it }, "Credit limit")
        AmountInput(opening, { opening = it }, "Current outstanding")
        DateInput(openingDate, { openingDate = it }, "Outstanding as of")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberInput(billing, { billing = it.take(2) }, "Billing day", Modifier.weight(1f))
            NumberInput(statement, { statement = it.take(2) }, "Statement day", Modifier.weight(1f))
            NumberInput(due, { due = it.take(2) }, "Due day", Modifier.weight(1f))
        }
        AmountInput(fee, { fee = it }, "Annual fee")
        NumberInput(points, { points = it }, "Reward points")
        if (existing != null) SwitchLine("Card closed", closed, { closed = it })
    }
}

@Composable
private fun StatementDialog(card: CreditCardEntity, onDismiss: () -> Unit, onSave: (CardStatementEntity) -> Unit) {
    val today = LocalDate.now()
    var date by remember { mutableStateOf(Dates.dayInMonth(today, card.statementDay).let { if (it.isAfter(today)) Dates.dayInMonth(today.minusMonths(1), card.statementDay) else it }.toString()) }
    var due by remember { mutableStateOf(LocalDate.parse(date).let { d -> Dates.dayInMonth(if (card.dueDay > card.statementDay) d else d.plusMonths(1), card.dueDay) }.toString()) }
    var total by remember { mutableStateOf("") }
    var min by remember { mutableStateOf("") }
    EditorDialog("Statement · ${card.name}", onDismiss, saveEnabled = total.paise() != null, onSave = {
        onSave(CardStatementEntity(cardId = card.id, statementDate = date, dueDate = due, totalDue = total.paise()!!, minimumDue = min.paise() ?: 0))
    }) {
        DateInput(date, { date = it }, "Statement date")
        DateInput(due, { due = it }, "Payment due date")
        AmountInput(total, { total = it }, "Total amount due")
        AmountInput(min, { min = it }, "Minimum amount due")
    }
}
