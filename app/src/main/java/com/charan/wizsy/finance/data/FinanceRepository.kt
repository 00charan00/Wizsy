package com.charan.wizsy.finance.data

import android.content.Context
import androidx.room.withTransaction
import com.charan.wizsy.finance.domain.*
import com.charan.wizsy.finance.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.security.MessageDigest
import java.time.LocalDate
import java.time.YearMonth

/** Values the user confirms on the SMS review screen (or a manual entry form). */
data class TxnInput(
    val type: TxnType,
    val direction: Direction,
    val amount: Long,
    val date: String,
    val time: String? = null,
    val accountId: String? = null,
    val toAccountId: String? = null,
    val cardId: String? = null,
    val rdId: String? = null,
    val fdId: String? = null,
    val categoryId: String? = null,
    val merchant: String? = null,
    val description: String? = null,
    val reference: String? = null,
    val notes: String? = null,
    val linkedTxnId: String? = null,
    val scheduledPaymentId: String? = null,
)

/** Result of confirming an SMS. */
sealed interface ConfirmResult {
    data class Posted(val transactionId: String, val balanceMismatch: Long?) : ConfirmResult
    data class Duplicate(val existingId: String) : ConfirmResult
}

/**
 * All finance writes go through here so every change is validated, applied atomically, linked to the
 * right deposit / card / schedule record and written to the audit log.
 */
class FinanceRepository(context: Context) {
    private val db = FinanceDatabase.get(context)
    private val dao = db.dao()
    private val settings = FinanceSettingsRepository(context)

    @Suppress("UNCHECKED_CAST")
    val snapshot: Flow<FinanceSnapshot> = combine(
        listOf(
            dao.accounts(), dao.transactions(), dao.categories(), dao.rules(), dao.sms(), dao.cards(), dao.statements(),
            dao.scheduled(), dao.occurrences(), dao.rds(), dao.rdInstallments(), dao.fds(), dao.fdPayouts(), dao.pfAccounts(),
            dao.pfEntries(), dao.manualItems(), dao.snapshots(), dao.reconciliations(), dao.savedCalculations(), dao.recentAudit(),
        )
    ) { a ->
        FinanceSnapshot(
            accounts = a[0] as List<AccountEntity>, transactions = a[1] as List<TransactionEntity>,
            categories = a[2] as List<CategoryEntity>, rules = a[3] as List<CategoryRuleEntity>, sms = a[4] as List<SmsEntity>,
            cards = a[5] as List<CreditCardEntity>, statements = a[6] as List<CardStatementEntity>,
            scheduled = a[7] as List<ScheduledPaymentEntity>, occurrences = a[8] as List<ScheduledOccurrenceEntity>,
            rds = a[9] as List<RecurringDepositEntity>, rdInstallments = a[10] as List<RdInstallmentEntity>,
            fds = a[11] as List<FixedDepositEntity>, fdPayouts = a[12] as List<FdPayoutEntity>,
            pfAccounts = a[13] as List<PfAccountEntity>, pfEntries = a[14] as List<PfEntryEntity>,
            manualItems = a[15] as List<ManualItemEntity>, snapshots = a[16] as List<NetWorthSnapshotEntity>,
            reconciliations = a[17] as List<ReconciliationEntity>, savedCalculations = a[18] as List<SavedCalculationEntity>,
            audit = a[19] as List<AuditEntity>,
        )
    }

    private suspend fun audit(entity: String, id: String, action: String, details: String = "") =
        dao.insertAudit(AuditEntity(entity = entity, entityId = id, action = action, details = details))

    // ------------------------------------------------------------------ defaults

    /** Seeds default categories, starter rules and a cash wallet on first use. Never overwrites user edits. */
    suspend fun ensureDefaults() = db.withTransaction {
        if (dao.allCategories().isEmpty()) {
            dao.upsertCategories(DefaultCategories.all)
            DefaultCategories.starterRules.forEach { dao.upsertRule(it) }
            audit("category", "defaults", "SEED", "Default categories and rules")
        }
        if (dao.allAccounts().none { it.type == AccountType.CASH.name }) {
            val cash = AccountEntity(name = "Cash in hand", type = AccountType.CASH.name, openingDate = LocalDate.now().toString())
            dao.upsertAccount(cash)
            audit("account", cash.id, "CREATE", "Cash wallet")
        }
    }

    // ------------------------------------------------------------------ accounts & transactions

    suspend fun saveAccount(account: AccountEntity) {
        require(account.name.isNotBlank()) { "Account name is required" }
        dao.upsertAccount(account.copy(updatedAt = System.currentTimeMillis()))
        audit("account", account.id, "SAVE", "${account.name} opening ${Money.format(account.openingBalance)}")
    }

    fun validate(input: TxnInput) {
        require(input.amount > 0) { "Amount must be more than zero" }
        require(Dates.parse(input.date) != null) { "Enter a valid date" }
        when (input.type) {
            TxnType.INTERNAL_TRANSFER -> {
                require(input.accountId != null && input.toAccountId != null) { "Choose both accounts for a transfer" }
                require(input.accountId != input.toAccountId) { "Choose two different accounts" }
            }
            TxnType.CREDIT_CARD_PAYMENT -> require(input.cardId != null) { "Choose the credit card" }
            else -> require(input.accountId != null || input.cardId != null || input.rdId != null || input.fdId != null) { "Choose an account or card" }
        }
    }

