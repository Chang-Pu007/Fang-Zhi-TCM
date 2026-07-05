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
import com.tcm.casebook.data.entity.Visit;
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
public final class VisitDao_Impl implements VisitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Visit> __insertionAdapterOfVisit;

  private final EntityDeletionOrUpdateAdapter<Visit> __deletionAdapterOfVisit;

  private final EntityDeletionOrUpdateAdapter<Visit> __updateAdapterOfVisit;

  public VisitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVisit = new EntityInsertionAdapter<Visit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `visits` (`visitId`,`patientId`,`visitType`,`visitDate`,`chiefComplaint`,`presentIllness`,`patientSymptoms`,`inspection`,`auscultationOlfaction`,`inquiry`,`palpation`,`syndromeDifferentiation`,`treatmentPrinciple`,`syndromeBasis`,`prescriptionId`,`doctorAdvice`,`efficacyEvaluation`,`tags`,`isUpgradedToCase`,`previousVisitId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Visit entity) {
        statement.bindLong(1, entity.getVisitId());
        statement.bindLong(2, entity.getPatientId());
        statement.bindString(3, entity.getVisitType());
        statement.bindLong(4, entity.getVisitDate());
        statement.bindString(5, entity.getChiefComplaint());
        statement.bindString(6, entity.getPresentIllness());
        statement.bindString(7, entity.getPatientSymptoms());
        statement.bindString(8, entity.getInspection());
        statement.bindString(9, entity.getAuscultationOlfaction());
        statement.bindString(10, entity.getInquiry());
        statement.bindString(11, entity.getPalpation());
        statement.bindString(12, entity.getSyndromeDifferentiation());
        statement.bindString(13, entity.getTreatmentPrinciple());
        statement.bindString(14, entity.getSyndromeBasis());
        statement.bindLong(15, entity.getPrescriptionId());
        statement.bindString(16, entity.getDoctorAdvice());
        statement.bindString(17, entity.getEfficacyEvaluation());
        statement.bindString(18, entity.getTags());
        final int _tmp = entity.isUpgradedToCase() ? 1 : 0;
        statement.bindLong(19, _tmp);
        if (entity.getPreviousVisitId() == null) {
          statement.bindNull(20);
        } else {
          statement.bindLong(20, entity.getPreviousVisitId());
        }
        statement.bindLong(21, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfVisit = new EntityDeletionOrUpdateAdapter<Visit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `visits` WHERE `visitId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Visit entity) {
        statement.bindLong(1, entity.getVisitId());
      }
    };
    this.__updateAdapterOfVisit = new EntityDeletionOrUpdateAdapter<Visit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `visits` SET `visitId` = ?,`patientId` = ?,`visitType` = ?,`visitDate` = ?,`chiefComplaint` = ?,`presentIllness` = ?,`patientSymptoms` = ?,`inspection` = ?,`auscultationOlfaction` = ?,`inquiry` = ?,`palpation` = ?,`syndromeDifferentiation` = ?,`treatmentPrinciple` = ?,`syndromeBasis` = ?,`prescriptionId` = ?,`doctorAdvice` = ?,`efficacyEvaluation` = ?,`tags` = ?,`isUpgradedToCase` = ?,`previousVisitId` = ?,`createdAt` = ? WHERE `visitId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Visit entity) {
        statement.bindLong(1, entity.getVisitId());
        statement.bindLong(2, entity.getPatientId());
        statement.bindString(3, entity.getVisitType());
        statement.bindLong(4, entity.getVisitDate());
        statement.bindString(5, entity.getChiefComplaint());
        statement.bindString(6, entity.getPresentIllness());
        statement.bindString(7, entity.getPatientSymptoms());
        statement.bindString(8, entity.getInspection());
        statement.bindString(9, entity.getAuscultationOlfaction());
        statement.bindString(10, entity.getInquiry());
        statement.bindString(11, entity.getPalpation());
        statement.bindString(12, entity.getSyndromeDifferentiation());
        statement.bindString(13, entity.getTreatmentPrinciple());
        statement.bindString(14, entity.getSyndromeBasis());
        statement.bindLong(15, entity.getPrescriptionId());
        statement.bindString(16, entity.getDoctorAdvice());
        statement.bindString(17, entity.getEfficacyEvaluation());
        statement.bindString(18, entity.getTags());
        final int _tmp = entity.isUpgradedToCase() ? 1 : 0;
        statement.bindLong(19, _tmp);
        if (entity.getPreviousVisitId() == null) {
          statement.bindNull(20);
        } else {
          statement.bindLong(20, entity.getPreviousVisitId());
        }
        statement.bindLong(21, entity.getCreatedAt());
        statement.bindLong(22, entity.getVisitId());
      }
    };
  }

  @Override
  public Object insert(final Visit visit, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfVisit.insertAndReturnId(visit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Visit visit, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfVisit.handle(visit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Visit visit, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfVisit.handle(visit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Visit>> getByPatient(final long patientId) {
    final String _sql = "SELECT * FROM visits WHERE patientId = ? ORDER BY visitDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, patientId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"visits"}, new Callable<List<Visit>>() {
      @Override
      @NonNull
      public List<Visit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Visit> _result = new ArrayList<Visit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Visit _item;
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
  public Object getByPatientSync(final long patientId,
      final Continuation<? super List<Visit>> $completion) {
    final String _sql = "SELECT * FROM visits WHERE patientId = ? ORDER BY visitDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, patientId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Visit>>() {
      @Override
      @NonNull
      public List<Visit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Visit> _result = new ArrayList<Visit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Visit _item;
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
  public Object getAll(final Continuation<? super List<Visit>> $completion) {
    final String _sql = "SELECT * FROM visits ORDER BY visitDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Visit>>() {
      @Override
      @NonNull
      public List<Visit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Visit> _result = new ArrayList<Visit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Visit _item;
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
  public Flow<List<Visit>> getRecent(final int limit) {
    final String _sql = "SELECT * FROM visits ORDER BY visitDate DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"visits"}, new Callable<List<Visit>>() {
      @Override
      @NonNull
      public List<Visit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Visit> _result = new ArrayList<Visit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Visit _item;
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
  public Object getLastByPatient(final long patientId,
      final Continuation<? super Visit> $completion) {
    final String _sql = "SELECT * FROM visits WHERE patientId = ? ORDER BY visitDate DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, patientId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Visit>() {
      @Override
      @Nullable
      public Visit call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Visit _result;
          if (_cursor.moveToFirst()) {
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
  public Object getById(final long id, final Continuation<? super Visit> $completion) {
    final String _sql = "SELECT * FROM visits WHERE visitId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Visit>() {
      @Override
      @Nullable
      public Visit call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfVisitType = CursorUtil.getColumnIndexOrThrow(_cursor, "visitType");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfChiefComplaint = CursorUtil.getColumnIndexOrThrow(_cursor, "chiefComplaint");
          final int _cursorIndexOfPresentIllness = CursorUtil.getColumnIndexOrThrow(_cursor, "presentIllness");
          final int _cursorIndexOfPatientSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "patientSymptoms");
          final int _cursorIndexOfInspection = CursorUtil.getColumnIndexOrThrow(_cursor, "inspection");
          final int _cursorIndexOfAuscultationOlfaction = CursorUtil.getColumnIndexOrThrow(_cursor, "auscultationOlfaction");
          final int _cursorIndexOfInquiry = CursorUtil.getColumnIndexOrThrow(_cursor, "inquiry");
          final int _cursorIndexOfPalpation = CursorUtil.getColumnIndexOrThrow(_cursor, "palpation");
          final int _cursorIndexOfSyndromeDifferentiation = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeDifferentiation");
          final int _cursorIndexOfTreatmentPrinciple = CursorUtil.getColumnIndexOrThrow(_cursor, "treatmentPrinciple");
          final int _cursorIndexOfSyndromeBasis = CursorUtil.getColumnIndexOrThrow(_cursor, "syndromeBasis");
          final int _cursorIndexOfPrescriptionId = CursorUtil.getColumnIndexOrThrow(_cursor, "prescriptionId");
          final int _cursorIndexOfDoctorAdvice = CursorUtil.getColumnIndexOrThrow(_cursor, "doctorAdvice");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfIsUpgradedToCase = CursorUtil.getColumnIndexOrThrow(_cursor, "isUpgradedToCase");
          final int _cursorIndexOfPreviousVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "previousVisitId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Visit _result;
          if (_cursor.moveToFirst()) {
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final String _tmpVisitType;
            _tmpVisitType = _cursor.getString(_cursorIndexOfVisitType);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpChiefComplaint;
            _tmpChiefComplaint = _cursor.getString(_cursorIndexOfChiefComplaint);
            final String _tmpPresentIllness;
            _tmpPresentIllness = _cursor.getString(_cursorIndexOfPresentIllness);
            final String _tmpPatientSymptoms;
            _tmpPatientSymptoms = _cursor.getString(_cursorIndexOfPatientSymptoms);
            final String _tmpInspection;
            _tmpInspection = _cursor.getString(_cursorIndexOfInspection);
            final String _tmpAuscultationOlfaction;
            _tmpAuscultationOlfaction = _cursor.getString(_cursorIndexOfAuscultationOlfaction);
            final String _tmpInquiry;
            _tmpInquiry = _cursor.getString(_cursorIndexOfInquiry);
            final String _tmpPalpation;
            _tmpPalpation = _cursor.getString(_cursorIndexOfPalpation);
            final String _tmpSyndromeDifferentiation;
            _tmpSyndromeDifferentiation = _cursor.getString(_cursorIndexOfSyndromeDifferentiation);
            final String _tmpTreatmentPrinciple;
            _tmpTreatmentPrinciple = _cursor.getString(_cursorIndexOfTreatmentPrinciple);
            final String _tmpSyndromeBasis;
            _tmpSyndromeBasis = _cursor.getString(_cursorIndexOfSyndromeBasis);
            final long _tmpPrescriptionId;
            _tmpPrescriptionId = _cursor.getLong(_cursorIndexOfPrescriptionId);
            final String _tmpDoctorAdvice;
            _tmpDoctorAdvice = _cursor.getString(_cursorIndexOfDoctorAdvice);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final boolean _tmpIsUpgradedToCase;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUpgradedToCase);
            _tmpIsUpgradedToCase = _tmp != 0;
            final Long _tmpPreviousVisitId;
            if (_cursor.isNull(_cursorIndexOfPreviousVisitId)) {
              _tmpPreviousVisitId = null;
            } else {
              _tmpPreviousVisitId = _cursor.getLong(_cursorIndexOfPreviousVisitId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Visit(_tmpVisitId,_tmpPatientId,_tmpVisitType,_tmpVisitDate,_tmpChiefComplaint,_tmpPresentIllness,_tmpPatientSymptoms,_tmpInspection,_tmpAuscultationOlfaction,_tmpInquiry,_tmpPalpation,_tmpSyndromeDifferentiation,_tmpTreatmentPrinciple,_tmpSyndromeBasis,_tmpPrescriptionId,_tmpDoctorAdvice,_tmpEfficacyEvaluation,_tmpTags,_tmpIsUpgradedToCase,_tmpPreviousVisitId,_tmpCreatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM visits";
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
