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
import com.tcm.casebook.data.entity.EbookNote;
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
public final class EbookNoteDao_Impl implements EbookNoteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<EbookNote> __insertionAdapterOfEbookNote;

  private final EntityDeletionOrUpdateAdapter<EbookNote> __deletionAdapterOfEbookNote;

  private final EntityDeletionOrUpdateAdapter<EbookNote> __updateAdapterOfEbookNote;

  public EbookNoteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfEbookNote = new EntityInsertionAdapter<EbookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ebook_notes` (`noteId`,`ebookId`,`chapterId`,`selectedText`,`noteContent`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookNote entity) {
        statement.bindLong(1, entity.getNoteId());
        statement.bindLong(2, entity.getEbookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindString(4, entity.getSelectedText());
        statement.bindString(5, entity.getNoteContent());
        statement.bindLong(6, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfEbookNote = new EntityDeletionOrUpdateAdapter<EbookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `ebook_notes` WHERE `noteId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookNote entity) {
        statement.bindLong(1, entity.getNoteId());
      }
    };
    this.__updateAdapterOfEbookNote = new EntityDeletionOrUpdateAdapter<EbookNote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `ebook_notes` SET `noteId` = ?,`ebookId` = ?,`chapterId` = ?,`selectedText` = ?,`noteContent` = ?,`createdAt` = ? WHERE `noteId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookNote entity) {
        statement.bindLong(1, entity.getNoteId());
        statement.bindLong(2, entity.getEbookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindString(4, entity.getSelectedText());
        statement.bindString(5, entity.getNoteContent());
        statement.bindLong(6, entity.getCreatedAt());
        statement.bindLong(7, entity.getNoteId());
      }
    };
  }

  @Override
  public Object insert(final EbookNote note, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfEbookNote.insertAndReturnId(note);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final EbookNote note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfEbookNote.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final EbookNote note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfEbookNote.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<EbookNote>> getByBook(final long ebookId) {
    final String _sql = "SELECT * FROM ebook_notes WHERE ebookId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, ebookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_notes"}, new Callable<List<EbookNote>>() {
      @Override
      @NonNull
      public List<EbookNote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfNoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "noteId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfSelectedText = CursorUtil.getColumnIndexOrThrow(_cursor, "selectedText");
          final int _cursorIndexOfNoteContent = CursorUtil.getColumnIndexOrThrow(_cursor, "noteContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<EbookNote> _result = new ArrayList<EbookNote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookNote _item;
            final long _tmpNoteId;
            _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final String _tmpSelectedText;
            _tmpSelectedText = _cursor.getString(_cursorIndexOfSelectedText);
            final String _tmpNoteContent;
            _tmpNoteContent = _cursor.getString(_cursorIndexOfNoteContent);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new EbookNote(_tmpNoteId,_tmpEbookId,_tmpChapterId,_tmpSelectedText,_tmpNoteContent,_tmpCreatedAt);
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
  public Flow<List<EbookNote>> getByChapter(final long chapterId) {
    final String _sql = "SELECT * FROM ebook_notes WHERE chapterId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chapterId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_notes"}, new Callable<List<EbookNote>>() {
      @Override
      @NonNull
      public List<EbookNote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfNoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "noteId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfSelectedText = CursorUtil.getColumnIndexOrThrow(_cursor, "selectedText");
          final int _cursorIndexOfNoteContent = CursorUtil.getColumnIndexOrThrow(_cursor, "noteContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<EbookNote> _result = new ArrayList<EbookNote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookNote _item;
            final long _tmpNoteId;
            _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final String _tmpSelectedText;
            _tmpSelectedText = _cursor.getString(_cursorIndexOfSelectedText);
            final String _tmpNoteContent;
            _tmpNoteContent = _cursor.getString(_cursorIndexOfNoteContent);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new EbookNote(_tmpNoteId,_tmpEbookId,_tmpChapterId,_tmpSelectedText,_tmpNoteContent,_tmpCreatedAt);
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
