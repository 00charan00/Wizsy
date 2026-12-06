package com.charan.officetracker.finance.domain

import com.charan.officetracker.finance.model.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** Everything the finance screens read, loaded once and recomputed when any table changes. */
data class FinanceSnapshot(
    val accounts: List<AccountEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val rules: List<CategoryRuleEntity> = emptyList(),
    val sms: List<SmsEntity> = emptyList(),
    val cards: List<CreditCardEntity> = emptyList(),
    val statements: List<CardStatementEntity> = emptyList(),
    val scheduled: List<ScheduledPaymentEntity> = emptyList(),
    val occurrences: List<ScheduledOccurrenceEntity> = emptyList(),
    val rds: List<RecurringDepositEntity> = emptyList(),
    val rdInstallments: List<RdInstallmentEntity> = emptyList(),
    val fds: List<FixedDepositEntity> = emptyList(),
    val fdPayouts: List<FdPayoutEntity> = emptyList(),
    val pfAccounts: List<PfAccountEntity> = emptyList(),
    val pfEntries: List<PfEntryEntity> = emptyList(),
    val manualItems: List<ManualItemEntity> = emptyList(),
    val snapshots: List<NetWorthSnapshotEntity> = emptyList(),
    val reconciliations: List<ReconciliationEntity> = emptyList(),
    val savedCalculations: List<SavedCalculationEntity> = emptyList(),
    val audit: List<AuditEntity> = emptyList(),
) {
    val categoryById by lazy { categories.associateBy { it.id } }
    val accountById by lazy { accounts.associateBy { it.id } }
    val cardById by lazy { cards.associateBy { it.id } }
    val pendingSms by lazy { sms.filter { it.status == SmsStatus.PENDING.name } }
}

enum class Period(val label: String) { TODAY("Today"), WEEK("This week"), MONTH("This month"), LAST_MONTH("Last month"), YEAR("This year"), CUSTOM("Custom") }

data class DateRange(val start: LocalDate, val end: LocalDate) {
    operator fun contains(date: String): Boolean = date >= start.toString() && date <= end.toString()
    operator fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    companion object {
        fun of(period: Period, today: LocalDate = LocalDate.now(), custom: DateRange? = null): DateRange = when (period) {
            Period.TODAY -> DateRange(today, today)
            Period.WEEK -> DateRange(today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)), today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)))
            Period.MONTH -> YearMonth.from(today).let { DateRange(it.atDay(1), it.atEndOfMonth()) }
            Period.LAST_MONTH -> YearMonth.from(today).minusMonths(1).let { DateRange(it.atDay(1), it.atEndOfMonth()) }
            Period.YEAR -> DateRange(today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear()))
            Period.CUSTOM -> custom ?: of(Period.MONTH, today)
        }
        fun month(ym: YearMonth) = DateRange(ym.atDay(1), ym.atEndOfMonth())
    }
}

data class FlowSummary(
    val income: Long,
    val grossExpense: Long,
    val refunds: Long,
    val rdContributions: Long,
    val fdInvestments: Long,
    val pfContributions: Long,
    val interestEarned: Long,
) {
    val netExpense: Long get() = grossExpense - refunds
    val savings: Long get() = income - netExpense
    val savingsPct: Double get() = if (income == 0L) 0.0 else savings * 100.0 / income
}

data class NetWorth(
    val bank: Long, val cash: Long, val rd: Long, val fd: Long, val epf: Long, val eps: Long, val otherAssets: Long,
    val cardOutstanding: Long, val loans: Long, val borrowings: Long, val otherLiabilities: Long,
) {
    val available: Long get() = bank + cash
    /** EPS is pension (not withdrawable) and is shown separately, not added to assets. */
    val assets: Long get() = bank + cash + rd + fd + epf + otherAssets
    val liabilities: Long get() = cardOutstanding + loans + borrowings + otherLiabilities
    val netWorth: Long get() = assets - liabilities
}

enum class EventKind(val label: String) {
    SALARY("Salary / income"), PAYMENT("Scheduled payment"), CARD_STATEMENT("Card statement"), CARD_DUE("Card due"),
    RD_INSTALLMENT("RD installment"), FD_PAYOUT("FD interest payout"), FD_MATURITY("FD maturity"), PF_CONTRIBUTION("PF contribution"),
}

enum class EventStatus(val label: String) { EXPECTED("Expected"), PENDING("Pending"), COMPLETED("Completed"), OVERDUE("Overdue") }

data class FinEvent(val date: LocalDate, val title: String, val amount: Long?, val kind: EventKind, val status: EventStatus, val refId: String)

