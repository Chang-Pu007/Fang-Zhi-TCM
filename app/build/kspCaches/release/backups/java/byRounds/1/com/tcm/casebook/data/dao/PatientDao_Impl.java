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
import com.tcm.casebook.data.entity.Patient;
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
public final class PatientDao_Impl implements PatientDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Patient> __insertionAdapterOfPatient;

  private final EntityDeletionOrUpdateAdapter<Patient> __deletionAdapterOfPatient;

  private final EntityDeletionOrUpdateAdapter<Patient> __updateAdapterOfPatient;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  public PatientDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPatient = new EntityInsertionAdapter<Patient>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `patients` (`patientId`,`name`,`gender`,`birthDate`,`age`,`marriage`,`occupation`,`address`,`phone`,`medicalHistory`,`surgeryHistory`,`traumaHistory`,`allergyHistory`,`familyHistory`,`femaleProfile`,`maleProfile`,`marked`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Patient entity) {
        statement.bindLong(1, entity.getPatientId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getGender());
        statement.bindLong(4, entity.getBirthDate());
        statement.bindLong(5, entity.getAge());
        statement.bindString(6, entity.getMarriage());
        statement.bindString(7, entity.getOccupation());
        statement.bindString(8, entity.getAddress());
        statement.bindString(9, entity.getPhone());
        statement.bindString(10, entity.getMedicalHistory());
        statement.bindString(11, entity.getSurgeryHistory());
        statement.bindString(12, entity.getTraumaHistory());
        statement.bindString(13, entity.getAllergyHistory());
        statement.bindString(14, entity.getFamilyHistory());
        statement.bindString(15, entity.getFemaleProfile());
        statement.bindString(16, entity.getMaleProfile());
        final int _tmp = entity.getMarked() ? 1 : 0;
        statement.bindLong(17, _tmp);
        statement.bindLong(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfPatient = new EntityDeletionOrUpdateAdapter<Patient>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `patients` WHERE `patientId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Patient entity) {
        statement.bindLong(1, entity.getPatientId());
      }
    };
    this.__updateAdapterOfPatient = new EntityDeletionOrUpdateAdapter<Patient>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `patients` SET `patientId` = ?,`name` = ?,`gender` = ?,`birthDate` = ?,`age` = ?,`marriage` = ?,`occupation` = ?,`address` = ?,`phone` = ?,`medicalHistory` = ?,`surgeryHistory` = ?,`traumaHistory` = ?,`allergyHistory` = ?,`familyHistory` = ?,`femaleProfile` = ?,`maleProfile` = ?,`marked` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `patientId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Patient entity) {
        statement.bindLong(1, entity.getPatientId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getGender());
        statement.bindLong(4, entity.getBirthDate());
        statement.bindLong(5, entity.getAge());
        statement.bindString(6, entity.getMarriage());
        statement.bindString(7, entity.getOccupation());
        statement.bindString(8, entity.getAddress());
        statement.bindString(9, entity.getPhone());
        statement.bindString(10, entity.getMedicalHistory());
        statement.bindString(11, entity.getSurgeryHistory());
        statement.bindString(12, entity.getTraumaHistory());
        statement.bindString(13, entity.getAllergyHistory());
        statement.bindString(14, entity.getFamilyHistory());
        statement.bindString(15, entity.getFemaleProfile());
        statement.bindString(16, entity.getMaleProfile());
        final int _tmp = entity.getMarked() ? 1 : 0;
        statement.bindLong(17, _tmp);
        statement.bindLong(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getUpdatedAt());
        statement.bindLong(20, entity.getPatientId());
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE patients SET marked = ? WHERE patientId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Patient patient, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPatient.insertAndReturnId(patient);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Patient patient, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPatient.handle(patient);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Patient patient, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPatient.handle(patient);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setMarked(final long id, final boolean marked,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetMarked.acquire();
        int _argIndex = 1;
        final int _tmp = marked ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetMarked.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Patient>> getAll() {
    final String _sql = "SELECT * FROM patients ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"patients"}, new Callable<List<Patient>>() {
      @Override
      @NonNull
      public List<Patient> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
          final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
          final int _cursorIndexOfMarriage = CursorUtil.getColumnIndexOrThrow(_cursor, "marriage");
          final int _cursorIndexOfOccupation = CursorUtil.getColumnIndexOrThrow(_cursor, "occupation");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfMedicalHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "medicalHistory");
          final int _cursorIndexOfSurgeryHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "surgeryHistory");
          final int _cursorIndexOfTraumaHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "traumaHistory");
          final int _cursorIndexOfAllergyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "allergyHistory");
          final int _cursorIndexOfFamilyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "familyHistory");
          final int _cursorIndexOfFemaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "femaleProfile");
          final int _cursorIndexOfMaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "maleProfile");
          final int _cursorIndexOfMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "marked");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Patient> _result = new ArrayList<Patient>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Patient _item;
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpGender;
            _tmpGender = _cursor.getString(_cursorIndexOfGender);
            final long _tmpBirthDate;
            _tmpBirthDate = _cursor.getLong(_cursorIndexOfBirthDate);
            final int _tmpAge;
            _tmpAge = _cursor.getInt(_cursorIndexOfAge);
            final String _tmpMarriage;
            _tmpMarriage = _cursor.getString(_cursorIndexOfMarriage);
            final String _tmpOccupation;
            _tmpOccupation = _cursor.getString(_cursorIndexOfOccupation);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpMedicalHistory;
            _tmpMedicalHistory = _cursor.getString(_cursorIndexOfMedicalHistory);
            final String _tmpSurgeryHistory;
            _tmpSurgeryHistory = _cursor.getString(_cursorIndexOfSurgeryHistory);
            final String _tmpTraumaHistory;
            _tmpTraumaHistory = _cursor.getString(_cursorIndexOfTraumaHistory);
            final String _tmpAllergyHistory;
            _tmpAllergyHistory = _cursor.getString(_cursorIndexOfAllergyHistory);
            final String _tmpFamilyHistory;
            _tmpFamilyHistory = _cursor.getString(_cursorIndexOfFamilyHistory);
            final String _tmpFemaleProfile;
            _tmpFemaleProfile = _cursor.getString(_cursorIndexOfFemaleProfile);
            final String _tmpMaleProfile;
            _tmpMaleProfile = _cursor.getString(_cursorIndexOfMaleProfile);
            final boolean _tmpMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfMarked);
            _tmpMarked = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Patient(_tmpPatientId,_tmpName,_tmpGender,_tmpBirthDate,_tmpAge,_tmpMarriage,_tmpOccupation,_tmpAddress,_tmpPhone,_tmpMedicalHistory,_tmpSurgeryHistory,_tmpTraumaHistory,_tmpAllergyHistory,_tmpFamilyHistory,_tmpFemaleProfile,_tmpMaleProfile,_tmpMarked,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Flow<List<Patient>> search(final String keyword) {
    final String _sql = "SELECT * FROM patients WHERE name LIKE '%' || ? || '%' OR phone LIKE '%' || ? || '%' ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"patients"}, new Callable<List<Patient>>() {
      @Override
      @NonNull
      public List<Patient> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
          final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
          final int _cursorIndexOfMarriage = CursorUtil.getColumnIndexOrThrow(_cursor, "marriage");
          final int _cursorIndexOfOccupation = CursorUtil.getColumnIndexOrThrow(_cursor, "occupation");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfMedicalHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "medicalHistory");
          final int _cursorIndexOfSurgeryHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "surgeryHistory");
          final int _cursorIndexOfTraumaHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "traumaHistory");
          final int _cursorIndexOfAllergyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "allergyHistory");
          final int _cursorIndexOfFamilyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "familyHistory");
          final int _cursorIndexOfFemaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "femaleProfile");
          final int _cursorIndexOfMaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "maleProfile");
          final int _cursorIndexOfMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "marked");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Patient> _result = new ArrayList<Patient>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Patient _item;
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpGender;
            _tmpGender = _cursor.getString(_cursorIndexOfGender);
            final long _tmpBirthDate;
            _tmpBirthDate = _cursor.getLong(_cursorIndexOfBirthDate);
            final int _tmpAge;
            _tmpAge = _cursor.getInt(_cursorIndexOfAge);
            final String _tmpMarriage;
            _tmpMarriage = _cursor.getString(_cursorIndexOfMarriage);
            final String _tmpOccupation;
            _tmpOccupation = _cursor.getString(_cursorIndexOfOccupation);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpMedicalHistory;
            _tmpMedicalHistory = _cursor.getString(_cursorIndexOfMedicalHistory);
            final String _tmpSurgeryHistory;
            _tmpSurgeryHistory = _cursor.getString(_cursorIndexOfSurgeryHistory);
            final String _tmpTraumaHistory;
            _tmpTraumaHistory = _cursor.getString(_cursorIndexOfTraumaHistory);
            final String _tmpAllergyHistory;
            _tmpAllergyHistory = _cursor.getString(_cursorIndexOfAllergyHistory);
            final String _tmpFamilyHistory;
            _tmpFamilyHistory = _cursor.getString(_cursorIndexOfFamilyHistory);
            final String _tmpFemaleProfile;
            _tmpFemaleProfile = _cursor.getString(_cursorIndexOfFemaleProfile);
            final String _tmpMaleProfile;
            _tmpMaleProfile = _cursor.getString(_cursorIndexOfMaleProfile);
            final boolean _tmpMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfMarked);
            _tmpMarked = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Patient(_tmpPatientId,_tmpName,_tmpGender,_tmpBirthDate,_tmpAge,_tmpMarriage,_tmpOccupation,_tmpAddress,_tmpPhone,_tmpMedicalHistory,_tmpSurgeryHistory,_tmpTraumaHistory,_tmpAllergyHistory,_tmpFamilyHistory,_tmpFemaleProfile,_tmpMaleProfile,_tmpMarked,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super Patient> $completion) {
    final String _sql = "SELECT * FROM patients WHERE patientId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Patient>() {
      @Override
      @Nullable
      public Patient call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
          final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
          final int _cursorIndexOfMarriage = CursorUtil.getColumnIndexOrThrow(_cursor, "marriage");
          final int _cursorIndexOfOccupation = CursorUtil.getColumnIndexOrThrow(_cursor, "occupation");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfMedicalHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "medicalHistory");
          final int _cursorIndexOfSurgeryHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "surgeryHistory");
          final int _cursorIndexOfTraumaHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "traumaHistory");
          final int _cursorIndexOfAllergyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "allergyHistory");
          final int _cursorIndexOfFamilyHistory = CursorUtil.getColumnIndexOrThrow(_cursor, "familyHistory");
          final int _cursorIndexOfFemaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "femaleProfile");
          final int _cursorIndexOfMaleProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "maleProfile");
          final int _cursorIndexOfMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "marked");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Patient _result;
          if (_cursor.moveToFirst()) {
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpGender;
            _tmpGender = _cursor.getString(_cursorIndexOfGender);
            final long _tmpBirthDate;
            _tmpBirthDate = _cursor.getLong(_cursorIndexOfBirthDate);
            final int _tmpAge;
            _tmpAge = _cursor.getInt(_cursorIndexOfAge);
            final String _tmpMarriage;
            _tmpMarriage = _cursor.getString(_cursorIndexOfMarriage);
            final String _tmpOccupation;
            _tmpOccupation = _cursor.getString(_cursorIndexOfOccupation);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpMedicalHistory;
            _tmpMedicalHistory = _cursor.getString(_cursorIndexOfMedicalHistory);
            final String _tmpSurgeryHistory;
            _tmpSurgeryHistory = _cursor.getString(_cursorIndexOfSurgeryHistory);
            final String _tmpTraumaHistory;
            _tmpTraumaHistory = _cursor.getString(_cursorIndexOfTraumaHistory);
            final String _tmpAllergyHistory;
            _tmpAllergyHistory = _cursor.getString(_cursorIndexOfAllergyHistory);
            final String _tmpFamilyHistory;
            _tmpFamilyHistory = _cursor.getString(_cursorIndexOfFamilyHistory);
            final String _tmpFemaleProfile;
            _tmpFemaleProfile = _cursor.getString(_cursorIndexOfFemaleProfile);
            final String _tmpMaleProfile;
            _tmpMaleProfile = _cursor.getString(_cursorIndexOfMaleProfile);
            final boolean _tmpMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfMarked);
            _tmpMarked = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Patient(_tmpPatientId,_tmpName,_tmpGender,_tmpBirthDate,_tmpAge,_tmpMarriage,_tmpOccupation,_tmpAddress,_tmpPhone,_tmpMedicalHistory,_tmpSurgeryHistory,_tmpTraumaHistory,_tmpAllergyHistory,_tmpFamilyHistory,_tmpFemaleProfile,_tmpMaleProfile,_tmpMarked,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM patients";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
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
