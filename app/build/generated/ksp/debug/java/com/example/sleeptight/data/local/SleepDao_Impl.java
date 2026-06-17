package com.example.sleeptight.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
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
public final class SleepDao_Impl implements SleepDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SleepSession> __insertionAdapterOfSleepSession;

  private final EntityDeletionOrUpdateAdapter<SleepSession> __deletionAdapterOfSleepSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public SleepDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSleepSession = new EntityInsertionAdapter<SleepSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `sleep_sessions` (`id`,`date`,`bedtime`,`wakeUpTime`,`durationMinutes`,`quality`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SleepSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindLong(3, entity.getBedtime());
        statement.bindLong(4, entity.getWakeUpTime());
        statement.bindLong(5, entity.getDurationMinutes());
        statement.bindString(6, entity.getQuality());
      }
    };
    this.__deletionAdapterOfSleepSession = new EntityDeletionOrUpdateAdapter<SleepSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `sleep_sessions` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SleepSession entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM sleep_sessions";
        return _query;
      }
    };
  }

  @Override
  public Object insertSession(final SleepSession session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSleepSession.insert(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSession(final SleepSession session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSleepSession.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SleepSession>> getAllSessions() {
    final String _sql = "SELECT * FROM sleep_sessions ORDER BY bedtime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"sleep_sessions"}, new Callable<List<SleepSession>>() {
      @Override
      @NonNull
      public List<SleepSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfBedtime = CursorUtil.getColumnIndexOrThrow(_cursor, "bedtime");
          final int _cursorIndexOfWakeUpTime = CursorUtil.getColumnIndexOrThrow(_cursor, "wakeUpTime");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "quality");
          final List<SleepSession> _result = new ArrayList<SleepSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SleepSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpBedtime;
            _tmpBedtime = _cursor.getLong(_cursorIndexOfBedtime);
            final long _tmpWakeUpTime;
            _tmpWakeUpTime = _cursor.getLong(_cursorIndexOfWakeUpTime);
            final long _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getLong(_cursorIndexOfDurationMinutes);
            final String _tmpQuality;
            _tmpQuality = _cursor.getString(_cursorIndexOfQuality);
            _item = new SleepSession(_tmpId,_tmpDate,_tmpBedtime,_tmpWakeUpTime,_tmpDurationMinutes,_tmpQuality);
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
  public Object getSessionByDate(final String date,
      final Continuation<? super SleepSession> $completion) {
    final String _sql = "SELECT * FROM sleep_sessions WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SleepSession>() {
      @Override
      @Nullable
      public SleepSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfBedtime = CursorUtil.getColumnIndexOrThrow(_cursor, "bedtime");
          final int _cursorIndexOfWakeUpTime = CursorUtil.getColumnIndexOrThrow(_cursor, "wakeUpTime");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "quality");
          final SleepSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpBedtime;
            _tmpBedtime = _cursor.getLong(_cursorIndexOfBedtime);
            final long _tmpWakeUpTime;
            _tmpWakeUpTime = _cursor.getLong(_cursorIndexOfWakeUpTime);
            final long _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getLong(_cursorIndexOfDurationMinutes);
            final String _tmpQuality;
            _tmpQuality = _cursor.getString(_cursorIndexOfQuality);
            _result = new SleepSession(_tmpId,_tmpDate,_tmpBedtime,_tmpWakeUpTime,_tmpDurationMinutes,_tmpQuality);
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
  public Flow<List<SleepSession>> getSessionsFrom(final long startTime) {
    final String _sql = "SELECT * FROM sleep_sessions WHERE bedtime >= ? ORDER BY bedtime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startTime);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"sleep_sessions"}, new Callable<List<SleepSession>>() {
      @Override
      @NonNull
      public List<SleepSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfBedtime = CursorUtil.getColumnIndexOrThrow(_cursor, "bedtime");
          final int _cursorIndexOfWakeUpTime = CursorUtil.getColumnIndexOrThrow(_cursor, "wakeUpTime");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "quality");
          final List<SleepSession> _result = new ArrayList<SleepSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SleepSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpBedtime;
            _tmpBedtime = _cursor.getLong(_cursorIndexOfBedtime);
            final long _tmpWakeUpTime;
            _tmpWakeUpTime = _cursor.getLong(_cursorIndexOfWakeUpTime);
            final long _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getLong(_cursorIndexOfDurationMinutes);
            final String _tmpQuality;
            _tmpQuality = _cursor.getString(_cursorIndexOfQuality);
            _item = new SleepSession(_tmpId,_tmpDate,_tmpBedtime,_tmpWakeUpTime,_tmpDurationMinutes,_tmpQuality);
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
  public Object getLastSession(final Continuation<? super SleepSession> $completion) {
    final String _sql = "SELECT * FROM sleep_sessions ORDER BY bedtime DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SleepSession>() {
      @Override
      @Nullable
      public SleepSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfBedtime = CursorUtil.getColumnIndexOrThrow(_cursor, "bedtime");
          final int _cursorIndexOfWakeUpTime = CursorUtil.getColumnIndexOrThrow(_cursor, "wakeUpTime");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "quality");
          final SleepSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpBedtime;
            _tmpBedtime = _cursor.getLong(_cursorIndexOfBedtime);
            final long _tmpWakeUpTime;
            _tmpWakeUpTime = _cursor.getLong(_cursorIndexOfWakeUpTime);
            final long _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getLong(_cursorIndexOfDurationMinutes);
            final String _tmpQuality;
            _tmpQuality = _cursor.getString(_cursorIndexOfQuality);
            _result = new SleepSession(_tmpId,_tmpDate,_tmpBedtime,_tmpWakeUpTime,_tmpDurationMinutes,_tmpQuality);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
