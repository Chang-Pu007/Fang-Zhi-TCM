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
import com.tcm.casebook.data.entity.BookCorrection;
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
public final class BookCorrectionDao_Impl implements BookCorrectionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BookCorrection> __insertionAdapterOfBookCorrection;

  private final EntityDeletionOrUpdateAdapter<BookCorrection> __deletionAdapterOfBookCorrection;

  private final EntityDeletionOrUpdateAdapter<BookCorrection> __updateAdapterOfBookCorrection;

  public BookCorrectionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBookCorrection = new EntityInsertionAdapter<BookCorrection>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `book_corrections` (`correctionId`,`contentId`,`originalPresetText`,`userText`,`reason`,`status`,`sourceType`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookCorrection entity) {
        statement.bindLong(1, entity.getCorrectionId());
        statement.bindLong(2, entity.getContentId());
        statement.bindString(3, entity.getOriginalPresetText());
        statement.bindString(4, entity.getUserText());
        statement.bindString(5, entity.getReason());
        statement.bindString(6, entity.getStatus());
        statement.bindString(7, entity.getSourceType());
      }
    };
    this.__deletionAdapterOfBookCorrection = new EntityDeletionOrUpdateAdapter<BookCorrection>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `book_corrections` WHERE `correctionId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookCorrection entity) {
        statement.bindLong(1, entity.getCorrectionId());
      }
    };
    this.__updateAdapterOfBookCorrection = new EntityDeletionOrUpdateAdapter<BookCorrection>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `book_corrections` SET `correctionId` = ?,`contentId` = ?,`originalPresetText` = ?,`userText` = ?,`reason` = ?,`status` = ?,`sourceType` = ? WHERE `correctionId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BookCorrection entity) {
        statement.bindLong(1, entity.getCorrectionId());
        statement.bindLong(2, entity.getContentId());
        statement.bindString(3, entity.getOriginalPresetText());
        statement.bindString(4, entity.getUserText());
        statement.bindString(5, entity.getReason());
        statement.bindString(6, entity.getStatus());
        statement.bindString(7, entity.getSourceType());
        statement.bindLong(8, entity.getCorrectionId());
      }
    };
  }

  @Override
  public Object insert(final BookCorrection correction,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfBookCorrection.insertAndReturnId(correction);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final BookCorrection correction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfBookCorrection.handle(correction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final BookCorrection correction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfBookCorrection.handle(correction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BookCorrection>> getByContent(final long contentId) {
    final String _sql = "SELECT * FROM book_corrections WHERE contentId = ? ORDER BY correctionId ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, contentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"book_corrections"}, new Callable<List<BookCorrection>>() {
      @Override
      @NonNull
      public List<BookCorrection> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCorrectionId = CursorUtil.getColumnIndexOrThrow(_cursor, "correctionId");
          final int _cursorIndexOfContentId = CursorUtil.getColumnIndexOrThrow(_cursor, "contentId");
          final int _cursorIndexOfOriginalPresetText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalPresetText");
          final int _cursorIndexOfUserText = CursorUtil.getColumnIndexOrThrow(_cursor, "userText");
          final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final List<BookCorrection> _result = new ArrayList<BookCorrection>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BookCorrection _item;
            final long _tmpCorrectionId;
            _tmpCorrectionId = _cursor.getLong(_cursorIndexOfCorrectionId);
            final long _tmpContentId;
            _tmpContentId = _cursor.getLong(_cursorIndexOfContentId);
            final String _tmpOriginalPresetText;
            _tmpOriginalPresetText = _cursor.getString(_cursorIndexOfOriginalPresetText);
            final String _tmpUserText;
            _tmpUserText = _cursor.getString(_cursorIndexOfUserText);
            final String _tmpReason;
            _tmpReason = _cursor.getString(_cursorIndexOfReason);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            _item = new BookCorrection(_tmpCorrectionId,_tmpContentId,_tmpOriginalPresetText,_tmpUserText,_tmpReason,_tmpStatus,_tmpSourceType);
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
