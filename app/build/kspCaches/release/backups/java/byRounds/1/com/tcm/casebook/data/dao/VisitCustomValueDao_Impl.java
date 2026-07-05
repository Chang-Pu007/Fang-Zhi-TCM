package com.tcm.casebook.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.VisitCustomValue;
import java.lang.Class;
import java.lang.Exception;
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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class VisitCustomValueDao_Impl implements VisitCustomValueDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<VisitCustomValue> __insertionAdapterOfVisitCustomValue;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByVisit;

  public VisitCustomValueDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVisitCustomValue = new EntityInsertionAdapter<VisitCustomValue>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `visit_custom_values` (`visitId`,`moduleId`,`value`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VisitCustomValue entity) {
        statement.bindLong(1, entity.getVisitId());
        statement.bindString(2, entity.getModuleId());
        statement.bindString(3, entity.getValue());
      }
    };
    this.__preparedStmtOfDeleteByVisit = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM visit_custom_values WHERE visitId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final VisitCustomValue value, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfVisitCustomValue.insertAndReturnId(value);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<VisitCustomValue> values,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfVisitCustomValue.insertAndReturnIdsList(values);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByVisit(final long visitId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByVisit.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, visitId);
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
          __preparedStmtOfDeleteByVisit.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getByVisit(final long visitId,
      final Continuation<? super List<VisitCustomValue>> $completion) {
    final String _sql = "SELECT * FROM visit_custom_values WHERE visitId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, visitId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VisitCustomValue>>() {
      @Override
      @NonNull
      public List<VisitCustomValue> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfModuleId = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleId");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final List<VisitCustomValue> _result = new ArrayList<VisitCustomValue>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VisitCustomValue _item;
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final String _tmpModuleId;
            _tmpModuleId = _cursor.getString(_cursorIndexOfModuleId);
            final String _tmpValue;
            _tmpValue = _cursor.getString(_cursorIndexOfValue);
            _item = new VisitCustomValue(_tmpVisitId,_tmpModuleId,_tmpValue);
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
