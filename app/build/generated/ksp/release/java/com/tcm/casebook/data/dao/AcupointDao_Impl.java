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
import com.tcm.casebook.data.entity.Acupoint;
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
public final class AcupointDao_Impl implements AcupointDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Acupoint> __insertionAdapterOfAcupoint;

  private final EntityDeletionOrUpdateAdapter<Acupoint> __deletionAdapterOfAcupoint;

  private final EntityDeletionOrUpdateAdapter<Acupoint> __updateAdapterOfAcupoint;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  private final SharedSQLiteStatement __preparedStmtOfResetAllPresets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllCustom;

  public AcupointDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAcupoint = new EntityInsertionAdapter<Acupoint>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `acupoints` (`acupointId`,`name`,`code`,`meridianId`,`meridianName`,`category`,`subCategory`,`location`,`anatomy`,`manipulation`,`indications`,`sourceType`,`isDeleted`,`isMarked`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Acupoint entity) {
        statement.bindLong(1, entity.getAcupointId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCode());
        statement.bindLong(4, entity.getMeridianId());
        statement.bindString(5, entity.getMeridianName());
        statement.bindString(6, entity.getCategory());
        statement.bindString(7, entity.getSubCategory());
        statement.bindString(8, entity.getLocation());
        statement.bindString(9, entity.getAnatomy());
        statement.bindString(10, entity.getManipulation());
        statement.bindString(11, entity.getIndications());
        statement.bindString(12, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
      }
    };
    this.__deletionAdapterOfAcupoint = new EntityDeletionOrUpdateAdapter<Acupoint>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `acupoints` WHERE `acupointId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Acupoint entity) {
        statement.bindLong(1, entity.getAcupointId());
      }
    };
    this.__updateAdapterOfAcupoint = new EntityDeletionOrUpdateAdapter<Acupoint>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `acupoints` SET `acupointId` = ?,`name` = ?,`code` = ?,`meridianId` = ?,`meridianName` = ?,`category` = ?,`subCategory` = ?,`location` = ?,`anatomy` = ?,`manipulation` = ?,`indications` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ? WHERE `acupointId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Acupoint entity) {
        statement.bindLong(1, entity.getAcupointId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCode());
        statement.bindLong(4, entity.getMeridianId());
        statement.bindString(5, entity.getMeridianName());
        statement.bindString(6, entity.getCategory());
        statement.bindString(7, entity.getSubCategory());
        statement.bindString(8, entity.getLocation());
        statement.bindString(9, entity.getAnatomy());
        statement.bindString(10, entity.getManipulation());
        statement.bindString(11, entity.getIndications());
        statement.bindString(12, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        statement.bindLong(15, entity.getAcupointId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE acupoints SET isDeleted = 1 WHERE acupointId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE acupoints SET isMarked = ? WHERE acupointId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetAllPresets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE acupoints SET isDeleted = 0 WHERE sourceType = '预置'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM acupoints WHERE sourceType = '自定义'";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Acupoint acupoint, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfAcupoint.insertAndReturnId(acupoint);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Acupoint acupoint, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfAcupoint.handle(acupoint);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Acupoint acupoint, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfAcupoint.handle(acupoint);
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
  public Flow<List<Acupoint>> getAll() {
    final String _sql = "SELECT * FROM acupoints WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"acupoints"}, new Callable<List<Acupoint>>() {
      @Override
      @NonNull
      public List<Acupoint> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAcupointId = CursorUtil.getColumnIndexOrThrow(_cursor, "acupointId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfMeridianName = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAnatomy = CursorUtil.getColumnIndexOrThrow(_cursor, "anatomy");
          final int _cursorIndexOfManipulation = CursorUtil.getColumnIndexOrThrow(_cursor, "manipulation");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Acupoint> _result = new ArrayList<Acupoint>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Acupoint _item;
            final long _tmpAcupointId;
            _tmpAcupointId = _cursor.getLong(_cursorIndexOfAcupointId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpMeridianName;
            _tmpMeridianName = _cursor.getString(_cursorIndexOfMeridianName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpAnatomy;
            _tmpAnatomy = _cursor.getString(_cursorIndexOfAnatomy);
            final String _tmpManipulation;
            _tmpManipulation = _cursor.getString(_cursorIndexOfManipulation);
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
            _item = new Acupoint(_tmpAcupointId,_tmpName,_tmpCode,_tmpMeridianId,_tmpMeridianName,_tmpCategory,_tmpSubCategory,_tmpLocation,_tmpAnatomy,_tmpManipulation,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Flow<List<Acupoint>> getByMeridian(final long meridianId) {
    final String _sql = "SELECT * FROM acupoints WHERE isDeleted = 0 AND meridianId = ? ORDER BY acupointId ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, meridianId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"acupoints"}, new Callable<List<Acupoint>>() {
      @Override
      @NonNull
      public List<Acupoint> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAcupointId = CursorUtil.getColumnIndexOrThrow(_cursor, "acupointId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfMeridianName = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAnatomy = CursorUtil.getColumnIndexOrThrow(_cursor, "anatomy");
          final int _cursorIndexOfManipulation = CursorUtil.getColumnIndexOrThrow(_cursor, "manipulation");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Acupoint> _result = new ArrayList<Acupoint>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Acupoint _item;
            final long _tmpAcupointId;
            _tmpAcupointId = _cursor.getLong(_cursorIndexOfAcupointId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpMeridianName;
            _tmpMeridianName = _cursor.getString(_cursorIndexOfMeridianName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpAnatomy;
            _tmpAnatomy = _cursor.getString(_cursorIndexOfAnatomy);
            final String _tmpManipulation;
            _tmpManipulation = _cursor.getString(_cursorIndexOfManipulation);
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
            _item = new Acupoint(_tmpAcupointId,_tmpName,_tmpCode,_tmpMeridianId,_tmpMeridianName,_tmpCategory,_tmpSubCategory,_tmpLocation,_tmpAnatomy,_tmpManipulation,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Flow<List<Acupoint>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM acupoints WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"acupoints"}, new Callable<List<Acupoint>>() {
      @Override
      @NonNull
      public List<Acupoint> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAcupointId = CursorUtil.getColumnIndexOrThrow(_cursor, "acupointId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfMeridianName = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAnatomy = CursorUtil.getColumnIndexOrThrow(_cursor, "anatomy");
          final int _cursorIndexOfManipulation = CursorUtil.getColumnIndexOrThrow(_cursor, "manipulation");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Acupoint> _result = new ArrayList<Acupoint>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Acupoint _item;
            final long _tmpAcupointId;
            _tmpAcupointId = _cursor.getLong(_cursorIndexOfAcupointId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpMeridianName;
            _tmpMeridianName = _cursor.getString(_cursorIndexOfMeridianName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpAnatomy;
            _tmpAnatomy = _cursor.getString(_cursorIndexOfAnatomy);
            final String _tmpManipulation;
            _tmpManipulation = _cursor.getString(_cursorIndexOfManipulation);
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
            _item = new Acupoint(_tmpAcupointId,_tmpName,_tmpCode,_tmpMeridianId,_tmpMeridianName,_tmpCategory,_tmpSubCategory,_tmpLocation,_tmpAnatomy,_tmpManipulation,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Flow<List<Acupoint>> getBySubCategory(final String subCategory) {
    final String _sql = "SELECT * FROM acupoints WHERE isDeleted = 0 AND subCategory = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, subCategory);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"acupoints"}, new Callable<List<Acupoint>>() {
      @Override
      @NonNull
      public List<Acupoint> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAcupointId = CursorUtil.getColumnIndexOrThrow(_cursor, "acupointId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfMeridianName = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAnatomy = CursorUtil.getColumnIndexOrThrow(_cursor, "anatomy");
          final int _cursorIndexOfManipulation = CursorUtil.getColumnIndexOrThrow(_cursor, "manipulation");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final List<Acupoint> _result = new ArrayList<Acupoint>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Acupoint _item;
            final long _tmpAcupointId;
            _tmpAcupointId = _cursor.getLong(_cursorIndexOfAcupointId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpMeridianName;
            _tmpMeridianName = _cursor.getString(_cursorIndexOfMeridianName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpAnatomy;
            _tmpAnatomy = _cursor.getString(_cursorIndexOfAnatomy);
            final String _tmpManipulation;
            _tmpManipulation = _cursor.getString(_cursorIndexOfManipulation);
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
            _item = new Acupoint(_tmpAcupointId,_tmpName,_tmpCode,_tmpMeridianId,_tmpMeridianName,_tmpCategory,_tmpSubCategory,_tmpLocation,_tmpAnatomy,_tmpManipulation,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
  public Object getById(final long id, final Continuation<? super Acupoint> $completion) {
    final String _sql = "SELECT * FROM acupoints WHERE acupointId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Acupoint>() {
      @Override
      @Nullable
      public Acupoint call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAcupointId = CursorUtil.getColumnIndexOrThrow(_cursor, "acupointId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMeridianId = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianId");
          final int _cursorIndexOfMeridianName = CursorUtil.getColumnIndexOrThrow(_cursor, "meridianName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAnatomy = CursorUtil.getColumnIndexOrThrow(_cursor, "anatomy");
          final int _cursorIndexOfManipulation = CursorUtil.getColumnIndexOrThrow(_cursor, "manipulation");
          final int _cursorIndexOfIndications = CursorUtil.getColumnIndexOrThrow(_cursor, "indications");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final Acupoint _result;
          if (_cursor.moveToFirst()) {
            final long _tmpAcupointId;
            _tmpAcupointId = _cursor.getLong(_cursorIndexOfAcupointId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final long _tmpMeridianId;
            _tmpMeridianId = _cursor.getLong(_cursorIndexOfMeridianId);
            final String _tmpMeridianName;
            _tmpMeridianName = _cursor.getString(_cursorIndexOfMeridianName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpAnatomy;
            _tmpAnatomy = _cursor.getString(_cursorIndexOfAnatomy);
            final String _tmpManipulation;
            _tmpManipulation = _cursor.getString(_cursorIndexOfManipulation);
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
            _result = new Acupoint(_tmpAcupointId,_tmpName,_tmpCode,_tmpMeridianId,_tmpMeridianName,_tmpCategory,_tmpSubCategory,_tmpLocation,_tmpAnatomy,_tmpManipulation,_tmpIndications,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked);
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
    final String _sql = "SELECT COUNT(*) FROM acupoints";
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
