package com.tcm.casebook.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.TonguePhotoAnnotation;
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
public final class TonguePhotoAnnotationDao_Impl implements TonguePhotoAnnotationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TonguePhotoAnnotation> __insertionAdapterOfTonguePhotoAnnotation;

  private final EntityDeletionOrUpdateAdapter<TonguePhotoAnnotation> __deletionAdapterOfTonguePhotoAnnotation;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByImage;

  public TonguePhotoAnnotationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTonguePhotoAnnotation = new EntityInsertionAdapter<TonguePhotoAnnotation>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tongue_photo_annotations` (`annotationId`,`imageId`,`type`,`x`,`y`,`endX`,`endY`,`radius`,`text`,`color`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TonguePhotoAnnotation entity) {
        statement.bindLong(1, entity.getAnnotationId());
        statement.bindLong(2, entity.getImageId());
        statement.bindString(3, entity.getType());
        statement.bindDouble(4, entity.getX());
        statement.bindDouble(5, entity.getY());
        statement.bindDouble(6, entity.getEndX());
        statement.bindDouble(7, entity.getEndY());
        statement.bindDouble(8, entity.getRadius());
        statement.bindString(9, entity.getText());
        statement.bindString(10, entity.getColor());
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfTonguePhotoAnnotation = new EntityDeletionOrUpdateAdapter<TonguePhotoAnnotation>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tongue_photo_annotations` WHERE `annotationId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TonguePhotoAnnotation entity) {
        statement.bindLong(1, entity.getAnnotationId());
      }
    };
    this.__preparedStmtOfDeleteByImage = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM tongue_photo_annotations WHERE imageId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final TonguePhotoAnnotation annotation,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTonguePhotoAnnotation.insertAndReturnId(annotation);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<TonguePhotoAnnotation> annotations,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfTonguePhotoAnnotation.insertAndReturnIdsList(annotations);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final TonguePhotoAnnotation annotation,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTonguePhotoAnnotation.handle(annotation);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByImage(final long imageId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByImage.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, imageId);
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
          __preparedStmtOfDeleteByImage.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TonguePhotoAnnotation>> getByImage(final long imageId) {
    final String _sql = "SELECT * FROM tongue_photo_annotations WHERE imageId = ? ORDER BY createdAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, imageId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tongue_photo_annotations"}, new Callable<List<TonguePhotoAnnotation>>() {
      @Override
      @NonNull
      public List<TonguePhotoAnnotation> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAnnotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "annotationId");
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfX = CursorUtil.getColumnIndexOrThrow(_cursor, "x");
          final int _cursorIndexOfY = CursorUtil.getColumnIndexOrThrow(_cursor, "y");
          final int _cursorIndexOfEndX = CursorUtil.getColumnIndexOrThrow(_cursor, "endX");
          final int _cursorIndexOfEndY = CursorUtil.getColumnIndexOrThrow(_cursor, "endY");
          final int _cursorIndexOfRadius = CursorUtil.getColumnIndexOrThrow(_cursor, "radius");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<TonguePhotoAnnotation> _result = new ArrayList<TonguePhotoAnnotation>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TonguePhotoAnnotation _item;
            final long _tmpAnnotationId;
            _tmpAnnotationId = _cursor.getLong(_cursorIndexOfAnnotationId);
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final float _tmpX;
            _tmpX = _cursor.getFloat(_cursorIndexOfX);
            final float _tmpY;
            _tmpY = _cursor.getFloat(_cursorIndexOfY);
            final float _tmpEndX;
            _tmpEndX = _cursor.getFloat(_cursorIndexOfEndX);
            final float _tmpEndY;
            _tmpEndY = _cursor.getFloat(_cursorIndexOfEndY);
            final float _tmpRadius;
            _tmpRadius = _cursor.getFloat(_cursorIndexOfRadius);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new TonguePhotoAnnotation(_tmpAnnotationId,_tmpImageId,_tmpType,_tmpX,_tmpY,_tmpEndX,_tmpEndY,_tmpRadius,_tmpText,_tmpColor,_tmpCreatedAt);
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
  public Object getByImageSync(final long imageId,
      final Continuation<? super List<TonguePhotoAnnotation>> $completion) {
    final String _sql = "SELECT * FROM tongue_photo_annotations WHERE imageId = ? ORDER BY createdAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, imageId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TonguePhotoAnnotation>>() {
      @Override
      @NonNull
      public List<TonguePhotoAnnotation> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAnnotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "annotationId");
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfX = CursorUtil.getColumnIndexOrThrow(_cursor, "x");
          final int _cursorIndexOfY = CursorUtil.getColumnIndexOrThrow(_cursor, "y");
          final int _cursorIndexOfEndX = CursorUtil.getColumnIndexOrThrow(_cursor, "endX");
          final int _cursorIndexOfEndY = CursorUtil.getColumnIndexOrThrow(_cursor, "endY");
          final int _cursorIndexOfRadius = CursorUtil.getColumnIndexOrThrow(_cursor, "radius");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfColor = CursorUtil.getColumnIndexOrThrow(_cursor, "color");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<TonguePhotoAnnotation> _result = new ArrayList<TonguePhotoAnnotation>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TonguePhotoAnnotation _item;
            final long _tmpAnnotationId;
            _tmpAnnotationId = _cursor.getLong(_cursorIndexOfAnnotationId);
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final float _tmpX;
            _tmpX = _cursor.getFloat(_cursorIndexOfX);
            final float _tmpY;
            _tmpY = _cursor.getFloat(_cursorIndexOfY);
            final float _tmpEndX;
            _tmpEndX = _cursor.getFloat(_cursorIndexOfEndX);
            final float _tmpEndY;
            _tmpEndY = _cursor.getFloat(_cursorIndexOfEndY);
            final float _tmpRadius;
            _tmpRadius = _cursor.getFloat(_cursorIndexOfRadius);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpColor;
            _tmpColor = _cursor.getString(_cursorIndexOfColor);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new TonguePhotoAnnotation(_tmpAnnotationId,_tmpImageId,_tmpType,_tmpX,_tmpY,_tmpEndX,_tmpEndY,_tmpRadius,_tmpText,_tmpColor,_tmpCreatedAt);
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
