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
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tcm.casebook.data.entity.MedicalCase;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MedicalCaseDao_Impl implements MedicalCaseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MedicalCase> __insertionAdapterOfMedicalCase;

  private final EntityDeletionOrUpdateAdapter<MedicalCase> __deletionAdapterOfMedicalCase;

  private final EntityDeletionOrUpdateAdapter<MedicalCase> __updateAdapterOfMedicalCase;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  public MedicalCaseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMedicalCase = new EntityInsertionAdapter<MedicalCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `medical_cases` (`caseId`,`visitId`,`templateId`,`title`,`sections`,`tags`,`efficacyEvaluation`,`difficultyLevel`,`createdAt`,`isMarked`,`updatedAt`,`visitIdsJson`,`personalNote`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MedicalCase entity) {
        statement.bindLong(1, entity.getCaseId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindLong(3, entity.getTemplateId());
        statement.bindString(4, entity.getTitle());
        statement.bindString(5, entity.getSections());
        statement.bindString(6, entity.getTags());
        statement.bindString(7, entity.getEfficacyEvaluation());
        statement.bindString(8, entity.getDifficultyLevel());
        statement.bindLong(9, entity.getCreatedAt());
        final int _tmp = entity.isMarked() ? 1 : 0;
        statement.bindLong(10, _tmp);
        statement.bindLong(11, entity.getUpdatedAt());
        statement.bindString(12, entity.getVisitIdsJson());
        statement.bindString(13, entity.getPersonalNote());
      }
    };
    this.__deletionAdapterOfMedicalCase = new EntityDeletionOrUpdateAdapter<MedicalCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `medical_cases` WHERE `caseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MedicalCase entity) {
        statement.bindLong(1, entity.getCaseId());
      }
    };
    this.__updateAdapterOfMedicalCase = new EntityDeletionOrUpdateAdapter<MedicalCase>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `medical_cases` SET `caseId` = ?,`visitId` = ?,`templateId` = ?,`title` = ?,`sections` = ?,`tags` = ?,`efficacyEvaluation` = ?,`difficultyLevel` = ?,`createdAt` = ?,`isMarked` = ?,`updatedAt` = ?,`visitIdsJson` = ?,`personalNote` = ? WHERE `caseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MedicalCase entity) {
        statement.bindLong(1, entity.getCaseId());
        statement.bindLong(2, entity.getVisitId());
        statement.bindLong(3, entity.getTemplateId());
        statement.bindString(4, entity.getTitle());
        statement.bindString(5, entity.getSections());
        statement.bindString(6, entity.getTags());
        statement.bindString(7, entity.getEfficacyEvaluation());
        statement.bindString(8, entity.getDifficultyLevel());
        statement.bindLong(9, entity.getCreatedAt());
        final int _tmp = entity.isMarked() ? 1 : 0;
        statement.bindLong(10, _tmp);
        statement.bindLong(11, entity.getUpdatedAt());
        statement.bindString(12, entity.getVisitIdsJson());
        statement.bindString(13, entity.getPersonalNote());
        statement.bindLong(14, entity.getCaseId());
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE medical_cases SET isMarked = ? WHERE caseId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final MedicalCase medicalCase,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMedicalCase.insertAndReturnId(medicalCase);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final MedicalCase medicalCase,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMedicalCase.handle(medicalCase);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final MedicalCase medicalCase,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMedicalCase.handle(medicalCase);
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
  public Flow<List<MedicalCase>> getAll() {
    final String _sql = "SELECT * FROM medical_cases ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"medical_cases"}, new Callable<List<MedicalCase>>() {
      @Override
      @NonNull
      public List<MedicalCase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSections = CursorUtil.getColumnIndexOrThrow(_cursor, "sections");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfDifficultyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyLevel");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfVisitIdsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "visitIdsJson");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final List<MedicalCase> _result = new ArrayList<MedicalCase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MedicalCase _item;
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpTemplateId;
            _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSections;
            _tmpSections = _cursor.getString(_cursorIndexOfSections);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpDifficultyLevel;
            _tmpDifficultyLevel = _cursor.getString(_cursorIndexOfDifficultyLevel);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final String _tmpVisitIdsJson;
            _tmpVisitIdsJson = _cursor.getString(_cursorIndexOfVisitIdsJson);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            _item = new MedicalCase(_tmpCaseId,_tmpVisitId,_tmpTemplateId,_tmpTitle,_tmpSections,_tmpTags,_tmpEfficacyEvaluation,_tmpDifficultyLevel,_tmpCreatedAt,_tmpIsMarked,_tmpUpdatedAt,_tmpVisitIdsJson,_tmpPersonalNote);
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
  public Object getById(final long id, final Continuation<? super MedicalCase> $completion) {
    final String _sql = "SELECT * FROM medical_cases WHERE caseId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MedicalCase>() {
      @Override
      @Nullable
      public MedicalCase call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSections = CursorUtil.getColumnIndexOrThrow(_cursor, "sections");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfDifficultyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyLevel");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfVisitIdsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "visitIdsJson");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final MedicalCase _result;
          if (_cursor.moveToFirst()) {
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpTemplateId;
            _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSections;
            _tmpSections = _cursor.getString(_cursorIndexOfSections);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpDifficultyLevel;
            _tmpDifficultyLevel = _cursor.getString(_cursorIndexOfDifficultyLevel);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final String _tmpVisitIdsJson;
            _tmpVisitIdsJson = _cursor.getString(_cursorIndexOfVisitIdsJson);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            _result = new MedicalCase(_tmpCaseId,_tmpVisitId,_tmpTemplateId,_tmpTitle,_tmpSections,_tmpTags,_tmpEfficacyEvaluation,_tmpDifficultyLevel,_tmpCreatedAt,_tmpIsMarked,_tmpUpdatedAt,_tmpVisitIdsJson,_tmpPersonalNote);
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
  public Object getByVisit(final long visitId,
      final Continuation<? super MedicalCase> $completion) {
    final String _sql = "SELECT * FROM medical_cases WHERE visitId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, visitId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MedicalCase>() {
      @Override
      @Nullable
      public MedicalCase call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSections = CursorUtil.getColumnIndexOrThrow(_cursor, "sections");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfDifficultyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyLevel");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfVisitIdsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "visitIdsJson");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final MedicalCase _result;
          if (_cursor.moveToFirst()) {
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpTemplateId;
            _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSections;
            _tmpSections = _cursor.getString(_cursorIndexOfSections);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpDifficultyLevel;
            _tmpDifficultyLevel = _cursor.getString(_cursorIndexOfDifficultyLevel);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final String _tmpVisitIdsJson;
            _tmpVisitIdsJson = _cursor.getString(_cursorIndexOfVisitIdsJson);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            _result = new MedicalCase(_tmpCaseId,_tmpVisitId,_tmpTemplateId,_tmpTitle,_tmpSections,_tmpTags,_tmpEfficacyEvaluation,_tmpDifficultyLevel,_tmpCreatedAt,_tmpIsMarked,_tmpUpdatedAt,_tmpVisitIdsJson,_tmpPersonalNote);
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
      final Continuation<? super List<MedicalCase>> $completion) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM medical_cases WHERE visitId IN (");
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
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MedicalCase>>() {
      @Override
      @NonNull
      public List<MedicalCase> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "caseId");
          final int _cursorIndexOfVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "visitId");
          final int _cursorIndexOfTemplateId = CursorUtil.getColumnIndexOrThrow(_cursor, "templateId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSections = CursorUtil.getColumnIndexOrThrow(_cursor, "sections");
          final int _cursorIndexOfTags = CursorUtil.getColumnIndexOrThrow(_cursor, "tags");
          final int _cursorIndexOfEfficacyEvaluation = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacyEvaluation");
          final int _cursorIndexOfDifficultyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyLevel");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfVisitIdsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "visitIdsJson");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final List<MedicalCase> _result = new ArrayList<MedicalCase>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MedicalCase _item_1;
            final long _tmpCaseId;
            _tmpCaseId = _cursor.getLong(_cursorIndexOfCaseId);
            final long _tmpVisitId;
            _tmpVisitId = _cursor.getLong(_cursorIndexOfVisitId);
            final long _tmpTemplateId;
            _tmpTemplateId = _cursor.getLong(_cursorIndexOfTemplateId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSections;
            _tmpSections = _cursor.getString(_cursorIndexOfSections);
            final String _tmpTags;
            _tmpTags = _cursor.getString(_cursorIndexOfTags);
            final String _tmpEfficacyEvaluation;
            _tmpEfficacyEvaluation = _cursor.getString(_cursorIndexOfEfficacyEvaluation);
            final String _tmpDifficultyLevel;
            _tmpDifficultyLevel = _cursor.getString(_cursorIndexOfDifficultyLevel);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final boolean _tmpIsMarked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final String _tmpVisitIdsJson;
            _tmpVisitIdsJson = _cursor.getString(_cursorIndexOfVisitIdsJson);
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            _item_1 = new MedicalCase(_tmpCaseId,_tmpVisitId,_tmpTemplateId,_tmpTitle,_tmpSections,_tmpTags,_tmpEfficacyEvaluation,_tmpDifficultyLevel,_tmpCreatedAt,_tmpIsMarked,_tmpUpdatedAt,_tmpVisitIdsJson,_tmpPersonalNote);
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

  @Override
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM medical_cases";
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