    private fun TxnInput.toEntity(id: String = newId(), source: TxnSource, smsId: String? = null, createdAt: Long = System.currentTimeMillis()) =
        TransactionEntity(
            id = id, date = date, time = time, amount = amount, type = type.name,
            direction = when (type) {
                // Fixed directions keep the accounting rules unambiguous.
                TxnType.INCOME, TxnType.INTEREST_CREDIT, TxnType.REFUND, TxnType.REVERSAL -> Direction.IN.name
                TxnType.EXPENSE, TxnType.INTERNAL_TRANSFER, TxnType.CREDIT_CARD_PAYMENT -> Direction.OUT.name
                else -> direction.name
            },
            accountId = accountId, toAccountId = toAccountId.takeIf { type == TxnType.INTERNAL_TRANSFER },
            cardId = cardId, rdId = rdId, fdId = fdId,
            categoryId = categoryId.takeIf { type in setOf(TxnType.EXPENSE, TxnType.INCOME, TxnType.REFUND, TxnType.REVERSAL, TxnType.INTEREST_CREDIT) },
            merchant = merchant?.trim()?.ifBlank { null }, description = description?.trim()?.ifBlank { null },
            source = source.name, reference = reference?.trim()?.ifBlank { null }, notes = notes?.trim()?.ifBlank { null },
            linkedTxnId = linkedTxnId, scheduledPaymentId = scheduledPaymentId, smsId = smsId,
            createdAt = createdAt, updatedAt = System.currentTimeMillis(),
        )

    /** Manual entry or edit. Returns the transaction id. */
    suspend fun saveTransaction(input: TxnInput, existing: TransactionEntity? = null): String {
        validate(input)
        return db.withTransaction {
            val entity = input.toEntity(
                id = existing?.id ?: newId(),
                source = existing?.source?.let { enumOr(it, TxnSource.MANUAL) } ?: TxnSource.MANUAL,
                smsId = existing?.smsId,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            )
            if (existing != null) unlinkSideEffects(existing)
            // An edit must not settle the same scheduled payment a second time.
            post(entity, settleSchedule = existing?.scheduledPaymentId != entity.scheduledPaymentId)
            audit("transaction", entity.id, if (existing == null) "CREATE" else "UPDATE", describe(entity))
            entity.id
        }
    }

    suspend fun deleteTransaction(txn: TransactionEntity) = db.withTransaction {
        unlinkSideEffects(txn)
        dao.deleteTransaction(txn)
        // The SMS goes back to the review queue rather than silently vanishing.
        txn.smsId?.let { id -> dao.smsById(id)?.let { dao.upsertSms(it.copy(status = SmsStatus.PENDING.name, transactionId = null, processedAt = null)) } }
        audit("transaction", txn.id, "DELETE", describe(txn))
    }

    private fun describe(t: TransactionEntity) = "${t.type} ${t.direction} ${Money.format(t.amount)} on ${t.date}" + (t.merchant?.let { " · $it" } ?: "")

    /** Writes the transaction and the records it settles (RD installment, FD payout, schedule occurrence). */
    private suspend fun post(t: TransactionEntity, settleSchedule: Boolean = true) {
        dao.upsertTransaction(t)
        if (t.rdId != null && t.type == TxnType.INVESTMENT.name && t.direction == Direction.OUT.name) {
            val due = dao.installmentsFor(t.rdId).filter { it.status == InstallmentStatus.DUE.name }
            // Prefer the installment due in the same month, else the oldest unpaid one.
            val target = due.firstOrNull { it.dueDate.take(7) == t.date.take(7) } ?: due.firstOrNull()
            target?.let { dao.upsertRdInstallment(it.copy(status = InstallmentStatus.PAID.name, paidDate = t.date, transactionId = t.id)) }
        }
        if (t.fdId != null && t.type == TxnType.INTEREST_CREDIT.name && t.accountId != null) {
            dao.upsertFdPayout(FdPayoutEntity(fdId = t.fdId, date = t.date, amount = t.amount, kind = FdPayoutKind.INTEREST.name, transactionId = t.id))
        }
        if (settleSchedule) t.scheduledPaymentId?.let { pid -> dao.scheduledById(pid)?.let { settleSchedule(it, t.date, t.id) } }
    }

    /** Undo what [post] linked, before an edit or delete (payout rows are derived and re-created on re-post). */
    private suspend fun unlinkSideEffects(t: TransactionEntity) {
        dao.installmentsByTxn(t.id).forEach { dao.upsertRdInstallment(it.copy(status = InstallmentStatus.DUE.name, paidDate = null, transactionId = null)) }
        dao.deletePayoutsByTxn(t.id)
    }

    // ------------------------------------------------------------------ SMS pipeline

