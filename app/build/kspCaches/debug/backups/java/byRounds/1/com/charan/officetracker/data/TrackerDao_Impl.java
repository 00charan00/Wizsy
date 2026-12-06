package com.charan.officetracker.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TrackerDao_Impl implements TrackerDao {
  private final RoomDatabase __db;

  private final SharedSQLiteStatement __preparedStmtOfClearPlan;

  private final SharedSQLiteStatement __preparedStmtOfDeleteEmptyDays;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllDays;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllTargets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllAllowances;

  private final SharedSQLiteStatement __preparedStmtOfDeleteFriendDays;

  private final SharedSQLiteStatement __preparedStmtOfDeleteFriend;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllFriends;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllFriendDays;

  private final EntityUpsertionAdapter<DayEntity> __upsertionAdapterOfDayEntity;

  private final EntityUpsertionAdapter<MonthTargetEntity> __upsertionAdapterOfMonthTargetEntity;

  private final EntityUpsertionAdapter<LeaveAllowanceEntity> __upsertionAdapterOfLeaveAllowanceEntity;

  private final EntityUpsertionAdapter<FriendEntity> __upsertionAdapterOfFriendEntity;

  private final EntityUpsertionAdapter<FriendDayEntity> __upsertionAdapterOfFriendDayEntity;

  public TrackerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__preparedStmtOfClearPlan = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE days SET `plan` = NULL WHERE `plan` = ? AND date BETWEEN ? AND ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteEmptyDays = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM days WHERE `plan` IS NULL AND status IS NULL AND prodSupport = 0 AND prodDeployment = 0";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllDays = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM days";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllTargets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM month_targets";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllAllowances = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM leave_allowances";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteFriendDays = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM friend_days WHERE shareId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteFriend = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM friends WHERE shareId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllFriends = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM friends";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllFriendDays = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM friend_days";
        return _query;
      }
    };
    this.__upsertionAdapterOfDayEntity = new EntityUpsertionAdapter<DayEntity>(new EntityInsertionAdapter<DayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `days` (`date`,`plan`,`status`,`leaveType`,`prodSupport`,`prodDeployment`,`autoMarked`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DayEntity entity) {
        statement.bindString(1, entity.getDate());
        if (entity.getPlan() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getPlan());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getStatus());
        }
        if (entity.getLeaveType() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getLeaveType());
        }
        final int _tmp = entity.getProdSupport() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.getProdDeployment() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        final int _tmp_2 = entity.getAutoMarked() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
      }
    }, new EntityDeletionOrUpdateAdapter<DayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `days` SET `date` = ?,`plan` = ?,`status` = ?,`leaveType` = ?,`prodSupport` = ?,`prodDeployment` = ?,`autoMarked` = ? WHERE `date` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DayEntity entity) {
        statement.bindString(1, entity.getDate());
        if (entity.getPlan() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getPlan());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getStatus());
        }
        if (entity.getLeaveType() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getLeaveType());
        }
        final int _tmp = entity.getProdSupport() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.getProdDeployment() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        final int _tmp_2 = entity.getAutoMarked() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
        statement.bindString(8, entity.getDate());
      }
    });
    this.__upsertionAdapterOfMonthTargetEntity = new EntityUpsertionAdapter<MonthTargetEntity>(new EntityInsertionAdapter<MonthTargetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `month_targets` (`yearMonth`,`targetDays`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MonthTargetEntity entity) {
        statement.bindString(1, entity.getYearMonth());
        statement.bindLong(2, entity.getTargetDays());
      }
    }, new EntityDeletionOrUpdateAdapter<MonthTargetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `month_targets` SET `yearMonth` = ?,`targetDays` = ? WHERE `yearMonth` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MonthTargetEntity entity) {
        statement.bindString(1, entity.getYearMonth());
        statement.bindLong(2, entity.getTargetDays());
        statement.bindString(3, entity.getYearMonth());
      }
    });
    this.__upsertionAdapterOfLeaveAllowanceEntity = new EntityUpsertionAdapter<LeaveAllowanceEntity>(new EntityInsertionAdapter<LeaveAllowanceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `leave_allowances` (`year`,`annual`,`sick`,`casual`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LeaveAllowanceEntity entity) {
        statement.bindLong(1, entity.getYear());
        statement.bindLong(2, entity.getAnnual());
        statement.bindLong(3, entity.getSick());
        statement.bindLong(4, entity.getCasual());
      }
    }, new EntityDeletionOrUpdateAdapter<LeaveAllowanceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `leave_allowances` SET `year` = ?,`annual` = ?,`sick` = ?,`casual` = ? WHERE `year` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LeaveAllowanceEntity entity) {
        statement.bindLong(1, entity.getYear());
        statement.bindLong(2, entity.getAnnual());
        statement.bindLong(3, entity.getSick());
        statement.bindLong(4, entity.getCasual());
        statement.bindLong(5, entity.getYear());
      }
    });
    this.__upsertionAdapterOfFriendEntity = new EntityUpsertionAdapter<FriendEntity>(new EntityInsertionAdapter<FriendEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `friends` (`shareId`,`name`,`company`,`importedAt`,`includesAttendance`,`driveFolderId`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FriendEntity entity) {
        statement.bindString(1, entity.getShareId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCompany());
        statement.bindLong(4, entity.getImportedAt());
        final int _tmp = entity.getIncludesAttendance() ? 1 : 0;
        statement.bindLong(5, _tmp);
        if (entity.getDriveFolderId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDriveFolderId());
        }
      }
    }, new EntityDeletionOrUpdateAdapter<FriendEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `friends` SET `shareId` = ?,`name` = ?,`company` = ?,`importedAt` = ?,`includesAttendance` = ?,`driveFolderId` = ? WHERE `shareId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FriendEntity entity) {
        statement.bindString(1, entity.getShareId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCompany());
        statement.bindLong(4, entity.getImportedAt());
        final int _tmp = entity.getIncludesAttendance() ? 1 : 0;
        statement.bindLong(5, _tmp);
        if (entity.getDriveFolderId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDriveFolderId());
        }
        statement.bindString(7, entity.getShareId());
      }
    });
    this.__upsertionAdapterOfFriendDayEntity = new EntityUpsertionAdapter<FriendDayEntity>(new EntityInsertionAdapter<FriendDayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `friend_days` (`shareId`,`date`,`plan`,`status`,`leaveType`,`prodSupport`,`prodDeployment`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FriendDayEntity entity) {
        statement.bindString(1, entity.getShareId());
        statement.bindString(2, entity.getDate());
        if (entity.getPlan() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPlan());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getStatus());
        }
        if (entity.getLeaveType() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getLeaveType());
        }
        final int _tmp = entity.getProdSupport() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final int _tmp_1 = entity.getProdDeployment() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
      }
    }, new EntityDeletionOrUpdateAdapter<FriendDayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `friend_days` SET `shareId` = ?,`date` = ?,`plan` = ?,`status` = ?,`leaveType` = ?,`prodSupport` = ?,`prodDeployment` = ? WHERE `shareId` = ? AND `date` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FriendDayEntity entity) {
        statement.bindString(1, entity.getShareId());
        statement.bindString(2, entity.getDate());
        if (entity.getPlan() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPlan());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getStatus());
        }
        if (entity.getLeaveType() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getLeaveType());
        }
        final int _tmp = entity.getProdSupport() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final int _tmp_1 = entity.getProdDeployment() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindString(8, entity.getShareId());
        statement.bindString(9, entity.getDate());
      }
    });
  }

  @Override
  public Object clearPlan(final String plan, final String start, final String end,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearPlan.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, plan);
        _argIndex = 2;
        _stmt.bindString(_argIndex, start);
        _argIndex = 3;
        _stmt.bindString(_argIndex, end);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearPlan.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteEmptyDays(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteEmptyDays.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteEmptyDays.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllDays(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllDays.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllDays.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllTargets(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllTargets.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllTargets.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllAllowances(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllAllowances.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllAllowances.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFriendDays(final String shareId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFriendDays.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, shareId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteFriendDays.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFriend(final String shareId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFriend.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, shareId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteFriend.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllFriends(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllFriends.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllFriends.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllFriendDays(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllFriendDays.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllFriendDays.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertDay(final DayEntity day, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfDayEntity.upsert(day);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertDays(final List<DayEntity> days,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfDayEntity.upsert(days);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertTarget(final MonthTargetEntity target,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfMonthTargetEntity.upsert(target);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertTargets(final List<MonthTargetEntity> targets,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfMonthTargetEntity.upsert(targets);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAllowance(final LeaveAllowanceEntity allowance,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfLeaveAllowanceEntity.upsert(allowance);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAllowances(final List<LeaveAllowanceEntity> allowances,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfLeaveAllowanceEntity.upsert(allowances);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFriend(final FriendEntity friend,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFriendEntity.upsert(friend);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFriendDays(final List<FriendDayEntity> days,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFriendDayEntity.upsert(days);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertFriends(final List<FriendEntity> friends,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfFriendEntity.upsert(friends);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DayEntity>> daysBetween(final String start, final String end) {
    final String _sql = "SELECT * FROM days WHERE date BETWEEN ? AND ? ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, start);
    _argIndex = 2;
    _statement.bindString(_argIndex, end);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"days"}, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object daysBetweenOnce(final String start, final String end,
      final Continuation<? super List<DayEntity>> $completion) {
    final String _sql = "SELECT * FROM days WHERE date BETWEEN ? AND ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, start);
    _argIndex = 2;
    _statement.bindString(_argIndex, end);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object daysIn(final List<String> dates,
      final Continuation<? super List<DayEntity>> $completion) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM days WHERE date IN (");
    final int _inputSize = dates.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : dates) {
      _statement.bindString(_argIndex, _item);
      _argIndex++;
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item_1;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item_1 = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item_1);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object day(final String date, final Continuation<? super DayEntity> $completion) {
    final String _sql = "SELECT * FROM days WHERE date = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DayEntity>() {
      @Override
      @Nullable
      public DayEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final DayEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _result = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<MonthTargetEntity> target(final String yearMonth) {
    final String _sql = "SELECT * FROM month_targets WHERE yearMonth = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, yearMonth);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"month_targets"}, new Callable<MonthTargetEntity>() {
      @Override
      @Nullable
      public MonthTargetEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYearMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "yearMonth");
          final int _cursorIndexOfTargetDays = CursorUtil.getColumnIndexOrThrow(_cursor, "targetDays");
          final MonthTargetEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpYearMonth;
            _tmpYearMonth = _cursor.getString(_cursorIndexOfYearMonth);
            final int _tmpTargetDays;
            _tmpTargetDays = _cursor.getInt(_cursorIndexOfTargetDays);
            _result = new MonthTargetEntity(_tmpYearMonth,_tmpTargetDays);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DayEntity>> allDays() {
    final String _sql = "SELECT * FROM days ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"days"}, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object allDaysOnce(final Continuation<? super List<DayEntity>> $completion) {
    final String _sql = "SELECT * FROM days ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DayEntity>> leaveDays() {
    final String _sql = "SELECT * FROM days WHERE status = 'LEAVE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"days"}, new Callable<List<DayEntity>>() {
      @Override
      @NonNull
      public List<DayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final int _cursorIndexOfAutoMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "autoMarked");
          final List<DayEntity> _result = new ArrayList<DayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            final boolean _tmpAutoMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfAutoMarked);
            _tmpAutoMarked = _tmp_2 != 0;
            _item = new DayEntity(_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment,_tmpAutoMarked);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<MonthTargetEntity>> allTargets() {
    final String _sql = "SELECT * FROM month_targets ORDER BY yearMonth";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"month_targets"}, new Callable<List<MonthTargetEntity>>() {
      @Override
      @NonNull
      public List<MonthTargetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYearMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "yearMonth");
          final int _cursorIndexOfTargetDays = CursorUtil.getColumnIndexOrThrow(_cursor, "targetDays");
          final List<MonthTargetEntity> _result = new ArrayList<MonthTargetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonthTargetEntity _item;
            final String _tmpYearMonth;
            _tmpYearMonth = _cursor.getString(_cursorIndexOfYearMonth);
            final int _tmpTargetDays;
            _tmpTargetDays = _cursor.getInt(_cursorIndexOfTargetDays);
            _item = new MonthTargetEntity(_tmpYearMonth,_tmpTargetDays);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object allTargetsOnce(final Continuation<? super List<MonthTargetEntity>> $completion) {
    final String _sql = "SELECT * FROM month_targets ORDER BY yearMonth";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MonthTargetEntity>>() {
      @Override
      @NonNull
      public List<MonthTargetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYearMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "yearMonth");
          final int _cursorIndexOfTargetDays = CursorUtil.getColumnIndexOrThrow(_cursor, "targetDays");
          final List<MonthTargetEntity> _result = new ArrayList<MonthTargetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonthTargetEntity _item;
            final String _tmpYearMonth;
            _tmpYearMonth = _cursor.getString(_cursorIndexOfYearMonth);
            final int _tmpTargetDays;
            _tmpTargetDays = _cursor.getInt(_cursorIndexOfTargetDays);
            _item = new MonthTargetEntity(_tmpYearMonth,_tmpTargetDays);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LeaveAllowanceEntity>> allowances() {
    final String _sql = "SELECT * FROM leave_allowances ORDER BY year";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"leave_allowances"}, new Callable<List<LeaveAllowanceEntity>>() {
      @Override
      @NonNull
      public List<LeaveAllowanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfAnnual = CursorUtil.getColumnIndexOrThrow(_cursor, "annual");
          final int _cursorIndexOfSick = CursorUtil.getColumnIndexOrThrow(_cursor, "sick");
          final int _cursorIndexOfCasual = CursorUtil.getColumnIndexOrThrow(_cursor, "casual");
          final List<LeaveAllowanceEntity> _result = new ArrayList<LeaveAllowanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LeaveAllowanceEntity _item;
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpAnnual;
            _tmpAnnual = _cursor.getInt(_cursorIndexOfAnnual);
            final int _tmpSick;
            _tmpSick = _cursor.getInt(_cursorIndexOfSick);
            final int _tmpCasual;
            _tmpCasual = _cursor.getInt(_cursorIndexOfCasual);
            _item = new LeaveAllowanceEntity(_tmpYear,_tmpAnnual,_tmpSick,_tmpCasual);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object allowancesOnce(final Continuation<? super List<LeaveAllowanceEntity>> $completion) {
    final String _sql = "SELECT * FROM leave_allowances ORDER BY year";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LeaveAllowanceEntity>>() {
      @Override
      @NonNull
      public List<LeaveAllowanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfAnnual = CursorUtil.getColumnIndexOrThrow(_cursor, "annual");
          final int _cursorIndexOfSick = CursorUtil.getColumnIndexOrThrow(_cursor, "sick");
          final int _cursorIndexOfCasual = CursorUtil.getColumnIndexOrThrow(_cursor, "casual");
          final List<LeaveAllowanceEntity> _result = new ArrayList<LeaveAllowanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LeaveAllowanceEntity _item;
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpAnnual;
            _tmpAnnual = _cursor.getInt(_cursorIndexOfAnnual);
            final int _tmpSick;
            _tmpSick = _cursor.getInt(_cursorIndexOfSick);
            final int _tmpCasual;
            _tmpCasual = _cursor.getInt(_cursorIndexOfCasual);
            _item = new LeaveAllowanceEntity(_tmpYear,_tmpAnnual,_tmpSick,_tmpCasual);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FriendEntity>> friends() {
    final String _sql = "SELECT * FROM friends ORDER BY name COLLATE NOCASE";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"friends"}, new Callable<List<FriendEntity>>() {
      @Override
      @NonNull
      public List<FriendEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfImportedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "importedAt");
          final int _cursorIndexOfIncludesAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "includesAttendance");
          final int _cursorIndexOfDriveFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "driveFolderId");
          final List<FriendEntity> _result = new ArrayList<FriendEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FriendEntity _item;
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final long _tmpImportedAt;
            _tmpImportedAt = _cursor.getLong(_cursorIndexOfImportedAt);
            final boolean _tmpIncludesAttendance;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIncludesAttendance);
            _tmpIncludesAttendance = _tmp != 0;
            final String _tmpDriveFolderId;
            if (_cursor.isNull(_cursorIndexOfDriveFolderId)) {
              _tmpDriveFolderId = null;
            } else {
              _tmpDriveFolderId = _cursor.getString(_cursorIndexOfDriveFolderId);
            }
            _item = new FriendEntity(_tmpShareId,_tmpName,_tmpCompany,_tmpImportedAt,_tmpIncludesAttendance,_tmpDriveFolderId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<FriendEntity> friend(final String shareId) {
    final String _sql = "SELECT * FROM friends WHERE shareId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, shareId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"friends"}, new Callable<FriendEntity>() {
      @Override
      @Nullable
      public FriendEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfImportedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "importedAt");
          final int _cursorIndexOfIncludesAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "includesAttendance");
          final int _cursorIndexOfDriveFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "driveFolderId");
          final FriendEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final long _tmpImportedAt;
            _tmpImportedAt = _cursor.getLong(_cursorIndexOfImportedAt);
            final boolean _tmpIncludesAttendance;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIncludesAttendance);
            _tmpIncludesAttendance = _tmp != 0;
            final String _tmpDriveFolderId;
            if (_cursor.isNull(_cursorIndexOfDriveFolderId)) {
              _tmpDriveFolderId = null;
            } else {
              _tmpDriveFolderId = _cursor.getString(_cursorIndexOfDriveFolderId);
            }
            _result = new FriendEntity(_tmpShareId,_tmpName,_tmpCompany,_tmpImportedAt,_tmpIncludesAttendance,_tmpDriveFolderId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object friendOnce(final String shareId,
      final Continuation<? super FriendEntity> $completion) {
    final String _sql = "SELECT * FROM friends WHERE shareId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, shareId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FriendEntity>() {
      @Override
      @Nullable
      public FriendEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfImportedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "importedAt");
          final int _cursorIndexOfIncludesAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "includesAttendance");
          final int _cursorIndexOfDriveFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "driveFolderId");
          final FriendEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final long _tmpImportedAt;
            _tmpImportedAt = _cursor.getLong(_cursorIndexOfImportedAt);
            final boolean _tmpIncludesAttendance;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIncludesAttendance);
            _tmpIncludesAttendance = _tmp != 0;
            final String _tmpDriveFolderId;
            if (_cursor.isNull(_cursorIndexOfDriveFolderId)) {
              _tmpDriveFolderId = null;
            } else {
              _tmpDriveFolderId = _cursor.getString(_cursorIndexOfDriveFolderId);
            }
            _result = new FriendEntity(_tmpShareId,_tmpName,_tmpCompany,_tmpImportedAt,_tmpIncludesAttendance,_tmpDriveFolderId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FriendDayEntity>> friendDays(final String shareId) {
    final String _sql = "SELECT * FROM friend_days WHERE shareId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, shareId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"friend_days"}, new Callable<List<FriendDayEntity>>() {
      @Override
      @NonNull
      public List<FriendDayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final List<FriendDayEntity> _result = new ArrayList<FriendDayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FriendDayEntity _item;
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            _item = new FriendDayEntity(_tmpShareId,_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object allFriendsOnce(final Continuation<? super List<FriendEntity>> $completion) {
    final String _sql = "SELECT * FROM friends";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FriendEntity>>() {
      @Override
      @NonNull
      public List<FriendEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfImportedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "importedAt");
          final int _cursorIndexOfIncludesAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "includesAttendance");
          final int _cursorIndexOfDriveFolderId = CursorUtil.getColumnIndexOrThrow(_cursor, "driveFolderId");
          final List<FriendEntity> _result = new ArrayList<FriendEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FriendEntity _item;
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final long _tmpImportedAt;
            _tmpImportedAt = _cursor.getLong(_cursorIndexOfImportedAt);
            final boolean _tmpIncludesAttendance;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIncludesAttendance);
            _tmpIncludesAttendance = _tmp != 0;
            final String _tmpDriveFolderId;
            if (_cursor.isNull(_cursorIndexOfDriveFolderId)) {
              _tmpDriveFolderId = null;
            } else {
              _tmpDriveFolderId = _cursor.getString(_cursorIndexOfDriveFolderId);
            }
            _item = new FriendEntity(_tmpShareId,_tmpName,_tmpCompany,_tmpImportedAt,_tmpIncludesAttendance,_tmpDriveFolderId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object allFriendDaysOnce(final Continuation<? super List<FriendDayEntity>> $completion) {
    final String _sql = "SELECT * FROM friend_days";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FriendDayEntity>>() {
      @Override
      @NonNull
      public List<FriendDayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfShareId = CursorUtil.getColumnIndexOrThrow(_cursor, "shareId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfPlan = CursorUtil.getColumnIndexOrThrow(_cursor, "plan");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLeaveType = CursorUtil.getColumnIndexOrThrow(_cursor, "leaveType");
          final int _cursorIndexOfProdSupport = CursorUtil.getColumnIndexOrThrow(_cursor, "prodSupport");
          final int _cursorIndexOfProdDeployment = CursorUtil.getColumnIndexOrThrow(_cursor, "prodDeployment");
          final List<FriendDayEntity> _result = new ArrayList<FriendDayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FriendDayEntity _item;
            final String _tmpShareId;
            _tmpShareId = _cursor.getString(_cursorIndexOfShareId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpPlan;
            if (_cursor.isNull(_cursorIndexOfPlan)) {
              _tmpPlan = null;
            } else {
              _tmpPlan = _cursor.getString(_cursorIndexOfPlan);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpLeaveType;
            if (_cursor.isNull(_cursorIndexOfLeaveType)) {
              _tmpLeaveType = null;
            } else {
              _tmpLeaveType = _cursor.getString(_cursorIndexOfLeaveType);
            }
            final boolean _tmpProdSupport;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfProdSupport);
            _tmpProdSupport = _tmp != 0;
            final boolean _tmpProdDeployment;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfProdDeployment);
            _tmpProdDeployment = _tmp_1 != 0;
            _item = new FriendDayEntity(_tmpShareId,_tmpDate,_tmpPlan,_tmpStatus,_tmpLeaveType,_tmpProdSupport,_tmpProdDeployment);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
