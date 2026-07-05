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
import com.tcm.casebook.data.entity.PatientFieldConfig;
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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PatientFieldConfigDao_Impl implements PatientFieldConfigDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PatientFieldConfig> __insertionAdapterOfPatientFieldConfig;

  private final EntityDeletionOrUpdateAdapter<PatientFieldConfig> __deletionAdapterOfPatientFieldConfig;

  private final EntityDeletionOrUpdateAdapter<PatientFieldConfig> __updateAdapterOfPatientFieldConfig;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public PatientFieldConfigDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPatientFieldConfig = new EntityInsertionAdapter<PatientFieldConfig>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `patient_field_config` (`id`,`fieldName`,`fieldType`,`isRequired`,`showInSummary`,`sortOrder`,`optionsJson`,`category`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PatientFieldConfig entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getFieldName());
        statement.bindString(3, entity.getFieldType());
        final int _tmp = entity.isRequired() ? 1 : 0;
        statement.bindLong(4, _tmp);
        final int _tmp_1 = entity.getShowInSummary() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
        statement.bindLong(6, entity.getSortOrder());
        statement.bindString(7, entity.getOptionsJson());
        statement.bindString(8, entity.getCategory());
      }
    };
    this.__deletionAdapterOfPatientFieldConfig = new EntityDeletionOrUpdateAdapter<PatientFieldConfig>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `patient_field_config` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PatientFieldConfig entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfPatientFieldConfig = new EntityDeletionOrUpdateAdapter<PatientFieldConfig>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `patient_field_config` SET `id` = ?,`fieldName` = ?,`fieldType` = ?,`isRequired` = ?,`showInSummary` = ?,`sortOrder` = ?,`optionsJson` = ?,`category` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PatientFieldConfig entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getFieldName());
        statement.bindString(3, entity.getFieldType());
        final int _tmp = entity.isRequired() ? 1 : 0;
        statement.bindLong(4, _tmp);
        final int _tmp_1 = entity.getShowInSummary() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
        statement.bindLong(6, entity.getSortOrder());
        statement.bindString(7, entity.getOptionsJson());
        statement.bindString(8, entity.getCategory());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM patient_field_config";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final PatientFieldConfig config,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPatientFieldConfig.insertAndReturnId(config);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final PatientFieldConfig config,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPatientFieldConfig.handle(config);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final PatientFieldConfig config,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPatientFieldConfig.handle(config);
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
  public Flow<List<PatientFieldConfig>> getAll() {
    final String _sql = "SELECT * FROM patient_field_config ORDER BY sortOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"patient_field_config"}, new Callable<List<PatientFieldConfig>>() {
      @Override
      @NonNull
      public List<PatientFieldConfig> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFieldName = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldName");
          final int _cursorIndexOfFieldType = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfOptionsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "optionsJson");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final List<PatientFieldConfig> _result = new ArrayList<PatientFieldConfig>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PatientFieldConfig _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpFieldName;
            _tmpFieldName = _cursor.getString(_cursorIndexOfFieldName);
            final String _tmpFieldType;
            _tmpFieldType = _cursor.getString(_cursorIndexOfFieldType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final String _tmpOptionsJson;
            _tmpOptionsJson = _cursor.getString(_cursorIndexOfOptionsJson);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            _item = new PatientFieldConfig(_tmpId,_tmpFieldName,_tmpFieldType,_tmpIsRequired,_tmpShowInSummary,_tmpSortOrder,_tmpOptionsJson,_tmpCategory);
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
  public Flow<List<PatientFieldConfig>> getSummaryFields() {
    final String _sql = "SELECT * FROM patient_field_config WHERE showInSummary = 1 ORDER BY sortOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"patient_field_config"}, new Callable<List<PatientFieldConfig>>() {
      @Override
      @NonNull
      public List<PatientFieldConfig> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFieldName = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldName");
          final int _cursorIndexOfFieldType = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfOptionsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "optionsJson");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final List<PatientFieldConfig> _result = new ArrayList<PatientFieldConfig>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PatientFieldConfig _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpFieldName;
            _tmpFieldName = _cursor.getString(_cursorIndexOfFieldName);
            final String _tmpFieldType;
            _tmpFieldType = _cursor.getString(_cursorIndexOfFieldType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final String _tmpOptionsJson;
            _tmpOptionsJson = _cursor.getString(_cursorIndexOfOptionsJson);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            _item = new PatientFieldConfig(_tmpId,_tmpFieldName,_tmpFieldType,_tmpIsRequired,_tmpShowInSummary,_tmpSortOrder,_tmpOptionsJson,_tmpCategory);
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
  public Object getById(final long id, final Continuation<? super PatientFieldConfig> $completion) {
    final String _sql = "SELECT * FROM patient_field_config WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PatientFieldConfig>() {
      @Override
      @Nullable
      public PatientFieldConfig call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFieldName = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldName");
          final int _cursorIndexOfFieldType = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfOptionsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "optionsJson");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final PatientFieldConfig _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpFieldName;
            _tmpFieldName = _cursor.getString(_cursorIndexOfFieldName);
            final String _tmpFieldType;
            _tmpFieldType = _cursor.getString(_cursorIndexOfFieldType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final String _tmpOptionsJson;
            _tmpOptionsJson = _cursor.getString(_cursorIndexOfOptionsJson);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            _result = new PatientFieldConfig(_tmpId,_tmpFieldName,_tmpFieldType,_tmpIsRequired,_tmpShowInSummary,_tmpSortOrder,_tmpOptionsJson,_tmpCategory);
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
