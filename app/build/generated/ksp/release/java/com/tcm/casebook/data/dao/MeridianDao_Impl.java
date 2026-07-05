package com.tcm.casebook.data.dao;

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
import com.tcm.casebook.data.entity.Meridian;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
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
public final class MeridianDao_Impl implements MeridianDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Meridian> __insertionAdapterOfMeridian;

  private final EntityDeletionOrUpdateAdapter<Meridian> __deletionAdapterOfMeridian;

  private final EntityDeletionOrUpdateAdapter<Meridian> __updateAdapterOfMeridian;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  private final SharedSQLiteStatement __preparedStmtOfResetAllPresets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllCustom;

  public MeridianDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMeridian = new EntityInsertionAdapter<Meridian>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `meridians` (`meridianId`,`name`,`category`,`course`,`connection`,`indications`,`sourceType`,`isDeleted`,`isMarked`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Meridian entity) {
        statement.bindLong(1, entity.getMeridianId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getCourse());
        statement.bindString(5, entity.getConnection());
        statement.bindString(6, entity.getIndications());
        statement.bindString(7, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
      }
    };
    this.__deletionAdapterOfMeridian = new EntityDeletionOrUpdateAdapter<Meridian>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `meridians` WHERE `meridianId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Meridian entity) {
        statement.bindLong(1, entity.getMeridianId());
      }
    };
    this.__updateAdapterOfMeridian = new EntityDeletionOrUpdateAdapter<Meridian>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `meridians` SET `meridianId` = ?,`name` = ?,`category` = ?,`course` = ?,`connection` = ?,`indications` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ? WHERE `meridianId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Meridian entity) {
        statement.bindLong(1, entity.getMeridianId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getCourse());
        statement.bindString(5, entity.getConnection());
        statement.bindString(6, entity.getIndications());
        statement.bindString(7, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindLong(10, entity.getMeridianId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE meridians SET isDeleted = 1 WHERE meridianId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE meridians SET isMarked = ? WHERE meridianId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetAllPresets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE meridians SET isDeleted = 0 WHERE sourceType = '预置'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM meridians WHERE sourceType = '自定义'";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Meridian meridian, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMeridian.insertAndReturnId(meridian);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Meridian meridian, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMeridian.handle(meridian);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Meridian meridian, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMeridian.handle(meridian);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDelete(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDelete.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSoftDelete.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setMarked(final long id, final boolean marked,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetMarked.acquire();
        int _argIndex = 1;
        final int _tmp = marked ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetMarked.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object resetAllPresets(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetAllPresets.acquire();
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
          __preparedStmtOfResetAllPresets.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllCustom(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllCustom.acquire();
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
          __preparedStmtOfDeleteAllCustom.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Meridian>> getAll() {
    final String _sql = "SELECT * FROM meridians WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"meridians"}, new Callable<List<Meridian>>() {
      @Override
      @NonNull
      public List<Meridian> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfCourse = CursorUtil.getColumnIndexOrThrow(_cursor, "course");
          final int _cursorIndexOfConnection = CursorUtil.getColumnIndexOrThrow(_cursor, "connection");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Meridian> _result = new ArrayList<Meridian>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Meridian _item;
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpCourse;
            _tmpCourse = _cursor.getString(_cursorIndexOfCourse);
            final String _tmpConnection;
            _tmpConnection = _cursor.getString(_cursorIndexOfConnection);
            final String _tmpIndications;
            _tmpIndications = _cursor.getString(_cursorIndexOfIndications);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            _item = new Meridian(_tmpMeridianId,_tmpName,_tmpCategory,_tmpCourse,_tmpConnection,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Flow<List<Meridian>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM meridians WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"meridians"}, new Callable<List<Meridian>>() {
      @Override
      @NonNull
      public List<Meridian> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfCourse = CursorUtil.getColumnIndexOrThrow(_cursor, "course");
          final int _cursorIndexOfConnection = CursorUtil.getColumnIndexOrThrow(_cursor, "connection");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Meridian> _result = new ArrayList<Meridian>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Meridian _item;
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpCourse;
            _tmpCourse = _cursor.getString(_cursorIndexOfCourse);
            final String _tmpConnection;
            _tmpConnection = _cursor.getString(_cursorIndexOfConnection);
            final String _tmpIndications;
            _tmpIndications = _cursor.getString(_cursorIndexOfIndications);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            _item = new Meridian(_tmpMeridianId,_tmpName,_tmpCategory,_tmpCourse,_tmpConnection,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Object getById(final long id, final Continuation<? super Meridian> $completion) {
    final String _sql = "SELECT * FROM meridians WHERE meridianId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Meridian>() {
      @Override
      @Nullable
      public Meridian call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfCourse = CursorUtil.getColumnIndexOrThrow(_cursor, "course");
          final int _cursorIndexOfConnection = CursorUtil.getColumnIndexOrThrow(_cursor, "connection");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final Meridian _result;
          if (_cursor.moveToFirst()) {
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpCourse;
            _tmpCourse = _cursor.getString(_cursorIndexOfCourse);
            final String _tmpConnection;
            _tmpConnection = _cursor.getString(_cursorIndexOfConnection);
            final String _tmpIndications;
            _tmpIndications = _cursor.getString(_cursorIndexOfIndications);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            _result = new Meridian(_tmpMeridianId,_tmpName,_tmpCategory,_tmpCourse,_tmpConnection,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM meridians";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
