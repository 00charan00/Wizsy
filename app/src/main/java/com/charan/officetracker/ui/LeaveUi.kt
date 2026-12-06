package com.charan.officetracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.charan.officetracker.data.LeaveType
import com.charan.officetracker.data.label
import com.charan.officetracker.ui.theme.LocalStatusColors

/** Remaining annual / sick / casual leave for a year, with progress bars. */
@Composable
fun LeaveBalanceCard(summary: LeaveSummary, onEdit: () -> Unit, modifier: Modifier = Modifier, title: String = "Leave balance ${summary.year}") {
    val c = LocalStatusColors.current
    DashboardCard(
        title, modifier,
        action = { IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit leave balance") } },
    ) {
        if (summary.allowance == null) {
            Text("How many annual, sick and casual leaves do you have in ${summary.year}?", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onEdit) { Icon(Icons.Filled.BeachAccess, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Set leave balance") }
        }
        LeaveType.entries.forEach { type ->
            val allowed = summary.allowed(type)
            val used = summary.used(type)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    Text(type.label(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(
                        if (allowed == null) "$used used" else "${allowed - used} left · $used of $allowed used",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (allowed != null && used > allowed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (allowed != null) {
                    val fraction = if (allowed == 0) (if (used > 0) 1f else 0f) else (used.toFloat() / allowed).coerceIn(0f, 1f)
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).clip(RoundedCornerShape(4.dp)).background(c.leave))
                    }
                }
            }
        }
        if (summary.untyped > 0) {
            Text(
                "${summary.untyped} older leave day(s) have no type — tap them in the calendar to set one.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun LeaveAllowanceDialog(summary: LeaveSummary, onDismiss: () -> Unit, onSave: (annual: Int, sick: Int, casual: Int) -> Unit) {
    var annual by remember { mutableStateOf(summary.allowance?.annual?.toString() ?: "") }
    var sick by remember { mutableStateOf(summary.allowance?.sick?.toString() ?: "") }
    var casual by remember { mutableStateOf(summary.allowance?.casual?.toString() ?: "") }
    val values = listOf(annual, sick, casual).map { it.toIntOrNull() }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.BeachAccess, null) },
        title = { Text("Leave for ${summary.year}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("How many days of each leave do you get this year? Marking a leave reduces its balance.")
                LeaveField("Annual leave", annual) { annual = it }
                LeaveField("Sick leave", sick) { sick = it }
                LeaveField("Casual leave", casual) { casual = it }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(values[0] ?: 0, values[1] ?: 0, values[2] ?: 0) },
                enabled = values.any { it != null },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Later") } },
    )
}

@Composable
private fun LeaveField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit).take(3)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
