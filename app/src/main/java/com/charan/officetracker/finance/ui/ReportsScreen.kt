package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun ReportsScreen(s: FinanceSnapshot) {
    var tab by remember { mutableIntStateOf(0) }
    var period by remember { mutableStateOf(Period.MONTH) }
    val range = DateRange.of(period)
    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TabRow(tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text("Spending") })
                Tab(tab == 1, { tab = 1 }, text = { Text("Savings") })
                Tab(tab == 2, { tab = 2 }, text = { Text("Financial") })
            }
        }
        when (tab) {
            0 -> {
                item { ChipRow(Period.entries.filter { it != Period.CUSTOM }.map { it to it.label }, period) { period = it } }
                item { SpendingReports(s, range) }
            }
            1 -> item { SavingsReport(s) }
            else -> item { FinancialReport(s) }
        }
    }
}

/** Net expenses per key: expenses minus refunds/reversals linked by the same key. */
private fun expenses(s: FinanceSnapshot, range: DateRange) = s.transactions.filter { it.date in range && (Ledger.isExpense(it) || Ledger.isRefund(it)) }
private fun signed(t: TransactionEntity) = if (Ledger.isRefund(t)) -t.amount else t.amount

@Composable
private fun Breakdown(title: String, rows: List<Pair<String, Long>>, limit: Int = 10) {
    FinCard {
        SectionHeader(title)
        val total = rows.sumOf { it.second }.coerceAtLeast(1)
        if (rows.isEmpty()) Text("No data for this period.", style = MaterialTheme.typography.bodySmall)
        rows.sortedByDescending { it.second }.take(limit).forEach { (label, amount) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                Text("${Money.format(amount, false)}  ${"%.0f".format(amount * 100.0 / total)}%", style = MaterialTheme.typography.bodySmall)
            }
            ShareBar(amount.toFloat() / total)
        }
    }
}

