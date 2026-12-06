package com.charan.officetracker.finance

import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.Direction
import com.charan.officetracker.finance.model.TxnType
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class SmsParserTest {
    private fun tx(body: String, sender: String = "VM-BANKIN"): ParsedSms {
        val r = SmsParser.parse(sender, body)
        assertTrue("Expected a transaction but got $r", r is SmsResult.Transaction)
        return (r as SmsResult.Transaction).parsed
    }

    private fun ignored(body: String): IgnoreReason = (SmsParser.parse("VM-BANKIN", body) as SmsResult.Ignored).reason

    @Test fun case1_creditCardRefund() {
        val p = tx("ASSPL refund of Rs 1,190.40 credited to your ICICI Bank Credit Card XX1006 on 05-DEC-26.", "AD-ICICIT")
        assertEquals(119040L, p.amount)
        assertEquals(Direction.IN, p.direction)
        assertEquals(Product.CREDIT_CARD, p.product)
        assertEquals("1006", p.cardSuffix)
        assertNull(p.accountSuffix)
        assertEquals("ICICI Bank", p.bankName)
        assertEquals(LocalDate.of(2026, 12, 5), p.date)
        assertEquals("ASSPL", p.merchant)
        assertTrue(p.isRefund)
        assertEquals(TxnType.REFUND, p.suggestedType())
        assertNull(p.availableBalance)
    }

    @Test fun case2_upiDebit() {
        val p = tx("ICICI Bank Acct XX636 debited for Rs 490.00 on 05-Dec-26; PVR Galada Chen credited. UPI:670588851026.")
        assertEquals(49000L, p.amount)
        assertEquals(Direction.OUT, p.direction)
        assertEquals("636", p.accountSuffix)
        assertEquals(Product.BANK_ACCOUNT, p.product)
        assertEquals("PVR Galada Chen", p.merchant)
        assertEquals("670588851026", p.upiRef)
        assertEquals("670588851026", p.reference)
        assertEquals(PaymentMethod.UPI, p.paymentMethod)
        assertEquals(LocalDate.of(2026, 12, 5), p.date)
        assertEquals(TxnType.EXPENSE, p.suggestedType())
    }

    @Test fun case3_rdCreditWithBalance() {
        val p = tx("Savings No XXXXXXXX02 credited with INR 311134.00 towards BY ONL TRF: RD 500807040032153:00074 on 07-NOV-2026.Avl Bal 335888.26")
        assertEquals(31113400L, p.amount)
        assertEquals(Direction.IN, p.direction)
        assertEquals("02", p.accountSuffix)
        assertEquals(33588826L, p.availableBalance)
        assertEquals(LocalDate.of(2026, 11, 7), p.date)
        assertEquals("RD", p.counterpartyType)
        assertEquals("500807040032153", p.counterpartyNumber)
        assertEquals("BY ONL TRF: RD 500807040032153:00074", p.narration)
        assertEquals("RD 500807040032153:00074", p.reference)
        assertEquals(PaymentMethod.NET_BANKING, p.paymentMethod)
        assertEquals(TxnType.INVESTMENT, p.suggestedType())
        assertNull("merchant must not be invented", p.merchant)
    }

    @Test fun case4_transferDebitWithBalance() {
        val p = tx("Savings No XXXXXXXX02 debited with INR 500.00 towards TO ONL TRF: SB 074001000921696:00074 on 01-NOV-2026.Avl Bal 44080.26")
        assertEquals(50000L, p.amount)
        assertEquals(Direction.OUT, p.direction)
        assertEquals("02", p.accountSuffix)
        assertEquals(4408026L, p.availableBalance)
        assertEquals(LocalDate.of(2026, 11, 1), p.date)
        assertEquals("SB", p.counterpartyType)
        assertEquals("074001000921696", p.counterpartyNumber)
        assertEquals("TO ONL TRF: SB 074001000921696:00074", p.narration)
        assertNull(p.merchant)
    }

    @Test fun ignoresOtp() = assertEquals(IgnoreReason.OTP, ignored("123456 is your OTP for txn of Rs 500.00 at AMAZON. Do not share it with anyone."))

    @Test fun ignoresOtpWithoutPastTense() = assertEquals(IgnoreReason.OTP, ignored("OTP for transaction of INR 2,000 on card XX1234 is 774411. Valid for 5 mins."))

    @Test fun keepsDebitThatMentionsNeverShareOtp() {
        val p = tx("Rs 250.00 debited from A/c XX1234 on 03-12-26 to VPA swiggy@okicici. Never share OTP with anyone.")
        assertEquals(25000L, p.amount)
        assertEquals("1234", p.accountSuffix)
        assertEquals(PaymentMethod.UPI, p.paymentMethod)
    }

    @Test fun ignoresFailed() = assertEquals(IgnoreReason.FAILED, ignored("Your transaction of Rs 999.00 on A/c XX1234 has failed. Amount will be reversed if debited."))

    @Test fun ignoresPromo() = assertEquals(IgnoreReason.PROMOTIONAL, ignored("Get up to Rs 5000 cashback credited instantly! Apply now for pre-approved loan. T&C apply."))

    @Test fun ignoresBalanceEnquiry() = assertEquals(IgnoreReason.NO_TRANSACTION, ignored("Your A/c XX1234 balance is Rs 10,500.00 as on 05-12-2026."))

    @Test fun ignoresFutureDebit() = assertEquals(IgnoreReason.NOT_COMPLETED, ignored("Rs 1,499 will be debited from A/c XX1234 on 10-12-26 for NETFLIX mandate."))

    @Test fun cardSpendHdfcStyle() {
        val p = tx("Spent Rs.2,345.50 On HDFC Bank Card 4321 At AMAZON PAY INDIA On 2026-12-04:10:15:22.Not You? Call 18002586161", "VM-HDFCBK")
        assertEquals(234550L, p.amount)
        assertEquals("4321", p.cardSuffix)
        assertEquals(Direction.OUT, p.direction)
        assertEquals(LocalDate.of(2026, 12, 4), p.date)
        assertEquals("HDFC Bank", p.bankName)
    }

    @Test fun salaryCredit() {
        val p = tx("Dear Customer, INR 85,000.00 credited to your A/c No XX5678 on 01-Dec-2026 by NEFT-SALARY ACME TECH. Avl Bal INR 1,02,345.67", "JD-SBIINB")
        assertEquals(8500000L, p.amount)
        assertEquals(10234567L, p.availableBalance)
        assertEquals(PaymentMethod.NEFT, p.paymentMethod)
        assertTrue(p.isSalary)
        assertEquals("SBI", p.bankName)
    }

    @Test fun moneyFormatIndianGrouping() {
        assertEquals("₹3,11,134.00", Money.format(31113400))
        assertEquals("₹490.00", Money.format(49000))
        assertEquals(119040L, Money.parse("1,190.40"))
        assertNull(Money.parse("12.345"))
    }
}
