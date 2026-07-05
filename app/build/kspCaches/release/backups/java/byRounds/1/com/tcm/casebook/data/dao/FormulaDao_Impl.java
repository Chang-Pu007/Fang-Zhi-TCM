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
import com.tcm.casebook.data.entity.Formula;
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
public final class FormulaDao_Impl implements FormulaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Formula> __insertionAdapterOfFormula;

  private final EntityDeletionOrUpdateAdapter<Formula> __deletionAdapterOfFormula;

  private final EntityDeletionOrUpdateAdapter<Formula> __updateAdapterOfFormula;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  private final SharedSQLiteStatement __preparedStmtOfResetAllPresets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllCustom;

  public FormulaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFormula = new EntityInsertionAdapter<Formula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `formulas` (`formulaId`,`name`,`category`,`subCategory`,`dosageForm`,`source`,`formulaSong`,`originalComposition`,`dosagePerTime`,`efficacy`,`indication`,`differentiationPoints`,`composition`,`analysis`,`bookId`,`chapterId`,`pageNumber`,`originalText`,`sourceType`,`isDeleted`,`isMarked`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Formula entity) {
        statement.bindLong(1, entity.getFormulaId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getSubCategory());
        statement.bindString(5, entity.getDosageForm());
        statement.bindString(6, entity.getSource());
        statement.bindString(7, entity.getFormulaSong());
        statement.bindString(8, entity.getOriginalComposition());
        statement.bindString(9, entity.getDosagePerTime());
        statement.bindString(10, entity.getEfficacy());
        statement.bindString(11, entity.getIndication());
        statement.bindString(12, entity.getDifferentiationPoints());
        statement.bindString(13, entity.getComposition());
        statement.bindString(14, entity.getAnalysis());
        if (entity.getBookId() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getBookId());
        }
        if (entity.getChapterId() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getChapterId());
        }
        statement.bindString(17, entity.getPageNumber());
        statement.bindString(18, entity.getOriginalText());
        statement.bindString(19, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(20, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        if (entity.getPresetId() == null) {
          statement.bindNull(22);
        } else {
          statement.bindLong(22, entity.getPresetId());
        }
        statement.bindLong(23, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfFormula = new EntityDeletionOrUpdateAdapter<Formula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `formulas` WHERE `formulaId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Formula entity) {
        statement.bindLong(1, entity.getFormulaId());
      }
    };
    this.__updateAdapterOfFormula = new EntityDeletionOrUpdateAdapter<Formula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `formulas` SET `formulaId` = ?,`name` = ?,`category` = ?,`subCategory` = ?,`dosageForm` = ?,`source` = ?,`formulaSong` = ?,`originalComposition` = ?,`dosagePerTime` = ?,`efficacy` = ?,`indication` = ?,`differentiationPoints` = ?,`composition` = ?,`analysis` = ?,`bookId` = ?,`chapterId` = ?,`pageNumber` = ?,`originalText` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ?,`presetId` = ?,`updatedAt` = ? WHERE `formulaId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Formula entity) {
        statement.bindLong(1, entity.getFormulaId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getSubCategory());
        statement.bindString(5, entity.getDosageForm());
        statement.bindString(6, entity.getSource());
        statement.bindString(7, entity.getFormulaSong());
        statement.bindString(8, entity.getOriginalComposition());
        statement.bindString(9, entity.getDosagePerTime());
        statement.bindString(10, entity.getEfficacy());
        statement.bindString(11, entity.getIndication());
        statement.bindString(12, entity.getDifferentiationPoints());
        statement.bindString(13, entity.getComposition());
        statement.bindString(14, entity.getAnalysis());
        if (entity.getBookId() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getBookId());
        }
        if (entity.getChapterId() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getChapterId());
        }
        statement.bindString(17, entity.getPageNumber());
        statement.bindString(18, entity.getOriginalText());
        statement.bindString(19, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(20, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        if (entity.getPresetId() == null) {
          statement.bindNull(22);
        } else {
          statement.bindLong(22, entity.getPresetId());
        }
        statement.bindLong(23, entity.getUpdatedAt());
        statement.bindLong(24, entity.getFormulaId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE formulas SET isDeleted = 1 WHERE formulaId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE formulas SET isMarked = ? WHERE formulaId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetAllPresets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE formulas SET isDeleted = 0 WHERE sourceType = '预置'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM formulas WHERE sourceType = '自定义'";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Formula formula, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFormula.insertAndReturnId(formula);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Formula formula, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfFormula.handle(formula);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Formula formula, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFormula.handle(formula);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDelete(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDelete.acquire();
        int _argIndex = 1;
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
          __preparedStmtOfSoftDelete.release(_stmt);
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
  public Object resetAllPresets(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetAllPresets.acquire();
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
          __preparedStmtOfResetAllPresets.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllCustom(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllCustom.acquire();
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
          __preparedStmtOfDeleteAllCustom.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Formula>> getAll() {
    final String _sql = "SELECT * FROM formulas WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"formulas"}, new Callable<List<Formula>>() {
      @Override
      @NonNull
      public List<Formula> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfFormulaId = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfFormulaSong = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaSong");
          final int _cursorIndexOfOriginalComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "originalComposition");
          final int _cursorIndexOfDosagePerTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagePerTime");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfDifferentiationPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "differentiationPoints");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfPageNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "pageNumber");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Formula> _result = new ArrayList<Formula>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Formula _item;
            final long _tmpFormulaId;
            _tmpFormulaId = _cursor.getLong(_cursorIndexOfFormulaId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpFormulaSong;
            _tmpFormulaSong = _cursor.getString(_cursorIndexOfFormulaSong);
            final String _tmpOriginalComposition;
            _tmpOriginalComposition = _cursor.getString(_cursorIndexOfOriginalComposition);
            final String _tmpDosagePerTime;
            _tmpDosagePerTime = _cursor.getString(_cursorIndexOfDosagePerTime);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpDifferentiationPoints;
            _tmpDifferentiationPoints = _cursor.getString(_cursorIndexOfDifferentiationPoints);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpAnalysis;
            _tmpAnalysis = _cursor.getString(_cursorIndexOfAnalysis);
            final Long _tmpBookId;
            if (_cursor.isNull(_cursorIndexOfBookId)) {
              _tmpBookId = null;
            } else {
              _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            }
            final Long _tmpChapterId;
            if (_cursor.isNull(_cursorIndexOfChapterId)) {
              _tmpChapterId = null;
            } else {
              _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            }
            final String _tmpPageNumber;
            _tmpPageNumber = _cursor.getString(_cursorIndexOfPageNumber);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Formula(_tmpFormulaId,_tmpName,_tmpCategory,_tmpSubCategory,_tmpDosageForm,_tmpSource,_tmpFormulaSong,_tmpOriginalComposition,_tmpDosagePerTime,_tmpEfficacy,_tmpIndication,_tmpDifferentiationPoints,_tmpComposition,_tmpAnalysis,_tmpBookId,_tmpChapterId,_tmpPageNumber,_tmpOriginalText,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<Formula>> search(final String keyword) {
    final String _sql = "SELECT * FROM formulas WHERE isDeleted = 0 AND name LIKE '%' || ? || '%' ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"formulas"}, new Callable<List<Formula>>() {
      @Override
      @NonNull
      public List<Formula> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfFormulaId = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfFormulaSong = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaSong");
          final int _cursorIndexOfOriginalComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "originalComposition");
          final int _cursorIndexOfDosagePerTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagePerTime");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfDifferentiationPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "differentiationPoints");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfPageNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "pageNumber");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Formula> _result = new ArrayList<Formula>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Formula _item;
            final long _tmpFormulaId;
            _tmpFormulaId = _cursor.getLong(_cursorIndexOfFormulaId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpFormulaSong;
            _tmpFormulaSong = _cursor.getString(_cursorIndexOfFormulaSong);
            final String _tmpOriginalComposition;
            _tmpOriginalComposition = _cursor.getString(_cursorIndexOfOriginalComposition);
            final String _tmpDosagePerTime;
            _tmpDosagePerTime = _cursor.getString(_cursorIndexOfDosagePerTime);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpDifferentiationPoints;
            _tmpDifferentiationPoints = _cursor.getString(_cursorIndexOfDifferentiationPoints);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpAnalysis;
            _tmpAnalysis = _cursor.getString(_cursorIndexOfAnalysis);
            final Long _tmpBookId;
            if (_cursor.isNull(_cursorIndexOfBookId)) {
              _tmpBookId = null;
            } else {
              _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            }
            final Long _tmpChapterId;
            if (_cursor.isNull(_cursorIndexOfChapterId)) {
              _tmpChapterId = null;
            } else {
              _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            }
            final String _tmpPageNumber;
            _tmpPageNumber = _cursor.getString(_cursorIndexOfPageNumber);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Formula(_tmpFormulaId,_tmpName,_tmpCategory,_tmpSubCategory,_tmpDosageForm,_tmpSource,_tmpFormulaSong,_tmpOriginalComposition,_tmpDosagePerTime,_tmpEfficacy,_tmpIndication,_tmpDifferentiationPoints,_tmpComposition,_tmpAnalysis,_tmpBookId,_tmpChapterId,_tmpPageNumber,_tmpOriginalText,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<Formula>> getByBook(final long bookId) {
    final String _sql = "SELECT * FROM formulas WHERE isDeleted = 0 AND bookId = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, bookId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"formulas"}, new Callable<List<Formula>>() {
      @Override
      @NonNull
      public List<Formula> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfFormulaId = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfFormulaSong = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaSong");
          final int _cursorIndexOfOriginalComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "originalComposition");
          final int _cursorIndexOfDosagePerTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagePerTime");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfDifferentiationPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "differentiationPoints");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfPageNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "pageNumber");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Formula> _result = new ArrayList<Formula>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Formula _item;
            final long _tmpFormulaId;
            _tmpFormulaId = _cursor.getLong(_cursorIndexOfFormulaId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpFormulaSong;
            _tmpFormulaSong = _cursor.getString(_cursorIndexOfFormulaSong);
            final String _tmpOriginalComposition;
            _tmpOriginalComposition = _cursor.getString(_cursorIndexOfOriginalComposition);
            final String _tmpDosagePerTime;
            _tmpDosagePerTime = _cursor.getString(_cursorIndexOfDosagePerTime);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpDifferentiationPoints;
            _tmpDifferentiationPoints = _cursor.getString(_cursorIndexOfDifferentiationPoints);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpAnalysis;
            _tmpAnalysis = _cursor.getString(_cursorIndexOfAnalysis);
            final Long _tmpBookId;
            if (_cursor.isNull(_cursorIndexOfBookId)) {
              _tmpBookId = null;
            } else {
              _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            }
            final Long _tmpChapterId;
            if (_cursor.isNull(_cursorIndexOfChapterId)) {
              _tmpChapterId = null;
            } else {
              _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            }
            final String _tmpPageNumber;
            _tmpPageNumber = _cursor.getString(_cursorIndexOfPageNumber);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Formula(_tmpFormulaId,_tmpName,_tmpCategory,_tmpSubCategory,_tmpDosageForm,_tmpSource,_tmpFormulaSong,_tmpOriginalComposition,_tmpDosagePerTime,_tmpEfficacy,_tmpIndication,_tmpDifferentiationPoints,_tmpComposition,_tmpAnalysis,_tmpBookId,_tmpChapterId,_tmpPageNumber,_tmpOriginalText,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<Formula>> getByChapter(final long chapterId) {
    final String _sql = "SELECT * FROM formulas WHERE isDeleted = 0 AND chapterId = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chapterId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"formulas"}, new Callable<List<Formula>>() {
      @Override
      @NonNull
      public List<Formula> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfFormulaId = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfFormulaSong = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaSong");
          final int _cursorIndexOfOriginalComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "originalComposition");
          final int _cursorIndexOfDosagePerTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagePerTime");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfDifferentiationPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "differentiationPoints");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfPageNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "pageNumber");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Formula> _result = new ArrayList<Formula>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Formula _item;
            final long _tmpFormulaId;
            _tmpFormulaId = _cursor.getLong(_cursorIndexOfFormulaId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpFormulaSong;
            _tmpFormulaSong = _cursor.getString(_cursorIndexOfFormulaSong);
            final String _tmpOriginalComposition;
            _tmpOriginalComposition = _cursor.getString(_cursorIndexOfOriginalComposition);
            final String _tmpDosagePerTime;
            _tmpDosagePerTime = _cursor.getString(_cursorIndexOfDosagePerTime);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpDifferentiationPoints;
            _tmpDifferentiationPoints = _cursor.getString(_cursorIndexOfDifferentiationPoints);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpAnalysis;
            _tmpAnalysis = _cursor.getString(_cursorIndexOfAnalysis);
            final Long _tmpBookId;
            if (_cursor.isNull(_cursorIndexOfBookId)) {
              _tmpBookId = null;
            } else {
              _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            }
            final Long _tmpChapterId;
            if (_cursor.isNull(_cursorIndexOfChapterId)) {
              _tmpChapterId = null;
            } else {
              _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            }
            final String _tmpPageNumber;
            _tmpPageNumber = _cursor.getString(_cursorIndexOfPageNumber);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Formula(_tmpFormulaId,_tmpName,_tmpCategory,_tmpSubCategory,_tmpDosageForm,_tmpSource,_tmpFormulaSong,_tmpOriginalComposition,_tmpDosagePerTime,_tmpEfficacy,_tmpIndication,_tmpDifferentiationPoints,_tmpComposition,_tmpAnalysis,_tmpBookId,_tmpChapterId,_tmpPageNumber,_tmpOriginalText,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super Formula> $completion) {
    final String _sql = "SELECT * FROM formulas WHERE formulaId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Formula>() {
      @Override
      @Nullable
      public Formula call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfFormulaId = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSubCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "subCategory");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfFormulaSong = CursorUtil.getColumnIndexOrThrow(_cursor, "formulaSong");
          final int _cursorIndexOfOriginalComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "originalComposition");
          final int _cursorIndexOfDosagePerTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dosagePerTime");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfDifferentiationPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "differentiationPoints");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis");
          final int _cursorIndexOfBookId = CursorUtil.getColumnIndexOrThrow(_cursor, "bookId");
          final int _cursorIndexOfChapterId = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterId");
          final int _cursorIndexOfPageNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "pageNumber");
          final int _cursorIndexOfOriginalText = CursorUtil.getColumnIndexOrThrow(_cursor, "originalText");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Formula _result;
          if (_cursor.moveToFirst()) {
            final long _tmpFormulaId;
            _tmpFormulaId = _cursor.getLong(_cursorIndexOfFormulaId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSubCategory;
            _tmpSubCategory = _cursor.getString(_cursorIndexOfSubCategory);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpFormulaSong;
            _tmpFormulaSong = _cursor.getString(_cursorIndexOfFormulaSong);
            final String _tmpOriginalComposition;
            _tmpOriginalComposition = _cursor.getString(_cursorIndexOfOriginalComposition);
            final String _tmpDosagePerTime;
            _tmpDosagePerTime = _cursor.getString(_cursorIndexOfDosagePerTime);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpDifferentiationPoints;
            _tmpDifferentiationPoints = _cursor.getString(_cursorIndexOfDifferentiationPoints);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpAnalysis;
            _tmpAnalysis = _cursor.getString(_cursorIndexOfAnalysis);
            final Long _tmpBookId;
            if (_cursor.isNull(_cursorIndexOfBookId)) {
              _tmpBookId = null;
            } else {
              _tmpBookId = _cursor.getLong(_cursorIndexOfBookId);
            }
            final Long _tmpChapterId;
            if (_cursor.isNull(_cursorIndexOfChapterId)) {
              _tmpChapterId = null;
            } else {
              _tmpChapterId = _cursor.getLong(_cursorIndexOfChapterId);
            }
            final String _tmpPageNumber;
            _tmpPageNumber = _cursor.getString(_cursorIndexOfPageNumber);
            final String _tmpOriginalText;
            _tmpOriginalText = _cursor.getString(_cursorIndexOfOriginalText);
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp != 0;
            final boolean _tmpIsMarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_1 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Formula(_tmpFormulaId,_tmpName,_tmpCategory,_tmpSubCategory,_tmpDosageForm,_tmpSource,_tmpFormulaSong,_tmpOriginalComposition,_tmpDosagePerTime,_tmpEfficacy,_tmpIndication,_tmpDifferentiationPoints,_tmpComposition,_tmpAnalysis,_tmpBookId,_tmpChapterId,_tmpPageNumber,_tmpOriginalText,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM formulas";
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
