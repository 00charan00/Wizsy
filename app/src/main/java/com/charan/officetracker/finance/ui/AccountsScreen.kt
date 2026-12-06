package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Payments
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

@Composable
fun AccountsScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var editing by remember { mutableStateOf<AccountEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var reconcile by remember { mutableStateOf<AccountEntity?>(null) }
    var transfer by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf<String?>(null) }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { adding = true }) { Text("Add account") }
                OutlinedButton(onClick = { transfer = true }, enabled = s.accounts.size >= 2) { Text("Transfer between accounts") }
            }
        }
        val active = s.accounts.sortedWith(compareBy({ it.status != RecordStatus.ACTIVE.name }, { it.type == AccountType.CASH.name }, { it.name }))
        if (active.isEmpty()) item { EmptyState("Add your bank accounts with their opening balance.", Icons.Filled.AccountBalance) }
        items(active, key = { it.id }) { a ->
            val balance = remember(s) { Ledger.accountBalance(a, s.transactions) }
            val recon = s.reconciliations.filter { it.targetId == a.id }.maxByOrNull { it.createdAt }
            FinCard(onClick = { expanded = if (expanded == a.id) null else a.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(if (a.type == AccountType.CASH.name) Icons.Filled.Payments else Icons.Filled.AccountBalance)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.name, fontWeight = FontWeight.SemiBold)
                        Text(listOf(a.bankName, enumOr(a.type, AccountType.SAVINGS).name.lowercase().replaceFirstChar { it.uppercase() },
                            a.maskedNumber.takeIf { it.isNotBlank() }?.let { "••$it" }).filter { !it.isNullOrBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(Money.format(balance), fontWeight = FontWeight.SemiBold, color = if (balance < 0) NegativeColor else MaterialTheme.colorScheme.onSurface)
                }
                if (a.status != RecordStatus.ACTIVE.name) StatusChip("Closed", MaterialTheme.colorScheme.outline)
                recon?.let {
                    val diff = it.reported - it.calculated
                    Text(
                        if (diff == 0L) "Matched bank balance on ${Dates.show(it.date)}"
                        else "Bank reported ${Money.format(it.reported)} on ${Dates.show(it.date)} (difference ${Money.format(diff, sign = true)}${if (it.adjustmentTxnId != null) ", adjusted" else ""})",
                        style = MaterialTheme.typography.bodySmall, color = if (diff == 0L || it.adjustmentTxnId != null) PositiveColor else EstimateColor,
                    )
                }
                if (expanded == a.id) {
                    HorizontalDivider()
                    AmountRow("Opening balance (${Dates.show(a.openingDate)})", a.openingBalance)
                    val recent = s.transactions.filter { it.accountId == a.id || it.toAccountId == a.id }.take(8)
                    if (recent.isEmpty()) Text("No transactions yet.", style = MaterialTheme.typography.bodySmall)
                    recent.forEach { t -> TxnLine(t, s, perspectiveAccountId = a.id) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editing = a }) { Text("Edit") }
                        OutlinedButton(onClick = { reconcile = a }) { Text("Reconcile") }
                    }
                }
            }
        }
    }

    if (adding || editing != null) AccountDialog(editing, onDismiss = { adding = false; editing = null }) { acc ->
        vm.run("Account saved") { saveAccount(acc) }; adding = false; editing = null
    }
    reconcile?.let { a ->
        ReconcileDialog(a.name, Ledger.accountBalance(a, s.transactions), onDismiss = { reconcile = null }) { reported, date, adjust ->
            vm.run(if (adjust) "Balance adjusted" else "Reconciliation saved") { reconcileAccount(a, reported, date, adjust) }; reconcile = null
        }
    }
    if (transfer) TransferDialog(s, onDismiss = { transfer = false }) { input ->
        vm.run("Transfer saved") { saveTransaction(input) }; transfer = false
    }
}

