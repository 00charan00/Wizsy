package com.charan.officetracker.finance.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.charan.officetracker.finance.model.AccountEntity;
import com.charan.officetracker.finance.model.AuditEntity;
import com.charan.officetracker.finance.model.CardStatementEntity;
import com.charan.officetracker.finance.model.CategoryEntity;
import com.charan.officetracker.finance.model.CategoryRuleEntity;
import com.charan.officetracker.finance.model.CreditCardEntity;
import com.charan.officetracker.finance.model.FdPayoutEntity;
import com.charan.officetracker.finance.model.FixedDepositEntity;
import com.charan.officetracker.finance.model.ManualItemEntity;
import com.charan.officetracker.finance.model.NetWorthSnapshotEntity;
import com.charan.officetracker.finance.model.PfAccountEntity;
import com.charan.officetracker.finance.model.PfEntryEntity;
import com.charan.officetracker.finance.model.RdInstallmentEntity;
import com.charan.officetracker.finance.model.ReconciliationEntity;
import com.charan.officetracker.finance.model.RecurringDepositEntity;
import com.charan.officetracker.finance.model.SavedCalculationEntity;
import com.charan.officetracker.finance.model.ScheduledOccurrenceEntity;
import com.charan.officetracker.finance.model.ScheduledPaymentEntity;
import com.charan.officetracker.finance.model.SmsEntity;
import com.charan.officetracker.finance.model.TransactionEntity;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FinanceDao_Impl implements FinanceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SmsEntity> __insertionAdapterOfSmsEntity;

  private final EntityInsertionAdapter<AuditEntity> __insertionAdapterOfAuditEntity;

  private final EntityDeletionOrUpdateAdapter<TransactionEntity> __deletionAdapterOfTransactionEntity;

  private final EntityDeletionOrUpdateAdapter<CategoryRuleEntity> __deletionAdapterOfCategoryRuleEntity;

  private final EntityDeletionOrUpdateAdapter<CardStatementEntity> __deletionAdapterOfCardStatementEntity;

  private final EntityDeletionOrUpdateAdapter<PfEntryEntity> __deletionAdapterOfPfEntryEntity;

  private final EntityDeletionOrUpdateAdapter<ManualItemEntity> __deletionAdapterOfManualItemEntity;

  private final EntityDeletionOrUpdateAdapter<SavedCalculationEntity> __deletionAdapterOfSavedCalculationEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeletePayoutsByTxn;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDueInstallments;

  private final SharedSQLiteStatement __preparedStmtOfClearAccounts;

  private final SharedSQLiteStatement __preparedStmtOfClearTransactions;

  private final SharedSQLiteStatement __preparedStmtOfClearCategories;

  private final SharedSQLiteStatement __preparedStmtOfClearRules;

  private final SharedSQLiteStatement __preparedStmtOfClearSms;

  private final SharedSQLiteStatement __preparedStmtOfClearCards;

  private final SharedSQLiteStatement __preparedStmtOfClearStatements;

  private final SharedSQLiteStatement __preparedStmtOfClearScheduled;

  private final SharedSQLiteStatement __preparedStmtOfClearOccurrences;

  private final SharedSQLiteStatement __preparedStmtOfClearRds;

  private final SharedSQLiteStatement __preparedStmtOfClearRdInstallments;

  private final SharedSQLiteStatement __preparedStmtOfClearFds;

  private final SharedSQLiteStatement __preparedStmtOfClearFdPayouts;

  private final SharedSQLiteStatement __preparedStmtOfClearPfAccounts;

  private final SharedSQLiteStatement __preparedStmtOfClearPfEntries;

  private final SharedSQLiteStatement __preparedStmtOfClearManualItems;

  private final SharedSQLiteStatement __preparedStmtOfClearSnapshots;

  private final SharedSQLiteStatement __preparedStmtOfClearReconciliations;

  private final SharedSQLiteStatement __preparedStmtOfClearAudit;

  private final SharedSQLiteStatement __preparedStmtOfClearSavedCalculations;

  private final EntityUpsertionAdapter<AccountEntity> __upsertionAdapterOfAccountEntity;

  private final EntityUpsertionAdapter<TransactionEntity> __upsertionAdapterOfTransactionEntity;

  private final EntityUpsertionAdapter<CategoryEntity> __upsertionAdapterOfCategoryEntity;

  private final EntityUpsertionAdapter<CategoryRuleEntity> __upsertionAdapterOfCategoryRuleEntity;

  private final EntityUpsertionAdapter<SmsEntity> __upsertionAdapterOfSmsEntity;

  private final EntityUpsertionAdapter<CreditCardEntity> __upsertionAdapterOfCreditCardEntity;

  private final EntityUpsertionAdapter<CardStatementEntity> __upsertionAdapterOfCardStatementEntity;

  private final EntityUpsertionAdapter<ScheduledPaymentEntity> __upsertionAdapterOfScheduledPaymentEntity;

  private final EntityUpsertionAdapter<ScheduledOccurrenceEntity> __upsertionAdapterOfScheduledOccurrenceEntity;

  private final EntityUpsertionAdapter<RecurringDepositEntity> __upsertionAdapterOfRecurringDepositEntity;

  private final EntityUpsertionAdapter<RdInstallmentEntity> __upsertionAdapterOfRdInstallmentEntity;

  private final EntityUpsertionAdapter<FixedDepositEntity> __upsertionAdapterOfFixedDepositEntity;

  private final EntityUpsertionAdapter<FdPayoutEntity> __upsertionAdapterOfFdPayoutEntity;

  private final EntityUpsertionAdapter<PfAccountEntity> __upsertionAdapterOfPfAccountEntity;

  private final EntityUpsertionAdapter<PfEntryEntity> __upsertionAdapterOfPfEntryEntity;

  private final EntityUpsertionAdapter<ManualItemEntity> __upsertionAdapterOfManualItemEntity;

  private final EntityUpsertionAdapter<NetWorthSnapshotEntity> __upsertionAdapterOfNetWorthSnapshotEntity;

  private final EntityUpsertionAdapter<ReconciliationEntity> __upsertionAdapterOfReconciliationEntity;

  private final EntityUpsertionAdapter<SavedCalculationEntity> __upsertionAdapterOfSavedCalculationEntity;

  private final EntityUpsertionAdapter<AuditEntity> __upsertionAdapterOfAuditEntity;

  public FinanceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSmsEntity = new EntityInsertionAdapter<SmsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `fin_sms` (`id`,`hash`,`sender`,`body`,`receivedAt`,`status`,`bankName`,`accountSuffix`,`cardSuffix`,`product`,`amount`,`direction`,`txnDate`,`txnTime`,`merchant`,`paymentMethod`,`upiRef`,`reference`,`narration`,`availableBalance`,`counterparty`,`isRefund`,`isReversal`,`suggestedType`,`suggestedCategoryId`,`matchedAccountId`,`matchedToAccountId`,`matchedCardId`,`matchedRdId`,`matchedFdId`,`transactionId`,`processedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SmsEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getHash());
        statement.bindString(3, entity.getSender());
        statement.bindString(4, entity.getBody());
        statement.bindLong(5, entity.getReceivedAt());
        statement.bindString(6, entity.getStatus());
        if (entity.getBankName() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBankName());
        }
        if (entity.getAccountSuffix() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getAccountSuffix());
        }
        if (entity.getCardSuffix() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCardSuffix());
        }
        if (entity.getProduct() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getProduct());
        }
        if (entity.getAmount() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getAmount());
        }
        if (entity.getDirection() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getDirection());
        }
        if (entity.getTxnDate() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getTxnDate());
        }
        if (entity.getTxnTime() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getTxnTime());
        }
        if (entity.getMerchant() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getMerchant());
        }
        if (entity.getPaymentMethod() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getPaymentMethod());
        }
        if (entity.getUpiRef() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getUpiRef());
        }
        if (entity.getReference() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getReference());
        }
        if (entity.getNarration() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getNarration());
        }
        if (entity.getAvailableBalance() == null) {
          statement.bindNull(20);
        } else {
          statement.bindLong(20, entity.getAvailableBalance());
        }
        if (entity.getCounterparty() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getCounterparty());
        }
        final int _tmp = entity.isRefund() ? 1 : 0;
        statement.bindLong(22, _tmp);
        final int _tmp_1 = entity.isReversal() ? 1 : 0;
        statement.bindLong(23, _tmp_1);
        if (entity.getSuggestedType() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getSuggestedType());
        }
        if (entity.getSuggestedCategoryId() == null) {
          statement.bindNull(25);
        } else {
          statement.bindString(25, entity.getSuggestedCategoryId());
        }
        if (entity.getMatchedAccountId() == null) {
          statement.bindNull(26);
        } else {
          statement.bindString(26, entity.getMatchedAccountId());
        }
        if (entity.getMatchedToAccountId() == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, entity.getMatchedToAccountId());
        }
        if (entity.getMatchedCardId() == null) {
          statement.bindNull(28);
        } else {
          statement.bindString(28, entity.getMatchedCardId());
        }
        if (entity.getMatchedRdId() == null) {
          statement.bindNull(29);
        } else {
          statement.bindString(29, entity.getMatchedRdId());
        }
        if (entity.getMatchedFdId() == null) {
          statement.bindNull(30);
        } else {
          statement.bindString(30, entity.getMatchedFdId());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(31);
        } else {
          statement.bindString(31, entity.getTransactionId());
        }
        if (entity.getProcessedAt() == null) {
          statement.bindNull(32);
        } else {
          statement.bindLong(32, entity.getProcessedAt());
        }
      }
    };
    this.__insertionAdapterOfAuditEntity = new EntityInsertionAdapter<AuditEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `fin_audit` (`id`,`at`,`entity`,`entityId`,`action`,`details`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AuditEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getAt());
        statement.bindString(3, entity.getEntity());
        statement.bindString(4, entity.getEntityId());
        statement.bindString(5, entity.getAction());
        statement.bindString(6, entity.getDetails());
      }
    };
    this.__deletionAdapterOfTransactionEntity = new EntityDeletionOrUpdateAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_transactions` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__deletionAdapterOfCategoryRuleEntity = new EntityDeletionOrUpdateAdapter<CategoryRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_category_rules` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryRuleEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__deletionAdapterOfCardStatementEntity = new EntityDeletionOrUpdateAdapter<CardStatementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_card_statements` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CardStatementEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__deletionAdapterOfPfEntryEntity = new EntityDeletionOrUpdateAdapter<PfEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_pf_entries` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PfEntryEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__deletionAdapterOfManualItemEntity = new EntityDeletionOrUpdateAdapter<ManualItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_manual_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ManualItemEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__deletionAdapterOfSavedCalculationEntity = new EntityDeletionOrUpdateAdapter<SavedCalculationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fin_saved_calculations` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SavedCalculationEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeletePayoutsByTxn = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_fd_payouts WHERE transactionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDueInstallments = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_rd_installments WHERE rdId = ? AND status = 'DUE'";
        return _query;
      }
    };
    this.__preparedStmtOfClearAccounts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_accounts";
        return _query;
      }
    };
    this.__preparedStmtOfClearTransactions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_transactions";
        return _query;
      }
    };
    this.__preparedStmtOfClearCategories = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_categories";
        return _query;
      }
    };
    this.__preparedStmtOfClearRules = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_category_rules";
        return _query;
      }
    };
    this.__preparedStmtOfClearSms = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_sms";
        return _query;
      }
    };
    this.__preparedStmtOfClearCards = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_cards";
        return _query;
      }
    };
    this.__preparedStmtOfClearStatements = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_card_statements";
        return _query;
      }
    };
    this.__preparedStmtOfClearScheduled = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_scheduled";
        return _query;
      }
    };
    this.__preparedStmtOfClearOccurrences = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_scheduled_occurrences";
        return _query;
      }
    };
    this.__preparedStmtOfClearRds = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_rds";
        return _query;
      }
    };
    this.__preparedStmtOfClearRdInstallments = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_rd_installments";
        return _query;
      }
    };
    this.__preparedStmtOfClearFds = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_fds";
        return _query;
      }
    };
    this.__preparedStmtOfClearFdPayouts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_fd_payouts";
        return _query;
      }
    };
    this.__preparedStmtOfClearPfAccounts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_pf_accounts";
        return _query;
      }
    };
    this.__preparedStmtOfClearPfEntries = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_pf_entries";
        return _query;
      }
    };
    this.__preparedStmtOfClearManualItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_manual_items";
        return _query;
      }
    };
    this.__preparedStmtOfClearSnapshots = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_networth_snapshots";
        return _query;
      }
    };
    this.__preparedStmtOfClearReconciliations = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_reconciliations";
        return _query;
      }
    };
    this.__preparedStmtOfClearAudit = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_audit";
        return _query;
      }
    };
    this.__preparedStmtOfClearSavedCalculations = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fin_saved_calculations";
        return _query;
      }
    };
    this.__upsertionAdapterOfAccountEntity = new EntityUpsertionAdapter<AccountEntity>(new EntityInsertionAdapter<AccountEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_accounts` (`id`,`name`,`bankName`,`type`,`maskedNumber`,`openingBalance`,`openingDate`,`status`,`lowBalanceThreshold`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccountEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBankName());
        statement.bindString(4, entity.getType());
        statement.bindString(5, entity.getMaskedNumber());
        statement.bindLong(6, entity.getOpeningBalance());
        statement.bindString(7, entity.getOpeningDate());
        statement.bindString(8, entity.getStatus());
        if (entity.getLowBalanceThreshold() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLowBalanceThreshold());
        }
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<AccountEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_accounts` SET `id` = ?,`name` = ?,`bankName` = ?,`type` = ?,`maskedNumber` = ?,`openingBalance` = ?,`openingDate` = ?,`status` = ?,`lowBalanceThreshold` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccountEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBankName());
        statement.bindString(4, entity.getType());
        statement.bindString(5, entity.getMaskedNumber());
        statement.bindLong(6, entity.getOpeningBalance());
        statement.bindString(7, entity.getOpeningDate());
        statement.bindString(8, entity.getStatus());
        if (entity.getLowBalanceThreshold() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLowBalanceThreshold());
        }
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getUpdatedAt());
        statement.bindString(12, entity.getId());
      }
    });
    this.__upsertionAdapterOfTransactionEntity = new EntityUpsertionAdapter<TransactionEntity>(new EntityInsertionAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_transactions` (`id`,`date`,`time`,`amount`,`type`,`direction`,`accountId`,`toAccountId`,`cardId`,`rdId`,`fdId`,`pfId`,`categoryId`,`merchant`,`description`,`source`,`reference`,`notes`,`linkedTxnId`,`scheduledPaymentId`,`smsId`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getDate());
        if (entity.getTime() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTime());
        }
        statement.bindLong(4, entity.getAmount());
        statement.bindString(5, entity.getType());
        statement.bindString(6, entity.getDirection());
        if (entity.getAccountId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getAccountId());
        }
        if (entity.getToAccountId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getToAccountId());
        }
        if (entity.getCardId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCardId());
        }
        if (entity.getRdId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getRdId());
        }
        if (entity.getFdId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getFdId());
        }
        if (entity.getPfId() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getPfId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getCategoryId());
        }
        if (entity.getMerchant() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getMerchant());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getDescription());
        }
        statement.bindString(16, entity.getSource());
        if (entity.getReference() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getReference());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getNotes());
        }
        if (entity.getLinkedTxnId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getLinkedTxnId());
        }
        if (entity.getScheduledPaymentId() == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.getScheduledPaymentId());
        }
        if (entity.getSmsId() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getSmsId());
        }
        statement.bindLong(22, entity.getCreatedAt());
        statement.bindLong(23, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_transactions` SET `id` = ?,`date` = ?,`time` = ?,`amount` = ?,`type` = ?,`direction` = ?,`accountId` = ?,`toAccountId` = ?,`cardId` = ?,`rdId` = ?,`fdId` = ?,`pfId` = ?,`categoryId` = ?,`merchant` = ?,`description` = ?,`source` = ?,`reference` = ?,`notes` = ?,`linkedTxnId` = ?,`scheduledPaymentId` = ?,`smsId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getDate());
        if (entity.getTime() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTime());
        }
        statement.bindLong(4, entity.getAmount());
        statement.bindString(5, entity.getType());
        statement.bindString(6, entity.getDirection());
        if (entity.getAccountId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getAccountId());
        }
        if (entity.getToAccountId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getToAccountId());
        }
        if (entity.getCardId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCardId());
        }
        if (entity.getRdId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getRdId());
        }
        if (entity.getFdId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getFdId());
        }
        if (entity.getPfId() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getPfId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getCategoryId());
        }
        if (entity.getMerchant() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getMerchant());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getDescription());
        }
        statement.bindString(16, entity.getSource());
        if (entity.getReference() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getReference());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getNotes());
        }
        if (entity.getLinkedTxnId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getLinkedTxnId());
        }
        if (entity.getScheduledPaymentId() == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.getScheduledPaymentId());
        }
        if (entity.getSmsId() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getSmsId());
        }
        statement.bindLong(22, entity.getCreatedAt());
        statement.bindLong(23, entity.getUpdatedAt());
        statement.bindString(24, entity.getId());
      }
    });
    this.__upsertionAdapterOfCategoryEntity = new EntityUpsertionAdapter<CategoryEntity>(new EntityInsertionAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_categories` (`id`,`name`,`kind`,`isDefault`,`archived`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getKind());
        final int _tmp = entity.isDefault() ? 1 : 0;
        statement.bindLong(4, _tmp);
        final int _tmp_1 = entity.getArchived() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
      }
    }, new EntityDeletionOrUpdateAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_categories` SET `id` = ?,`name` = ?,`kind` = ?,`isDefault` = ?,`archived` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getKind());
        final int _tmp = entity.isDefault() ? 1 : 0;
        statement.bindLong(4, _tmp);
        final int _tmp_1 = entity.getArchived() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
        statement.bindString(6, entity.getId());
      }
    });
    this.__upsertionAdapterOfCategoryRuleEntity = new EntityUpsertionAdapter<CategoryRuleEntity>(new EntityInsertionAdapter<CategoryRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_category_rules` (`id`,`pattern`,`categoryId`,`txnType`,`trusted`,`createdAt`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryRuleEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPattern());
        if (entity.getCategoryId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCategoryId());
        }
        if (entity.getTxnType() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getTxnType());
        }
        final int _tmp = entity.getTrusted() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<CategoryRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_category_rules` SET `id` = ?,`pattern` = ?,`categoryId` = ?,`txnType` = ?,`trusted` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryRuleEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPattern());
        if (entity.getCategoryId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCategoryId());
        }
        if (entity.getTxnType() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getTxnType());
        }
        final int _tmp = entity.getTrusted() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getCreatedAt());
        statement.bindString(7, entity.getId());
      }
    });
    this.__upsertionAdapterOfSmsEntity = new EntityUpsertionAdapter<SmsEntity>(new EntityInsertionAdapter<SmsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_sms` (`id`,`hash`,`sender`,`body`,`receivedAt`,`status`,`bankName`,`accountSuffix`,`cardSuffix`,`product`,`amount`,`direction`,`txnDate`,`txnTime`,`merchant`,`paymentMethod`,`upiRef`,`reference`,`narration`,`availableBalance`,`counterparty`,`isRefund`,`isReversal`,`suggestedType`,`suggestedCategoryId`,`matchedAccountId`,`matchedToAccountId`,`matchedCardId`,`matchedRdId`,`matchedFdId`,`transactionId`,`processedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SmsEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getHash());
        statement.bindString(3, entity.getSender());
        statement.bindString(4, entity.getBody());
        statement.bindLong(5, entity.getReceivedAt());
        statement.bindString(6, entity.getStatus());
        if (entity.getBankName() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBankName());
        }
        if (entity.getAccountSuffix() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getAccountSuffix());
        }
        if (entity.getCardSuffix() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCardSuffix());
        }
        if (entity.getProduct() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getProduct());
        }
        if (entity.getAmount() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getAmount());
        }
        if (entity.getDirection() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getDirection());
        }
        if (entity.getTxnDate() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getTxnDate());
        }
        if (entity.getTxnTime() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getTxnTime());
        }
        if (entity.getMerchant() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getMerchant());
        }
        if (entity.getPaymentMethod() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getPaymentMethod());
        }
        if (entity.getUpiRef() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getUpiRef());
        }
        if (entity.getReference() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getReference());
        }
        if (entity.getNarration() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getNarration());
        }
        if (entity.getAvailableBalance() == null) {
          statement.bindNull(20);
        } else {
          statement.bindLong(20, entity.getAvailableBalance());
        }
        if (entity.getCounterparty() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getCounterparty());
        }
        final int _tmp = entity.isRefund() ? 1 : 0;
        statement.bindLong(22, _tmp);
        final int _tmp_1 = entity.isReversal() ? 1 : 0;
        statement.bindLong(23, _tmp_1);
        if (entity.getSuggestedType() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getSuggestedType());
        }
        if (entity.getSuggestedCategoryId() == null) {
          statement.bindNull(25);
        } else {
          statement.bindString(25, entity.getSuggestedCategoryId());
        }
        if (entity.getMatchedAccountId() == null) {
          statement.bindNull(26);
        } else {
          statement.bindString(26, entity.getMatchedAccountId());
        }
        if (entity.getMatchedToAccountId() == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, entity.getMatchedToAccountId());
        }
        if (entity.getMatchedCardId() == null) {
          statement.bindNull(28);
        } else {
          statement.bindString(28, entity.getMatchedCardId());
        }
        if (entity.getMatchedRdId() == null) {
          statement.bindNull(29);
        } else {
          statement.bindString(29, entity.getMatchedRdId());
        }
        if (entity.getMatchedFdId() == null) {
          statement.bindNull(30);
        } else {
          statement.bindString(30, entity.getMatchedFdId());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(31);
        } else {
          statement.bindString(31, entity.getTransactionId());
        }
        if (entity.getProcessedAt() == null) {
          statement.bindNull(32);
        } else {
          statement.bindLong(32, entity.getProcessedAt());
        }
      }
    }, new EntityDeletionOrUpdateAdapter<SmsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_sms` SET `id` = ?,`hash` = ?,`sender` = ?,`body` = ?,`receivedAt` = ?,`status` = ?,`bankName` = ?,`accountSuffix` = ?,`cardSuffix` = ?,`product` = ?,`amount` = ?,`direction` = ?,`txnDate` = ?,`txnTime` = ?,`merchant` = ?,`paymentMethod` = ?,`upiRef` = ?,`reference` = ?,`narration` = ?,`availableBalance` = ?,`counterparty` = ?,`isRefund` = ?,`isReversal` = ?,`suggestedType` = ?,`suggestedCategoryId` = ?,`matchedAccountId` = ?,`matchedToAccountId` = ?,`matchedCardId` = ?,`matchedRdId` = ?,`matchedFdId` = ?,`transactionId` = ?,`processedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SmsEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getHash());
        statement.bindString(3, entity.getSender());
        statement.bindString(4, entity.getBody());
        statement.bindLong(5, entity.getReceivedAt());
        statement.bindString(6, entity.getStatus());
        if (entity.getBankName() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBankName());
        }
        if (entity.getAccountSuffix() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getAccountSuffix());
        }
        if (entity.getCardSuffix() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCardSuffix());
        }
        if (entity.getProduct() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getProduct());
        }
        if (entity.getAmount() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getAmount());
        }
        if (entity.getDirection() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getDirection());
        }
        if (entity.getTxnDate() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getTxnDate());
        }
        if (entity.getTxnTime() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getTxnTime());
        }
        if (entity.getMerchant() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getMerchant());
        }
        if (entity.getPaymentMethod() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getPaymentMethod());
        }
        if (entity.getUpiRef() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getUpiRef());
        }
        if (entity.getReference() == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, entity.getReference());
        }
        if (entity.getNarration() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getNarration());
        }
        if (entity.getAvailableBalance() == null) {
          statement.bindNull(20);
        } else {
          statement.bindLong(20, entity.getAvailableBalance());
        }
        if (entity.getCounterparty() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getCounterparty());
        }
        final int _tmp = entity.isRefund() ? 1 : 0;
        statement.bindLong(22, _tmp);
        final int _tmp_1 = entity.isReversal() ? 1 : 0;
        statement.bindLong(23, _tmp_1);
        if (entity.getSuggestedType() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getSuggestedType());
        }
        if (entity.getSuggestedCategoryId() == null) {
          statement.bindNull(25);
        } else {
          statement.bindString(25, entity.getSuggestedCategoryId());
        }
        if (entity.getMatchedAccountId() == null) {
          statement.bindNull(26);
        } else {
          statement.bindString(26, entity.getMatchedAccountId());
        }
        if (entity.getMatchedToAccountId() == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, entity.getMatchedToAccountId());
        }
        if (entity.getMatchedCardId() == null) {
          statement.bindNull(28);
        } else {
          statement.bindString(28, entity.getMatchedCardId());
        }
        if (entity.getMatchedRdId() == null) {
          statement.bindNull(29);
        } else {
          statement.bindString(29, entity.getMatchedRdId());
        }
        if (entity.getMatchedFdId() == null) {
          statement.bindNull(30);
        } else {
          statement.bindString(30, entity.getMatchedFdId());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(31);
        } else {
          statement.bindString(31, entity.getTransactionId());
        }
        if (entity.getProcessedAt() == null) {
          statement.bindNull(32);
        } else {
          statement.bindLong(32, entity.getProcessedAt());
        }
        statement.bindString(33, entity.getId());
      }
    });
    this.__upsertionAdapterOfCreditCardEntity = new EntityUpsertionAdapter<CreditCardEntity>(new EntityInsertionAdapter<CreditCardEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_cards` (`id`,`bankName`,`name`,`maskedNumber`,`creditLimit`,`openingOutstanding`,`openingDate`,`billingDay`,`statementDay`,`dueDay`,`annualFee`,`rewardPoints`,`status`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CreditCardEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getMaskedNumber());
        statement.bindLong(5, entity.getCreditLimit());
        statement.bindLong(6, entity.getOpeningOutstanding());
        statement.bindString(7, entity.getOpeningDate());
        statement.bindLong(8, entity.getBillingDay());
        statement.bindLong(9, entity.getStatementDay());
        statement.bindLong(10, entity.getDueDay());
        statement.bindLong(11, entity.getAnnualFee());
        statement.bindLong(12, entity.getRewardPoints());
        statement.bindString(13, entity.getStatus());
        statement.bindLong(14, entity.getCreatedAt());
        statement.bindLong(15, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<CreditCardEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_cards` SET `id` = ?,`bankName` = ?,`name` = ?,`maskedNumber` = ?,`creditLimit` = ?,`openingOutstanding` = ?,`openingDate` = ?,`billingDay` = ?,`statementDay` = ?,`dueDay` = ?,`annualFee` = ?,`rewardPoints` = ?,`status` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CreditCardEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getMaskedNumber());
        statement.bindLong(5, entity.getCreditLimit());
        statement.bindLong(6, entity.getOpeningOutstanding());
        statement.bindString(7, entity.getOpeningDate());
        statement.bindLong(8, entity.getBillingDay());
        statement.bindLong(9, entity.getStatementDay());
        statement.bindLong(10, entity.getDueDay());
        statement.bindLong(11, entity.getAnnualFee());
        statement.bindLong(12, entity.getRewardPoints());
        statement.bindString(13, entity.getStatus());
        statement.bindLong(14, entity.getCreatedAt());
        statement.bindLong(15, entity.getUpdatedAt());
        statement.bindString(16, entity.getId());
      }
    });
    this.__upsertionAdapterOfCardStatementEntity = new EntityUpsertionAdapter<CardStatementEntity>(new EntityInsertionAdapter<CardStatementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_card_statements` (`id`,`cardId`,`statementDate`,`dueDate`,`totalDue`,`minimumDue`,`notes`,`createdAt`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CardStatementEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCardId());
        statement.bindString(3, entity.getStatementDate());
        statement.bindString(4, entity.getDueDate());
        statement.bindLong(5, entity.getTotalDue());
        statement.bindLong(6, entity.getMinimumDue());
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<CardStatementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_card_statements` SET `id` = ?,`cardId` = ?,`statementDate` = ?,`dueDate` = ?,`totalDue` = ?,`minimumDue` = ?,`notes` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CardStatementEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCardId());
        statement.bindString(3, entity.getStatementDate());
        statement.bindString(4, entity.getDueDate());
        statement.bindLong(5, entity.getTotalDue());
        statement.bindLong(6, entity.getMinimumDue());
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindString(9, entity.getId());
      }
    });
    this.__upsertionAdapterOfScheduledPaymentEntity = new EntityUpsertionAdapter<ScheduledPaymentEntity>(new EntityInsertionAdapter<ScheduledPaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_scheduled` (`id`,`name`,`amount`,`kind`,`accountId`,`cardId`,`toAccountId`,`categoryId`,`frequency`,`startDate`,`nextDueDate`,`endDate`,`reminderDaysBefore`,`status`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScheduledPaymentEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getAmount());
        statement.bindString(4, entity.getKind());
        if (entity.getAccountId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getAccountId());
        }
        if (entity.getCardId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getCardId());
        }
        if (entity.getToAccountId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getToAccountId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getCategoryId());
        }
        statement.bindString(9, entity.getFrequency());
        statement.bindString(10, entity.getStartDate());
        statement.bindString(11, entity.getNextDueDate());
        if (entity.getEndDate() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getEndDate());
        }
        statement.bindLong(13, entity.getReminderDaysBefore());
        statement.bindString(14, entity.getStatus());
        statement.bindLong(15, entity.getCreatedAt());
        statement.bindLong(16, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<ScheduledPaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_scheduled` SET `id` = ?,`name` = ?,`amount` = ?,`kind` = ?,`accountId` = ?,`cardId` = ?,`toAccountId` = ?,`categoryId` = ?,`frequency` = ?,`startDate` = ?,`nextDueDate` = ?,`endDate` = ?,`reminderDaysBefore` = ?,`status` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScheduledPaymentEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getAmount());
        statement.bindString(4, entity.getKind());
        if (entity.getAccountId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getAccountId());
        }
        if (entity.getCardId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getCardId());
        }
        if (entity.getToAccountId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getToAccountId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getCategoryId());
        }
        statement.bindString(9, entity.getFrequency());
        statement.bindString(10, entity.getStartDate());
        statement.bindString(11, entity.getNextDueDate());
        if (entity.getEndDate() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getEndDate());
        }
        statement.bindLong(13, entity.getReminderDaysBefore());
        statement.bindString(14, entity.getStatus());
        statement.bindLong(15, entity.getCreatedAt());
        statement.bindLong(16, entity.getUpdatedAt());
        statement.bindString(17, entity.getId());
      }
    });
    this.__upsertionAdapterOfScheduledOccurrenceEntity = new EntityUpsertionAdapter<ScheduledOccurrenceEntity>(new EntityInsertionAdapter<ScheduledOccurrenceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_scheduled_occurrences` (`id`,`paymentId`,`dueDate`,`status`,`actualDate`,`transactionId`,`actedAt`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScheduledOccurrenceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPaymentId());
        statement.bindString(3, entity.getDueDate());
        statement.bindString(4, entity.getStatus());
        if (entity.getActualDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getActualDate());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getTransactionId());
        }
        statement.bindLong(7, entity.getActedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<ScheduledOccurrenceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_scheduled_occurrences` SET `id` = ?,`paymentId` = ?,`dueDate` = ?,`status` = ?,`actualDate` = ?,`transactionId` = ?,`actedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScheduledOccurrenceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPaymentId());
        statement.bindString(3, entity.getDueDate());
        statement.bindString(4, entity.getStatus());
        if (entity.getActualDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getActualDate());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getTransactionId());
        }
        statement.bindLong(7, entity.getActedAt());
        statement.bindString(8, entity.getId());
      }
    });
    this.__upsertionAdapterOfRecurringDepositEntity = new EntityUpsertionAdapter<RecurringDepositEntity>(new EntityInsertionAdapter<RecurringDepositEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_rds` (`id`,`bankName`,`name`,`monthlyInstallment`,`interestRate`,`tenureMonths`,`startDate`,`maturityDate`,`compounding`,`linkedAccountId`,`accountNumber`,`status`,`closedDate`,`actualMaturityAmount`,`penaltyRate`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RecurringDepositEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindLong(4, entity.getMonthlyInstallment());
        statement.bindDouble(5, entity.getInterestRate());
        statement.bindLong(6, entity.getTenureMonths());
        statement.bindString(7, entity.getStartDate());
        statement.bindString(8, entity.getMaturityDate());
        statement.bindString(9, entity.getCompounding());
        if (entity.getLinkedAccountId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getLinkedAccountId());
        }
        statement.bindString(11, entity.getAccountNumber());
        statement.bindString(12, entity.getStatus());
        if (entity.getClosedDate() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getClosedDate());
        }
        if (entity.getActualMaturityAmount() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getActualMaturityAmount());
        }
        if (entity.getPenaltyRate() == null) {
          statement.bindNull(15);
        } else {
          statement.bindDouble(15, entity.getPenaltyRate());
        }
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<RecurringDepositEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_rds` SET `id` = ?,`bankName` = ?,`name` = ?,`monthlyInstallment` = ?,`interestRate` = ?,`tenureMonths` = ?,`startDate` = ?,`maturityDate` = ?,`compounding` = ?,`linkedAccountId` = ?,`accountNumber` = ?,`status` = ?,`closedDate` = ?,`actualMaturityAmount` = ?,`penaltyRate` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RecurringDepositEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindLong(4, entity.getMonthlyInstallment());
        statement.bindDouble(5, entity.getInterestRate());
        statement.bindLong(6, entity.getTenureMonths());
        statement.bindString(7, entity.getStartDate());
        statement.bindString(8, entity.getMaturityDate());
        statement.bindString(9, entity.getCompounding());
        if (entity.getLinkedAccountId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getLinkedAccountId());
        }
        statement.bindString(11, entity.getAccountNumber());
        statement.bindString(12, entity.getStatus());
        if (entity.getClosedDate() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getClosedDate());
        }
        if (entity.getActualMaturityAmount() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getActualMaturityAmount());
        }
        if (entity.getPenaltyRate() == null) {
          statement.bindNull(15);
        } else {
          statement.bindDouble(15, entity.getPenaltyRate());
        }
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
        statement.bindString(18, entity.getId());
      }
    });
    this.__upsertionAdapterOfRdInstallmentEntity = new EntityUpsertionAdapter<RdInstallmentEntity>(new EntityInsertionAdapter<RdInstallmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_rd_installments` (`id`,`rdId`,`installmentNo`,`dueDate`,`amount`,`status`,`paidDate`,`transactionId`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RdInstallmentEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getRdId());
        statement.bindLong(3, entity.getInstallmentNo());
        statement.bindString(4, entity.getDueDate());
        statement.bindLong(5, entity.getAmount());
        statement.bindString(6, entity.getStatus());
        if (entity.getPaidDate() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPaidDate());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTransactionId());
        }
      }
    }, new EntityDeletionOrUpdateAdapter<RdInstallmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_rd_installments` SET `id` = ?,`rdId` = ?,`installmentNo` = ?,`dueDate` = ?,`amount` = ?,`status` = ?,`paidDate` = ?,`transactionId` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RdInstallmentEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getRdId());
        statement.bindLong(3, entity.getInstallmentNo());
        statement.bindString(4, entity.getDueDate());
        statement.bindLong(5, entity.getAmount());
        statement.bindString(6, entity.getStatus());
        if (entity.getPaidDate() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPaidDate());
        }
        if (entity.getTransactionId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTransactionId());
        }
        statement.bindString(9, entity.getId());
      }
    });
    this.__upsertionAdapterOfFixedDepositEntity = new EntityUpsertionAdapter<FixedDepositEntity>(new EntityInsertionAdapter<FixedDepositEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_fds` (`id`,`bankName`,`name`,`principal`,`interestRate`,`startDate`,`maturityDate`,`compounding`,`payoutType`,`linkedAccountId`,`accountNumber`,`maturityInstruction`,`status`,`previousFdId`,`closedDate`,`actualMaturityAmount`,`penaltyRate`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FixedDepositEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindLong(4, entity.getPrincipal());
        statement.bindDouble(5, entity.getInterestRate());
        statement.bindString(6, entity.getStartDate());
        statement.bindString(7, entity.getMaturityDate());
        statement.bindString(8, entity.getCompounding());
        statement.bindString(9, entity.getPayoutType());
        if (entity.getLinkedAccountId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getLinkedAccountId());
        }
        statement.bindString(11, entity.getAccountNumber());
        statement.bindString(12, entity.getMaturityInstruction());
        statement.bindString(13, entity.getStatus());
        if (entity.getPreviousFdId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getPreviousFdId());
        }
        if (entity.getClosedDate() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getClosedDate());
        }
        if (entity.getActualMaturityAmount() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getActualMaturityAmount());
        }
        if (entity.getPenaltyRate() == null) {
          statement.bindNull(17);
        } else {
          statement.bindDouble(17, entity.getPenaltyRate());
        }
        statement.bindLong(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<FixedDepositEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_fds` SET `id` = ?,`bankName` = ?,`name` = ?,`principal` = ?,`interestRate` = ?,`startDate` = ?,`maturityDate` = ?,`compounding` = ?,`payoutType` = ?,`linkedAccountId` = ?,`accountNumber` = ?,`maturityInstruction` = ?,`status` = ?,`previousFdId` = ?,`closedDate` = ?,`actualMaturityAmount` = ?,`penaltyRate` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FixedDepositEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getBankName());
        statement.bindString(3, entity.getName());
        statement.bindLong(4, entity.getPrincipal());
        statement.bindDouble(5, entity.getInterestRate());
        statement.bindString(6, entity.getStartDate());
        statement.bindString(7, entity.getMaturityDate());
        statement.bindString(8, entity.getCompounding());
        statement.bindString(9, entity.getPayoutType());
        if (entity.getLinkedAccountId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getLinkedAccountId());
        }
        statement.bindString(11, entity.getAccountNumber());
        statement.bindString(12, entity.getMaturityInstruction());
        statement.bindString(13, entity.getStatus());
        if (entity.getPreviousFdId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getPreviousFdId());
        }
        if (entity.getClosedDate() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getClosedDate());
        }
        if (entity.getActualMaturityAmount() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getActualMaturityAmount());
        }
        if (entity.getPenaltyRate() == null) {
          statement.bindNull(17);
        } else {
          statement.bindDouble(17, entity.getPenaltyRate());
        }
        statement.bindLong(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getUpdatedAt());
        statement.bindString(20, entity.getId());
      }
    });
    this.__upsertionAdapterOfFdPayoutEntity = new EntityUpsertionAdapter<FdPayoutEntity>(new EntityInsertionAdapter<FdPayoutEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_fd_payouts` (`id`,`fdId`,`date`,`amount`,`kind`,`transactionId`,`createdAt`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FdPayoutEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getFdId());
        statement.bindString(3, entity.getDate());
        statement.bindLong(4, entity.getAmount());
        statement.bindString(5, entity.getKind());
        if (entity.getTransactionId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getTransactionId());
        }
        statement.bindLong(7, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<FdPayoutEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_fd_payouts` SET `id` = ?,`fdId` = ?,`date` = ?,`amount` = ?,`kind` = ?,`transactionId` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FdPayoutEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getFdId());
        statement.bindString(3, entity.getDate());
        statement.bindLong(4, entity.getAmount());
        statement.bindString(5, entity.getKind());
        if (entity.getTransactionId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getTransactionId());
        }
        statement.bindLong(7, entity.getCreatedAt());
        statement.bindString(8, entity.getId());
      }
    });
    this.__upsertionAdapterOfPfAccountEntity = new EntityUpsertionAdapter<PfAccountEntity>(new EntityInsertionAdapter<PfAccountEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_pf_accounts` (`id`,`uan`,`memberId`,`employer`,`joiningDate`,`exitDate`,`openingEmployee`,`openingEmployer`,`openingEps`,`basicDa`,`employeeRate`,`employerRate`,`epsWageCeiling`,`annualInterestRate`,`status`,`previousPfId`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PfAccountEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUan());
        statement.bindString(3, entity.getMemberId());
        statement.bindString(4, entity.getEmployer());
        statement.bindString(5, entity.getJoiningDate());
        if (entity.getExitDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExitDate());
        }
        statement.bindLong(7, entity.getOpeningEmployee());
        statement.bindLong(8, entity.getOpeningEmployer());
        statement.bindLong(9, entity.getOpeningEps());
        statement.bindLong(10, entity.getBasicDa());
        statement.bindDouble(11, entity.getEmployeeRate());
        statement.bindDouble(12, entity.getEmployerRate());
        statement.bindLong(13, entity.getEpsWageCeiling());
        statement.bindDouble(14, entity.getAnnualInterestRate());
        statement.bindString(15, entity.getStatus());
        if (entity.getPreviousPfId() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getPreviousPfId());
        }
        statement.bindLong(17, entity.getCreatedAt());
        statement.bindLong(18, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<PfAccountEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_pf_accounts` SET `id` = ?,`uan` = ?,`memberId` = ?,`employer` = ?,`joiningDate` = ?,`exitDate` = ?,`openingEmployee` = ?,`openingEmployer` = ?,`openingEps` = ?,`basicDa` = ?,`employeeRate` = ?,`employerRate` = ?,`epsWageCeiling` = ?,`annualInterestRate` = ?,`status` = ?,`previousPfId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PfAccountEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUan());
        statement.bindString(3, entity.getMemberId());
        statement.bindString(4, entity.getEmployer());
        statement.bindString(5, entity.getJoiningDate());
        if (entity.getExitDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExitDate());
        }
        statement.bindLong(7, entity.getOpeningEmployee());
        statement.bindLong(8, entity.getOpeningEmployer());
        statement.bindLong(9, entity.getOpeningEps());
        statement.bindLong(10, entity.getBasicDa());
        statement.bindDouble(11, entity.getEmployeeRate());
        statement.bindDouble(12, entity.getEmployerRate());
        statement.bindLong(13, entity.getEpsWageCeiling());
        statement.bindDouble(14, entity.getAnnualInterestRate());
        statement.bindString(15, entity.getStatus());
        if (entity.getPreviousPfId() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getPreviousPfId());
        }
        statement.bindLong(17, entity.getCreatedAt());
        statement.bindLong(18, entity.getUpdatedAt());
        statement.bindString(19, entity.getId());
      }
    });
    this.__upsertionAdapterOfPfEntryEntity = new EntityUpsertionAdapter<PfEntryEntity>(new EntityInsertionAdapter<PfEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_pf_entries` (`id`,`pfId`,`month`,`kind`,`employee`,`employer`,`eps`,`isExpected`,`notes`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PfEntryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPfId());
        statement.bindString(3, entity.getMonth());
        statement.bindString(4, entity.getKind());
        statement.bindLong(5, entity.getEmployee());
        statement.bindLong(6, entity.getEmployer());
        statement.bindLong(7, entity.getEps());
        final int _tmp = entity.isExpected() ? 1 : 0;
        statement.bindLong(8, _tmp);
        if (entity.getNotes() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getNotes());
        }
        statement.bindLong(10, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<PfEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_pf_entries` SET `id` = ?,`pfId` = ?,`month` = ?,`kind` = ?,`employee` = ?,`employer` = ?,`eps` = ?,`isExpected` = ?,`notes` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PfEntryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPfId());
        statement.bindString(3, entity.getMonth());
        statement.bindString(4, entity.getKind());
        statement.bindLong(5, entity.getEmployee());
        statement.bindLong(6, entity.getEmployer());
        statement.bindLong(7, entity.getEps());
        final int _tmp = entity.isExpected() ? 1 : 0;
        statement.bindLong(8, _tmp);
        if (entity.getNotes() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getNotes());
        }
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindString(11, entity.getId());
      }
    });
    this.__upsertionAdapterOfManualItemEntity = new EntityUpsertionAdapter<ManualItemEntity>(new EntityInsertionAdapter<ManualItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_manual_items` (`id`,`kind`,`category`,`name`,`value`,`asOfDate`,`notes`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ManualItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getKind());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getName());
        statement.bindLong(5, entity.getValue());
        statement.bindString(6, entity.getAsOfDate());
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<ManualItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_manual_items` SET `id` = ?,`kind` = ?,`category` = ?,`name` = ?,`value` = ?,`asOfDate` = ?,`notes` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ManualItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getKind());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getName());
        statement.bindLong(5, entity.getValue());
        statement.bindString(6, entity.getAsOfDate());
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        statement.bindString(10, entity.getId());
      }
    });
    this.__upsertionAdapterOfNetWorthSnapshotEntity = new EntityUpsertionAdapter<NetWorthSnapshotEntity>(new EntityInsertionAdapter<NetWorthSnapshotEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_networth_snapshots` (`yearMonth`,`assets`,`liabilities`,`takenAt`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NetWorthSnapshotEntity entity) {
        statement.bindString(1, entity.getYearMonth());
        statement.bindLong(2, entity.getAssets());
        statement.bindLong(3, entity.getLiabilities());
        statement.bindLong(4, entity.getTakenAt());
      }
    }, new EntityDeletionOrUpdateAdapter<NetWorthSnapshotEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_networth_snapshots` SET `yearMonth` = ?,`assets` = ?,`liabilities` = ?,`takenAt` = ? WHERE `yearMonth` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NetWorthSnapshotEntity entity) {
        statement.bindString(1, entity.getYearMonth());
        statement.bindLong(2, entity.getAssets());
        statement.bindLong(3, entity.getLiabilities());
        statement.bindLong(4, entity.getTakenAt());
        statement.bindString(5, entity.getYearMonth());
      }
    });
    this.__upsertionAdapterOfReconciliationEntity = new EntityUpsertionAdapter<ReconciliationEntity>(new EntityInsertionAdapter<ReconciliationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_reconciliations` (`id`,`targetType`,`targetId`,`date`,`reported`,`calculated`,`adjustmentTxnId`,`source`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReconciliationEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTargetType());
        statement.bindString(3, entity.getTargetId());
        statement.bindString(4, entity.getDate());
        statement.bindLong(5, entity.getReported());
        statement.bindLong(6, entity.getCalculated());
        if (entity.getAdjustmentTxnId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getAdjustmentTxnId());
        }
        statement.bindString(8, entity.getSource());
        statement.bindLong(9, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<ReconciliationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_reconciliations` SET `id` = ?,`targetType` = ?,`targetId` = ?,`date` = ?,`reported` = ?,`calculated` = ?,`adjustmentTxnId` = ?,`source` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReconciliationEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTargetType());
        statement.bindString(3, entity.getTargetId());
        statement.bindString(4, entity.getDate());
        statement.bindLong(5, entity.getReported());
        statement.bindLong(6, entity.getCalculated());
        if (entity.getAdjustmentTxnId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getAdjustmentTxnId());
        }
        statement.bindString(8, entity.getSource());
        statement.bindLong(9, entity.getCreatedAt());
        statement.bindString(10, entity.getId());
      }
    });
    this.__upsertionAdapterOfSavedCalculationEntity = new EntityUpsertionAdapter<SavedCalculationEntity>(new EntityInsertionAdapter<SavedCalculationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_saved_calculations` (`id`,`calculator`,`name`,`inputs`,`createdAt`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SavedCalculationEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCalculator());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getInputs());
        statement.bindLong(5, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<SavedCalculationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_saved_calculations` SET `id` = ?,`calculator` = ?,`name` = ?,`inputs` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SavedCalculationEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCalculator());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getInputs());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindString(6, entity.getId());
      }
    });
    this.__upsertionAdapterOfAuditEntity = new EntityUpsertionAdapter<AuditEntity>(new EntityInsertionAdapter<AuditEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `fin_audit` (`id`,`at`,`entity`,`entityId`,`action`,`details`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AuditEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getAt());
        statement.bindString(3, entity.getEntity());
        statement.bindString(4, entity.getEntityId());
        statement.bindString(5, entity.getAction());
        statement.bindString(6, entity.getDetails());
      }
    }, new EntityDeletionOrUpdateAdapter<AuditEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `fin_audit` SET `id` = ?,`at` = ?,`entity` = ?,`entityId` = ?,`action` = ?,`details` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AuditEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getAt());
        statement.bindString(3, entity.getEntity());
        statement.bindString(4, entity.getEntityId());
        statement.bindString(5, entity.getAction());
        statement.bindString(6, entity.getDetails());
        statement.bindString(7, entity.getId());
      }
    });
  }

  @Override
  public Object insertSms(final SmsEntity item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSmsEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAudit(final AuditEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAuditEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteTransaction(final TransactionEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTransactionEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteRule(final CategoryRuleEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfCategoryRuleEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteStatement(final CardStatementEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfCardStatementEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePfEntry(final PfEntryEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPfEntryEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteManualItem(final ManualItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfManualItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSavedCalculation(final SavedCalculationEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSavedCalculationEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePayoutsByTxn(final String txnId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeletePayoutsByTxn.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, txnId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeletePayoutsByTxn.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDueInstallments(final String rdId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDueInstallments.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, rdId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteDueInstallments.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAccounts(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAccounts.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAccounts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearTransactions(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearTransactions.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearTransactions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearCategories(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearCategories.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearCategories.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearRules(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearRules.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearRules.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearSms(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearSms.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearSms.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearCards(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearCards.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearCards.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearStatements(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearStatements.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearStatements.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearScheduled(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearScheduled.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearScheduled.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearOccurrences(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearOccurrences.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearOccurrences.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearRds(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearRds.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearRds.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearRdInstallments(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearRdInstallments.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearRdInstallments.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearFds(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearFds.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearFds.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearFdPayouts(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearFdPayouts.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearFdPayouts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearPfAccounts(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearPfAccounts.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearPfAccounts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearPfEntries(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearPfEntries.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearPfEntries.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearManualItems(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearManualItems.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearManualItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearSnapshots(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearSnapshots.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearSnapshots.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearReconciliations(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearReconciliations.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearReconciliations.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAudit(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAudit.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAudit.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearSavedCalculations(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearSavedCalculations.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearSavedCalculations.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAccount(final AccountEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfAccountEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertTransaction(final TransactionEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfTransactionEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCategory(final CategoryEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCategoryEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRule(final CategoryRuleEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCategoryRuleEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSms(final SmsEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfSmsEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCard(final CreditCardEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCreditCardEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertStatement(final CardStatementEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCardStatementEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertScheduled(final ScheduledPaymentEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfScheduledPaymentEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertOccurrence(final ScheduledOccurrenceEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfScheduledOccurrenceEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRd(final RecurringDepositEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfRecurringDepositEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRdInstallment(final RdInstallmentEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfRdInstallmentEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRdInstallmentList(final List<RdInstallmentEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfRdInstallmentEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFd(final FixedDepositEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFixedDepositEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFdPayout(final FdPayoutEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFdPayoutEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertPfAccount(final PfAccountEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfPfAccountEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertPfEntry(final PfEntryEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfPfEntryEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertManualItem(final ManualItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfManualItemEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSnapshot(final NetWorthSnapshotEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfNetWorthSnapshotEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertReconciliation(final ReconciliationEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfReconciliationEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSavedCalculation(final SavedCalculationEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfSavedCalculationEntity.upsert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAccounts(final List<AccountEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfAccountEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertTransactions(final List<TransactionEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfTransactionEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCategories(final List<CategoryEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCategoryEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRules(final List<CategoryRuleEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCategoryRuleEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSmsList(final List<SmsEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfSmsEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertCards(final List<CreditCardEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCreditCardEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertStatements(final List<CardStatementEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfCardStatementEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertScheduledList(final List<ScheduledPaymentEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfScheduledPaymentEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertOccurrences(final List<ScheduledOccurrenceEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfScheduledOccurrenceEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRds(final List<RecurringDepositEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfRecurringDepositEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRdInstallments(final List<RdInstallmentEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfRdInstallmentEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFds(final List<FixedDepositEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFixedDepositEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFdPayouts(final List<FdPayoutEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFdPayoutEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertPfAccounts(final List<PfAccountEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfPfAccountEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertPfEntries(final List<PfEntryEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfPfEntryEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertManualItems(final List<ManualItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfManualItemEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSnapshots(final List<NetWorthSnapshotEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfNetWorthSnapshotEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertReconciliations(final List<ReconciliationEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfReconciliationEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAuditList(final List<AuditEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfAuditEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSavedCalculations(final List<SavedCalculationEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfSavedCalculationEntity.upsert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AccountEntity>> accounts() {
    final String _sql = "SELECT * FROM fin_accounts ORDER BY name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_accounts"}, new Callable<List<AccountEntity>>() {
      @Override
      @NonNull
      public List<AccountEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMaskedNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "maskedNumber");
          final int _cursorIndexOfOpeningBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBalance");
          final int _cursorIndexOfOpeningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "openingDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLowBalanceThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "lowBalanceThreshold");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<AccountEntity> _result = new ArrayList<AccountEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccountEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpMaskedNumber;
            _tmpMaskedNumber = _cursor.getString(_cursorIndexOfMaskedNumber);
            final long _tmpOpeningBalance;
            _tmpOpeningBalance = _cursor.getLong(_cursorIndexOfOpeningBalance);
            final String _tmpOpeningDate;
            _tmpOpeningDate = _cursor.getString(_cursorIndexOfOpeningDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpLowBalanceThreshold;
            if (_cursor.isNull(_cursorIndexOfLowBalanceThreshold)) {
              _tmpLowBalanceThreshold = null;
            } else {
              _tmpLowBalanceThreshold = _cursor.getLong(_cursorIndexOfLowBalanceThreshold);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new AccountEntity(_tmpId,_tmpName,_tmpBankName,_tmpType,_tmpMaskedNumber,_tmpOpeningBalance,_tmpOpeningDate,_tmpStatus,_tmpLowBalanceThreshold,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TransactionEntity>> transactions() {
    final String _sql = "SELECT * FROM fin_transactions ORDER BY date DESC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_transactions"}, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfLinkedTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedTxnId");
          final int _cursorIndexOfScheduledPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledPaymentId");
          final int _cursorIndexOfSmsId = CursorUtil.getColumnIndexOrThrow(_cursor, "smsId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpTime;
            if (_cursor.isNull(_cursorIndexOfTime)) {
              _tmpTime = null;
            } else {
              _tmpTime = _cursor.getString(_cursorIndexOfTime);
            }
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpDirection;
            _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpRdId;
            if (_cursor.isNull(_cursorIndexOfRdId)) {
              _tmpRdId = null;
            } else {
              _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            }
            final String _tmpFdId;
            if (_cursor.isNull(_cursorIndexOfFdId)) {
              _tmpFdId = null;
            } else {
              _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            }
            final String _tmpPfId;
            if (_cursor.isNull(_cursorIndexOfPfId)) {
              _tmpPfId = null;
            } else {
              _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpLinkedTxnId;
            if (_cursor.isNull(_cursorIndexOfLinkedTxnId)) {
              _tmpLinkedTxnId = null;
            } else {
              _tmpLinkedTxnId = _cursor.getString(_cursorIndexOfLinkedTxnId);
            }
            final String _tmpScheduledPaymentId;
            if (_cursor.isNull(_cursorIndexOfScheduledPaymentId)) {
              _tmpScheduledPaymentId = null;
            } else {
              _tmpScheduledPaymentId = _cursor.getString(_cursorIndexOfScheduledPaymentId);
            }
            final String _tmpSmsId;
            if (_cursor.isNull(_cursorIndexOfSmsId)) {
              _tmpSmsId = null;
            } else {
              _tmpSmsId = _cursor.getString(_cursorIndexOfSmsId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TransactionEntity(_tmpId,_tmpDate,_tmpTime,_tmpAmount,_tmpType,_tmpDirection,_tmpAccountId,_tmpToAccountId,_tmpCardId,_tmpRdId,_tmpFdId,_tmpPfId,_tmpCategoryId,_tmpMerchant,_tmpDescription,_tmpSource,_tmpReference,_tmpNotes,_tmpLinkedTxnId,_tmpScheduledPaymentId,_tmpSmsId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<CategoryEntity>> categories() {
    final String _sql = "SELECT * FROM fin_categories ORDER BY kind, name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_categories"}, new Callable<List<CategoryEntity>>() {
      @Override
      @NonNull
      public List<CategoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfIsDefault = CursorUtil.getColumnIndexOrThrow(_cursor, "isDefault");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final List<CategoryEntity> _result = new ArrayList<CategoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final boolean _tmpIsDefault;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDefault);
            _tmpIsDefault = _tmp != 0;
            final boolean _tmpArchived;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
            _tmpArchived = _tmp_1 != 0;
            _item = new CategoryEntity(_tmpId,_tmpName,_tmpKind,_tmpIsDefault,_tmpArchived);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<CategoryRuleEntity>> rules() {
    final String _sql = "SELECT * FROM fin_category_rules ORDER BY pattern COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_category_rules"}, new Callable<List<CategoryRuleEntity>>() {
      @Override
      @NonNull
      public List<CategoryRuleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPattern = CursorUtil.getColumnIndexOrThrow(_cursor, "pattern");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfTxnType = CursorUtil.getColumnIndexOrThrow(_cursor, "txnType");
          final int _cursorIndexOfTrusted = CursorUtil.getColumnIndexOrThrow(_cursor, "trusted");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<CategoryRuleEntity> _result = new ArrayList<CategoryRuleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryRuleEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPattern;
            _tmpPattern = _cursor.getString(_cursorIndexOfPattern);
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpTxnType;
            if (_cursor.isNull(_cursorIndexOfTxnType)) {
              _tmpTxnType = null;
            } else {
              _tmpTxnType = _cursor.getString(_cursorIndexOfTxnType);
            }
            final boolean _tmpTrusted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfTrusted);
            _tmpTrusted = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CategoryRuleEntity(_tmpId,_tmpPattern,_tmpCategoryId,_tmpTxnType,_tmpTrusted,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<SmsEntity>> sms() {
    final String _sql = "SELECT * FROM fin_sms ORDER BY receivedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_sms"}, new Callable<List<SmsEntity>>() {
      @Override
      @NonNull
      public List<SmsEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfHash = CursorUtil.getColumnIndexOrThrow(_cursor, "hash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfAccountSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "accountSuffix");
          final int _cursorIndexOfCardSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "cardSuffix");
          final int _cursorIndexOfProduct = CursorUtil.getColumnIndexOrThrow(_cursor, "product");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfTxnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "txnDate");
          final int _cursorIndexOfTxnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "txnTime");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfUpiRef = CursorUtil.getColumnIndexOrThrow(_cursor, "upiRef");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNarration = CursorUtil.getColumnIndexOrThrow(_cursor, "narration");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfCounterparty = CursorUtil.getColumnIndexOrThrow(_cursor, "counterparty");
          final int _cursorIndexOfIsRefund = CursorUtil.getColumnIndexOrThrow(_cursor, "isRefund");
          final int _cursorIndexOfIsReversal = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversal");
          final int _cursorIndexOfSuggestedType = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedType");
          final int _cursorIndexOfSuggestedCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedCategoryId");
          final int _cursorIndexOfMatchedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedAccountId");
          final int _cursorIndexOfMatchedToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedToAccountId");
          final int _cursorIndexOfMatchedCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedCardId");
          final int _cursorIndexOfMatchedRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedRdId");
          final int _cursorIndexOfMatchedFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedFdId");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
          final List<SmsEntity> _result = new ArrayList<SmsEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SmsEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpHash;
            _tmpHash = _cursor.getString(_cursorIndexOfHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final String _tmpBody;
            _tmpBody = _cursor.getString(_cursorIndexOfBody);
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpBankName;
            if (_cursor.isNull(_cursorIndexOfBankName)) {
              _tmpBankName = null;
            } else {
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            }
            final String _tmpAccountSuffix;
            if (_cursor.isNull(_cursorIndexOfAccountSuffix)) {
              _tmpAccountSuffix = null;
            } else {
              _tmpAccountSuffix = _cursor.getString(_cursorIndexOfAccountSuffix);
            }
            final String _tmpCardSuffix;
            if (_cursor.isNull(_cursorIndexOfCardSuffix)) {
              _tmpCardSuffix = null;
            } else {
              _tmpCardSuffix = _cursor.getString(_cursorIndexOfCardSuffix);
            }
            final String _tmpProduct;
            if (_cursor.isNull(_cursorIndexOfProduct)) {
              _tmpProduct = null;
            } else {
              _tmpProduct = _cursor.getString(_cursorIndexOfProduct);
            }
            final Long _tmpAmount;
            if (_cursor.isNull(_cursorIndexOfAmount)) {
              _tmpAmount = null;
            } else {
              _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            }
            final String _tmpDirection;
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _tmpDirection = null;
            } else {
              _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            }
            final String _tmpTxnDate;
            if (_cursor.isNull(_cursorIndexOfTxnDate)) {
              _tmpTxnDate = null;
            } else {
              _tmpTxnDate = _cursor.getString(_cursorIndexOfTxnDate);
            }
            final String _tmpTxnTime;
            if (_cursor.isNull(_cursorIndexOfTxnTime)) {
              _tmpTxnTime = null;
            } else {
              _tmpTxnTime = _cursor.getString(_cursorIndexOfTxnTime);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpPaymentMethod;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPaymentMethod = null;
            } else {
              _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpUpiRef;
            if (_cursor.isNull(_cursorIndexOfUpiRef)) {
              _tmpUpiRef = null;
            } else {
              _tmpUpiRef = _cursor.getString(_cursorIndexOfUpiRef);
            }
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNarration;
            if (_cursor.isNull(_cursorIndexOfNarration)) {
              _tmpNarration = null;
            } else {
              _tmpNarration = _cursor.getString(_cursorIndexOfNarration);
            }
            final Long _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getLong(_cursorIndexOfAvailableBalance);
            }
            final String _tmpCounterparty;
            if (_cursor.isNull(_cursorIndexOfCounterparty)) {
              _tmpCounterparty = null;
            } else {
              _tmpCounterparty = _cursor.getString(_cursorIndexOfCounterparty);
            }
            final boolean _tmpIsRefund;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRefund);
            _tmpIsRefund = _tmp != 0;
            final boolean _tmpIsReversal;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsReversal);
            _tmpIsReversal = _tmp_1 != 0;
            final String _tmpSuggestedType;
            if (_cursor.isNull(_cursorIndexOfSuggestedType)) {
              _tmpSuggestedType = null;
            } else {
              _tmpSuggestedType = _cursor.getString(_cursorIndexOfSuggestedType);
            }
            final String _tmpSuggestedCategoryId;
            if (_cursor.isNull(_cursorIndexOfSuggestedCategoryId)) {
              _tmpSuggestedCategoryId = null;
            } else {
              _tmpSuggestedCategoryId = _cursor.getString(_cursorIndexOfSuggestedCategoryId);
            }
            final String _tmpMatchedAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedAccountId)) {
              _tmpMatchedAccountId = null;
            } else {
              _tmpMatchedAccountId = _cursor.getString(_cursorIndexOfMatchedAccountId);
            }
            final String _tmpMatchedToAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedToAccountId)) {
              _tmpMatchedToAccountId = null;
            } else {
              _tmpMatchedToAccountId = _cursor.getString(_cursorIndexOfMatchedToAccountId);
            }
            final String _tmpMatchedCardId;
            if (_cursor.isNull(_cursorIndexOfMatchedCardId)) {
              _tmpMatchedCardId = null;
            } else {
              _tmpMatchedCardId = _cursor.getString(_cursorIndexOfMatchedCardId);
            }
            final String _tmpMatchedRdId;
            if (_cursor.isNull(_cursorIndexOfMatchedRdId)) {
              _tmpMatchedRdId = null;
            } else {
              _tmpMatchedRdId = _cursor.getString(_cursorIndexOfMatchedRdId);
            }
            final String _tmpMatchedFdId;
            if (_cursor.isNull(_cursorIndexOfMatchedFdId)) {
              _tmpMatchedFdId = null;
            } else {
              _tmpMatchedFdId = _cursor.getString(_cursorIndexOfMatchedFdId);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final Long _tmpProcessedAt;
            if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
              _tmpProcessedAt = null;
            } else {
              _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
            }
            _item = new SmsEntity(_tmpId,_tmpHash,_tmpSender,_tmpBody,_tmpReceivedAt,_tmpStatus,_tmpBankName,_tmpAccountSuffix,_tmpCardSuffix,_tmpProduct,_tmpAmount,_tmpDirection,_tmpTxnDate,_tmpTxnTime,_tmpMerchant,_tmpPaymentMethod,_tmpUpiRef,_tmpReference,_tmpNarration,_tmpAvailableBalance,_tmpCounterparty,_tmpIsRefund,_tmpIsReversal,_tmpSuggestedType,_tmpSuggestedCategoryId,_tmpMatchedAccountId,_tmpMatchedToAccountId,_tmpMatchedCardId,_tmpMatchedRdId,_tmpMatchedFdId,_tmpTransactionId,_tmpProcessedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<CreditCardEntity>> cards() {
    final String _sql = "SELECT * FROM fin_cards ORDER BY name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_cards"}, new Callable<List<CreditCardEntity>>() {
      @Override
      @NonNull
      public List<CreditCardEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMaskedNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "maskedNumber");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfOpeningOutstanding = CursorUtil.getColumnIndexOrThrow(_cursor, "openingOutstanding");
          final int _cursorIndexOfOpeningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "openingDate");
          final int _cursorIndexOfBillingDay = CursorUtil.getColumnIndexOrThrow(_cursor, "billingDay");
          final int _cursorIndexOfStatementDay = CursorUtil.getColumnIndexOrThrow(_cursor, "statementDay");
          final int _cursorIndexOfDueDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDay");
          final int _cursorIndexOfAnnualFee = CursorUtil.getColumnIndexOrThrow(_cursor, "annualFee");
          final int _cursorIndexOfRewardPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "rewardPoints");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CreditCardEntity> _result = new ArrayList<CreditCardEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CreditCardEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMaskedNumber;
            _tmpMaskedNumber = _cursor.getString(_cursorIndexOfMaskedNumber);
            final long _tmpCreditLimit;
            _tmpCreditLimit = _cursor.getLong(_cursorIndexOfCreditLimit);
            final long _tmpOpeningOutstanding;
            _tmpOpeningOutstanding = _cursor.getLong(_cursorIndexOfOpeningOutstanding);
            final String _tmpOpeningDate;
            _tmpOpeningDate = _cursor.getString(_cursorIndexOfOpeningDate);
            final int _tmpBillingDay;
            _tmpBillingDay = _cursor.getInt(_cursorIndexOfBillingDay);
            final int _tmpStatementDay;
            _tmpStatementDay = _cursor.getInt(_cursorIndexOfStatementDay);
            final int _tmpDueDay;
            _tmpDueDay = _cursor.getInt(_cursorIndexOfDueDay);
            final long _tmpAnnualFee;
            _tmpAnnualFee = _cursor.getLong(_cursorIndexOfAnnualFee);
            final long _tmpRewardPoints;
            _tmpRewardPoints = _cursor.getLong(_cursorIndexOfRewardPoints);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CreditCardEntity(_tmpId,_tmpBankName,_tmpName,_tmpMaskedNumber,_tmpCreditLimit,_tmpOpeningOutstanding,_tmpOpeningDate,_tmpBillingDay,_tmpStatementDay,_tmpDueDay,_tmpAnnualFee,_tmpRewardPoints,_tmpStatus,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<CardStatementEntity>> statements() {
    final String _sql = "SELECT * FROM fin_card_statements ORDER BY statementDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_card_statements"}, new Callable<List<CardStatementEntity>>() {
      @Override
      @NonNull
      public List<CardStatementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfStatementDate = CursorUtil.getColumnIndexOrThrow(_cursor, "statementDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfTotalDue = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDue");
          final int _cursorIndexOfMinimumDue = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumDue");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<CardStatementEntity> _result = new ArrayList<CardStatementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CardStatementEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCardId;
            _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            final String _tmpStatementDate;
            _tmpStatementDate = _cursor.getString(_cursorIndexOfStatementDate);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpTotalDue;
            _tmpTotalDue = _cursor.getLong(_cursorIndexOfTotalDue);
            final long _tmpMinimumDue;
            _tmpMinimumDue = _cursor.getLong(_cursorIndexOfMinimumDue);
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CardStatementEntity(_tmpId,_tmpCardId,_tmpStatementDate,_tmpDueDate,_tmpTotalDue,_tmpMinimumDue,_tmpNotes,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScheduledPaymentEntity>> scheduled() {
    final String _sql = "SELECT * FROM fin_scheduled ORDER BY nextDueDate";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_scheduled"}, new Callable<List<ScheduledPaymentEntity>>() {
      @Override
      @NonNull
      public List<ScheduledPaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "endDate");
          final int _cursorIndexOfReminderDaysBefore = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDaysBefore");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ScheduledPaymentEntity> _result = new ArrayList<ScheduledPaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScheduledPaymentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpFrequency;
            _tmpFrequency = _cursor.getString(_cursorIndexOfFrequency);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpNextDueDate;
            _tmpNextDueDate = _cursor.getString(_cursorIndexOfNextDueDate);
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final int _tmpReminderDaysBefore;
            _tmpReminderDaysBefore = _cursor.getInt(_cursorIndexOfReminderDaysBefore);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ScheduledPaymentEntity(_tmpId,_tmpName,_tmpAmount,_tmpKind,_tmpAccountId,_tmpCardId,_tmpToAccountId,_tmpCategoryId,_tmpFrequency,_tmpStartDate,_tmpNextDueDate,_tmpEndDate,_tmpReminderDaysBefore,_tmpStatus,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScheduledOccurrenceEntity>> occurrences() {
    final String _sql = "SELECT * FROM fin_scheduled_occurrences ORDER BY dueDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_scheduled_occurrences"}, new Callable<List<ScheduledOccurrenceEntity>>() {
      @Override
      @NonNull
      public List<ScheduledOccurrenceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentId");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfActualDate = CursorUtil.getColumnIndexOrThrow(_cursor, "actualDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfActedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "actedAt");
          final List<ScheduledOccurrenceEntity> _result = new ArrayList<ScheduledOccurrenceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScheduledOccurrenceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPaymentId;
            _tmpPaymentId = _cursor.getString(_cursorIndexOfPaymentId);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpActualDate;
            if (_cursor.isNull(_cursorIndexOfActualDate)) {
              _tmpActualDate = null;
            } else {
              _tmpActualDate = _cursor.getString(_cursorIndexOfActualDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final long _tmpActedAt;
            _tmpActedAt = _cursor.getLong(_cursorIndexOfActedAt);
            _item = new ScheduledOccurrenceEntity(_tmpId,_tmpPaymentId,_tmpDueDate,_tmpStatus,_tmpActualDate,_tmpTransactionId,_tmpActedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<RecurringDepositEntity>> rds() {
    final String _sql = "SELECT * FROM fin_rds ORDER BY startDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_rds"}, new Callable<List<RecurringDepositEntity>>() {
      @Override
      @NonNull
      public List<RecurringDepositEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMonthlyInstallment = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyInstallment");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfTenureMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "tenureMonths");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<RecurringDepositEntity> _result = new ArrayList<RecurringDepositEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RecurringDepositEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpMonthlyInstallment;
            _tmpMonthlyInstallment = _cursor.getLong(_cursorIndexOfMonthlyInstallment);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final int _tmpTenureMonths;
            _tmpTenureMonths = _cursor.getInt(_cursorIndexOfTenureMonths);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new RecurringDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpMonthlyInstallment,_tmpInterestRate,_tmpTenureMonths,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpLinkedAccountId,_tmpAccountNumber,_tmpStatus,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<RdInstallmentEntity>> rdInstallments() {
    final String _sql = "SELECT * FROM fin_rd_installments ORDER BY dueDate";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_rd_installments"}, new Callable<List<RdInstallmentEntity>>() {
      @Override
      @NonNull
      public List<RdInstallmentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfInstallmentNo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentNo");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidDate = CursorUtil.getColumnIndexOrThrow(_cursor, "paidDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final List<RdInstallmentEntity> _result = new ArrayList<RdInstallmentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RdInstallmentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRdId;
            _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            final int _tmpInstallmentNo;
            _tmpInstallmentNo = _cursor.getInt(_cursorIndexOfInstallmentNo);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPaidDate;
            if (_cursor.isNull(_cursorIndexOfPaidDate)) {
              _tmpPaidDate = null;
            } else {
              _tmpPaidDate = _cursor.getString(_cursorIndexOfPaidDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            _item = new RdInstallmentEntity(_tmpId,_tmpRdId,_tmpInstallmentNo,_tmpDueDate,_tmpAmount,_tmpStatus,_tmpPaidDate,_tmpTransactionId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<FixedDepositEntity>> fds() {
    final String _sql = "SELECT * FROM fin_fds ORDER BY maturityDate";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_fds"}, new Callable<List<FixedDepositEntity>>() {
      @Override
      @NonNull
      public List<FixedDepositEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPrincipal = CursorUtil.getColumnIndexOrThrow(_cursor, "principal");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfPayoutType = CursorUtil.getColumnIndexOrThrow(_cursor, "payoutType");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfMaturityInstruction = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityInstruction");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPreviousFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousFdId");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<FixedDepositEntity> _result = new ArrayList<FixedDepositEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FixedDepositEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpPrincipal;
            _tmpPrincipal = _cursor.getLong(_cursorIndexOfPrincipal);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpPayoutType;
            _tmpPayoutType = _cursor.getString(_cursorIndexOfPayoutType);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpMaturityInstruction;
            _tmpMaturityInstruction = _cursor.getString(_cursorIndexOfMaturityInstruction);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPreviousFdId;
            if (_cursor.isNull(_cursorIndexOfPreviousFdId)) {
              _tmpPreviousFdId = null;
            } else {
              _tmpPreviousFdId = _cursor.getString(_cursorIndexOfPreviousFdId);
            }
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new FixedDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpPrincipal,_tmpInterestRate,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpPayoutType,_tmpLinkedAccountId,_tmpAccountNumber,_tmpMaturityInstruction,_tmpStatus,_tmpPreviousFdId,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<FdPayoutEntity>> fdPayouts() {
    final String _sql = "SELECT * FROM fin_fd_payouts ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_fd_payouts"}, new Callable<List<FdPayoutEntity>>() {
      @Override
      @NonNull
      public List<FdPayoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<FdPayoutEntity> _result = new ArrayList<FdPayoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FdPayoutEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpFdId;
            _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new FdPayoutEntity(_tmpId,_tmpFdId,_tmpDate,_tmpAmount,_tmpKind,_tmpTransactionId,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<PfAccountEntity>> pfAccounts() {
    final String _sql = "SELECT * FROM fin_pf_accounts ORDER BY joiningDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_pf_accounts"}, new Callable<List<PfAccountEntity>>() {
      @Override
      @NonNull
      public List<PfAccountEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUan = CursorUtil.getColumnIndexOrThrow(_cursor, "uan");
          final int _cursorIndexOfMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "memberId");
          final int _cursorIndexOfEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "employer");
          final int _cursorIndexOfJoiningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joiningDate");
          final int _cursorIndexOfExitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "exitDate");
          final int _cursorIndexOfOpeningEmployee = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEmployee");
          final int _cursorIndexOfOpeningEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEmployer");
          final int _cursorIndexOfOpeningEps = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEps");
          final int _cursorIndexOfBasicDa = CursorUtil.getColumnIndexOrThrow(_cursor, "basicDa");
          final int _cursorIndexOfEmployeeRate = CursorUtil.getColumnIndexOrThrow(_cursor, "employeeRate");
          final int _cursorIndexOfEmployerRate = CursorUtil.getColumnIndexOrThrow(_cursor, "employerRate");
          final int _cursorIndexOfEpsWageCeiling = CursorUtil.getColumnIndexOrThrow(_cursor, "epsWageCeiling");
          final int _cursorIndexOfAnnualInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "annualInterestRate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPreviousPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousPfId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<PfAccountEntity> _result = new ArrayList<PfAccountEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PfAccountEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUan;
            _tmpUan = _cursor.getString(_cursorIndexOfUan);
            final String _tmpMemberId;
            _tmpMemberId = _cursor.getString(_cursorIndexOfMemberId);
            final String _tmpEmployer;
            _tmpEmployer = _cursor.getString(_cursorIndexOfEmployer);
            final String _tmpJoiningDate;
            _tmpJoiningDate = _cursor.getString(_cursorIndexOfJoiningDate);
            final String _tmpExitDate;
            if (_cursor.isNull(_cursorIndexOfExitDate)) {
              _tmpExitDate = null;
            } else {
              _tmpExitDate = _cursor.getString(_cursorIndexOfExitDate);
            }
            final long _tmpOpeningEmployee;
            _tmpOpeningEmployee = _cursor.getLong(_cursorIndexOfOpeningEmployee);
            final long _tmpOpeningEmployer;
            _tmpOpeningEmployer = _cursor.getLong(_cursorIndexOfOpeningEmployer);
            final long _tmpOpeningEps;
            _tmpOpeningEps = _cursor.getLong(_cursorIndexOfOpeningEps);
            final long _tmpBasicDa;
            _tmpBasicDa = _cursor.getLong(_cursorIndexOfBasicDa);
            final double _tmpEmployeeRate;
            _tmpEmployeeRate = _cursor.getDouble(_cursorIndexOfEmployeeRate);
            final double _tmpEmployerRate;
            _tmpEmployerRate = _cursor.getDouble(_cursorIndexOfEmployerRate);
            final long _tmpEpsWageCeiling;
            _tmpEpsWageCeiling = _cursor.getLong(_cursorIndexOfEpsWageCeiling);
            final double _tmpAnnualInterestRate;
            _tmpAnnualInterestRate = _cursor.getDouble(_cursorIndexOfAnnualInterestRate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPreviousPfId;
            if (_cursor.isNull(_cursorIndexOfPreviousPfId)) {
              _tmpPreviousPfId = null;
            } else {
              _tmpPreviousPfId = _cursor.getString(_cursorIndexOfPreviousPfId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new PfAccountEntity(_tmpId,_tmpUan,_tmpMemberId,_tmpEmployer,_tmpJoiningDate,_tmpExitDate,_tmpOpeningEmployee,_tmpOpeningEmployer,_tmpOpeningEps,_tmpBasicDa,_tmpEmployeeRate,_tmpEmployerRate,_tmpEpsWageCeiling,_tmpAnnualInterestRate,_tmpStatus,_tmpPreviousPfId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<PfEntryEntity>> pfEntries() {
    final String _sql = "SELECT * FROM fin_pf_entries ORDER BY month DESC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_pf_entries"}, new Callable<List<PfEntryEntity>>() {
      @Override
      @NonNull
      public List<PfEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfEmployee = CursorUtil.getColumnIndexOrThrow(_cursor, "employee");
          final int _cursorIndexOfEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "employer");
          final int _cursorIndexOfEps = CursorUtil.getColumnIndexOrThrow(_cursor, "eps");
          final int _cursorIndexOfIsExpected = CursorUtil.getColumnIndexOrThrow(_cursor, "isExpected");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PfEntryEntity> _result = new ArrayList<PfEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PfEntryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPfId;
            _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            final String _tmpMonth;
            _tmpMonth = _cursor.getString(_cursorIndexOfMonth);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final long _tmpEmployee;
            _tmpEmployee = _cursor.getLong(_cursorIndexOfEmployee);
            final long _tmpEmployer;
            _tmpEmployer = _cursor.getLong(_cursorIndexOfEmployer);
            final long _tmpEps;
            _tmpEps = _cursor.getLong(_cursorIndexOfEps);
            final boolean _tmpIsExpected;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExpected);
            _tmpIsExpected = _tmp != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PfEntryEntity(_tmpId,_tmpPfId,_tmpMonth,_tmpKind,_tmpEmployee,_tmpEmployer,_tmpEps,_tmpIsExpected,_tmpNotes,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ManualItemEntity>> manualItems() {
    final String _sql = "SELECT * FROM fin_manual_items ORDER BY kind, name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_manual_items"}, new Callable<List<ManualItemEntity>>() {
      @Override
      @NonNull
      public List<ManualItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final int _cursorIndexOfAsOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "asOfDate");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ManualItemEntity> _result = new ArrayList<ManualItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ManualItemEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpValue;
            _tmpValue = _cursor.getLong(_cursorIndexOfValue);
            final String _tmpAsOfDate;
            _tmpAsOfDate = _cursor.getString(_cursorIndexOfAsOfDate);
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ManualItemEntity(_tmpId,_tmpKind,_tmpCategory,_tmpName,_tmpValue,_tmpAsOfDate,_tmpNotes,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<NetWorthSnapshotEntity>> snapshots() {
    final String _sql = "SELECT * FROM fin_networth_snapshots ORDER BY yearMonth";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_networth_snapshots"}, new Callable<List<NetWorthSnapshotEntity>>() {
      @Override
      @NonNull
      public List<NetWorthSnapshotEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYearMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "yearMonth");
          final int _cursorIndexOfAssets = CursorUtil.getColumnIndexOrThrow(_cursor, "assets");
          final int _cursorIndexOfLiabilities = CursorUtil.getColumnIndexOrThrow(_cursor, "liabilities");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "takenAt");
          final List<NetWorthSnapshotEntity> _result = new ArrayList<NetWorthSnapshotEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NetWorthSnapshotEntity _item;
            final String _tmpYearMonth;
            _tmpYearMonth = _cursor.getString(_cursorIndexOfYearMonth);
            final long _tmpAssets;
            _tmpAssets = _cursor.getLong(_cursorIndexOfAssets);
            final long _tmpLiabilities;
            _tmpLiabilities = _cursor.getLong(_cursorIndexOfLiabilities);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            _item = new NetWorthSnapshotEntity(_tmpYearMonth,_tmpAssets,_tmpLiabilities,_tmpTakenAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ReconciliationEntity>> reconciliations() {
    final String _sql = "SELECT * FROM fin_reconciliations ORDER BY date DESC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_reconciliations"}, new Callable<List<ReconciliationEntity>>() {
      @Override
      @NonNull
      public List<ReconciliationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTargetType = CursorUtil.getColumnIndexOrThrow(_cursor, "targetType");
          final int _cursorIndexOfTargetId = CursorUtil.getColumnIndexOrThrow(_cursor, "targetId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfReported = CursorUtil.getColumnIndexOrThrow(_cursor, "reported");
          final int _cursorIndexOfCalculated = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated");
          final int _cursorIndexOfAdjustmentTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "adjustmentTxnId");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ReconciliationEntity> _result = new ArrayList<ReconciliationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReconciliationEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTargetType;
            _tmpTargetType = _cursor.getString(_cursorIndexOfTargetType);
            final String _tmpTargetId;
            _tmpTargetId = _cursor.getString(_cursorIndexOfTargetId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpReported;
            _tmpReported = _cursor.getLong(_cursorIndexOfReported);
            final long _tmpCalculated;
            _tmpCalculated = _cursor.getLong(_cursorIndexOfCalculated);
            final String _tmpAdjustmentTxnId;
            if (_cursor.isNull(_cursorIndexOfAdjustmentTxnId)) {
              _tmpAdjustmentTxnId = null;
            } else {
              _tmpAdjustmentTxnId = _cursor.getString(_cursorIndexOfAdjustmentTxnId);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ReconciliationEntity(_tmpId,_tmpTargetType,_tmpTargetId,_tmpDate,_tmpReported,_tmpCalculated,_tmpAdjustmentTxnId,_tmpSource,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<AuditEntity>> recentAudit() {
    final String _sql = "SELECT * FROM fin_audit ORDER BY at DESC LIMIT 500";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_audit"}, new Callable<List<AuditEntity>>() {
      @Override
      @NonNull
      public List<AuditEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAt = CursorUtil.getColumnIndexOrThrow(_cursor, "at");
          final int _cursorIndexOfEntity = CursorUtil.getColumnIndexOrThrow(_cursor, "entity");
          final int _cursorIndexOfEntityId = CursorUtil.getColumnIndexOrThrow(_cursor, "entityId");
          final int _cursorIndexOfAction = CursorUtil.getColumnIndexOrThrow(_cursor, "action");
          final int _cursorIndexOfDetails = CursorUtil.getColumnIndexOrThrow(_cursor, "details");
          final List<AuditEntity> _result = new ArrayList<AuditEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AuditEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final long _tmpAt;
            _tmpAt = _cursor.getLong(_cursorIndexOfAt);
            final String _tmpEntity;
            _tmpEntity = _cursor.getString(_cursorIndexOfEntity);
            final String _tmpEntityId;
            _tmpEntityId = _cursor.getString(_cursorIndexOfEntityId);
            final String _tmpAction;
            _tmpAction = _cursor.getString(_cursorIndexOfAction);
            final String _tmpDetails;
            _tmpDetails = _cursor.getString(_cursorIndexOfDetails);
            _item = new AuditEntity(_tmpId,_tmpAt,_tmpEntity,_tmpEntityId,_tmpAction,_tmpDetails);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<SavedCalculationEntity>> savedCalculations() {
    final String _sql = "SELECT * FROM fin_saved_calculations ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fin_saved_calculations"}, new Callable<List<SavedCalculationEntity>>() {
      @Override
      @NonNull
      public List<SavedCalculationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCalculator = CursorUtil.getColumnIndexOrThrow(_cursor, "calculator");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfInputs = CursorUtil.getColumnIndexOrThrow(_cursor, "inputs");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<SavedCalculationEntity> _result = new ArrayList<SavedCalculationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SavedCalculationEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCalculator;
            _tmpCalculator = _cursor.getString(_cursorIndexOfCalculator);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpInputs;
            _tmpInputs = _cursor.getString(_cursorIndexOfInputs);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new SavedCalculationEntity(_tmpId,_tmpCalculator,_tmpName,_tmpInputs,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object smsById(final String id, final Continuation<? super SmsEntity> $completion) {
    final String _sql = "SELECT * FROM fin_sms WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SmsEntity>() {
      @Override
      @Nullable
      public SmsEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfHash = CursorUtil.getColumnIndexOrThrow(_cursor, "hash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfAccountSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "accountSuffix");
          final int _cursorIndexOfCardSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "cardSuffix");
          final int _cursorIndexOfProduct = CursorUtil.getColumnIndexOrThrow(_cursor, "product");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfTxnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "txnDate");
          final int _cursorIndexOfTxnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "txnTime");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfUpiRef = CursorUtil.getColumnIndexOrThrow(_cursor, "upiRef");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNarration = CursorUtil.getColumnIndexOrThrow(_cursor, "narration");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfCounterparty = CursorUtil.getColumnIndexOrThrow(_cursor, "counterparty");
          final int _cursorIndexOfIsRefund = CursorUtil.getColumnIndexOrThrow(_cursor, "isRefund");
          final int _cursorIndexOfIsReversal = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversal");
          final int _cursorIndexOfSuggestedType = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedType");
          final int _cursorIndexOfSuggestedCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedCategoryId");
          final int _cursorIndexOfMatchedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedAccountId");
          final int _cursorIndexOfMatchedToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedToAccountId");
          final int _cursorIndexOfMatchedCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedCardId");
          final int _cursorIndexOfMatchedRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedRdId");
          final int _cursorIndexOfMatchedFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedFdId");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
          final SmsEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpHash;
            _tmpHash = _cursor.getString(_cursorIndexOfHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final String _tmpBody;
            _tmpBody = _cursor.getString(_cursorIndexOfBody);
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpBankName;
            if (_cursor.isNull(_cursorIndexOfBankName)) {
              _tmpBankName = null;
            } else {
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            }
            final String _tmpAccountSuffix;
            if (_cursor.isNull(_cursorIndexOfAccountSuffix)) {
              _tmpAccountSuffix = null;
            } else {
              _tmpAccountSuffix = _cursor.getString(_cursorIndexOfAccountSuffix);
            }
            final String _tmpCardSuffix;
            if (_cursor.isNull(_cursorIndexOfCardSuffix)) {
              _tmpCardSuffix = null;
            } else {
              _tmpCardSuffix = _cursor.getString(_cursorIndexOfCardSuffix);
            }
            final String _tmpProduct;
            if (_cursor.isNull(_cursorIndexOfProduct)) {
              _tmpProduct = null;
            } else {
              _tmpProduct = _cursor.getString(_cursorIndexOfProduct);
            }
            final Long _tmpAmount;
            if (_cursor.isNull(_cursorIndexOfAmount)) {
              _tmpAmount = null;
            } else {
              _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            }
            final String _tmpDirection;
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _tmpDirection = null;
            } else {
              _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            }
            final String _tmpTxnDate;
            if (_cursor.isNull(_cursorIndexOfTxnDate)) {
              _tmpTxnDate = null;
            } else {
              _tmpTxnDate = _cursor.getString(_cursorIndexOfTxnDate);
            }
            final String _tmpTxnTime;
            if (_cursor.isNull(_cursorIndexOfTxnTime)) {
              _tmpTxnTime = null;
            } else {
              _tmpTxnTime = _cursor.getString(_cursorIndexOfTxnTime);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpPaymentMethod;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPaymentMethod = null;
            } else {
              _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpUpiRef;
            if (_cursor.isNull(_cursorIndexOfUpiRef)) {
              _tmpUpiRef = null;
            } else {
              _tmpUpiRef = _cursor.getString(_cursorIndexOfUpiRef);
            }
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNarration;
            if (_cursor.isNull(_cursorIndexOfNarration)) {
              _tmpNarration = null;
            } else {
              _tmpNarration = _cursor.getString(_cursorIndexOfNarration);
            }
            final Long _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getLong(_cursorIndexOfAvailableBalance);
            }
            final String _tmpCounterparty;
            if (_cursor.isNull(_cursorIndexOfCounterparty)) {
              _tmpCounterparty = null;
            } else {
              _tmpCounterparty = _cursor.getString(_cursorIndexOfCounterparty);
            }
            final boolean _tmpIsRefund;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRefund);
            _tmpIsRefund = _tmp != 0;
            final boolean _tmpIsReversal;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsReversal);
            _tmpIsReversal = _tmp_1 != 0;
            final String _tmpSuggestedType;
            if (_cursor.isNull(_cursorIndexOfSuggestedType)) {
              _tmpSuggestedType = null;
            } else {
              _tmpSuggestedType = _cursor.getString(_cursorIndexOfSuggestedType);
            }
            final String _tmpSuggestedCategoryId;
            if (_cursor.isNull(_cursorIndexOfSuggestedCategoryId)) {
              _tmpSuggestedCategoryId = null;
            } else {
              _tmpSuggestedCategoryId = _cursor.getString(_cursorIndexOfSuggestedCategoryId);
            }
            final String _tmpMatchedAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedAccountId)) {
              _tmpMatchedAccountId = null;
            } else {
              _tmpMatchedAccountId = _cursor.getString(_cursorIndexOfMatchedAccountId);
            }
            final String _tmpMatchedToAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedToAccountId)) {
              _tmpMatchedToAccountId = null;
            } else {
              _tmpMatchedToAccountId = _cursor.getString(_cursorIndexOfMatchedToAccountId);
            }
            final String _tmpMatchedCardId;
            if (_cursor.isNull(_cursorIndexOfMatchedCardId)) {
              _tmpMatchedCardId = null;
            } else {
              _tmpMatchedCardId = _cursor.getString(_cursorIndexOfMatchedCardId);
            }
            final String _tmpMatchedRdId;
            if (_cursor.isNull(_cursorIndexOfMatchedRdId)) {
              _tmpMatchedRdId = null;
            } else {
              _tmpMatchedRdId = _cursor.getString(_cursorIndexOfMatchedRdId);
            }
            final String _tmpMatchedFdId;
            if (_cursor.isNull(_cursorIndexOfMatchedFdId)) {
              _tmpMatchedFdId = null;
            } else {
              _tmpMatchedFdId = _cursor.getString(_cursorIndexOfMatchedFdId);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final Long _tmpProcessedAt;
            if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
              _tmpProcessedAt = null;
            } else {
              _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
            }
            _result = new SmsEntity(_tmpId,_tmpHash,_tmpSender,_tmpBody,_tmpReceivedAt,_tmpStatus,_tmpBankName,_tmpAccountSuffix,_tmpCardSuffix,_tmpProduct,_tmpAmount,_tmpDirection,_tmpTxnDate,_tmpTxnTime,_tmpMerchant,_tmpPaymentMethod,_tmpUpiRef,_tmpReference,_tmpNarration,_tmpAvailableBalance,_tmpCounterparty,_tmpIsRefund,_tmpIsReversal,_tmpSuggestedType,_tmpSuggestedCategoryId,_tmpMatchedAccountId,_tmpMatchedToAccountId,_tmpMatchedCardId,_tmpMatchedRdId,_tmpMatchedFdId,_tmpTransactionId,_tmpProcessedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object smsHashCount(final String hash, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM fin_sms WHERE hash = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, hash);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object transaction(final String id,
      final Continuation<? super TransactionEntity> $completion) {
    final String _sql = "SELECT * FROM fin_transactions WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TransactionEntity>() {
      @Override
      @Nullable
      public TransactionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfLinkedTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedTxnId");
          final int _cursorIndexOfScheduledPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledPaymentId");
          final int _cursorIndexOfSmsId = CursorUtil.getColumnIndexOrThrow(_cursor, "smsId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final TransactionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpTime;
            if (_cursor.isNull(_cursorIndexOfTime)) {
              _tmpTime = null;
            } else {
              _tmpTime = _cursor.getString(_cursorIndexOfTime);
            }
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpDirection;
            _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpRdId;
            if (_cursor.isNull(_cursorIndexOfRdId)) {
              _tmpRdId = null;
            } else {
              _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            }
            final String _tmpFdId;
            if (_cursor.isNull(_cursorIndexOfFdId)) {
              _tmpFdId = null;
            } else {
              _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            }
            final String _tmpPfId;
            if (_cursor.isNull(_cursorIndexOfPfId)) {
              _tmpPfId = null;
            } else {
              _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpLinkedTxnId;
            if (_cursor.isNull(_cursorIndexOfLinkedTxnId)) {
              _tmpLinkedTxnId = null;
            } else {
              _tmpLinkedTxnId = _cursor.getString(_cursorIndexOfLinkedTxnId);
            }
            final String _tmpScheduledPaymentId;
            if (_cursor.isNull(_cursorIndexOfScheduledPaymentId)) {
              _tmpScheduledPaymentId = null;
            } else {
              _tmpScheduledPaymentId = _cursor.getString(_cursorIndexOfScheduledPaymentId);
            }
            final String _tmpSmsId;
            if (_cursor.isNull(_cursorIndexOfSmsId)) {
              _tmpSmsId = null;
            } else {
              _tmpSmsId = _cursor.getString(_cursorIndexOfSmsId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new TransactionEntity(_tmpId,_tmpDate,_tmpTime,_tmpAmount,_tmpType,_tmpDirection,_tmpAccountId,_tmpToAccountId,_tmpCardId,_tmpRdId,_tmpFdId,_tmpPfId,_tmpCategoryId,_tmpMerchant,_tmpDescription,_tmpSource,_tmpReference,_tmpNotes,_tmpLinkedTxnId,_tmpScheduledPaymentId,_tmpSmsId,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object rd(final String id,
      final Continuation<? super RecurringDepositEntity> $completion) {
    final String _sql = "SELECT * FROM fin_rds WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RecurringDepositEntity>() {
      @Override
      @Nullable
      public RecurringDepositEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMonthlyInstallment = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyInstallment");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfTenureMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "tenureMonths");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final RecurringDepositEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpMonthlyInstallment;
            _tmpMonthlyInstallment = _cursor.getLong(_cursorIndexOfMonthlyInstallment);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final int _tmpTenureMonths;
            _tmpTenureMonths = _cursor.getInt(_cursorIndexOfTenureMonths);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new RecurringDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpMonthlyInstallment,_tmpInterestRate,_tmpTenureMonths,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpLinkedAccountId,_tmpAccountNumber,_tmpStatus,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object fd(final String id, final Continuation<? super FixedDepositEntity> $completion) {
    final String _sql = "SELECT * FROM fin_fds WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FixedDepositEntity>() {
      @Override
      @Nullable
      public FixedDepositEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPrincipal = CursorUtil.getColumnIndexOrThrow(_cursor, "principal");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfPayoutType = CursorUtil.getColumnIndexOrThrow(_cursor, "payoutType");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfMaturityInstruction = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityInstruction");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPreviousFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousFdId");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final FixedDepositEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpPrincipal;
            _tmpPrincipal = _cursor.getLong(_cursorIndexOfPrincipal);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpPayoutType;
            _tmpPayoutType = _cursor.getString(_cursorIndexOfPayoutType);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpMaturityInstruction;
            _tmpMaturityInstruction = _cursor.getString(_cursorIndexOfMaturityInstruction);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPreviousFdId;
            if (_cursor.isNull(_cursorIndexOfPreviousFdId)) {
              _tmpPreviousFdId = null;
            } else {
              _tmpPreviousFdId = _cursor.getString(_cursorIndexOfPreviousFdId);
            }
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new FixedDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpPrincipal,_tmpInterestRate,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpPayoutType,_tmpLinkedAccountId,_tmpAccountNumber,_tmpMaturityInstruction,_tmpStatus,_tmpPreviousFdId,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object scheduledById(final String id,
      final Continuation<? super ScheduledPaymentEntity> $completion) {
    final String _sql = "SELECT * FROM fin_scheduled WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ScheduledPaymentEntity>() {
      @Override
      @Nullable
      public ScheduledPaymentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "endDate");
          final int _cursorIndexOfReminderDaysBefore = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDaysBefore");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final ScheduledPaymentEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpFrequency;
            _tmpFrequency = _cursor.getString(_cursorIndexOfFrequency);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpNextDueDate;
            _tmpNextDueDate = _cursor.getString(_cursorIndexOfNextDueDate);
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final int _tmpReminderDaysBefore;
            _tmpReminderDaysBefore = _cursor.getInt(_cursorIndexOfReminderDaysBefore);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new ScheduledPaymentEntity(_tmpId,_tmpName,_tmpAmount,_tmpKind,_tmpAccountId,_tmpCardId,_tmpToAccountId,_tmpCategoryId,_tmpFrequency,_tmpStartDate,_tmpNextDueDate,_tmpEndDate,_tmpReminderDaysBefore,_tmpStatus,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object installmentsFor(final String rdId,
      final Continuation<? super List<RdInstallmentEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_rd_installments WHERE rdId = ? ORDER BY installmentNo";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, rdId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RdInstallmentEntity>>() {
      @Override
      @NonNull
      public List<RdInstallmentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfInstallmentNo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentNo");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidDate = CursorUtil.getColumnIndexOrThrow(_cursor, "paidDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final List<RdInstallmentEntity> _result = new ArrayList<RdInstallmentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RdInstallmentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRdId;
            _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            final int _tmpInstallmentNo;
            _tmpInstallmentNo = _cursor.getInt(_cursorIndexOfInstallmentNo);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPaidDate;
            if (_cursor.isNull(_cursorIndexOfPaidDate)) {
              _tmpPaidDate = null;
            } else {
              _tmpPaidDate = _cursor.getString(_cursorIndexOfPaidDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            _item = new RdInstallmentEntity(_tmpId,_tmpRdId,_tmpInstallmentNo,_tmpDueDate,_tmpAmount,_tmpStatus,_tmpPaidDate,_tmpTransactionId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object installmentsByTxn(final String txnId,
      final Continuation<? super List<RdInstallmentEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_rd_installments WHERE transactionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, txnId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RdInstallmentEntity>>() {
      @Override
      @NonNull
      public List<RdInstallmentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfInstallmentNo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentNo");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidDate = CursorUtil.getColumnIndexOrThrow(_cursor, "paidDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final List<RdInstallmentEntity> _result = new ArrayList<RdInstallmentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RdInstallmentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRdId;
            _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            final int _tmpInstallmentNo;
            _tmpInstallmentNo = _cursor.getInt(_cursorIndexOfInstallmentNo);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPaidDate;
            if (_cursor.isNull(_cursorIndexOfPaidDate)) {
              _tmpPaidDate = null;
            } else {
              _tmpPaidDate = _cursor.getString(_cursorIndexOfPaidDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            _item = new RdInstallmentEntity(_tmpId,_tmpRdId,_tmpInstallmentNo,_tmpDueDate,_tmpAmount,_tmpStatus,_tmpPaidDate,_tmpTransactionId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object similarTransactions(final String type, final long amount, final String from,
      final String to, final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_transactions WHERE type = ? AND amount = ? AND date BETWEEN ? AND ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindString(_argIndex, type);
    _argIndex = 2;
    _statement.bindLong(_argIndex, amount);
    _argIndex = 3;
    _statement.bindString(_argIndex, from);
    _argIndex = 4;
    _statement.bindString(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfLinkedTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedTxnId");
          final int _cursorIndexOfScheduledPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledPaymentId");
          final int _cursorIndexOfSmsId = CursorUtil.getColumnIndexOrThrow(_cursor, "smsId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpTime;
            if (_cursor.isNull(_cursorIndexOfTime)) {
              _tmpTime = null;
            } else {
              _tmpTime = _cursor.getString(_cursorIndexOfTime);
            }
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpDirection;
            _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpRdId;
            if (_cursor.isNull(_cursorIndexOfRdId)) {
              _tmpRdId = null;
            } else {
              _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            }
            final String _tmpFdId;
            if (_cursor.isNull(_cursorIndexOfFdId)) {
              _tmpFdId = null;
            } else {
              _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            }
            final String _tmpPfId;
            if (_cursor.isNull(_cursorIndexOfPfId)) {
              _tmpPfId = null;
            } else {
              _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpLinkedTxnId;
            if (_cursor.isNull(_cursorIndexOfLinkedTxnId)) {
              _tmpLinkedTxnId = null;
            } else {
              _tmpLinkedTxnId = _cursor.getString(_cursorIndexOfLinkedTxnId);
            }
            final String _tmpScheduledPaymentId;
            if (_cursor.isNull(_cursorIndexOfScheduledPaymentId)) {
              _tmpScheduledPaymentId = null;
            } else {
              _tmpScheduledPaymentId = _cursor.getString(_cursorIndexOfScheduledPaymentId);
            }
            final String _tmpSmsId;
            if (_cursor.isNull(_cursorIndexOfSmsId)) {
              _tmpSmsId = null;
            } else {
              _tmpSmsId = _cursor.getString(_cursorIndexOfSmsId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TransactionEntity(_tmpId,_tmpDate,_tmpTime,_tmpAmount,_tmpType,_tmpDirection,_tmpAccountId,_tmpToAccountId,_tmpCardId,_tmpRdId,_tmpFdId,_tmpPfId,_tmpCategoryId,_tmpMerchant,_tmpDescription,_tmpSource,_tmpReference,_tmpNotes,_tmpLinkedTxnId,_tmpScheduledPaymentId,_tmpSmsId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object transactionsByReference(final String reference, final long amount,
      final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_transactions WHERE reference = ? AND amount = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, reference);
    _argIndex = 2;
    _statement.bindLong(_argIndex, amount);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfLinkedTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedTxnId");
          final int _cursorIndexOfScheduledPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledPaymentId");
          final int _cursorIndexOfSmsId = CursorUtil.getColumnIndexOrThrow(_cursor, "smsId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpTime;
            if (_cursor.isNull(_cursorIndexOfTime)) {
              _tmpTime = null;
            } else {
              _tmpTime = _cursor.getString(_cursorIndexOfTime);
            }
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpDirection;
            _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpRdId;
            if (_cursor.isNull(_cursorIndexOfRdId)) {
              _tmpRdId = null;
            } else {
              _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            }
            final String _tmpFdId;
            if (_cursor.isNull(_cursorIndexOfFdId)) {
              _tmpFdId = null;
            } else {
              _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            }
            final String _tmpPfId;
            if (_cursor.isNull(_cursorIndexOfPfId)) {
              _tmpPfId = null;
            } else {
              _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpLinkedTxnId;
            if (_cursor.isNull(_cursorIndexOfLinkedTxnId)) {
              _tmpLinkedTxnId = null;
            } else {
              _tmpLinkedTxnId = _cursor.getString(_cursorIndexOfLinkedTxnId);
            }
            final String _tmpScheduledPaymentId;
            if (_cursor.isNull(_cursorIndexOfScheduledPaymentId)) {
              _tmpScheduledPaymentId = null;
            } else {
              _tmpScheduledPaymentId = _cursor.getString(_cursorIndexOfScheduledPaymentId);
            }
            final String _tmpSmsId;
            if (_cursor.isNull(_cursorIndexOfSmsId)) {
              _tmpSmsId = null;
            } else {
              _tmpSmsId = _cursor.getString(_cursorIndexOfSmsId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TransactionEntity(_tmpId,_tmpDate,_tmpTime,_tmpAmount,_tmpType,_tmpDirection,_tmpAccountId,_tmpToAccountId,_tmpCardId,_tmpRdId,_tmpFdId,_tmpPfId,_tmpCategoryId,_tmpMerchant,_tmpDescription,_tmpSource,_tmpReference,_tmpNotes,_tmpLinkedTxnId,_tmpScheduledPaymentId,_tmpSmsId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object pendingSmsCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM fin_sms WHERE status = 'PENDING'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allAccounts(final Continuation<? super List<AccountEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_accounts";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AccountEntity>>() {
      @Override
      @NonNull
      public List<AccountEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMaskedNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "maskedNumber");
          final int _cursorIndexOfOpeningBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBalance");
          final int _cursorIndexOfOpeningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "openingDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLowBalanceThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "lowBalanceThreshold");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<AccountEntity> _result = new ArrayList<AccountEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccountEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpMaskedNumber;
            _tmpMaskedNumber = _cursor.getString(_cursorIndexOfMaskedNumber);
            final long _tmpOpeningBalance;
            _tmpOpeningBalance = _cursor.getLong(_cursorIndexOfOpeningBalance);
            final String _tmpOpeningDate;
            _tmpOpeningDate = _cursor.getString(_cursorIndexOfOpeningDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpLowBalanceThreshold;
            if (_cursor.isNull(_cursorIndexOfLowBalanceThreshold)) {
              _tmpLowBalanceThreshold = null;
            } else {
              _tmpLowBalanceThreshold = _cursor.getLong(_cursorIndexOfLowBalanceThreshold);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new AccountEntity(_tmpId,_tmpName,_tmpBankName,_tmpType,_tmpMaskedNumber,_tmpOpeningBalance,_tmpOpeningDate,_tmpStatus,_tmpLowBalanceThreshold,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allTransactions(final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_transactions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfLinkedTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedTxnId");
          final int _cursorIndexOfScheduledPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledPaymentId");
          final int _cursorIndexOfSmsId = CursorUtil.getColumnIndexOrThrow(_cursor, "smsId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpTime;
            if (_cursor.isNull(_cursorIndexOfTime)) {
              _tmpTime = null;
            } else {
              _tmpTime = _cursor.getString(_cursorIndexOfTime);
            }
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpDirection;
            _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpRdId;
            if (_cursor.isNull(_cursorIndexOfRdId)) {
              _tmpRdId = null;
            } else {
              _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            }
            final String _tmpFdId;
            if (_cursor.isNull(_cursorIndexOfFdId)) {
              _tmpFdId = null;
            } else {
              _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            }
            final String _tmpPfId;
            if (_cursor.isNull(_cursorIndexOfPfId)) {
              _tmpPfId = null;
            } else {
              _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpLinkedTxnId;
            if (_cursor.isNull(_cursorIndexOfLinkedTxnId)) {
              _tmpLinkedTxnId = null;
            } else {
              _tmpLinkedTxnId = _cursor.getString(_cursorIndexOfLinkedTxnId);
            }
            final String _tmpScheduledPaymentId;
            if (_cursor.isNull(_cursorIndexOfScheduledPaymentId)) {
              _tmpScheduledPaymentId = null;
            } else {
              _tmpScheduledPaymentId = _cursor.getString(_cursorIndexOfScheduledPaymentId);
            }
            final String _tmpSmsId;
            if (_cursor.isNull(_cursorIndexOfSmsId)) {
              _tmpSmsId = null;
            } else {
              _tmpSmsId = _cursor.getString(_cursorIndexOfSmsId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TransactionEntity(_tmpId,_tmpDate,_tmpTime,_tmpAmount,_tmpType,_tmpDirection,_tmpAccountId,_tmpToAccountId,_tmpCardId,_tmpRdId,_tmpFdId,_tmpPfId,_tmpCategoryId,_tmpMerchant,_tmpDescription,_tmpSource,_tmpReference,_tmpNotes,_tmpLinkedTxnId,_tmpScheduledPaymentId,_tmpSmsId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allCategories(final Continuation<? super List<CategoryEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_categories";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CategoryEntity>>() {
      @Override
      @NonNull
      public List<CategoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfIsDefault = CursorUtil.getColumnIndexOrThrow(_cursor, "isDefault");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final List<CategoryEntity> _result = new ArrayList<CategoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final boolean _tmpIsDefault;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDefault);
            _tmpIsDefault = _tmp != 0;
            final boolean _tmpArchived;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfArchived);
            _tmpArchived = _tmp_1 != 0;
            _item = new CategoryEntity(_tmpId,_tmpName,_tmpKind,_tmpIsDefault,_tmpArchived);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allRules(final Continuation<? super List<CategoryRuleEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_category_rules";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CategoryRuleEntity>>() {
      @Override
      @NonNull
      public List<CategoryRuleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPattern = CursorUtil.getColumnIndexOrThrow(_cursor, "pattern");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfTxnType = CursorUtil.getColumnIndexOrThrow(_cursor, "txnType");
          final int _cursorIndexOfTrusted = CursorUtil.getColumnIndexOrThrow(_cursor, "trusted");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<CategoryRuleEntity> _result = new ArrayList<CategoryRuleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoryRuleEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPattern;
            _tmpPattern = _cursor.getString(_cursorIndexOfPattern);
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpTxnType;
            if (_cursor.isNull(_cursorIndexOfTxnType)) {
              _tmpTxnType = null;
            } else {
              _tmpTxnType = _cursor.getString(_cursorIndexOfTxnType);
            }
            final boolean _tmpTrusted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfTrusted);
            _tmpTrusted = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CategoryRuleEntity(_tmpId,_tmpPattern,_tmpCategoryId,_tmpTxnType,_tmpTrusted,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allSms(final Continuation<? super List<SmsEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_sms";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SmsEntity>>() {
      @Override
      @NonNull
      public List<SmsEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfHash = CursorUtil.getColumnIndexOrThrow(_cursor, "hash");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfAccountSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "accountSuffix");
          final int _cursorIndexOfCardSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "cardSuffix");
          final int _cursorIndexOfProduct = CursorUtil.getColumnIndexOrThrow(_cursor, "product");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfTxnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "txnDate");
          final int _cursorIndexOfTxnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "txnTime");
          final int _cursorIndexOfMerchant = CursorUtil.getColumnIndexOrThrow(_cursor, "merchant");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfUpiRef = CursorUtil.getColumnIndexOrThrow(_cursor, "upiRef");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfNarration = CursorUtil.getColumnIndexOrThrow(_cursor, "narration");
          final int _cursorIndexOfAvailableBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "availableBalance");
          final int _cursorIndexOfCounterparty = CursorUtil.getColumnIndexOrThrow(_cursor, "counterparty");
          final int _cursorIndexOfIsRefund = CursorUtil.getColumnIndexOrThrow(_cursor, "isRefund");
          final int _cursorIndexOfIsReversal = CursorUtil.getColumnIndexOrThrow(_cursor, "isReversal");
          final int _cursorIndexOfSuggestedType = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedType");
          final int _cursorIndexOfSuggestedCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestedCategoryId");
          final int _cursorIndexOfMatchedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedAccountId");
          final int _cursorIndexOfMatchedToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedToAccountId");
          final int _cursorIndexOfMatchedCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedCardId");
          final int _cursorIndexOfMatchedRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedRdId");
          final int _cursorIndexOfMatchedFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchedFdId");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
          final List<SmsEntity> _result = new ArrayList<SmsEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SmsEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpHash;
            _tmpHash = _cursor.getString(_cursorIndexOfHash);
            final String _tmpSender;
            _tmpSender = _cursor.getString(_cursorIndexOfSender);
            final String _tmpBody;
            _tmpBody = _cursor.getString(_cursorIndexOfBody);
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpBankName;
            if (_cursor.isNull(_cursorIndexOfBankName)) {
              _tmpBankName = null;
            } else {
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            }
            final String _tmpAccountSuffix;
            if (_cursor.isNull(_cursorIndexOfAccountSuffix)) {
              _tmpAccountSuffix = null;
            } else {
              _tmpAccountSuffix = _cursor.getString(_cursorIndexOfAccountSuffix);
            }
            final String _tmpCardSuffix;
            if (_cursor.isNull(_cursorIndexOfCardSuffix)) {
              _tmpCardSuffix = null;
            } else {
              _tmpCardSuffix = _cursor.getString(_cursorIndexOfCardSuffix);
            }
            final String _tmpProduct;
            if (_cursor.isNull(_cursorIndexOfProduct)) {
              _tmpProduct = null;
            } else {
              _tmpProduct = _cursor.getString(_cursorIndexOfProduct);
            }
            final Long _tmpAmount;
            if (_cursor.isNull(_cursorIndexOfAmount)) {
              _tmpAmount = null;
            } else {
              _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            }
            final String _tmpDirection;
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _tmpDirection = null;
            } else {
              _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            }
            final String _tmpTxnDate;
            if (_cursor.isNull(_cursorIndexOfTxnDate)) {
              _tmpTxnDate = null;
            } else {
              _tmpTxnDate = _cursor.getString(_cursorIndexOfTxnDate);
            }
            final String _tmpTxnTime;
            if (_cursor.isNull(_cursorIndexOfTxnTime)) {
              _tmpTxnTime = null;
            } else {
              _tmpTxnTime = _cursor.getString(_cursorIndexOfTxnTime);
            }
            final String _tmpMerchant;
            if (_cursor.isNull(_cursorIndexOfMerchant)) {
              _tmpMerchant = null;
            } else {
              _tmpMerchant = _cursor.getString(_cursorIndexOfMerchant);
            }
            final String _tmpPaymentMethod;
            if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
              _tmpPaymentMethod = null;
            } else {
              _tmpPaymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
            }
            final String _tmpUpiRef;
            if (_cursor.isNull(_cursorIndexOfUpiRef)) {
              _tmpUpiRef = null;
            } else {
              _tmpUpiRef = _cursor.getString(_cursorIndexOfUpiRef);
            }
            final String _tmpReference;
            if (_cursor.isNull(_cursorIndexOfReference)) {
              _tmpReference = null;
            } else {
              _tmpReference = _cursor.getString(_cursorIndexOfReference);
            }
            final String _tmpNarration;
            if (_cursor.isNull(_cursorIndexOfNarration)) {
              _tmpNarration = null;
            } else {
              _tmpNarration = _cursor.getString(_cursorIndexOfNarration);
            }
            final Long _tmpAvailableBalance;
            if (_cursor.isNull(_cursorIndexOfAvailableBalance)) {
              _tmpAvailableBalance = null;
            } else {
              _tmpAvailableBalance = _cursor.getLong(_cursorIndexOfAvailableBalance);
            }
            final String _tmpCounterparty;
            if (_cursor.isNull(_cursorIndexOfCounterparty)) {
              _tmpCounterparty = null;
            } else {
              _tmpCounterparty = _cursor.getString(_cursorIndexOfCounterparty);
            }
            final boolean _tmpIsRefund;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRefund);
            _tmpIsRefund = _tmp != 0;
            final boolean _tmpIsReversal;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsReversal);
            _tmpIsReversal = _tmp_1 != 0;
            final String _tmpSuggestedType;
            if (_cursor.isNull(_cursorIndexOfSuggestedType)) {
              _tmpSuggestedType = null;
            } else {
              _tmpSuggestedType = _cursor.getString(_cursorIndexOfSuggestedType);
            }
            final String _tmpSuggestedCategoryId;
            if (_cursor.isNull(_cursorIndexOfSuggestedCategoryId)) {
              _tmpSuggestedCategoryId = null;
            } else {
              _tmpSuggestedCategoryId = _cursor.getString(_cursorIndexOfSuggestedCategoryId);
            }
            final String _tmpMatchedAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedAccountId)) {
              _tmpMatchedAccountId = null;
            } else {
              _tmpMatchedAccountId = _cursor.getString(_cursorIndexOfMatchedAccountId);
            }
            final String _tmpMatchedToAccountId;
            if (_cursor.isNull(_cursorIndexOfMatchedToAccountId)) {
              _tmpMatchedToAccountId = null;
            } else {
              _tmpMatchedToAccountId = _cursor.getString(_cursorIndexOfMatchedToAccountId);
            }
            final String _tmpMatchedCardId;
            if (_cursor.isNull(_cursorIndexOfMatchedCardId)) {
              _tmpMatchedCardId = null;
            } else {
              _tmpMatchedCardId = _cursor.getString(_cursorIndexOfMatchedCardId);
            }
            final String _tmpMatchedRdId;
            if (_cursor.isNull(_cursorIndexOfMatchedRdId)) {
              _tmpMatchedRdId = null;
            } else {
              _tmpMatchedRdId = _cursor.getString(_cursorIndexOfMatchedRdId);
            }
            final String _tmpMatchedFdId;
            if (_cursor.isNull(_cursorIndexOfMatchedFdId)) {
              _tmpMatchedFdId = null;
            } else {
              _tmpMatchedFdId = _cursor.getString(_cursorIndexOfMatchedFdId);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final Long _tmpProcessedAt;
            if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
              _tmpProcessedAt = null;
            } else {
              _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
            }
            _item = new SmsEntity(_tmpId,_tmpHash,_tmpSender,_tmpBody,_tmpReceivedAt,_tmpStatus,_tmpBankName,_tmpAccountSuffix,_tmpCardSuffix,_tmpProduct,_tmpAmount,_tmpDirection,_tmpTxnDate,_tmpTxnTime,_tmpMerchant,_tmpPaymentMethod,_tmpUpiRef,_tmpReference,_tmpNarration,_tmpAvailableBalance,_tmpCounterparty,_tmpIsRefund,_tmpIsReversal,_tmpSuggestedType,_tmpSuggestedCategoryId,_tmpMatchedAccountId,_tmpMatchedToAccountId,_tmpMatchedCardId,_tmpMatchedRdId,_tmpMatchedFdId,_tmpTransactionId,_tmpProcessedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allCards(final Continuation<? super List<CreditCardEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_cards";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CreditCardEntity>>() {
      @Override
      @NonNull
      public List<CreditCardEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMaskedNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "maskedNumber");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfOpeningOutstanding = CursorUtil.getColumnIndexOrThrow(_cursor, "openingOutstanding");
          final int _cursorIndexOfOpeningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "openingDate");
          final int _cursorIndexOfBillingDay = CursorUtil.getColumnIndexOrThrow(_cursor, "billingDay");
          final int _cursorIndexOfStatementDay = CursorUtil.getColumnIndexOrThrow(_cursor, "statementDay");
          final int _cursorIndexOfDueDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDay");
          final int _cursorIndexOfAnnualFee = CursorUtil.getColumnIndexOrThrow(_cursor, "annualFee");
          final int _cursorIndexOfRewardPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "rewardPoints");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CreditCardEntity> _result = new ArrayList<CreditCardEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CreditCardEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMaskedNumber;
            _tmpMaskedNumber = _cursor.getString(_cursorIndexOfMaskedNumber);
            final long _tmpCreditLimit;
            _tmpCreditLimit = _cursor.getLong(_cursorIndexOfCreditLimit);
            final long _tmpOpeningOutstanding;
            _tmpOpeningOutstanding = _cursor.getLong(_cursorIndexOfOpeningOutstanding);
            final String _tmpOpeningDate;
            _tmpOpeningDate = _cursor.getString(_cursorIndexOfOpeningDate);
            final int _tmpBillingDay;
            _tmpBillingDay = _cursor.getInt(_cursorIndexOfBillingDay);
            final int _tmpStatementDay;
            _tmpStatementDay = _cursor.getInt(_cursorIndexOfStatementDay);
            final int _tmpDueDay;
            _tmpDueDay = _cursor.getInt(_cursorIndexOfDueDay);
            final long _tmpAnnualFee;
            _tmpAnnualFee = _cursor.getLong(_cursorIndexOfAnnualFee);
            final long _tmpRewardPoints;
            _tmpRewardPoints = _cursor.getLong(_cursorIndexOfRewardPoints);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CreditCardEntity(_tmpId,_tmpBankName,_tmpName,_tmpMaskedNumber,_tmpCreditLimit,_tmpOpeningOutstanding,_tmpOpeningDate,_tmpBillingDay,_tmpStatementDay,_tmpDueDay,_tmpAnnualFee,_tmpRewardPoints,_tmpStatus,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allStatements(final Continuation<? super List<CardStatementEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_card_statements";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CardStatementEntity>>() {
      @Override
      @NonNull
      public List<CardStatementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfStatementDate = CursorUtil.getColumnIndexOrThrow(_cursor, "statementDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfTotalDue = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDue");
          final int _cursorIndexOfMinimumDue = CursorUtil.getColumnIndexOrThrow(_cursor, "minimumDue");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<CardStatementEntity> _result = new ArrayList<CardStatementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CardStatementEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCardId;
            _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            final String _tmpStatementDate;
            _tmpStatementDate = _cursor.getString(_cursorIndexOfStatementDate);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpTotalDue;
            _tmpTotalDue = _cursor.getLong(_cursorIndexOfTotalDue);
            final long _tmpMinimumDue;
            _tmpMinimumDue = _cursor.getLong(_cursorIndexOfMinimumDue);
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CardStatementEntity(_tmpId,_tmpCardId,_tmpStatementDate,_tmpDueDate,_tmpTotalDue,_tmpMinimumDue,_tmpNotes,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allScheduled(final Continuation<? super List<ScheduledPaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_scheduled";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ScheduledPaymentEntity>>() {
      @Override
      @NonNull
      public List<ScheduledPaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "accountId");
          final int _cursorIndexOfCardId = CursorUtil.getColumnIndexOrThrow(_cursor, "cardId");
          final int _cursorIndexOfToAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "toAccountId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "endDate");
          final int _cursorIndexOfReminderDaysBefore = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderDaysBefore");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ScheduledPaymentEntity> _result = new ArrayList<ScheduledPaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScheduledPaymentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpAccountId;
            if (_cursor.isNull(_cursorIndexOfAccountId)) {
              _tmpAccountId = null;
            } else {
              _tmpAccountId = _cursor.getString(_cursorIndexOfAccountId);
            }
            final String _tmpCardId;
            if (_cursor.isNull(_cursorIndexOfCardId)) {
              _tmpCardId = null;
            } else {
              _tmpCardId = _cursor.getString(_cursorIndexOfCardId);
            }
            final String _tmpToAccountId;
            if (_cursor.isNull(_cursorIndexOfToAccountId)) {
              _tmpToAccountId = null;
            } else {
              _tmpToAccountId = _cursor.getString(_cursorIndexOfToAccountId);
            }
            final String _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
            }
            final String _tmpFrequency;
            _tmpFrequency = _cursor.getString(_cursorIndexOfFrequency);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpNextDueDate;
            _tmpNextDueDate = _cursor.getString(_cursorIndexOfNextDueDate);
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final int _tmpReminderDaysBefore;
            _tmpReminderDaysBefore = _cursor.getInt(_cursorIndexOfReminderDaysBefore);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ScheduledPaymentEntity(_tmpId,_tmpName,_tmpAmount,_tmpKind,_tmpAccountId,_tmpCardId,_tmpToAccountId,_tmpCategoryId,_tmpFrequency,_tmpStartDate,_tmpNextDueDate,_tmpEndDate,_tmpReminderDaysBefore,_tmpStatus,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allOccurrences(
      final Continuation<? super List<ScheduledOccurrenceEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_scheduled_occurrences";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ScheduledOccurrenceEntity>>() {
      @Override
      @NonNull
      public List<ScheduledOccurrenceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentId");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfActualDate = CursorUtil.getColumnIndexOrThrow(_cursor, "actualDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfActedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "actedAt");
          final List<ScheduledOccurrenceEntity> _result = new ArrayList<ScheduledOccurrenceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScheduledOccurrenceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPaymentId;
            _tmpPaymentId = _cursor.getString(_cursorIndexOfPaymentId);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpActualDate;
            if (_cursor.isNull(_cursorIndexOfActualDate)) {
              _tmpActualDate = null;
            } else {
              _tmpActualDate = _cursor.getString(_cursorIndexOfActualDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final long _tmpActedAt;
            _tmpActedAt = _cursor.getLong(_cursorIndexOfActedAt);
            _item = new ScheduledOccurrenceEntity(_tmpId,_tmpPaymentId,_tmpDueDate,_tmpStatus,_tmpActualDate,_tmpTransactionId,_tmpActedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allRds(final Continuation<? super List<RecurringDepositEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_rds";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RecurringDepositEntity>>() {
      @Override
      @NonNull
      public List<RecurringDepositEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMonthlyInstallment = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyInstallment");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfTenureMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "tenureMonths");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<RecurringDepositEntity> _result = new ArrayList<RecurringDepositEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RecurringDepositEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpMonthlyInstallment;
            _tmpMonthlyInstallment = _cursor.getLong(_cursorIndexOfMonthlyInstallment);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final int _tmpTenureMonths;
            _tmpTenureMonths = _cursor.getInt(_cursorIndexOfTenureMonths);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new RecurringDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpMonthlyInstallment,_tmpInterestRate,_tmpTenureMonths,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpLinkedAccountId,_tmpAccountNumber,_tmpStatus,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allRdInstallments(
      final Continuation<? super List<RdInstallmentEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_rd_installments";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RdInstallmentEntity>>() {
      @Override
      @NonNull
      public List<RdInstallmentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRdId = CursorUtil.getColumnIndexOrThrow(_cursor, "rdId");
          final int _cursorIndexOfInstallmentNo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentNo");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidDate = CursorUtil.getColumnIndexOrThrow(_cursor, "paidDate");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final List<RdInstallmentEntity> _result = new ArrayList<RdInstallmentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RdInstallmentEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRdId;
            _tmpRdId = _cursor.getString(_cursorIndexOfRdId);
            final int _tmpInstallmentNo;
            _tmpInstallmentNo = _cursor.getInt(_cursorIndexOfInstallmentNo);
            final String _tmpDueDate;
            _tmpDueDate = _cursor.getString(_cursorIndexOfDueDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPaidDate;
            if (_cursor.isNull(_cursorIndexOfPaidDate)) {
              _tmpPaidDate = null;
            } else {
              _tmpPaidDate = _cursor.getString(_cursorIndexOfPaidDate);
            }
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            _item = new RdInstallmentEntity(_tmpId,_tmpRdId,_tmpInstallmentNo,_tmpDueDate,_tmpAmount,_tmpStatus,_tmpPaidDate,_tmpTransactionId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allFds(final Continuation<? super List<FixedDepositEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_fds";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FixedDepositEntity>>() {
      @Override
      @NonNull
      public List<FixedDepositEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPrincipal = CursorUtil.getColumnIndexOrThrow(_cursor, "principal");
          final int _cursorIndexOfInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "interestRate");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfMaturityDate = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityDate");
          final int _cursorIndexOfCompounding = CursorUtil.getColumnIndexOrThrow(_cursor, "compounding");
          final int _cursorIndexOfPayoutType = CursorUtil.getColumnIndexOrThrow(_cursor, "payoutType");
          final int _cursorIndexOfLinkedAccountId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedAccountId");
          final int _cursorIndexOfAccountNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "accountNumber");
          final int _cursorIndexOfMaturityInstruction = CursorUtil.getColumnIndexOrThrow(_cursor, "maturityInstruction");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPreviousFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousFdId");
          final int _cursorIndexOfClosedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "closedDate");
          final int _cursorIndexOfActualMaturityAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "actualMaturityAmount");
          final int _cursorIndexOfPenaltyRate = CursorUtil.getColumnIndexOrThrow(_cursor, "penaltyRate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<FixedDepositEntity> _result = new ArrayList<FixedDepositEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FixedDepositEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpPrincipal;
            _tmpPrincipal = _cursor.getLong(_cursorIndexOfPrincipal);
            final double _tmpInterestRate;
            _tmpInterestRate = _cursor.getDouble(_cursorIndexOfInterestRate);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpMaturityDate;
            _tmpMaturityDate = _cursor.getString(_cursorIndexOfMaturityDate);
            final String _tmpCompounding;
            _tmpCompounding = _cursor.getString(_cursorIndexOfCompounding);
            final String _tmpPayoutType;
            _tmpPayoutType = _cursor.getString(_cursorIndexOfPayoutType);
            final String _tmpLinkedAccountId;
            if (_cursor.isNull(_cursorIndexOfLinkedAccountId)) {
              _tmpLinkedAccountId = null;
            } else {
              _tmpLinkedAccountId = _cursor.getString(_cursorIndexOfLinkedAccountId);
            }
            final String _tmpAccountNumber;
            _tmpAccountNumber = _cursor.getString(_cursorIndexOfAccountNumber);
            final String _tmpMaturityInstruction;
            _tmpMaturityInstruction = _cursor.getString(_cursorIndexOfMaturityInstruction);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPreviousFdId;
            if (_cursor.isNull(_cursorIndexOfPreviousFdId)) {
              _tmpPreviousFdId = null;
            } else {
              _tmpPreviousFdId = _cursor.getString(_cursorIndexOfPreviousFdId);
            }
            final String _tmpClosedDate;
            if (_cursor.isNull(_cursorIndexOfClosedDate)) {
              _tmpClosedDate = null;
            } else {
              _tmpClosedDate = _cursor.getString(_cursorIndexOfClosedDate);
            }
            final Long _tmpActualMaturityAmount;
            if (_cursor.isNull(_cursorIndexOfActualMaturityAmount)) {
              _tmpActualMaturityAmount = null;
            } else {
              _tmpActualMaturityAmount = _cursor.getLong(_cursorIndexOfActualMaturityAmount);
            }
            final Double _tmpPenaltyRate;
            if (_cursor.isNull(_cursorIndexOfPenaltyRate)) {
              _tmpPenaltyRate = null;
            } else {
              _tmpPenaltyRate = _cursor.getDouble(_cursorIndexOfPenaltyRate);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new FixedDepositEntity(_tmpId,_tmpBankName,_tmpName,_tmpPrincipal,_tmpInterestRate,_tmpStartDate,_tmpMaturityDate,_tmpCompounding,_tmpPayoutType,_tmpLinkedAccountId,_tmpAccountNumber,_tmpMaturityInstruction,_tmpStatus,_tmpPreviousFdId,_tmpClosedDate,_tmpActualMaturityAmount,_tmpPenaltyRate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allFdPayouts(final Continuation<? super List<FdPayoutEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_fd_payouts";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FdPayoutEntity>>() {
      @Override
      @NonNull
      public List<FdPayoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFdId = CursorUtil.getColumnIndexOrThrow(_cursor, "fdId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfTransactionId = CursorUtil.getColumnIndexOrThrow(_cursor, "transactionId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<FdPayoutEntity> _result = new ArrayList<FdPayoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FdPayoutEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpFdId;
            _tmpFdId = _cursor.getString(_cursorIndexOfFdId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpTransactionId;
            if (_cursor.isNull(_cursorIndexOfTransactionId)) {
              _tmpTransactionId = null;
            } else {
              _tmpTransactionId = _cursor.getString(_cursorIndexOfTransactionId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new FdPayoutEntity(_tmpId,_tmpFdId,_tmpDate,_tmpAmount,_tmpKind,_tmpTransactionId,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allPfAccounts(final Continuation<? super List<PfAccountEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_pf_accounts";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PfAccountEntity>>() {
      @Override
      @NonNull
      public List<PfAccountEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUan = CursorUtil.getColumnIndexOrThrow(_cursor, "uan");
          final int _cursorIndexOfMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "memberId");
          final int _cursorIndexOfEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "employer");
          final int _cursorIndexOfJoiningDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joiningDate");
          final int _cursorIndexOfExitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "exitDate");
          final int _cursorIndexOfOpeningEmployee = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEmployee");
          final int _cursorIndexOfOpeningEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEmployer");
          final int _cursorIndexOfOpeningEps = CursorUtil.getColumnIndexOrThrow(_cursor, "openingEps");
          final int _cursorIndexOfBasicDa = CursorUtil.getColumnIndexOrThrow(_cursor, "basicDa");
          final int _cursorIndexOfEmployeeRate = CursorUtil.getColumnIndexOrThrow(_cursor, "employeeRate");
          final int _cursorIndexOfEmployerRate = CursorUtil.getColumnIndexOrThrow(_cursor, "employerRate");
          final int _cursorIndexOfEpsWageCeiling = CursorUtil.getColumnIndexOrThrow(_cursor, "epsWageCeiling");
          final int _cursorIndexOfAnnualInterestRate = CursorUtil.getColumnIndexOrThrow(_cursor, "annualInterestRate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPreviousPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousPfId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<PfAccountEntity> _result = new ArrayList<PfAccountEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PfAccountEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUan;
            _tmpUan = _cursor.getString(_cursorIndexOfUan);
            final String _tmpMemberId;
            _tmpMemberId = _cursor.getString(_cursorIndexOfMemberId);
            final String _tmpEmployer;
            _tmpEmployer = _cursor.getString(_cursorIndexOfEmployer);
            final String _tmpJoiningDate;
            _tmpJoiningDate = _cursor.getString(_cursorIndexOfJoiningDate);
            final String _tmpExitDate;
            if (_cursor.isNull(_cursorIndexOfExitDate)) {
              _tmpExitDate = null;
            } else {
              _tmpExitDate = _cursor.getString(_cursorIndexOfExitDate);
            }
            final long _tmpOpeningEmployee;
            _tmpOpeningEmployee = _cursor.getLong(_cursorIndexOfOpeningEmployee);
            final long _tmpOpeningEmployer;
            _tmpOpeningEmployer = _cursor.getLong(_cursorIndexOfOpeningEmployer);
            final long _tmpOpeningEps;
            _tmpOpeningEps = _cursor.getLong(_cursorIndexOfOpeningEps);
            final long _tmpBasicDa;
            _tmpBasicDa = _cursor.getLong(_cursorIndexOfBasicDa);
            final double _tmpEmployeeRate;
            _tmpEmployeeRate = _cursor.getDouble(_cursorIndexOfEmployeeRate);
            final double _tmpEmployerRate;
            _tmpEmployerRate = _cursor.getDouble(_cursorIndexOfEmployerRate);
            final long _tmpEpsWageCeiling;
            _tmpEpsWageCeiling = _cursor.getLong(_cursorIndexOfEpsWageCeiling);
            final double _tmpAnnualInterestRate;
            _tmpAnnualInterestRate = _cursor.getDouble(_cursorIndexOfAnnualInterestRate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPreviousPfId;
            if (_cursor.isNull(_cursorIndexOfPreviousPfId)) {
              _tmpPreviousPfId = null;
            } else {
              _tmpPreviousPfId = _cursor.getString(_cursorIndexOfPreviousPfId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new PfAccountEntity(_tmpId,_tmpUan,_tmpMemberId,_tmpEmployer,_tmpJoiningDate,_tmpExitDate,_tmpOpeningEmployee,_tmpOpeningEmployer,_tmpOpeningEps,_tmpBasicDa,_tmpEmployeeRate,_tmpEmployerRate,_tmpEpsWageCeiling,_tmpAnnualInterestRate,_tmpStatus,_tmpPreviousPfId,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allPfEntries(final Continuation<? super List<PfEntryEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_pf_entries";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PfEntryEntity>>() {
      @Override
      @NonNull
      public List<PfEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPfId = CursorUtil.getColumnIndexOrThrow(_cursor, "pfId");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfEmployee = CursorUtil.getColumnIndexOrThrow(_cursor, "employee");
          final int _cursorIndexOfEmployer = CursorUtil.getColumnIndexOrThrow(_cursor, "employer");
          final int _cursorIndexOfEps = CursorUtil.getColumnIndexOrThrow(_cursor, "eps");
          final int _cursorIndexOfIsExpected = CursorUtil.getColumnIndexOrThrow(_cursor, "isExpected");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PfEntryEntity> _result = new ArrayList<PfEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PfEntryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPfId;
            _tmpPfId = _cursor.getString(_cursorIndexOfPfId);
            final String _tmpMonth;
            _tmpMonth = _cursor.getString(_cursorIndexOfMonth);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final long _tmpEmployee;
            _tmpEmployee = _cursor.getLong(_cursorIndexOfEmployee);
            final long _tmpEmployer;
            _tmpEmployer = _cursor.getLong(_cursorIndexOfEmployer);
            final long _tmpEps;
            _tmpEps = _cursor.getLong(_cursorIndexOfEps);
            final boolean _tmpIsExpected;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsExpected);
            _tmpIsExpected = _tmp != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PfEntryEntity(_tmpId,_tmpPfId,_tmpMonth,_tmpKind,_tmpEmployee,_tmpEmployer,_tmpEps,_tmpIsExpected,_tmpNotes,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allManualItems(final Continuation<? super List<ManualItemEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_manual_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ManualItemEntity>>() {
      @Override
      @NonNull
      public List<ManualItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final int _cursorIndexOfAsOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "asOfDate");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ManualItemEntity> _result = new ArrayList<ManualItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ManualItemEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpValue;
            _tmpValue = _cursor.getLong(_cursorIndexOfValue);
            final String _tmpAsOfDate;
            _tmpAsOfDate = _cursor.getString(_cursorIndexOfAsOfDate);
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ManualItemEntity(_tmpId,_tmpKind,_tmpCategory,_tmpName,_tmpValue,_tmpAsOfDate,_tmpNotes,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allSnapshots(final Continuation<? super List<NetWorthSnapshotEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_networth_snapshots";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<NetWorthSnapshotEntity>>() {
      @Override
      @NonNull
      public List<NetWorthSnapshotEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYearMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "yearMonth");
          final int _cursorIndexOfAssets = CursorUtil.getColumnIndexOrThrow(_cursor, "assets");
          final int _cursorIndexOfLiabilities = CursorUtil.getColumnIndexOrThrow(_cursor, "liabilities");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "takenAt");
          final List<NetWorthSnapshotEntity> _result = new ArrayList<NetWorthSnapshotEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NetWorthSnapshotEntity _item;
            final String _tmpYearMonth;
            _tmpYearMonth = _cursor.getString(_cursorIndexOfYearMonth);
            final long _tmpAssets;
            _tmpAssets = _cursor.getLong(_cursorIndexOfAssets);
            final long _tmpLiabilities;
            _tmpLiabilities = _cursor.getLong(_cursorIndexOfLiabilities);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            _item = new NetWorthSnapshotEntity(_tmpYearMonth,_tmpAssets,_tmpLiabilities,_tmpTakenAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allReconciliations(
      final Continuation<? super List<ReconciliationEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_reconciliations";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReconciliationEntity>>() {
      @Override
      @NonNull
      public List<ReconciliationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTargetType = CursorUtil.getColumnIndexOrThrow(_cursor, "targetType");
          final int _cursorIndexOfTargetId = CursorUtil.getColumnIndexOrThrow(_cursor, "targetId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfReported = CursorUtil.getColumnIndexOrThrow(_cursor, "reported");
          final int _cursorIndexOfCalculated = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated");
          final int _cursorIndexOfAdjustmentTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "adjustmentTxnId");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ReconciliationEntity> _result = new ArrayList<ReconciliationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReconciliationEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTargetType;
            _tmpTargetType = _cursor.getString(_cursorIndexOfTargetType);
            final String _tmpTargetId;
            _tmpTargetId = _cursor.getString(_cursorIndexOfTargetId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpReported;
            _tmpReported = _cursor.getLong(_cursorIndexOfReported);
            final long _tmpCalculated;
            _tmpCalculated = _cursor.getLong(_cursorIndexOfCalculated);
            final String _tmpAdjustmentTxnId;
            if (_cursor.isNull(_cursorIndexOfAdjustmentTxnId)) {
              _tmpAdjustmentTxnId = null;
            } else {
              _tmpAdjustmentTxnId = _cursor.getString(_cursorIndexOfAdjustmentTxnId);
            }
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ReconciliationEntity(_tmpId,_tmpTargetType,_tmpTargetId,_tmpDate,_tmpReported,_tmpCalculated,_tmpAdjustmentTxnId,_tmpSource,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allAudit(final Continuation<? super List<AuditEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_audit";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AuditEntity>>() {
      @Override
      @NonNull
      public List<AuditEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAt = CursorUtil.getColumnIndexOrThrow(_cursor, "at");
          final int _cursorIndexOfEntity = CursorUtil.getColumnIndexOrThrow(_cursor, "entity");
          final int _cursorIndexOfEntityId = CursorUtil.getColumnIndexOrThrow(_cursor, "entityId");
          final int _cursorIndexOfAction = CursorUtil.getColumnIndexOrThrow(_cursor, "action");
          final int _cursorIndexOfDetails = CursorUtil.getColumnIndexOrThrow(_cursor, "details");
          final List<AuditEntity> _result = new ArrayList<AuditEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AuditEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final long _tmpAt;
            _tmpAt = _cursor.getLong(_cursorIndexOfAt);
            final String _tmpEntity;
            _tmpEntity = _cursor.getString(_cursorIndexOfEntity);
            final String _tmpEntityId;
            _tmpEntityId = _cursor.getString(_cursorIndexOfEntityId);
            final String _tmpAction;
            _tmpAction = _cursor.getString(_cursorIndexOfAction);
            final String _tmpDetails;
            _tmpDetails = _cursor.getString(_cursorIndexOfDetails);
            _item = new AuditEntity(_tmpId,_tmpAt,_tmpEntity,_tmpEntityId,_tmpAction,_tmpDetails);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allSavedCalculations(
      final Continuation<? super List<SavedCalculationEntity>> $completion) {
    final String _sql = "SELECT * FROM fin_saved_calculations";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SavedCalculationEntity>>() {
      @Override
      @NonNull
      public List<SavedCalculationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCalculator = CursorUtil.getColumnIndexOrThrow(_cursor, "calculator");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfInputs = CursorUtil.getColumnIndexOrThrow(_cursor, "inputs");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<SavedCalculationEntity> _result = new ArrayList<SavedCalculationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SavedCalculationEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCalculator;
            _tmpCalculator = _cursor.getString(_cursorIndexOfCalculator);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpInputs;
            _tmpInputs = _cursor.getString(_cursorIndexOfInputs);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new SavedCalculationEntity(_tmpId,_tmpCalculator,_tmpName,_tmpInputs,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
