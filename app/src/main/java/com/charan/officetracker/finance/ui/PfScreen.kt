@file:OptIn(ExperimentalLayoutApi::class)

package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.*
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun PfScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    val settings by vm.settings.collectAsState()
    var editing by remember { mutableStateOf<PfAccountEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var entryFor by remember { mutableStateOf<Pair<PfAccountEntity, PfEntryEntity?>?>(null) }
    var reconcile by remember { mutableStateOf<PfAccountEntity?>(null) }
    var changeEmployer by remember { mutableStateOf<PfAccountEntity?>(null) }
    var expanded by remember { mutableStateOf<String?>(null) }

    val totals = s.pfAccounts.map { it to Ledger.pfTotals(it, s.pfEntries) }
    val current = s.pfAccounts.firstOrNull { it.status == PfStatus.ACTIVE.name }
    val split = current?.let { InterestCalc.pfSplit(it.basicDa, it.employeeRate, it.employerRate, it.epsWageCeiling) }
    val years = (settings.retirementAge - settings.currentAge).coerceAtLeast(0)
    val projection = current?.let {
        InterestCalc.pfRetirement(totals.sumOf { t -> t.second.epfBalance }, it.basicDa, it.employeeRate, it.employerRate, it.epsWageCeiling,
            it.annualInterestRate, years, 5.0)
    }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            FinCard {
                SectionHeader("Provident fund") { TextButton(onClick = { adding = true }) { Text("+ PF account") } }
                AmountRow("Current EPF balance", totals.sumOf { it.second.epfBalance }, bold = true)
                AmountRow("Employee contributions", totals.sumOf { it.second.employee })
                AmountRow("Employer contributions (EPF)", totals.sumOf { it.second.employer })
                AmountRow("Interest earned", totals.sumOf { it.second.interest }, color = PositiveColor)
                AmountRow("EPS (pension — not withdrawable EPF)", totals.sumOf { it.second.eps }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                split?.let { AmountRow("Monthly EPF contribution", it.employee + it.employerEpf, estimate = true) }
                projection?.let {
                    AmountRow("Estimated balance at ${settings.retirementAge}", it.finalValue, estimate = true, bold = true)
                    Text("Assumes 5% yearly salary growth and today's rate; change ages in Money Settings, other assumptions in Calculators.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val unconfirmed = totals.sumOf { it.second.expectedUnconfirmed }
                if (unconfirmed > 0) Text("${Money.format(unconfirmed)} of expected contributions not yet confirmed from the passbook (not included above).",
                    style = MaterialTheme.typography.bodySmall, color = EstimateColor)
            }
        }
        if (s.pfAccounts.isEmpty()) item { EmptyState("Add your EPF account (UAN optional) to track contributions.", Icons.Filled.Work) }
        items(s.pfAccounts, key = { it.id }) { pf ->
            val t = Ledger.pfTotals(pf, s.pfEntries)
            val sp = InterestCalc.pfSplit(pf.basicDa, pf.employeeRate, pf.employerRate, pf.epsWageCeiling)
            val status = enumOr(pf.status, PfStatus.ACTIVE)
            FinCard(onClick = { expanded = if (expanded == pf.id) null else pf.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Work)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pf.employer, fontWeight = FontWeight.SemiBold)
                        Text(listOfNotNull(pf.uan.takeIf { it.isNotBlank() }?.let { "UAN $it" }, pf.memberId.takeIf { it.isNotBlank() }, "since ${Dates.show(pf.joiningDate)}").joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusChip(status.label, if (status == PfStatus.ACTIVE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                }
                AmountRow("EPF balance", t.epfBalance, bold = true)
                AmountRow("EPS", t.eps)
                if (status == PfStatus.ACTIVE) {
                    Text("Basic + DA ${Money.format(pf.basicDa, false)} → employee ${Money.format(sp.employee, false)}, employer EPF ${Money.format(sp.employerEpf, false)}, EPS ${Money.format(sp.eps, false)} /month",
                        style = MaterialTheme.typography.bodySmall)
                    AmountRow("Estimated interest this year", Ledger.pfEstimatedAnnualInterest(pf, t), estimate = true)
                }
                s.reconciliations.filter { it.targetId == pf.id }.maxByOrNull { it.createdAt }?.let {
                    Text("Passbook ${Money.format(it.reported)} on ${Dates.show(it.date)} (difference ${Money.format(it.reported - it.calculated, sign = true)})",
                        style = MaterialTheme.typography.bodySmall, color = if (it.reported == it.calculated || it.adjustmentTxnId != null) PositiveColor else EstimateColor)
                }
                if (expanded == pf.id) {
                    HorizontalDivider()
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (status == PfStatus.ACTIVE) {
                            OutlinedButton(onClick = { vm.run("Expected contribution added") { generateExpectedPf(pf, YearMonth.now()) ?: error("Already added for this month, or Basic + DA is 0") } }) { Text("Add this month (expected)") }
                            OutlinedButton(onClick = { changeEmployer = pf }) { Text("Change employer") }
                        }
                        OutlinedButton(onClick = { entryFor = pf to null }) { Text("Add entry") }
                        OutlinedButton(onClick = { reconcile = pf }) { Text("Reconcile with passbook") }
                        OutlinedButton(onClick = { editing = pf }) { Text("Edit / salary increment") }
                    }
                    val entries = s.pfEntries.filter { it.pfId == pf.id }.take(24)
                    if (entries.any { it.isExpected }) TextButton(onClick = {
                        vm.run("Confirmed") { entries.filter { it.isExpected }.forEach { savePfEntry(it.copy(isExpected = false)) } }
                    }) { Text("Confirm all expected entries") }
                    entries.forEach { e ->
                        Surface(onClick = { entryFor = pf to e }, color = androidx.compose.ui.graphics.Color.Transparent) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${e.month} · ${enumOr(e.kind, PfEntryKind.CONTRIBUTION).label}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Emp ${Money.format(e.employee, false)} · Empr ${Money.format(e.employer, false)} · EPS ${Money.format(e.eps, false)}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (e.isExpected) StatusChip("Expected", EstimateColor) else StatusChip("Confirmed", PositiveColor)
                            }
                        }
                    }
                }
            }
        }
    }

    if (adding || editing != null) PfDialog(editing, onDismiss = { adding = false; editing = null }) { vm.run("Saved") { savePf(it, isNew = editing == null) }; adding = false; editing = null }
    entryFor?.let { (pf, e) -> PfEntryDialog(pf, e, onDismiss = { entryFor = null }, onDelete = { vm.run("Deleted") { deletePfEntry(it) }; entryFor = null }) { vm.run("Saved") { savePfEntry(it) }; entryFor = null } }
    reconcile?.let { pf ->
        ReconcileDialog("${pf.employer} EPF", Ledger.pfTotals(pf, s.pfEntries).epfBalance, onDismiss = { reconcile = null }) { reported, date, adjust ->
            vm.run("Reconciled") { reconcilePf(pf, reported, date, adjust) }; reconcile = null
        }
    }
    changeEmployer?.let { old ->
        var transfer by remember { mutableStateOf(true) }
        PfDialog(null, title = "New employer", onDismiss = { changeEmployer = null }, extra = {
            SwitchLine("Transfer EPF balance from ${old.employer}", transfer, { transfer = it }, "EPS service history stays with the old record.")
        }) { new -> vm.run("Employer changed") { changeEmployer(old, new, transfer) }; changeEmployer = null }
    }
}

