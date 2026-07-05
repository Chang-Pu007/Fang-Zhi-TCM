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
import com.tcm.casebook.data.entity.Herb;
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
public final class HerbDao_Impl implements HerbDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Herb> __insertionAdapterOfHerb;

  private final EntityDeletionOrUpdateAdapter<Herb> __deletionAdapterOfHerb;

  private final EntityDeletionOrUpdateAdapter<Herb> __updateAdapterOfHerb;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  private final SharedSQLiteStatement __preparedStmtOfResetAllPresets;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllCustom;

  public HerbDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHerb = new EntityInsertionAdapter<Herb>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `herbs` (`herbId`,`name`,`category`,`property`,`flavor`,`meridian`,`dosageMin`,`dosageMax`,`usageDetail`,`contraindications`,`attentionDetail`,`efficacy`,`processingVarieties`,`attachedHerbs`,`sourceClassics`,`classicExcerpts`,`modernResearch`,`notes`,`toxicity`,`isToxic`,`sourceType`,`isDeleted`,`isMarked`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Herb entity) {
        statement.bindLong(1, entity.getHerbId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getProperty());
        statement.bindString(5, entity.getFlavor());
        statement.bindString(6, entity.getMeridian());
        statement.bindDouble(7, entity.getDosageMin());
        statement.bindDouble(8, entity.getDosageMax());
        statement.bindString(9, entity.getUsageDetail());
        statement.bindString(10, entity.getContraindications());
        statement.bindString(11, entity.getAttentionDetail());
        statement.bindString(12, entity.getEfficacy());
        statement.bindString(13, entity.getProcessingVarieties());
        statement.bindString(14, entity.getAttachedHerbs());
        statement.bindString(15, entity.getSourceClassics());
        statement.bindString(16, entity.getClassicExcerpts());
        statement.bindString(17, entity.getModernResearch());
        statement.bindString(18, entity.getNotes());
        statement.bindString(19, entity.getToxicity());
        final int _tmp = entity.isToxic() ? 1 : 0;
        statement.bindLong(20, _tmp);
        statement.bindString(21, entity.getSourceType());
        final int _tmp_1 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(22, _tmp_1);
        final int _tmp_2 = entity.isMarked() ? 1 : 0;
        statement.bindLong(23, _tmp_2);
        if (entity.getPresetId() == null) {
          statement.bindNull(24);
        } else {
          statement.bindLong(24, entity.getPresetId());
        }
        statement.bindLong(25, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfHerb = new EntityDeletionOrUpdateAdapter<Herb>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `herbs` WHERE `herbId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Herb entity) {
        statement.bindLong(1, entity.getHerbId());
      }
    };
    this.__updateAdapterOfHerb = new EntityDeletionOrUpdateAdapter<Herb>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `herbs` SET `herbId` = ?,`name` = ?,`category` = ?,`property` = ?,`flavor` = ?,`meridian` = ?,`dosageMin` = ?,`dosageMax` = ?,`usageDetail` = ?,`contraindications` = ?,`attentionDetail` = ?,`efficacy` = ?,`processingVarieties` = ?,`attachedHerbs` = ?,`sourceClassics` = ?,`classicExcerpts` = ?,`modernResearch` = ?,`notes` = ?,`toxicity` = ?,`isToxic` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ?,`presetId` = ?,`updatedAt` = ? WHERE `herbId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Herb entity) {
        statement.bindLong(1, entity.getHerbId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getProperty());
        statement.bindString(5, entity.getFlavor());
        statement.bindString(6, entity.getMeridian());
        statement.bindDouble(7, entity.getDosageMin());
        statement.bindDouble(8, entity.getDosageMax());
        statement.bindString(9, entity.getUsageDetail());
        statement.bindString(10, entity.getContraindications());
        statement.bindString(11, entity.getAttentionDetail());
        statement.bindString(12, entity.getEfficacy());
        statement.bindString(13, entity.getProcessingVarieties());
        statement.bindString(14, entity.getAttachedHerbs());
        statement.bindString(15, entity.getSourceClassics());
        statement.bindString(16, entity.getClassicExcerpts());
        statement.bindString(17, entity.getModernResearch());
        statement.bindString(18, entity.getNotes());
        statement.bindString(19, entity.getToxicity());
        final int _tmp = entity.isToxic() ? 1 : 0;
        statement.bindLong(20, _tmp);
        statement.bindString(21, entity.getSourceType());
        final int _tmp_1 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(22, _tmp_1);
        final int _tmp_2 = entity.isMarked() ? 1 : 0;
        statement.bindLong(23, _tmp_2);
        if (entity.getPresetId() == null) {
          statement.bindNull(24);
        } else {
          statement.bindLong(24, entity.getPresetId());
        }
        statement.bindLong(25, entity.getUpdatedAt());
        statement.bindLong(26, entity.getHerbId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE herbs SET isDeleted = 1 WHERE herbId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE herbs SET isMarked = ? WHERE herbId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetAllPresets = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE herbs SET isDeleted = 0 WHERE sourceType = '预置'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM herbs WHERE sourceType = '自定义'";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Herb herb, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfHerb.insertAndReturnId(herb);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Herb herb, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfHerb.handle(herb);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Herb herb, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHerb.handle(herb);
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
  public Flow<List<Herb>> getAll() {
    final String _sql = "SELECT * FROM herbs WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbs"}, new Callable<List<Herb>>() {
      @Override
      @NonNull
      public List<Herb> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfHerbId = CursorUtil.getColumnIndexOrThrow(_cursor, "herbId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDosageMin = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMin");
          final int _cursorIndexOfDosageMax = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMax");
          final int _cursorIndexOfUsageDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDetail");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfAttentionDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "attentionDetail");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfProcessingVarieties = CursorUtil.getColumnIndexOrThrow(_cursor, "processingVarieties");
          final int _cursorIndexOfAttachedHerbs = CursorUtil.getColumnIndexOrThrow(_cursor, "attachedHerbs");
          final int _cursorIndexOfSourceClassics = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceClassics");
          final int _cursorIndexOfClassicExcerpts = CursorUtil.getColumnIndexOrThrow(_cursor, "classicExcerpts");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Herb> _result = new ArrayList<Herb>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Herb _item;
            final long _tmpHerbId;
            _tmpHerbId = _cursor.getLong(_cursorIndexOfHerbId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final float _tmpDosageMin;
            _tmpDosageMin = _cursor.getFloat(_cursorIndexOfDosageMin);
            final float _tmpDosageMax;
            _tmpDosageMax = _cursor.getFloat(_cursorIndexOfDosageMax);
            final String _tmpUsageDetail;
            _tmpUsageDetail = _cursor.getString(_cursorIndexOfUsageDetail);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpAttentionDetail;
            _tmpAttentionDetail = _cursor.getString(_cursorIndexOfAttentionDetail);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpProcessingVarieties;
            _tmpProcessingVarieties = _cursor.getString(_cursorIndexOfProcessingVarieties);
            final String _tmpAttachedHerbs;
            _tmpAttachedHerbs = _cursor.getString(_cursorIndexOfAttachedHerbs);
            final String _tmpSourceClassics;
            _tmpSourceClassics = _cursor.getString(_cursorIndexOfSourceClassics);
            final String _tmpClassicExcerpts;
            _tmpClassicExcerpts = _cursor.getString(_cursorIndexOfClassicExcerpts);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final boolean _tmpIsToxic;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsToxic);
            _tmpIsToxic = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_1 != 0;
            final boolean _tmpIsMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_2 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Herb(_tmpHerbId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpToxicity,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<Herb>> search(final String keyword) {
    final String _sql = "SELECT * FROM herbs WHERE isDeleted = 0 AND (name LIKE '%' || ? || '%' OR efficacy LIKE '%' || ? || '%') ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbs"}, new Callable<List<Herb>>() {
      @Override
      @NonNull
      public List<Herb> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfHerbId = CursorUtil.getColumnIndexOrThrow(_cursor, "herbId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDosageMin = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMin");
          final int _cursorIndexOfDosageMax = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMax");
          final int _cursorIndexOfUsageDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDetail");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfAttentionDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "attentionDetail");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfProcessingVarieties = CursorUtil.getColumnIndexOrThrow(_cursor, "processingVarieties");
          final int _cursorIndexOfAttachedHerbs = CursorUtil.getColumnIndexOrThrow(_cursor, "attachedHerbs");
          final int _cursorIndexOfSourceClassics = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceClassics");
          final int _cursorIndexOfClassicExcerpts = CursorUtil.getColumnIndexOrThrow(_cursor, "classicExcerpts");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Herb> _result = new ArrayList<Herb>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Herb _item;
            final long _tmpHerbId;
            _tmpHerbId = _cursor.getLong(_cursorIndexOfHerbId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final float _tmpDosageMin;
            _tmpDosageMin = _cursor.getFloat(_cursorIndexOfDosageMin);
            final float _tmpDosageMax;
            _tmpDosageMax = _cursor.getFloat(_cursorIndexOfDosageMax);
            final String _tmpUsageDetail;
            _tmpUsageDetail = _cursor.getString(_cursorIndexOfUsageDetail);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpAttentionDetail;
            _tmpAttentionDetail = _cursor.getString(_cursorIndexOfAttentionDetail);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpProcessingVarieties;
            _tmpProcessingVarieties = _cursor.getString(_cursorIndexOfProcessingVarieties);
            final String _tmpAttachedHerbs;
            _tmpAttachedHerbs = _cursor.getString(_cursorIndexOfAttachedHerbs);
            final String _tmpSourceClassics;
            _tmpSourceClassics = _cursor.getString(_cursorIndexOfSourceClassics);
            final String _tmpClassicExcerpts;
            _tmpClassicExcerpts = _cursor.getString(_cursorIndexOfClassicExcerpts);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final boolean _tmpIsToxic;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsToxic);
            _tmpIsToxic = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_1 != 0;
            final boolean _tmpIsMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_2 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Herb(_tmpHerbId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpToxicity,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<Herb>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM herbs WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbs"}, new Callable<List<Herb>>() {
      @Override
      @NonNull
      public List<Herb> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfHerbId = CursorUtil.getColumnIndexOrThrow(_cursor, "herbId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDosageMin = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMin");
          final int _cursorIndexOfDosageMax = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMax");
          final int _cursorIndexOfUsageDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDetail");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfAttentionDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "attentionDetail");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfProcessingVarieties = CursorUtil.getColumnIndexOrThrow(_cursor, "processingVarieties");
          final int _cursorIndexOfAttachedHerbs = CursorUtil.getColumnIndexOrThrow(_cursor, "attachedHerbs");
          final int _cursorIndexOfSourceClassics = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceClassics");
          final int _cursorIndexOfClassicExcerpts = CursorUtil.getColumnIndexOrThrow(_cursor, "classicExcerpts");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Herb> _result = new ArrayList<Herb>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Herb _item;
            final long _tmpHerbId;
            _tmpHerbId = _cursor.getLong(_cursorIndexOfHerbId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final float _tmpDosageMin;
            _tmpDosageMin = _cursor.getFloat(_cursorIndexOfDosageMin);
            final float _tmpDosageMax;
            _tmpDosageMax = _cursor.getFloat(_cursorIndexOfDosageMax);
            final String _tmpUsageDetail;
            _tmpUsageDetail = _cursor.getString(_cursorIndexOfUsageDetail);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpAttentionDetail;
            _tmpAttentionDetail = _cursor.getString(_cursorIndexOfAttentionDetail);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpProcessingVarieties;
            _tmpProcessingVarieties = _cursor.getString(_cursorIndexOfProcessingVarieties);
            final String _tmpAttachedHerbs;
            _tmpAttachedHerbs = _cursor.getString(_cursorIndexOfAttachedHerbs);
            final String _tmpSourceClassics;
            _tmpSourceClassics = _cursor.getString(_cursorIndexOfSourceClassics);
            final String _tmpClassicExcerpts;
            _tmpClassicExcerpts = _cursor.getString(_cursorIndexOfClassicExcerpts);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final boolean _tmpIsToxic;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsToxic);
            _tmpIsToxic = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_1 != 0;
            final boolean _tmpIsMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_2 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Herb(_tmpHerbId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpToxicity,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super Herb> $completion) {
    final String _sql = "SELECT * FROM herbs WHERE herbId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Herb>() {
      @Override
      @Nullable
      public Herb call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfHerbId = CursorUtil.getColumnIndexOrThrow(_cursor, "herbId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDosageMin = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMin");
          final int _cursorIndexOfDosageMax = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMax");
          final int _cursorIndexOfUsageDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDetail");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfAttentionDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "attentionDetail");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfProcessingVarieties = CursorUtil.getColumnIndexOrThrow(_cursor, "processingVarieties");
          final int _cursorIndexOfAttachedHerbs = CursorUtil.getColumnIndexOrThrow(_cursor, "attachedHerbs");
          final int _cursorIndexOfSourceClassics = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceClassics");
          final int _cursorIndexOfClassicExcerpts = CursorUtil.getColumnIndexOrThrow(_cursor, "classicExcerpts");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Herb _result;
          if (_cursor.moveToFirst()) {
            final long _tmpHerbId;
            _tmpHerbId = _cursor.getLong(_cursorIndexOfHerbId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final float _tmpDosageMin;
            _tmpDosageMin = _cursor.getFloat(_cursorIndexOfDosageMin);
            final float _tmpDosageMax;
            _tmpDosageMax = _cursor.getFloat(_cursorIndexOfDosageMax);
            final String _tmpUsageDetail;
            _tmpUsageDetail = _cursor.getString(_cursorIndexOfUsageDetail);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpAttentionDetail;
            _tmpAttentionDetail = _cursor.getString(_cursorIndexOfAttentionDetail);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpProcessingVarieties;
            _tmpProcessingVarieties = _cursor.getString(_cursorIndexOfProcessingVarieties);
            final String _tmpAttachedHerbs;
            _tmpAttachedHerbs = _cursor.getString(_cursorIndexOfAttachedHerbs);
            final String _tmpSourceClassics;
            _tmpSourceClassics = _cursor.getString(_cursorIndexOfSourceClassics);
            final String _tmpClassicExcerpts;
            _tmpClassicExcerpts = _cursor.getString(_cursorIndexOfClassicExcerpts);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final boolean _tmpIsToxic;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsToxic);
            _tmpIsToxic = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_1 != 0;
            final boolean _tmpIsMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_2 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Herb(_tmpHerbId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpToxicity,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getByName(final String name, final Continuation<? super Herb> $completion) {
    final String _sql = "SELECT * FROM herbs WHERE isDeleted = 0 AND name = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Herb>() {
      @Override
      @Nullable
      public Herb call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfHerbId = CursorUtil.getColumnIndexOrThrow(_cursor, "herbId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfProperty = CursorUtil.getColumnIndexOrThrow(_cursor, "property");
          final int _cursorIndexOfFlavor = CursorUtil.getColumnIndexOrThrow(_cursor, "flavor");
          final int _cursorIndexOfMeridian = CursorUtil.getColumnIndexOrThrow(_cursor, "meridian");
          final int _cursorIndexOfDosageMin = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMin");
          final int _cursorIndexOfDosageMax = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageMax");
          final int _cursorIndexOfUsageDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "usageDetail");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfAttentionDetail = CursorUtil.getColumnIndexOrThrow(_cursor, "attentionDetail");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfProcessingVarieties = CursorUtil.getColumnIndexOrThrow(_cursor, "processingVarieties");
          final int _cursorIndexOfAttachedHerbs = CursorUtil.getColumnIndexOrThrow(_cursor, "attachedHerbs");
          final int _cursorIndexOfSourceClassics = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceClassics");
          final int _cursorIndexOfClassicExcerpts = CursorUtil.getColumnIndexOrThrow(_cursor, "classicExcerpts");
          final int _cursorIndexOfModernResearch = CursorUtil.getColumnIndexOrThrow(_cursor, "modernResearch");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfToxicity = CursorUtil.getColumnIndexOrThrow(_cursor, "toxicity");
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Herb _result;
          if (_cursor.moveToFirst()) {
            final long _tmpHerbId;
            _tmpHerbId = _cursor.getLong(_cursorIndexOfHerbId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpProperty;
            _tmpProperty = _cursor.getString(_cursorIndexOfProperty);
            final String _tmpFlavor;
            _tmpFlavor = _cursor.getString(_cursorIndexOfFlavor);
            final String _tmpMeridian;
            _tmpMeridian = _cursor.getString(_cursorIndexOfMeridian);
            final float _tmpDosageMin;
            _tmpDosageMin = _cursor.getFloat(_cursorIndexOfDosageMin);
            final float _tmpDosageMax;
            _tmpDosageMax = _cursor.getFloat(_cursorIndexOfDosageMax);
            final String _tmpUsageDetail;
            _tmpUsageDetail = _cursor.getString(_cursorIndexOfUsageDetail);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpAttentionDetail;
            _tmpAttentionDetail = _cursor.getString(_cursorIndexOfAttentionDetail);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpProcessingVarieties;
            _tmpProcessingVarieties = _cursor.getString(_cursorIndexOfProcessingVarieties);
            final String _tmpAttachedHerbs;
            _tmpAttachedHerbs = _cursor.getString(_cursorIndexOfAttachedHerbs);
            final String _tmpSourceClassics;
            _tmpSourceClassics = _cursor.getString(_cursorIndexOfSourceClassics);
            final String _tmpClassicExcerpts;
            _tmpClassicExcerpts = _cursor.getString(_cursorIndexOfClassicExcerpts);
            final String _tmpModernResearch;
            _tmpModernResearch = _cursor.getString(_cursorIndexOfModernResearch);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpToxicity;
            _tmpToxicity = _cursor.getString(_cursorIndexOfToxicity);
            final boolean _tmpIsToxic;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsToxic);
            _tmpIsToxic = _tmp != 0;
            final String _tmpSourceType;
            _tmpSourceType = _cursor.getString(_cursorIndexOfSourceType);
            final boolean _tmpIsDeleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_1 != 0;
            final boolean _tmpIsMarked;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsMarked);
            _tmpIsMarked = _tmp_2 != 0;
            final Long _tmpPresetId;
            if (_cursor.isNull(_cursorIndexOfPresetId)) {
              _tmpPresetId = null;
            } else {
              _tmpPresetId = _cursor.getLong(_cursorIndexOfPresetId);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Herb(_tmpHerbId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpToxicity,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM herbs";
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
