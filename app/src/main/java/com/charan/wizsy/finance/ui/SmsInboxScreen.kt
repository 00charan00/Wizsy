package com.charan.wizsy.finance.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charan.wizsy.finance.data.ConfirmResult
import com.charan.wizsy.finance.domain.*
import com.charan.wizsy.finance.model.*
import com.charan.wizsy.finance.sms.SmsInboxScanner
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun SmsInboxScreen(vm: FinanceViewModel, s: FinanceSnapshot, nav: (Section) -> Unit) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    var tick by remember { mutableIntStateOf(0) }
    val canReceive = remember(tick) { SmsInboxScanner.hasReceivePermission(context) }
    val canRead = remember(tick) { SmsInboxScanner.hasReadPermission(context) }
    var tab by remember { mutableIntStateOf(0) }
    var reviewing by remember { mutableStateOf<SmsEntity?>(null) }
    var manual by remember { mutableStateOf(false) }
    var selecting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    var confirmIgnore by remember { mutableStateOf<Set<String>?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        tick++
        val granted = result[Manifest.permission.RECEIVE_SMS] == true
        vm.updateSettings { it.copy(smsEnabled = granted) }
        if (result[Manifest.permission.READ_SMS] == true) vm.scanInbox()
        if (!granted) vm.say("SMS permission not granted. You can still add transactions manually.")
    }

    val pending = s.pendingSms
    val processed = s.sms.filter { it.status != SmsStatus.PENDING.name }
    // Drop selections that are no longer pending (confirmed elsewhere, or ignored).
    val pendingIds = remember(pending) { pending.map { it.id }.toSet() }
    LaunchedEffect(pendingIds) {
        selected = selected intersect pendingIds
        if (pendingIds.isEmpty()) selecting = false
    }

    LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            FinCard {
                val active = settings.smsEnabled && canReceive
                if (!active) {
                    SectionHeader("Automatic SMS detection")
                    Text("Bank SMS are read and parsed only on this phone — nothing is uploaded. OTPs, promotions, failed payments and balance enquiries are ignored. " +
                        "Detected transactions wait here until you confirm them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                when {
                    active -> {
                        SwitchLine("Detect bank SMS", true, { vm.updateSettings { s -> s.copy(smsEnabled = false) } }, "Parsed only on this phone. Nothing counts until you confirm.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { if (canRead) vm.scanInbox() else launcher.launch(arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)) }) {
                                Text("Scan last 60 days")
                            }
                            TextButton(onClick = { manual = true }) { Text("Add manually") }
                        }
                    }
                    settings.smsEnabled && !canReceive -> {
                        Text("SMS permission was removed, so new messages aren't being detected.", color = NegativeColor, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { launcher.launch(arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)) }) { Text("Grant again") }
                    }
                    else -> Button(onClick = { launcher.launch(arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)) }) { Text("Enable SMS detection") }
                }
                if (!active) TextButton(onClick = { manual = true }) { Text("Add a transaction manually") }
            }
        }
        item {
            TabRow(selectedTabIndex = tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text("To review (${pending.size})") })
                Tab(tab == 1, { tab = 1; selecting = false; selected = emptySet() }, text = { Text("Processed (${processed.size})") })
            }
        }
        // Bulk actions for the review queue.
        if (tab == 0 && pending.size > 1) item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selecting) {
                    Checkbox(
                        checked = selected.size == pending.size,
                        onCheckedChange = { all -> selected = if (all) pendingIds else emptySet() },
                    )
                    Text("${selected.size} selected", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { selecting = false; selected = emptySet() }) { Text("Cancel") }
                    Button(onClick = { confirmIgnore = selected }, enabled = selected.isNotEmpty()) { Text("Ignore") }
                } else {
                    Text("Not relevant?", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { selecting = true }) { Text("Select") }
                    TextButton(onClick = { confirmIgnore = pendingIds }) { Text("Ignore all") }
                }
            }
        }
        val list = if (tab == 0) pending else processed
        if (list.isEmpty()) item { EmptyState(if (tab == 0) "Nothing to review." else "No processed messages yet.", Icons.Filled.Sms) }
        items(list, key = { it.id }) { sms ->
            val bulk = selecting && tab == 0
            SmsCard(
                sms, s, vm,
                onReview = { reviewing = sms },
                selection = if (bulk) (sms.id in selected) else null,
                onToggle = { selected = if (sms.id in selected) selected - sms.id else selected + sms.id },
            )
        }
        item { TextButton(onClick = { nav(Section.CATEGORIES) }) { Text("Categorisation rules") } }
    }

    reviewing?.let { sms -> SmsReviewDialog(sms, s, vm, onDone = { reviewing = null }) }
    confirmIgnore?.let { ids ->
        ConfirmDialog(
            title = "Ignore ${ids.size} message${if (ids.size == 1) "" else "s"}?",
            text = "They won't be added to your transactions or balances. You can bring any of them back from the Processed tab.",
            confirm = "Ignore",
            onDismiss = { confirmIgnore = null },
            onConfirm = {
                vm.run { val n = ignoreSmsBulk(ids); vm.say("$n message${if (n == 1) "" else "s"} ignored") }
                selecting = false; selected = emptySet()
            },
        )
    }
    if (manual) {
        TxnEditorDialog(s, "Add transaction", com.charan.wizsy.finance.data.TxnInput(TxnType.EXPENSE, Direction.OUT, 0, java.time.LocalDate.now().toString(),
            accountId = s.accounts.firstOrNull()?.id), onDismiss = { manual = false }, onSave = { vm.run("Saved") { saveTransaction(it) }; manual = false })
    }
}