@Composable
private fun PfDialog(existing: PfAccountEntity?, title: String? = null, onDismiss: () -> Unit, extra: @Composable () -> Unit = {}, onSave: (PfAccountEntity) -> Unit) {
    var employer by remember { mutableStateOf(existing?.employer ?: "") }
    var uan by remember { mutableStateOf(existing?.uan ?: "") }
    var member by remember { mutableStateOf(existing?.memberId ?: "") }
    var joining by remember { mutableStateOf(existing?.joiningDate ?: LocalDate.now().toString()) }
    var oe by remember { mutableStateOf(existing?.openingEmployee.input()) }
    var oer by remember { mutableStateOf(existing?.openingEmployer.input()) }
    var oeps by remember { mutableStateOf(existing?.openingEps.input()) }
    var basic by remember { mutableStateOf(existing?.basicDa.input()) }
    var empRate by remember { mutableStateOf((existing?.employeeRate ?: 12.0).toString()) }
    var emprRate by remember { mutableStateOf((existing?.employerRate ?: 12.0).toString()) }
    var ceiling by remember { mutableStateOf((existing?.epsWageCeiling ?: 1_500_000).input()) }
    var rate by remember { mutableStateOf((existing?.annualInterestRate ?: 8.25).toString()) }
    var status by remember { mutableStateOf(enumOr(existing?.status, PfStatus.ACTIVE)) }
    EditorDialog(title ?: if (existing == null) "Add PF account" else "Edit PF", onDismiss, saveEnabled = employer.isNotBlank() && rate.toDoubleOrNull() != null, onSave = {
        onSave((existing ?: PfAccountEntity(employer = employer, joiningDate = joining)).copy(
            employer = employer.trim(), uan = uan.trim(), memberId = member.trim(), joiningDate = joining,
            openingEmployee = oe.paise() ?: 0, openingEmployer = oer.paise() ?: 0, openingEps = oeps.paise() ?: 0, basicDa = basic.paise() ?: 0,
            employeeRate = empRate.toDoubleOrNull() ?: 12.0, employerRate = emprRate.toDoubleOrNull() ?: 12.0, epsWageCeiling = ceiling.paise() ?: 1_500_000,
            annualInterestRate = rate.toDouble(), status = status.name,
        ))
    }) {
        TextInput(employer, { employer = it }, "Employer")
        TextInput(uan, { uan = it.filter(Char::isDigit).take(12) }, "UAN (optional)")
        TextInput(member, { member = it }, "Member ID (optional)")
        DateInput(joining, { joining = it }, "Joining date")
        Text("Balances brought forward (from your passbook)", style = MaterialTheme.typography.labelLarge)
        AmountInput(oe, { oe = it }, "Employee share")
        AmountInput(oer, { oer = it }, "Employer share (EPF)")
        AmountInput(oeps, { oeps = it }, "EPS (pension)")
        AmountInput(basic, { basic = it }, "Monthly basic + DA", supporting = "Update this after a salary increment; past entries are unchanged.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberInput(empRate, { empRate = it }, "Employee %", Modifier.weight(1f), decimals = true)
            NumberInput(emprRate, { emprRate = it }, "Employer %", Modifier.weight(1f), decimals = true)
        }
        AmountInput(ceiling, { ceiling = it }, "EPS wage ceiling")
        NumberInput(rate, { rate = it }, "EPF interest rate (% p.a.)", decimals = true)
        if (existing != null) Selector("Status", status, PfStatus.entries.map { it to it.label }, { if (it != null) status = it })
        extra()
    }
}