@Composable
fun AccountDialog(existing: AccountEntity?, onDismiss: () -> Unit, onSave: (AccountEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var bank by remember { mutableStateOf(existing?.bankName ?: "") }
    var type by remember { mutableStateOf(enumOr(existing?.type, AccountType.SAVINGS)) }
    var masked by remember { mutableStateOf(existing?.maskedNumber ?: "") }
    var opening by remember { mutableStateOf(existing?.openingBalance.input()) }
    var negative by remember { mutableStateOf((existing?.openingBalance ?: 0) < 0) }
    var openingDate by remember { mutableStateOf(existing?.openingDate ?: LocalDate.now().toString()) }
    var closed by remember { mutableStateOf(existing?.status == RecordStatus.CLOSED.name) }
    var lowAlert by remember { mutableStateOf(existing?.lowBalanceThreshold.input()) }
    EditorDialog(
        title = if (existing == null) "Add account" else "Edit account",
        onDismiss = onDismiss,
        saveEnabled = name.isNotBlank() && (opening.isEmpty() || opening.paise() != null),
        onSave = {
            val ob = (opening.paise() ?: 0).let { if (negative) -kotlin.math.abs(it) else it }
            onSave((existing ?: AccountEntity(name = name, openingDate = openingDate)).copy(
                name = name.trim(), bankName = bank.trim(), type = type.name, maskedNumber = masked.trim(), openingBalance = ob, openingDate = openingDate,
                status = if (closed) RecordStatus.CLOSED.name else RecordStatus.ACTIVE.name, lowBalanceThreshold = lowAlert.paise(),
            ))
        },
    ) {
        TextInput(name, { name = it }, "Account name", supporting = "e.g. ICICI Salary")
        TextInput(bank, { bank = it }, "Bank name")
        Selector("Account type", type, AccountType.entries.map { it to it.name.lowercase().replaceFirstChar { c -> c.uppercase() } }, { if (it != null) type = it })
        TextInput(masked, { masked = it.filter(Char::isDigit).take(6) }, "Last digits of account number", supporting = "Used to match bank SMS (e.g. 636 for XX636). Never enter the full number.",
            keyboard = androidx.compose.ui.text.input.KeyboardType.Number)
        AmountInput(opening, { opening = it }, "Opening balance")
        SwitchLine("Opening balance is negative (overdraft)", negative, { negative = it })
        DateInput(openingDate, { openingDate = it }, "Opening balance date", )
        Text("Transactions dated before this day are not added to the balance.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AmountInput(lowAlert, { lowAlert = it }, "Low balance alert (optional)")
        if (existing != null) SwitchLine("Account closed", closed, { closed = it })
    }
}

@Composable
fun ReconcileDialog(name: String, calculated: Long, onDismiss: () -> Unit, onSave: (Long, String, Boolean) -> Unit) {
    var reported by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var adjust by remember { mutableStateOf(false) }
    val r = reported.paise()
    EditorDialog("Reconcile $name", onDismiss, onSave = { onSave(r!!, date, adjust) }, saveEnabled = r != null) {
        AmountRow("Calculated balance", calculated, bold = true)
        AmountInput(reported, { reported = it }, "Balance reported by bank")
        DateInput(date, { date = it }, "As of")
        if (r != null) AmountRow("Difference", r - calculated, color = if (r == calculated) PositiveColor else NegativeColor)
        SwitchLine("Post an adjustment for the difference", adjust, { adjust = it }, "Adjustments are not counted as income or expense.")
    }
}

@Composable
fun TransferDialog(s: FinanceSnapshot, onDismiss: () -> Unit, onSave: (TxnInput) -> Unit) {
    val accounts = s.accounts.filter { it.status == RecordStatus.ACTIVE.name }
    var from by remember { mutableStateOf(accounts.firstOrNull()?.id) }
    var to by remember { mutableStateOf(accounts.getOrNull(1)?.id) }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var note by remember { mutableStateOf("") }
    EditorDialog("Transfer between my accounts", onDismiss, saveEnabled = amount.paise() != null && from != null && to != null && from != to, onSave = {
        onSave(TxnInput(TxnType.INTERNAL_TRANSFER, Direction.OUT, amount.paise()!!, date, accountId = from, toAccountId = to, description = note.ifBlank { "Transfer" }))
    }) {
        Selector("From", from, accounts.map { it.id to it.name }, { from = it })
        Selector("To", to, accounts.map { it.id to it.name }, { to = it })
        AmountInput(amount, { amount = it })
        DateInput(date, { date = it }, "Date")
        TextInput(note, { note = it }, "Note (optional)")
        Text("Internal transfers are never counted as income or expense.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One transaction line; amount is signed from the point of view of [perspectiveAccountId] when given. */
@Composable
fun TxnLine(t: TransactionEntity, s: FinanceSnapshot, perspectiveAccountId: String? = null, onClick: (() -> Unit)? = null) {
    val type = enumOr(t.type, TxnType.EXPENSE)
    val incoming = when {
        perspectiveAccountId != null && t.toAccountId == perspectiveAccountId -> true
        perspectiveAccountId != null -> t.direction == Direction.IN.name
        type == TxnType.INTERNAL_TRANSFER -> null
        else -> t.direction == Direction.IN.name
    }
    val title = t.merchant ?: t.description ?: type.label
    val subtitle = buildList {
        add(Dates.show(t.date))
        add(type.label)
        t.categoryId?.let { s.categoryById[it]?.name }?.let(::add)
        t.accountId?.let { s.accountById[it]?.name }?.let(::add)
        t.cardId?.let { s.cardById[it]?.name }?.let(::add)
        if (type == TxnType.INTERNAL_TRANSFER) t.toAccountId?.let { s.accountById[it]?.name }?.let { add("→ $it") }
    }.joinToString(" · ")
    val modifier = if (onClick != null) Modifier.fillMaxWidth() else Modifier.fillMaxWidth()
    Surface(onClick = onClick ?: {}, enabled = onClick != null, color = androidx.compose.ui.graphics.Color.Transparent, modifier = modifier) {
        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Text(
                (if (incoming == true) "+" else if (incoming == false) "−" else "") + Money.format(t.amount),
                color = when (incoming) { true -> PositiveColor; false -> MaterialTheme.colorScheme.onSurface; null -> MaterialTheme.colorScheme.onSurfaceVariant },
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
