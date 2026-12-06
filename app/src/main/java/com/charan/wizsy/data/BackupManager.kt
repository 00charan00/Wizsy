package com.charan.wizsy.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

/** Exports / restores profile, calendar plans + entries, monthly targets and leave balances as a JSON file. */
object BackupManager {
    const val APP_ID = com.charan.wizsy.finance.backup.BackupCodec.APP_ID
    /** Old backups and share files carry the pre-rename id; both are accepted. */
    val KNOWN_APP_IDS = com.charan.wizsy.finance.backup.BackupCodec.KNOWN_APP_IDS
    private const val VERSION = 2

    /** Returns the number of days written. */
    suspend fun export(context: Context, uri: Uri): Int {
        val dao = TrackerDatabase.get(context).dao()
        val days = dao.allDaysOnce()
        val settings = SettingsRepository(context).settings.first()
        val json = JSONObject()
            .put("app", APP_ID)
            .put("type", "backup")
            .put("version", VERSION)
            .put("exportedAt", Instant.now().toString())
            .put(
                "profile", JSONObject()
                    .put("name", settings.profileName ?: "")
                    .put("company", settings.company)
                    .put("role", settings.role)
            )
            .put("days", JSONArray().apply { days.forEach { put(it.toJson(includeAttendance = true)) } })
            .put("targets", JSONArray().apply {
                dao.allTargetsOnce().forEach { put(JSONObject().put("month", it.yearMonth).put("days", it.targetDays)) }
            })
            .put("leaveAllowances", JSONArray().apply {
                dao.allowancesOnce().forEach {
                    put(JSONObject().put("year", it.year).put("annual", it.annual).put("sick", it.sick).put("casual", it.casual))
                }
            })
        withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openOutputStream(uri, "wt") ?: error("Can't open file")
            stream.bufferedWriter().use { it.write(json.toString(2)) }
        }
        return days.size
    }

    /** Replaces all current data with the backup. Returns the number of days restored. */
    suspend fun restore(context: Context, uri: Uri): Int {
        val json = JSONObject(readText(context, uri))
        require(json.optString("app") in KNOWN_APP_IDS && json.optString("type", "backup") == "backup") { "Not a Wizsy backup" }

        val days = parseDays(json.optJSONArray("days"))
        val targetArray = json.optJSONArray("targets") ?: JSONArray()
        val targets = (0 until targetArray.length()).mapNotNull { i ->
            val o = targetArray.getJSONObject(i)
            val month = o.optString("month").takeIf { runCatching { YearMonth.parse(it) }.isSuccess } ?: return@mapNotNull null
            MonthTargetEntity(month, o.optInt("days"))
        }
        val allowanceArray = json.optJSONArray("leaveAllowances") ?: JSONArray()
        val allowances = (0 until allowanceArray.length()).map { i ->
            val o = allowanceArray.getJSONObject(i)
            LeaveAllowanceEntity(o.optInt("year"), o.optInt("annual"), o.optInt("sick"), o.optInt("casual"))
        }

        val db = TrackerDatabase.get(context)
        db.withTransaction {
            db.dao().deleteAllDays()
            db.dao().deleteAllTargets()
            db.dao().deleteAllAllowances()
            db.dao().upsertDays(days)
            db.dao().upsertTargets(targets)
            db.dao().upsertAllowances(allowances)
        }
        json.optJSONObject("profile")?.let { p ->
            val name = p.optString("name")
            if (name.isNotBlank()) SettingsRepository(context).setProfile(name, p.optString("company"), p.optString("role"))
        }
        return days.size
    }

    internal suspend fun readText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Can't open file")
    }

    internal fun DayEntity.toJson(includeAttendance: Boolean): JSONObject = JSONObject()
        .put("date", date)
        .put("plan", plan ?: JSONObject.NULL)
        .put("prodSupport", prodSupport)
        .put("prodDeployment", prodDeployment)
        .apply {
            if (includeAttendance) {
                put("status", status ?: JSONObject.NULL)
                put("leaveType", leaveType ?: JSONObject.NULL)
            }
        }

    /** Parses v2 days, and v1 days (`scheduled` / `holiday` flags) from older backups. */
    internal fun parseDays(array: JSONArray?): List<DayEntity> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.getJSONObject(i)
            val date = o.optString("date").takeIf { runCatching { LocalDate.parse(it) }.isSuccess } ?: return@mapNotNull null
            val plan = when {
                o.has("plan") -> o.stringOrNull("plan")?.takeIf { p -> DayPlan.entries.any { it.name == p } }
                o.optBoolean("holiday") -> DayPlan.HOLIDAY.name
                o.optBoolean("scheduled") -> DayPlan.MANDATORY_OFFICE.name
                else -> null
            }
            val status = o.stringOrNull("status")?.takeIf { s -> DayStatus.entries.any { it.name == s } }
            val leaveType = o.stringOrNull("leaveType")?.takeIf { t -> status == DayStatus.LEAVE.name && LeaveType.entries.any { it.name == t } }
            DayEntity(
                date = date, plan = plan, status = status, leaveType = leaveType,
                prodSupport = o.optBoolean("prodSupport"), prodDeployment = o.optBoolean("prodDeployment"),
            )
        }
    }

    private fun JSONObject.stringOrNull(key: String): String? = if (!has(key) || isNull(key)) null else optString(key)
}
