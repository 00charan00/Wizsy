package com.charan.wizsy.sync

import com.charan.wizsy.data.DayEntity
import com.charan.wizsy.finance.backup.FinanceModule
import com.charan.wizsy.finance.backup.OfficeModule
import com.charan.wizsy.finance.data.DefaultCategories
import com.charan.wizsy.finance.model.AccountEntity
import com.charan.wizsy.finance.model.AccountType
import com.charan.wizsy.finance.model.TransactionEntity
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMergeTest {
    private val t = "finance.transactions"

    private fun rec(id: String, amount: Long, updatedAt: Long? = null) = JsonObject(buildMap {
        put("id", JsonPrimitive(id)); put("amount", JsonPrimitive(amount))
        updatedAt?.let { put("updatedAt", JsonPrimitive(it)) }
    })

    private fun tables(vararg rows: JsonObject): Tables = mapOf(t to rows.toList())
    private fun amounts(result: MergeResult) = result.tables[t].orEmpty().associate { it["id"]!!.jsonPrimitive.content to it["amount"]!!.jsonPrimitive.content.toLong() }

    @Test fun firstSyncUnionsBothDevices() {
        val r = SyncMerge.merge(tables(rec("a", 1)), tables(rec("b", 2)), base = null)
        assertEquals(mapOf("a" to 1L, "b" to 2L), amounts(r))
        assertEquals(1, r.toLocal.added)
        assertEquals(1, r.toRemote.added)
    }

    @Test fun deletionOnOneDeviceReachesTheOther() {
        val synced = tables(rec("a", 1), rec("b", 2))
        val base = SyncMerge.fingerprints(synced)
        // Phone deleted "b"; tablet untouched.
        val r = SyncMerge.merge(tables(rec("a", 1)), synced, base)
        assertEquals(mapOf("a" to 1L), amounts(r))
        assertEquals(1, r.toRemote.removed)
        assertEquals(0, r.toLocal.total)
    }

    @Test fun deletionOnTheOtherDeviceIsApplied() {
        val synced = tables(rec("a", 1), rec("b", 2))
        val base = SyncMerge.fingerprints(synced)
        val r = SyncMerge.merge(synced, tables(rec("a", 1)), base)
        assertEquals(mapOf("a" to 1L), amounts(r))
        assertEquals(1, r.toLocal.removed)
    }

    @Test fun oneSidedEditWins() {
        val synced = tables(rec("a", 1))
        val base = SyncMerge.fingerprints(synced)
        val r = SyncMerge.merge(synced, tables(rec("a", 5)), base)
        assertEquals(5L, amounts(r)["a"])
        assertEquals(0, r.conflicts)
    }

    @Test fun bothEditedNewerUpdatedAtWins() {
        val base = SyncMerge.fingerprints(tables(rec("a", 1, updatedAt = 10)))
        val r = SyncMerge.merge(tables(rec("a", 2, updatedAt = 20)), tables(rec("a", 3, updatedAt = 30)), base)
        assertEquals(3L, amounts(r)["a"])
        assertEquals(1, r.conflicts)
    }

    @Test fun bothEditedWithoutTimestampsMainDeviceWins() {
        val base = SyncMerge.fingerprints(tables(rec("a", 1)))
        val r = SyncMerge.merge(tables(rec("a", 2)), tables(rec("a", 3)), base)
        assertEquals(2L, amounts(r)["a"])
    }

    @Test fun editBeatsDeletion() {
        val base = SyncMerge.fingerprints(tables(rec("a", 1)))
        // Deleted on the phone, edited on the tablet: keep the edit rather than lose it.
        val r = SyncMerge.merge(tables(), tables(rec("a", 9)), base)
        assertEquals(9L, amounts(r)["a"])
    }

    @Test fun freshCompanionTakesMainDataWithoutDuplicateCashWallet() {
        val phoneCash = AccountEntity(id = "cash-phone", name = "Cash in hand", type = AccountType.CASH.name, openingDate = "2026-01-01")
        val tabletCash = AccountEntity(id = "cash-tablet", name = "Cash in hand", type = AccountType.CASH.name, openingDate = "2026-12-01")
        val phone = SyncMerge.toTables(
            OfficeModule(days = listOf(DayEntity("2026-12-01", null, "OFFICE", null, false, false))),
            FinanceModule(accounts = listOf(phoneCash), categories = DefaultCategories.all,
                transactions = listOf(TransactionEntity(id = "t1", date = "2026-12-01", amount = 100, type = "EXPENSE", direction = "OUT", accountId = "cash-phone"))),
        )
        val tablet = SyncMerge.toTables(OfficeModule(), FinanceModule(accounts = listOf(tabletCash), categories = DefaultCategories.all))
        assertTrue(SyncMerge.isFresh(tablet))
        assertFalse(SyncMerge.isFresh(phone))

        val r = SyncMerge.merge(phone, tablet, base = null)
        assertTrue(r.adoptedFreshSide)
        assertEquals(0, r.toLocal.total)
        val (_, f) = SyncMerge.fromTables(r.tables)
        assertEquals(listOf("cash-phone"), f.accounts.map { it.id })
    }

    @Test fun tablesRoundTrip() {
        val office = OfficeModule(days = listOf(DayEntity("2026-12-02", "MANDATORY_OFFICE", "WFH", null, true, false)))
        val finance = FinanceModule(categories = DefaultCategories.all)
        val (o, f) = SyncMerge.fromTables(SyncMerge.toTables(office, finance))
        assertEquals(office, o)
        assertEquals(finance, f)
    }

    @Test fun identicalDevicesNeedNoChanges() {
        val same = tables(rec("a", 1), rec("b", 2))
        val r = SyncMerge.merge(same, same, SyncMerge.fingerprints(same))
        assertEquals(0, r.toLocal.total)
        assertEquals(0, r.toRemote.total)
    }
}