/**
 * Pure accounting rules. Keeping them in one place guarantees the dashboard, reports, net worth and
 * notifications agree, and that transfers / investments / card payments are never double counted:
 *
 * - Account balance = opening balance + IN − OUT for transactions on or after the opening date, plus incoming internal transfers.
 * - Card outstanding = opening outstanding + card OUT (purchases, fees) − card IN (refunds, reversals) − bill payments.
 * - Income = INCOME + INTEREST_CREDIT. Expense = EXPENSE − REFUND − REVERSAL.
 *   INTERNAL_TRANSFER, CREDIT_CARD_PAYMENT, INVESTMENT and ADJUSTMENT are neither income nor expense.
 */
object Ledger {

    fun accountBalance(account: AccountEntity, txns: List<TransactionEntity>): Long {
        var balance = account.openingBalance
        for (t in txns) {
            if (t.date < account.openingDate) continue
            if (t.accountId == account.id) balance += if (t.direction == Direction.IN.name) t.amount else -t.amount
            if (t.toAccountId == account.id && t.type == TxnType.INTERNAL_TRANSFER.name) balance += t.amount
        }
        return balance
    }

    fun cardOutstanding(card: CreditCardEntity, txns: List<TransactionEntity>): Long {
        var outstanding = card.openingOutstanding
        for (t in txns) {
            if (t.cardId != card.id || t.date < card.openingDate) continue
            outstanding += when {
                t.type == TxnType.CREDIT_CARD_PAYMENT.name -> -t.amount
                t.direction == Direction.OUT.name -> t.amount
                else -> -t.amount
            }
        }
        return outstanding
    }

    fun cardSpend(card: CreditCardEntity, txns: List<TransactionEntity>, range: DateRange): Long =
        txns.filter { it.cardId == card.id && it.date in range && it.type == TxnType.EXPENSE.name }.sumOf { it.amount }

    fun cardPayments(card: CreditCardEntity, txns: List<TransactionEntity>): List<TransactionEntity> =
        txns.filter { it.cardId == card.id && it.type == TxnType.CREDIT_CARD_PAYMENT.name }.sortedByDescending { it.date }

    /** Paid towards a statement = card payments from its statement date until the next statement. */
    fun statementPaid(statement: CardStatementEntity, all: List<CardStatementEntity>, txns: List<TransactionEntity>): Long {
        val next = all.filter { it.cardId == statement.cardId && it.statementDate > statement.statementDate }.minOfOrNull { it.statementDate }
        return txns.filter {
            it.cardId == statement.cardId && it.type == TxnType.CREDIT_CARD_PAYMENT.name &&
                it.date >= statement.statementDate && (next == null || it.date < next)
        }.sumOf { it.amount }
    }

    fun isIncome(t: TransactionEntity) = t.type == TxnType.INCOME.name || t.type == TxnType.INTEREST_CREDIT.name
    fun isExpense(t: TransactionEntity) = t.type == TxnType.EXPENSE.name
    fun isRefund(t: TransactionEntity) = t.type == TxnType.REFUND.name || t.type == TxnType.REVERSAL.name

    fun flow(s: FinanceSnapshot, range: DateRange): FlowSummary {
        val txns = s.transactions.filter { it.date in range }
        val pf = s.pfEntries.filter { !it.isExpected && it.month >= range.start.toString().take(7) && it.month <= range.end.toString().take(7) }
        return FlowSummary(
            income = txns.filter(::isIncome).sumOf { it.amount },
            grossExpense = txns.filter(::isExpense).sumOf { it.amount },
            refunds = txns.filter(::isRefund).sumOf { it.amount },
            rdContributions = txns.filter { it.type == TxnType.INVESTMENT.name && it.rdId != null && it.direction == Direction.OUT.name }.sumOf { it.amount },
            fdInvestments = txns.filter { it.type == TxnType.INVESTMENT.name && it.fdId != null && it.direction == Direction.OUT.name }.sumOf { it.amount },
            pfContributions = pf.filter { it.kind == PfEntryKind.CONTRIBUTION.name }.sumOf { it.employee + it.employer },
            interestEarned = txns.filter { it.type == TxnType.INTEREST_CREDIT.name }.sumOf { it.amount } +
                pf.filter { it.kind == PfEntryKind.INTEREST.name }.sumOf { it.employee + it.employer },
        )
    }