private val timeFmt = DateTimeFormatter.ofPattern("d MMM, h:mm a")

@Composable
private fun SmsCard(sms: SmsEntity, s: FinanceSnapshot, vm: FinanceViewModel, onReview: () -> Unit, selection: Boolean? = null, onToggle: () -> Unit = {}) {
    val status = enumOr(sms.status, SmsStatus.PENDING)
    FinCard(onClick = when { selection != null -> onToggle; status == SmsStatus.PENDING -> onReview; else -> null }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selection != null) Checkbox(checked = selection, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(
                    "${if (sms.direction == Direction.IN.name) "Credit" else "Debit"} · ${sms.amount?.let { Money.format(it) } ?: "—"}",
                    fontWeight = FontWeight.SemiBold, color = if (sms.direction == Direction.IN.name) PositiveColor else MaterialTheme.colorScheme.onSurface,
                )
                Text("${sms.sender} · ${Instant.ofEpochMilli(sms.receivedAt).atZone(ZoneId.systemDefault()).format(timeFmt)}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusChip(status.name.lowercase().replaceFirstChar { it.uppercase() }, when (status) {
                SmsStatus.PENDING -> EstimateColor; SmsStatus.CONFIRMED -> PositiveColor; else -> MaterialTheme.colorScheme.outline
            })
        }
        ExtractedFields(sms, s)
        if (status == SmsStatus.PENDING && selection == null) {
            val missing = vm.repo.missingFields(sms).filter { it != "Purpose" }
            if (missing.isNotEmpty()) Text("Missing: ${missing.joinToString()}", style = MaterialTheme.typography.bodySmall, color = EstimateColor)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onReview) { Text("Review & confirm") }
                TextButton(onClick = { vm.run("Ignored") { ignoreSms(sms.id) } }) { Text("Ignore") }
            }
        } else if (status == SmsStatus.IGNORED) {
            TextButton(onClick = { vm.run("Moved back to review") { restoreSmsToPending(sms.id) } }) { Text("Review again") }
        }
    }
}

@Composable
private fun ExtractedFields(sms: SmsEntity, s: FinanceSnapshot) {
    val account = sms.matchedAccountId?.let { s.accountById[it]?.name }
    val card = sms.matchedCardId?.let { s.cardById[it]?.name }
    TextRow("Account", account ?: card ?: listOfNotNull(sms.bankName, sms.accountSuffix?.let { "A/c ••$it" }, sms.cardSuffix?.let { "Card ••$it" }).joinToString(" ").ifBlank { null }
        ?.let { "$it (not matched)" })
    TextRow("Date", sms.txnDate?.let { Dates.show(it) + (sms.txnTime?.let { t -> " $t" } ?: "") })
    TextRow("Merchant / recipient", sms.merchant ?: sms.counterparty)
    sms.paymentMethod?.let { TextRow("Method", enumOr(it, PaymentMethod.UPI).label) }
    (sms.upiRef ?: sms.reference)?.let { TextRow("Reference", it) }
    sms.narration?.let { TextRow("Narration", it) }
    sms.availableBalance?.let { TextRow("Available balance", Money.format(it)) }
    TextRow("Suggested", listOfNotNull(enumOr(sms.suggestedType, TxnType.EXPENSE).label, sms.suggestedCategoryId?.let { s.categoryById[it]?.name }).joinToString(" · "))
    Text(sms.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline, maxLines = 3)
}

@Composable
private fun SmsReviewDialog(sms: SmsEntity, s: FinanceSnapshot, vm: FinanceViewModel, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val form = remember(sms.id) { TxnFormState(vm.repo.inputFromSms(sms)) }
    val missing = remember(sms.id) { vm.repo.missingFields(sms) }
    var makeRule by remember { mutableStateOf(false) }
    EditorDialog(
        title = "Confirm transaction",
        onDismiss = onDone,
        saveLabel = "Confirm",
        saveEnabled = form.toInput() != null,
        onSave = {
            val input = form.toInput() ?: return@EditorDialog
            val pattern = (form.merchant.ifBlank { null } ?: sms.merchant)?.trim()
            val rule = if (makeRule && pattern != null && (input.categoryId != null)) CategoryRuleEntity(pattern = pattern, categoryId = input.categoryId) else null
            scope.launch {
                runCatching { vm.repo.confirmSms(sms.id, input, rule) }
                    .onSuccess { r ->
                        vm.say(when (r) {
                            is ConfirmResult.Duplicate -> "Already recorded — marked as duplicate, nothing posted twice."
                            is ConfirmResult.Posted -> r.balanceMismatch?.let { "Saved. Bank-reported balance differs from the calculated balance by ${Money.format(it, sign = true)} — reconcile in Accounts." }
                                ?: "Saved and balances updated."
                        })
                        onDone()
                    }
                    .onFailure { vm.say(it.message ?: "Couldn't save") }
            }
        },
    ) {
        Text(sms.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (missing.size > 1) Text("Please complete: ${missing.joinToString()}", style = MaterialTheme.typography.bodySmall, color = EstimateColor)
        TxnFormFields(form, s, missing)
        if (sms.merchant != null || form.merchant.isNotBlank()) SwitchLine("Remember this category for \"${form.merchant.ifBlank { sms.merchant }}\"", makeRule, { makeRule = it })
    }
}
