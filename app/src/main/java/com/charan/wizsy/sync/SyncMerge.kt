package com.charan.wizsy.sync

import com.charan.wizsy.finance.backup.BackupCodec
import com.charan.wizsy.finance.backup.FinanceModule
import com.charan.wizsy.finance.backup.OfficeModule
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.security.MessageDigest

/** Every synced record, grouped by table ("office.days", "finance.transactions", …). */
typealias Tables = Map<String, List<JsonObject>>

/** Table → record key → fingerprint, as both devices held it at the end of their last sync. */
typealias Fingerprints = Map<String, Map<String, String>>

/** How many records one side received from the merge. */
data class SideChanges(val added: Int = 0, val updated: Int = 0, val removed: Int = 0) {
    val total get() = added + updated + removed
    operator fun plus(o: SideChanges) = SideChanges(added + o.added, updated + o.updated, removed + o.removed)
}

data class MergeResult(
    val tables: Tables,
    /** Changes the main device (the one that merged) has to apply. */
    val toLocal: SideChanges,
    /** Changes the other device has to apply. */
    val toRemote: SideChanges,
    /** Records edited on both devices since the last sync; the newer edit (or the main device's) was kept. */
    val conflicts: Int,
    /** First sync where one device had nothing of its own yet, so it simply took the other's data. */
    val adoptedFreshSide: Boolean,
)

/**
 * State-based three-way merge used by device-to-device sync.
 *
 * Each device keeps the fingerprints of all records as they were after the last successful sync ([Fingerprints]).
 * Comparing a record now with that base tells which side changed it, including deletions, without needing change
 * tracking in every write path:
 *  - only one side differs from the base → that side's version wins (a missing record means it was deleted there);
 *  - both differ (or there is no base yet) → keep a version that still exists; if both do, the newer `updatedAt`
 *    wins, otherwise the main device's version.
 */
object SyncMerge {
    /** Primary-key fields per table; everything else uses "id". */
    private val KEY_FIELDS = mapOf(
        "office.days" to listOf("date"),
        "office.monthTargets" to listOf("yearMonth"),
        "office.leaveAllowances" to listOf("year"),
        "office.friends" to listOf("shareId"),
        "office.friendDays" to listOf("shareId", "date"),
        "finance.netWorthHistory" to listOf("yearMonth"),
    )

    /** Tables that every install fills by itself and that don't count as "the user's own data". */
    private val SEEDED_TABLES = setOf("finance.categories", "finance.categoryRules", "finance.auditHistory", "finance.netWorthHistory", "finance.accounts")

    private val json get() = BackupCodec.json

    fun key(table: String, record: JsonObject): String =
        KEY_FIELDS[table].orEmpty().ifEmpty { listOf("id") }.joinToString("|") { f -> record[f]?.jsonPrimitive?.content.orEmpty() }

    fun fingerprint(record: JsonObject): String =
        MessageDigest.getInstance("SHA-256").digest(record.toString().toByteArray(Charsets.UTF_8))
            .take(16).joinToString("") { "%02x".format(it) }

    fun fingerprints(tables: Tables): Fingerprints =
        tables.mapValues { (table, rows) -> rows.associate { key(table, it) to fingerprint(it) } }

    // ------------------------------------------------------------------ conversion

    fun toTables(office: OfficeModule, finance: FinanceModule): Tables {
        val out = linkedMapOf<String, List<JsonObject>>()
        json.encodeToJsonElement(OfficeModule.serializer(), office).jsonObject.forEach { (k, v) -> out["office.$k"] = v.jsonArray.map { it.jsonObject } }
        json.encodeToJsonElement(FinanceModule.serializer(), finance).jsonObject.forEach { (k, v) -> out["finance.$k"] = v.jsonArray.map { it.jsonObject } }
        return out
    }

    fun fromTables(tables: Tables): Pair<OfficeModule, FinanceModule> {
        fun module(prefix: String) = JsonObject(
            tables.filterKeys { it.startsWith("$prefix.") }.map { (k, v) -> k.removePrefix("$prefix.") to JsonArray(v) }.toMap()
        )
        return json.decodeFromJsonElement(OfficeModule.serializer(), module("office")) to
            json.decodeFromJsonElement(FinanceModule.serializer(), module("finance"))
    }

