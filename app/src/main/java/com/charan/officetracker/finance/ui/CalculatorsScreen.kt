package com.charan.officetracker.finance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.officetracker.finance.domain.*
import com.charan.officetracker.finance.model.Compounding
import com.charan.officetracker.finance.model.SavedCalculationEntity
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.LocalDate

enum class Calculator(val label: String) {
    RD("RD maturity"), FD("FD maturity"), FD_PAYOUT("FD interest payout"), PF("PF retirement"), COMPOUND("Compound interest"), SIMPLE("Simple interest"),
}

@Composable
fun CalculatorsScreen(vm: FinanceViewModel, s: FinanceSnapshot) {
    val settings by vm.settings.collectAsState()
    var calc by remember { mutableStateOf(Calculator.RD) }
    // One shared input map so switching calculators keeps sensible values.
    val inputs = remember {
        mutableStateMapOf(
            "principal" to "100000", "monthly" to "5000", "rate" to "7.0", "years" to "5", "months" to "60",
            "compounding" to Compounding.QUARTERLY.name, "payouts" to "4", "basic" to "50000", "growth" to "5",
            "pfBalance" to Money.toInput(s.pfAccounts.sumOf { Ledger.pfTotals(it, s.pfEntries).epfBalance }),
            "pfRate" to (s.pfAccounts.firstOrNull()?.annualInterestRate ?: 8.25).toString(),
            "retireYears" to (settings.retirementAge - settings.currentAge).coerceAtLeast(1).toString(),
        )
    }
    var saveName by remember { mutableStateOf<String?>(null) }

    fun p(key: String) = inputs[key]?.paise() ?: 0
    fun d(key: String) = inputs[key]?.toDoubleOrNull() ?: 0.0
    fun i(key: String) = inputs[key]?.toIntOrNull() ?: 0
    val comp = enumOr(inputs["compounding"], Compounding.QUARTERLY)

    val result: InterestCalc.Result? = runCatching {
        when (calc) {
            Calculator.RD -> InterestCalc.rd(p("monthly"), d("rate"), i("months").coerceIn(1, 600), comp.perYear)
            Calculator.FD -> LocalDate.now().let { InterestCalc.fdCumulative(p("principal"), d("rate"), it, it.plusMonths(i("months").coerceIn(1, 600).toLong()), comp.perYear) }
            Calculator.FD_PAYOUT -> LocalDate.now().let { InterestCalc.fdPayoutResult(p("principal"), d("rate"), it, it.plusMonths(i("months").coerceIn(1, 600).toLong()), i("payouts").coerceIn(1, 12)) }
            Calculator.PF -> InterestCalc.pfRetirement(p("pfBalance"), p("basic"), 12.0, 12.0, 15_000_00, d("pfRate"), i("retireYears").coerceIn(1, 60), d("growth"))
            Calculator.COMPOUND -> InterestCalc.compound(p("principal"), p("monthly"), d("rate"), i("years").coerceIn(1, 60), comp.perYear)
            Calculator.SIMPLE -> InterestCalc.simple(p("principal"), d("rate"), i("years").coerceIn(1, 60))
        }
    }.getOrNull()

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ChipRow(Calculator.entries.map { it to it.label }, calc) { calc = it } }
        item {
            FinCard {
                when (calc) {
                    Calculator.RD -> {
                        AmountInput(inputs["monthly"]!!, { inputs["monthly"] = it }, "Monthly installment")
                        NumberInput(inputs["months"]!!, { inputs["months"] = it }, "Tenure (months)")
                    }
                    Calculator.FD, Calculator.FD_PAYOUT -> {
                        AmountInput(inputs["principal"]!!, { inputs["principal"] = it }, "Principal")
                        NumberInput(inputs["months"]!!, { inputs["months"] = it }, "Tenure (months)")
                        if (calc == Calculator.FD_PAYOUT) Selector("Payout", i("payouts"), listOf(12 to "Monthly", 4 to "Quarterly", 2 to "Half-yearly", 1 to "Annual"), { inputs["payouts"] = (it ?: 4).toString() })
                    }
                    Calculator.PF -> {
                        AmountInput(inputs["pfBalance"]!!, { inputs["pfBalance"] = it }, "Current EPF balance")
                        AmountInput(inputs["basic"]!!, { inputs["basic"] = it }, "Monthly basic + DA")
                        NumberInput(inputs["growth"]!!, { inputs["growth"] = it }, "Salary growth (% per year)", decimals = true)
                        NumberInput(inputs["retireYears"]!!, { inputs["retireYears"] = it }, "Years to retirement")
                    }
                    Calculator.COMPOUND -> {
                        AmountInput(inputs["principal"]!!, { inputs["principal"] = it }, "Principal")
                        AmountInput(inputs["monthly"]!!, { inputs["monthly"] = it }, "Monthly contribution")
                        NumberInput(inputs["years"]!!, { inputs["years"] = it }, "Duration (years)")
                    }
                    Calculator.SIMPLE -> {
                        AmountInput(inputs["principal"]!!, { inputs["principal"] = it }, "Principal")
                        NumberInput(inputs["years"]!!, { inputs["years"] = it }, "Duration (years)")
                    }
                }
                if (calc == Calculator.PF) NumberInput(inputs["pfRate"]!!, { inputs["pfRate"] = it }, "EPF interest rate (% p.a.)", decimals = true)
                else NumberInput(inputs["rate"]!!, { inputs["rate"] = it }, "Interest rate (% p.a.)", decimals = true)
                if (calc in setOf(Calculator.RD, Calculator.FD, Calculator.COMPOUND))
                    Selector("Compounding", comp, Compounding.entries.map { it to it.label }, { inputs["compounding"] = (it ?: Compounding.QUARTERLY).name })
                TextButton(onClick = { saveName = "${calc.label} ${LocalDate.now()}" }) { Text("Save these assumptions") }
            }
        }
        result?.let { r ->
            item {
                FinCard {
                    Row { Text("Result", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); EstimateTag("Estimated") }
                    AmountRow(if (calc == Calculator.PF) "Total contributed (incl. current balance)" else "Total principal", r.totalPrincipal)
                    AmountRow(if (calc == Calculator.FD_PAYOUT) "Total interest paid out" else "Total interest", r.totalInterest, color = PositiveColor)
                    AmountRow(if (calc == Calculator.FD_PAYOUT) "Principal + payouts" else "Final value", r.finalValue, bold = true)
                    Text("Estimates only. Actual returns depend on the bank's rounding, TDS and rate changes; record bank-confirmed values in the RD / FD / PF sections.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                FinCard {
                    SectionHeader("Year-wise breakdown")
                    Row { listOf("Year", "Invested", "Interest", "Value").forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium) } }
                    r.years.forEach { y ->
                        Row {
                            Text("${y.year}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text(Money.compact(y.invested), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text(Money.compact(y.interest), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text(Money.compact(y.closing), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { FinCard { SectionHeader("Detailed calculation"); Text(r.explanation, style = MaterialTheme.typography.bodySmall) } }
        }
        if (s.savedCalculations.isNotEmpty()) item { SectionHeader("Saved assumptions") }
        items(s.savedCalculations, key = { it.id }) { c ->
            FinCard(onClick = {
                runCatching {
                    Json.parseToJsonElement(c.inputs).jsonObject.forEach { (k, v) -> inputs[k] = v.jsonPrimitive.content }
                    calc = enumOr(c.calculator, Calculator.RD)
                }
            }) {
                Row {
                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontWeight = FontWeight.Medium)
                        Text(enumOr(c.calculator, Calculator.RD).label, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { vm.run { deleteCalculation(c) } }) { Text("Delete") }
                }
            }
        }
    }

    saveName?.let { name ->
        var n by remember { mutableStateOf(name) }
        EditorDialog("Save assumptions", { saveName = null }, saveEnabled = n.isNotBlank(), onSave = {
            val json = JsonObject(inputs.mapValues { JsonPrimitive(it.value) }).toString()
            vm.run("Saved") { saveCalculation(SavedCalculationEntity(calculator = calc.name, name = n.trim(), inputs = json)) }
            saveName = null
        }) { TextInput(n, { n = it }, "Name") }
    }
}
