package com.charan.officetracker.finance.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FinanceDatabase_Impl extends FinanceDatabase {
  private volatile FinanceDao _financeDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_accounts` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `bankName` TEXT NOT NULL, `type` TEXT NOT NULL, `maskedNumber` TEXT NOT NULL, `openingBalance` INTEGER NOT NULL, `openingDate` TEXT NOT NULL, `status` TEXT NOT NULL, `lowBalanceThreshold` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_transactions` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `time` TEXT, `amount` INTEGER NOT NULL, `type` TEXT NOT NULL, `direction` TEXT NOT NULL, `accountId` TEXT, `toAccountId` TEXT, `cardId` TEXT, `rdId` TEXT, `fdId` TEXT, `pfId` TEXT, `categoryId` TEXT, `merchant` TEXT, `description` TEXT, `source` TEXT NOT NULL, `reference` TEXT, `notes` TEXT, `linkedTxnId` TEXT, `scheduledPaymentId` TEXT, `smsId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_transactions_date` ON `fin_transactions` (`date`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_transactions_accountId` ON `fin_transactions` (`accountId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_transactions_cardId` ON `fin_transactions` (`cardId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_transactions_smsId` ON `fin_transactions` (`smsId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_categories` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `kind` TEXT NOT NULL, `isDefault` INTEGER NOT NULL, `archived` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_category_rules` (`id` TEXT NOT NULL, `pattern` TEXT NOT NULL, `categoryId` TEXT, `txnType` TEXT, `trusted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_sms` (`id` TEXT NOT NULL, `hash` TEXT NOT NULL, `sender` TEXT NOT NULL, `body` TEXT NOT NULL, `receivedAt` INTEGER NOT NULL, `status` TEXT NOT NULL, `bankName` TEXT, `accountSuffix` TEXT, `cardSuffix` TEXT, `product` TEXT, `amount` INTEGER, `direction` TEXT, `txnDate` TEXT, `txnTime` TEXT, `merchant` TEXT, `paymentMethod` TEXT, `upiRef` TEXT, `reference` TEXT, `narration` TEXT, `availableBalance` INTEGER, `counterparty` TEXT, `isRefund` INTEGER NOT NULL, `isReversal` INTEGER NOT NULL, `suggestedType` TEXT, `suggestedCategoryId` TEXT, `matchedAccountId` TEXT, `matchedToAccountId` TEXT, `matchedCardId` TEXT, `matchedRdId` TEXT, `matchedFdId` TEXT, `transactionId` TEXT, `processedAt` INTEGER, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_fin_sms_hash` ON `fin_sms` (`hash`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_sms_status` ON `fin_sms` (`status`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_cards` (`id` TEXT NOT NULL, `bankName` TEXT NOT NULL, `name` TEXT NOT NULL, `maskedNumber` TEXT NOT NULL, `creditLimit` INTEGER NOT NULL, `openingOutstanding` INTEGER NOT NULL, `openingDate` TEXT NOT NULL, `billingDay` INTEGER NOT NULL, `statementDay` INTEGER NOT NULL, `dueDay` INTEGER NOT NULL, `annualFee` INTEGER NOT NULL, `rewardPoints` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_card_statements` (`id` TEXT NOT NULL, `cardId` TEXT NOT NULL, `statementDate` TEXT NOT NULL, `dueDate` TEXT NOT NULL, `totalDue` INTEGER NOT NULL, `minimumDue` INTEGER NOT NULL, `notes` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_card_statements_cardId` ON `fin_card_statements` (`cardId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_scheduled` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `amount` INTEGER NOT NULL, `kind` TEXT NOT NULL, `accountId` TEXT, `cardId` TEXT, `toAccountId` TEXT, `categoryId` TEXT, `frequency` TEXT NOT NULL, `startDate` TEXT NOT NULL, `nextDueDate` TEXT NOT NULL, `endDate` TEXT, `reminderDaysBefore` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_scheduled_occurrences` (`id` TEXT NOT NULL, `paymentId` TEXT NOT NULL, `dueDate` TEXT NOT NULL, `status` TEXT NOT NULL, `actualDate` TEXT, `transactionId` TEXT, `actedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_scheduled_occurrences_paymentId` ON `fin_scheduled_occurrences` (`paymentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_rds` (`id` TEXT NOT NULL, `bankName` TEXT NOT NULL, `name` TEXT NOT NULL, `monthlyInstallment` INTEGER NOT NULL, `interestRate` REAL NOT NULL, `tenureMonths` INTEGER NOT NULL, `startDate` TEXT NOT NULL, `maturityDate` TEXT NOT NULL, `compounding` TEXT NOT NULL, `linkedAccountId` TEXT, `accountNumber` TEXT NOT NULL, `status` TEXT NOT NULL, `closedDate` TEXT, `actualMaturityAmount` INTEGER, `penaltyRate` REAL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_rd_installments` (`id` TEXT NOT NULL, `rdId` TEXT NOT NULL, `installmentNo` INTEGER NOT NULL, `dueDate` TEXT NOT NULL, `amount` INTEGER NOT NULL, `status` TEXT NOT NULL, `paidDate` TEXT, `transactionId` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_rd_installments_rdId` ON `fin_rd_installments` (`rdId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_fds` (`id` TEXT NOT NULL, `bankName` TEXT NOT NULL, `name` TEXT NOT NULL, `principal` INTEGER NOT NULL, `interestRate` REAL NOT NULL, `startDate` TEXT NOT NULL, `maturityDate` TEXT NOT NULL, `compounding` TEXT NOT NULL, `payoutType` TEXT NOT NULL, `linkedAccountId` TEXT, `accountNumber` TEXT NOT NULL, `maturityInstruction` TEXT NOT NULL, `status` TEXT NOT NULL, `previousFdId` TEXT, `closedDate` TEXT, `actualMaturityAmount` INTEGER, `penaltyRate` REAL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_fd_payouts` (`id` TEXT NOT NULL, `fdId` TEXT NOT NULL, `date` TEXT NOT NULL, `amount` INTEGER NOT NULL, `kind` TEXT NOT NULL, `transactionId` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_fd_payouts_fdId` ON `fin_fd_payouts` (`fdId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_pf_accounts` (`id` TEXT NOT NULL, `uan` TEXT NOT NULL, `memberId` TEXT NOT NULL, `employer` TEXT NOT NULL, `joiningDate` TEXT NOT NULL, `exitDate` TEXT, `openingEmployee` INTEGER NOT NULL, `openingEmployer` INTEGER NOT NULL, `openingEps` INTEGER NOT NULL, `basicDa` INTEGER NOT NULL, `employeeRate` REAL NOT NULL, `employerRate` REAL NOT NULL, `epsWageCeiling` INTEGER NOT NULL, `annualInterestRate` REAL NOT NULL, `status` TEXT NOT NULL, `previousPfId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_pf_entries` (`id` TEXT NOT NULL, `pfId` TEXT NOT NULL, `month` TEXT NOT NULL, `kind` TEXT NOT NULL, `employee` INTEGER NOT NULL, `employer` INTEGER NOT NULL, `eps` INTEGER NOT NULL, `isExpected` INTEGER NOT NULL, `notes` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_pf_entries_pfId` ON `fin_pf_entries` (`pfId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_manual_items` (`id` TEXT NOT NULL, `kind` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `value` INTEGER NOT NULL, `asOfDate` TEXT NOT NULL, `notes` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_networth_snapshots` (`yearMonth` TEXT NOT NULL, `assets` INTEGER NOT NULL, `liabilities` INTEGER NOT NULL, `takenAt` INTEGER NOT NULL, PRIMARY KEY(`yearMonth`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_reconciliations` (`id` TEXT NOT NULL, `targetType` TEXT NOT NULL, `targetId` TEXT NOT NULL, `date` TEXT NOT NULL, `reported` INTEGER NOT NULL, `calculated` INTEGER NOT NULL, `adjustmentTxnId` TEXT, `source` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_reconciliations_targetId` ON `fin_reconciliations` (`targetId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_audit` (`id` TEXT NOT NULL, `at` INTEGER NOT NULL, `entity` TEXT NOT NULL, `entityId` TEXT NOT NULL, `action` TEXT NOT NULL, `details` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_fin_audit_at` ON `fin_audit` (`at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `fin_saved_calculations` (`id` TEXT NOT NULL, `calculator` TEXT NOT NULL, `name` TEXT NOT NULL, `inputs` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '519447ddd302b39f7a95d2e034e48cf3')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `fin_accounts`");
        db.execSQL("DROP TABLE IF EXISTS `fin_transactions`");
        db.execSQL("DROP TABLE IF EXISTS `fin_categories`");
        db.execSQL("DROP TABLE IF EXISTS `fin_category_rules`");
        db.execSQL("DROP TABLE IF EXISTS `fin_sms`");
        db.execSQL("DROP TABLE IF EXISTS `fin_cards`");
        db.execSQL("DROP TABLE IF EXISTS `fin_card_statements`");
        db.execSQL("DROP TABLE IF EXISTS `fin_scheduled`");
        db.execSQL("DROP TABLE IF EXISTS `fin_scheduled_occurrences`");
        db.execSQL("DROP TABLE IF EXISTS `fin_rds`");
        db.execSQL("DROP TABLE IF EXISTS `fin_rd_installments`");
        db.execSQL("DROP TABLE IF EXISTS `fin_fds`");
        db.execSQL("DROP TABLE IF EXISTS `fin_fd_payouts`");
        db.execSQL("DROP TABLE IF EXISTS `fin_pf_accounts`");
        db.execSQL("DROP TABLE IF EXISTS `fin_pf_entries`");
        db.execSQL("DROP TABLE IF EXISTS `fin_manual_items`");
        db.execSQL("DROP TABLE IF EXISTS `fin_networth_snapshots`");
        db.execSQL("DROP TABLE IF EXISTS `fin_reconciliations`");
        db.execSQL("DROP TABLE IF EXISTS `fin_audit`");
        db.execSQL("DROP TABLE IF EXISTS `fin_saved_calculations`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsFinAccounts = new HashMap<String, TableInfo.Column>(11);
        _columnsFinAccounts.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("maskedNumber", new TableInfo.Column("maskedNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("openingBalance", new TableInfo.Column("openingBalance", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("openingDate", new TableInfo.Column("openingDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("lowBalanceThreshold", new TableInfo.Column("lowBalanceThreshold", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAccounts.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinAccounts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinAccounts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinAccounts = new TableInfo("fin_accounts", _columnsFinAccounts, _foreignKeysFinAccounts, _indicesFinAccounts);
        final TableInfo _existingFinAccounts = TableInfo.read(db, "fin_accounts");
        if (!_infoFinAccounts.equals(_existingFinAccounts)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_accounts(com.charan.officetracker.finance.model.AccountEntity).\n"
                  + " Expected:\n" + _infoFinAccounts + "\n"
                  + " Found:\n" + _existingFinAccounts);
        }
        final HashMap<String, TableInfo.Column> _columnsFinTransactions = new HashMap<String, TableInfo.Column>(23);
        _columnsFinTransactions.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("time", new TableInfo.Column("time", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("amount", new TableInfo.Column("amount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("direction", new TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("accountId", new TableInfo.Column("accountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("toAccountId", new TableInfo.Column("toAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("cardId", new TableInfo.Column("cardId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("rdId", new TableInfo.Column("rdId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("fdId", new TableInfo.Column("fdId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("pfId", new TableInfo.Column("pfId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("categoryId", new TableInfo.Column("categoryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("merchant", new TableInfo.Column("merchant", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("reference", new TableInfo.Column("reference", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("linkedTxnId", new TableInfo.Column("linkedTxnId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("scheduledPaymentId", new TableInfo.Column("scheduledPaymentId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("smsId", new TableInfo.Column("smsId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinTransactions.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinTransactions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinTransactions = new HashSet<TableInfo.Index>(4);
        _indicesFinTransactions.add(new TableInfo.Index("index_fin_transactions_date", false, Arrays.asList("date"), Arrays.asList("ASC")));
        _indicesFinTransactions.add(new TableInfo.Index("index_fin_transactions_accountId", false, Arrays.asList("accountId"), Arrays.asList("ASC")));
        _indicesFinTransactions.add(new TableInfo.Index("index_fin_transactions_cardId", false, Arrays.asList("cardId"), Arrays.asList("ASC")));
        _indicesFinTransactions.add(new TableInfo.Index("index_fin_transactions_smsId", false, Arrays.asList("smsId"), Arrays.asList("ASC")));
        final TableInfo _infoFinTransactions = new TableInfo("fin_transactions", _columnsFinTransactions, _foreignKeysFinTransactions, _indicesFinTransactions);
        final TableInfo _existingFinTransactions = TableInfo.read(db, "fin_transactions");
        if (!_infoFinTransactions.equals(_existingFinTransactions)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_transactions(com.charan.officetracker.finance.model.TransactionEntity).\n"
                  + " Expected:\n" + _infoFinTransactions + "\n"
                  + " Found:\n" + _existingFinTransactions);
        }
        final HashMap<String, TableInfo.Column> _columnsFinCategories = new HashMap<String, TableInfo.Column>(5);
        _columnsFinCategories.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategories.put("kind", new TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategories.put("isDefault", new TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategories.put("archived", new TableInfo.Column("archived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinCategories = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinCategories = new TableInfo("fin_categories", _columnsFinCategories, _foreignKeysFinCategories, _indicesFinCategories);
        final TableInfo _existingFinCategories = TableInfo.read(db, "fin_categories");
        if (!_infoFinCategories.equals(_existingFinCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_categories(com.charan.officetracker.finance.model.CategoryEntity).\n"
                  + " Expected:\n" + _infoFinCategories + "\n"
                  + " Found:\n" + _existingFinCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsFinCategoryRules = new HashMap<String, TableInfo.Column>(6);
        _columnsFinCategoryRules.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategoryRules.put("pattern", new TableInfo.Column("pattern", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategoryRules.put("categoryId", new TableInfo.Column("categoryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategoryRules.put("txnType", new TableInfo.Column("txnType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategoryRules.put("trusted", new TableInfo.Column("trusted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCategoryRules.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinCategoryRules = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinCategoryRules = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinCategoryRules = new TableInfo("fin_category_rules", _columnsFinCategoryRules, _foreignKeysFinCategoryRules, _indicesFinCategoryRules);
        final TableInfo _existingFinCategoryRules = TableInfo.read(db, "fin_category_rules");
        if (!_infoFinCategoryRules.equals(_existingFinCategoryRules)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_category_rules(com.charan.officetracker.finance.model.CategoryRuleEntity).\n"
                  + " Expected:\n" + _infoFinCategoryRules + "\n"
                  + " Found:\n" + _existingFinCategoryRules);
        }
        final HashMap<String, TableInfo.Column> _columnsFinSms = new HashMap<String, TableInfo.Column>(32);
        _columnsFinSms.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("hash", new TableInfo.Column("hash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("sender", new TableInfo.Column("sender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("body", new TableInfo.Column("body", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("receivedAt", new TableInfo.Column("receivedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("bankName", new TableInfo.Column("bankName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("accountSuffix", new TableInfo.Column("accountSuffix", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("cardSuffix", new TableInfo.Column("cardSuffix", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("product", new TableInfo.Column("product", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("amount", new TableInfo.Column("amount", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("direction", new TableInfo.Column("direction", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("txnDate", new TableInfo.Column("txnDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("txnTime", new TableInfo.Column("txnTime", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("merchant", new TableInfo.Column("merchant", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("paymentMethod", new TableInfo.Column("paymentMethod", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("upiRef", new TableInfo.Column("upiRef", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("reference", new TableInfo.Column("reference", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("narration", new TableInfo.Column("narration", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("availableBalance", new TableInfo.Column("availableBalance", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("counterparty", new TableInfo.Column("counterparty", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("isRefund", new TableInfo.Column("isRefund", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("isReversal", new TableInfo.Column("isReversal", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("suggestedType", new TableInfo.Column("suggestedType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("suggestedCategoryId", new TableInfo.Column("suggestedCategoryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("matchedAccountId", new TableInfo.Column("matchedAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("matchedToAccountId", new TableInfo.Column("matchedToAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("matchedCardId", new TableInfo.Column("matchedCardId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("matchedRdId", new TableInfo.Column("matchedRdId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("matchedFdId", new TableInfo.Column("matchedFdId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("transactionId", new TableInfo.Column("transactionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSms.put("processedAt", new TableInfo.Column("processedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinSms = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinSms = new HashSet<TableInfo.Index>(2);
        _indicesFinSms.add(new TableInfo.Index("index_fin_sms_hash", true, Arrays.asList("hash"), Arrays.asList("ASC")));
        _indicesFinSms.add(new TableInfo.Index("index_fin_sms_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        final TableInfo _infoFinSms = new TableInfo("fin_sms", _columnsFinSms, _foreignKeysFinSms, _indicesFinSms);
        final TableInfo _existingFinSms = TableInfo.read(db, "fin_sms");
        if (!_infoFinSms.equals(_existingFinSms)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_sms(com.charan.officetracker.finance.model.SmsEntity).\n"
                  + " Expected:\n" + _infoFinSms + "\n"
                  + " Found:\n" + _existingFinSms);
        }
        final HashMap<String, TableInfo.Column> _columnsFinCards = new HashMap<String, TableInfo.Column>(15);
        _columnsFinCards.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("maskedNumber", new TableInfo.Column("maskedNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("creditLimit", new TableInfo.Column("creditLimit", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("openingOutstanding", new TableInfo.Column("openingOutstanding", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("openingDate", new TableInfo.Column("openingDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("billingDay", new TableInfo.Column("billingDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("statementDay", new TableInfo.Column("statementDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("dueDay", new TableInfo.Column("dueDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("annualFee", new TableInfo.Column("annualFee", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("rewardPoints", new TableInfo.Column("rewardPoints", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCards.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinCards = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinCards = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinCards = new TableInfo("fin_cards", _columnsFinCards, _foreignKeysFinCards, _indicesFinCards);
        final TableInfo _existingFinCards = TableInfo.read(db, "fin_cards");
        if (!_infoFinCards.equals(_existingFinCards)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_cards(com.charan.officetracker.finance.model.CreditCardEntity).\n"
                  + " Expected:\n" + _infoFinCards + "\n"
                  + " Found:\n" + _existingFinCards);
        }
        final HashMap<String, TableInfo.Column> _columnsFinCardStatements = new HashMap<String, TableInfo.Column>(8);
        _columnsFinCardStatements.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("cardId", new TableInfo.Column("cardId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("statementDate", new TableInfo.Column("statementDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("dueDate", new TableInfo.Column("dueDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("totalDue", new TableInfo.Column("totalDue", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("minimumDue", new TableInfo.Column("minimumDue", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinCardStatements.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinCardStatements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinCardStatements = new HashSet<TableInfo.Index>(1);
        _indicesFinCardStatements.add(new TableInfo.Index("index_fin_card_statements_cardId", false, Arrays.asList("cardId"), Arrays.asList("ASC")));
        final TableInfo _infoFinCardStatements = new TableInfo("fin_card_statements", _columnsFinCardStatements, _foreignKeysFinCardStatements, _indicesFinCardStatements);
        final TableInfo _existingFinCardStatements = TableInfo.read(db, "fin_card_statements");
        if (!_infoFinCardStatements.equals(_existingFinCardStatements)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_card_statements(com.charan.officetracker.finance.model.CardStatementEntity).\n"
                  + " Expected:\n" + _infoFinCardStatements + "\n"
                  + " Found:\n" + _existingFinCardStatements);
        }
        final HashMap<String, TableInfo.Column> _columnsFinScheduled = new HashMap<String, TableInfo.Column>(16);
        _columnsFinScheduled.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("amount", new TableInfo.Column("amount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("kind", new TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("accountId", new TableInfo.Column("accountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("cardId", new TableInfo.Column("cardId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("toAccountId", new TableInfo.Column("toAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("categoryId", new TableInfo.Column("categoryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("frequency", new TableInfo.Column("frequency", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("startDate", new TableInfo.Column("startDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("nextDueDate", new TableInfo.Column("nextDueDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("endDate", new TableInfo.Column("endDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("reminderDaysBefore", new TableInfo.Column("reminderDaysBefore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduled.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinScheduled = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinScheduled = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinScheduled = new TableInfo("fin_scheduled", _columnsFinScheduled, _foreignKeysFinScheduled, _indicesFinScheduled);
        final TableInfo _existingFinScheduled = TableInfo.read(db, "fin_scheduled");
        if (!_infoFinScheduled.equals(_existingFinScheduled)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_scheduled(com.charan.officetracker.finance.model.ScheduledPaymentEntity).\n"
                  + " Expected:\n" + _infoFinScheduled + "\n"
                  + " Found:\n" + _existingFinScheduled);
        }
        final HashMap<String, TableInfo.Column> _columnsFinScheduledOccurrences = new HashMap<String, TableInfo.Column>(7);
        _columnsFinScheduledOccurrences.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("paymentId", new TableInfo.Column("paymentId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("dueDate", new TableInfo.Column("dueDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("actualDate", new TableInfo.Column("actualDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("transactionId", new TableInfo.Column("transactionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinScheduledOccurrences.put("actedAt", new TableInfo.Column("actedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinScheduledOccurrences = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinScheduledOccurrences = new HashSet<TableInfo.Index>(1);
        _indicesFinScheduledOccurrences.add(new TableInfo.Index("index_fin_scheduled_occurrences_paymentId", false, Arrays.asList("paymentId"), Arrays.asList("ASC")));
        final TableInfo _infoFinScheduledOccurrences = new TableInfo("fin_scheduled_occurrences", _columnsFinScheduledOccurrences, _foreignKeysFinScheduledOccurrences, _indicesFinScheduledOccurrences);
        final TableInfo _existingFinScheduledOccurrences = TableInfo.read(db, "fin_scheduled_occurrences");
        if (!_infoFinScheduledOccurrences.equals(_existingFinScheduledOccurrences)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_scheduled_occurrences(com.charan.officetracker.finance.model.ScheduledOccurrenceEntity).\n"
                  + " Expected:\n" + _infoFinScheduledOccurrences + "\n"
                  + " Found:\n" + _existingFinScheduledOccurrences);
        }
        final HashMap<String, TableInfo.Column> _columnsFinRds = new HashMap<String, TableInfo.Column>(17);
        _columnsFinRds.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("monthlyInstallment", new TableInfo.Column("monthlyInstallment", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("interestRate", new TableInfo.Column("interestRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("tenureMonths", new TableInfo.Column("tenureMonths", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("startDate", new TableInfo.Column("startDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("maturityDate", new TableInfo.Column("maturityDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("compounding", new TableInfo.Column("compounding", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("linkedAccountId", new TableInfo.Column("linkedAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("accountNumber", new TableInfo.Column("accountNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("closedDate", new TableInfo.Column("closedDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("actualMaturityAmount", new TableInfo.Column("actualMaturityAmount", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("penaltyRate", new TableInfo.Column("penaltyRate", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRds.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinRds = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinRds = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinRds = new TableInfo("fin_rds", _columnsFinRds, _foreignKeysFinRds, _indicesFinRds);
        final TableInfo _existingFinRds = TableInfo.read(db, "fin_rds");
        if (!_infoFinRds.equals(_existingFinRds)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_rds(com.charan.officetracker.finance.model.RecurringDepositEntity).\n"
                  + " Expected:\n" + _infoFinRds + "\n"
                  + " Found:\n" + _existingFinRds);
        }
        final HashMap<String, TableInfo.Column> _columnsFinRdInstallments = new HashMap<String, TableInfo.Column>(8);
        _columnsFinRdInstallments.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("rdId", new TableInfo.Column("rdId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("installmentNo", new TableInfo.Column("installmentNo", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("dueDate", new TableInfo.Column("dueDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("amount", new TableInfo.Column("amount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("paidDate", new TableInfo.Column("paidDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinRdInstallments.put("transactionId", new TableInfo.Column("transactionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinRdInstallments = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinRdInstallments = new HashSet<TableInfo.Index>(1);
        _indicesFinRdInstallments.add(new TableInfo.Index("index_fin_rd_installments_rdId", false, Arrays.asList("rdId"), Arrays.asList("ASC")));
        final TableInfo _infoFinRdInstallments = new TableInfo("fin_rd_installments", _columnsFinRdInstallments, _foreignKeysFinRdInstallments, _indicesFinRdInstallments);
        final TableInfo _existingFinRdInstallments = TableInfo.read(db, "fin_rd_installments");
        if (!_infoFinRdInstallments.equals(_existingFinRdInstallments)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_rd_installments(com.charan.officetracker.finance.model.RdInstallmentEntity).\n"
                  + " Expected:\n" + _infoFinRdInstallments + "\n"
                  + " Found:\n" + _existingFinRdInstallments);
        }
        final HashMap<String, TableInfo.Column> _columnsFinFds = new HashMap<String, TableInfo.Column>(19);
        _columnsFinFds.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("principal", new TableInfo.Column("principal", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("interestRate", new TableInfo.Column("interestRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("startDate", new TableInfo.Column("startDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("maturityDate", new TableInfo.Column("maturityDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("compounding", new TableInfo.Column("compounding", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("payoutType", new TableInfo.Column("payoutType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("linkedAccountId", new TableInfo.Column("linkedAccountId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("accountNumber", new TableInfo.Column("accountNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("maturityInstruction", new TableInfo.Column("maturityInstruction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("previousFdId", new TableInfo.Column("previousFdId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("closedDate", new TableInfo.Column("closedDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("actualMaturityAmount", new TableInfo.Column("actualMaturityAmount", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("penaltyRate", new TableInfo.Column("penaltyRate", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFds.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinFds = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinFds = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinFds = new TableInfo("fin_fds", _columnsFinFds, _foreignKeysFinFds, _indicesFinFds);
        final TableInfo _existingFinFds = TableInfo.read(db, "fin_fds");
        if (!_infoFinFds.equals(_existingFinFds)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_fds(com.charan.officetracker.finance.model.FixedDepositEntity).\n"
                  + " Expected:\n" + _infoFinFds + "\n"
                  + " Found:\n" + _existingFinFds);
        }
        final HashMap<String, TableInfo.Column> _columnsFinFdPayouts = new HashMap<String, TableInfo.Column>(7);
        _columnsFinFdPayouts.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("fdId", new TableInfo.Column("fdId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("amount", new TableInfo.Column("amount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("kind", new TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("transactionId", new TableInfo.Column("transactionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinFdPayouts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinFdPayouts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinFdPayouts = new HashSet<TableInfo.Index>(1);
        _indicesFinFdPayouts.add(new TableInfo.Index("index_fin_fd_payouts_fdId", false, Arrays.asList("fdId"), Arrays.asList("ASC")));
        final TableInfo _infoFinFdPayouts = new TableInfo("fin_fd_payouts", _columnsFinFdPayouts, _foreignKeysFinFdPayouts, _indicesFinFdPayouts);
        final TableInfo _existingFinFdPayouts = TableInfo.read(db, "fin_fd_payouts");
        if (!_infoFinFdPayouts.equals(_existingFinFdPayouts)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_fd_payouts(com.charan.officetracker.finance.model.FdPayoutEntity).\n"
                  + " Expected:\n" + _infoFinFdPayouts + "\n"
                  + " Found:\n" + _existingFinFdPayouts);
        }
        final HashMap<String, TableInfo.Column> _columnsFinPfAccounts = new HashMap<String, TableInfo.Column>(18);
        _columnsFinPfAccounts.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("uan", new TableInfo.Column("uan", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("memberId", new TableInfo.Column("memberId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("employer", new TableInfo.Column("employer", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("joiningDate", new TableInfo.Column("joiningDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("exitDate", new TableInfo.Column("exitDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("openingEmployee", new TableInfo.Column("openingEmployee", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("openingEmployer", new TableInfo.Column("openingEmployer", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("openingEps", new TableInfo.Column("openingEps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("basicDa", new TableInfo.Column("basicDa", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("employeeRate", new TableInfo.Column("employeeRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("employerRate", new TableInfo.Column("employerRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("epsWageCeiling", new TableInfo.Column("epsWageCeiling", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("annualInterestRate", new TableInfo.Column("annualInterestRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("previousPfId", new TableInfo.Column("previousPfId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfAccounts.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinPfAccounts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinPfAccounts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinPfAccounts = new TableInfo("fin_pf_accounts", _columnsFinPfAccounts, _foreignKeysFinPfAccounts, _indicesFinPfAccounts);
        final TableInfo _existingFinPfAccounts = TableInfo.read(db, "fin_pf_accounts");
        if (!_infoFinPfAccounts.equals(_existingFinPfAccounts)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_pf_accounts(com.charan.officetracker.finance.model.PfAccountEntity).\n"
                  + " Expected:\n" + _infoFinPfAccounts + "\n"
                  + " Found:\n" + _existingFinPfAccounts);
        }
        final HashMap<String, TableInfo.Column> _columnsFinPfEntries = new HashMap<String, TableInfo.Column>(10);
        _columnsFinPfEntries.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("pfId", new TableInfo.Column("pfId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("month", new TableInfo.Column("month", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("kind", new TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("employee", new TableInfo.Column("employee", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("employer", new TableInfo.Column("employer", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("eps", new TableInfo.Column("eps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("isExpected", new TableInfo.Column("isExpected", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinPfEntries.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinPfEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinPfEntries = new HashSet<TableInfo.Index>(1);
        _indicesFinPfEntries.add(new TableInfo.Index("index_fin_pf_entries_pfId", false, Arrays.asList("pfId"), Arrays.asList("ASC")));
        final TableInfo _infoFinPfEntries = new TableInfo("fin_pf_entries", _columnsFinPfEntries, _foreignKeysFinPfEntries, _indicesFinPfEntries);
        final TableInfo _existingFinPfEntries = TableInfo.read(db, "fin_pf_entries");
        if (!_infoFinPfEntries.equals(_existingFinPfEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_pf_entries(com.charan.officetracker.finance.model.PfEntryEntity).\n"
                  + " Expected:\n" + _infoFinPfEntries + "\n"
                  + " Found:\n" + _existingFinPfEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsFinManualItems = new HashMap<String, TableInfo.Column>(9);
        _columnsFinManualItems.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("kind", new TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("value", new TableInfo.Column("value", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("asOfDate", new TableInfo.Column("asOfDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinManualItems.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinManualItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinManualItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinManualItems = new TableInfo("fin_manual_items", _columnsFinManualItems, _foreignKeysFinManualItems, _indicesFinManualItems);
        final TableInfo _existingFinManualItems = TableInfo.read(db, "fin_manual_items");
        if (!_infoFinManualItems.equals(_existingFinManualItems)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_manual_items(com.charan.officetracker.finance.model.ManualItemEntity).\n"
                  + " Expected:\n" + _infoFinManualItems + "\n"
                  + " Found:\n" + _existingFinManualItems);
        }
        final HashMap<String, TableInfo.Column> _columnsFinNetworthSnapshots = new HashMap<String, TableInfo.Column>(4);
        _columnsFinNetworthSnapshots.put("yearMonth", new TableInfo.Column("yearMonth", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinNetworthSnapshots.put("assets", new TableInfo.Column("assets", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinNetworthSnapshots.put("liabilities", new TableInfo.Column("liabilities", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinNetworthSnapshots.put("takenAt", new TableInfo.Column("takenAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinNetworthSnapshots = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinNetworthSnapshots = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinNetworthSnapshots = new TableInfo("fin_networth_snapshots", _columnsFinNetworthSnapshots, _foreignKeysFinNetworthSnapshots, _indicesFinNetworthSnapshots);
        final TableInfo _existingFinNetworthSnapshots = TableInfo.read(db, "fin_networth_snapshots");
        if (!_infoFinNetworthSnapshots.equals(_existingFinNetworthSnapshots)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_networth_snapshots(com.charan.officetracker.finance.model.NetWorthSnapshotEntity).\n"
                  + " Expected:\n" + _infoFinNetworthSnapshots + "\n"
                  + " Found:\n" + _existingFinNetworthSnapshots);
        }
        final HashMap<String, TableInfo.Column> _columnsFinReconciliations = new HashMap<String, TableInfo.Column>(9);
        _columnsFinReconciliations.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("targetType", new TableInfo.Column("targetType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("targetId", new TableInfo.Column("targetId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("reported", new TableInfo.Column("reported", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("calculated", new TableInfo.Column("calculated", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("adjustmentTxnId", new TableInfo.Column("adjustmentTxnId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinReconciliations.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinReconciliations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinReconciliations = new HashSet<TableInfo.Index>(1);
        _indicesFinReconciliations.add(new TableInfo.Index("index_fin_reconciliations_targetId", false, Arrays.asList("targetId"), Arrays.asList("ASC")));
        final TableInfo _infoFinReconciliations = new TableInfo("fin_reconciliations", _columnsFinReconciliations, _foreignKeysFinReconciliations, _indicesFinReconciliations);
        final TableInfo _existingFinReconciliations = TableInfo.read(db, "fin_reconciliations");
        if (!_infoFinReconciliations.equals(_existingFinReconciliations)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_reconciliations(com.charan.officetracker.finance.model.ReconciliationEntity).\n"
                  + " Expected:\n" + _infoFinReconciliations + "\n"
                  + " Found:\n" + _existingFinReconciliations);
        }
        final HashMap<String, TableInfo.Column> _columnsFinAudit = new HashMap<String, TableInfo.Column>(6);
        _columnsFinAudit.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAudit.put("at", new TableInfo.Column("at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAudit.put("entity", new TableInfo.Column("entity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAudit.put("entityId", new TableInfo.Column("entityId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAudit.put("action", new TableInfo.Column("action", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinAudit.put("details", new TableInfo.Column("details", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinAudit = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinAudit = new HashSet<TableInfo.Index>(1);
        _indicesFinAudit.add(new TableInfo.Index("index_fin_audit_at", false, Arrays.asList("at"), Arrays.asList("ASC")));
        final TableInfo _infoFinAudit = new TableInfo("fin_audit", _columnsFinAudit, _foreignKeysFinAudit, _indicesFinAudit);
        final TableInfo _existingFinAudit = TableInfo.read(db, "fin_audit");
        if (!_infoFinAudit.equals(_existingFinAudit)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_audit(com.charan.officetracker.finance.model.AuditEntity).\n"
                  + " Expected:\n" + _infoFinAudit + "\n"
                  + " Found:\n" + _existingFinAudit);
        }
        final HashMap<String, TableInfo.Column> _columnsFinSavedCalculations = new HashMap<String, TableInfo.Column>(5);
        _columnsFinSavedCalculations.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSavedCalculations.put("calculator", new TableInfo.Column("calculator", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSavedCalculations.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSavedCalculations.put("inputs", new TableInfo.Column("inputs", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFinSavedCalculations.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFinSavedCalculations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFinSavedCalculations = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFinSavedCalculations = new TableInfo("fin_saved_calculations", _columnsFinSavedCalculations, _foreignKeysFinSavedCalculations, _indicesFinSavedCalculations);
        final TableInfo _existingFinSavedCalculations = TableInfo.read(db, "fin_saved_calculations");
        if (!_infoFinSavedCalculations.equals(_existingFinSavedCalculations)) {
          return new RoomOpenHelper.ValidationResult(false, "fin_saved_calculations(com.charan.officetracker.finance.model.SavedCalculationEntity).\n"
                  + " Expected:\n" + _infoFinSavedCalculations + "\n"
                  + " Found:\n" + _existingFinSavedCalculations);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "519447ddd302b39f7a95d2e034e48cf3", "25737bf4a63adbb3d9512b59f12e2a92");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "fin_accounts","fin_transactions","fin_categories","fin_category_rules","fin_sms","fin_cards","fin_card_statements","fin_scheduled","fin_scheduled_occurrences","fin_rds","fin_rd_installments","fin_fds","fin_fd_payouts","fin_pf_accounts","fin_pf_entries","fin_manual_items","fin_networth_snapshots","fin_reconciliations","fin_audit","fin_saved_calculations");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `fin_accounts`");
      _db.execSQL("DELETE FROM `fin_transactions`");
      _db.execSQL("DELETE FROM `fin_categories`");
      _db.execSQL("DELETE FROM `fin_category_rules`");
      _db.execSQL("DELETE FROM `fin_sms`");
      _db.execSQL("DELETE FROM `fin_cards`");
      _db.execSQL("DELETE FROM `fin_card_statements`");
      _db.execSQL("DELETE FROM `fin_scheduled`");
      _db.execSQL("DELETE FROM `fin_scheduled_occurrences`");
      _db.execSQL("DELETE FROM `fin_rds`");
      _db.execSQL("DELETE FROM `fin_rd_installments`");
      _db.execSQL("DELETE FROM `fin_fds`");
      _db.execSQL("DELETE FROM `fin_fd_payouts`");
      _db.execSQL("DELETE FROM `fin_pf_accounts`");
      _db.execSQL("DELETE FROM `fin_pf_entries`");
      _db.execSQL("DELETE FROM `fin_manual_items`");
      _db.execSQL("DELETE FROM `fin_networth_snapshots`");
      _db.execSQL("DELETE FROM `fin_reconciliations`");
      _db.execSQL("DELETE FROM `fin_audit`");
      _db.execSQL("DELETE FROM `fin_saved_calculations`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(FinanceDao.class, FinanceDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public FinanceDao dao() {
    if (_financeDao != null) {
      return _financeDao;
    } else {
      synchronized(this) {
        if(_financeDao == null) {
          _financeDao = new FinanceDao_Impl(this);
        }
        return _financeDao;
      }
    }
  }
}
