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
import com.tcm.casebook.data.entity.FamousDoctorCase;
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
public final class FamousDoctorCaseDao_Impl implements FamousDoctorCaseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FamousDoctorCase> __insertionAdapterOfFamousDoctorCase;

  private final EntityDeletionOrUpdateAdapter<FamousDoctorCase> __deletionAdapterOfFamousDoctorCase;

  private final EntityDeletionOrUpdateAdapter<FamousDoctorCase> __updateAdapterOfFamousDoctorCase;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  public FamousDoctorCaseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFamousDoctorCase = new EntityInsertionAdapter<FamousDoctorCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `famous_doctor_cases` (`caseId`,`title`,`doctorName`,`dynasty`,`symptoms`,`syndrome`,`treatment`,`prescriptionName`,`prescriptionComposition`,`caseText`,`tags`,`sourceBook`,`personalNote`,`isMarked`,`sourceType`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FamousDoctorCase entity) {
        statement.bindLong(1, entity.getCaseId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDoctorName());
        statement.bindString(4, entity.getDynasty());
        statement.bindString(5, entity.getSymptoms());
        statement.bindString(6, entity.getSyndrome());
        statement.bindString(7, entity.getTreatment());
        statement.bindString(8, entity.getPrescriptionName());
        statement.bindString(9, entity.getPrescriptionComposition());
        statement.bindString(10, entity.getCaseText());
        statement.bindString(11, entity.getTags());
        statement.bindString(12, entity.getSourceBook());
        statement.bindString(13, entity.getPersonalNote());
        final int _tmp = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp);
        statement.bindString(15, entity.getSourceType());
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfFamousDoctorCase = new EntityDeletionOrUpdateAdapter<FamousDoctorCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `famous_doctor_cases` WHERE `caseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FamousDoctorCase entity) {
        statement.bindLong(1, entity.getCaseId());
      }
    };
    this.__updateAdapterOfFamousDoctorCase = new EntityDeletionOrUpdateAdapter<FamousDoctorCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `famous_doctor_cases` SET `caseId` = ?,`title` = ?,`doctorName` = ?,`dynasty` = ?,`symptoms` = ?,`syndrome` = ?,`treatment` = ?,`prescriptionName` = ?,`prescriptionComposition` = ?,`caseText` = ?,`tags` = ?,`sourceBook` = ?,`personalNote` = ?,`isMarked` = ?,`sourceType` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `caseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FamousDoctorCase entity) {
        statement.bindLong(1, entity.getCaseId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDoctorName());
        statement.bindString(4, entity.getDynasty());
        statement.bindString(5, entity.getSymptoms());
        statement.bindString(6, entity.getSyndrome());
        statement.bindString(7, entity.getTreatment());
        statement.bindString(8, entity.getPrescriptionName());
        statement.bindString(9, entity.getPrescriptionComposition());
        statement.bindString(10, entity.getCaseText());
        statement.bindString(11, entity.getTags());
        statement.bindString(12, entity.getSourceBook());
        statement.bindString(13, entity.getPersonalNote());
        final int _tmp = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp);
        statement.bindString(15, entity.getSourceType());
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
        statement.bindLong(18, entity.getCaseId());
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE famous_doctor_cases SET isMarked = ? WHERE caseId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final FamousDoctorCase c, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFamousDoctorCase.insertAndReturnId(c);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final FamousDoctorCase c, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfFamousDoctorCase.handle(c);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final FamousDoctorCase c, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFamousDoctorCase.handle(c);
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
  public Flow<List<FamousDoctorCase>> getAll() {
    final String _sql = "SELECT * FROM famous_doctor_cases ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"famous_doctor_cases"}, new Callable<List<FamousDoctorCase>>() {
      @Override
      @NonNull
      public List<FamousDoctorCase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDoctorName = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorName");
          final int _cursorIndexOfDynasty = CursorUtil.getColumnIndexOrThrow(_cursor, "dynasty");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSyndrome = CursorUtil.getColumnIndexOrThrow(_cursor, "syndrome");
          final int _cursorIndexOfTreatment = CursorUtil.getColumnIndexOrThrow(_cursor, "treatment");
          final int _cursorIndexOfPrescriptionName = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionName");
          final int _cursorIndexOfPrescriptionComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionComposition");
          final int _cursorIndexOfCaseText = CursorUtil.getColumnIndexOrThrow(_cursor, "caseText");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<FamousDoctorCase> _result = new ArrayList<FamousDoctorCase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FamousDoctorCase _item;
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDoctorName;
            _tmpDoctorName = _cursor.getString(_cursorIndexOfDoctorName);
            final String _tmpDynasty;
            _tmpDynasty = _cursor.getString(_cursorIndexOfDynasty);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSyndrome;
            _tmpSyndrome = _cursor.getString(_cursorIndexOfSyndrome);
            final String _tmpTreatment;
            _tmpTreatment = _cursor.getString(_cursorIndexOfTreatment);
            final String _tmpPrescriptionName;
            _tmpPrescriptionName = _cursor.getString(_cursorIndexOfPrescriptionName);
            final String _tmpPrescriptionComposition;
            _tmpPrescriptionComposition = _cursor.getString(_cursorIndexOfPrescriptionComposition);
            final String _tmpCaseText;
            _tmpCaseText = _cursor.getString(_cursorIndexOfCaseText);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new FamousDoctorCase(_tmpCaseId,_tmpTitle,_tmpDoctorName,_tmpDynasty,_tmpSymptoms,_tmpSyndrome,_tmpTreatment,_tmpPrescriptionName,_tmpPrescriptionComposition,_tmpCaseText,_tmpTags,_tmpSourceBook,_tmpPersonalNote,_tmpIsMarked,_tmpSourceType,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Flow<List<FamousDoctorCase>> search(final String keyword) {
    final String _sql = "SELECT * FROM famous_doctor_cases WHERE symptoms LIKE '%' || ? || '%' OR title LIKE '%' || ? || '%' OR caseText LIKE '%' || ? || '%' ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 3;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"famous_doctor_cases"}, new Callable<List<FamousDoctorCase>>() {
      @Override
      @NonNull
      public List<FamousDoctorCase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDoctorName = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorName");
          final int _cursorIndexOfDynasty = CursorUtil.getColumnIndexOrThrow(_cursor, "dynasty");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSyndrome = CursorUtil.getColumnIndexOrThrow(_cursor, "syndrome");
          final int _cursorIndexOfTreatment = CursorUtil.getColumnIndexOrThrow(_cursor, "treatment");
          final int _cursorIndexOfPrescriptionName = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionName");
          final int _cursorIndexOfPrescriptionComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionComposition");
          final int _cursorIndexOfCaseText = CursorUtil.getColumnIndexOrThrow(_cursor, "caseText");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<FamousDoctorCase> _result = new ArrayList<FamousDoctorCase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FamousDoctorCase _item;
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDoctorName;
            _tmpDoctorName = _cursor.getString(_cursorIndexOfDoctorName);
            final String _tmpDynasty;
            _tmpDynasty = _cursor.getString(_cursorIndexOfDynasty);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSyndrome;
            _tmpSyndrome = _cursor.getString(_cursorIndexOfSyndrome);
            final String _tmpTreatment;
            _tmpTreatment = _cursor.getString(_cursorIndexOfTreatment);
            final String _tmpPrescriptionName;
            _tmpPrescriptionName = _cursor.getString(_cursorIndexOfPrescriptionName);
            final String _tmpPrescriptionComposition;
            _tmpPrescriptionComposition = _cursor.getString(_cursorIndexOfPrescriptionComposition);
            final String _tmpCaseText;
            _tmpCaseText = _cursor.getString(_cursorIndexOfCaseText);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new FamousDoctorCase(_tmpCaseId,_tmpTitle,_tmpDoctorName,_tmpDynasty,_tmpSymptoms,_tmpSyndrome,_tmpTreatment,_tmpPrescriptionName,_tmpPrescriptionComposition,_tmpCaseText,_tmpTags,_tmpSourceBook,_tmpPersonalNote,_tmpIsMarked,_tmpSourceType,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Flow<List<FamousDoctorCase>> getByDoctor(final String doctorName) {
    final String _sql = "SELECT * FROM famous_doctor_cases WHERE doctorName = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, doctorName);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"famous_doctor_cases"}, new Callable<List<FamousDoctorCase>>() {
      @Override
      @NonNull
      public List<FamousDoctorCase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDoctorName = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorName");
          final int _cursorIndexOfDynasty = CursorUtil.getColumnIndexOrThrow(_cursor, "dynasty");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSyndrome = CursorUtil.getColumnIndexOrThrow(_cursor, "syndrome");
          final int _cursorIndexOfTreatment = CursorUtil.getColumnIndexOrThrow(_cursor, "treatment");
          final int _cursorIndexOfPrescriptionName = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionName");
          final int _cursorIndexOfPrescriptionComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionComposition");
          final int _cursorIndexOfCaseText = CursorUtil.getColumnIndexOrThrow(_cursor, "caseText");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<FamousDoctorCase> _result = new ArrayList<FamousDoctorCase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FamousDoctorCase _item;
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDoctorName;
            _tmpDoctorName = _cursor.getString(_cursorIndexOfDoctorName);
            final String _tmpDynasty;
            _tmpDynasty = _cursor.getString(_cursorIndexOfDynasty);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSyndrome;
            _tmpSyndrome = _cursor.getString(_cursorIndexOfSyndrome);
            final String _tmpTreatment;
            _tmpTreatment = _cursor.getString(_cursorIndexOfTreatment);
            final String _tmpPrescriptionName;
            _tmpPrescriptionName = _cursor.getString(_cursorIndexOfPrescriptionName);
            final String _tmpPrescriptionComposition;
            _tmpPrescriptionComposition = _cursor.getString(_cursorIndexOfPrescriptionComposition);
            final String _tmpCaseText;
            _tmpCaseText = _cursor.getString(_cursorIndexOfCaseText);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new FamousDoctorCase(_tmpCaseId,_tmpTitle,_tmpDoctorName,_tmpDynasty,_tmpSymptoms,_tmpSyndrome,_tmpTreatment,_tmpPrescriptionName,_tmpPrescriptionComposition,_tmpCaseText,_tmpTags,_tmpSourceBook,_tmpPersonalNote,_tmpIsMarked,_tmpSourceType,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Flow<List<String>> getAllDoctors() {
    final String _sql = "SELECT DISTINCT doctorName FROM famous_doctor_cases WHERE doctorName IS NOT NULL AND doctorName != '' ORDER BY doctorName ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"famous_doctor_cases"}, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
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
  public Object getById(final long id, final Continuation<? super FamousDoctorCase> $completion) {
    final String _sql = "SELECT * FROM famous_doctor_cases WHERE caseId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FamousDoctorCase>() {
      @Override
      @Nullable
      public FamousDoctorCase call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDoctorName = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorName");
          final int _cursorIndexOfDynasty = CursorUtil.getColumnIndexOrThrow(_cursor, "dynasty");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSyndrome = CursorUtil.getColumnIndexOrThrow(_cursor, "syndrome");
          final int _cursorIndexOfTreatment = CursorUtil.getColumnIndexOrThrow(_cursor, "treatment");
          final int _cursorIndexOfPrescriptionName = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionName");
          final int _cursorIndexOfPrescriptionComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionComposition");
          final int _cursorIndexOfCaseText = CursorUtil.getColumnIndexOrThrow(_cursor, "caseText");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final FamousDoctorCase _result;
          if (_cursor.moveToFirst()) {
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDoctorName;
            _tmpDoctorName = _cursor.getString(_cursorIndexOfDoctorName);
            final String _tmpDynasty;
            _tmpDynasty = _cursor.getString(_cursorIndexOfDynasty);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSyndrome;
            _tmpSyndrome = _cursor.getString(_cursorIndexOfSyndrome);
            final String _tmpTreatment;
            _tmpTreatment = _cursor.getString(_cursorIndexOfTreatment);
            final String _tmpPrescriptionName;
            _tmpPrescriptionName = _cursor.getString(_cursorIndexOfPrescriptionName);
            final String _tmpPrescriptionComposition;
            _tmpPrescriptionComposition = _cursor.getString(_cursorIndexOfPrescriptionComposition);
            final String _tmpCaseText;
            _tmpCaseText = _cursor.getString(_cursorIndexOfCaseText);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new FamousDoctorCase(_tmpCaseId,_tmpTitle,_tmpDoctorName,_tmpDynasty,_tmpSymptoms,_tmpSyndrome,_tmpTreatment,_tmpPrescriptionName,_tmpPrescriptionComposition,_tmpCaseText,_tmpTags,_tmpSourceBook,_tmpPersonalNote,_tmpIsMarked,_tmpSourceType,_tmpCreatedAt,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM famous_doctor_cases";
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
