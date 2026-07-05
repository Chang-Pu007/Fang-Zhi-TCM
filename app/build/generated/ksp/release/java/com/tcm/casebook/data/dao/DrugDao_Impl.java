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
import com.tcm.casebook.data.entity.Drug;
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
public final class DrugDao_Impl implements DrugDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Drug> __insertionAdapterOfDrug;

  private final EntityDeletionOrUpdateAdapter<Drug> __deletionAdapterOfDrug;

  private final EntityDeletionOrUpdateAdapter<Drug> __updateAdapterOfDrug;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  private final SharedSQLiteStatement __preparedStmtOfLinkToClassic;

  public DrugDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDrug = new EntityInsertionAdapter<Drug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `drugs` (`drugId`,`name`,`category`,`property`,`flavor`,`toxicity`,`meridian`,`drugIntroduction`,`usageDosage`,`efficacy`,`precautions`,`classicAnnotations`,`modernResearch`,`linkedClassicId`,`sourceType`,`isDeleted`,`isMarked`,`sortOrder`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Drug entity) {
        statement.bindLong(1, entity.getDrugId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getProperty());
        statement.bindString(5, entity.getFlavor());
        statement.bindString(6, entity.getToxicity());
        statement.bindString(7, entity.getMeridian());
        statement.bindString(8, entity.getDrugIntroduction());
        statement.bindString(9, entity.getUsageDosage());
        statement.bindString(10, entity.getEfficacy());
        statement.bindString(11, entity.getPrecautions());
        statement.bindString(12, entity.getClassicAnnotations());
        statement.bindString(13, entity.getModernResearch());
        if (entity.getLinkedClassicId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getLinkedClassicId());
        }
        statement.bindString(15, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(16, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(17, _tmp_1);
        statement.bindLong(18, entity.getSortOrder());
        statement.bindLong(19, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfDrug = new EntityDeletionOrUpdateAdapter<Drug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `drugs` WHERE `drugId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Drug entity) {
        statement.bindLong(1, entity.getDrugId());
      }
    };
    this.__updateAdapterOfDrug = new EntityDeletionOrUpdateAdapter<Drug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `drugs` SET `drugId` = ?,`name` = ?,`category` = ?,`property` = ?,`flavor` = ?,`toxicity` = ?,`meridian` = ?,`drugIntroduction` = ?,`usageDosage` = ?,`efficacy` = ?,`precautions` = ?,`classicAnnotations` = ?,`modernResearch` = ?,`linkedClassicId` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ?,`sortOrder` = ?,`updatedAt` = ? WHERE `drugId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Drug entity) {
        statement.bindLong(1, entity.getDrugId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getProperty());
        statement.bindString(5, entity.getFlavor());
        statement.bindString(6, entity.getToxicity());
        statement.bindString(7, entity.getMeridian());
        statement.bindString(8, entity.getDrugIntroduction());
        statement.bindString(9, entity.getUsageDosage());
        statement.bindString(10, entity.getEfficacy());
        statement.bindString(11, entity.getPrecautions());
        statement.bindString(12, entity.getClassicAnnotations());
        statement.bindString(13, entity.getModernResearch());
        if (entity.getLinkedClassicId() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getLinkedClassicId());
        }
        statement.bindString(15, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(16, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(17, _tmp_1);
        statement.bindLong(18, entity.getSortOrder());
        statement.bindLong(19, entity.getUpdatedAt());
        statement.bindLong(20, entity.getDrugId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE drugs SET isDeleted = 1 WHERE drugId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE drugs SET isMarked = ? WHERE drugId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfLinkToClassic = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE drugs SET linkedClassicId = ? WHERE drugId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Drug drug, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDrug.insertAndReturnId(drug);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<Drug> drugs,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfDrug.insertAndReturnIdsList(drugs);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Drug drug, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfDrug.handle(drug);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Drug drug, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDrug.handle(drug);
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
  public Object linkToClassic(final long drugId, final Long classicId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfLinkToClassic.acquire();
        int _argIndex = 1;
        if (classicId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, classicId);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, drugId);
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
          __preparedStmtOfLinkToClassic.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Drug>> getAll() {
    final String _sql = "SELECT * FROM drugs WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"drugs"}, new Callable<List<Drug>>() {
      @Override
      @NonNull
      public List<Drug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Drug> _result = new ArrayList<Drug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Drug _item;
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
  public Flow<List<Drug>> search(final String keyword) {
    final String _sql = "SELECT * FROM drugs WHERE isDeleted = 0 AND (name LIKE '%' || ? || '%' OR efficacy LIKE '%' || ? || '%' OR category LIKE '%' || ? || '%') ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 3;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"drugs"}, new Callable<List<Drug>>() {
      @Override
      @NonNull
      public List<Drug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Drug> _result = new ArrayList<Drug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Drug _item;
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
  public Flow<List<Drug>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM drugs WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"drugs"}, new Callable<List<Drug>>() {
      @Override
      @NonNull
      public List<Drug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Drug> _result = new ArrayList<Drug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Drug _item;
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
  public Flow<List<Drug>> getByProperty(final String property) {
    final String _sql = "SELECT * FROM drugs WHERE isDeleted = 0 AND property = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, property);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"drugs"}, new Callable<List<Drug>>() {
      @Override
      @NonNull
      public List<Drug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Drug> _result = new ArrayList<Drug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Drug _item;
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super Drug> $completion) {
    final String _sql = "SELECT * FROM drugs WHERE drugId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Drug>() {
      @Override
      @Nullable
      public Drug call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Drug _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
  public Object getByName(final String name, final Continuation<? super Drug> $completion) {
    final String _sql = "SELECT * FROM drugs WHERE isDeleted = 0 AND name = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Drug>() {
      @Override
      @Nullable
      public Drug call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "drugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDrugIntroduction = CursorUtil.getColumnIndexOrThrow(_cursor, "drugIntroduction");
          final int _cursorIndexOfUsageDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDosage");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfPrecautions = CursorUtil.getColumnIndexOrThrow(_cursor, "precautions");
          final int _cursorIndexOfClassicAnnotations = CursorUtil.getColumnIndexOrThrow(_cursor, "classicAnnotations");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfLinkedClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedClassicId");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Drug _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDrugId;
            _tmpDrugId = _cursor.getLong(_cursorIndexOfDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final String _tmpDrugIntroduction;
            _tmpDrugIntroduction = _cursor.getString(_cursorIndexOfDrugIntroduction);
            final String _tmpUsageDosage;
            _tmpUsageDosage = _cursor.getString(_cursorIndexOfUsageDosage);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpPrecautions;
            _tmpPrecautions = _cursor.getString(_cursorIndexOfPrecautions);
            final String _tmpClassicAnnotations;
            _tmpClassicAnnotations = _cursor.getString(_cursorIndexOfClassicAnnotations);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final Long _tmpLinkedClassicId;
            if (_cursor.isNull(_cursorIndexOfLinkedClassicId)) {
              _tmpLinkedClassicId = null;
            } else {
              _tmpLinkedClassicId = _cursor.getLong(_cursorIndexOfLinkedClassicId);
            }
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
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Drug(_tmpDrugId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpToxicity,_tmpMeridian,_tmpDrugIntroduction,_tmpUsageDosage,_tmpEfficacy,_tmpPrecautions,_tmpClassicAnnotations,_tmpModernResearch,_tmpLinkedClassicId,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpSortOrder,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM drugs";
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
