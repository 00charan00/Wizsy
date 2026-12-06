package com.charan.wizsy.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * What actually happened on a day. OFFICE / WFH / LEAVE are for working days;
 * HOLIDAY_WORK is work done on a weekend or holiday (e.g. a prod deployment) and is neither office nor WFH.
 */
enum class DayStatus { OFFICE, WFH, LEAVE, HOLIDAY_WORK }

/** The base plan for a day (at most one per date). */
enum class DayPlan { MANDATORY_OFFICE, SELF_OFFICE, WFH, HOLIDAY }

enum class LeaveType { ANNUAL, SICK, CASUAL }

fun DayStatus.label() = when (this) {
    DayStatus.OFFICE -> "Office"
    DayStatus.WFH -> "WFH"
    DayStatus.LEAVE -> "Leave"
    DayStatus.HOLIDAY_WORK -> "Holiday work"
}

fun DayPlan.label() = when (this) {
    DayPlan.MANDATORY_OFFICE -> "Mandatory office"
    DayPlan.SELF_OFFICE -> "My office plan"
    DayPlan.WFH -> "Planned WFH"
    DayPlan.HOLIDAY -> "Holiday"
}

/** Names for categories that aren't enum values. Use these (and the label() functions) everywhere so wording matches. */
object Labels {
    const val PROD_SUPPORT = "Prod issue support"
    const val PROD_DEPLOYMENT = "Prod deployment"
    /** Office on a day that wasn't planned as an office day. */
    const val EXTRA_OFFICE = "Office (extra day)"
}

fun LeaveType.label() = when (this) {
    LeaveType.ANNUAL -> "Annual"
    LeaveType.SICK -> "Sick"
    LeaveType.CASUAL -> "Casual"
}

/**
 * One calendar date.
 * - [plan]: base plan ([DayPlan]); null = nothing planned.
 * - [prodSupport] / [prodDeployment]: tags that can sit on top of any plan or status.
 * - [status]: what actually happened ([DayStatus]); [leaveType] is set when status is LEAVE.
 * - [autoMarked]: status was set from location, so a later office visit may override an auto-WFH.
 */
@Serializable
@Entity(tableName = "days")
data class DayEntity(
    @PrimaryKey val date: String,
    val plan: String? = null,
    val status: String? = null,
    val leaveType: String? = null,
    @ColumnInfo(defaultValue = "0") val prodSupport: Boolean = false,
    @ColumnInfo(defaultValue = "0") val prodDeployment: Boolean = false,
    @ColumnInfo(defaultValue = "0") val autoMarked: Boolean = false,
)

fun DayEntity.dayStatus(): DayStatus? = status?.let { s -> DayStatus.entries.firstOrNull { it.name == s } }
fun DayEntity.dayPlan(): DayPlan? = plan?.let { p -> DayPlan.entries.firstOrNull { it.name == p } }
fun DayEntity.leave(): LeaveType? = leaveType?.let { t -> LeaveType.entries.firstOrNull { it.name == t } }
val DayEntity.isHoliday: Boolean get() = plan == DayPlan.HOLIDAY.name
val DayEntity.isOfficePlan: Boolean get() = plan == DayPlan.MANDATORY_OFFICE.name || plan == DayPlan.SELF_OFFICE.name

fun isWeekend(date: LocalDate): Boolean = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY

/** Saturdays and Sundays are always holidays; on other days the stored plan applies. */
fun effectivePlan(date: LocalDate, day: DayEntity?): DayPlan? = if (isWeekend(date)) DayPlan.HOLIDAY else day?.dayPlan()

/** Weekend or planned holiday: only Holiday work can be marked (prod tags can still be planned). */
fun isHolidayDate(date: LocalDate, day: DayEntity?): Boolean = effectivePlan(date, day) == DayPlan.HOLIDAY

/** Office plan that actually applies on [date] (never on weekends). */
fun isOfficePlanOn(date: LocalDate, day: DayEntity?): Boolean =
    effectivePlan(date, day).let { it == DayPlan.MANDATORY_OFFICE || it == DayPlan.SELF_OFFICE }

/** Number of office days required for a month, keyed by ISO year-month (e.g. "2026-11"). */
@Serializable
@Entity(tableName = "month_targets")
data class MonthTargetEntity(
    @PrimaryKey val yearMonth: String,
    val targetDays: Int
)

/** Leave entitlement for a calendar year. */
@Serializable
@Entity(tableName = "leave_allowances")
data class LeaveAllowanceEntity(
    @PrimaryKey val year: Int,
    val annual: Int,
    val sick: Int,
    val casual: Int,
)

/** A friend's shared data, imported from a file. [shareId] identifies the sender so re-imports replace old data. */
@Serializable
@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val shareId: String,
    val name: String,
    val company: String,
    val importedAt: Long,
    val includesAttendance: Boolean,
    /** Friend's shared Google Drive folder; set when added from Drive, enables one-tap Sync. */
    val driveFolderId: String? = null,
)

