package com.charan.wizsy.finance.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

/*
 * Personal finance data model.
 *
 * Conventions (keep them when adding fields — backups and migrations depend on it):
 * - Every record has a stable random String id, so merge-restore can match records across devices.
 * - Money is stored as Long paise (₹1 = 100). Never use floating point for balances.
 * - Dates are ISO strings (yyyy-MM-dd), months yyyy-MM, timestamps epoch millis.
 * - Enums are stored as their name() so unknown values from newer versions can be detected instead of crashing.
 * - New fields must have defaults so older backups (which lack them) still decode.
 */

fun newId(): String = UUID.randomUUID().toString()

enum class AccountType { SAVINGS, CURRENT, SALARY, CASH, OTHER }
enum class RecordStatus { ACTIVE, CLOSED }

@Serializable
@Entity(tableName = "fin_accounts")
data class AccountEntity(
    @PrimaryKey val id: String = newId(),
    val name: String,
    val bankName: String = "",
    val type: String = AccountType.SAVINGS.name,
    /** Last digits only, e.g. "636". Full account numbers are never needed. */
    val maskedNumber: String = "",
    val openingBalance: Long = 0,
    val openingDate: String,
    val status: String = RecordStatus.ACTIVE.name,
    /** Per-account low balance alert; null = use the global threshold. */
    val lowBalanceThreshold: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

/**
 * IN/OUT is always relative to [TransactionEntity.accountId] (or to the card when there is no account).
 * Card-side effect: see [com.charan.wizsy.finance.domain.Ledger].
 */
enum class Direction { IN, OUT }

enum class TxnType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense"),
    INTERNAL_TRANSFER("Internal transfer"),
    INVESTMENT("Investment"),
    CREDIT_CARD_PAYMENT("Credit card payment"),
    INTEREST_CREDIT("Interest credit"),
    REFUND("Refund"),
    REVERSAL("Reversal"),
    ADJUSTMENT("Adjustment"),
}

enum class TxnSource { MANUAL, SMS, SCHEDULED, SYSTEM }

