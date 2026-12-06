package com.charan.wizsy.finance

import com.charan.wizsy.data.DayEntity
import com.charan.wizsy.finance.backup.*
import com.charan.wizsy.finance.model.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class BackupCodecTest {
    private val data = BackupData(
        office = OfficeModule(days = listOf(DayEntity("2026-12-01", plan = "WFH", status = "WFH"))),
        finance = FinanceModule(
            accounts = listOf(AccountEntity(id = "a1", name = "ICICI Savings", maskedNumber = "636", openingBalance = 1_234_56, openingDate = "2026-11-01")),
            transactions = listOf(TransactionEntity(id = "t1", date = "2026-12-05", amount = 490_00, type = TxnType.EXPENSE.name, direction = Direction.OUT.name, accountId = "a1", merchant = "PVR \"Galada\" Chen")),
            fixedDeposits = listOf(FixedDepositEntity(id = "f1", bankName = "SBI", name = "FD 1", principal = 1_00_000_00, interestRate = 7.1, startDate = "2026-01-01", maturityDate = "2027-01-01")),
        ),
        appSettings = buildJsonObject { put("profile_name", buildJsonObject { put("t", "s"); put("v", "Me") }) },
        financeSettings = JsonObject(emptyMap()),
    )

    private fun encode(pass: CharArray?) = BackupCodec.encode(data, "2.0.0", 5, 1, "2026-12-06T10:00:00+05:30", pass)

    @Test fun plainRoundTrip() {
        val text = encode(null)
        val info = BackupCodec.inspect(text, 5, 1)
        assertFalse(info.encrypted)
        assertNull(info.incompatibleReason)
        assertEquals(1, info.recordCounts["personalFinance.transactions"])
        val back = BackupCodec.open(text, null)
        assertEquals(data.finance, back.finance)
        assertEquals(data.office, back.office)
    }

    @Test fun encryptedRoundTripAndWrongPassphrase() {
        val text = encode("correct horse".toCharArray())
        assertFalse("plaintext must not leak", text.contains("ICICI Savings"))
        assertTrue(BackupCodec.inspect(text, 5, 1).encrypted)
        assertEquals(data.finance, BackupCodec.open(text, "correct horse".toCharArray()).finance)
        val e = runCatching { BackupCodec.open(text, "wrong".toCharArray()) }.exceptionOrNull()
        assertTrue(e is BackupException)
    }

    @Test fun tamperingIsDetected() {
        val tampered = encode(null).replace("49000", "49001")
        val e = runCatching { BackupCodec.open(tampered, null) }.exceptionOrNull()
        assertTrue(e?.message, e?.message?.contains("Checksum") == true)
    }

    @Test fun newerFormatIsRefused() {
        val text = encode(null).replace("\"formatVersion\":3", "\"formatVersion\":99")
        assertNotNull(BackupCodec.inspect(text, 5, 1).incompatibleReason)
        assertNotNull(BackupCodec.inspect(encode(null), 5, 0).incompatibleReason) // finance schema newer than app
    }

    @Test fun olderRecordsWithoutNewOptionalFieldsDecode() {
        // Simulates a backup written before fields like lowBalanceThreshold existed.
        val modules = buildJsonObject {
            put("personalFinance", buildJsonObject {
                put("accounts", buildJsonArray { add(buildJsonObject { put("id", "x"); put("name", "Old"); put("openingDate", "2025-01-01"); put("someFutureField", 1) }) })
            })
        }
        val text = modules.toString()
        val root = buildJsonObject {
            put("backupMetadata", buildJsonObject { put("formatVersion", 3); put("appId", BackupCodec.APP_ID); put("schemaVersion", buildJsonObject { put("officeTracking", 5); put("personalFinance", 1) }) })
            put("modules", modules)
            put("integrity", buildJsonObject { put("checksum", BackupCodec.sha256(text)) })
        }
        val back = BackupCodec.open(root.toString(), null)
        assertEquals("Old", back.finance.accounts.single().name)
        assertEquals(0L, back.finance.accounts.single().openingBalance)
    }

    @Test fun newBackupsUseWizsyId() {
        assertTrue(encode(null).contains("\"appId\":\"Wizsy\""))
    }

    @Test fun encryptedBackupFromBeforeRenameStillOpens() {
        // Written the way Office Day Tracker did: appId "OfficeDayTracker", also bound into the AES-GCM tag.
        val old = BackupCodec.encode(data, "2.0.0", 5, 1, "2026-12-06T10:00:00+05:30", "pw".toCharArray(), appId = BackupCodec.LEGACY_APP_ID)
        assertNull(BackupCodec.inspect(old, 5, 1).incompatibleReason)
        assertEquals(data.finance, BackupCodec.open(old, "pw".toCharArray()).finance)
    }

    @Test fun unknownAppIdIsRefused() {
        val other = encode(null).replace("\"appId\":\"Wizsy\"", "\"appId\":\"SomethingElse\"")
        assertTrue(runCatching { BackupCodec.inspect(other, 5, 1) }.exceptionOrNull() is BackupException)
    }

    @Test fun legacyOfficeBackupIsRecognised() {
        val info = BackupCodec.inspect("""{"app":"OfficeDayTracker","type":"backup","version":2,"days":[{"date":"2026-01-02","plan":"WFH"}]}""", 5, 1)
        assertTrue(info.legacy)
        assertEquals(1, info.recordCounts["officeTracking.days"])
    }
}
