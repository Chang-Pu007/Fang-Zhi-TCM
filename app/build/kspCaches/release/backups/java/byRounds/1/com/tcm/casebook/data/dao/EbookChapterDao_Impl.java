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
import com.tcm.casebook.data.entity.EbookChapter;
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
public final class EbookChapterDao_Impl implements EbookChapterDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<EbookChapter> __insertionAdapterOfEbookChapter;

  private final EntityDeletionOrUpdateAdapter<EbookChapter> __deletionAdapterOfEbookChapter;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByBook;

  public EbookChapterDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfEbookChapter = new EntityInsertionAdapter<EbookChapter>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ebook_chapters` (`chapterId`,`ebookId`,`parentChapterId`,`title`,`sequence`,`level`,`content`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookChapter entity) {
        statement.bindLong(1, entity.getChapterId());
        statement.bindLong(2, entity.getEbookId());
        if (entity.getParentChapterId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getParentChapterId());
        }
        statement.bindString(4, entity.getTitle());
        statement.bindLong(5, entity.getSequence());
        statement.bindLong(6, entity.getLevel());
        statement.bindString(7, entity.getContent());
      }
    };
    this.__deletionAdapterOfEbookChapter = new EntityDeletionOrUpdateAdapter<EbookChapter>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `ebook_chapters` WHERE `chapterId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookChapter entity) {
        statement.bindLong(1, entity.getChapterId());
      }
    };
    this.__preparedStmtOfDeleteByBook = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM ebook_chapters WHERE ebookId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final EbookChapter chapter, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfEbookChapter.insertAndReturnId(chapter);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<EbookChapter> chapters,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfEbookChapter.insertAndReturnIdsList(chapters);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final EbookChapter chapter, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfEbookChapter.handle(chapter);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByBook(final long ebookId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByBook.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, ebookId);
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
          __preparedStmtOfDeleteByBook.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<EbookChapter>> getByBook(final long ebookId) {
    final String _sql = "SELECT * FROM ebook_chapters WHERE ebookId = ? ORDER BY sequence ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, ebookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_chapters"}, new Callable<List<EbookChapter>>() {
      @Override
      @NonNull
      public List<EbookChapter> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfParentChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentChapterId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final List<EbookChapter> _result = new ArrayList<EbookChapter>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookChapter _item;
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final Long _tmpParentChapterId;
            if (_cursor.isNull(_cursorIndexOfParentChapterId)) {
              _tmpParentChapterId = null;
            } else {
              _tmpParentChapterId = _cursor.getLong(_cursorIndexOfParentChapterId);
            }
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            _item = new EbookChapter(_tmpChapterId,_tmpEbookId,_tmpParentChapterId,_tmpTitle,_tmpSequence,_tmpLevel,_tmpContent);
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
  public Object getById(final long id, final Continuation<? super EbookChapter> $completion) {
    final String _sql = "SELECT * FROM ebook_chapters WHERE chapterId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<EbookChapter>() {
      @Override
      @Nullable
      public EbookChapter call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfParentChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentChapterId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final EbookChapter _result;
          if (_cursor.moveToFirst()) {
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final Long _tmpParentChapterId;
            if (_cursor.isNull(_cursorIndexOfParentChapterId)) {
              _tmpParentChapterId = null;
            } else {
              _tmpParentChapterId = _cursor.getLong(_cursorIndexOfParentChapterId);
            }
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            _result = new EbookChapter(_tmpChapterId,_tmpEbookId,_tmpParentChapterId,_tmpTitle,_tmpSequence,_tmpLevel,_tmpContent);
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
  public Flow<List<EbookChapter>> searchByTitle(final long ebookId, final String keyword) {
    final String _sql = "SELECT * FROM ebook_chapters WHERE ebookId = ? AND title LIKE '%' || ? || '%' ORDER BY sequence ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, ebookId);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_chapters"}, new Callable<List<EbookChapter>>() {
      @Override
      @NonNull
      public List<EbookChapter> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfParentChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentChapterId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final List<EbookChapter> _result = new ArrayList<EbookChapter>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookChapter _item;
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final Long _tmpParentChapterId;
            if (_cursor.isNull(_cursorIndexOfParentChapterId)) {
              _tmpParentChapterId = null;
            } else {
              _tmpParentChapterId = _cursor.getLong(_cursorIndexOfParentChapterId);
            }
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            _item = new EbookChapter(_tmpChapterId,_tmpEbookId,_tmpParentChapterId,_tmpTitle,_tmpSequence,_tmpLevel,_tmpContent);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
