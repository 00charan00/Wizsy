package com.charan.wizsy.finance.backup

import com.charan.wizsy.data.DayEntity
import com.charan.wizsy.data.FriendDayEntity
import com.charan.wizsy.data.FriendEntity
import com.charan.wizsy.data.LeaveAllowanceEntity
import com.charan.wizsy.data.MonthTargetEntity
import com.charan.wizsy.finance.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class OfficeModule(
    val days: List<DayEntity> = emptyList(),
    val monthTargets: List<MonthTargetEntity> = emptyList(),
    val leaveAllowances: List<LeaveAllowanceEntity> = emptyList(),
    val friends: List<FriendEntity> = emptyList(),
    val friendDays: List<FriendDayEntity> = emptyList(),
)

/** Every finance table. New tables must be added here (with an empty default so older backups still decode). */
@Serializable
data class FinanceModule(
    val accounts: List<AccountEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val categoryRules: List<CategoryRuleEntity> = emptyList(),
    val smsTransactions: List<SmsEntity> = emptyList(),
    val creditCards: List<CreditCardEntity> = emptyList(),
    val cardStatements: List<CardStatementEntity> = emptyList(),
    val scheduledPayments: List<ScheduledPaymentEntity> = emptyList(),
    val scheduledOccurrences: List<ScheduledOccurrenceEntity> = emptyList(),
    val recurringDeposits: List<RecurringDepositEntity> = emptyList(),
    val rdInstallments: List<RdInstallmentEntity> = emptyList(),
    val fixedDeposits: List<FixedDepositEntity> = emptyList(),
    val fdPayouts: List<FdPayoutEntity> = emptyList(),
    val providentFund: List<PfAccountEntity> = emptyList(),
    val pfEntries: List<PfEntryEntity> = emptyList(),
    val manualAssetsLiabilities: List<ManualItemEntity> = emptyList(),
    val netWorthHistory: List<NetWorthSnapshotEntity> = emptyList(),
    val reconciliations: List<ReconciliationEntity> = emptyList(),
    val auditHistory: List<AuditEntity> = emptyList(),
    val savedCalculations: List<SavedCalculationEntity> = emptyList(),
)

data class BackupData(
    val office: OfficeModule,
    val finance: FinanceModule,
    val appSettings: JsonObject,
    val financeSettings: JsonObject,
) {
    fun counts(): Map<String, Int> = linkedMapOf(
        "officeTracking.days" to office.days.size,
        "officeTracking.monthTargets" to office.monthTargets.size,
        "officeTracking.leaveAllowances" to office.leaveAllowances.size,
        "officeTracking.friends" to office.friends.size,
        "officeTracking.friendDays" to office.friendDays.size,
        "personalFinance.accounts" to finance.accounts.size,
        "personalFinance.transactions" to finance.transactions.size,
        "personalFinance.categories" to finance.categories.size,
        "personalFinance.categoryRules" to finance.categoryRules.size,
        "personalFinance.smsTransactions" to finance.smsTransactions.size,
        "personalFinance.creditCards" to finance.creditCards.size,
        "personalFinance.cardStatements" to finance.cardStatements.size,
        "personalFinance.scheduledPayments" to finance.scheduledPayments.size,
        "personalFinance.scheduledOccurrences" to finance.scheduledOccurrences.size,
        "personalFinance.recurringDeposits" to finance.recurringDeposits.size,
        "personalFinance.rdInstallments" to finance.rdInstallments.size,
        "personalFinance.fixedDeposits" to finance.fixedDeposits.size,
        "personalFinance.fdPayouts" to finance.fdPayouts.size,
        "personalFinance.providentFund" to finance.providentFund.size,
        "personalFinance.pfEntries" to finance.pfEntries.size,
        "personalFinance.manualAssetsLiabilities" to finance.manualAssetsLiabilities.size,
        "personalFinance.netWorthHistory" to finance.netWorthHistory.size,
        "personalFinance.reconciliations" to finance.reconciliations.size,
        "personalFinance.auditHistory" to finance.auditHistory.size,
        "personalFinance.savedCalculations" to finance.savedCalculations.size,
        "settings.app" to appSettings.size,
        "settings.finance" to financeSettings.size,
    )
}

