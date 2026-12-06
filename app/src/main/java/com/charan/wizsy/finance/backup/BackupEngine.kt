package com.charan.wizsy.finance.backup

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.withTransaction
import com.charan.wizsy.data.*
import com.charan.wizsy.finance.data.FinanceDatabase
import com.charan.wizsy.finance.data.FinanceSettingsRepository
import com.charan.wizsy.finance.domain.Ledger
import com.charan.wizsy.finance.domain.FinanceSnapshot
import com.charan.wizsy.finance.model.AuditEntity
import com.charan.wizsy.finance.security.SecretStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

/** A backup file in the chosen folder. */
data class BackupFile(val uri: Uri, val name: String, val sizeBytes: Long, val modifiedMillis: Long)

/** One record that exists on the phone and in the backup with different content (merge restore). */
data class MergeConflict(val table: String, val id: String, val summary: String)

data class RestoreReport(val restored: Int, val skipped: Int, val conflicts: List<MergeConflict>, val warnings: List<String>)

/**
 * Creates, verifies and restores full-application JSON backups (office tracking + personal finance + settings).
 * Never deletes the existing database, never overwrites an existing backup file, and always writes a safety
 * backup of the current state before a restore changes anything.
 */
class BackupEngine(private val context: Context) {
    private val office = TrackerDatabase.get(context)
    private val finance = FinanceDatabase.get(context)
    private val secrets = SecretStore(context)

    val appVersion: String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "?"

    // ---------------------------------------------------------------- passphrase (recovery key)

    fun hasPassphrase(): Boolean = secrets.contains(SecretStore.BACKUP_PASSPHRASE)

    /**
     * Stored Keystore-wrapped only so scheduled backups can run unattended. The user must keep their own copy:
     * it is the only way to open the backup on another phone.
     */
    fun setPassphrase(passphrase: CharArray?) {
        if (passphrase == null || passphrase.isEmpty()) secrets.remove(SecretStore.BACKUP_PASSPHRASE)
        else secrets.put(SecretStore.BACKUP_PASSPHRASE, String(passphrase).toByteArray(Charsets.UTF_8))
    }

    private fun storedPassphrase(): CharArray? =
        runCatching { secrets.get(SecretStore.BACKUP_PASSPHRASE) }.getOrNull()?.let { String(it, Charsets.UTF_8).toCharArray() }

    // ---------------------------------------------------------------- export

    suspend fun collect(): BackupData {
        val (o, f) = collectModules()
        return BackupData(
            office = o,
            finance = f,
            appSettings = SettingsRepository(context).exportJson(),
            financeSettings = FinanceSettingsRepository(context).exportJson(),
        )
    }

    /** All office + finance records (no settings). Also used by device sync. */
    suspend fun collectModules(): Pair<OfficeModule, FinanceModule> = withContext(Dispatchers.IO) {
        val o = office.dao()
        val f = finance.dao()
        OfficeModule(o.allDaysOnce(), o.allTargetsOnce(), o.allowancesOnce(), o.allFriendsOnce(), o.allFriendDaysOnce()) to
            FinanceModule(
                accounts = f.allAccounts(), transactions = f.allTransactions(), categories = f.allCategories(), categoryRules = f.allRules(),
                smsTransactions = f.allSms(), creditCards = f.allCards(), cardStatements = f.allStatements(),
                scheduledPayments = f.allScheduled(), scheduledOccurrences = f.allOccurrences(), recurringDeposits = f.allRds(),
                rdInstallments = f.allRdInstallments(), fixedDeposits = f.allFds(), fdPayouts = f.allFdPayouts(),
                providentFund = f.allPfAccounts(), pfEntries = f.allPfEntries(), manualAssetsLiabilities = f.allManualItems(),
                netWorthHistory = f.allSnapshots(), reconciliations = f.allReconciliations(), auditHistory = f.allAudit(),
                savedCalculations = f.allSavedCalculations(),
            )
    }

