package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.data.TxnInput
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.*
import java.time.LocalDate

@Composable
fun TransactionsScreen(vm: FinanceViewModel, s: FinanceSnapshot, nav: (Section) -> Unit) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<TxnType?>(null) }
    var accountFilter by remember { mutableStateOf<String?>(null) }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var period by remember { mutableStateOf(Period.YEAR) }
    var editing by remember { mutableStateOf<TransactionEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    val range = DateRange.of(period)

    val filtered = remember(s, query, typeFilter, accountFilter, categoryFilter, period) {
        s.transactions.filter { t ->
            t.date in range &&
                (typeFilter == null || t.type == typeFilter!!.name) &&
                (accountFilter == null || t.accountId == accountFilter || t.toAccountId == accountFilter || t.cardId == accountFilter) &&
                (categoryFilter == null || t.categoryId == categoryFilter) &&
                (query.isBlank() || listOfNotNull(t.merchant, t.description, t.notes, t.reference, s.categoryById[t.categoryId]?.name)
                    .any { it.contains(query, ignoreCase = true) } || Money.toInput(t.amount) == query.trim())
        }
    }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { adding = true }) { Text("Add transaction") }
                OutlinedButton(onClick = { nav(Section.CATEGORIES) }) { Text("Categories & rules") }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Search merchant, note, reference, amount") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item { ChipRow(Period.entries.filter { it != Period.CUSTOM }.map { it to it.label }, period) { period = it } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Selector("Type", typeFilter, TxnType.entries.map { it to it.label }, { typeFilter = it }, Modifier.weight(1f), allowNone = true, noneLabel = "All types")
                Selector("Account / card", accountFilter, s.accounts.map { it.id to it.name } + s.cards.map { it.id to it.name }, { accountFilter = it }, Modifier.weight(1f), allowNone = true, noneLabel = "All")
            }
        }
        item { Selector("Category", categoryFilter, s.categories.map { it.id to it.name }, { categoryFilter = it }, allowNone = true, noneLabel = "All categories") }
        item {
            val f = Ledger.flow(s.copy(transactions = filtered), range)
            Text("${filtered.size} transactions · in ${Money.format(f.income)} · spent ${Money.format(f.netExpense)}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (filtered.isEmpty()) item { EmptyState("No transactions match.", Icons.AutoMirrored.Filled.ReceiptLong) }
        items(filtered, key = { it.id }) { t ->
            TxnLine(t, s, onClick = { editing = t })
            HorizontalDivider()
        }
    }

    if (adding || editing != null) {
        val existing = editing
        TxnEditorDialog(
            s = s,
            title = if (existing == null) "Add transaction" else "Edit transaction",
            initial = existing?.let { inputOf(it) } ?: TxnInput(TxnType.EXPENSE, Direction.OUT, 0, LocalDate.now().toString(),
                accountId = s.accounts.firstOrNull { it.type != AccountType.CASH.name }?.id ?: s.accounts.firstOrNull()?.id),
            onDismiss = { adding = false; editing = null },
            onSave = { input -> vm.run("Saved") { saveTransaction(input, existing) }; adding = false; editing = null },
            onDelete = existing?.let { { vm.run("Deleted") { deleteTransaction(it) }; editing = null } },
            sourceNote = existing?.let { "Source: ${it.source.lowercase()}" + (it.smsId?.let { " (from SMS)" } ?: "") },
        )
    }
}

fun inputOf(t: TransactionEntity) = TxnInput(
    type = enumOr(t.type, TxnType.EXPENSE), direction = enumOr(t.direction, Direction.OUT), amount = t.amount, date = t.date, time = t.time,
    accountId = t.accountId, toAccountId = t.toAccountId, cardId = t.cardId, rdId = t.rdId, fdId = t.fdId, categoryId = t.categoryId,
    merchant = t.merchant, description = t.description, reference = t.reference, notes = t.notes, linkedTxnId = t.linkedTxnId,
    scheduledPaymentId = t.scheduledPaymentId,
)