@Serializable
@Entity(tableName = "friend_days", primaryKeys = ["shareId", "date"])
data class FriendDayEntity(
    val shareId: String,
    val date: String,
    val plan: String?,
    val status: String?,
    val leaveType: String?,
    val prodSupport: Boolean,
    val prodDeployment: Boolean,
)

fun FriendDayEntity.toDay() = DayEntity(date, plan, status, leaveType, prodSupport, prodDeployment)

@Dao
interface TrackerDao {
    @Query("SELECT * FROM days WHERE date BETWEEN :start AND :end ORDER BY date") fun daysBetween(start: String, end: String): Flow<List<DayEntity>>
    @Query("SELECT * FROM days WHERE date BETWEEN :start AND :end") suspend fun daysBetweenOnce(start: String, end: String): List<DayEntity>
    @Query("SELECT * FROM days WHERE date IN (:dates)") suspend fun daysIn(dates: List<String>): List<DayEntity>
    @Query("SELECT * FROM days WHERE date = :date") suspend fun day(date: String): DayEntity?
    @Upsert suspend fun upsertDay(day: DayEntity)
    @Upsert suspend fun upsertDays(days: List<DayEntity>)
    @Query("UPDATE days SET `plan` = NULL WHERE `plan` = :plan AND date BETWEEN :start AND :end") suspend fun clearPlan(plan: String, start: String, end: String)
    @Query("DELETE FROM days WHERE `plan` IS NULL AND status IS NULL AND prodSupport = 0 AND prodDeployment = 0") suspend fun deleteEmptyDays()
    @Query("SELECT * FROM month_targets WHERE yearMonth = :yearMonth") fun target(yearMonth: String): Flow<MonthTargetEntity?>
    @Upsert suspend fun upsertTarget(target: MonthTargetEntity)

    // Whole-table access for insights and backup/restore.
    @Query("SELECT * FROM days ORDER BY date") fun allDays(): Flow<List<DayEntity>>
    @Query("SELECT * FROM days ORDER BY date") suspend fun allDaysOnce(): List<DayEntity>
    @Query("SELECT * FROM days WHERE status = 'LEAVE'") fun leaveDays(): Flow<List<DayEntity>>
    @Query("SELECT * FROM month_targets ORDER BY yearMonth") fun allTargets(): Flow<List<MonthTargetEntity>>
    @Query("SELECT * FROM month_targets ORDER BY yearMonth") suspend fun allTargetsOnce(): List<MonthTargetEntity>
    @Upsert suspend fun upsertTargets(targets: List<MonthTargetEntity>)
    @Query("DELETE FROM days") suspend fun deleteAllDays()
    @Query("DELETE FROM month_targets") suspend fun deleteAllTargets()

    // Leave entitlements
    @Query("SELECT * FROM leave_allowances ORDER BY year") fun allowances(): Flow<List<LeaveAllowanceEntity>>
    @Query("SELECT * FROM leave_allowances ORDER BY year") suspend fun allowancesOnce(): List<LeaveAllowanceEntity>
    @Upsert suspend fun upsertAllowance(allowance: LeaveAllowanceEntity)
    @Upsert suspend fun upsertAllowances(allowances: List<LeaveAllowanceEntity>)
    @Query("DELETE FROM leave_allowances") suspend fun deleteAllAllowances()

    // Friends
    @Query("SELECT * FROM friends ORDER BY name COLLATE NOCASE") fun friends(): Flow<List<FriendEntity>>
    @Query("SELECT * FROM friends WHERE shareId = :shareId") fun friend(shareId: String): Flow<FriendEntity?>
    @Query("SELECT * FROM friends WHERE shareId = :shareId") suspend fun friendOnce(shareId: String): FriendEntity?
    @Query("SELECT * FROM friend_days WHERE shareId = :shareId") fun friendDays(shareId: String): Flow<List<FriendDayEntity>>
    @Upsert suspend fun upsertFriend(friend: FriendEntity)
    @Upsert suspend fun upsertFriendDays(days: List<FriendDayEntity>)
    @Query("DELETE FROM friend_days WHERE shareId = :shareId") suspend fun deleteFriendDays(shareId: String)
    @Query("DELETE FROM friends WHERE shareId = :shareId") suspend fun deleteFriend(shareId: String)

    // Whole-table access for the full JSON backup / restore.
    @Query("SELECT * FROM friends") suspend fun allFriendsOnce(): List<FriendEntity>
    @Query("SELECT * FROM friend_days") suspend fun allFriendDaysOnce(): List<FriendDayEntity>
    @Upsert suspend fun upsertFriends(friends: List<FriendEntity>)
    @Query("DELETE FROM friends") suspend fun deleteAllFriends()
    @Query("DELETE FROM friend_days") suspend fun deleteAllFriendDays()
}