    /**
     * Stages 1–3: detect, extract, store as PENDING. Returns the stored SMS or null if it isn't a transaction
     * or was already imported. Pending rows never change balances.
     */
    suspend fun ingestSms(sender: String, body: String, receivedAt: Long): SmsEntity? {
        val hash = sha256("$sender|$body|${receivedAt / 60_000}")
        if (dao.smsHashCount(hash) > 0) return null
        val parsed = (SmsParser.parse(sender, body) as? SmsResult.Transaction)?.parsed ?: return null
        val accounts = dao.allAccounts()
        val cards = dao.allCards()
        val account = parsed.accountSuffix?.let { suffix -> uniqueMatch(accounts.filter { it.type != AccountType.CASH.name }) { it.maskedNumber.matchesSuffix(suffix) } }
        val card = parsed.cardSuffix?.let { suffix -> uniqueMatch(cards) { it.maskedNumber.matchesSuffix(suffix) } }
        val rd = parsed.counterpartyNumber?.takeIf { parsed.counterpartyType == "RD" }?.let { n -> dao.allRds().firstOrNull { it.accountNumber.isNotBlank() && (it.accountNumber.endsWith(n) || n.endsWith(it.accountNumber)) } }
        val fd = parsed.counterpartyNumber?.takeIf { parsed.counterpartyType == "FD" || parsed.counterpartyType == "TD" }?.let { n -> dao.allFds().firstOrNull { it.accountNumber.isNotBlank() && (it.accountNumber.endsWith(n) || n.endsWith(it.accountNumber)) } }
        val ownCounterparty = parsed.counterpartyNumber?.takeIf { parsed.counterpartyType == "SB" || parsed.counterpartyType == "CA" }
            ?.let { n -> accounts.firstOrNull { it.maskedNumber.length >= 2 && n.endsWith(it.maskedNumber) } }

        var type = parsed.suggestedType()
        if (ownCounterparty != null && ownCounterparty.id != account?.id) type = TxnType.INTERNAL_TRANSFER
        if (parsed.isSalary && parsed.direction == Direction.IN && type == TxnType.INCOME) type = TxnType.INCOME

        val text = listOfNotNull(parsed.merchant, parsed.narration, body).joinToString(" ")
        val rule = dao.allRules().firstOrNull { it.pattern.isNotBlank() && text.contains(it.pattern, ignoreCase = true) }
        rule?.txnType?.let { t -> enumOr<TxnType>(t, type).let { if (type != TxnType.INTERNAL_TRANSFER) type = it } }
        val category = rule?.categoryId ?: when {
            parsed.isSalary && parsed.direction == Direction.IN -> DefaultCategories.SALARY
            type == TxnType.INTEREST_CREDIT -> DefaultCategories.INTEREST
            type == TxnType.REFUND -> DefaultCategories.REFUND
            else -> null // Never invent a category.
        }

        val sms = SmsEntity(
            hash = hash, sender = sender, body = body, receivedAt = receivedAt,
            bankName = parsed.bankName, accountSuffix = parsed.accountSuffix, cardSuffix = parsed.cardSuffix, product = parsed.product?.name,
            amount = parsed.amount, direction = parsed.direction.name, txnDate = parsed.date?.toString(), txnTime = parsed.time,
            merchant = parsed.merchant, paymentMethod = parsed.paymentMethod?.name, upiRef = parsed.upiRef, reference = parsed.reference,
            narration = parsed.narration, availableBalance = parsed.availableBalance, counterparty = parsed.counterparty,
            isRefund = parsed.isRefund, isReversal = parsed.isReversal, suggestedType = type.name, suggestedCategoryId = category,
            matchedAccountId = account?.id,
            matchedToAccountId = ownCounterparty?.id?.takeIf { type == TxnType.INTERNAL_TRANSFER },
            matchedCardId = card?.id, matchedRdId = rd?.id, matchedFdId = fd?.id,
        )
        // Same bank reference + amount already posted (e.g. imported from inbox scan and live) → duplicate.
        val duplicate = parsed.reference?.let { dao.transactionsByReference(it, parsed.amount).firstOrNull() }
        if (dao.insertSms(if (duplicate != null) sms.copy(status = SmsStatus.DUPLICATE.name, transactionId = duplicate.id) else sms) == -1L) return null
        audit("sms", sms.id, "DETECTED", "${parsed.direction} ${Money.format(parsed.amount)} from ${sender}")

        // Trusted rules can confirm automatically, but only when nothing needs the user's input.
        if (duplicate == null && rule?.trusted == true && settings.current().autoConfirmTrusted && category != null &&
            (account != null || card != null) && type !in setOf(TxnType.INTERNAL_TRANSFER, TxnType.INVESTMENT, TxnType.CREDIT_CARD_PAYMENT)
        ) {
            runCatching { confirmSms(sms.id, inputFromSms(sms, type, category, account?.id, card?.id), auto = true) }
        }
        return dao.smsById(sms.id)
    }

