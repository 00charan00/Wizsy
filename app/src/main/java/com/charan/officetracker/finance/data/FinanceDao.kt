package com.charan.officetracker.finance.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.charan.officetracker.finance.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    // ---- Live views for the UI (personal data volumes are small, so whole tables are fine) ----
    @Query("SELECT * FROM fin_accounts ORDER BY name COLLATE NOCASE") fun accounts(): Flow<List<AccountEntity>>
    @Query("SELECT * FROM fin_transactions ORDER BY date DESC, createdAt DESC") fun transactions(): Flow<List<TransactionEntity>>
    @Query("SELECT * FROM fin_categories ORDER BY kind, name COLLATE NOCASE") fun categories(): Flow<List<CategoryEntity>>
    @Query("SELECT * FROM fin_category_rules ORDER BY pattern COLLATE NOCASE") fun rules(): Flow<List<CategoryRuleEntity>>
    @Query("SELECT * FROM fin_sms ORDER BY receivedAt DESC") fun sms(): Flow<List<SmsEntity>>
    @Query("SELECT * FROM fin_cards ORDER BY name COLLATE NOCASE") fun cards(): Flow<List<CreditCardEntity>>
    @Query("SELECT * FROM fin_card_statements ORDER BY statementDate DESC") fun statements(): Flow<List<CardStatementEntity>>
    @Query("SELECT * FROM fin_scheduled ORDER BY nextDueDate") fun scheduled(): Flow<List<ScheduledPaymentEntity>>
    @Query("SELECT * FROM fin_scheduled_occurrences ORDER BY dueDate DESC") fun occurrences(): Flow<List<ScheduledOccurrenceEntity>>
    @Query("SELECT * FROM fin_rds ORDER BY startDate DESC") fun rds(): Flow<List<RecurringDepositEntity>>
    @Query("SELECT * FROM fin_rd_installments ORDER BY dueDate") fun rdInstallments(): Flow<List<RdInstallmentEntity>>
    @Query("SELECT * FROM fin_fds ORDER BY maturityDate") fun fds(): Flow<List<FixedDepositEntity>>
    @Query("SELECT * FROM fin_fd_payouts ORDER BY date DESC") fun fdPayouts(): Flow<List<FdPayoutEntity>>
    @Query("SELECT * FROM fin_pf_accounts ORDER BY joiningDate DESC") fun pfAccounts(): Flow<List<PfAccountEntity>>
    @Query("SELECT * FROM fin_pf_entries ORDER BY month DESC, createdAt DESC") fun pfEntries(): Flow<List<PfEntryEntity>>
    @Query("SELECT * FROM fin_manual_items ORDER BY kind, name COLLATE NOCASE") fun manualItems(): Flow<List<ManualItemEntity>>
    @Query("SELECT * FROM fin_networth_snapshots ORDER BY yearMonth") fun snapshots(): Flow<List<NetWorthSnapshotEntity>>
    @Query("SELECT * FROM fin_reconciliations ORDER BY date DESC, createdAt DESC") fun reconciliations(): Flow<List<ReconciliationEntity>>
    @Query("SELECT * FROM fin_audit ORDER BY at DESC LIMIT 500") fun recentAudit(): Flow<List<AuditEntity>>
    @Query("SELECT * FROM fin_saved_calculations ORDER BY createdAt DESC") fun savedCalculations(): Flow<List<SavedCalculationEntity>>

    // ---- Single-row lookups ----
    @Query("SELECT * FROM fin_sms WHERE id = :id") suspend fun smsById(id: String): SmsEntity?
    @Query("SELECT COUNT(*) FROM fin_sms WHERE hash = :hash") suspend fun smsHashCount(hash: String): Int
    @Query("SELECT * FROM fin_transactions WHERE id = :id") suspend fun transaction(id: String): TransactionEntity?
    @Query("SELECT * FROM fin_rds WHERE id = :id") suspend fun rd(id: String): RecurringDepositEntity?
    @Query("SELECT * FROM fin_fds WHERE id = :id") suspend fun fd(id: String): FixedDepositEntity?
    @Query("SELECT * FROM fin_scheduled WHERE id = :id") suspend fun scheduledById(id: String): ScheduledPaymentEntity?
    @Query("SELECT * FROM fin_rd_installments WHERE rdId = :rdId ORDER BY installmentNo") suspend fun installmentsFor(rdId: String): List<RdInstallmentEntity>
    @Query("SELECT * FROM fin_rd_installments WHERE transactionId = :txnId") suspend fun installmentsByTxn(txnId: String): List<RdInstallmentEntity>
    @Query("DELETE FROM fin_fd_payouts WHERE transactionId = :txnId") suspend fun deletePayoutsByTxn(txnId: String)
    @Query("SELECT * FROM fin_transactions WHERE type = :type AND amount = :amount AND date BETWEEN :from AND :to")
    suspend fun similarTransactions(type: String, amount: Long, from: String, to: String): List<TransactionEntity>
    @Query("SELECT * FROM fin_transactions WHERE reference = :reference AND amount = :amount")
    suspend fun transactionsByReference(reference: String, amount: Long): List<TransactionEntity>
    @Query("SELECT COUNT(*) FROM fin_sms WHERE status = 'PENDING'") suspend fun pendingSmsCount(): Int

    // ---- Writes used by the app ----
    @Upsert suspend fun upsertAccount(item: AccountEntity)
    @Upsert suspend fun upsertTransaction(item: TransactionEntity)
    @Delete suspend fun deleteTransaction(item: TransactionEntity)
    @Upsert suspend fun upsertCategory(item: CategoryEntity)
    @Upsert suspend fun upsertRule(item: CategoryRuleEntity)
    @Delete suspend fun deleteRule(item: CategoryRuleEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertSms(item: SmsEntity): Long
    @Upsert suspend fun upsertSms(item: SmsEntity)
    @Upsert suspend fun upsertCard(item: CreditCardEntity)
    @Upsert suspend fun upsertStatement(item: CardStatementEntity)
    @Delete suspend fun deleteStatement(item: CardStatementEntity)
    @Upsert suspend fun upsertScheduled(item: ScheduledPaymentEntity)
    @Upsert suspend fun upsertOccurrence(item: ScheduledOccurrenceEntity)
    @Upsert suspend fun upsertRd(item: RecurringDepositEntity)
    @Upsert suspend fun upsertRdInstallment(item: RdInstallmentEntity)
    @Upsert suspend fun upsertRdInstallmentList(items: List<RdInstallmentEntity>)
    @Query("DELETE FROM fin_rd_installments WHERE rdId = :rdId AND status = 'DUE'") suspend fun deleteDueInstallments(rdId: String)
    @Upsert suspend fun upsertFd(item: FixedDepositEntity)
    @Upsert suspend fun upsertFdPayout(item: FdPayoutEntity)
    @Upsert suspend fun upsertPfAccount(item: PfAccountEntity)
    @Upsert suspend fun upsertPfEntry(item: PfEntryEntity)
    @Delete suspend fun deletePfEntry(item: PfEntryEntity)
    @Upsert suspend fun upsertManualItem(item: ManualItemEntity)
    @Delete suspend fun deleteManualItem(item: ManualItemEntity)
    @Upsert suspend fun upsertSnapshot(item: NetWorthSnapshotEntity)
    @Upsert suspend fun upsertReconciliation(item: ReconciliationEntity)
    @Insert suspend fun insertAudit(item: AuditEntity)
    @Upsert suspend fun upsertSavedCalculation(item: SavedCalculationEntity)
    @Delete suspend fun deleteSavedCalculation(item: SavedCalculationEntity)

    // ---- Whole-table access for backup / restore ----
    @Query("SELECT * FROM fin_accounts") suspend fun allAccounts(): List<AccountEntity>
    @Query("SELECT * FROM fin_transactions") suspend fun allTransactions(): List<TransactionEntity>
    @Query("SELECT * FROM fin_categories") suspend fun allCategories(): List<CategoryEntity>
    @Query("SELECT * FROM fin_category_rules") suspend fun allRules(): List<CategoryRuleEntity>
    @Query("SELECT * FROM fin_sms") suspend fun allSms(): List<SmsEntity>
    @Query("SELECT * FROM fin_cards") suspend fun allCards(): List<CreditCardEntity>
    @Query("SELECT * FROM fin_card_statements") suspend fun allStatements(): List<CardStatementEntity>
    @Query("SELECT * FROM fin_scheduled") suspend fun allScheduled(): List<ScheduledPaymentEntity>
    @Query("SELECT * FROM fin_scheduled_occurrences") suspend fun allOccurrences(): List<ScheduledOccurrenceEntity>
    @Query("SELECT * FROM fin_rds") suspend fun allRds(): List<RecurringDepositEntity>
    @Query("SELECT * FROM fin_rd_installments") suspend fun allRdInstallments(): List<RdInstallmentEntity>
    @Query("SELECT * FROM fin_fds") suspend fun allFds(): List<FixedDepositEntity>
    @Query("SELECT * FROM fin_fd_payouts") suspend fun allFdPayouts(): List<FdPayoutEntity>
    @Query("SELECT * FROM fin_pf_accounts") suspend fun allPfAccounts(): List<PfAccountEntity>
    @Query("SELECT * FROM fin_pf_entries") suspend fun allPfEntries(): List<PfEntryEntity>
    @Query("SELECT * FROM fin_manual_items") suspend fun allManualItems(): List<ManualItemEntity>
    @Query("SELECT * FROM fin_networth_snapshots") suspend fun allSnapshots(): List<NetWorthSnapshotEntity>
    @Query("SELECT * FROM fin_reconciliations") suspend fun allReconciliations(): List<ReconciliationEntity>
    @Query("SELECT * FROM fin_audit") suspend fun allAudit(): List<AuditEntity>
    @Query("SELECT * FROM fin_saved_calculations") suspend fun allSavedCalculations(): List<SavedCalculationEntity>

    @Upsert suspend fun upsertAccounts(items: List<AccountEntity>)
    @Upsert suspend fun upsertTransactions(items: List<TransactionEntity>)
    @Upsert suspend fun upsertCategories(items: List<CategoryEntity>)
    @Upsert suspend fun upsertRules(items: List<CategoryRuleEntity>)
    @Upsert suspend fun upsertSmsList(items: List<SmsEntity>)
    @Upsert suspend fun upsertCards(items: List<CreditCardEntity>)
    @Upsert suspend fun upsertStatements(items: List<CardStatementEntity>)
    @Upsert suspend fun upsertScheduledList(items: List<ScheduledPaymentEntity>)
    @Upsert suspend fun upsertOccurrences(items: List<ScheduledOccurrenceEntity>)
    @Upsert suspend fun upsertRds(items: List<RecurringDepositEntity>)
    @Upsert suspend fun upsertRdInstallments(items: List<RdInstallmentEntity>)
    @Upsert suspend fun upsertFds(items: List<FixedDepositEntity>)
    @Upsert suspend fun upsertFdPayouts(items: List<FdPayoutEntity>)
    @Upsert suspend fun upsertPfAccounts(items: List<PfAccountEntity>)
    @Upsert suspend fun upsertPfEntries(items: List<PfEntryEntity>)
    @Upsert suspend fun upsertManualItems(items: List<ManualItemEntity>)
    @Upsert suspend fun upsertSnapshots(items: List<NetWorthSnapshotEntity>)
    @Upsert suspend fun upsertReconciliations(items: List<ReconciliationEntity>)
    @Upsert suspend fun upsertAuditList(items: List<AuditEntity>)
    @Upsert suspend fun upsertSavedCalculations(items: List<SavedCalculationEntity>)

    @Query("DELETE FROM fin_accounts") suspend fun clearAccounts()
    @Query("DELETE FROM fin_transactions") suspend fun clearTransactions()
    @Query("DELETE FROM fin_categories") suspend fun clearCategories()
    @Query("DELETE FROM fin_category_rules") suspend fun clearRules()
    @Query("DELETE FROM fin_sms") suspend fun clearSms()
    @Query("DELETE FROM fin_cards") suspend fun clearCards()
    @Query("DELETE FROM fin_card_statements") suspend fun clearStatements()
    @Query("DELETE FROM fin_scheduled") suspend fun clearScheduled()
    @Query("DELETE FROM fin_scheduled_occurrences") suspend fun clearOccurrences()
    @Query("DELETE FROM fin_rds") suspend fun clearRds()
    @Query("DELETE FROM fin_rd_installments") suspend fun clearRdInstallments()
    @Query("DELETE FROM fin_fds") suspend fun clearFds()
    @Query("DELETE FROM fin_fd_payouts") suspend fun clearFdPayouts()
    @Query("DELETE FROM fin_pf_accounts") suspend fun clearPfAccounts()
    @Query("DELETE FROM fin_pf_entries") suspend fun clearPfEntries()
    @Query("DELETE FROM fin_manual_items") suspend fun clearManualItems()
    @Query("DELETE FROM fin_networth_snapshots") suspend fun clearSnapshots()
    @Query("DELETE FROM fin_reconciliations") suspend fun clearReconciliations()
    @Query("DELETE FROM fin_audit") suspend fun clearAudit()
    @Query("DELETE FROM fin_saved_calculations") suspend fun clearSavedCalculations()
}
