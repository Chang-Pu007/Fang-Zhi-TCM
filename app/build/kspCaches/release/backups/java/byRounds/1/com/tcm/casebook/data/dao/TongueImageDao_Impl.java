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
import com.tcm.casebook.data.entity.TongueImage;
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
public final class TongueImageDao_Impl implements TongueImageDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TongueImage> __insertionAdapterOfTongueImage;

  private final EntityDeletionOrUpdateAdapter<TongueImage> __deletionAdapterOfTongueImage;

  private final EntityDeletionOrUpdateAdapter<TongueImage> __updateAdapterOfTongueImage;

  public TongueImageDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTongueImage = new EntityInsertionAdapter<TongueImage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tongue_images` (`imageId`,`visitId`,`patientId`,`filePath`,`thumbnailPath`,`captureTime`,`notes`,`photoType`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TongueImage entity) {
        statement.bindLong(1, entity.getImageId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindLong(3, entity.getPatientId());
        statement.bindString(4, entity.getFilePath());
        statement.bindString(5, entity.getThumbnailPath());
        statement.bindLong(6, entity.getCaptureTime());
        statement.bindString(7, entity.getNotes());
        statement.bindString(8, entity.getPhotoType());
      }
    };
    this.__deletionAdapterOfTongueImage = new EntityDeletionOrUpdateAdapter<TongueImage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tongue_images` WHERE `imageId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TongueImage entity) {
        statement.bindLong(1, entity.getImageId());
      }
    };
    this.__updateAdapterOfTongueImage = new EntityDeletionOrUpdateAdapter<TongueImage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tongue_images` SET `imageId` = ?,`visitId` = ?,`patientId` = ?,`filePath` = ?,`thumbnailPath` = ?,`captureTime` = ?,`notes` = ?,`photoType` = ? WHERE `imageId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TongueImage entity) {
        statement.bindLong(1, entity.getImageId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindLong(3, entity.getPatientId());
        statement.bindString(4, entity.getFilePath());
        statement.bindString(5, entity.getThumbnailPath());
        statement.bindLong(6, entity.getCaptureTime());
        statement.bindString(7, entity.getNotes());
        statement.bindString(8, entity.getPhotoType());
        statement.bindLong(9, entity.getImageId());
      }
    };
  }

  @Override
  public Object insert(final TongueImage image, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTongueImage.insertAndReturnId(image);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final TongueImage image, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTongueImage.handle(image);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final TongueImage image, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTongueImage.handle(image);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TongueImage>> getByVisit(final long visitId) {
    final String _sql = "SELECT * FROM tongue_images WHERE visitId = ? ORDER BY captureTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, visitId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tongue_images"}, new Callable<List<TongueImage>>() {
      @Override
      @NonNull
      public List<TongueImage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfThumbnailPath = CursorUtil.getColumnIndexOrThrow(_cursor, "thumbnailPath");
          final int _cursorIndexOfCaptureTime = CursorUtil.getColumnIndexOrThrow(_cursor, "captureTime");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfPhotoType = CursorUtil.getColumnIndexOrThrow(_cursor, "photoType");
          final List<TongueImage> _result = new ArrayList<TongueImage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TongueImage _item;
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpThumbnailPath;
            _tmpThumbnailPath = _cursor.getString(_cursorIndexOfThumbnailPath);
            final long _tmpCaptureTime;
            _tmpCaptureTime = _cursor.getLong(_cursorIndexOfCaptureTime);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpPhotoType;
            _tmpPhotoType = _cursor.getString(_cursorIndexOfPhotoType);
            _item = new TongueImage(_tmpImageId,_tmpVisitId,_tmpPatientId,_tmpFilePath,_tmpThumbnailPath,_tmpCaptureTime,_tmpNotes,_tmpPhotoType);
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
  public Object getByVisitSync(final long visitId,
      final Continuation<? super List<TongueImage>> $completion) {
    final String _sql = "SELECT * FROM tongue_images WHERE visitId = ? ORDER BY captureTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, visitId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TongueImage>>() {
      @Override
      @NonNull
      public List<TongueImage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfThumbnailPath = CursorUtil.getColumnIndexOrThrow(_cursor, "thumbnailPath");
          final int _cursorIndexOfCaptureTime = CursorUtil.getColumnIndexOrThrow(_cursor, "captureTime");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfPhotoType = CursorUtil.getColumnIndexOrThrow(_cursor, "photoType");
          final List<TongueImage> _result = new ArrayList<TongueImage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TongueImage _item;
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpThumbnailPath;
            _tmpThumbnailPath = _cursor.getString(_cursorIndexOfThumbnailPath);
            final long _tmpCaptureTime;
            _tmpCaptureTime = _cursor.getLong(_cursorIndexOfCaptureTime);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpPhotoType;
            _tmpPhotoType = _cursor.getString(_cursorIndexOfPhotoType);
            _item = new TongueImage(_tmpImageId,_tmpVisitId,_tmpPatientId,_tmpFilePath,_tmpThumbnailPath,_tmpCaptureTime,_tmpNotes,_tmpPhotoType);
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
  public Flow<List<TongueImage>> getByPatient(final long patientId) {
    final String _sql = "SELECT * FROM tongue_images WHERE patientId = ? ORDER BY captureTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, patientId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tongue_images"}, new Callable<List<TongueImage>>() {
      @Override
      @NonNull
      public List<TongueImage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfThumbnailPath = CursorUtil.getColumnIndexOrThrow(_cursor, "thumbnailPath");
          final int _cursorIndexOfCaptureTime = CursorUtil.getColumnIndexOrThrow(_cursor, "captureTime");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfPhotoType = CursorUtil.getColumnIndexOrThrow(_cursor, "photoType");
          final List<TongueImage> _result = new ArrayList<TongueImage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TongueImage _item;
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpThumbnailPath;
            _tmpThumbnailPath = _cursor.getString(_cursorIndexOfThumbnailPath);
            final long _tmpCaptureTime;
            _tmpCaptureTime = _cursor.getLong(_cursorIndexOfCaptureTime);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpPhotoType;
            _tmpPhotoType = _cursor.getString(_cursorIndexOfPhotoType);
            _item = new TongueImage(_tmpImageId,_tmpVisitId,_tmpPatientId,_tmpFilePath,_tmpThumbnailPath,_tmpCaptureTime,_tmpNotes,_tmpPhotoType);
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
  public Object getById(final long id, final Continuation<? super TongueImage> $completion) {
    final String _sql = "SELECT * FROM tongue_images WHERE imageId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TongueImage>() {
      @Override
      @Nullable
      public TongueImage call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfImageId = CursorUtil.getColumnIndexOrThrow(_cursor, "imageId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfThumbnailPath = CursorUtil.getColumnIndexOrThrow(_cursor, "thumbnailPath");
          final int _cursorIndexOfCaptureTime = CursorUtil.getColumnIndexOrThrow(_cursor, "captureTime");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfPhotoType = CursorUtil.getColumnIndexOrThrow(_cursor, "photoType");
          final TongueImage _result;
          if (_cursor.moveToFirst()) {
            final long _tmpImageId;
            _tmpImageId = _cursor.getLong(_cursorIndexOfImageId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpThumbnailPath;
            _tmpThumbnailPath = _cursor.getString(_cursorIndexOfThumbnailPath);
            final long _tmpCaptureTime;
            _tmpCaptureTime = _cursor.getLong(_cursorIndexOfCaptureTime);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpPhotoType;
            _tmpPhotoType = _cursor.getString(_cursorIndexOfPhotoType);
            _result = new TongueImage(_tmpImageId,_tmpVisitId,_tmpPatientId,_tmpFilePath,_tmpThumbnailPath,_tmpCaptureTime,_tmpNotes,_tmpPhotoType);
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
