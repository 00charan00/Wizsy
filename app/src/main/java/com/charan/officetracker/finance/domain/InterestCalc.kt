package com.charan.officetracker.finance.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Interest maths used by RD / FD / PF screens and the calculators. All results are ESTIMATES based on the
 * inputs; banks may round differently, deduct TDS or use other day-count rules. Amounts are paise.
 */
object InterestCalc {

    data class YearRow(val year: Int, val invested: Long, val interest: Long, val closing: Long)

    data class Result(
        val totalPrincipal: Long,
        val totalInterest: Long,
        val finalValue: Long,
        val years: List<YearRow>,
        /** Human-readable formula / steps for the "Detailed calculation" view. */
        val explanation: String,
    )

    /**
     * Recurring deposit, as Indian banks compute it: each monthly installment compounds (usually quarterly)
     * for the months it remains invested. Maturity = Σ P·(1 + r/n)^(n·m/12), m = months left for that installment.
     */
    fun rd(monthly: Long, annualRatePct: Double, months: Int, compoundingPerYear: Int = 4): Result {
        val r = annualRatePct / 100.0
        val n = compoundingPerYear.toDouble()
        val rows = mutableListOf<YearRow>()
        var invested = 0L
        // Value at month t (t = 1..months) of everything deposited so far, for year-wise rows.
        fun valueAt(t: Int): Double = (0 until minOf(t, months)).sumOf { i -> monthly * (1 + r / n).pow(n * (t - i) / 12.0) }
        for (t in 1..months) {
            invested += monthly
            if (t % 12 == 0 || t == months) {
                val closing = valueAt(t).roundToLong()
                rows += YearRow((t + 11) / 12, invested, closing - invested, closing)
            }
        }
        val maturity = valueAt(months).roundToLong()
        val principal = monthly * months
        return Result(
            principal, maturity - principal, maturity, rows,
            "Maturity = Σ P × (1 + r/n)^(n × m/12) for each of $months installments\n" +
                "P = ${Money.format(monthly)}, r = $annualRatePct%, n = $compoundingPerYear per year, m = months each installment stays invested.",
        )
    }

    /** Fixed deposit maturity with compounding: full periods compound, a leftover part-period earns simple interest. */
    fun fdCumulative(principal: Long, annualRatePct: Double, start: LocalDate, maturity: LocalDate, compoundingPerYear: Int = 4): Result {
        val r = annualRatePct / 100.0
        val n = compoundingPerYear
        val days = ChronoUnit.DAYS.between(start, maturity).coerceAtLeast(0)
        val monthsPerPeriod = 12 / n
        val totalMonths = ChronoUnit.MONTHS.between(start, maturity).toInt()
        val fullPeriods = totalMonths / monthsPerPeriod
        val periodEnd = start.plusMonths((fullPeriods * monthsPerPeriod).toLong())
        val leftoverDays = ChronoUnit.DAYS.between(periodEnd, maturity).coerceAtLeast(0)
        val compounded = principal * (1 + r / n).pow(fullPeriods)
        val value = compounded * (1 + r * leftoverDays / 365.0)
        val rows = mutableListOf<YearRow>()
        var year = 1
        var cursor = start.plusYears(1)
        while (cursor.isBefore(maturity)) {
            rows += YearRow(year, principal, (valueAt(principal, r, n, start, cursor) - principal).roundToLong(), valueAt(principal, r, n, start, cursor).roundToLong())
            year++; cursor = cursor.plusYears(1)
        }
        val finalValue = value.roundToLong()
        rows += YearRow(year, principal, finalValue - principal, finalValue)
        return Result(
            principal, finalValue - principal, finalValue, rows,
            "A = P × (1 + r/n)^periods × (1 + r × days/365)\nP = ${Money.format(principal)}, r = $annualRatePct%, n = $n, " +
                "$fullPeriods full periods + $leftoverDays days ($days days in total).",
        )
    }

    private fun valueAt(principal: Long, r: Double, n: Int, start: LocalDate, at: LocalDate): Double {
        val months = ChronoUnit.MONTHS.between(start, at).toInt()
        val periods = months / (12 / n)
        val leftover = ChronoUnit.DAYS.between(start.plusMonths((periods * (12 / n)).toLong()), at).coerceAtLeast(0)
        return principal * (1 + r / n).pow(periods) * (1 + r * leftover / 365.0)
    }

    /** Value of an FD on [on] (for net worth "estimated value" and premature closure estimates). */
    fun fdValueOn(principal: Long, annualRatePct: Double, start: LocalDate, on: LocalDate, compoundingPerYear: Int): Long =
        if (!on.isAfter(start)) principal else valueAt(principal, annualRatePct / 100.0, compoundingPerYear, start, on).roundToLong()

    data class Payout(val date: LocalDate, val amount: Long)

    /** Interest payout FD: principal returned at maturity; each period pays P × r / payoutsPerYear. */
    fun fdPayouts(principal: Long, annualRatePct: Double, start: LocalDate, maturity: LocalDate, payoutsPerYear: Int): List<Payout> {
        if (payoutsPerYear <= 0) return emptyList()
        val step = 12 / payoutsPerYear
        val perPeriod = (principal * annualRatePct / 100.0 / payoutsPerYear).roundToLong()
        val out = mutableListOf<Payout>()
        var k = 1L
        var date = start.plusMonths(step.toLong())
        var previous = start
        // Always offset from start (not the previous date) so 31 Jan → 28 Feb doesn't drift to the 28th forever.
        while (!date.isAfter(maturity)) {
            out += Payout(date, perPeriod); previous = date; k++; date = start.plusMonths(step * k)
        }
        // Broken period up to maturity earns simple interest.
        val leftover = ChronoUnit.DAYS.between(previous, maturity)
        if (leftover > 0) out += Payout(maturity, (principal * annualRatePct / 100.0 * leftover / 365.0).roundToLong())
        return out
    }

