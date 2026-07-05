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
import com.tcm.casebook.data.entity.NormativePhrase;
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
public final class NormativePhraseDao_Impl implements NormativePhraseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<NormativePhrase> __insertionAdapterOfNormativePhrase;

  private final EntityDeletionOrUpdateAdapter<NormativePhrase> __deletionAdapterOfNormativePhrase;

  private final EntityDeletionOrUpdateAdapter<NormativePhrase> __updateAdapterOfNormativePhrase;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfResetAllPresets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllCustom;

  public NormativePhraseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNormativePhrase = new EntityInsertionAdapter<NormativePhrase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `normative_phrases` (`phraseId`,`triggerText`,`category`,`suggestions`,`sourceType`,`isDeleted`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NormativePhrase entity) {
        statement.bindLong(1, entity.getPhraseId());
        statement.bindString(2, entity.getTriggerText());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getSuggestions());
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
    this.__deletionAdapterOfNormativePhrase = new EntityDeletionOrUpdateAdapter<NormativePhrase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `normative_phrases` WHERE `phraseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NormativePhrase entity) {
        statement.bindLong(1, entity.getPhraseId());
      }
    };
    this.__updateAdapterOfNormativePhrase = new EntityDeletionOrUpdateAdapter<NormativePhrase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `normative_phrases` SET `phraseId` = ?,`triggerText` = ?,`category` = ?,`suggestions` = ?,`sourceType` = ?,`isDeleted` = ?,`presetId` = ?,`updatedAt` = ? WHERE `phraseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NormativePhrase entity) {
        statement.bindLong(1, entity.getPhraseId());
        statement.bindString(2, entity.getTriggerText());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getSuggestions());
        statement.bindString(5, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        if (entity.getPresetId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getPresetId());
        }
        statement.bindLong(8, entity.getUpdatedAt());
        statement.bindLong(9, entity.getPhraseId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE normative_phrases SET isDeleted = 1 WHERE phraseId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetAllPresets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE normative_phrases SET isDeleted = 0 WHERE sourceType = '预置'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM normative_phrases WHERE sourceType = '自定义'";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final NormativePhrase phrase, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfNormativePhrase.insertAndReturnId(phrase);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final NormativePhrase phrase, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfNormativePhrase.handle(phrase);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final NormativePhrase phrase, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfNormativePhrase.handle(phrase);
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
  public Flow<List<NormativePhrase>> getAll() {
    final String _sql = "SELECT * FROM normative_phrases WHERE isDeleted = 0 ORDER BY triggerText ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"normative_phrases"}, new Callable<List<NormativePhrase>>() {
      @Override
      @NonNull
      public List<NormativePhrase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPhraseId = CursorUtil.getColumnIndexOrThrow(_cursor, "phraseId");
          final int _cursorIndexOfTriggerText = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerText");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSuggestions = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestions");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<NormativePhrase> _result = new ArrayList<NormativePhrase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NormativePhrase _item;
            final long _tmpPhraseId;
            _tmpPhraseId = _cursor.getLong(_cursorIndexOfPhraseId);
            final String _tmpTriggerText;
            _tmpTriggerText = _cursor.getString(_cursorIndexOfTriggerText);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSuggestions;
            _tmpSuggestions = _cursor.getString(_cursorIndexOfSuggestions);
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
            _item = new NormativePhrase(_tmpPhraseId,_tmpTriggerText,_tmpCategory,_tmpSuggestions,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<NormativePhrase>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM normative_phrases WHERE isDeleted = 0 AND category = ? ORDER BY triggerText ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"normative_phrases"}, new Callable<List<NormativePhrase>>() {
      @Override
      @NonNull
      public List<NormativePhrase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPhraseId = CursorUtil.getColumnIndexOrThrow(_cursor, "phraseId");
          final int _cursorIndexOfTriggerText = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerText");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSuggestions = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestions");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<NormativePhrase> _result = new ArrayList<NormativePhrase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NormativePhrase _item;
            final long _tmpPhraseId;
            _tmpPhraseId = _cursor.getLong(_cursorIndexOfPhraseId);
            final String _tmpTriggerText;
            _tmpTriggerText = _cursor.getString(_cursorIndexOfTriggerText);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSuggestions;
            _tmpSuggestions = _cursor.getString(_cursorIndexOfSuggestions);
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
            _item = new NormativePhrase(_tmpPhraseId,_tmpTriggerText,_tmpCategory,_tmpSuggestions,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getByTrigger(final String triggerText,
      final Continuation<? super NormativePhrase> $completion) {
    final String _sql = "SELECT * FROM normative_phrases WHERE isDeleted = 0 AND triggerText = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, triggerText);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<NormativePhrase>() {
      @Override
      @Nullable
      public NormativePhrase call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPhraseId = CursorUtil.getColumnIndexOrThrow(_cursor, "phraseId");
          final int _cursorIndexOfTriggerText = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerText");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSuggestions = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestions");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final NormativePhrase _result;
          if (_cursor.moveToFirst()) {
            final long _tmpPhraseId;
            _tmpPhraseId = _cursor.getLong(_cursorIndexOfPhraseId);
            final String _tmpTriggerText;
            _tmpTriggerText = _cursor.getString(_cursorIndexOfTriggerText);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSuggestions;
            _tmpSuggestions = _cursor.getString(_cursorIndexOfSuggestions);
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
            _result = new NormativePhrase(_tmpPhraseId,_tmpTriggerText,_tmpCategory,_tmpSuggestions,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<NormativePhrase>> search(final String input, final int limit) {
    final String _sql = "SELECT * FROM normative_phrases WHERE isDeleted = 0 AND triggerText LIKE '%' || ? || '%' ORDER BY triggerText ASC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, input);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"normative_phrases"}, new Callable<List<NormativePhrase>>() {
      @Override
      @NonNull
      public List<NormativePhrase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPhraseId = CursorUtil.getColumnIndexOrThrow(_cursor, "phraseId");
          final int _cursorIndexOfTriggerText = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerText");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSuggestions = CursorUtil.getColumnIndexOrThrow(_cursor, "suggestions");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<NormativePhrase> _result = new ArrayList<NormativePhrase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NormativePhrase _item;
            final long _tmpPhraseId;
            _tmpPhraseId = _cursor.getLong(_cursorIndexOfPhraseId);
            final String _tmpTriggerText;
            _tmpTriggerText = _cursor.getString(_cursorIndexOfTriggerText);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSuggestions;
            _tmpSuggestions = _cursor.getString(_cursorIndexOfSuggestions);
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
            _item = new NormativePhrase(_tmpPhraseId,_tmpTriggerText,_tmpCategory,_tmpSuggestions,_tmpSourceType,_tmpIsDeleted,_tmpPresetId,_tmpUpdatedAt);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM normative_phrases";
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
