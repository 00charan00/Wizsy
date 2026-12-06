package com.charan.officetracker.data;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TrackerDatabase_Impl extends TrackerDatabase {
  private volatile TrackerDao _trackerDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `days` (`date` TEXT NOT NULL, `plan` TEXT, `status` TEXT, `leaveType` TEXT, `prodSupport` INTEGER NOT NULL DEFAULT 0, `prodDeployment` INTEGER NOT NULL DEFAULT 0, `autoMarked` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`date`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `month_targets` (`yearMonth` TEXT NOT NULL, `targetDays` INTEGER NOT NULL, PRIMARY KEY(`yearMonth`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `leave_allowances` (`year` INTEGER NOT NULL, `annual` INTEGER NOT NULL, `sick` INTEGER NOT NULL, `casual` INTEGER NOT NULL, PRIMARY KEY(`year`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `friends` (`shareId` TEXT NOT NULL, `name` TEXT NOT NULL, `company` TEXT NOT NULL, `importedAt` INTEGER NOT NULL, `includesAttendance` INTEGER NOT NULL, `driveFolderId` TEXT, PRIMARY KEY(`shareId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `friend_days` (`shareId` TEXT NOT NULL, `date` TEXT NOT NULL, `plan` TEXT, `status` TEXT, `leaveType` TEXT, `prodSupport` INTEGER NOT NULL, `prodDeployment` INTEGER NOT NULL, PRIMARY KEY(`shareId`, `date`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '2e7249b1a41a9b776933b7528d5d0166')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `days`");
        db.execSQL("DROP TABLE IF EXISTS `month_targets`");
        db.execSQL("DROP TABLE IF EXISTS `leave_allowances`");
        db.execSQL("DROP TABLE IF EXISTS `friends`");
        db.execSQL("DROP TABLE IF EXISTS `friend_days`");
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
        final HashMap<String, TableInfo.Column> _columnsDays = new HashMap<String, TableInfo.Column>(7);
        _columnsDays.put("date", new TableInfo.Column("date", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("plan", new TableInfo.Column("plan", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("leaveType", new TableInfo.Column("leaveType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("prodSupport", new TableInfo.Column("prodSupport", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("prodDeployment", new TableInfo.Column("prodDeployment", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY));
        _columnsDays.put("autoMarked", new TableInfo.Column("autoMarked", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDays = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDays = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDays = new TableInfo("days", _columnsDays, _foreignKeysDays, _indicesDays);
        final TableInfo _existingDays = TableInfo.read(db, "days");
        if (!_infoDays.equals(_existingDays)) {
          return new RoomOpenHelper.ValidationResult(false, "days(com.charan.officetracker.data.DayEntity).\n"
                  + " Expected:\n" + _infoDays + "\n"
                  + " Found:\n" + _existingDays);
        }
        final HashMap<String, TableInfo.Column> _columnsMonthTargets = new HashMap<String, TableInfo.Column>(2);
        _columnsMonthTargets.put("yearMonth", new TableInfo.Column("yearMonth", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthTargets.put("targetDays", new TableInfo.Column("targetDays", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMonthTargets = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMonthTargets = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMonthTargets = new TableInfo("month_targets", _columnsMonthTargets, _foreignKeysMonthTargets, _indicesMonthTargets);
        final TableInfo _existingMonthTargets = TableInfo.read(db, "month_targets");
        if (!_infoMonthTargets.equals(_existingMonthTargets)) {
          return new RoomOpenHelper.ValidationResult(false, "month_targets(com.charan.officetracker.data.MonthTargetEntity).\n"
                  + " Expected:\n" + _infoMonthTargets + "\n"
                  + " Found:\n" + _existingMonthTargets);
        }
        final HashMap<String, TableInfo.Column> _columnsLeaveAllowances = new HashMap<String, TableInfo.Column>(4);
        _columnsLeaveAllowances.put("year", new TableInfo.Column("year", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaveAllowances.put("annual", new TableInfo.Column("annual", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaveAllowances.put("sick", new TableInfo.Column("sick", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaveAllowances.put("casual", new TableInfo.Column("casual", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLeaveAllowances = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLeaveAllowances = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLeaveAllowances = new TableInfo("leave_allowances", _columnsLeaveAllowances, _foreignKeysLeaveAllowances, _indicesLeaveAllowances);
        final TableInfo _existingLeaveAllowances = TableInfo.read(db, "leave_allowances");
        if (!_infoLeaveAllowances.equals(_existingLeaveAllowances)) {
          return new RoomOpenHelper.ValidationResult(false, "leave_allowances(com.charan.officetracker.data.LeaveAllowanceEntity).\n"
                  + " Expected:\n" + _infoLeaveAllowances + "\n"
                  + " Found:\n" + _existingLeaveAllowances);
        }
        final HashMap<String, TableInfo.Column> _columnsFriends = new HashMap<String, TableInfo.Column>(6);
        _columnsFriends.put("shareId", new TableInfo.Column("shareId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriends.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriends.put("company", new TableInfo.Column("company", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriends.put("importedAt", new TableInfo.Column("importedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriends.put("includesAttendance", new TableInfo.Column("includesAttendance", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriends.put("driveFolderId", new TableInfo.Column("driveFolderId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFriends = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFriends = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFriends = new TableInfo("friends", _columnsFriends, _foreignKeysFriends, _indicesFriends);
        final TableInfo _existingFriends = TableInfo.read(db, "friends");
        if (!_infoFriends.equals(_existingFriends)) {
          return new RoomOpenHelper.ValidationResult(false, "friends(com.charan.officetracker.data.FriendEntity).\n"
                  + " Expected:\n" + _infoFriends + "\n"
                  + " Found:\n" + _existingFriends);
        }
        final HashMap<String, TableInfo.Column> _columnsFriendDays = new HashMap<String, TableInfo.Column>(7);
        _columnsFriendDays.put("shareId", new TableInfo.Column("shareId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("date", new TableInfo.Column("date", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("plan", new TableInfo.Column("plan", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("leaveType", new TableInfo.Column("leaveType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("prodSupport", new TableInfo.Column("prodSupport", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFriendDays.put("prodDeployment", new TableInfo.Column("prodDeployment", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFriendDays = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFriendDays = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFriendDays = new TableInfo("friend_days", _columnsFriendDays, _foreignKeysFriendDays, _indicesFriendDays);
        final TableInfo _existingFriendDays = TableInfo.read(db, "friend_days");
        if (!_infoFriendDays.equals(_existingFriendDays)) {
          return new RoomOpenHelper.ValidationResult(false, "friend_days(com.charan.officetracker.data.FriendDayEntity).\n"
                  + " Expected:\n" + _infoFriendDays + "\n"
                  + " Found:\n" + _existingFriendDays);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "2e7249b1a41a9b776933b7528d5d0166", "a0fd90fb3775bc4e0877948e90bb08e2");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "days","month_targets","leave_allowances","friends","friend_days");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `days`");
      _db.execSQL("DELETE FROM `month_targets`");
      _db.execSQL("DELETE FROM `leave_allowances`");
      _db.execSQL("DELETE FROM `friends`");
      _db.execSQL("DELETE FROM `friend_days`");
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
    _typeConvertersMap.put(TrackerDao.class, TrackerDao_Impl.getRequiredConverters());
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
  public TrackerDao dao() {
    if (_trackerDao != null) {
      return _trackerDao;
    } else {
      synchronized(this) {
        if(_trackerDao == null) {
          _trackerDao = new TrackerDao_Impl(this);
        }
        return _trackerDao;
      }
    }
  }
}
