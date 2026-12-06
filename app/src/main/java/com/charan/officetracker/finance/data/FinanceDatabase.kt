package com.charan.officetracker.finance.data

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.charan.officetracker.finance.model.*
import com.charan.officetracker.finance.security.SecretStore
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File

/**
 * Personal finance data lives in its own SQLCipher-encrypted database (AES-256), separate from the office
 * tracker database, so the existing office data and its migrations are never touched.
 *
 * Schema changes: bump [VERSION], add a Migration to [MIGRATIONS] and commit the exported schema in app/schemas.
 * Never use fallbackToDestructiveMigration here — financial history must survive every update.
 */
@Database(
    entities = [
        AccountEntity::class, TransactionEntity::class, CategoryEntity::class, CategoryRuleEntity::class,
        SmsEntity::class, CreditCardEntity::class, CardStatementEntity::class, ScheduledPaymentEntity::class,
        ScheduledOccurrenceEntity::class, RecurringDepositEntity::class, RdInstallmentEntity::class,
        FixedDepositEntity::class, FdPayoutEntity::class, PfAccountEntity::class, PfEntryEntity::class,
        ManualItemEntity::class, NetWorthSnapshotEntity::class, ReconciliationEntity::class, AuditEntity::class,
        SavedCalculationEntity::class,
    ],
    version = FinanceDatabase.VERSION,
    exportSchema = true,
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        const val VERSION = 1
        const val NAME = "finance.db"
        private const val TAG = "FinanceDatabase"
        private const val STATE_PREFS = "finance_db_state"
        private const val KEY_LOST = "key_lost_at"

        /** Add future migrations here (e.g. MIGRATION_1_2). */
        private val MIGRATIONS = arrayOf<androidx.room.migration.Migration>()

        @Volatile private var INSTANCE: FinanceDatabase? = null

        fun get(context: Context): FinanceDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: build(context.applicationContext).also { INSTANCE = it }
        }

        /** Set when the database key couldn't be recovered and the old file was moved aside (restore from a backup). */
        fun keyLostAt(context: Context): Long =
            context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE).getLong(KEY_LOST, 0L)

        fun clearKeyLost(context: Context) {
            context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE).edit().remove(KEY_LOST).apply()
        }

        /** Closes the instance so files can be copied (pre-upgrade snapshot). */
        fun closeInstance() = synchronized(this) { INSTANCE?.close(); INSTANCE = null }

        private fun build(context: Context): FinanceDatabase {
            System.loadLibrary("sqlcipher")
            val secrets = SecretStore(context)
            val dbFile = context.getDatabasePath(NAME)
            val key = runCatching { secrets.get(SecretStore.DB_KEY) }.getOrNull()
            val passphrase = when {
                key != null -> key
                dbFile.exists() -> {
                    // The key is gone (Keystore reset / app data partially cleared). Never delete the data:
                    // move it aside, start fresh and ask the user to restore from their JSON backup.
                    val aside = File(dbFile.parentFile, "$NAME.unreadable-${System.currentTimeMillis()}")
                    listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
                        File(dbFile.path + suffix).takeIf { it.exists() }?.renameTo(File(aside.path + suffix))
                    }
                    Log.w(TAG, "Finance database key unavailable; moved old database to ${aside.name}")
                    context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE).edit()
                        .putLong(KEY_LOST, System.currentTimeMillis()).apply()
                    secrets.getOrCreate(SecretStore.DB_KEY)
                }
                else -> secrets.getOrCreate(SecretStore.DB_KEY)
            }
            // The key is 32 random bytes (not a human password), so use SQLCipher's raw-key form x'…' and skip
            // PBKDF2 stretching, which otherwise costs ~0.6 s on every connection open.
            val rawKey = "x'" + passphrase.joinToString("") { "%02X".format(it) } + "'"
            return Room.databaseBuilder(context, FinanceDatabase::class.java, NAME)
                .openHelperFactory(SupportOpenHelperFactory(rawKey.toByteArray(Charsets.US_ASCII)))
                .addMigrations(*MIGRATIONS)
                .build()
        }
    }
}