@Composable
private fun PfEntryDialog(pf: PfAccountEntity, existing: PfEntryEntity?, onDismiss: () -> Unit, onDelete: (PfEntryEntity) -> Unit, onSave: (PfEntryEntity) -> Unit) {
    val sp = InterestCalc.pfSplit(pf.basicDa, pf.employeeRate, pf.employerRate, pf.epsWageCeiling)
    var month by remember { mutableStateOf(existing?.month ?: YearMonth.now().toString()) }
    var kind by remember { mutableStateOf(enumOr(existing?.kind, PfEntryKind.CONTRIBUTION)) }
    var emp by remember { mutableStateOf((existing?.employee ?: sp.employee).input()) }
    var empr by remember { mutableStateOf((existing?.employer ?: sp.employerEpf).input()) }
    var eps by remember { mutableStateOf((existing?.eps ?: sp.eps).input()) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    val validMonth = runCatching { YearMonth.parse(month) }.isSuccess
    EditorDialog(if (existing == null) "PF entry" else if (existing.isExpected) "Confirm / correct entry" else "Edit entry", onDismiss,
        saveLabel = if (existing?.isExpected == true) "Confirm" else "Save", saveEnabled = validMonth,
        onSave = {
            onSave((existing ?: PfEntryEntity(pfId = pf.id, month = month)).copy(month = month, kind = kind.name, employee = emp.paise() ?: 0,
                employer = empr.paise() ?: 0, eps = eps.paise() ?: 0, isExpected = false, notes = notes.ifBlank { null }))
        },
        extraAction = existing?.let { { TextButton(onClick = { onDelete(it) }) { Text("Delete", color = NegativeColor) } } }) {
        TextInput(month, { month = it.take(7) }, "Month (YYYY-MM)", supporting = if (validMonth) null else "e.g. 2026-11")
        Selector("Kind", kind, PfEntryKind.entries.map { it to it.label }, { if (it != null) kind = it })
        val labels = when (kind) {
            PfEntryKind.INTEREST -> Triple("Interest on employee share", "Interest on employer share", "EPS (usually 0)")
            PfEntryKind.WITHDRAWAL -> Triple("Withdrawn — employee share", "Withdrawn — employer share", "EPS withdrawn")
            else -> Triple("Employee contribution", "Employer EPF contribution", "EPS contribution")
        }
        AmountInput(emp, { emp = it }, labels.first)
        AmountInput(empr, { empr = it }, labels.second)
        AmountInput(eps, { eps = it }, labels.third)
        TextInput(notes, { notes = it }, "Notes (optional)")
    }
}
