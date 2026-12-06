@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.charan.wizsy.finance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.charan.wizsy.finance.domain.Dates
import com.charan.wizsy.finance.domain.EventStatus
import com.charan.wizsy.finance.domain.FinanceSnapshot
import com.charan.wizsy.finance.domain.Ledger
import com.charan.wizsy.finance.domain.Money
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/* Small building blocks shared by all Money screens, styled like the rest of the app (outlined cards, navy accent). */

val PositiveColor @Composable get() = if (MaterialTheme.colorScheme.background.luminanceIsDark()) Color(0xFF4ADE80) else Color(0xFF15803D)
val NegativeColor @Composable get() = MaterialTheme.colorScheme.error
val EstimateColor @Composable get() = if (MaterialTheme.colorScheme.background.luminanceIsDark()) Color(0xFFFACC15) else Color(0xFFA16207)

private fun Color.luminanceIsDark() = (0.299 * red + 0.587 * green + 0.114 * blue) < 0.5

@Composable
fun FinCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    val inner: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
    if (onClick != null) OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = colors, content = inner)
    else OutlinedCard(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = colors, content = inner)
}

@Composable
fun SectionHeader(title: String, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

/** Label on the left, amount on the right. */
@Composable
fun AmountRow(label: String, amount: Long?, modifier: Modifier = Modifier, color: Color = Color.Unspecified, bold: Boolean = false, estimate: Boolean = false, suffix: String? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (estimate) EstimateTag()
        Text(
            (amount?.let { Money.format(it) } ?: "—") + (suffix ?: ""),
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
            color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color,
        )
    }
}

@Composable
fun TextRow(label: String, value: String?, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.45f))
        Text(value ?: "—", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.55f))
    }
}

/** Marks a figure as a calculation, not a bank-confirmed value. */
@Composable
fun EstimateTag(text: String = "Est.") {
    Text(
        text, style = MaterialTheme.typography.labelSmall, color = EstimateColor,
        modifier = Modifier.padding(end = 6.dp).clip(RoundedCornerShape(6.dp)).background(EstimateColor.copy(alpha = 0.12f)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun StatusChip(text: String, color: Color) {
    Text(
        text, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = 0.12f)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun eventStatusColor(s: EventStatus): Color = when (s) {
    EventStatus.COMPLETED -> PositiveColor
    EventStatus.OVERDUE -> NegativeColor
    EventStatus.PENDING -> EstimateColor
    EventStatus.EXPECTED -> MaterialTheme.colorScheme.primary
}

@Composable
fun EmptyState(text: String, icon: ImageVector = Icons.Filled.Inbox) {
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(40.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Horizontal share bar (reports, utilization). */
@Composable
fun ShareBar(fraction: Float, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(color))
    }
}

@Composable
fun IconBadge(icon: ImageVector, color: Color = MaterialTheme.colorScheme.primary) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
    }
}

/** Standard editor dialog with a scrollable form. */
@Composable
fun EditorDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    saveLabel: String = "Save",
    extraAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp), content = content) },
        confirmButton = { Button(onClick = onSave, enabled = saveEnabled) { Text(saveLabel) } },
        dismissButton = {
            Row {
                extraAction?.invoke()
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String = "Confirm", destructive: Boolean = false, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors = if (destructive) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors(),
            ) { Text(confirm) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun TextInput(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, singleLine: Boolean = true, supporting: String? = null, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value, onChange, label = { Text(label) }, singleLine = singleLine, modifier = modifier.fillMaxWidth(),
        supportingText = supporting?.let { { Text(it) } }, keyboardOptions = KeyboardOptions(keyboardType = keyboard),
    )
}

/** Rupee input; keeps only digits and one decimal point with up to 2 decimals. */
@Composable
fun AmountInput(value: String, onChange: (String) -> Unit, label: String = "Amount (₹)", modifier: Modifier = Modifier, supporting: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            if (filtered.count { it == '.' } <= 1 && filtered.substringAfter('.', "").length <= 2 && filtered.length <= 14) onChange(filtered)
        },
        label = { Text(label) }, singleLine = true, prefix = { Text("₹") }, modifier = modifier.fillMaxWidth(),
        supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}

@Composable
fun NumberInput(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, decimals: Boolean = false, supporting: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val f = raw.filter { it.isDigit() || (decimals && it == '.') }
            if (f.count { it == '.' } <= 1 && f.length <= 8) onChange(f)
        },
        label = { Text(label) }, singleLine = true, modifier = modifier.fillMaxWidth(),
        supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimals) KeyboardType.Decimal else KeyboardType.Number),
    )
}

/** Read-only field that opens a date picker. Value is ISO yyyy-MM-dd. */
@Composable
fun DateInput(value: String?, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, allowClear: Boolean = false, onClear: () -> Unit = {}) {
    var open by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value?.let { Dates.show(it) } ?: "", onValueChange = {}, readOnly = true, label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.CalendarMonth, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        Box(Modifier.matchParentSize().clickable { open = true })
    }
    if (open) {
        val initial = Dates.parse(value) ?: LocalDate.now()
        val state = rememberDatePickerState(initialSelectedDateMillis = initial.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()) }
                    open = false
                }) { Text("OK") }
            },
            dismissButton = {
                Row {
                    if (allowClear) TextButton(onClick = { onClear(); open = false }) { Text("Clear") }
                    TextButton(onClick = { open = false }) { Text("Cancel") }
                }
            },
        ) { DatePicker(state) }
    }
}

/** Dropdown selector; [options] are (value, label). A null value means "none". */
@Composable
fun <T> Selector(
    label: String,
    selected: T?,
    options: List<Pair<T, String>>,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    allowNone: Boolean = false,
    noneLabel: String = "None",
    supporting: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = options.firstOrNull { it.first == selected }?.second ?: if (selected == null && allowNone) noneLabel else "",
            onValueChange = {}, readOnly = true, label = { Text(label) }, singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            supportingText = supporting?.let { { Text(it) } },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (allowNone) DropdownMenuItem(text = { Text(noneLabel) }, onClick = { onSelect(null); expanded = false })
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis) }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}

@Composable
fun SwitchLine(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Switch(checked, onChange)
    }
}

@Composable
fun <T> ChipRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (v, l) -> FilterChip(selected = v == selected, onClick = { onSelect(v) }, label = { Text(l) }) }
    }
}

/**
 * Warns when debiting [debit] from [accountId] would take its calculated balance below zero — usually a sign the
 * payment happened before the account's opening balance was entered, so it shouldn't be deducted again.
 */
@Composable
fun NegativeBalanceWarning(s: FinanceSnapshot, accountId: String?, debit: Long) {
    val account = accountId?.let { s.accountById[it] } ?: return
    val balance = remember(s, accountId) { Ledger.accountBalance(account, s.transactions) }
    val after = balance - debit
    if (debit <= 0 || after >= 0) return
    Text(
        "${account.name} would go negative (${Money.format(after)}). If this was paid before you entered the account's balance, " +
            "choose \"Already paid\" instead so it isn't deducted twice.",
        style = MaterialTheme.typography.bodySmall, color = NegativeColor,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(NegativeColor.copy(alpha = 0.08f)).padding(8.dp),
    )
}

/** Parses a rupee text field to paise (null when empty or invalid). */
fun String.paise(): Long? = Money.parse(this)
fun Long?.input(): String = this?.let { Money.toInput(it) } ?: ""