    fun fdPayoutResult(principal: Long, annualRatePct: Double, start: LocalDate, maturity: LocalDate, payoutsPerYear: Int): Result {
        val payouts = fdPayouts(principal, annualRatePct, start, maturity, payoutsPerYear)
        val total = payouts.sumOf { it.amount }
        val rows = payouts.groupBy { ChronoUnit.YEARS.between(start, it.date.minusDays(1)).toInt() + 1 }
            .map { (year, list) -> YearRow(year, principal, list.sumOf { it.amount }, principal) }
        return Result(
            principal, total, principal + total, rows,
            "Each payout = P × r / $payoutsPerYear = ${Money.format(payouts.firstOrNull()?.amount ?: 0)}; ${payouts.size} payouts. " +
                "Principal ${Money.format(principal)} is returned at maturity.",
        )
    }

    fun compound(principal: Long, monthly: Long, annualRatePct: Double, years: Int, compoundingPerYear: Int = 12): Result {
        val r = annualRatePct / 100.0
        val monthlyRate = (1 + r / compoundingPerYear).pow(compoundingPerYear / 12.0) - 1
        var balance = principal.toDouble()
        var invested = principal
        val rows = mutableListOf<YearRow>()
        for (m in 1..years * 12) {
            balance = balance * (1 + monthlyRate) + monthly
            invested += monthly
            if (m % 12 == 0) rows += YearRow(m / 12, invested, balance.roundToLong() - invested, balance.roundToLong())
        }
        val final = balance.roundToLong()
        return Result(
            invested, final - invested, final, rows,
            "A = P(1 + r/n)^(n·t) plus each monthly addition compounded the same way.\n" +
                "P = ${Money.format(principal)}, monthly = ${Money.format(monthly)}, r = $annualRatePct%, n = $compoundingPerYear, t = $years years.",
        )
    }

    fun simple(principal: Long, annualRatePct: Double, years: Int): Result {
        val yearly = (principal * annualRatePct / 100.0).roundToLong()
        val rows = (1..years).map { YearRow(it, principal, yearly * it, principal + yearly * it) }
        return Result(principal, yearly * years, principal + yearly * years, rows, "SI = P × r × t = ${Money.format(principal)} × $annualRatePct% × $years")
    }

    /**
     * EPF projection. Monthly contribution goes into the EPF balance (employee + employer EPF share; EPS is
     * pension and excluded). Interest is computed monthly on the running balance and credited once a year,
     * like EPFO does. Salary grows by [salaryGrowthPct] every year.
     */
    fun pfRetirement(
        currentBalance: Long,
        monthlyBasic: Long,
        employeeRatePct: Double,
        employerRatePct: Double,
        epsWageCeiling: Long,
        annualRatePct: Double,
        years: Int,
        salaryGrowthPct: Double,
    ): Result {
        var balance = currentBalance.toDouble()
        var basic = monthlyBasic.toDouble()
        var invested = currentBalance
        val rows = mutableListOf<YearRow>()
        for (y in 1..years) {
            var yearInterest = 0.0
            repeat(12) {
                val employee = basic * employeeRatePct / 100
                val eps = minOf(basic, epsWageCeiling.toDouble()) * 8.33 / 100
                val employer = (basic * employerRatePct / 100 - eps).coerceAtLeast(0.0)
                balance += employee + employer
                invested += (employee + employer).roundToLong()
                yearInterest += balance * annualRatePct / 100 / 12
            }
            balance += yearInterest
            rows += YearRow(y, invested, balance.roundToLong() - invested, balance.roundToLong())
            basic *= 1 + salaryGrowthPct / 100
        }
        val final = balance.roundToLong()
        return Result(
            invested, final - invested, final, rows,
            "Monthly EPF = employee $employeeRatePct% + employer ($employerRatePct% − EPS 8.33% of min(basic, ${Money.format(epsWageCeiling, false)})). " +
                "Interest at $annualRatePct% on monthly running balance, credited yearly. Salary grows $salaryGrowthPct% a year.",
        )
    }

    /** Expected split of one month's PF contribution from basic + DA. */
    data class PfSplit(val employee: Long, val employerEpf: Long, val eps: Long)

    /** EPFO rounds each share to the nearest rupee (e.g. EPS on ₹15,000 = ₹1,250). */
    fun pfSplit(basic: Long, employeeRatePct: Double, employerRatePct: Double, epsWageCeiling: Long): PfSplit {
        fun rupees(paise: Double) = (paise / 100).roundToLong() * 100
        val employee = rupees(basic * employeeRatePct / 100)
        val eps = rupees(minOf(basic, epsWageCeiling) * 8.33 / 100)
        val employer = (rupees(basic * employerRatePct / 100) - eps).coerceAtLeast(0)
        return PfSplit(employee, employer, eps)
    }
}