/** What the restore screen shows before anything is changed. */
data class BackupInfo(
    val formatVersion: Int,
    val appVersion: String,
    val createdAt: String,
    val officeSchema: Int,
    val financeSchema: Int,
    val encrypted: Boolean,
    val legacy: Boolean,
    val modules: List<String>,
    val recordCounts: Map<String, Int>,
    val totalRecords: Int,
    /** Null = not compatible with this app version, with the reason. */
    val incompatibleReason: String?,
)

class BackupException(message: String) : Exception(message)

/**
 * Versioned, self-describing JSON backup format (formatVersion 3).
 *
 * {
 *   "backupMetadata": { formatVersion, appId, appVersion, schemaVersion:{officeTracking, personalFinance}, createdAt, currency,
 *                       encrypted, modules[], recordCounts{}, totalRecords },
 *   "modules": { officeTracking{}, personalFinance{}, settings{app{}, finance{}} }      ← plain backups
 *   "encryptedModules": { algorithm, kdf, iterations, salt, iv, ciphertext }           ← encrypted backups
 *   "integrity": { algorithm: "SHA-256", recordCount, checksum }                      ← checksum of the compact "modules" JSON
 * }
 *
 * Encryption: AES-256-GCM, key derived from the user's passphrase with PBKDF2-HMAC-SHA256. The passphrase is the
 * recovery key: a backup can be opened on any phone with it, so access never depends on a key kept only in this app.
 */
object BackupCodec {
    const val FORMAT_VERSION = 3
    const val APP_ID = "Wizsy"
    /** Written by the app before it was renamed to Wizsy. Still accepted, and used as the AAD when decrypting those files. */
    const val LEGACY_APP_ID = "OfficeDayTracker"
    val KNOWN_APP_IDS = setOf(APP_ID, LEGACY_APP_ID)
    private const val ITERATIONS = 210_000

    val json = Json {
        ignoreUnknownKeys = true      // newer optional fields are skipped by older parsers
        coerceInputValues = true      // unknown/null values fall back to defaults
        explicitNulls = false
        encodeDefaults = true
    }

    fun encode(
        data: BackupData,
        appVersion: String,
        officeSchema: Int,
        financeSchema: Int,
        createdAt: String,
        passphrase: CharArray?,
        /** Tests only: lets a test produce a file the way the app wrote it before the rename. */
        appId: String = APP_ID,
    ): String {
        val modules = buildJsonObject {
            put("officeTracking", json.encodeToJsonElement(OfficeModule.serializer(), data.office))
            put("personalFinance", json.encodeToJsonElement(FinanceModule.serializer(), data.finance))
            put("settings", buildJsonObject {
                put("app", data.appSettings)
                put("finance", data.financeSettings)
            })
        }
        val modulesText = json.encodeToString(JsonObject.serializer(), modules)
        val counts = data.counts()
        val total = counts.values.sum()
        val root = buildJsonObject {
            put("backupMetadata", buildJsonObject {
                put("formatVersion", FORMAT_VERSION)
                put("appId", appId)
                put("appVersion", appVersion)
                put("schemaVersion", buildJsonObject {
                    put("officeTracking", officeSchema)
                    put("personalFinance", financeSchema)
                })
                put("createdAt", createdAt)
                put("currency", "INR")
                put("encrypted", passphrase != null)
                put("modules", buildJsonArray { add("officeTracking"); add("personalFinance"); add("settings") })
                put("recordCounts", buildJsonObject { counts.forEach { (k, v) -> put(k, v) } })
                put("totalRecords", total)
            })
            if (passphrase == null) put("modules", modules) else put("encryptedModules", encrypt(modulesText.toByteArray(Charsets.UTF_8), passphrase, appId))
            put("integrity", buildJsonObject {
                put("algorithm", "SHA-256")
                put("recordCount", total)
                put("checksum", sha256(modulesText))
            })
        }
        return json.encodeToString(JsonObject.serializer(), root)
    }

