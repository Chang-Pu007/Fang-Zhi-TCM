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
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.Prescription;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PrescriptionDao_Impl implements PrescriptionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Prescription> __insertionAdapterOfPrescription;

  private final EntityDeletionOrUpdateAdapter<Prescription> __deletionAdapterOfPrescription;

  private final EntityDeletionOrUpdateAdapter<Prescription> __updateAdapterOfPrescription;

  public PrescriptionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPrescription = new EntityInsertionAdapter<Prescription>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `prescriptions` (`prescriptionId`,`visitId`,`formulaName`,`medicines`,`patentMedicines`,`totalDoses`,`decoctionMethod`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Prescription entity) {
        statement.bindLong(1, entity.getPrescriptionId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindString(3, entity.getFormulaName());
        statement.bindString(4, entity.getMedicines());
        statement.bindString(5, entity.getPatentMedicines());
        statement.bindLong(6, entity.getTotalDoses());
        statement.bindString(7, entity.getDecoctionMethod());
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfPrescription = new EntityDeletionOrUpdateAdapter<Prescription>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `prescriptions` WHERE `prescriptionId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Prescription entity) {
        statement.bindLong(1, entity.getPrescriptionId());
      }
    };
    this.__updateAdapterOfPrescription = new EntityDeletionOrUpdateAdapter<Prescription>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `prescriptions` SET `prescriptionId` = ?,`visitId` = ?,`formulaName` = ?,`medicines` = ?,`patentMedicines` = ?,`totalDoses` = ?,`decoctionMethod` = ?,`createdAt` = ? WHERE `prescriptionId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Prescription entity) {
        statement.bindLong(1, entity.getPrescriptionId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindString(3, entity.getFormulaName());
        statement.bindString(4, entity.getMedicines());
        statement.bindString(5, entity.getPatentMedicines());
        statement.bindLong(6, entity.getTotalDoses());
        statement.bindString(7, entity.getDecoctionMethod());
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getPrescriptionId());
      }
    };
  }

  @Override
  public Object insert(final Prescription prescription,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPrescription.insertAndReturnId(prescription);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Prescription prescription,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPrescription.handle(prescription);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Prescription prescription,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPrescription.handle(prescription);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getByVisit(final long visitId,
      final Continuation<? super Prescription> $completion) {
    final String _sql = "SELECT * FROM prescriptions WHERE visitId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, visitId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Prescription>() {
      @Override
      @Nullable
      public Prescription call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfFormulaName = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaName");
          final int _cursorIndexOfMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "medicines");
          final int _cursorIndexOfPatentMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "patentMedicines");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfDecoctionMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "decoctionMethod");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Prescription _result;
          if (_cursor.moveToFirst()) {
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final String _tmpFormulaName;
            _tmpFormulaName = _cursor.getString(_cursorIndexOfFormulaName);
            final String _tmpMedicines;
            _tmpMedicines = _cursor.getString(_cursorIndexOfMedicines);
            final String _tmpPatentMedicines;
            _tmpPatentMedicines = _cursor.getString(_cursorIndexOfPatentMedicines);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final String _tmpDecoctionMethod;
            _tmpDecoctionMethod = _cursor.getString(_cursorIndexOfDecoctionMethod);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Prescription(_tmpPrescriptionId,_tmpVisitId,_tmpFormulaName,_tmpMedicines,_tmpPatentMedicines,_tmpTotalDoses,_tmpDecoctionMethod,_tmpCreatedAt);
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
  public Object getById(final long id, final Continuation<? super Prescription> $completion) {
    final String _sql = "SELECT * FROM prescriptions WHERE prescriptionId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Prescription>() {
      @Override
      @Nullable
      public Prescription call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfFormulaName = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaName");
          final int _cursorIndexOfMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "medicines");
          final int _cursorIndexOfPatentMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "patentMedicines");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfDecoctionMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "decoctionMethod");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Prescription _result;
          if (_cursor.moveToFirst()) {
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final String _tmpFormulaName;
            _tmpFormulaName = _cursor.getString(_cursorIndexOfFormulaName);
            final String _tmpMedicines;
            _tmpMedicines = _cursor.getString(_cursorIndexOfMedicines);
            final String _tmpPatentMedicines;
            _tmpPatentMedicines = _cursor.getString(_cursorIndexOfPatentMedicines);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final String _tmpDecoctionMethod;
            _tmpDecoctionMethod = _cursor.getString(_cursorIndexOfDecoctionMethod);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Prescription(_tmpPrescriptionId,_tmpVisitId,_tmpFormulaName,_tmpMedicines,_tmpPatentMedicines,_tmpTotalDoses,_tmpDecoctionMethod,_tmpCreatedAt);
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
  public Object getByVisitIdsSync(final List<Long> visitIds,
      final Continuation<? super List<Prescription>> $completion) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM prescriptions WHERE visitId IN (");
    final int _inputSize = visitIds.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (long _item : visitIds) {
      _statement.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Prescription>>() {
      @Override
      @NonNull
      public List<Prescription> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfFormulaName = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaName");
          final int _cursorIndexOfMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "medicines");
          final int _cursorIndexOfPatentMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "patentMedicines");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfDecoctionMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "decoctionMethod");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Prescription> _result = new ArrayList<Prescription>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Prescription _item_1;
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final String _tmpFormulaName;
            _tmpFormulaName = _cursor.getString(_cursorIndexOfFormulaName);
            final String _tmpMedicines;
            _tmpMedicines = _cursor.getString(_cursorIndexOfMedicines);
            final String _tmpPatentMedicines;
            _tmpPatentMedicines = _cursor.getString(_cursorIndexOfPatentMedicines);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final String _tmpDecoctionMethod;
            _tmpDecoctionMethod = _cursor.getString(_cursorIndexOfDecoctionMethod);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item_1 = new Prescription(_tmpPrescriptionId,_tmpVisitId,_tmpFormulaName,_tmpMedicines,_tmpPatentMedicines,_tmpTotalDoses,_tmpDecoctionMethod,_tmpCreatedAt);
            _result.add(_item_1);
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
