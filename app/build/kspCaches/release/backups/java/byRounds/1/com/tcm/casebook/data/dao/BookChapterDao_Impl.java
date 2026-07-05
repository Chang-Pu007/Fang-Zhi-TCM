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
import com.tcm.casebook.data.entity.BookChapter;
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
public final class BookChapterDao_Impl implements BookChapterDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BookChapter> __insertionAdapterOfBookChapter;

  private final EntityDeletionOrUpdateAdapter<BookChapter> __deletionAdapterOfBookChapter;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByBook;

  public BookChapterDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBookChapter = new EntityInsertionAdapter<BookChapter>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `book_chapters` (`chapterId`,`bookId`,`parentChapterId`,`title`,`sequence`,`level`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookChapter entity) {
        statement.bindLong(1, entity.getChapterId());
        statement.bindLong(2, entity.getBookId());
        if (entity.getParentChapterId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getParentChapterId());
        }
        statement.bindString(4, entity.getTitle());
        statement.bindLong(5, entity.getSequence());
        statement.bindLong(6, entity.getLevel());
      }
    };
    this.__deletionAdapterOfBookChapter = new EntityDeletionOrUpdateAdapter<BookChapter>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `book_chapters` WHERE `chapterId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookChapter entity) {
        statement.bindLong(1, entity.getChapterId());
      }
    };
    this.__preparedStmtOfDeleteByBook = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM book_chapters WHERE bookId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final BookChapter chapter, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfBookChapter.insertAndReturnId(chapter);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<BookChapter> chapters,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfBookChapter.insertAndReturnIdsList(chapters);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final BookChapter chapter, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfBookChapter.handle(chapter);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByBook(final long bookId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByBook.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, bookId);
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
  public Flow<List<BookChapter>> getByBook(final long bookId) {
    final String _sql = "SELECT * FROM book_chapters WHERE bookId = ? ORDER BY sequence ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_chapters"}, new Callable<List<BookChapter>>() {
      @Override
      @NonNull
      public List<BookChapter> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfParentChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentChapterId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final List<BookChapter> _result = new ArrayList<BookChapter>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookChapter _item;
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpBookId;
            _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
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
            _item = new BookChapter(_tmpChapterId,_tmpBookId,_tmpParentChapterId,_tmpTitle,_tmpSequence,_tmpLevel);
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
  public Object getById(final long id, final Continuation<? super BookChapter> $completion) {
    final String _sql = "SELECT * FROM book_chapters WHERE chapterId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BookChapter>() {
      @Override
      @Nullable
      public BookChapter call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfParentChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentChapterId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "sequence");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final BookChapter _result;
          if (_cursor.moveToFirst()) {
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpBookId;
            _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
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
            _result = new BookChapter(_tmpChapterId,_tmpBookId,_tmpParentChapterId,_tmpTitle,_tmpSequence,_tmpLevel);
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