    // ---- Deposits ----
    fun rdPrincipalPaid(rd: RecurringDepositEntity, inst: List<RdInstallmentEntity>): Long =
        inst.filter { it.rdId == rd.id && it.status == InstallmentStatus.PAID.name }.sumOf { it.amount }

    fun rdEstimate(rd: RecurringDepositEntity): InterestCalc.Result =
        InterestCalc.rd(rd.monthlyInstallment, rd.interestRate, rd.tenureMonths, compounding(rd.compounding).perYear)

    /** Missed = still DUE more than 5 days after its due date. */
    fun rdMissed(rd: RecurringDepositEntity, inst: List<RdInstallmentEntity>, today: LocalDate = LocalDate.now()) =
        inst.filter { it.rdId == rd.id && it.status == InstallmentStatus.DUE.name && it.dueDate < today.minusDays(5).toString() }

    fun fdEstimate(fd: FixedDepositEntity): InterestCalc.Result {
        val start = LocalDate.parse(fd.startDate)
        val end = LocalDate.parse(fd.maturityDate)
        val payout = payout(fd.payoutType)
        return if (payout == PayoutType.CUMULATIVE) InterestCalc.fdCumulative(fd.principal, fd.interestRate, start, end, compounding(fd.compounding).perYear)
        else InterestCalc.fdPayoutResult(fd.principal, fd.interestRate, start, end, payout.perYear)
    }

    /** Estimated accrued value today (cumulative FDs); payout FDs stay at principal. */
    fun fdAccruedEstimate(fd: FixedDepositEntity, today: LocalDate = LocalDate.now()): Long {
        if (payout(fd.payoutType) != PayoutType.CUMULATIVE) return fd.principal
        val end = LocalDate.parse(fd.maturityDate)
        return InterestCalc.fdValueOn(fd.principal, fd.interestRate, LocalDate.parse(fd.startDate), minOf(today, end), compounding(fd.compounding).perYear)
    }

    fun fdInterestConfirmed(fd: FixedDepositEntity, payouts: List<FdPayoutEntity>): Long =
        payouts.filter { it.fdId == fd.id && it.kind == FdPayoutKind.INTEREST.name }.sumOf { it.amount }

    // ---- PF ----
    data class PfTotals(val employee: Long, val employer: Long, val eps: Long, val interest: Long, val withdrawn: Long, val expectedUnconfirmed: Long) {
        val epfBalance: Long get() = employee + employer + interest - withdrawn
    }

    fun pfTotals(pf: PfAccountEntity, entries: List<PfEntryEntity>): PfTotals {
        val mine = entries.filter { it.pfId == pf.id }
        val confirmed = mine.filter { !it.isExpected }
        fun sum(kind: PfEntryKind, f: (PfEntryEntity) -> Long) = confirmed.filter { it.kind == kind.name }.sumOf(f)
        val inKinds = setOf(PfEntryKind.CONTRIBUTION.name, PfEntryKind.TRANSFER_IN.name, PfEntryKind.ADJUSTMENT.name)
        return PfTotals(
            employee = pf.openingEmployee + confirmed.filter { it.kind in inKinds }.sumOf { it.employee },
            employer = pf.openingEmployer + confirmed.filter { it.kind in inKinds }.sumOf { it.employer },
            eps = pf.openingEps + confirmed.filter { it.kind in inKinds }.sumOf { it.eps } - sum(PfEntryKind.WITHDRAWAL) { it.eps },
            interest = sum(PfEntryKind.INTEREST) { it.employee + it.employer },
            withdrawn = sum(PfEntryKind.WITHDRAWAL) { it.employee + it.employer },
            expectedUnconfirmed = mine.filter { it.isExpected }.sumOf { it.employee + it.employer },
        )
    }

    /** Estimated interest for the current financial year on the current EPF balance plus remaining contributions. */
    fun pfEstimatedAnnualInterest(pf: PfAccountEntity, totals: PfTotals): Long {
        val split = InterestCalc.pfSplit(pf.basicDa, pf.employeeRate, pf.employerRate, pf.epsWageCeiling)
        val monthly = if (pf.status == PfStatus.ACTIVE.name) split.employee + split.employerEpf else 0
        // Average balance over the year ≈ opening + 6.5 months of contributions.
        return ((totals.epfBalance + monthly * 6.5) * pf.annualInterestRate / 100).toLong()
    }