@Composable
private fun SpendingReports(s: FinanceSnapshot, range: DateRange) {
    val tx = expenses(s, range)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FinCard {
            AmountRow("Total spent (after refunds)", tx.sumOf(::signed), bold = true, color = NegativeColor)
            val days = (java.time.temporal.ChronoUnit.DAYS.between(range.start, minOf(range.end, LocalDate.now())) + 1).coerceAtLeast(1)
            AmountRow("Average per day", tx.sumOf(::signed) / days)
        }
        Breakdown("By category", tx.groupBy { s.categoryById[it.categoryId]?.name ?: "Unassigned" }.map { (k, v) -> k to v.sumOf(::signed) }.filter { it.second > 0 })
        Breakdown("By merchant", tx.groupBy { it.merchant?.trim()?.ifBlank { null } ?: "Unknown" }.map { (k, v) -> k to v.sumOf(::signed) }.filter { it.second > 0 })
        Breakdown("By account / card", tx.groupBy { it.cardId?.let { c -> s.cardById[c]?.name } ?: it.accountId?.let { a -> s.accountById[a]?.name } ?: "Other" }
            .map { (k, v) -> k to v.sumOf(::signed) }.filter { it.second > 0 })
        Breakdown("Daily", tx.groupBy { it.date }.toSortedMap().map { (k, v) -> Dates.show(k) to v.sumOf(::signed) }, limit = 31)
        val months = (11 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
        FinCard {
            SectionHeader("Monthly (last 12 months)")
            val values = months.map { m -> m to expenses(s, DateRange.month(m)).sumOf(::signed) }
            val max = values.maxOf { it.second }.coerceAtLeast(1)
            values.forEach { (m, v) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(m.toString(), Modifier.width(64.dp), style = MaterialTheme.typography.labelSmall)
                    ShareBar(v.toFloat() / max, NegativeColor, Modifier.weight(1f))
                    Text(Money.compact(v), Modifier.width(72.dp).padding(start = 8.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        FinCard {
            SectionHeader("Yearly")
            val years = s.transactions.map { it.date.take(4) }.distinct().sortedDescending()
            years.forEach { y ->
                val r = DateRange(LocalDate.of(y.toInt(), 1, 1), LocalDate.of(y.toInt(), 12, 31))
                AmountRow(y, expenses(s, r).sumOf(::signed))
            }
            if (years.isEmpty()) Text("No data yet.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SavingsReport(s: FinanceSnapshot) {
    val months = (0..11).map { YearMonth.now().minusMonths(it.toLong()) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        months.forEach { m ->
            val f = Ledger.flow(s, DateRange.month(m))
            if (f.income == 0L && f.grossExpense == 0L && f.rdContributions == 0L && f.fdInvestments == 0L && f.pfContributions == 0L) return@forEach
            FinCard {
                Text(m.month.name.lowercase().replaceFirstChar { it.uppercase() } + " ${m.year}", fontWeight = FontWeight.SemiBold)
                AmountRow("Income", f.income, color = PositiveColor)
                AmountRow("Expenses", f.netExpense, color = NegativeColor)
                AmountRow("Savings", f.savings, bold = true, suffix = if (f.income > 0) "  (${"%.0f".format(f.savingsPct)}%)" else null)
                if (f.rdContributions > 0) AmountRow("RD contributions", f.rdContributions)
                if (f.fdInvestments > 0) AmountRow("FD investments", f.fdInvestments)
                if (f.pfContributions > 0) AmountRow("PF contributions", f.pfContributions)
            }
        }
        Text("Investments (RD, FD, PF) are shown separately and are not counted as expenses.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FinancialReport(s: FinanceSnapshot) {
    val nw = Ledger.netWorth(s)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FinCard {
            SectionHeader("Credit cards")
            s.cards.filter { it.status == RecordStatus.ACTIVE.name }.forEach { c ->
                val out = Ledger.cardOutstanding(c, s.transactions)
                val util = if (c.creditLimit > 0) out * 100.0 / c.creditLimit else 0.0
                AmountRow("${c.name} (${"%.0f".format(util)}%)", out)
                ShareBar((util / 100).toFloat())
            }
            AmountRow("Total outstanding", nw.cardOutstanding, bold = true)
        }
        FinCard {
            SectionHeader("Deposit interest")
            val rdEst = s.rds.sumOf { Ledger.rdEstimate(it).totalInterest }
            val rdActual = s.transactions.filter { it.rdId != null && it.type == TxnType.INTEREST_CREDIT.name }.sumOf { it.amount }
            AmountRow("RD interest (estimated, full tenure)", rdEst, estimate = true)
            AmountRow("RD interest (bank-confirmed)", rdActual, color = PositiveColor)
            val fdEst = s.fds.sumOf { Ledger.fdEstimate(it).totalInterest }
            val fdActual = s.transactions.filter { it.fdId != null && it.type == TxnType.INTEREST_CREDIT.name }.sumOf { it.amount }
            AmountRow("FD interest (estimated, full tenure)", fdEst, estimate = true)
            AmountRow("FD interest (bank-confirmed)", fdActual, color = PositiveColor)
        }
        FinCard {
            SectionHeader("PF growth by year")
            val byYear = s.pfEntries.filter { !it.isExpected }.groupBy { it.month.take(4) }.toSortedMap()
            byYear.forEach { (y, list) ->
                val c = list.filter { it.kind == PfEntryKind.CONTRIBUTION.name }.sumOf { it.employee + it.employer }
                val i = list.filter { it.kind == PfEntryKind.INTEREST.name }.sumOf { it.employee + it.employer }
                AmountRow("$y · contributions", c)
                if (i > 0) AmountRow("$y · interest", i, color = PositiveColor)
            }
            AmountRow("Current EPF balance", nw.epf, bold = true)
        }
        FinCard {
            SectionHeader("Assets & liabilities")
            AmountRow("Total assets", nw.assets, color = PositiveColor)
            AmountRow("Total liabilities", nw.liabilities, color = NegativeColor)
            AmountRow("Net worth", nw.netWorth, bold = true)
        }
        FinCard {
            SectionHeader("Net worth history")
            if (s.snapshots.isEmpty()) Text("A point is recorded every month automatically.", style = MaterialTheme.typography.bodySmall)
            s.snapshots.sortedByDescending { it.yearMonth }.take(24).forEach { AmountRow(it.yearMonth, it.assets - it.liabilities) }
        }
    }
}
