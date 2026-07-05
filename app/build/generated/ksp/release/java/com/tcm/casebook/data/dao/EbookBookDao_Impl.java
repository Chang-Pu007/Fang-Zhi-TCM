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
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.EbookBook;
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
public final class EbookBookDao_Impl implements EbookBookDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<EbookBook> __insertionAdapterOfEbookBook;

  private final EntityDeletionOrUpdateAdapter<EbookBook> __deletionAdapterOfEbookBook;

  private final EntityDeletionOrUpdateAdapter<EbookBook> __updateAdapterOfEbookBook;

  public EbookBookDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfEbookBook = new EntityInsertionAdapter<EbookBook>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ebook_books` (`ebookId`,`title`,`author`,`coverPath`,`filePath`,`totalChapters`,`lastReadChapterId`,`lastReadPosition`,`importDate`,`sourceType`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookBook entity) {
        statement.bindLong(1, entity.getEbookId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getAuthor());
        if (entity.getCoverPath() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getCoverPath());
        }
        statement.bindString(5, entity.getFilePath());
        statement.bindLong(6, entity.getTotalChapters());
        if (entity.getLastReadChapterId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLastReadChapterId());
        }
        statement.bindLong(8, entity.getLastReadPosition());
        statement.bindLong(9, entity.getImportDate());
        statement.bindString(10, entity.getSourceType());
      }
    };
    this.__deletionAdapterOfEbookBook = new EntityDeletionOrUpdateAdapter<EbookBook>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `ebook_books` WHERE `ebookId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookBook entity) {
        statement.bindLong(1, entity.getEbookId());
      }
    };
    this.__updateAdapterOfEbookBook = new EntityDeletionOrUpdateAdapter<EbookBook>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `ebook_books` SET `ebookId` = ?,`title` = ?,`author` = ?,`coverPath` = ?,`filePath` = ?,`totalChapters` = ?,`lastReadChapterId` = ?,`lastReadPosition` = ?,`importDate` = ?,`sourceType` = ? WHERE `ebookId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookBook entity) {
        statement.bindLong(1, entity.getEbookId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getAuthor());
        if (entity.getCoverPath() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getCoverPath());
        }
        statement.bindString(5, entity.getFilePath());
        statement.bindLong(6, entity.getTotalChapters());
        if (entity.getLastReadChapterId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLastReadChapterId());
        }
        statement.bindLong(8, entity.getLastReadPosition());
        statement.bindLong(9, entity.getImportDate());
        statement.bindString(10, entity.getSourceType());
        statement.bindLong(11, entity.getEbookId());
      }
    };
  }

  @Override
  public Object insert(final EbookBook book, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfEbookBook.insertAndReturnId(book);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final EbookBook book, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfEbookBook.handle(book);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final EbookBook book, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfEbookBook.handle(book);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<EbookBook>> getAll() {
    final String _sql = "SELECT * FROM ebook_books ORDER BY importDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_books"}, new Callable<List<EbookBook>>() {
      @Override
      @NonNull
      public List<EbookBook> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfAuthor = CursorUtil.getColumnIndexOrThrow(_cursor, "author");
          final int _cursorIndexOfCoverPath = CursorUtil.getColumnIndexOrThrow(_cursor, "coverPath");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfTotalChapters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalChapters");
          final int _cursorIndexOfLastReadChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadChapterId");
          final int _cursorIndexOfLastReadPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadPosition");
          final int _cursorIndexOfImportDate = CursorUtil.getColumnIndexOrThrow(_cursor, "importDate");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final List<EbookBook> _result = new ArrayList<EbookBook>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookBook _item;
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpAuthor;
            _tmpAuthor = _cursor.getString(_cursorIndexOfAuthor);
            final String _tmpCoverPath;
            if (_cursor.isNull(_cursorIndexOfCoverPath)) {
              _tmpCoverPath = null;
            } else {
              _tmpCoverPath = _cursor.getString(_cursorIndexOfCoverPath);
            }
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final int _tmpTotalChapters;
            _tmpTotalChapters = _cursor.getInt(_cursorIndexOfTotalChapters);
            final Long _tmpLastReadChapterId;
            if (_cursor.isNull(_cursorIndexOfLastReadChapterId)) {
              _tmpLastReadChapterId = null;
            } else {
              _tmpLastReadChapterId = _cursor.getLong(_cursorIndexOfLastReadChapterId);
            }
            final int _tmpLastReadPosition;
            _tmpLastReadPosition = _cursor.getInt(_cursorIndexOfLastReadPosition);
            final long _tmpImportDate;
            _tmpImportDate = _cursor.getLong(_cursorIndexOfImportDate);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            _item = new EbookBook(_tmpEbookId,_tmpTitle,_tmpAuthor,_tmpCoverPath,_tmpFilePath,_tmpTotalChapters,_tmpLastReadChapterId,_tmpLastReadPosition,_tmpImportDate,_tmpSourceType);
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
  public Object getById(final long id, final Continuation<? super EbookBook> $completion) {
    final String _sql = "SELECT * FROM ebook_books WHERE ebookId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<EbookBook>() {
      @Override
      @Nullable
      public EbookBook call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfAuthor = CursorUtil.getColumnIndexOrThrow(_cursor, "author");
          final int _cursorIndexOfCoverPath = CursorUtil.getColumnIndexOrThrow(_cursor, "coverPath");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfTotalChapters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalChapters");
          final int _cursorIndexOfLastReadChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadChapterId");
          final int _cursorIndexOfLastReadPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadPosition");
          final int _cursorIndexOfImportDate = CursorUtil.getColumnIndexOrThrow(_cursor, "importDate");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final EbookBook _result;
          if (_cursor.moveToFirst()) {
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpAuthor;
            _tmpAuthor = _cursor.getString(_cursorIndexOfAuthor);
            final String _tmpCoverPath;
            if (_cursor.isNull(_cursorIndexOfCoverPath)) {
              _tmpCoverPath = null;
            } else {
              _tmpCoverPath = _cursor.getString(_cursorIndexOfCoverPath);
            }
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final int _tmpTotalChapters;
            _tmpTotalChapters = _cursor.getInt(_cursorIndexOfTotalChapters);
            final Long _tmpLastReadChapterId;
            if (_cursor.isNull(_cursorIndexOfLastReadChapterId)) {
              _tmpLastReadChapterId = null;
            } else {
              _tmpLastReadChapterId = _cursor.getLong(_cursorIndexOfLastReadChapterId);
            }
            final int _tmpLastReadPosition;
            _tmpLastReadPosition = _cursor.getInt(_cursorIndexOfLastReadPosition);
            final long _tmpImportDate;
            _tmpImportDate = _cursor.getLong(_cursorIndexOfImportDate);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            _result = new EbookBook(_tmpEbookId,_tmpTitle,_tmpAuthor,_tmpCoverPath,_tmpFilePath,_tmpTotalChapters,_tmpLastReadChapterId,_tmpLastReadPosition,_tmpImportDate,_tmpSourceType);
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
  public Flow<List<EbookBook>> search(final String keyword) {
    final String _sql = "SELECT * FROM ebook_books WHERE title LIKE '%' || ? || '%' OR author LIKE '%' || ? || '%' ORDER BY title ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_books"}, new Callable<List<EbookBook>>() {
      @Override
      @NonNull
      public List<EbookBook> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfAuthor = CursorUtil.getColumnIndexOrThrow(_cursor, "author");
          final int _cursorIndexOfCoverPath = CursorUtil.getColumnIndexOrThrow(_cursor, "coverPath");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfTotalChapters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalChapters");
          final int _cursorIndexOfLastReadChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadChapterId");
          final int _cursorIndexOfLastReadPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReadPosition");
          final int _cursorIndexOfImportDate = CursorUtil.getColumnIndexOrThrow(_cursor, "importDate");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final List<EbookBook> _result = new ArrayList<EbookBook>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookBook _item;
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpAuthor;
            _tmpAuthor = _cursor.getString(_cursorIndexOfAuthor);
            final String _tmpCoverPath;
            if (_cursor.isNull(_cursorIndexOfCoverPath)) {
              _tmpCoverPath = null;
            } else {
              _tmpCoverPath = _cursor.getString(_cursorIndexOfCoverPath);
            }
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final int _tmpTotalChapters;
            _tmpTotalChapters = _cursor.getInt(_cursorIndexOfTotalChapters);
            final Long _tmpLastReadChapterId;
            if (_cursor.isNull(_cursorIndexOfLastReadChapterId)) {
              _tmpLastReadChapterId = null;
            } else {
              _tmpLastReadChapterId = _cursor.getLong(_cursorIndexOfLastReadChapterId);
            }
            final int _tmpLastReadPosition;
            _tmpLastReadPosition = _cursor.getInt(_cursorIndexOfLastReadPosition);
            final long _tmpImportDate;
            _tmpImportDate = _cursor.getLong(_cursorIndexOfImportDate);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            _item = new EbookBook(_tmpEbookId,_tmpTitle,_tmpAuthor,_tmpCoverPath,_tmpFilePath,_tmpTotalChapters,_tmpLastReadChapterId,_tmpLastReadPosition,_tmpImportDate,_tmpSourceType);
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