    /** Reads metadata only (no passphrase needed), and decides compatibility. */
    fun inspect(text: String, currentOfficeSchema: Int, currentFinanceSchema: Int): BackupInfo {
        val root = parseRoot(text)
        val meta = root["backupMetadata"]?.jsonObject
        if (meta == null) {
            // Formats 1–2: office-only backups written by earlier versions of this app.
            if (root["app"]?.jsonPrimitive?.contentOrNull in KNOWN_APP_IDS) {
                val version = root["version"]?.jsonPrimitive?.intOrNull ?: 1
                val days = root["days"]?.jsonArray?.size ?: 0
                val targets = root["targets"]?.jsonArray?.size ?: 0
                val allowances = root["leaveAllowances"]?.jsonArray?.size ?: 0
                return BackupInfo(
                    formatVersion = version, appVersion = "1.x", createdAt = root["exportedAt"]?.jsonPrimitive?.contentOrNull ?: "",
                    officeSchema = 0, financeSchema = 0, encrypted = false, legacy = true, modules = listOf("officeTracking"),
                    recordCounts = mapOf("officeTracking.days" to days, "officeTracking.monthTargets" to targets, "officeTracking.leaveAllowances" to allowances),
                    totalRecords = days + targets + allowances, incompatibleReason = null,
                )
            }
            throw BackupException("This file is not a Wizsy backup.")
        }
        if (meta["appId"]?.jsonPrimitive?.contentOrNull !in KNOWN_APP_IDS) throw BackupException("This file is not a Wizsy backup.")
        val format = meta["formatVersion"]?.jsonPrimitive?.intOrNull ?: throw BackupException("Backup format version is missing.")
        val schema = meta["schemaVersion"]?.jsonObject
        val office = schema?.get("officeTracking")?.jsonPrimitive?.intOrNull ?: 0
        val finance = schema?.get("personalFinance")?.jsonPrimitive?.intOrNull ?: 0
        val counts = meta["recordCounts"]?.jsonObject?.mapValues { it.value.jsonPrimitive.intOrNull ?: 0 } ?: emptyMap()
        val reason = when {
            format > FORMAT_VERSION -> "Made by a newer app version (backup format $format, this app supports $FORMAT_VERSION). Update the app first."
            office > currentOfficeSchema -> "Office data is from a newer app version (schema $office > $currentOfficeSchema). Update the app first."
            finance > currentFinanceSchema -> "Finance data is from a newer app version (schema $finance > $currentFinanceSchema). Update the app first."
            else -> null
        }
        return BackupInfo(
            formatVersion = format, appVersion = meta["appVersion"]?.jsonPrimitive?.contentOrNull ?: "?",
            createdAt = meta["createdAt"]?.jsonPrimitive?.contentOrNull ?: "", officeSchema = office, financeSchema = finance,
            encrypted = meta["encrypted"]?.jsonPrimitive?.booleanOrNull == true, legacy = false,
            modules = meta["modules"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList(),
            recordCounts = counts, totalRecords = meta["totalRecords"]?.jsonPrimitive?.intOrNull ?: counts.values.sum(),
            incompatibleReason = reason,
        )
    }

    /** Decrypts (if needed), verifies checksum + record counts + required fields, and decodes every module. */
    fun open(text: String, passphrase: CharArray?): BackupData {
        val root = parseRoot(text)
        val meta = root["backupMetadata"]?.jsonObject ?: throw BackupException("Not a version 3 backup.")
        val appId = meta["appId"]?.jsonPrimitive?.contentOrNull?.takeIf { it in KNOWN_APP_IDS } ?: LEGACY_APP_ID
        val modulesText: String = when {
            root["modules"] != null -> json.encodeToString(JsonObject.serializer(), root["modules"]!!.jsonObject)
            root["encryptedModules"] != null -> {
                if (passphrase == null || passphrase.isEmpty()) throw BackupException("This backup is encrypted. Enter its passphrase.")
                String(decrypt(root["encryptedModules"]!!.jsonObject, passphrase, appId), Charsets.UTF_8)
            }
            else -> throw BackupException("Backup has no data section.")
        }
        val integrity = root["integrity"]?.jsonObject ?: throw BackupException("Backup has no integrity section.")
        val expected = integrity["checksum"]?.jsonPrimitive?.contentOrNull ?: throw BackupException("Backup checksum is missing.")
        if (!sha256(modulesText).equals(expected, ignoreCase = true)) throw BackupException("Checksum mismatch — the file is damaged or was edited.")

        val modules = json.parseToJsonElement(modulesText).jsonObject
        val data = try {
            BackupData(
                office = modules["officeTracking"]?.let { json.decodeFromJsonElement(OfficeModule.serializer(), it) } ?: OfficeModule(),
                finance = modules["personalFinance"]?.let { json.decodeFromJsonElement(FinanceModule.serializer(), it) } ?: FinanceModule(),
                appSettings = modules["settings"]?.jsonObject?.get("app")?.jsonObject ?: JsonObject(emptyMap()),
                financeSettings = modules["settings"]?.jsonObject?.get("finance")?.jsonObject ?: JsonObject(emptyMap()),
            )
        } catch (e: kotlinx.serialization.SerializationException) {
            throw BackupException("Some records are missing required fields: ${e.message?.take(160)}")
        } catch (e: IllegalArgumentException) {
            throw BackupException("Some records are invalid: ${e.message?.take(160)}")
        }
        // Stated counts must match what was actually decoded (detects truncated / partially written files).
        val stated = meta["recordCounts"]?.jsonObject?.mapValues { it.value.jsonPrimitive.intOrNull ?: -1 } ?: emptyMap()
        val actual = data.counts()
        stated.forEach { (table, count) ->
            val got = actual[table]
            if (got != null && got != count) throw BackupException("Record count mismatch in $table: expected $count, found $got.")
        }
        val total = integrity["recordCount"]?.jsonPrimitive?.intOrNull
        if (total != null && total != actual.values.sum()) throw BackupException("Total record count mismatch: expected $total, found ${actual.values.sum()}.")
        return data
    }

    fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    private fun parseRoot(text: String): JsonObject = try {
        json.parseToJsonElement(text).jsonObject
    } catch (e: Exception) {
        throw BackupException("The file is not valid JSON.")
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(passphrase, salt, iterations, 256)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    private fun encrypt(plain: ByteArray, passphrase: CharArray, appId: String): JsonObject {
        val random = SecureRandom()
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(passphrase, salt, ITERATIONS), GCMParameterSpec(128, iv))
        cipher.updateAAD(appId.toByteArray())
        val b64 = Base64.getEncoder()
        return buildJsonObject {
            put("algorithm", "AES-256-GCM")
            put("kdf", "PBKDF2WithHmacSHA256")
            put("iterations", ITERATIONS)
            put("salt", b64.encodeToString(salt))
            put("iv", b64.encodeToString(iv))
            put("ciphertext", b64.encodeToString(cipher.doFinal(plain)))
        }
    }

    /** [appId] must be the id the file was written with: it is bound into the GCM tag as additional data. */
    private fun decrypt(o: JsonObject, passphrase: CharArray, appId: String): ByteArray {
        val b64 = Base64.getDecoder()
        val salt = b64.decode(o["salt"]?.jsonPrimitive?.content ?: throw BackupException("Encrypted backup is missing its salt."))
        val iv = b64.decode(o["iv"]?.jsonPrimitive?.content ?: throw BackupException("Encrypted backup is missing its IV."))
        val iterations = o["iterations"]?.jsonPrimitive?.intOrNull ?: ITERATIONS
        val data = b64.decode(o["ciphertext"]?.jsonPrimitive?.content ?: throw BackupException("Encrypted backup has no data."))
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(passphrase, salt, iterations), GCMParameterSpec(128, iv))
            cipher.updateAAD(appId.toByteArray())
            cipher.doFinal(data)
        } catch (e: javax.crypto.AEADBadTagException) {
            throw BackupException("Wrong passphrase, or the file is damaged.")
        }
    }
}