@Serializable
@Entity(
    tableName = "fin_transactions",
    indices = [Index("date"), Index("accountId"), Index("cardId"), Index("smsId")],
)
data class TransactionEntity(
    @PrimaryKey val id: String = newId(),
    val date: String,
    val time: String? = null,
    /** Always positive; [direction] gives the sign. */
    val amount: Long,
    val type: String,
    val direction: String,
    val accountId: String? = null,
    /** Destination account of an internal transfer. */
    val toAccountId: String? = null,
    val cardId: String? = null,
    val rdId: String? = null,
    val fdId: String? = null,
    val pfId: String? = null,
    val categoryId: String? = null,
    val merchant: String? = null,
    val description: String? = null,
    val source: String = TxnSource.MANUAL.name,
    val reference: String? = null,
    val notes: String? = null,
    /** For refunds / reversals: the original expense. */
    val linkedTxnId: String? = null,
    val scheduledPaymentId: String? = null,
    val smsId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class CategoryKind { EXPENSE, INCOME }

@Serializable
@Entity(tableName = "fin_categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val isDefault: Boolean = false,
    val archived: Boolean = false,
)

@Serializable
@Entity(tableName = "fin_category_rules")
data class CategoryRuleEntity(
    @PrimaryKey val id: String = newId(),
    /** Case-insensitive text that must appear in the merchant / narration / SMS text. */
    val pattern: String,
    val categoryId: String? = null,
    /** Optional transaction type to suggest (e.g. INVESTMENT for "RD"). */
    val txnType: String? = null,
    /** Trusted rules may auto-confirm SMS transactions when nothing else is missing. Off by default. */
    val trusted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class SmsStatus { PENDING, CONFIRMED, IGNORED, DUPLICATE }

/** A detected bank SMS and what was extracted from it. Pending rows never affect balances. */
@Serializable
@Entity(tableName = "fin_sms", indices = [Index(value = ["hash"], unique = true), Index("status")])
data class SmsEntity(
    @PrimaryKey val id: String = newId(),
    /** SHA-256 of sender + body + received minute; prevents the same SMS being imported twice. */
    val hash: String,
    val sender: String,
    val body: String,
    val receivedAt: Long,
    val status: String = SmsStatus.PENDING.name,
    val bankName: String? = null,
    val accountSuffix: String? = null,
    val cardSuffix: String? = null,
    val product: String? = null,
    val amount: Long? = null,
    val direction: String? = null,
    val txnDate: String? = null,
    val txnTime: String? = null,
    val merchant: String? = null,
    val paymentMethod: String? = null,
    val upiRef: String? = null,
    val reference: String? = null,
    val narration: String? = null,
    val availableBalance: Long? = null,
    val counterparty: String? = null,
    val isRefund: Boolean = false,
    val isReversal: Boolean = false,
    val suggestedType: String? = null,
    val suggestedCategoryId: String? = null,
    val matchedAccountId: String? = null,
    /** One of my own accounts named as the counterparty ("TO … TRF: SB 0740…") → internal transfer destination. */
    val matchedToAccountId: String? = null,
    val matchedCardId: String? = null,
    val matchedRdId: String? = null,
    val matchedFdId: String? = null,
    val transactionId: String? = null,
    val processedAt: Long? = null,
)

@Serializable
@Entity(tableName = "fin_cards")
data class CreditCardEntity(
    @PrimaryKey val id: String = newId(),
    val bankName: String,
    val name: String,
    /** Last 4 digits. CVV / full number are never stored. */
    val maskedNumber: String = "",
    val creditLimit: Long = 0,
    /** Outstanding on [openingDate]; later purchases/payments are added by the ledger. */
    val openingOutstanding: Long = 0,
    val openingDate: String,
    val billingDay: Int = 1,
    val statementDay: Int = 1,
    val dueDay: Int = 20,
    val annualFee: Long = 0,
    val rewardPoints: Long = 0,
    val status: String = RecordStatus.ACTIVE.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
@Entity(tableName = "fin_card_statements", indices = [Index("cardId")])
data class CardStatementEntity(
    @PrimaryKey val id: String = newId(),
    val cardId: String,
    val statementDate: String,
    val dueDate: String,
    val totalDue: Long,
    val minimumDue: Long = 0,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class Frequency(val label: String, val months: Int) {
    ONCE("One time", 0), WEEKLY("Weekly", 0), MONTHLY("Monthly", 1),
    QUARTERLY("Quarterly", 3), HALF_YEARLY("Half-yearly", 6), YEARLY("Yearly", 12),
}

enum class ScheduleKind(val label: String) {
    EXPENSE("Payment"), INCOME("Expected income / salary"), CARD_BILL("Credit card bill"), TRANSFER("Transfer"),
}

enum class ScheduleStatus { ACTIVE, PAUSED, CANCELLED, COMPLETED }

@Serializable
@Entity(tableName = "fin_scheduled")
data class ScheduledPaymentEntity(
    @PrimaryKey val id: String = newId(),
    val name: String,
    val amount: Long,
    val kind: String = ScheduleKind.EXPENSE.name,
    val accountId: String? = null,
    val cardId: String? = null,
    val toAccountId: String? = null,
    val categoryId: String? = null,
    val frequency: String = Frequency.MONTHLY.name,
    val startDate: String,
    val nextDueDate: String,
    val endDate: String? = null,
    val reminderDaysBefore: Int = 2,
    val status: String = ScheduleStatus.ACTIVE.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class OccurrenceStatus { PAID, SKIPPED, MISSED }

/** History of what happened to each due date of a scheduled payment. */
@Serializable
@Entity(tableName = "fin_scheduled_occurrences", indices = [Index("paymentId")])
data class ScheduledOccurrenceEntity(
    @PrimaryKey val id: String = newId(),
    val paymentId: String,
    val dueDate: String,
    val status: String,
    val actualDate: String? = null,
    val transactionId: String? = null,
    val actedAt: Long = System.currentTimeMillis(),
)

enum class Compounding(val label: String, val perYear: Int) {
    MONTHLY("Monthly", 12), QUARTERLY("Quarterly", 4), HALF_YEARLY("Half-yearly", 2), YEARLY("Yearly", 1),
}

enum class DepositStatus(val label: String) {
    ACTIVE("Active"), MATURED("Matured"), RENEWED("Renewed"), CLOSED_PREMATURE("Closed early"),
}

@Serializable
@Entity(tableName = "fin_rds")
data class RecurringDepositEntity(
    @PrimaryKey val id: String = newId(),
    val bankName: String,
    val name: String,
    val monthlyInstallment: Long,
    /** Annual % (e.g. 7.1). */
    val interestRate: Double,
    val tenureMonths: Int,
    val startDate: String,
    val maturityDate: String,
    val compounding: String = Compounding.QUARTERLY.name,
    val linkedAccountId: String? = null,
    /** Bank's RD account number, used to match SMS narrations like "RD 5008…". */
    val accountNumber: String = "",
    val status: String = DepositStatus.ACTIVE.name,
    val closedDate: String? = null,
    /** Bank-confirmed amount received at maturity / closure. */
    val actualMaturityAmount: Long? = null,
    val penaltyRate: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class InstallmentStatus { DUE, PAID, SKIPPED }

/** What to do with RD installments that fell due before today (e.g. paid before the user had the app). Not stored. */
enum class PastInstallments(val label: String, val detail: String) {
    ALREADY_PAID("Already paid — don't change my balance", "Marks them paid. Use this if the money left your account before you entered its balance here."),
    DEDUCT_FROM_ACCOUNT("Deduct from the linked account", "Records each installment as an investment debit on its due date."),
    LEAVE_DUE("Leave them as due", "They stay unpaid and show as missed."),
}

@Serializable
@Entity(tableName = "fin_rd_installments", indices = [Index("rdId")])
data class RdInstallmentEntity(
    @PrimaryKey val id: String = newId(),
    val rdId: String,
    val installmentNo: Int,
    val dueDate: String,
    val amount: Long,
    val status: String = InstallmentStatus.DUE.name,
    val paidDate: String? = null,
    val transactionId: String? = null,
)

enum class PayoutType(val label: String, val perYear: Int) {
    CUMULATIVE("Cumulative", 0), MONTHLY("Monthly payout", 12), QUARTERLY("Quarterly payout", 4),
    HALF_YEARLY("Half-yearly payout", 2), ANNUAL("Annual payout", 1),
}

enum class MaturityInstruction(val label: String) {
    PAYOUT("Credit to account"), RENEW_PRINCIPAL("Renew principal only"),
    RENEW_PRINCIPAL_INTEREST("Renew principal + interest"), MANUAL("Decide at maturity"),
}

@Serializable
@Entity(tableName = "fin_fds")
data class FixedDepositEntity(
    @PrimaryKey val id: String = newId(),
    val bankName: String,
    val name: String,
    val principal: Long,
    val interestRate: Double,
    val startDate: String,
    val maturityDate: String,
    val compounding: String = Compounding.QUARTERLY.name,
    val payoutType: String = PayoutType.CUMULATIVE.name,
    val linkedAccountId: String? = null,
    val accountNumber: String = "",
    val maturityInstruction: String = MaturityInstruction.MANUAL.name,
    val status: String = DepositStatus.ACTIVE.name,
    /** The FD this one was renewed from (renewal history chain). */
    val previousFdId: String? = null,
    val closedDate: String? = null,
    val actualMaturityAmount: Long? = null,
    val penaltyRate: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class FdPayoutKind { INTEREST, MATURITY, PREMATURE }

/** Bank-confirmed FD credits (interest payouts, maturity, premature closure). */
@Serializable
@Entity(tableName = "fin_fd_payouts", indices = [Index("fdId")])
data class FdPayoutEntity(
    @PrimaryKey val id: String = newId(),
    val fdId: String,
    val date: String,
    val amount: Long,
    val kind: String = FdPayoutKind.INTEREST.name,
    val transactionId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class PfStatus(val label: String) { ACTIVE("Current employer"), PREVIOUS("Previous employer"), CLOSED("Closed / withdrawn") }

@Serializable
@Entity(tableName = "fin_pf_accounts")
data class PfAccountEntity(
    @PrimaryKey val id: String = newId(),
    val uan: String = "",
    val memberId: String = "",
    val employer: String,
    val joiningDate: String,
    val exitDate: String? = null,
    /** Balances brought forward (e.g. from the passbook) when tracking starts. */
    val openingEmployee: Long = 0,
    val openingEmployer: Long = 0,
    val openingEps: Long = 0,
    /** Monthly basic + DA. */
    val basicDa: Long = 0,
    val employeeRate: Double = 12.0,
    val employerRate: Double = 12.0,
    /** EPS wage ceiling (₹15,000 today). EPS = 8.33% of min(basic, ceiling). */
    val epsWageCeiling: Long = 1_500_000,
    val annualInterestRate: Double = 8.25,
    val status: String = PfStatus.ACTIVE.name,
    val previousPfId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class PfEntryKind(val label: String) {
    CONTRIBUTION("Contribution"), INTEREST("Interest credited"), WITHDRAWAL("Withdrawal"),
    TRANSFER_IN("Transfer in"), ADJUSTMENT("Correction"),
}

/**
 * One PF passbook line. EPF (employee + employer share) and EPS are kept apart: EPS is pension,
 * not a withdrawable EPF balance. Withdrawals are stored as positive amounts and subtracted.
 */
@Serializable
@Entity(tableName = "fin_pf_entries", indices = [Index("pfId")])
data class PfEntryEntity(
    @PrimaryKey val id: String = newId(),
    val pfId: String,
    val month: String,
    val kind: String = PfEntryKind.CONTRIBUTION.name,
    val employee: Long = 0,
    val employer: Long = 0,
    val eps: Long = 0,
    /** Generated from salary; false once the user confirms / corrects it from the passbook. */
    val isExpected: Boolean = false,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class ManualKind { ASSET, LIABILITY }

enum class ManualCategory(val label: String, val kind: ManualKind) {
    GOLD("Gold", ManualKind.ASSET), PROPERTY("Property", ManualKind.ASSET), VEHICLE("Vehicle", ManualKind.ASSET),
    LENT("Money lent", ManualKind.ASSET), OTHER_ASSET("Other asset", ManualKind.ASSET),
    LOAN("Loan", ManualKind.LIABILITY), BORROWING("Personal borrowing", ManualKind.LIABILITY),
    OTHER_LIABILITY("Other liability", ManualKind.LIABILITY),
}

@Serializable
@Entity(tableName = "fin_manual_items")
data class ManualItemEntity(
    @PrimaryKey val id: String = newId(),
    val kind: String,
    val category: String,
    val name: String,
    val value: Long,
    val asOfDate: String,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
@Entity(tableName = "fin_networth_snapshots")
data class NetWorthSnapshotEntity(
    @PrimaryKey val yearMonth: String,
    val assets: Long,
    val liabilities: Long,
    val takenAt: Long = System.currentTimeMillis(),
)

enum class ReconTarget { ACCOUNT, CARD, PF }

@Serializable
@Entity(tableName = "fin_reconciliations", indices = [Index("targetId")])
data class ReconciliationEntity(
    @PrimaryKey val id: String = newId(),
    val targetType: String,
    val targetId: String,
    val date: String,
    val reported: Long,
    val calculated: Long,
    val adjustmentTxnId: String? = null,
    /** MANUAL, SMS or STATEMENT. */
    val source: String = "MANUAL",
    val createdAt: Long = System.currentTimeMillis(),
) { val difference: Long get() = reported - calculated }

@Serializable
@Entity(tableName = "fin_audit", indices = [Index("at")])
data class AuditEntity(
    @PrimaryKey val id: String = newId(),
    val at: Long = System.currentTimeMillis(),
    val entity: String,
    val entityId: String,
    val action: String,
    val details: String = "",
)

@Serializable
@Entity(tableName = "fin_saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey val id: String = newId(),
    val calculator: String,
    val name: String,
    /** Calculator inputs as a small JSON object. */
    val inputs: String,
    val createdAt: Long = System.currentTimeMillis(),
)
