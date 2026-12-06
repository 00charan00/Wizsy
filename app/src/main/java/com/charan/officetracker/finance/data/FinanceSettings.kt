package com.charan.officetracker.finance.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put

internal val Context.financeDataStore by preferencesDataStore(name = "finance_settings")

data class FinanceSettings(
    val smsEnabled: Boolean = false,
    /** Trusted rules may confirm SMS transactions automatically (off unless the user turns it on). */
    val autoConfirmTrusted: Boolean = false,
    val notifyPayments: Boolean = true,
    val notifyCards: Boolean = true,
    val notifyUtilization: Boolean = true,
    val notifyRd: Boolean = true,
    val notifyFd: Boolean = true,
    val notifyLowBalance: Boolean = true,
    val notifySms: Boolean = true,
    val reminderDays: Int = 3,
    val utilizationThresholdPct: Int = 30,
    val lowBalanceThreshold: Long = 500_000,
    /** Require device authentication every time the Money tab is opened. */
    val requireAuth: Boolean = true,
    val retirementAge: Int = 58,
    val currentAge: Int = 30,
)

class FinanceSettingsRepository(context: Context) {
    private val store = context.applicationContext.financeDataStore

    val settings: Flow<FinanceSettings> = store.data.map { p ->
        FinanceSettings(
            smsEnabled = p[SMS] ?: false,
            autoConfirmTrusted = p[AUTO_CONFIRM] ?: false,
            notifyPayments = p[N_PAY] ?: true,
            notifyCards = p[N_CARD] ?: true,
            notifyUtilization = p[N_UTIL] ?: true,
            notifyRd = p[N_RD] ?: true,
            notifyFd = p[N_FD] ?: true,
            notifyLowBalance = p[N_LOW] ?: true,
            notifySms = p[N_SMS] ?: true,
            reminderDays = p[REMINDER_DAYS] ?: 3,
            utilizationThresholdPct = p[UTIL] ?: 30,
            lowBalanceThreshold = p[LOW_BAL] ?: 500_000,
            requireAuth = p[REQUIRE_AUTH] ?: true,
            retirementAge = p[RETIRE_AGE] ?: 58,
            currentAge = p[CURRENT_AGE] ?: 30,
        )
    }

    suspend fun current() = settings.first()

    suspend fun update(change: (FinanceSettings) -> FinanceSettings) {
        val s = change(current())
        store.edit {
            it[SMS] = s.smsEnabled; it[AUTO_CONFIRM] = s.autoConfirmTrusted
            it[N_PAY] = s.notifyPayments; it[N_CARD] = s.notifyCards; it[N_UTIL] = s.notifyUtilization
            it[N_RD] = s.notifyRd; it[N_FD] = s.notifyFd; it[N_LOW] = s.notifyLowBalance; it[N_SMS] = s.notifySms
            it[REMINDER_DAYS] = s.reminderDays; it[UTIL] = s.utilizationThresholdPct; it[LOW_BAL] = s.lowBalanceThreshold
            it[REQUIRE_AUTH] = s.requireAuth; it[RETIRE_AGE] = s.retirementAge; it[CURRENT_AGE] = s.currentAge
        }
    }

    suspend fun exportJson(): JsonObject = PrefsCodec.export(store)
    suspend fun importJson(json: JsonObject) = PrefsCodec.import(store, json, exclude = emptySet())

    private companion object {
        val SMS = booleanPreferencesKey("sms_enabled")
        val AUTO_CONFIRM = booleanPreferencesKey("auto_confirm_trusted")
        val N_PAY = booleanPreferencesKey("notify_payments")
        val N_CARD = booleanPreferencesKey("notify_cards")
        val N_UTIL = booleanPreferencesKey("notify_utilization")
        val N_RD = booleanPreferencesKey("notify_rd")
        val N_FD = booleanPreferencesKey("notify_fd")
        val N_LOW = booleanPreferencesKey("notify_low_balance")
        val N_SMS = booleanPreferencesKey("notify_sms")
        val REMINDER_DAYS = intPreferencesKey("reminder_days")
        val UTIL = intPreferencesKey("utilization_threshold")
        val LOW_BAL = longPreferencesKey("low_balance_threshold")
        val REQUIRE_AUTH = booleanPreferencesKey("require_auth")
        val RETIRE_AGE = intPreferencesKey("retirement_age")
        val CURRENT_AGE = intPreferencesKey("current_age")
    }
}

/**
 * Generic, typed (de)serialisation of a whole Preferences DataStore, so every setting — including ones added in
 * future versions — is part of the JSON backup without hand-written mapping. Format: {"key": {"t": "b", "v": true}}.
 */
object PrefsCodec {
    suspend fun export(store: DataStore<Preferences>, exclude: Set<String> = emptySet()): JsonObject {
        val prefs = store.data.first()
        return buildJsonObject {
            prefs.asMap().forEach { (key, value) ->
                if (key.name in exclude) return@forEach
                val entry = when (value) {
                    is Boolean -> buildJsonObject { put("t", "b"); put("v", value) }
                    is Int -> buildJsonObject { put("t", "i"); put("v", value) }
                    is Long -> buildJsonObject { put("t", "l"); put("v", value) }
                    is Float -> buildJsonObject { put("t", "f"); put("v", value) }
                    is Double -> buildJsonObject { put("t", "d"); put("v", value) }
                    is String -> buildJsonObject { put("t", "s"); put("v", value) }
                    is Set<*> -> buildJsonObject { put("t", "ss"); put("v", JsonArray(value.map { JsonPrimitive(it.toString()) })) }
                    else -> null
                }
                if (entry != null) put(key.name, entry)
            }
        }
    }

    /** Replaces matching keys; keys in [exclude] (device-specific, e.g. folder permissions) are kept as they are. */
    suspend fun import(store: DataStore<Preferences>, json: JsonObject, exclude: Set<String>) {
        store.edit { prefs ->
            json.forEach { (name, element) ->
                if (name in exclude) return@forEach
                val o = runCatching { element.jsonObject }.getOrNull() ?: return@forEach
                val v = o["v"] ?: return@forEach
                runCatching {
                    when (o["t"]?.jsonPrimitive?.content) {
                        "b" -> prefs[booleanPreferencesKey(name)] = v.jsonPrimitive.boolean
                        "i" -> prefs[intPreferencesKey(name)] = v.jsonPrimitive.int
                        "l" -> prefs[longPreferencesKey(name)] = v.jsonPrimitive.long
                        "f" -> prefs[floatPreferencesKey(name)] = v.jsonPrimitive.float
                        "d" -> prefs[doublePreferencesKey(name)] = v.jsonPrimitive.double
                        "s" -> prefs[stringPreferencesKey(name)] = v.jsonPrimitive.content
                        "ss" -> prefs[stringSetPreferencesKey(name)] = v.jsonArray.map { it.jsonPrimitive.content }.toSet()
                    }
                }
            }
        }
    }
}
