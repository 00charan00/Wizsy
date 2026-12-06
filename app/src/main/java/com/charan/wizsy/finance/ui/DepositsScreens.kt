@file:OptIn(ExperimentalLayoutApi::class)

package com.charan.wizsy.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.wizsy.finance.domain.*
import com.charan.wizsy.finance.model.*
import java.time.LocalDate

// ============================================================================ Recurring deposits

@Composable
fun RdScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var editing by remember { mutableStateOf<RecurringDepositEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var paying by remember { mutableStateOf<Pair<RecurringDepositEntity, RdInstallmentEntity>?>(null) }
    var closing by remember { mutableStateOf<RecurringDepositEntity?>(null) }
    var catchingUp by remember { mutableStateOf<RecurringDepositEntity?>(null) }
    val active = s.rds.filter { it.status == DepositStatus.ACTIVE.name }
    val today = LocalDate.now().toString()

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            FinCard {
                SectionHeader("All RDs") { TextButton(onClick = { adding = true }) { Text("+ RD") } }
                AmountRow("Principal paid (active)", active.sumOf { Ledger.rdPrincipalPaid(it, s.rdInstallments) }, bold = true)
                AmountRow("Monthly installments", active.sumOf { it.monthlyInstallment })
                AmountRow("Estimated maturity value", active.sumOf { Ledger.rdEstimate(it).finalValue }, estimate = true)
                AmountRow("Estimated interest", active.sumOf { Ledger.rdEstimate(it).totalInterest }, estimate = true, color = PositiveColor)
                Text("RD contributions are investments, not expenses.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (s.rds.isEmpty()) item { EmptyState("Add a recurring deposit to track installments and maturity.", Icons.Filled.Savings) }
        items(s.rds, key = { it.id }) { rd ->
            val inst = s.rdInstallments.filter { it.rdId == rd.id }.sortedBy { it.installmentNo }
            val paid = inst.count { it.status == InstallmentStatus.PAID.name }
            val missed = Ledger.rdMissed(rd, s.rdInstallments)
            val est = Ledger.rdEstimate(rd)
            val status = enumOr(rd.status, DepositStatus.ACTIVE)
            FinCard(onClick = { expanded = if (expanded == rd.id) null else rd.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Savings)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(rd.name, fontWeight = FontWeight.SemiBold)
                        Text("${rd.bankName} · ${Money.format(rd.monthlyInstallment, false)}/month · ${rd.interestRate}% · ${rd.tenureMonths} months",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusChip(status.label, if (status == DepositStatus.ACTIVE) MaterialTheme.colorScheme.primary else PositiveColor)
                }
                AmountRow("Principal paid", Ledger.rdPrincipalPaid(rd, s.rdInstallments))
                Text("$paid of ${rd.tenureMonths} installments paid · ${rd.tenureMonths - paid} remaining · matures ${Dates.show(rd.maturityDate)}", style = MaterialTheme.typography.bodySmall)
                if (missed.isNotEmpty() && status == DepositStatus.ACTIVE) Text("${missed.size} missed installment(s)", color = NegativeColor, style = MaterialTheme.typography.bodySmall)
                AmountRow("Estimated interest", est.totalInterest, estimate = true)
                AmountRow("Estimated maturity", est.finalValue, estimate = true)
                rd.actualMaturityAmount?.let { AmountRow("Received from bank (confirmed)", it, color = PositiveColor, bold = true) }
                if (expanded == rd.id) {
                    HorizontalDivider()
                    if (status == DepositStatus.ACTIVE) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (inst.any { it.status == InstallmentStatus.DUE.name && it.dueDate <= today }) {
                            Button(onClick = { catchingUp = rd }) { Text("Settle past installments") }
                        }
                        OutlinedButton(onClick = { editing = rd }) { Text("Edit") }
                        OutlinedButton(onClick = { closing = rd }) { Text("Maturity / close") }
                    }
                    inst.forEach { i ->
                        val st = enumOr(i.status, InstallmentStatus.DUE)
                        val late = st == InstallmentStatus.DUE && i.dueDate < LocalDate.now().toString()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("#${i.installmentNo}", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.bodySmall)
                            Column(Modifier.weight(1f)) {
                                Text("${Dates.show(i.dueDate)} · ${Money.format(i.amount, false)}", style = MaterialTheme.typography.bodyMedium)
                                i.paidDate?.let { Text("Paid ${Dates.show(it)}", style = MaterialTheme.typography.bodySmall, color = PositiveColor) }
                            }
                            when {
                                st == InstallmentStatus.PAID -> StatusChip("Paid", PositiveColor)
                                st == InstallmentStatus.SKIPPED -> StatusChip("Skipped", MaterialTheme.colorScheme.outline)
                                status == DepositStatus.ACTIVE -> {
                                    if (late) StatusChip("Missed", NegativeColor)
                                    TextButton(onClick = { paying = rd to i }) { Text("Pay") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (adding || editing != null) RdDialog(editing, s, onDismiss = { adding = false; editing = null }) { rd, past ->
        val isNew = editing == null
        vm.run("RD saved") { saveRd(rd, isNew = isNew, past = past) }; adding = false; editing = null
    }
    catchingUp?.let { rd ->
        val due = s.rdInstallments.filter { it.rdId == rd.id && it.status == InstallmentStatus.DUE.name && it.dueDate <= today }
        var mode by remember(rd.id) { mutableStateOf(PastInstallments.ALREADY_PAID) }
        EditorDialog("Past installments · ${rd.name}", { catchingUp = null }, saveLabel = "Apply", onSave = {
            vm.run("Past installments updated") { settlePastRdInstallments(rd, mode) }; catchingUp = null
        }) {
            PastInstallmentsChooser(due.size, due.sumOf { it.amount }, mode, { mode = it }, s, rd.linkedAccountId)
        }
    }
    paying?.let { (rd, i) ->
        var date by remember(i.id) { mutableStateOf(LocalDate.now().toString()) }
        var account by remember(i.id) { mutableStateOf(rd.linkedAccountId) }
        EditorDialog("Installment #${i.installmentNo}", { paying = null }, saveLabel = "Mark paid", onSave = {
            vm.run("Installment recorded") { payRdInstallment(rd, i, date, account) }; paying = null
        }, extraAction = { TextButton(onClick = { vm.run("Skipped") { setInstallmentStatus(i, InstallmentStatus.SKIPPED) }; paying = null }) { Text("Skip") } }) {
            AmountRow("Amount", i.amount, bold = true)
            DateInput(date, { date = it }, "Paid on")
            Selector("Paid from", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = true, noneLabel = "Already paid — don't change any balance")
            NegativeBalanceWarning(s, account, i.amount)
            Text("If the bank SMS for this debit is in the SMS Inbox, confirm it there instead (as Investment → this RD) to avoid recording it twice.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    closing?.let { rd ->
        val principal = Ledger.rdPrincipalPaid(rd, s.rdInstallments)
        var received by remember(rd.id) { mutableStateOf(Money.toInput(Ledger.rdEstimate(rd).finalValue)) }
        var date by remember(rd.id) { mutableStateOf(LocalDate.now().toString()) }
        var account by remember(rd.id) { mutableStateOf(rd.linkedAccountId) }
        var premature by remember(rd.id) { mutableStateOf(LocalDate.now().toString() < rd.maturityDate) }
        var penalty by remember(rd.id) { mutableStateOf("1") }
        EditorDialog("Close ${rd.name}", { closing = null }, saveLabel = "Confirm", saveEnabled = received.paise() != null, onSave = {
            vm.run("RD closed") { closeRd(rd, received.paise()!!, date, account, premature, penalty.toDoubleOrNull().takeIf { premature }) }; closing = null
        }) {
            AmountRow("Principal paid", principal)
            SwitchLine("Premature closure", premature, { premature = it })
            if (premature) NumberInput(penalty, { penalty = it }, "Penalty (% rate reduction)", decimals = true, supporting = "For your records; enter the actual amount received below.")
            AmountInput(received, { received = it }, "Amount received (bank-confirmed)")
            received.paise()?.let { AmountRow("Interest (received − principal)", it - principal, color = PositiveColor) }
            DateInput(date, { date = it }, "Date")
            Selector("Credited to", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = true, noneLabel = "Already recorded via SMS")
        }
    }
}

@Composable
private fun RdDialog(existing: RecurringDepositEntity?, s: FinanceSnapshot, onDismiss: () -> Unit, onSave: (RecurringDepositEntity, PastInstallments) -> Unit) {
    var bank by remember { mutableStateOf(existing?.bankName ?: "") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var monthly by remember { mutableStateOf(existing?.monthlyInstallment.input()) }
    var rate by remember { mutableStateOf(existing?.interestRate?.toString() ?: "") }
    var tenure by remember { mutableStateOf(existing?.tenureMonths?.toString() ?: "12") }
    var start by remember { mutableStateOf(existing?.startDate ?: LocalDate.now().toString()) }
    var comp by remember { mutableStateOf(enumOr(existing?.compounding, Compounding.QUARTERLY)) }
    var account by remember { mutableStateOf(existing?.linkedAccountId) }
    var number by remember { mutableStateOf(existing?.accountNumber ?: "") }
    // New RDs started in the past most likely had those installments paid before the app was installed.
    var past by remember { mutableStateOf(if (existing == null) PastInstallments.ALREADY_PAID else PastInstallments.LEAVE_DUE) }
    val ok = name.isNotBlank() && monthly.paise() != null && rate.toDoubleOrNull() != null && (tenure.toIntOrNull() ?: 0) in 1..240
    val pastCount = remember(start, tenure, existing?.id, s.rdInstallments) {
        val t = tenure.toIntOrNull()?.coerceIn(0, 240) ?: 0
        val startDate = Dates.parse(start) ?: LocalDate.now()
        val settled = existing?.let { e -> s.rdInstallments.filter { it.rdId == e.id && it.status != InstallmentStatus.DUE.name }.map { it.installmentNo }.toSet() }.orEmpty()
        (1..t).count { n -> n !in settled && !startDate.plusMonths((n - 1).toLong()).isAfter(LocalDate.now()) }
    }
    EditorDialog(if (existing == null) "Add RD" else "Edit RD", onDismiss, saveEnabled = ok, onSave = {
        val t = tenure.toInt()
        onSave((existing ?: RecurringDepositEntity(bankName = bank, name = name, monthlyInstallment = 0, interestRate = 0.0, tenureMonths = t, startDate = start, maturityDate = start)).copy(
            bankName = bank.trim(), name = name.trim(), monthlyInstallment = monthly.paise()!!, interestRate = rate.toDouble(), tenureMonths = t, startDate = start,
            maturityDate = LocalDate.parse(start).plusMonths(t.toLong()).toString(), compounding = comp.name, linkedAccountId = account, accountNumber = number.trim(),
        ), if (pastCount > 0) past else PastInstallments.LEAVE_DUE)
    }) {
        TextInput(bank, { bank = it }, "Bank")
        TextInput(name, { name = it }, "RD name")
        AmountInput(monthly, { monthly = it }, "Monthly installment")
        NumberInput(rate, { rate = it }, "Interest rate (% p.a.)", decimals = true)
        NumberInput(tenure, { tenure = it.take(3) }, "Tenure (months)")
        DateInput(start, { start = it }, "Start date (first installment)")
        tenure.toIntOrNull()?.let { Text("Maturity: ${Dates.show(LocalDate.parse(start).plusMonths(it.toLong()))}", style = MaterialTheme.typography.bodySmall) }
        Selector("Compounding", comp, Compounding.entries.map { it to it.label }, { if (it != null) comp = it })
        Selector("Linked savings account", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = true)
        if (pastCount > 0) {
            HorizontalDivider()
            PastInstallmentsChooser(pastCount, pastCount * (monthly.paise() ?: 0), past, { past = it }, s, account)
            HorizontalDivider()
        }
        TextInput(number, { number = it.filter(Char::isLetterOrDigit) }, "RD account number (optional)", supporting = "Lets the SMS parser link debits/credits like \"RD 5008…\" to this RD.")
        if (existing != null) Text("Changing amount / tenure rebuilds unpaid installments only; paid history is kept.", style = MaterialTheme.typography.bodySmall, color = EstimateColor)
    }
}

/**
 * Asks what to do with installments that fell due before today. Deducting them all from the account can push its
 * balance below zero when they were really paid before the opening balance was entered, so that risk is shown.
 */
@Composable
private fun PastInstallmentsChooser(count: Int, total: Long, mode: PastInstallments, onMode: (PastInstallments) -> Unit, s: FinanceSnapshot, accountId: String?) {
    Text("$count installment${if (count == 1) "" else "s"} (${Money.format(total, false)}) were due before today", fontWeight = FontWeight.SemiBold)
    Text("Did you pay them before you started using Wizsy?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    PastInstallments.entries.forEach { option ->
        val enabled = option != PastInstallments.DEDUCT_FROM_ACCOUNT || accountId != null
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            RadioButton(selected = mode == option, onClick = { onMode(option) }, enabled = enabled)
            Column(Modifier.weight(1f).padding(top = 12.dp)) {
                Text(option.label, style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline)
                Text(if (enabled) option.detail else "Link a savings account first.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (mode == PastInstallments.DEDUCT_FROM_ACCOUNT) NegativeBalanceWarning(s, accountId, total)
}

// ============================================================================ Fixed deposits

@Composable
fun FdScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    var editing by remember { mutableStateOf<FixedDepositEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var interestFor by remember { mutableStateOf<FixedDepositEntity?>(null) }
    var closing by remember { mutableStateOf<FixedDepositEntity?>(null) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var showClosed by remember { mutableStateOf(false) }
    val active = s.fds.filter { it.status == DepositStatus.ACTIVE.name }
    val list = if (showClosed) s.fds else active

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            FinCard {
                SectionHeader("All FDs") { TextButton(onClick = { adding = true }) { Text("+ FD") } }
                AmountRow("Principal (active)", active.sumOf { it.principal }, bold = true)
                AmountRow("Estimated value today", active.sumOf { Ledger.fdAccruedEstimate(it) }, estimate = true)
                AmountRow("Estimated maturity value", active.sumOf { Ledger.fdEstimate(it).finalValue }, estimate = true)
                AmountRow("Interest received (bank-confirmed)", s.fds.sumOf { Ledger.fdInterestConfirmed(it, s.fdPayouts) }, color = PositiveColor)
                FilterChip(showClosed, { showClosed = !showClosed }, label = { Text("Show matured / renewed") })
            }
        }
        if (list.isEmpty()) item { EmptyState("Add a fixed deposit to track interest and maturity.", Icons.Filled.Lock) }
        items(list, key = { it.id }) { fd ->
            val est = Ledger.fdEstimate(fd)
            val payout = Ledger.payout(fd.payoutType)
            val status = enumOr(fd.status, DepositStatus.ACTIVE)
            val confirmed = Ledger.fdInterestConfirmed(fd, s.fdPayouts)
            FinCard(onClick = { expanded = if (expanded == fd.id) null else fd.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Lock)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(fd.name, fontWeight = FontWeight.SemiBold)
                        Text("${fd.bankName} · ${fd.interestRate}% · ${payout.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusChip(status.label, if (status == DepositStatus.ACTIVE) MaterialTheme.colorScheme.primary else PositiveColor)
                }
                AmountRow("Principal", fd.principal, bold = true)
                Text("${Dates.show(fd.startDate)} → ${Dates.show(fd.maturityDate)}", style = MaterialTheme.typography.bodySmall)
                AmountRow(if (payout == PayoutType.CUMULATIVE) "Estimated interest" else "Estimated total payouts", est.totalInterest, estimate = true)
                AmountRow("Estimated maturity amount", if (payout == PayoutType.CUMULATIVE) est.finalValue else fd.principal, estimate = true)
                if (confirmed > 0) AmountRow("Interest received (confirmed)", confirmed, color = PositiveColor)
                fd.actualMaturityAmount?.let { AmountRow("Received at closure (confirmed)", it, color = PositiveColor) }
                fd.previousFdId?.let { prev -> s.fds.firstOrNull { it.id == prev }?.let { Text("Renewed from ${it.name} (${Dates.show(it.startDate)})", style = MaterialTheme.typography.bodySmall) } }
                if (expanded == fd.id) {
                    HorizontalDivider()
                    if (payout != PayoutType.CUMULATIVE) {
                        Text("Payout schedule (estimated)", fontWeight = FontWeight.SemiBold)
                        InterestCalc.fdPayouts(fd.principal, fd.interestRate, LocalDate.parse(fd.startDate), LocalDate.parse(fd.maturityDate), payout.perYear).take(24).forEach { p ->
                            val got = s.fdPayouts.firstOrNull { it.fdId == fd.id && it.kind == FdPayoutKind.INTEREST.name && Dates.parse(it.date)?.let { d -> d in DateRange(p.date.minusDays(7), p.date.plusDays(7)) } == true }
                            Row { Text(Dates.show(p.date), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Text(Money.format(p.amount), style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.width(8.dp)); if (got != null) StatusChip("Received ${Money.format(got.amount, false)}", PositiveColor) }
                        }
                    }
                    val payouts = s.fdPayouts.filter { it.fdId == fd.id }
                    if (payouts.isNotEmpty()) Text("Bank-confirmed credits", fontWeight = FontWeight.SemiBold)
                    payouts.forEach { AmountRow("${Dates.show(it.date)} · ${it.kind.lowercase()}", it.amount) }
                    if (status == DepositStatus.ACTIVE) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { interestFor = fd }) { Text("Record interest") }
                        OutlinedButton(onClick = { closing = fd }) { Text("Maturity / renew / close") }
                        OutlinedButton(onClick = { editing = fd }) { Text("Edit") }
                    }
                }
            }
        }
    }

    if (adding || editing != null) FdDialog(editing, s, onDismiss = { adding = false; editing = null }) { fd, from ->
        vm.run("FD saved") { saveFd(fd, isNew = editing == null, fromAccountId = from) }; adding = false; editing = null
    }
    interestFor?.let { fd ->
        var amount by remember(fd.id) { mutableStateOf("") }
        var date by remember(fd.id) { mutableStateOf(LocalDate.now().toString()) }
        var account by remember(fd.id) { mutableStateOf(fd.linkedAccountId) }
        EditorDialog("Interest from ${fd.name}", { interestFor = null }, saveEnabled = amount.paise() != null, onSave = {
            vm.run("Interest recorded") { recordFdInterest(fd, amount.paise()!!, date, account) }; interestFor = null
        }) {
            AmountInput(amount, { amount = it }, "Interest credited (as per bank)")
            DateInput(date, { date = it }, "Date")
            Selector("Credited to", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = true, noneLabel = "Reinvested")
        }
    }
    closing?.let { fd -> FdCloseDialog(fd, s, onDismiss = { closing = null }) { received, date, account, premature, penalty, renew, rate, maturity ->
        vm.run(if (renew > 0) "FD renewed — new cycle created" else "FD closed") { closeFd(fd, received, date, account, premature, penalty, renew, rate, maturity) }
        closing = null
    } }
}

@Composable
private fun FdDialog(existing: FixedDepositEntity?, s: FinanceSnapshot, onDismiss: () -> Unit, onSave: (FixedDepositEntity, String?) -> Unit) {
    var bank by remember { mutableStateOf(existing?.bankName ?: "") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var principal by remember { mutableStateOf(existing?.principal.input()) }
    var rate by remember { mutableStateOf(existing?.interestRate?.toString() ?: "") }
    var start by remember { mutableStateOf(existing?.startDate ?: LocalDate.now().toString()) }
    var maturity by remember { mutableStateOf(existing?.maturityDate ?: LocalDate.now().plusYears(1).toString()) }
    var comp by remember { mutableStateOf(enumOr(existing?.compounding, Compounding.QUARTERLY)) }
    var payout by remember { mutableStateOf(enumOr(existing?.payoutType, PayoutType.CUMULATIVE)) }
    var account by remember { mutableStateOf(existing?.linkedAccountId) }
    var number by remember { mutableStateOf(existing?.accountNumber ?: "") }
    var instruction by remember { mutableStateOf(enumOr(existing?.maturityInstruction, MaturityInstruction.MANUAL)) }
    var deduct by remember { mutableStateOf(false) }
    val ok = name.isNotBlank() && principal.paise() != null && rate.toDoubleOrNull() != null && maturity > start
    EditorDialog(if (existing == null) "Add FD" else "Edit FD", onDismiss, saveEnabled = ok, onSave = {
        onSave((existing ?: FixedDepositEntity(bankName = bank, name = name, principal = 0, interestRate = 0.0, startDate = start, maturityDate = maturity)).copy(
            bankName = bank.trim(), name = name.trim(), principal = principal.paise()!!, interestRate = rate.toDouble(), startDate = start, maturityDate = maturity,
            compounding = comp.name, payoutType = payout.name, linkedAccountId = account, accountNumber = number.trim(), maturityInstruction = instruction.name,
        ), account.takeIf { deduct && existing == null })
    }) {
        TextInput(bank, { bank = it }, "Bank")
        TextInput(name, { name = it }, "FD name")
        AmountInput(principal, { principal = it }, "Principal")
        NumberInput(rate, { rate = it }, "Interest rate (% p.a.)", decimals = true)
        DateInput(start, { start = it }, "Start date")
        DateInput(maturity, { maturity = it }, "Maturity date")
        Selector("Payout", payout, PayoutType.entries.map { it to it.label }, { if (it != null) payout = it })
        if (payout == PayoutType.CUMULATIVE) Selector("Compounding", comp, Compounding.entries.map { it to it.label }, { if (it != null) comp = it })
        Selector("Linked savings account", account, s.accounts.map { it.id to it.name }, { account = it }, allowNone = true)
        if (existing == null && account != null) {
            SwitchLine("Deduct principal from this account", deduct, { deduct = it },
                "Records an investment (not an expense). Leave off if you opened this FD before using Wizsy, or if the debit will come via SMS.")
            if (deduct) NegativeBalanceWarning(s, account, principal.paise() ?: 0)
        }
        Selector("At maturity", instruction, MaturityInstruction.entries.map { it to it.label }, { if (it != null) instruction = it })
        TextInput(number, { number = it.filter(Char::isLetterOrDigit) }, "FD account number (optional)")
    }
}

@Composable
private fun FdCloseDialog(
    fd: FixedDepositEntity, s: FinanceSnapshot, onDismiss: () -> Unit,
    onConfirm: (received: Long, date: String, account: String?, premature: Boolean, penalty: Double?, renew: Long, rate: Double, maturity: String?) -> Unit,
) {
    val est = Ledger.fdEstimate(fd)
    val payout = Ledger.payout(fd.payoutType)
    val prematureDefault = LocalDate.now().toString() < fd.maturityDate
    var premature by remember { mutableStateOf(prematureDefault) }
    var received by remember { mutableStateOf(Money.toInput(if (prematureDefault) Ledger.fdAccruedEstimate(fd) else if (payout == PayoutType.CUMULATIVE) est.finalValue else fd.principal)) }
    var date by remember { mutableStateOf(if (prematureDefault) LocalDate.now().toString() else fd.maturityDate) }
    var account by remember { mutableStateOf(fd.linkedAccountId) }
    var penalty by remember { mutableStateOf("1") }
    var action by remember { mutableStateOf(if (prematureDefault) MaturityInstruction.PAYOUT else enumOr(fd.maturityInstruction, MaturityInstruction.PAYOUT).let { if (it == MaturityInstruction.MANUAL) MaturityInstruction.PAYOUT else it }) }
    var manualRenew by remember { mutableStateOf(false) }
    var renewAmount by remember { mutableStateOf("") }
    var newRate by remember { mutableStateOf(fd.interestRate.toString()) }
    val tenureMonths = java.time.temporal.ChronoUnit.MONTHS.between(LocalDate.parse(fd.startDate), LocalDate.parse(fd.maturityDate))
    var newMaturity by remember { mutableStateOf(LocalDate.parse(date).plusMonths(tenureMonths).toString()) }
    val r = received.paise()
    val renew = when {
        manualRenew -> renewAmount.paise() ?: 0
        action == MaturityInstruction.RENEW_PRINCIPAL -> minOf(fd.principal, r ?: 0)
        action == MaturityInstruction.RENEW_PRINCIPAL_INTEREST -> r ?: 0
        else -> 0
    }
    val toAccount = (r ?: 0) - renew
    EditorDialog("Close / renew ${fd.name}", onDismiss, saveLabel = "Confirm",
        saveEnabled = r != null && renew <= r && (toAccount <= 0 || account != null) && (renew == 0L || (newRate.toDoubleOrNull() != null && newMaturity > date)),
        onSave = { onConfirm(r!!, date, account, premature, penalty.toDoubleOrNull().takeIf { premature }, renew, newRate.toDoubleOrNull() ?: fd.interestRate, newMaturity.takeIf { renew > 0 }) }) {
        AmountRow("Principal", fd.principal)
        AmountRow("Estimated amount at maturity", if (payout == PayoutType.CUMULATIVE) est.finalValue else fd.principal, estimate = true)
        SwitchLine("Premature closure", premature, { premature = it; if (it) action = MaturityInstruction.PAYOUT })
        if (premature) NumberInput(penalty, { penalty = it }, "Penalty (% rate reduction)", decimals = true)
        AmountInput(received, { received = it }, "Total amount paid by bank (confirmed)")
        r?.let { AmountRow("Interest (bank-confirmed)", (it - fd.principal).coerceAtLeast(0), color = PositiveColor) }
        DateInput(date, { date = it }, "Date")
        if (!premature) {
            Selector("What happened", action, listOf(MaturityInstruction.PAYOUT, MaturityInstruction.RENEW_PRINCIPAL, MaturityInstruction.RENEW_PRINCIPAL_INTEREST).map { it to it.label },
                { if (it != null) { action = it; manualRenew = false } })
            SwitchLine("Renew a different amount (manual)", manualRenew, { manualRenew = it })
            if (manualRenew) AmountInput(renewAmount, { renewAmount = it }, "Amount renewed into new FD")
        }
        if (toAccount > 0) {
            AmountRow("Credited to account", toAccount)
            Selector("Account", account, s.accounts.map { it.id to it.name }, { account = it })
        }
        if (renew > 0) {
            AmountRow("New FD principal", renew, bold = true)
            NumberInput(newRate, { newRate = it }, "New interest rate (%)", decimals = true)
            DateInput(newMaturity, { newMaturity = it }, "New maturity date")
            Text("A new FD cycle is created only when you confirm.", style = MaterialTheme.typography.bodySmall, color = EstimateColor)
        }
    }
}