/** Editable form state for one transaction. */
class TxnFormState(initial: TxnInput) {
    var type by mutableStateOf(initial.type)
    var direction by mutableStateOf(initial.direction)
    var amount by mutableStateOf(if (initial.amount > 0) Money.toInput(initial.amount) else "")
    var date by mutableStateOf(initial.date)
    var accountId by mutableStateOf(initial.accountId)
    var toAccountId by mutableStateOf(initial.toAccountId)
    var cardId by mutableStateOf(initial.cardId)
    var rdId by mutableStateOf(initial.rdId)
    var fdId by mutableStateOf(initial.fdId)
    var categoryId by mutableStateOf(initial.categoryId)
    var merchant by mutableStateOf(initial.merchant ?: "")
    var description by mutableStateOf(initial.description ?: "")
    var reference by mutableStateOf(initial.reference ?: "")
    var notes by mutableStateOf(initial.notes ?: "")
    var linkedTxnId by mutableStateOf(initial.linkedTxnId)
    private val time = initial.time
    private val scheduledPaymentId = initial.scheduledPaymentId

    fun toInput(): TxnInput? {
        val paise = amount.paise() ?: return null
        val usesCardOnly = type in setOf(TxnType.EXPENSE, TxnType.REFUND, TxnType.REVERSAL) && cardId != null
        return TxnInput(
            type = type, direction = direction, amount = paise, date = date, time = time,
            accountId = if (usesCardOnly) null else accountId, toAccountId = toAccountId,
            cardId = cardId.takeIf { type in setOf(TxnType.EXPENSE, TxnType.REFUND, TxnType.REVERSAL, TxnType.CREDIT_CARD_PAYMENT, TxnType.ADJUSTMENT) },
            rdId = rdId.takeIf { type == TxnType.INVESTMENT || type == TxnType.INTEREST_CREDIT },
            fdId = fdId.takeIf { type == TxnType.INVESTMENT || type == TxnType.INTEREST_CREDIT },
            categoryId = categoryId, merchant = merchant, description = description, reference = reference, notes = notes,
            linkedTxnId = linkedTxnId.takeIf { type == TxnType.REFUND || type == TxnType.REVERSAL }, scheduledPaymentId = scheduledPaymentId,
        )
    }
}

