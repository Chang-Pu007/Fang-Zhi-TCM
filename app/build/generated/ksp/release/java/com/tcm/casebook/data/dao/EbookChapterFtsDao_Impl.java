package com.tcm.casebook.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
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
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class EbookChapterFtsDao_Impl implements EbookChapterFtsDao {
  private final RoomDatabase __db;

  public EbookChapterFtsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
  }

  @Override
  public Object search(final String query,
      final Continuation<? super List<EbookChapter>> $completion) {
    final String _sql = "SELECT ebook_chapters.* FROM ebook_chapters JOIN ebook_chapter_fts ON ebook_chapters.chapterId = ebook_chapter_fts.rowid WHERE ebook_chapter_fts MATCH ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<EbookChapter>>() {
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
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object searchByBook(final long ebookId, final String query,
      final Continuation<? super List<EbookChapter>> $completion) {
    final String _sql = "SELECT ebook_chapters.* FROM ebook_chapters JOIN ebook_chapter_fts ON ebook_chapters.chapterId = ebook_chapter_fts.rowid WHERE ebook_chapters.ebookId = ? AND ebook_chapter_fts MATCH ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, ebookId);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<EbookChapter>>() {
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
