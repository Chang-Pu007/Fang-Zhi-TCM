package com.tcm.casebook.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.BookNote;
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
public final class BookNoteDao_Impl implements BookNoteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BookNote> __insertionAdapterOfBookNote;

  private final EntityDeletionOrUpdateAdapter<BookNote> __deletionAdapterOfBookNote;

  private final EntityDeletionOrUpdateAdapter<BookNote> __updateAdapterOfBookNote;

  public BookNoteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBookNote = new EntityInsertionAdapter<BookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `book_notes` (`noteId`,`bookId`,`chapterId`,`contentId`,`anchorText`,`noteText`,`highlightColor`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookNote entity) {
        statement.bindLong(1, entity.getNoteId());
        statement.bindLong(2, entity.getBookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindLong(4, entity.getContentId());
        statement.bindString(5, entity.getAnchorText());
        statement.bindString(6, entity.getNoteText());
        statement.bindString(7, entity.getHighlightColor());
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfBookNote = new EntityDeletionOrUpdateAdapter<BookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `book_notes` WHERE `noteId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookNote entity) {
        statement.bindLong(1, entity.getNoteId());
      }
    };
    this.__updateAdapterOfBookNote = new EntityDeletionOrUpdateAdapter<BookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `book_notes` SET `noteId` = ?,`bookId` = ?,`chapterId` = ?,`contentId` = ?,`anchorText` = ?,`noteText` = ?,`highlightColor` = ?,`createdAt` = ? WHERE `noteId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookNote entity) {
        statement.bindLong(1, entity.getNoteId());
        statement.bindLong(2, entity.getBookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindLong(4, entity.getContentId());
        statement.bindString(5, entity.getAnchorText());
        statement.bindString(6, entity.getNoteText());
        statement.bindString(7, entity.getHighlightColor());
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getNoteId());
      }
    };
  }

  @Override
  public Object insert(final BookNote note, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfBookNote.insertAndReturnId(note);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final BookNote note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfBookNote.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final BookNote note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfBookNote.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BookNote>> getByBook(final long bookId) {
    final String _sql = "SELECT * FROM book_notes WHERE bookId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_notes"}, new Callable<List<BookNote>>() {
      @Override
      @NonNull
      public List<BookNote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfNoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "noteId");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfAnchorText = CursorUtil.getColumnIndexOrThrow(_cursor, "anchorText");
          final int _cursorIndexOfNoteText = CursorUtil.getColumnIndexOrThrow(_cursor, "noteText");
          final int _cursorIndexOfHighlightColor = CursorUtil.getColumnIndexOrThrow(_cursor, "highlightColor");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<BookNote> _result = new ArrayList<BookNote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookNote _item;
            final long _tmpNoteId;
            _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
            final long _tmpBookId;
            _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final String _tmpAnchorText;
            _tmpAnchorText = _cursor.getString(_cursorIndexOfAnchorText);
            final String _tmpNoteText;
            _tmpNoteText = _cursor.getString(_cursorIndexOfNoteText);
            final String _tmpHighlightColor;
            _tmpHighlightColor = _cursor.getString(_cursorIndexOfHighlightColor);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new BookNote(_tmpNoteId,_tmpBookId,_tmpChapterId,_tmpContentId,_tmpAnchorText,_tmpNoteText,_tmpHighlightColor,_tmpCreatedAt);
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
  public Flow<List<BookNote>> getByContent(final long contentId) {
    final String _sql = "SELECT * FROM book_notes WHERE contentId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, contentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_notes"}, new Callable<List<BookNote>>() {
      @Override
      @NonNull
      public List<BookNote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfNoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "noteId");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfAnchorText = CursorUtil.getColumnIndexOrThrow(_cursor, "anchorText");
          final int _cursorIndexOfNoteText = CursorUtil.getColumnIndexOrThrow(_cursor, "noteText");
          final int _cursorIndexOfHighlightColor = CursorUtil.getColumnIndexOrThrow(_cursor, "highlightColor");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<BookNote> _result = new ArrayList<BookNote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookNote _item;
            final long _tmpNoteId;
            _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
            final long _tmpBookId;
            _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final String _tmpAnchorText;
            _tmpAnchorText = _cursor.getString(_cursorIndexOfAnchorText);
            final String _tmpNoteText;
            _tmpNoteText = _cursor.getString(_cursorIndexOfNoteText);
            final String _tmpHighlightColor;
            _tmpHighlightColor = _cursor.getString(_cursorIndexOfHighlightColor);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new BookNote(_tmpNoteId,_tmpBookId,_tmpChapterId,_tmpContentId,_tmpAnchorText,_tmpNoteText,_tmpHighlightColor,_tmpCreatedAt);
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
