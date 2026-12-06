package com.charan.officetracker.finance

import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class LedgerAndInterestTest {
    private val savings = AccountEntity(id = "a1", name = "Savings", openingBalance = 10_000_00, openingDate = "2026-11-01")
    private val salary = AccountEntity(id = "a2", name = "Salary", openingBalance = 0, openingDate = "2026-11-01")
    private val card = CreditCardEntity(id = "c1", bankName = "ICICI", name = "Amazon Pay", maskedNumber = "1006", creditLimit = 100_000_00, openingDate = "2026-11-01")

    private fun t(type: TxnType, dir: Direction, amount: Long, acc: String? = null, to: String? = null, cardId: String? = null, date: String = "2026-11-10") =
        TransactionEntity(date = date, amount = amount, type = type.name, direction = dir.name, accountId = acc, toAccountId = to, cardId = cardId)

    @Test fun transfersAndCardPaymentsAreNotIncomeOrExpense() {
        val txns = listOf(
            t(TxnType.INCOME, Direction.IN, 50_000_00, acc = "a2"),
            t(TxnType.INTERNAL_TRANSFER, Direction.OUT, 20_000_00, acc = "a2", to = "a1"),
            t(TxnType.EXPENSE, Direction.OUT, 5_000_00, cardId = "c1"),
            t(TxnType.REFUND, Direction.IN, 1_000_00, cardId = "c1"),
            t(TxnType.CREDIT_CARD_PAYMENT, Direction.OUT, 4_000_00, acc = "a1", cardId = "c1"),
            t(TxnType.EXPENSE, Direction.OUT, 490_00, acc = "a1"),
        )
        assertEquals(10_000_00 + 20_000_00 - 4_000_00 - 490_00, Ledger.accountBalance(savings, txns))
        assertEquals(50_000_00 - 20_000_00, Ledger.accountBalance(salary, txns))
        assertEquals(0L, Ledger.cardOutstanding(card, txns))

        val s = FinanceSnapshot(accounts = listOf(savings, salary), transactions = txns, cards = listOf(card))
        val f = Ledger.flow(s, DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
        assertEquals(50_000_00L, f.income)
        assertEquals(5_490_00L, f.grossExpense)
        assertEquals(4_490_00L, f.netExpense)
        assertEquals(50_000_00L - 4_490_00L, f.savings)

        val nw = Ledger.netWorth(s)
        // Net worth = opening 10,000 + income 50,000 − net spend 4,490.
        assertEquals(10_000_00L + 50_000_00L - 4_490_00L, nw.netWorth)
    }

    @Test fun transactionsBeforeOpeningDateAreIgnored() {
        val txns = listOf(t(TxnType.EXPENSE, Direction.OUT, 100_00, acc = "a1", date = "2026-10-31"))
        assertEquals(savings.openingBalance, Ledger.accountBalance(savings, txns))
    }

    @Test fun rdMaturityMatchesBankFormula() {
        // ₹5,000/month, 7%, 12 months, quarterly compounding ≈ ₹62,315 (standard bank RD calculators).
        val r = InterestCalc.rd(5_000_00, 7.0, 12, 4)
        assertEquals(60_000_00L, r.totalPrincipal)
        assertTrue("maturity was ${r.finalValue}", r.finalValue in 62_250_00L..62_400_00L)
    }

    @Test fun fdCumulativeOneYearQuarterly() {
        // ₹1,00,000 at 7% for 1 year quarterly = 1,07,185.90
        val r = InterestCalc.fdCumulative(1_00_000_00, 7.0, LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), 4)
        assertEquals(1_07_186_00L.toDouble(), r.finalValue.toDouble(), 100.0)
    }

    @Test fun fdQuarterlyPayouts() {
        val p = InterestCalc.fdPayouts(1_00_000_00, 8.0, LocalDate.of(2026, 1, 31), LocalDate.of(2027, 1, 31), 4)
        assertEquals(4, p.size)
        assertTrue(p.all { it.amount == 2_000_00L })
        assertEquals(LocalDate.of(2026, 10, 31), p[2].date)
    }

    @Test fun pfSplitRespectsEpsCeiling() {
        val s = InterestCalc.pfSplit(50_000_00, 12.0, 12.0, 15_000_00)
        assertEquals(6_000_00L, s.employee)
        assertEquals(1_250_00L, s.eps)          // 8.33% of 15,000 (rounded)
        assertEquals(4_750_00L, s.employerEpf)
    }

    @Test fun scheduleAdvanceKeepsMonthEndAnchor() {
        val anchor = LocalDate.of(2026, 1, 31)
        val feb = Ledger.advance(anchor, Frequency.MONTHLY, anchor)!!
        assertEquals(LocalDate.of(2026, 2, 28), feb)
        assertEquals(LocalDate.of(2026, 3, 31), Ledger.advance(feb, Frequency.MONTHLY, anchor))
    }
}