/** v1 stored quarters with percentage targets; keep the dates and map Present → Office. */
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `days` (`date` TEXT NOT NULL, `scheduled` INTEGER NOT NULL, `status` TEXT, PRIMARY KEY(`date`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `month_targets` (`yearMonth` TEXT NOT NULL, `targetDays` INTEGER NOT NULL, PRIMARY KEY(`yearMonth`))")
        db.execSQL(
            """
            INSERT OR IGNORE INTO `days` (`date`, `scheduled`, `status`)
            SELECT `date`, 1, CASE `status` WHEN 'PRESENT' THEN 'OFFICE' WHEN 'WFH' THEN 'WFH' WHEN 'LEAVE' THEN 'LEAVE' ELSE NULL END
            FROM `office_days`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE IF EXISTS `office_days`")
        db.execSQL("DROP TABLE IF EXISTS `quarters`")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `days` ADD COLUMN `holiday` INTEGER NOT NULL DEFAULT 0")
    }
}

/** scheduled/holiday flags → single plan column (old planned days become Mandatory office); add leave + friends tables. */
private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `days_new` (`date` TEXT NOT NULL, `plan` TEXT, `status` TEXT, `leaveType` TEXT, " +
                "`prodSupport` INTEGER NOT NULL DEFAULT 0, `prodDeployment` INTEGER NOT NULL DEFAULT 0, `autoMarked` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`date`))"
        )
        db.execSQL(
            """
            INSERT INTO `days_new` (`date`, `plan`, `status`)
            SELECT `date`, CASE WHEN `holiday` = 1 THEN 'HOLIDAY' WHEN `scheduled` = 1 THEN 'MANDATORY_OFFICE' ELSE NULL END, `status`
            FROM `days`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `days`")
        db.execSQL("ALTER TABLE `days_new` RENAME TO `days`")
        db.execSQL("CREATE TABLE IF NOT EXISTS `leave_allowances` (`year` INTEGER NOT NULL, `annual` INTEGER NOT NULL, `sick` INTEGER NOT NULL, `casual` INTEGER NOT NULL, PRIMARY KEY(`year`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `friends` (`shareId` TEXT NOT NULL, `name` TEXT NOT NULL, `company` TEXT NOT NULL, `importedAt` INTEGER NOT NULL, `includesAttendance` INTEGER NOT NULL, PRIMARY KEY(`shareId`))")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `friend_days` (`shareId` TEXT NOT NULL, `date` TEXT NOT NULL, `plan` TEXT, `status` TEXT, `leaveType` TEXT, " +
                "`prodSupport` INTEGER NOT NULL, `prodDeployment` INTEGER NOT NULL, PRIMARY KEY(`shareId`, `date`))"
        )
    }
}

private val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `friends` ADD COLUMN `driveFolderId` TEXT")
    }
}

/** Read-modify-write a single date, dropping rows that no longer carry any information. */
suspend fun TrackerDatabase.updateDay(date: LocalDate, change: (DayEntity) -> DayEntity) = withTransaction {
    val key = date.toString()
    dao().upsertDay(change(dao().day(key) ?: DayEntity(key)))
    dao().deleteEmptyDays()
}

@Database(
    entities = [DayEntity::class, MonthTargetEntity::class, LeaveAllowanceEntity::class, FriendEntity::class, FriendDayEntity::class],
    version = 5,
    exportSchema = false,
)
abstract class TrackerDatabase : RoomDatabase() {
    abstract fun dao(): TrackerDao
    companion object {
        /** Keep in sync with @Database(version); recorded in backups. */
        const val SCHEMA_VERSION = 5
        const val NAME = "wizsy.db"
        /** File name before the app was renamed to Wizsy; moved to [NAME] by [renameLegacyFile] on first launch. */
        const val LEGACY_NAME = "office_tracker.db"
        private val SUFFIXES = listOf("", "-wal", "-shm", "-journal")
        @Volatile private var INSTANCE: TrackerDatabase? = null

        /**
         * Renames office_tracker.db (and its -wal / -shm / -journal files) to wizsy.db. Must run before the database
         * is opened (Application.onCreate). If any rename fails, the moved files are put back and [get] keeps using
         * the old name, so data is never split between two files.
         */
        fun renameLegacyFile(context: Context) {
            val oldMain = context.getDatabasePath(LEGACY_NAME)
            if (!oldMain.exists() || context.getDatabasePath(NAME).exists()) return
            val moved = mutableListOf<Pair<java.io.File, java.io.File>>()
            for (suffix in SUFFIXES) {
                val from = context.getDatabasePath(LEGACY_NAME + suffix)
                if (!from.exists()) continue
                val to = context.getDatabasePath(NAME + suffix)
                if (from.renameTo(to)) moved += from to to else {
                    moved.forEach { (f, t) -> t.renameTo(f) }
                    android.util.Log.w("TrackerDatabase", "Couldn't rename $LEGACY_NAME; keeping the old name")
                    return
                }
            }
        }

        private fun fileName(context: Context): String =
            if (!context.getDatabasePath(NAME).exists() && context.getDatabasePath(LEGACY_NAME).exists()) LEGACY_NAME else NAME

        fun get(context: Context): TrackerDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, TrackerDatabase::class.java, fileName(context.applicationContext))
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build().also { INSTANCE = it }
        }
    }
}
