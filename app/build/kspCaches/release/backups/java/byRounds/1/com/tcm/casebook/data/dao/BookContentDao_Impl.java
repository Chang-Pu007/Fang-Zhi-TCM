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
import com.tcm.casebook.data.entity.BookContent;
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
public final class BookContentDao_Impl implements BookContentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BookContent> __insertionAdapterOfBookContent;

  private final EntityDeletionOrUpdateAdapter<BookContent> __deletionAdapterOfBookContent;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByChapter;

  public BookContentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBookContent = new EntityInsertionAdapter<BookContent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `book_contents` (`contentId`,`chapterId`,`sequence`,`originalText`,`annotation`,`translation`,`classicQuoteId`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookContent entity) {
        statement.bindLong(1, entity.getContentId());
        statement.bindLong(2, entity.getChapterId());
        statement.bindLong(3, entity.getSequence());
        statement.bindString(4, entity.getOriginalText());
        statement.bindString(5, entity.getAnnotation());
        statement.bindString(6, entity.getTranslation());
        if (entity.getClassicQuoteId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getClassicQuoteId());
        }
      }
    };
    this.__deletionAdapterOfBookContent = new EntityDeletionOrUpdateAdapter<BookContent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `book_contents` WHERE `contentId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookContent entity) {
        statement.bindLong(1, entity.getContentId());
      }
    };
    this.__preparedStmtOfDeleteByChapter = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM book_contents WHERE chapterId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final BookContent content, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfBookContent.insertAndReturnId(content);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<BookContent> contents,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfBookContent.insertAndReturnIdsList(contents);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final BookContent content, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfBookContent.handle(content);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByChapter(final long chapterId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByChapter.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, chapterId);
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
          __preparedStmtOfDeleteByChapter.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BookContent>> getByChapter(final long chapterId) {
    final String _sql = "SELECT * FROM book_contents WHERE chapterId = ? ORDER BY sequence ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chapterId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_contents"}, new Callable<List<BookContent>>() {
      @Override
      @NonNull
      public List<BookContent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfAnnotation = CursorUtil.getColumnIndexOrThrow(_cursor, "annotation");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfClassicQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicQuoteId");
          final List<BookContent> _result = new ArrayList<BookContent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookContent _item;
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpAnnotation;
            _tmpAnnotation = _cursor.getString(_cursorIndexOfAnnotation);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final Long _tmpClassicQuoteId;
            if (_cursor.isNull(_cursorIndexOfClassicQuoteId)) {
              _tmpClassicQuoteId = null;
            } else {
              _tmpClassicQuoteId = _cursor.getLong(_cursorIndexOfClassicQuoteId);
            }
            _item = new BookContent(_tmpContentId,_tmpChapterId,_tmpSequence,_tmpOriginalText,_tmpAnnotation,_tmpTranslation,_tmpClassicQuoteId);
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
  public Object getById(final long id, final Continuation<? super BookContent> $completion) {
    final String _sql = "SELECT * FROM book_contents WHERE contentId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BookContent>() {
      @Override
      @Nullable
      public BookContent call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfAnnotation = CursorUtil.getColumnIndexOrThrow(_cursor, "annotation");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfClassicQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicQuoteId");
          final BookContent _result;
          if (_cursor.moveToFirst()) {
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpAnnotation;
            _tmpAnnotation = _cursor.getString(_cursorIndexOfAnnotation);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final Long _tmpClassicQuoteId;
            if (_cursor.isNull(_cursorIndexOfClassicQuoteId)) {
              _tmpClassicQuoteId = null;
            } else {
              _tmpClassicQuoteId = _cursor.getLong(_cursorIndexOfClassicQuoteId);
            }
            _result = new BookContent(_tmpContentId,_tmpChapterId,_tmpSequence,_tmpOriginalText,_tmpAnnotation,_tmpTranslation,_tmpClassicQuoteId);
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
  public Flow<List<BookContent>> search(final String keyword, final int limit) {
    final String _sql = "SELECT * FROM book_contents WHERE originalText LIKE '%' || ? || '%' ORDER BY contentId ASC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_contents"}, new Callable<List<BookContent>>() {
      @Override
      @NonNull
      public List<BookContent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfAnnotation = CursorUtil.getColumnIndexOrThrow(_cursor, "annotation");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfClassicQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicQuoteId");
          final List<BookContent> _result = new ArrayList<BookContent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookContent _item;
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final int _tmpSequence;
            _tmpSequence = _cursor.getInt(_cursorIndexOfSequence);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpAnnotation;
            _tmpAnnotation = _cursor.getString(_cursorIndexOfAnnotation);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final Long _tmpClassicQuoteId;
            if (_cursor.isNull(_cursorIndexOfClassicQuoteId)) {
              _tmpClassicQuoteId = null;
            } else {
              _tmpClassicQuoteId = _cursor.getLong(_cursorIndexOfClassicQuoteId);
            }
            _item = new BookContent(_tmpContentId,_tmpChapterId,_tmpSequence,_tmpOriginalText,_tmpAnnotation,_tmpTranslation,_tmpClassicQuoteId);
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