/** The form fields. [missing] highlights what an SMS didn't contain. */
@Composable
fun TxnFormFields(f: TxnFormState, s: FinanceSnapshot, missing: List<String> = emptyList()) {
    val accounts = s.accounts.filter { it.status == RecordStatus.ACTIVE.name || it.id == f.accountId }
    val cards = s.cards.filter { it.status == RecordStatus.ACTIVE.name || it.id == f.cardId }
    fun hint(field: String) = if (missing.any { it.startsWith(field) }) "Not in SMS — please fill" else null

    Selector("Transaction type", f.type, TxnType.entries.map { it to it.label }, { if (it != null) f.type = it })
    AmountInput(f.amount, { f.amount = it })
    DateInput(f.date, { f.date = it }, "Date")
    hint("Date")?.let { Text("Date wasn't in the SMS; using the time it was received.", style = MaterialTheme.typography.bodySmall, color = EstimateColor) }

    when (f.type) {
        TxnType.INTERNAL_TRANSFER -> {
            Selector("From account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it }, supporting = hint("Account"))
            Selector("To account", f.toAccountId, accounts.map { it.id to it.name }, { f.toAccountId = it })
        }
        TxnType.CREDIT_CARD_PAYMENT -> {
            Selector("Paid from account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it }, allowNone = true, noneLabel = "Not a tracked account",
                supporting = "Reduces bank balance and card outstanding; not an expense.")
            Selector("Credit card", f.cardId, cards.map { it.id to it.name }, { f.cardId = it })
        }
        TxnType.EXPENSE, TxnType.REFUND, TxnType.REVERSAL -> {
            Selector("Credit card", f.cardId, cards.map { it.id to "${it.name} ••${it.maskedNumber}" }, { f.cardId = it }, allowNone = true, noneLabel = "Not a card transaction")
            if (f.cardId == null) Selector("Account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it }, supporting = hint("Account"))
        }
        TxnType.INVESTMENT, TxnType.INTEREST_CREDIT -> {
            Selector("Account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it }, allowNone = f.type == TxnType.INTEREST_CREDIT,
                noneLabel = "Reinvested / not a tracked account", supporting = hint("Account"))
            Selector("Recurring deposit", f.rdId, s.rds.map { it.id to it.name }, { f.rdId = it; if (it != null) f.fdId = null }, allowNone = true)
            Selector("Fixed deposit", f.fdId, s.fds.map { it.id to it.name }, { f.fdId = it; if (it != null) f.rdId = null }, allowNone = true)
            if (f.type == TxnType.INVESTMENT) {
                ChipRow(listOf(Direction.OUT to "Money invested", Direction.IN to "Money returned (maturity / closure)"), f.direction) { f.direction = it }
                if (f.direction == Direction.IN && (f.rdId != null || f.fdId != null))
                    Text("On confirm, the deposit is marked matured and anything above the principal is recorded as interest.", style = MaterialTheme.typography.bodySmall, color = EstimateColor)
            }
        }
        TxnType.ADJUSTMENT -> {
            Selector("Account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it })
            ChipRow(listOf(Direction.IN to "Increase balance", Direction.OUT to "Decrease balance"), f.direction) { f.direction = it }
        }
        TxnType.INCOME -> Selector("Account", f.accountId, accounts.map { it.id to it.name }, { f.accountId = it }, supporting = hint("Account"))
    }

    val kind = when (f.type) {
        TxnType.EXPENSE -> CategoryKind.EXPENSE
        TxnType.INCOME, TxnType.INTEREST_CREDIT, TxnType.REFUND, TxnType.REVERSAL -> CategoryKind.INCOME
        else -> null
    }
    if (kind != null) {
        val cats = s.categories.filter { !it.archived && (it.kind == kind.name || (f.type == TxnType.REFUND && it.kind == CategoryKind.EXPENSE.name)) }
        Selector("Category", f.categoryId, cats.map { it.id to it.name }, { f.categoryId = it }, allowNone = true, noneLabel = "Unassigned", supporting = hint("Category"))
    }
    if (f.type == TxnType.REFUND || f.type == TxnType.REVERSAL) {
        val candidates = s.transactions.filter { it.type == TxnType.EXPENSE.name && (f.cardId == null || it.cardId == f.cardId) }.take(40)
        Selector("Original expense (optional)", f.linkedTxnId, candidates.map { it.id to "${Dates.show(it.date)} · ${it.merchant ?: "Expense"} · ${Money.format(it.amount)}" },
            { f.linkedTxnId = it; it?.let { id -> s.transactions.firstOrNull { t -> t.id == id }?.categoryId?.let { c -> f.categoryId = c } } }, allowNone = true)
    }
    TextInput(f.merchant, { f.merchant = it }, "Merchant / recipient", supporting = hint("Merchant"))
    TextInput(f.description, { f.description = it }, "Purpose / description", supporting = hint("Purpose")?.let { "What was this for?" })
    TextInput(f.reference, { f.reference = it }, "Reference (UPI / txn id)")
    TextInput(f.notes, { f.notes = it }, "Notes (optional)", singleLine = false)
}

@Composable
fun TxnEditorDialog(
    s: FinanceSnapshot,
    title: String,
    initial: TxnInput,
    onDismiss: () -> Unit,
    onSave: (TxnInput) -> Unit,
    onDelete: (() -> Unit)? = null,
    sourceNote: String? = null,
) {
    val f = remember { TxnFormState(initial) }
    var confirmDelete by remember { mutableStateOf(false) }
    EditorDialog(
        title = title, onDismiss = onDismiss, saveEnabled = f.toInput() != null,
        onSave = { f.toInput()?.let(onSave) },
        extraAction = onDelete?.let { { TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = NegativeColor) } } },
    ) {
        sourceNote?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        TxnFormFields(f, s)
    }
    if (confirmDelete) ConfirmDialog("Delete transaction?", "Balances and reports will be recalculated. If it came from an SMS, the SMS returns to the review queue.",
        "Delete", destructive = true, onDismiss = { confirmDelete = false }) { onDelete?.invoke() }
}

@Composable
fun CategoriesScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var newCat by remember { mutableStateOf<CategoryKind?>(null) }
    var editRule by remember { mutableStateOf<CategoryRuleEntity?>(null) }
    var addRule by remember { mutableStateOf(false) }
    val settings by vm.settings.collectAsState()
    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Categorisation rules") { TextButton(onClick = { addRule = true }) { Text("+ Rule") } } }
        item {
            Text("When an SMS contains the text, the category / type is suggested. Suggestions always need your confirmation unless the rule is trusted AND auto-confirm is on.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            SwitchLine("Auto-confirm with trusted rules", settings.autoConfirmTrusted, { on -> vm.updateSettings { it.copy(autoConfirmTrusted = on) } },
                "Only when account, amount and category are all known.")
        }
        items(s.rules, key = { it.id }) { r ->
            FinCard(onClick = { editRule = r }) {
                Text("\"${r.pattern}\" → ${r.categoryId?.let { s.categoryById[it]?.name } ?: r.txnType?.let { enumOr(it, TxnType.EXPENSE).label } ?: "—"}", fontWeight = FontWeight.Medium)
                if (r.trusted) StatusChip("Trusted", PositiveColor)
            }
        }
        CategoryKind.entries.forEach { kind ->
            item { SectionHeader(if (kind == CategoryKind.EXPENSE) "Expense categories" else "Income categories") { TextButton(onClick = { newCat = kind }) { Text("+ Category") } } }
            items(s.categories.filter { it.kind == kind.name }, key = { it.id }) { c ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(c.name, modifier = Modifier.weight(1f), color = if (c.archived) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface)
                    if (!c.isDefault) TextButton(onClick = { vm.run { archiveCategory(c, !c.archived) } }) { Text(if (c.archived) "Restore" else "Hide") }
                }
            }
        }
    }
    newCat?.let { kind ->
        var name by remember { mutableStateOf("") }
        EditorDialog("New ${kind.name.lowercase()} category", { newCat = null }, saveEnabled = name.isNotBlank(), onSave = { vm.run("Category added") { saveCategory(name, kind) }; newCat = null }) {
            TextInput(name, { name = it }, "Name")
        }
    }
    if (addRule || editRule != null) {
        val existing = editRule
        var pattern by remember(existing) { mutableStateOf(existing?.pattern ?: "") }
        var cat by remember(existing) { mutableStateOf(existing?.categoryId) }
        var type by remember(existing) { mutableStateOf(existing?.txnType?.let { enumOr(it, TxnType.EXPENSE) }) }
        var trusted by remember(existing) { mutableStateOf(existing?.trusted ?: false) }
        EditorDialog("Rule", { addRule = false; editRule = null }, saveEnabled = pattern.isNotBlank() && (cat != null || type != null), onSave = {
            vm.run("Rule saved") { saveRule((existing ?: CategoryRuleEntity(pattern = pattern)).copy(pattern = pattern, categoryId = cat, txnType = type?.name, trusted = trusted)) }
            addRule = false; editRule = null
        }, extraAction = existing?.let { { TextButton(onClick = { vm.run("Rule deleted") { deleteRule(it) }; editRule = null }) { Text("Delete", color = NegativeColor) } } }) {
            TextInput(pattern, { pattern = it }, "When SMS / merchant contains", supporting = "e.g. Swiggy, PVR, RD 5008")
            Selector("Suggest category", cat, s.categories.filter { !it.archived }.map { it.id to it.name }, { cat = it }, allowNone = true)
            Selector("Suggest type", type, TxnType.entries.map { it to it.label }, { type = it }, allowNone = true, noneLabel = "Keep detected type")
            SwitchLine("Trusted", trusted, { trusted = it }, "May auto-confirm if auto-confirm is enabled.")
        }
    }
}
