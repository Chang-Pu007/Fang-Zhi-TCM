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
import com.tcm.casebook.data.entity.CustomGroup;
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
public final class CustomGroupDao_Impl implements CustomGroupDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CustomGroup> __insertionAdapterOfCustomGroup;

  private final EntityDeletionOrUpdateAdapter<CustomGroup> __deletionAdapterOfCustomGroup;

  private final EntityDeletionOrUpdateAdapter<CustomGroup> __updateAdapterOfCustomGroup;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByTemplate;

  public CustomGroupDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCustomGroup = new EntityInsertionAdapter<CustomGroup>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `custom_groups` (`groupId`,`templateId`,`moduleId`,`name`,`hint`,`sort`,`inputType`,`isRequired`,`showInSummary`,`fieldsJson`,`sourceType`,`isDeleted`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomGroup entity) {
        statement.bindLong(1, entity.getGroupId());
        if (entity.getTemplateId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getTemplateId());
        }
        statement.bindString(3, entity.getModuleId());
        statement.bindString(4, entity.getName());
        statement.bindString(5, entity.getHint());
        statement.bindLong(6, entity.getSort());
        statement.bindString(7, entity.getInputType());
        final int _tmp = entity.isRequired() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.getShowInSummary() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindString(10, entity.getFieldsJson());
        statement.bindString(11, entity.getSourceType());
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(12, _tmp_2);
        statement.bindLong(13, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfCustomGroup = new EntityDeletionOrUpdateAdapter<CustomGroup>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `custom_groups` WHERE `groupId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomGroup entity) {
        statement.bindLong(1, entity.getGroupId());
      }
    };
    this.__updateAdapterOfCustomGroup = new EntityDeletionOrUpdateAdapter<CustomGroup>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `custom_groups` SET `groupId` = ?,`templateId` = ?,`moduleId` = ?,`name` = ?,`hint` = ?,`sort` = ?,`inputType` = ?,`isRequired` = ?,`showInSummary` = ?,`fieldsJson` = ?,`sourceType` = ?,`isDeleted` = ?,`updatedAt` = ? WHERE `groupId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomGroup entity) {
        statement.bindLong(1, entity.getGroupId());
        if (entity.getTemplateId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getTemplateId());
        }
        statement.bindString(3, entity.getModuleId());
        statement.bindString(4, entity.getName());
        statement.bindString(5, entity.getHint());
        statement.bindLong(6, entity.getSort());
        statement.bindString(7, entity.getInputType());
        final int _tmp = entity.isRequired() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.getShowInSummary() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindString(10, entity.getFieldsJson());
        statement.bindString(11, entity.getSourceType());
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(12, _tmp_2);
        statement.bindLong(13, entity.getUpdatedAt());
        statement.bindLong(14, entity.getGroupId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE custom_groups SET isDeleted = 1 WHERE groupId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteByTemplate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM custom_groups WHERE templateId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final CustomGroup group, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCustomGroup.insertAndReturnId(group);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<CustomGroup> groups,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfCustomGroup.insertAndReturnIdsList(groups);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final CustomGroup group, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfCustomGroup.handle(group);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final CustomGroup group, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCustomGroup.handle(group);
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
  public Object deleteByTemplate(final long templateId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByTemplate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, templateId);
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
          __preparedStmtOfDeleteByTemplate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CustomGroup>> getAll() {
    final String _sql = "SELECT * FROM custom_groups WHERE isDeleted = 0 ORDER BY sort ASC, groupId ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"custom_groups"}, new Callable<List<CustomGroup>>() {
      @Override
      @NonNull
      public List<CustomGroup> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfGroupId = CursorUtil.getColumnIndexOrThrow(_cursor, "groupId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfModuleId = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfHint = CursorUtil.getColumnIndexOrThrow(_cursor, "hint");
          final int _cursorIndexOfSort = CursorUtil.getColumnIndexOrThrow(_cursor, "sort");
          final int _cursorIndexOfInputType = CursorUtil.getColumnIndexOrThrow(_cursor, "inputType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfFieldsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldsJson");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CustomGroup> _result = new ArrayList<CustomGroup>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomGroup _item;
            final long _tmpGroupId;
            _tmpGroupId = _cursor.getLong(_cursorIndexOfGroupId);
            final Long _tmpTemplateId;
            if (_cursor.isNull(_cursorIndexOfTemplateId)) {
              _tmpTemplateId = null;
            } else {
              _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            }
            final String _tmpModuleId;
            _tmpModuleId = _cursor.getString(_cursorIndexOfModuleId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpHint;
            _tmpHint = _cursor.getString(_cursorIndexOfHint);
            final int _tmpSort;
            _tmpSort = _cursor.getInt(_cursorIndexOfSort);
            final String _tmpInputType;
            _tmpInputType = _cursor.getString(_cursorIndexOfInputType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final String _tmpFieldsJson;
            _tmpFieldsJson = _cursor.getString(_cursorIndexOfFieldsJson);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CustomGroup(_tmpGroupId,_tmpTemplateId,_tmpModuleId,_tmpName,_tmpHint,_tmpSort,_tmpInputType,_tmpIsRequired,_tmpShowInSummary,_tmpFieldsJson,_tmpSourceType,_tmpIsDeleted,_tmpUpdatedAt);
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
  public Object getByTemplateSync(final Long templateId,
      final Continuation<? super List<CustomGroup>> $completion) {
    final String _sql = "SELECT * FROM custom_groups WHERE isDeleted = 0 AND (templateId = ? OR templateId IS NULL) ORDER BY sort ASC, groupId ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (templateId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindLong(_argIndex, templateId);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CustomGroup>>() {
      @Override
      @NonNull
      public List<CustomGroup> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfGroupId = CursorUtil.getColumnIndexOrThrow(_cursor, "groupId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfModuleId = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfHint = CursorUtil.getColumnIndexOrThrow(_cursor, "hint");
          final int _cursorIndexOfSort = CursorUtil.getColumnIndexOrThrow(_cursor, "sort");
          final int _cursorIndexOfInputType = CursorUtil.getColumnIndexOrThrow(_cursor, "inputType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfFieldsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldsJson");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CustomGroup> _result = new ArrayList<CustomGroup>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomGroup _item;
            final long _tmpGroupId;
            _tmpGroupId = _cursor.getLong(_cursorIndexOfGroupId);
            final Long _tmpTemplateId;
            if (_cursor.isNull(_cursorIndexOfTemplateId)) {
              _tmpTemplateId = null;
            } else {
              _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            }
            final String _tmpModuleId;
            _tmpModuleId = _cursor.getString(_cursorIndexOfModuleId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpHint;
            _tmpHint = _cursor.getString(_cursorIndexOfHint);
            final int _tmpSort;
            _tmpSort = _cursor.getInt(_cursorIndexOfSort);
            final String _tmpInputType;
            _tmpInputType = _cursor.getString(_cursorIndexOfInputType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final String _tmpFieldsJson;
            _tmpFieldsJson = _cursor.getString(_cursorIndexOfFieldsJson);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CustomGroup(_tmpGroupId,_tmpTemplateId,_tmpModuleId,_tmpName,_tmpHint,_tmpSort,_tmpInputType,_tmpIsRequired,_tmpShowInSummary,_tmpFieldsJson,_tmpSourceType,_tmpIsDeleted,_tmpUpdatedAt);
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
  public Flow<List<CustomGroup>> getByTemplate(final long templateId) {
    final String _sql = "SELECT * FROM custom_groups WHERE isDeleted = 0 AND templateId = ? ORDER BY sort ASC, groupId ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, templateId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"custom_groups"}, new Callable<List<CustomGroup>>() {
      @Override
      @NonNull
      public List<CustomGroup> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfGroupId = CursorUtil.getColumnIndexOrThrow(_cursor, "groupId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfModuleId = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfHint = CursorUtil.getColumnIndexOrThrow(_cursor, "hint");
          final int _cursorIndexOfSort = CursorUtil.getColumnIndexOrThrow(_cursor, "sort");
          final int _cursorIndexOfInputType = CursorUtil.getColumnIndexOrThrow(_cursor, "inputType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfFieldsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldsJson");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CustomGroup> _result = new ArrayList<CustomGroup>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomGroup _item;
            final long _tmpGroupId;
            _tmpGroupId = _cursor.getLong(_cursorIndexOfGroupId);
            final Long _tmpTemplateId;
            if (_cursor.isNull(_cursorIndexOfTemplateId)) {
              _tmpTemplateId = null;
            } else {
              _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            }
            final String _tmpModuleId;
            _tmpModuleId = _cursor.getString(_cursorIndexOfModuleId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpHint;
            _tmpHint = _cursor.getString(_cursorIndexOfHint);
            final int _tmpSort;
            _tmpSort = _cursor.getInt(_cursorIndexOfSort);
            final String _tmpInputType;
            _tmpInputType = _cursor.getString(_cursorIndexOfInputType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final String _tmpFieldsJson;
            _tmpFieldsJson = _cursor.getString(_cursorIndexOfFieldsJson);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CustomGroup(_tmpGroupId,_tmpTemplateId,_tmpModuleId,_tmpName,_tmpHint,_tmpSort,_tmpInputType,_tmpIsRequired,_tmpShowInSummary,_tmpFieldsJson,_tmpSourceType,_tmpIsDeleted,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super CustomGroup> $completion) {
    final String _sql = "SELECT * FROM custom_groups WHERE groupId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomGroup>() {
      @Override
      @Nullable
      public CustomGroup call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfGroupId = CursorUtil.getColumnIndexOrThrow(_cursor, "groupId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfModuleId = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfHint = CursorUtil.getColumnIndexOrThrow(_cursor, "hint");
          final int _cursorIndexOfSort = CursorUtil.getColumnIndexOrThrow(_cursor, "sort");
          final int _cursorIndexOfInputType = CursorUtil.getColumnIndexOrThrow(_cursor, "inputType");
          final int _cursorIndexOfIsRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "isRequired");
          final int _cursorIndexOfShowInSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "showInSummary");
          final int _cursorIndexOfFieldsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldsJson");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final CustomGroup _result;
          if (_cursor.moveToFirst()) {
            final long _tmpGroupId;
            _tmpGroupId = _cursor.getLong(_cursorIndexOfGroupId);
            final Long _tmpTemplateId;
            if (_cursor.isNull(_cursorIndexOfTemplateId)) {
              _tmpTemplateId = null;
            } else {
              _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            }
            final String _tmpModuleId;
            _tmpModuleId = _cursor.getString(_cursorIndexOfModuleId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpHint;
            _tmpHint = _cursor.getString(_cursorIndexOfHint);
            final int _tmpSort;
            _tmpSort = _cursor.getInt(_cursorIndexOfSort);
            final String _tmpInputType;
            _tmpInputType = _cursor.getString(_cursorIndexOfInputType);
            final boolean _tmpIsRequired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRequired);
            _tmpIsRequired = _tmp != 0;
            final boolean _tmpShowInSummary;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfShowInSummary);
            _tmpShowInSummary = _tmp_1 != 0;
            final String _tmpFieldsJson;
            _tmpFieldsJson = _cursor.getString(_cursorIndexOfFieldsJson);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new CustomGroup(_tmpGroupId,_tmpTemplateId,_tmpModuleId,_tmpName,_tmpHint,_tmpSort,_tmpInputType,_tmpIsRequired,_tmpShowInSummary,_tmpFieldsJson,_tmpSourceType,_tmpIsDeleted,_tmpUpdatedAt);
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
