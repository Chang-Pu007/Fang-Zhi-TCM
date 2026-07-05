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
import com.tcm.casebook.data.entity.TermDictionary;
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
public final class TermDictionaryDao_Impl implements TermDictionaryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TermDictionary> __insertionAdapterOfTermDictionary;

  private final EntityDeletionOrUpdateAdapter<TermDictionary> __deletionAdapterOfTermDictionary;

  private final EntityDeletionOrUpdateAdapter<TermDictionary> __updateAdapterOfTermDictionary;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  public TermDictionaryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTermDictionary = new EntityInsertionAdapter<TermDictionary>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `term_dictionary` (`termId`,`colloquial`,`standard`,`category`,`sourceType`,`isDeleted`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TermDictionary entity) {
        statement.bindLong(1, entity.getTermId());
        statement.bindString(2, entity.getColloquial());
        statement.bindString(3, entity.getStandard());
        statement.bindString(4, entity.getCategory());
        statement.bindString(5, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        if (entity.getPresetId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getPresetId());
        }
        statement.bindLong(8, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfTermDictionary = new EntityDeletionOrUpdateAdapter<TermDictionary>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `term_dictionary` WHERE `termId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TermDictionary entity) {
        statement.bindLong(1, entity.getTermId());
      }
    };
    this.__updateAdapterOfTermDictionary = new EntityDeletionOrUpdateAdapter<TermDictionary>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `term_dictionary` SET `termId` = ?,`colloquial` = ?,`standard` = ?,`category` = ?,`sourceType` = ?,`isDeleted` = ?,`presetId` = ?,`updatedAt` = ? WHERE `termId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TermDictionary entity) {
        statement.bindLong(1, entity.getTermId());
        statement.bindString(2, entity.getColloquial());
        statement.bindString(3, entity.getStandard());
        statement.bindString(4, entity.getCategory());
        statement.bindString(5, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        if (entity.getPresetId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getPresetId());
        }
        statement.bindLong(8, entity.getUpdatedAt());
        statement.bindLong(9, entity.getTermId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE term_dictionary SET isDeleted = 1 WHERE termId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final TermDictionary term, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTermDictionary.insertAndReturnId(term);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final TermDictionary term, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTermDictionary.handle(term);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final TermDictionary term, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTermDictionary.handle(term);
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
  public Flow<List<TermDictionary>> getAll() {
    final String _sql = "SELECT * FROM term_dictionary WHERE isDeleted = 0 ORDER BY category ASC, colloquial ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"term_dictionary"}, new Callable<List<TermDictionary>>() {
      @Override
      @NonNull
      public List<TermDictionary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTermId = CursorUtil.getColumnIndexOrThrow(_cursor, "termId");
          final int _cursorIndexOfColloquial = CursorUtil.getColumnIndexOrThrow(_cursor, "colloquial");
          final int _cursorIndexOfStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "standard");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TermDictionary> _result = new ArrayList<TermDictionary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TermDictionary _item;
            final long _tmpTermId;
            _tmpTermId = _cursor.getLong(_cursorIndexOfTermId);
            final String _tmpColloquial;
            _tmpColloquial = _cursor.getString(_cursorIndexOfColloquial);
            final String _tmpStandard;
            _tmpStandard = _cursor.getString(_cursorIndexOfStandard);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TermDictionary(_tmpTermId,_tmpColloquial,_tmpStandard,_tmpCategory,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<TermDictionary>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM term_dictionary WHERE isDeleted = 0 AND category = ? ORDER BY colloquial ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"term_dictionary"}, new Callable<List<TermDictionary>>() {
      @Override
      @NonNull
      public List<TermDictionary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTermId = CursorUtil.getColumnIndexOrThrow(_cursor, "termId");
          final int _cursorIndexOfColloquial = CursorUtil.getColumnIndexOrThrow(_cursor, "colloquial");
          final int _cursorIndexOfStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "standard");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TermDictionary> _result = new ArrayList<TermDictionary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TermDictionary _item;
            final long _tmpTermId;
            _tmpTermId = _cursor.getLong(_cursorIndexOfTermId);
            final String _tmpColloquial;
            _tmpColloquial = _cursor.getString(_cursorIndexOfColloquial);
            final String _tmpStandard;
            _tmpStandard = _cursor.getString(_cursorIndexOfStandard);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TermDictionary(_tmpTermId,_tmpColloquial,_tmpStandard,_tmpCategory,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<TermDictionary>> search(final String keyword) {
    final String _sql = "SELECT * FROM term_dictionary WHERE isDeleted = 0 AND (colloquial LIKE '%' || ? || '%' OR standard LIKE '%' || ? || '%') ORDER BY colloquial ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"term_dictionary"}, new Callable<List<TermDictionary>>() {
      @Override
      @NonNull
      public List<TermDictionary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTermId = CursorUtil.getColumnIndexOrThrow(_cursor, "termId");
          final int _cursorIndexOfColloquial = CursorUtil.getColumnIndexOrThrow(_cursor, "colloquial");
          final int _cursorIndexOfStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "standard");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TermDictionary> _result = new ArrayList<TermDictionary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TermDictionary _item;
            final long _tmpTermId;
            _tmpTermId = _cursor.getLong(_cursorIndexOfTermId);
            final String _tmpColloquial;
            _tmpColloquial = _cursor.getString(_cursorIndexOfColloquial);
            final String _tmpStandard;
            _tmpStandard = _cursor.getString(_cursorIndexOfStandard);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new TermDictionary(_tmpTermId,_tmpColloquial,_tmpStandard,_tmpCategory,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super TermDictionary> $completion) {
    final String _sql = "SELECT * FROM term_dictionary WHERE termId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TermDictionary>() {
      @Override
      @Nullable
      public TermDictionary call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTermId = CursorUtil.getColumnIndexOrThrow(_cursor, "termId");
          final int _cursorIndexOfColloquial = CursorUtil.getColumnIndexOrThrow(_cursor, "colloquial");
          final int _cursorIndexOfStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "standard");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final TermDictionary _result;
          if (_cursor.moveToFirst()) {
            final long _tmpTermId;
            _tmpTermId = _cursor.getLong(_cursorIndexOfTermId);
            final String _tmpColloquial;
            _tmpColloquial = _cursor.getString(_cursorIndexOfColloquial);
            final String _tmpStandard;
            _tmpStandard = _cursor.getString(_cursorIndexOfStandard);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new TermDictionary(_tmpTermId,_tmpColloquial,_tmpStandard,_tmpCategory,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