    // ---- Net worth ----
    fun netWorth(s: FinanceSnapshot): NetWorth {
        val active = s.accounts.filter { it.status == RecordStatus.ACTIVE.name }
        val bank = active.filter { it.type != AccountType.CASH.name }.sumOf { accountBalance(it, s.transactions) }
        val cash = active.filter { it.type == AccountType.CASH.name }.sumOf { accountBalance(it, s.transactions) }
        val rd = s.rds.filter { it.status == DepositStatus.ACTIVE.name }.sumOf { rdPrincipalPaid(it, s.rdInstallments) }
        val fd = s.fds.filter { it.status == DepositStatus.ACTIVE.name }.sumOf { it.principal }
        val pf = s.pfAccounts.map { pfTotals(it, s.pfEntries) }
        val outstanding = s.cards.filter { it.status == RecordStatus.ACTIVE.name }.sumOf { cardOutstanding(it, s.transactions) }
        fun manual(vararg cats: ManualCategory) = s.manualItems.filter { item -> cats.any { it.name == item.category } }.sumOf { it.value }
        return NetWorth(
            bank = bank, cash = cash, rd = rd, fd = fd,
            epf = pf.sumOf { it.epfBalance }, eps = pf.sumOf { it.eps },
            otherAssets = manual(ManualCategory.GOLD, ManualCategory.PROPERTY, ManualCategory.VEHICLE, ManualCategory.LENT, ManualCategory.OTHER_ASSET) +
                // A card with a credit balance (overpaid) is money the bank owes you.
                (-outstanding).coerceAtLeast(0),
            cardOutstanding = outstanding.coerceAtLeast(0),
            loans = manual(ManualCategory.LOAN),
            borrowings = manual(ManualCategory.BORROWING),
            otherLiabilities = manual(ManualCategory.OTHER_LIABILITY),
        )
    }

    // ---- Scheduling ----
    fun advance(date: LocalDate, frequency: Frequency, anchor: LocalDate): LocalDate? = when (frequency) {
        Frequency.ONCE -> null
        Frequency.WEEKLY -> date.plusWeeks(1)
        // Step from the anchor's day-of-month so 31st payments return to the 31st after short months.
        else -> {
            val next = YearMonth.from(date).plusMonths(frequency.months.toLong())
            next.atDay(anchor.dayOfMonth.coerceAtMost(next.lengthOfMonth()))
        }
    }