    /** Pre-filled review values for a pending SMS (also used for trusted auto-confirmation). */
    fun inputFromSms(sms: SmsEntity, type: TxnType = enumOr(sms.suggestedType, TxnType.EXPENSE), categoryId: String? = sms.suggestedCategoryId,
                     accountId: String? = sms.matchedAccountId, cardId: String? = sms.matchedCardId): TxnInput = TxnInput(
        type = type,
        direction = enumOr(sms.direction, Direction.OUT),
        amount = sms.amount ?: 0,
        date = sms.txnDate ?: java.time.Instant.ofEpochMilli(sms.receivedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString(),
        time = sms.txnTime,
        accountId = accountId.takeIf { sms.product != Product.CREDIT_CARD.name || type == TxnType.CREDIT_CARD_PAYMENT },
        toAccountId = sms.matchedToAccountId,
        cardId = cardId,
        rdId = sms.matchedRdId, fdId = sms.matchedFdId,
        categoryId = categoryId,
        merchant = sms.merchant ?: sms.counterparty,
        reference = sms.upiRef ?: sms.reference,
        description = sms.narration,
    )

    /** Fields the review screen must ask for — only those the SMS did not give confidently. */
    fun missingFields(sms: SmsEntity): List<String> = buildList {
        val type = enumOr(sms.suggestedType, TxnType.EXPENSE)
        if (sms.matchedAccountId == null && sms.matchedCardId == null) add("Account")
        if (sms.suggestedCategoryId == null && type in setOf(TxnType.EXPENSE, TxnType.INCOME)) add("Category")
        if (sms.merchant == null && sms.counterparty == null) add("Merchant / recipient")
        if (sms.txnDate == null) add("Date (using SMS received time)")
        add("Purpose")
    }

    /** Stage 5: only now does the transaction affect balances and reports. */
    suspend fun confirmSms(smsId: String, input: TxnInput, createRule: CategoryRuleEntity? = null, auto: Boolean = false): ConfirmResult {
        validate(input)
        return db.withTransaction {
            val sms = dao.smsById(smsId) ?: error("SMS not found")
            check(sms.status == SmsStatus.PENDING.name) { "This SMS was already processed" }
            // Card bill payment seen from both the bank side and the card side → post it once.
            if (input.type == TxnType.CREDIT_CARD_PAYMENT) {
                val d = LocalDate.parse(input.date)
                dao.similarTransactions(input.type.name, input.amount, d.minusDays(4).toString(), d.plusDays(4).toString())
                    .firstOrNull { it.cardId == input.cardId }?.let { existing ->
                        dao.upsertSms(sms.copy(status = SmsStatus.DUPLICATE.name, transactionId = existing.id, processedAt = System.currentTimeMillis()))
                        audit("sms", sms.id, "DUPLICATE", "Matches card payment ${existing.id}")
                        return@withTransaction ConfirmResult.Duplicate(existing.id)
                    }
            }
            input.reference?.let { ref ->
                dao.transactionsByReference(ref, input.amount).firstOrNull()?.let { existing ->
                    dao.upsertSms(sms.copy(status = SmsStatus.DUPLICATE.name, transactionId = existing.id, processedAt = System.currentTimeMillis()))
                    return@withTransaction ConfirmResult.Duplicate(existing.id)
                }
            }
            val txn = input.toEntity(source = TxnSource.SMS, smsId = sms.id)
            post(txn)
            // Money coming back from an RD / FD: everything above the principal is interest income.
            if (txn.type == TxnType.INVESTMENT.name && txn.direction == Direction.IN.name) {
                txn.rdId?.let { closeRdInternal(it, txn.amount, txn.date, premature = false, penaltyRate = null) }
                txn.fdId?.let { fdId -> dao.fd(fdId)?.let { fd -> recordFdInterestPortion(fd, txn.amount, txn.date); dao.upsertFd(fd.copy(status = DepositStatus.MATURED.name, closedDate = txn.date, actualMaturityAmount = txn.amount, updatedAt = System.currentTimeMillis())) } }
            }
            dao.upsertSms(sms.copy(status = SmsStatus.CONFIRMED.name, transactionId = txn.id, processedAt = System.currentTimeMillis()))
            createRule?.let { dao.upsertRule(it) }
            audit("sms", sms.id, if (auto) "AUTO_CONFIRMED" else "CONFIRMED", describe(txn))

            // Reconcile with the balance the bank reported in the SMS.
            var mismatch: Long? = null
            val accountId = txn.accountId
            if (sms.availableBalance != null && accountId != null) {
                dao.allAccounts().firstOrNull { it.id == accountId }?.let { acc ->
                    val calculated = Ledger.accountBalance(acc, dao.allTransactions())
                    dao.upsertReconciliation(ReconciliationEntity(targetType = ReconTarget.ACCOUNT.name, targetId = acc.id, date = txn.date, reported = sms.availableBalance, calculated = calculated, source = "SMS"))
                    if (calculated != sms.availableBalance) mismatch = sms.availableBalance - calculated
                }
            }
            ConfirmResult.Posted(txn.id, mismatch)
        }
    }

    suspend fun ignoreSms(smsId: String) {
        dao.smsById(smsId)?.let { dao.upsertSms(it.copy(status = SmsStatus.IGNORED.name, processedAt = System.currentTimeMillis())) }
        audit("sms", smsId, "IGNORED")
    }

    /** Ignores several pending messages at once (bulk action in the SMS inbox). Returns how many were ignored. */
    suspend fun ignoreSmsBulk(smsIds: Collection<String>): Int = db.withTransaction {
        val now = System.currentTimeMillis()
        var count = 0
        smsIds.forEach { id ->
            dao.smsById(id)?.takeIf { it.status == SmsStatus.PENDING.name }?.let {
                dao.upsertSms(it.copy(status = SmsStatus.IGNORED.name, processedAt = now)); count++
            }
        }
        if (count > 0) audit("sms", "bulk", "IGNORED", "$count messages")
        count
    }

    suspend fun restoreSmsToPending(smsId: String) {
        dao.smsById(smsId)?.takeIf { it.transactionId == null }?.let { dao.upsertSms(it.copy(status = SmsStatus.PENDING.name, processedAt = null)) }
    }

    // ------------------------------------------------------------------ categories & rules

    suspend fun saveCategory(name: String, kind: CategoryKind) {
        require(name.isNotBlank()) { "Name is required" }
        val c = CategoryEntity(id = newId(), name = name.trim(), kind = kind.name)
        dao.upsertCategory(c); audit("category", c.id, "CREATE", c.name)
    }

    suspend fun archiveCategory(c: CategoryEntity, archived: Boolean) = dao.upsertCategory(c.copy(archived = archived))

    suspend fun saveRule(rule: CategoryRuleEntity) {
        require(rule.pattern.isNotBlank()) { "Enter the text to match" }
        dao.upsertRule(rule.copy(pattern = rule.pattern.trim())); audit("rule", rule.id, "SAVE", rule.pattern)
    }

    suspend fun deleteRule(rule: CategoryRuleEntity) { dao.deleteRule(rule); audit("rule", rule.id, "DELETE", rule.pattern) }

    // ------------------------------------------------------------------ credit cards

    suspend fun saveCard(card: CreditCardEntity) {
        require(card.name.isNotBlank()) { "Card name is required" }
        require(card.maskedNumber.all(Char::isDigit) && card.maskedNumber.length <= 4) { "Enter only the last 4 digits" }
        dao.upsertCard(card.copy(updatedAt = System.currentTimeMillis())); audit("card", card.id, "SAVE", card.name)
    }

    suspend fun saveStatement(s: CardStatementEntity) { dao.upsertStatement(s); audit("statement", s.id, "SAVE", "${Money.format(s.totalDue)} due ${s.dueDate}") }
    suspend fun deleteStatement(s: CardStatementEntity) { dao.deleteStatement(s); audit("statement", s.id, "DELETE") }

    // ------------------------------------------------------------------ scheduled payments

    suspend fun saveScheduled(p: ScheduledPaymentEntity) {
        require(p.name.isNotBlank() && p.amount > 0) { "Name and amount are required" }
        dao.upsertScheduled(p.copy(updatedAt = System.currentTimeMillis())); audit("scheduled", p.id, "SAVE", p.name)
    }

    /** Records the actual payment (balance changes only now) and moves the schedule to the next due date. */
    suspend fun markScheduledPaid(p: ScheduledPaymentEntity, amount: Long, date: String, accountId: String?, cardId: String?) {
        val kind = enumOr(p.kind, ScheduleKind.EXPENSE)
        val input = TxnInput(
            type = when (kind) {
                ScheduleKind.INCOME -> TxnType.INCOME
                ScheduleKind.CARD_BILL -> TxnType.CREDIT_CARD_PAYMENT
                ScheduleKind.TRANSFER -> TxnType.INTERNAL_TRANSFER
                ScheduleKind.EXPENSE -> TxnType.EXPENSE
            },
            direction = if (kind == ScheduleKind.INCOME) Direction.IN else Direction.OUT,
            amount = amount, date = date, accountId = accountId, cardId = cardId, toAccountId = p.toAccountId,
            categoryId = p.categoryId, merchant = p.name, scheduledPaymentId = p.id,
        )
        saveTransaction(input)
    }

    private suspend fun settleSchedule(p: ScheduledPaymentEntity, actualDate: String, txnId: String?) {
        dao.upsertOccurrence(ScheduledOccurrenceEntity(paymentId = p.id, dueDate = p.nextDueDate, status = OccurrenceStatus.PAID.name, actualDate = actualDate, transactionId = txnId))
        advanceSchedule(p)
    }

    private suspend fun advanceSchedule(p: ScheduledPaymentEntity) {
        val next = Ledger.advance(LocalDate.parse(p.nextDueDate), enumOr(p.frequency, Frequency.MONTHLY), LocalDate.parse(p.startDate))
        val end = Dates.parse(p.endDate)
        dao.upsertScheduled(
            if (next == null || (end != null && next.isAfter(end))) p.copy(status = ScheduleStatus.COMPLETED.name, updatedAt = System.currentTimeMillis())
            else p.copy(nextDueDate = next.toString(), updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun skipScheduled(p: ScheduledPaymentEntity, missed: Boolean = false) = db.withTransaction {
        dao.upsertOccurrence(ScheduledOccurrenceEntity(paymentId = p.id, dueDate = p.nextDueDate, status = if (missed) OccurrenceStatus.MISSED.name else OccurrenceStatus.SKIPPED.name))
        advanceSchedule(p)
        audit("scheduled", p.id, if (missed) "MISSED" else "SKIPPED", p.nextDueDate)
    }

    suspend fun setScheduleStatus(p: ScheduledPaymentEntity, status: ScheduleStatus) {
        dao.upsertScheduled(p.copy(status = status.name, updatedAt = System.currentTimeMillis())); audit("scheduled", p.id, status.name)
    }

    // ------------------------------------------------------------------ recurring deposits

    suspend fun saveRd(rd: RecurringDepositEntity, isNew: Boolean, past: PastInstallments = PastInstallments.LEAVE_DUE) = db.withTransaction {
        require(rd.name.isNotBlank() && rd.monthlyInstallment > 0 && rd.tenureMonths > 0) { "Name, installment and tenure are required" }
        val start = LocalDate.parse(rd.startDate)
        val fixed = rd.copy(maturityDate = start.plusMonths(rd.tenureMonths.toLong()).toString(), updatedAt = System.currentTimeMillis())
        dao.upsertRd(fixed)
        // (Re)build the schedule for unpaid installments; paid history is never touched.
        val paid = dao.installmentsFor(rd.id).filter { it.status != InstallmentStatus.DUE.name }.map { it.installmentNo }.toSet()
        dao.deleteDueInstallments(rd.id)
        dao.upsertRdInstallmentList((1..rd.tenureMonths).filter { it !in paid }.map { n ->
            RdInstallmentEntity(rdId = rd.id, installmentNo = n, dueDate = start.plusMonths((n - 1).toLong()).toString(), amount = rd.monthlyInstallment)
        })
        audit("rd", rd.id, if (isNew) "CREATE" else "UPDATE", "${rd.name} ${Money.format(rd.monthlyInstallment)} × ${rd.tenureMonths}")
        settlePastRdInstallments(fixed, past)
    }

    /**
     * Installments due on or before [today] that are still unpaid — typically ones paid before the user started the app.
     * [PastInstallments.ALREADY_PAID] marks them paid without touching any balance (the money already left the account
     * before its opening balance was entered); [PastInstallments.DEDUCT_FROM_ACCOUNT] records investment debits from the
     * linked account, which can take it below zero.
     */
    suspend fun settlePastRdInstallments(rd: RecurringDepositEntity, mode: PastInstallments, today: LocalDate = LocalDate.now()) = db.withTransaction {
        if (mode == PastInstallments.LEAVE_DUE) return@withTransaction
        val due = dao.installmentsFor(rd.id).filter { it.status == InstallmentStatus.DUE.name && it.dueDate <= today.toString() }
        val account = rd.linkedAccountId.takeIf { mode == PastInstallments.DEDUCT_FROM_ACCOUNT }
        due.forEach { i ->
            if (account == null) {
                dao.upsertRdInstallment(i.copy(status = InstallmentStatus.PAID.name, paidDate = i.dueDate))
            } else {
                val txn = TransactionEntity(date = i.dueDate, amount = i.amount, type = TxnType.INVESTMENT.name, direction = Direction.OUT.name,
                    accountId = account, rdId = rd.id, description = "${rd.name} installment #${i.installmentNo}", source = TxnSource.SYSTEM.name)
                dao.upsertTransaction(txn)
                dao.upsertRdInstallment(i.copy(status = InstallmentStatus.PAID.name, paidDate = i.dueDate, transactionId = txn.id))
            }
        }
        if (due.isNotEmpty()) audit("rd", rd.id, "PAST_INSTALLMENTS_${mode.name}", "${due.size} installments")
    }

    /** Pays an installment from the linked account (creates an INVESTMENT transaction — not an expense). */
    suspend fun payRdInstallment(rd: RecurringDepositEntity, installment: RdInstallmentEntity, date: String, accountId: String?) {
        if (accountId == null) {
            // Paid outside tracked accounts: just mark it.
            dao.upsertRdInstallment(installment.copy(status = InstallmentStatus.PAID.name, paidDate = date))
            audit("rd", rd.id, "INSTALLMENT_PAID", "#${installment.installmentNo}")
            return
        }
        db.withTransaction {
            val txn = TransactionEntity(date = date, amount = installment.amount, type = TxnType.INVESTMENT.name, direction = Direction.OUT.name,
                accountId = accountId, rdId = rd.id, description = "${rd.name} installment #${installment.installmentNo}", source = TxnSource.SYSTEM.name)
            dao.upsertTransaction(txn)
            dao.upsertRdInstallment(installment.copy(status = InstallmentStatus.PAID.name, paidDate = date, transactionId = txn.id))
            audit("rd", rd.id, "INSTALLMENT_PAID", "#${installment.installmentNo} txn ${txn.id}")
        }
    }

    suspend fun setInstallmentStatus(i: RdInstallmentEntity, status: InstallmentStatus) {
        require(i.transactionId == null) { "Delete the linked transaction first" }
        dao.upsertRdInstallment(i.copy(status = status.name, paidDate = if (status == InstallmentStatus.PAID) LocalDate.now().toString() else null))
        audit("rd", i.rdId, "INSTALLMENT_${status.name}", "#${i.installmentNo}")
    }

    /** Maturity or premature closure: [received] goes to [accountId]; anything above principal paid is interest income. */
    suspend fun closeRd(rd: RecurringDepositEntity, received: Long, date: String, accountId: String?, premature: Boolean, penaltyRate: Double?) = db.withTransaction {
        if (accountId != null) {
            dao.upsertTransaction(TransactionEntity(date = date, amount = received, type = TxnType.INVESTMENT.name, direction = Direction.IN.name,
                accountId = accountId, rdId = rd.id, description = "${rd.name} ${if (premature) "closed" else "matured"}", source = TxnSource.SYSTEM.name))
        }
        closeRdInternal(rd.id, received, date, premature, penaltyRate)
    }

    private suspend fun closeRdInternal(rdId: String, received: Long, date: String, premature: Boolean, penaltyRate: Double?) {
        val rd = dao.rd(rdId) ?: return
        val principal = dao.installmentsFor(rdId).filter { it.status == InstallmentStatus.PAID.name }.sumOf { it.amount }
        val interest = received - principal
        if (interest > 0) {
            dao.upsertTransaction(TransactionEntity(date = date, amount = interest, type = TxnType.INTEREST_CREDIT.name, direction = Direction.IN.name,
                rdId = rdId, categoryId = DefaultCategories.INTEREST, description = "${rd.name} interest (bank-confirmed)", source = TxnSource.SYSTEM.name))
        }
        dao.upsertRd(rd.copy(status = (if (premature) DepositStatus.CLOSED_PREMATURE else DepositStatus.MATURED).name, closedDate = date,
            actualMaturityAmount = received, penaltyRate = penaltyRate, updatedAt = System.currentTimeMillis()))
        audit("rd", rdId, if (premature) "CLOSED_PREMATURE" else "MATURED", "Received ${Money.format(received)}, principal ${Money.format(principal)}")
    }

    // ------------------------------------------------------------------ fixed deposits

    /** New FD; when [fromAccountId] is set the principal is moved out of that account as an INVESTMENT. */
    suspend fun saveFd(fd: FixedDepositEntity, isNew: Boolean, fromAccountId: String?) = db.withTransaction {
        require(fd.name.isNotBlank() && fd.principal > 0) { "Name and principal are required" }
        require(fd.maturityDate > fd.startDate) { "Maturity must be after the start date" }
        dao.upsertFd(fd.copy(updatedAt = System.currentTimeMillis()))
        if (isNew && fromAccountId != null) {
            dao.upsertTransaction(TransactionEntity(date = fd.startDate, amount = fd.principal, type = TxnType.INVESTMENT.name, direction = Direction.OUT.name,
                accountId = fromAccountId, fdId = fd.id, description = "${fd.name} opened", source = TxnSource.SYSTEM.name))
        }
        audit("fd", fd.id, if (isNew) "CREATE" else "UPDATE", "${fd.name} ${Money.format(fd.principal)} @ ${fd.interestRate}%")
    }

    suspend fun recordFdInterest(fd: FixedDepositEntity, amount: Long, date: String, accountId: String?) {
        saveTransaction(TxnInput(TxnType.INTEREST_CREDIT, Direction.IN, amount, date, accountId = accountId, fdId = fd.id,
            categoryId = DefaultCategories.INTEREST, description = "${fd.name} interest payout"))
        if (accountId == null) dao.upsertFdPayout(FdPayoutEntity(fdId = fd.id, date = date, amount = amount, kind = FdPayoutKind.INTEREST.name))
    }

    private suspend fun recordFdInterestPortion(fd: FixedDepositEntity, received: Long, date: String) {
        val interest = received - fd.principal
        if (interest > 0) {
            dao.upsertTransaction(TransactionEntity(date = date, amount = interest, type = TxnType.INTEREST_CREDIT.name, direction = Direction.IN.name,
                fdId = fd.id, categoryId = DefaultCategories.INTEREST, description = "${fd.name} interest (bank-confirmed)", source = TxnSource.SYSTEM.name))
        }
        dao.upsertFdPayout(FdPayoutEntity(fdId = fd.id, date = date, amount = received, kind = FdPayoutKind.MATURITY.name))
    }

    /**
     * Maturity / premature closure / renewal, applied only after the user confirms.
     * [received] = what the bank paid out in total; [renewPrincipal] = amount put into the new FD (0 = no renewal).
     * Interest (received − principal) is income; received − renewPrincipal is credited to [accountId].
     */
    suspend fun closeFd(
        fd: FixedDepositEntity, received: Long, date: String, accountId: String?, premature: Boolean, penaltyRate: Double?,
        renewPrincipal: Long, renewRate: Double, renewMaturity: String?,
    ): String? = db.withTransaction {
        require(renewPrincipal <= received) { "Renewal amount can't be more than the amount received" }
        recordFdInterestPortion(fd, received, date)
        val toAccount = received - renewPrincipal
        if (toAccount > 0) {
            require(accountId != null) { "Choose the account that received the money" }
            dao.upsertTransaction(TransactionEntity(date = date, amount = toAccount, type = TxnType.INVESTMENT.name, direction = Direction.IN.name,
                accountId = accountId, fdId = fd.id, description = "${fd.name} ${if (premature) "closed" else "matured"}", source = TxnSource.SYSTEM.name))
        }
        var newId: String? = null
        if (renewPrincipal > 0 && renewMaturity != null) {
            val renewed = fd.copy(id = newId(), principal = renewPrincipal, interestRate = renewRate, startDate = date, maturityDate = renewMaturity,
                status = DepositStatus.ACTIVE.name, previousFdId = fd.id, closedDate = null, actualMaturityAmount = null, penaltyRate = null,
                createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
            require(renewed.maturityDate > renewed.startDate) { "New maturity must be after $date" }
            dao.upsertFd(renewed)
            newId = renewed.id
            audit("fd", renewed.id, "RENEWED_FROM", fd.id)
        }
        dao.upsertFd(fd.copy(status = when {
            newId != null -> DepositStatus.RENEWED
            premature -> DepositStatus.CLOSED_PREMATURE
            else -> DepositStatus.MATURED
        }.name, closedDate = date, actualMaturityAmount = received, penaltyRate = penaltyRate, updatedAt = System.currentTimeMillis()))
        audit("fd", fd.id, if (premature) "CLOSED_PREMATURE" else "MATURED", "Received ${Money.format(received)}; renewed ${Money.format(renewPrincipal)}")
        newId
    }

    // ------------------------------------------------------------------ provident fund

    suspend fun savePf(pf: PfAccountEntity, isNew: Boolean) {
        require(pf.employer.isNotBlank()) { "Employer is required" }
        dao.upsertPfAccount(pf.copy(updatedAt = System.currentTimeMillis())); audit("pf", pf.id, if (isNew) "CREATE" else "UPDATE", pf.employer)
    }

    suspend fun savePfEntry(e: PfEntryEntity) { dao.upsertPfEntry(e); audit("pf_entry", e.id, "SAVE", "${e.kind} ${e.month}") }
    suspend fun deletePfEntry(e: PfEntryEntity) { dao.deletePfEntry(e); audit("pf_entry", e.id, "DELETE", "${e.kind} ${e.month}") }

    /** Expected contribution for [month] from the current basic + DA; confirmed (or corrected) later from the passbook. */
    suspend fun generateExpectedPf(pf: PfAccountEntity, month: YearMonth): PfEntryEntity? {
        val existing = dao.allPfEntries().any { it.pfId == pf.id && it.month == month.toString() && it.kind == PfEntryKind.CONTRIBUTION.name }
        if (existing || pf.basicDa <= 0) return null
        val split = InterestCalc.pfSplit(pf.basicDa, pf.employeeRate, pf.employerRate, pf.epsWageCeiling)
        val entry = PfEntryEntity(pfId = pf.id, month = month.toString(), employee = split.employee, employer = split.employerEpf, eps = split.eps, isExpected = true)
        savePfEntry(entry)
        return entry
    }

    /** New employer: old record becomes PREVIOUS; optionally move its EPF balance into the new one. */
    suspend fun changeEmployer(old: PfAccountEntity, new: PfAccountEntity, transferBalance: Boolean) = db.withTransaction {
        dao.upsertPfAccount(old.copy(status = PfStatus.PREVIOUS.name, exitDate = new.joiningDate, updatedAt = System.currentTimeMillis()))
        dao.upsertPfAccount(new.copy(previousPfId = old.id))
        if (transferBalance) {
            val t = Ledger.pfTotals(old, dao.allPfEntries())
            val month = new.joiningDate.take(7)
            // EPF (employee incl. interest + employer) moves; EPS stays as pension service history.
            dao.upsertPfEntry(PfEntryEntity(pfId = old.id, month = month, kind = PfEntryKind.WITHDRAWAL.name, employee = t.employee + t.interest, employer = t.employer, notes = "Transferred to ${new.employer}"))
            dao.upsertPfEntry(PfEntryEntity(pfId = new.id, month = month, kind = PfEntryKind.TRANSFER_IN.name, employee = t.employee + t.interest, employer = t.employer, notes = "From ${old.employer}"))
            dao.upsertPfAccount(old.copy(status = PfStatus.CLOSED.name, exitDate = new.joiningDate, updatedAt = System.currentTimeMillis()))
        }
        audit("pf", new.id, "EMPLOYER_CHANGE", "${old.employer} → ${new.employer}")
    }

    /** Compares with the official passbook; optionally posts a correction for the difference. */
    suspend fun reconcilePf(pf: PfAccountEntity, reportedEpf: Long, date: String, postCorrection: Boolean) = db.withTransaction {
        val calculated = Ledger.pfTotals(pf, dao.allPfEntries()).epfBalance
        val diff = reportedEpf - calculated
        var correctionId: String? = null
        if (postCorrection && diff != 0L) {
            val e = PfEntryEntity(pfId = pf.id, month = date.take(7), kind = if (diff > 0) PfEntryKind.ADJUSTMENT.name else PfEntryKind.WITHDRAWAL.name,
                employee = kotlin.math.abs(diff), notes = "Statement reconciliation")
            dao.upsertPfEntry(e); correctionId = e.id
        }
        dao.upsertReconciliation(ReconciliationEntity(targetType = ReconTarget.PF.name, targetId = pf.id, date = date, reported = reportedEpf, calculated = calculated, adjustmentTxnId = correctionId, source = "STATEMENT"))
        audit("pf", pf.id, "RECONCILED", "Reported ${Money.format(reportedEpf)}, calculated ${Money.format(calculated)}")
    }

    // ------------------------------------------------------------------ reconciliation, net worth, misc

    /** Records the bank-reported balance; optionally posts an ADJUSTMENT so the calculated balance matches. */
    suspend fun reconcileAccount(account: AccountEntity, reported: Long, date: String, postAdjustment: Boolean) = db.withTransaction {
        val calculated = Ledger.accountBalance(account, dao.allTransactions())
        val diff = reported - calculated
        var adjId: String? = null
        if (postAdjustment && diff != 0L) {
            val t = TransactionEntity(date = date, amount = kotlin.math.abs(diff), type = TxnType.ADJUSTMENT.name,
                direction = if (diff > 0) Direction.IN.name else Direction.OUT.name, accountId = account.id,
                description = "Balance adjustment to match bank", source = TxnSource.SYSTEM.name)
            dao.upsertTransaction(t); adjId = t.id
        }
        dao.upsertReconciliation(ReconciliationEntity(targetType = ReconTarget.ACCOUNT.name, targetId = account.id, date = date, reported = reported, calculated = calculated, adjustmentTxnId = adjId))
        audit("account", account.id, "RECONCILED", "Reported ${Money.format(reported)}, calculated ${Money.format(calculated)}")
    }

    suspend fun saveManualItem(item: ManualItemEntity) {
        require(item.name.isNotBlank()) { "Name is required" }
        dao.upsertManualItem(item.copy(updatedAt = System.currentTimeMillis())); audit("manual", item.id, "SAVE", "${item.name} ${Money.format(item.value)}")
    }

    suspend fun deleteManualItem(item: ManualItemEntity) { dao.deleteManualItem(item); audit("manual", item.id, "DELETE", item.name) }

    /** Keeps one net worth point per month (the latest value of the month wins). */
    suspend fun snapshotNetWorth(s: FinanceSnapshot) {
        val nw = Ledger.netWorth(s)
        if (s.accounts.isEmpty() && s.cards.isEmpty() && s.pfAccounts.isEmpty()) return
        dao.upsertSnapshot(NetWorthSnapshotEntity(YearMonth.now().toString(), nw.assets, nw.liabilities))
    }

    suspend fun saveCalculation(c: SavedCalculationEntity) = dao.upsertSavedCalculation(c)
    suspend fun deleteCalculation(c: SavedCalculationEntity) = dao.deleteSavedCalculation(c)

    companion object {
        fun sha256(text: String): String = MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }

        private fun String.matchesSuffix(suffix: String) = isNotBlank() && (endsWith(suffix) || suffix.endsWith(this))

        private fun <T> uniqueMatch(items: List<T>, predicate: (T) -> Boolean): T? = items.filter(predicate).singleOrNull()
    }
}

object DefaultCategories {
    const val SALARY = "cat_salary"
    const val INTEREST = "cat_interest"
    const val REFUND = "cat_refund"
    private val expense = listOf(
        "Food", "Groceries", "Shopping", "Transportation", "Fuel", "Rent", "Electricity", "Mobile Recharge", "Internet",
        "Entertainment", "Medical", "Travel", "Education", "Subscriptions", "EMI", "Card Charges & Fees", "Other",
    )
    private val income = listOf("Salary" to SALARY, "Interest" to INTEREST, "Cashback" to "cat_cashback", "Refund" to REFUND, "Other Income" to "cat_other_income")

    fun idFor(name: String) = "cat_" + name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    val all: List<CategoryEntity> =
        expense.map { CategoryEntity(idFor(it), it, CategoryKind.EXPENSE.name, isDefault = true) } +
            income.map { (n, id) -> CategoryEntity(id, n, CategoryKind.INCOME.name, isDefault = true) }

    val starterRules = listOf(
        CategoryRuleEntity(id = "rule_pvr", pattern = "PVR", categoryId = idFor("Entertainment")),
        CategoryRuleEntity(id = "rule_swiggy", pattern = "Swiggy", categoryId = idFor("Food")),
        CategoryRuleEntity(id = "rule_zomato", pattern = "Zomato", categoryId = idFor("Food")),
        CategoryRuleEntity(id = "rule_amazon", pattern = "Amazon", categoryId = idFor("Shopping")),
        CategoryRuleEntity(id = "rule_rd", pattern = "RD ", txnType = TxnType.INVESTMENT.name),
    )
}