    suspend fun encodeCurrent(encrypt: Boolean = true): Pair<String, BackupData> {
        val data = collect()
        val pass = if (encrypt) storedPassphrase() else null
        val text = withContext(Dispatchers.Default) {
            BackupCodec.encode(data, appVersion, TrackerDatabase.SCHEMA_VERSION, FinanceDatabase.VERSION,
                OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), pass)
        }
        return text to data
    }

    /**
     * Writes a full backup to [uri], then reads it back and verifies checksum + counts before reporting success.
     * Returns the size in bytes.
     */
    suspend fun writeVerified(uri: Uri): Long {
        val (text, data) = encodeCurrent()
        withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw BackupException("Can't open the file for writing")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
        }
        val back = readText(uri)
        val reopened = withContext(Dispatchers.Default) { BackupCodec.open(back, storedPassphrase()) }
        if (reopened.counts() != data.counts()) throw BackupException("Verification failed: record counts differ after writing.")
        return back.toByteArray(Charsets.UTF_8).size.toLong()
    }

    /** Creates a new, uniquely named file in the SAF folder [tree] and writes a verified backup into it. */
    suspend fun backupToFolder(tree: Uri, prefix: String): BackupFile {
        val stamp = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"))
        val name = "$prefix$stamp.json"
        val doc = withContext(Dispatchers.IO) {
            val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            DocumentsContract.createDocument(context.contentResolver, parent, "application/json", name)
        } ?: throw BackupException("Couldn't create a file in the backup folder (was access removed?)")
        val size = try {
            writeVerified(doc)
        } catch (e: Exception) {
            // Remove only the incomplete new file; older backups are untouched.
            runCatching { DocumentsContract.deleteDocument(context.contentResolver, doc) }
            throw e
        }
        return BackupFile(doc, name, size, System.currentTimeMillis())
    }

    /** Safety copy before restore / migration: backup folder if available, else app-specific external storage. */
    suspend fun safetyBackup(): String {
        val folder = SettingsRepository(context).settings.first().autoBackupFolder
        if (folder != null) {
            runCatching { return backupToFolder(Uri.parse(folder), SAFETY_PREFIX).name }
        }
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "safety-backups").apply { mkdirs() }
        val file = File(dir, "$SAFETY_PREFIX${OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"))}.json")
        val (text, _) = encodeCurrent()
        withContext(Dispatchers.IO) { file.writeText(text, Charsets.UTF_8) }
        BackupCodec.open(file.readText(Charsets.UTF_8), storedPassphrase())
        return file.absolutePath
    }

    /**
     * Rolling copy of everything taken just before a device sync changes this device, overwritten each time.
     * Written only when a backup passphrase is set, because the finance data must never be stored unencrypted.
     */
    suspend fun preSyncSnapshot() {
        if (!hasPassphrase()) return
        val (text, _) = encodeCurrent(encrypt = true)
        withContext(Dispatchers.IO) {
            File(File(context.noBackupFilesDir, "sync").apply { mkdirs() }, "pre-sync-backup.json").writeText(text, Charsets.UTF_8)
        }
    }

    // ---------------------------------------------------------------- folder management

    suspend fun listBackups(tree: Uri): List<BackupFile> = withContext(Dispatchers.IO) {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val out = mutableListOf<BackupFile>()
        context.contentResolver.query(
            children,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED),
            null, null, null,
        )?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(1) ?: continue
                if (!name.endsWith(".json") || ALL_PREFIXES.none { name.startsWith(it) }) continue
                out += BackupFile(DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)), name, c.getLong(2), c.getLong(3))
            }
        }
        out.sortedByDescending { it.modifiedMillis }
    }

    suspend fun delete(file: BackupFile) = withContext(Dispatchers.IO) {
        DocumentsContract.deleteDocument(context.contentResolver, file.uri)
    }

    /**
     * Keeps the newest [keep] automatic backups. Older ones are deleted only when [keep] newer backups exist and
     * the newest one has been fully verified (checksum + counts); otherwise nothing is deleted.
     */
    suspend fun prune(tree: Uri, keep: Int) {
        // Newest first by date: names differ only in prefix and timestamp, so compare the timestamp part.
        val autos = listBackups(tree).filter { f -> AUTO_PREFIXES.any { f.name.startsWith(it) } }
            .sortedByDescending { f -> f.name.removePrefix(AUTO_PREFIXES.first { f.name.startsWith(it) }) }
        if (autos.size <= keep) return
        val newest = autos.first()
        val ok = runCatching { BackupCodec.open(readText(newest.uri), storedPassphrase()) }.isSuccess
        if (!ok) return
        val kept = autos.take(keep)
        val keptReadable = kept.all { f -> runCatching { BackupCodec.inspect(readText(f.uri), TrackerDatabase.SCHEMA_VERSION, FinanceDatabase.VERSION) }.isSuccess }
        if (!keptReadable) return
        autos.drop(keep).forEach { runCatching { delete(it) } }
    }

    suspend fun readText(uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: throw BackupException("Can't open file")
    }

    // ---------------------------------------------------------------- restore

    fun inspect(text: String): BackupInfo = BackupCodec.inspect(text, TrackerDatabase.SCHEMA_VERSION, FinanceDatabase.VERSION)

    /** Fully validates and decodes a backup (legacy office-only formats are upgraded on the fly). */
    fun open(text: String, passphrase: CharArray?): BackupData {
        val info = inspect(text)
        info.incompatibleReason?.let { throw BackupException(it) }
        if (info.legacy) return legacyToData(text)
        return BackupCodec.open(text, passphrase)
    }

    /** Formats 1–2 (office only). Reuses the existing parser that already understands both. */
    private fun legacyToData(text: String): BackupData {
        val json = org.json.JSONObject(text)
        val days = BackupManager.parseDays(json.optJSONArray("days"))
        val targets = json.optJSONArray("targets")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.getJSONObject(i).let { o -> o.optString("month").takeIf { it.matches(Regex("\\d{4}-\\d{2}")) }?.let { MonthTargetEntity(it, o.optInt("days")) } } }
        } ?: emptyList()
        val allowances = json.optJSONArray("leaveAllowances")?.let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONObject(i).let { LeaveAllowanceEntity(it.optInt("year"), it.optInt("annual"), it.optInt("sick"), it.optInt("casual")) } }
        } ?: emptyList()
        val profile = json.optJSONObject("profile")
        val app = kotlinx.serialization.json.buildJsonObject {
            if (profile != null && profile.optString("name").isNotBlank()) {
                fun s(key: String, v: String) = put(key, kotlinx.serialization.json.buildJsonObject { put("t", kotlinx.serialization.json.JsonPrimitive("s")); put("v", kotlinx.serialization.json.JsonPrimitive(v)) })
                s("profile_name", profile.optString("name")); s("profile_company", profile.optString("company")); s("profile_role", profile.optString("role"))
            }
        }
        return BackupData(OfficeModule(days = days, monthTargets = targets, leaveAllowances = allowances), com.charan.wizsy.finance.backup.FinanceModule(),
            app, kotlinx.serialization.json.JsonObject(emptyMap()))
    }

    /**
     * Full restore: replace everything with the backup. Callers must have shown the confirmation screen and run
     * [safetyBackup] first. For legacy (office-only) backups, finance data is left untouched.
     */
    suspend fun restoreFull(data: BackupData, officeOnly: Boolean): RestoreReport {
        replaceOffice(data.office)
        if (!officeOnly) {
            replaceFinance(data.finance, "FULL_RESTORE", "${data.counts().values.sum()} records")
            FinanceSettingsRepository(context).importJson(data.financeSettings)
        }
        SettingsRepository(context).importJson(data.appSettings)
        return RestoreReport(data.counts().values.sum(), 0, emptyList(), validate(data))
    }

    /** Replaces all office tables in one transaction. */
    suspend fun replaceOffice(m: OfficeModule) {
        val o = office.dao()
        office.withTransaction {
            o.deleteAllDays(); o.deleteAllTargets(); o.deleteAllAllowances(); o.deleteAllFriendDays(); o.deleteAllFriends()
            o.upsertDays(m.days); o.upsertTargets(m.monthTargets); o.upsertAllowances(m.leaveAllowances)
            o.upsertFriends(m.friends); o.upsertFriendDays(m.friendDays)
        }
    }

    /**
     * Replaces all finance tables in one transaction (settings untouched). [action] is added to the audit log;
     * device sync passes null so both devices end with identical tables.
     */
    suspend fun replaceFinance(d: FinanceModule, action: String?, details: String = "") {
        val f = finance.dao()
        run {
            finance.withTransaction {
                f.clearAccounts(); f.clearTransactions(); f.clearCategories(); f.clearRules(); f.clearSms(); f.clearCards(); f.clearStatements()
                f.clearScheduled(); f.clearOccurrences(); f.clearRds(); f.clearRdInstallments(); f.clearFds(); f.clearFdPayouts(); f.clearPfAccounts()
                f.clearPfEntries(); f.clearManualItems(); f.clearSnapshots(); f.clearReconciliations(); f.clearAudit(); f.clearSavedCalculations()
                f.upsertAccounts(d.accounts); f.upsertTransactions(d.transactions); f.upsertCategories(d.categories); f.upsertRules(d.categoryRules)
                f.upsertSmsList(d.smsTransactions); f.upsertCards(d.creditCards); f.upsertStatements(d.cardStatements); f.upsertScheduledList(d.scheduledPayments)
                f.upsertOccurrences(d.scheduledOccurrences); f.upsertRds(d.recurringDeposits); f.upsertRdInstallments(d.rdInstallments)
                f.upsertFds(d.fixedDeposits); f.upsertFdPayouts(d.fdPayouts); f.upsertPfAccounts(d.providentFund); f.upsertPfEntries(d.pfEntries)
                f.upsertManualItems(d.manualAssetsLiabilities); f.upsertSnapshots(d.netWorthHistory); f.upsertReconciliations(d.reconciliations)
                f.upsertAuditList(d.auditHistory); f.upsertSavedCalculations(d.savedCalculations)
                if (action != null) f.insertAudit(AuditEntity(entity = "backup", entityId = "restore", action = action, details = details))
            }
        }
    }

    /**
     * Merge restore: inserts records whose stable id is not on this phone. Records present in both with different
     * content are kept as they are on the phone and returned as conflicts for review ([applyConflicts]).
     */
    suspend fun restoreMerge(data: BackupData): RestoreReport {
        val tables = tables(data)
        var restored = 0
        var skipped = 0
        val conflicts = mutableListOf<MergeConflict>()
        office.withTransaction {
            finance.withTransaction {
                tables.forEach { t ->
                    val r = t.merge()
                    restored += r.first; skipped += r.second; conflicts += r.third
                }
                finance.dao().insertAudit(AuditEntity(entity = "backup", entityId = "restore", action = "MERGE_RESTORE", details = "$restored added, ${conflicts.size} conflicts"))
            }
        }
        return RestoreReport(restored, skipped, conflicts, validate(data))
    }

    /** Replaces the selected conflicting records on the phone with their backup versions. */
    suspend fun applyConflicts(data: BackupData, selected: List<MergeConflict>) {
        val byTable = selected.groupBy { it.table }
        office.withTransaction {
            finance.withTransaction {
                tables(data).forEach { t -> byTable[t.name]?.let { list -> t.takeBackup(list.map { it.id }.toSet()) } }
                finance.dao().insertAudit(AuditEntity(entity = "backup", entityId = "restore", action = "CONFLICTS_RESOLVED", details = "${selected.size} taken from backup"))
            }
        }
    }

    /** Post-restore consistency checks: broken links and recomputed balances. */
    private suspend fun validate(data: BackupData): List<String> {
        val f = finance.dao()
        val warnings = mutableListOf<String>()
        val accounts = f.allAccounts().map { it.id }.toSet()
        val cards = f.allCards().map { it.id }.toSet()
        val txns = f.allTransactions()
        val orphans = txns.count { (it.accountId != null && it.accountId !in accounts) || (it.toAccountId != null && it.toAccountId !in accounts) || (it.cardId != null && it.cardId !in cards) }
        if (orphans > 0) warnings += "$orphans transactions point to an account or card that no longer exists."
        val bad = txns.count { it.amount <= 0 }
        if (bad > 0) warnings += "$bad transactions have a zero or negative amount."
        val snapshot = FinanceSnapshot(accounts = f.allAccounts(), transactions = txns, cards = f.allCards())
        snapshot.accounts.forEach { a ->
            val balance = Ledger.accountBalance(a, txns)
            val lastRecon = f.allReconciliations().filter { it.targetId == a.id }.maxByOrNull { it.date }
            if (lastRecon != null && lastRecon.adjustmentTxnId == null && lastRecon.date >= java.time.LocalDate.now().minusDays(1).toString() && lastRecon.reported != balance) {
                warnings += "${a.name}: recalculated balance differs from the last bank-reported balance."
            }
        }
        if (data.office.days.isEmpty() && data.finance.transactions.isEmpty()) warnings += "The backup contained no office days or transactions."
        return warnings
    }

    /** Generic merge helper per table, keyed by each record's stable id. */
    private class Table<T>(
        val name: String,
        val incoming: List<T>,
        val key: (T) -> String,
        val label: (T) -> String,
        val current: suspend () -> List<T>,
        val write: suspend (List<T>) -> Unit,
    ) {
        suspend fun merge(): Triple<Int, Int, List<MergeConflict>> {
            val existing = current().associateBy(key)
            val toInsert = mutableListOf<T>()
            val conflicts = mutableListOf<MergeConflict>()
            var same = 0
            incoming.forEach { item ->
                val mine = existing[key(item)]
                when {
                    mine == null -> toInsert += item
                    mine == item -> same++
                    else -> conflicts += MergeConflict(name, key(item), label(item))
                }
            }
            if (toInsert.isNotEmpty()) write(toInsert)
            return Triple(toInsert.size, same, conflicts)
        }

        suspend fun takeBackup(ids: Set<String>) = write(incoming.filter { key(it) in ids })
    }

    private fun tables(d: BackupData): List<Table<*>> {
        val o = office.dao()
        val f = finance.dao()
        val fm = d.finance
        return listOf(
            Table("Office days", d.office.days, { it.date }, { "Day ${it.date}" }, { o.allDaysOnce() }, { o.upsertDays(it) }),
            Table("Monthly targets", d.office.monthTargets, { it.yearMonth }, { "Target ${it.yearMonth}" }, { o.allTargetsOnce() }, { o.upsertTargets(it) }),
            Table("Leave allowances", d.office.leaveAllowances, { it.year.toString() }, { "Leave ${it.year}" }, { o.allowancesOnce() }, { o.upsertAllowances(it) }),
            Table("Friends", d.office.friends, { it.shareId }, { it.name }, { o.allFriendsOnce() }, { o.upsertFriends(it) }),
            Table("Friend days", d.office.friendDays, { it.shareId + "|" + it.date }, { it.date }, { o.allFriendDaysOnce() }, { o.upsertFriendDays(it) }),
            Table("Accounts", fm.accounts, { it.id }, { it.name }, { f.allAccounts() }, { f.upsertAccounts(it) }),
            Table("Transactions", fm.transactions, { it.id }, { "${it.date} ${it.merchant ?: it.type} ${com.charan.wizsy.finance.domain.Money.format(it.amount)}" }, { f.allTransactions() }, { f.upsertTransactions(it) }),
            Table("Categories", fm.categories, { it.id }, { it.name }, { f.allCategories() }, { f.upsertCategories(it) }),
            Table("Category rules", fm.categoryRules, { it.id }, { it.pattern }, { f.allRules() }, { f.upsertRules(it) }),
            Table("SMS", fm.smsTransactions, { it.id }, { it.sender }, { f.allSms() }, { f.upsertSmsList(it) }),
            Table("Credit cards", fm.creditCards, { it.id }, { it.name }, { f.allCards() }, { f.upsertCards(it) }),
            Table("Card statements", fm.cardStatements, { it.id }, { it.statementDate }, { f.allStatements() }, { f.upsertStatements(it) }),
            Table("Scheduled payments", fm.scheduledPayments, { it.id }, { it.name }, { f.allScheduled() }, { f.upsertScheduledList(it) }),
            Table("Schedule history", fm.scheduledOccurrences, { it.id }, { it.dueDate }, { f.allOccurrences() }, { f.upsertOccurrences(it) }),
            Table("Recurring deposits", fm.recurringDeposits, { it.id }, { it.name }, { f.allRds() }, { f.upsertRds(it) }),
            Table("RD installments", fm.rdInstallments, { it.id }, { "#${it.installmentNo} ${it.dueDate}" }, { f.allRdInstallments() }, { f.upsertRdInstallments(it) }),
            Table("Fixed deposits", fm.fixedDeposits, { it.id }, { it.name }, { f.allFds() }, { f.upsertFds(it) }),
            Table("FD payouts", fm.fdPayouts, { it.id }, { it.date }, { f.allFdPayouts() }, { f.upsertFdPayouts(it) }),
            Table("PF accounts", fm.providentFund, { it.id }, { it.employer }, { f.allPfAccounts() }, { f.upsertPfAccounts(it) }),
            Table("PF entries", fm.pfEntries, { it.id }, { "${it.month} ${it.kind}" }, { f.allPfEntries() }, { f.upsertPfEntries(it) }),
            Table("Assets & liabilities", fm.manualAssetsLiabilities, { it.id }, { it.name }, { f.allManualItems() }, { f.upsertManualItems(it) }),
            Table("Net worth history", fm.netWorthHistory, { it.yearMonth }, { it.yearMonth }, { f.allSnapshots() }, { f.upsertSnapshots(it) }),
            Table("Reconciliations", fm.reconciliations, { it.id }, { it.date }, { f.allReconciliations() }, { f.upsertReconciliations(it) }),
            Table("Audit history", fm.auditHistory, { it.id }, { it.action }, { f.allAudit() }, { f.upsertAuditList(it) }),
            Table("Saved calculations", fm.savedCalculations, { it.id }, { it.name }, { f.allSavedCalculations() }, { f.upsertSavedCalculations(it) }),
        )
    }

    companion object {
        const val AUTO_PREFIX = "wizsy-auto-"
        const val MANUAL_PREFIX = "wizsy-backup-"
        const val SAFETY_PREFIX = "wizsy-safety-"

        /** Names used before the app was renamed to Wizsy; those files are still listed, restorable and pruned. */
        private const val LEGACY_AUTO_PREFIX = "office-days-auto-"
        private val AUTO_PREFIXES = listOf(AUTO_PREFIX, LEGACY_AUTO_PREFIX)
        private val ALL_PREFIXES = listOf(AUTO_PREFIX, MANUAL_PREFIX, SAFETY_PREFIX, LEGACY_AUTO_PREFIX, "office-days-backup-", "office-days-safety-")
    }
}
