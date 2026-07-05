package com.tcm.casebook.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.EbookComment;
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
public final class EbookCommentDao_Impl implements EbookCommentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<EbookComment> __insertionAdapterOfEbookComment;

  private final EntityDeletionOrUpdateAdapter<EbookComment> __deletionAdapterOfEbookComment;

  private final EntityDeletionOrUpdateAdapter<EbookComment> __updateAdapterOfEbookComment;

  public EbookCommentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfEbookComment = new EntityInsertionAdapter<EbookComment>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ebook_comments` (`commentId`,`ebookId`,`chapterId`,`content`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookComment entity) {
        statement.bindLong(1, entity.getCommentId());
        statement.bindLong(2, entity.getEbookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindString(4, entity.getContent());
        statement.bindLong(5, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfEbookComment = new EntityDeletionOrUpdateAdapter<EbookComment>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `ebook_comments` WHERE `commentId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookComment entity) {
        statement.bindLong(1, entity.getCommentId());
      }
    };
    this.__updateAdapterOfEbookComment = new EntityDeletionOrUpdateAdapter<EbookComment>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `ebook_comments` SET `commentId` = ?,`ebookId` = ?,`chapterId` = ?,`content` = ?,`createdAt` = ? WHERE `commentId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EbookComment entity) {
        statement.bindLong(1, entity.getCommentId());
        statement.bindLong(2, entity.getEbookId());
        statement.bindLong(3, entity.getChapterId());
        statement.bindString(4, entity.getContent());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindLong(6, entity.getCommentId());
      }
    };
  }

  @Override
  public Object insert(final EbookComment comment, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfEbookComment.insertAndReturnId(comment);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final EbookComment comment, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfEbookComment.handle(comment);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final EbookComment comment, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfEbookComment.handle(comment);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<EbookComment>> getByBook(final long ebookId) {
    final String _sql = "SELECT * FROM ebook_comments WHERE ebookId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, ebookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_comments"}, new Callable<List<EbookComment>>() {
      @Override
      @NonNull
      public List<EbookComment> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCommentId = CursorUtil.getColumnIndexOrThrow(_cursor, "commentId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<EbookComment> _result = new ArrayList<EbookComment>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookComment _item;
            final long _tmpCommentId;
            _tmpCommentId = _cursor.getLong(_cursorIndexOfCommentId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new EbookComment(_tmpCommentId,_tmpEbookId,_tmpChapterId,_tmpContent,_tmpCreatedAt);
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
  public Flow<List<EbookComment>> getByChapter(final long chapterId) {
    final String _sql = "SELECT * FROM ebook_comments WHERE chapterId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chapterId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ebook_comments"}, new Callable<List<EbookComment>>() {
      @Override
      @NonNull
      public List<EbookComment> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCommentId = CursorUtil.getColumnIndexOrThrow(_cursor, "commentId");
          final int _cursorIndexOfEbookId = CursorUtil.getColumnIndexOrThrow(_cursor, "ebookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<EbookComment> _result = new ArrayList<EbookComment>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EbookComment _item;
            final long _tmpCommentId;
            _tmpCommentId = _cursor.getLong(_cursorIndexOfCommentId);
            final long _tmpEbookId;
            _tmpEbookId = _cursor.getLong(_cursorIndexOfEbookId);
            final long _tmpChapterId;
            _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new EbookComment(_tmpCommentId,_tmpEbookId,_tmpChapterId,_tmpContent,_tmpCreatedAt);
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
  public Object countByChapter(final long chapterId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM ebook_comments WHERE chapterId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chapterId);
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