    fun encodeTables(tables: Tables): JsonObject = JsonObject(tables.mapValues { JsonArray(it.value) })
    fun decodeTables(o: JsonObject): Tables = o.mapValues { (_, v) -> v.jsonArray.map { it.jsonObject } }

    // ------------------------------------------------------------------ merge

    /**
     * True when a device holds nothing but what a new install creates by itself (default categories/rules, an empty
     * cash wallet, audit and net-worth entries). On a first sync such a device takes the other one's data as is,
     * so the two automatic "Cash in hand" wallets don't both survive.
     */
    fun isFresh(tables: Tables): Boolean {
        val userTables = tables.filterKeys { it !in SEEDED_TABLES }
        if (userTables.values.any { it.isNotEmpty() }) return false
        return tables["finance.accounts"].orEmpty().all { a ->
            a["type"]?.jsonPrimitive?.content == "CASH" && (a["openingBalance"]?.jsonPrimitive?.longOrNull ?: 0L) == 0L
        }
    }

    /**
     * Merges [local] (the main device, which runs the merge) with [remote]. [base] must be the fingerprints both
     * devices stored after their last sync with each other, or null for a first sync.
     */
    fun merge(local: Tables, remote: Tables, base: Fingerprints?): MergeResult {
        if (base == null) {
            val localFresh = isFresh(local)
            val remoteFresh = isFresh(remote)
            if (remoteFresh && !localFresh) return MergeResult(local, SideChanges(), diff(remote, local), 0, adoptedFreshSide = true)
            if (localFresh && !remoteFresh) return MergeResult(remote, diff(local, remote), SideChanges(), 0, adoptedFreshSide = true)
        }
        val merged = linkedMapOf<String, List<JsonObject>>()
        var conflicts = 0
        for (table in (local.keys + remote.keys)) {
            val l = local[table].orEmpty().associateBy { key(table, it) }
            val r = remote[table].orEmpty().associateBy { key(table, it) }
            val b = base?.get(table).orEmpty()
            val rows = mutableListOf<JsonObject>()
            // Keep local order first, then records only the other device has.
            for (k in LinkedHashSet(l.keys + r.keys)) {
                val lv = l[k]
                val rv = r[k]
                val lh = lv?.let(::fingerprint)
                val rh = rv?.let(::fingerprint)
                val bh = b[k]
                val pick: JsonObject? = when {
                    lh == rh -> lv
                    base != null && lh == bh -> rv          // only the other device changed (or deleted) it
                    base != null && rh == bh -> lv          // only this device changed (or deleted) it
                    lv == null -> rv                        // new on one side, or deleted here but edited there: keep it
                    rv == null -> lv
                    else -> { conflicts++; newer(lv, rv) }
                }
                if (pick != null) rows += pick
            }
            merged[table] = rows
        }
        return MergeResult(merged, diff(local, merged), diff(remote, merged), conflicts, adoptedFreshSide = false)
    }

    /** Both edited: newer `updatedAt` wins when both records carry one; otherwise the main device's version. */
    private fun newer(local: JsonObject, remote: JsonObject): JsonObject {
        val lt = (local["updatedAt"] as? JsonPrimitive)?.longOrNull
        val rt = (remote["updatedAt"] as? JsonPrimitive)?.longOrNull
        return if (lt != null && rt != null && rt > lt) remote else local
    }

    /** What [from] has to change to become [to]. */
    fun diff(from: Tables, to: Tables): SideChanges {
        var total = SideChanges()
        for (table in (from.keys + to.keys)) {
            val a = from[table].orEmpty().associate { key(table, it) to fingerprint(it) }
            val b = to[table].orEmpty().associate { key(table, it) to fingerprint(it) }
            total += SideChanges(
                added = b.keys.count { it !in a },
                updated = b.count { (k, h) -> a[k] != null && a[k] != h },
                removed = a.keys.count { it !in b },
            )
        }
        return total
    }
}