    fun events(s: FinanceSnapshot, range: DateRange, today: LocalDate = LocalDate.now()): List<FinEvent> {
        val out = mutableListOf<FinEvent>()
        fun status(date: LocalDate) = if (date.isBefore(today)) EventStatus.OVERDUE else EventStatus.EXPECTED

        // Scheduled payments and expected income: history from occurrences, future from the schedule.
        s.occurrences.forEach { o ->
            val p = s.scheduled.firstOrNull { it.id == o.paymentId } ?: return@forEach
            val d = Dates.parse(o.dueDate) ?: return@forEach
            if (d in range && o.status == OccurrenceStatus.PAID.name) {
                out += FinEvent(d, p.name, p.amount, if (p.kind == ScheduleKind.INCOME.name) EventKind.SALARY else EventKind.PAYMENT, EventStatus.COMPLETED, p.id)
            }
        }
        s.scheduled.filter { it.status == ScheduleStatus.ACTIVE.name }.forEach { p ->
            val anchor = Dates.parse(p.startDate) ?: return@forEach
            var d: LocalDate? = Dates.parse(p.nextDueDate)
            val end = Dates.parse(p.endDate)
            var guard = 0
            while (d != null && !d.isAfter(range.end) && (end == null || !d.isAfter(end)) && guard++ < 400) {
                if (d in range) out += FinEvent(d, p.name, p.amount, if (p.kind == ScheduleKind.INCOME.name) EventKind.SALARY else EventKind.PAYMENT, status(d), p.id)
                d = advance(d, enumOr(p.frequency, Frequency.MONTHLY), anchor)
            }
        }

        // Credit cards: statement and due date each month.
        s.cards.filter { it.status == RecordStatus.ACTIVE.name }.forEach { card ->
            val outstanding = cardOutstanding(card, s.transactions)
            var ym = YearMonth.from(range.start)
            while (!ym.atDay(1).isAfter(range.end)) {
                val st = Dates.dayInMonth(ym.atDay(1), card.statementDay)
                if (st in range) out += FinEvent(st, "${card.name} statement", null, EventKind.CARD_STATEMENT, if (st.isAfter(today)) EventStatus.EXPECTED else EventStatus.COMPLETED, card.id)
                val due = Dates.dayInMonth(ym.atDay(1), card.dueDay)
                if (due in range) {
                    val paid = s.transactions.any {
                        it.cardId == card.id && it.type == TxnType.CREDIT_CARD_PAYMENT.name &&
                            it.date in DateRange(due.minusDays(25), due.plusDays(3))
                    }
                    val stmt = s.statements.filter { it.cardId == card.id && it.dueDate == due.toString() }.maxByOrNull { it.statementDate }
                    val st2 = when {
                        paid -> EventStatus.COMPLETED
                        due.isBefore(today) && outstanding > 0 -> EventStatus.OVERDUE
                        due.isBefore(today) -> EventStatus.COMPLETED
                        else -> EventStatus.EXPECTED
                    }
                    out += FinEvent(due, "${card.name} payment due", stmt?.totalDue ?: outstanding.takeIf { it > 0 }, EventKind.CARD_DUE, st2, card.id)
                }
                ym = ym.plusMonths(1)
            }
        }

        // RD installments.
        val activeRds = s.rds.associateBy { it.id }
        s.rdInstallments.forEach { i ->
            val rd = activeRds[i.rdId] ?: return@forEach
            val d = Dates.parse(i.dueDate) ?: return@forEach
            if (d !in range) return@forEach
            val st = when {
                i.status == InstallmentStatus.PAID.name -> EventStatus.COMPLETED
                i.status == InstallmentStatus.SKIPPED.name -> return@forEach
                rd.status != DepositStatus.ACTIVE.name -> return@forEach
                else -> status(d)
            }
            out += FinEvent(d, "${rd.name} #${i.installmentNo}", i.amount, EventKind.RD_INSTALLMENT, st, rd.id)
        }

        // FDs: payouts and maturity.
        s.fds.filter { it.status == DepositStatus.ACTIVE.name }.forEach { fd ->
            val start = Dates.parse(fd.startDate) ?: return@forEach
            val end = Dates.parse(fd.maturityDate) ?: return@forEach
            val payout = payout(fd.payoutType)
            if (payout != PayoutType.CUMULATIVE) {
                InterestCalc.fdPayouts(fd.principal, fd.interestRate, start, end, payout.perYear).filter { it.date in range }.forEach { p ->
                    val done = s.fdPayouts.any { it.fdId == fd.id && it.kind == FdPayoutKind.INTEREST.name && Dates.parse(it.date)?.let { d -> d in DateRange(p.date.minusDays(7), p.date.plusDays(7)) } == true }
                    out += FinEvent(p.date, "${fd.name} interest", p.amount, EventKind.FD_PAYOUT, if (done) EventStatus.COMPLETED else if (p.date.isBefore(today)) EventStatus.PENDING else EventStatus.EXPECTED, fd.id)
                }
            }
            if (end in range) out += FinEvent(end, "${fd.name} matures", fdEstimate(fd).finalValue, EventKind.FD_MATURITY, if (end.isBefore(today)) EventStatus.PENDING else EventStatus.EXPECTED, fd.id)
        }

        // PF: one contribution per month for active employers, shown at month end.
        s.pfAccounts.filter { it.status == PfStatus.ACTIVE.name }.forEach { pf ->
            var ym = YearMonth.from(range.start)
            val joined = Dates.parse(pf.joiningDate)?.let(YearMonth::from) ?: ym
            while (!ym.atDay(1).isAfter(range.end)) {
                val d = ym.atEndOfMonth()
                if (d in range && !ym.isBefore(joined)) {
                    val entries = s.pfEntries.filter { it.pfId == pf.id && it.month == ym.toString() && it.kind == PfEntryKind.CONTRIBUTION.name }
                    val st = when {
                        entries.any { !it.isExpected } -> EventStatus.COMPLETED
                        entries.isNotEmpty() -> EventStatus.PENDING
                        else -> EventStatus.EXPECTED
                    }
                    val split = InterestCalc.pfSplit(pf.basicDa, pf.employeeRate, pf.employerRate, pf.epsWageCeiling)
                    out += FinEvent(d, "PF · ${pf.employer}", split.employee + split.employerEpf, EventKind.PF_CONTRIBUTION, st, pf.id)
                }
                ym = ym.plusMonths(1)
            }
        }
        return out.sortedWith(compareBy({ it.date }, { it.kind.ordinal }))
    }

    fun compounding(name: String) = enumOr(name, Compounding.QUARTERLY)
    fun payout(name: String) = enumOr(name, PayoutType.CUMULATIVE)
}

/** Reads a stored enum name, falling back when the value is unknown (e.g. written by a newer app version). */
inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T =
    name?.let { n -> enumValues<T>().firstOrNull { it.name == n } } ?: fallback
