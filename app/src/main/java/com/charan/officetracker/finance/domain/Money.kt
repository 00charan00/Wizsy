package com.charan.officetracker.finance.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/** INR helpers. Amounts are Long paise everywhere; these convert at the UI / parsing edges only. */
object Money {
    /** "1,190.40" / "311134" / "₹ 2,50,000.5" → paise, or null if not a valid non-negative amount. */
    fun parse(text: String): Long? {
        val clean = text.replace("₹", "").replace(",", "").replace(" ", "").trim()
        if (clean.isEmpty() || !clean.matches(Regex("""\d+(\.\d{1,2})?"""))) return null
        return runCatching { BigDecimal(clean).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact() }.getOrNull()
    }

    /** Plain editable form: 119040 → "1190.40", 50000 → "500". */
    fun toInput(paise: Long): String {
        val bd = BigDecimal.valueOf(paise).movePointLeft(2)
        return if (paise % 100 == 0L) bd.setScale(0).toPlainString() else bd.setScale(2).toPlainString()
    }

    /** Indian digit grouping: 31113400 → "₹3,11,134.00". */
    fun format(paise: Long, showPaise: Boolean = true, sign: Boolean = false): String {
        val negative = paise < 0
        val absolute = abs(paise)
        val rupees = absolute / 100
        val p = absolute % 100
        val digits = rupees.toString()
        val grouped = if (digits.length <= 3) digits else {
            val last3 = digits.takeLast(3)
            val rest = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
            "$rest,$last3"
        }
        val prefix = when {
            negative -> "-"
            sign && paise > 0 -> "+"
            else -> ""
        }
        return "$prefix₹$grouped" + if (showPaise) ".${p.toString().padStart(2, '0')}" else ""
    }

    /** Compact for tiles: ₹3.11L, ₹1.2Cr, ₹45,000. */
    fun compact(paise: Long): String {
        val rupees = paise / 100.0
        val a = abs(rupees)
        val s = if (rupees < 0) "-" else ""
        return when {
            a >= 1_00_00_000 -> "$s₹${trim(a / 1_00_00_000)}Cr"
            a >= 1_00_000 -> "$s₹${trim(a / 1_00_000)}L"
            else -> format(paise, showPaise = false)
        }
    }

    private fun trim(v: Double) = BigDecimal(v).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

    fun percent(part: Long, whole: Long): Double = if (whole == 0L) 0.0 else part * 100.0 / whole
}

object Dates {
    private val display = DateTimeFormatter.ofPattern("d MMM yyyy")
    private val short = DateTimeFormatter.ofPattern("d MMM")
    fun parse(s: String?): LocalDate? = s?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    fun show(s: String?): String = parse(s)?.format(display) ?: (s ?: "—")
    fun show(d: LocalDate): String = d.format(display)
    fun showShort(d: LocalDate): String = d.format(short)

    /** Day [day] of the month containing [ref], clamped to the month length (e.g. 31 → 28 Feb). */
    fun dayInMonth(ref: LocalDate, day: Int): LocalDate = ref.withDayOfMonth(day.coerceIn(1, ref.lengthOfMonth()))
}
