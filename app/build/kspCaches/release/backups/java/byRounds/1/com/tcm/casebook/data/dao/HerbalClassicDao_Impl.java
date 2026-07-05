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
import com.tcm.casebook.data.entity.HerbalClassic;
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
public final class HerbalClassicDao_Impl implements HerbalClassicDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<HerbalClassic> __insertionAdapterOfHerbalClassic;

  private final EntityDeletionOrUpdateAdapter<HerbalClassic> __deletionAdapterOfHerbalClassic;

  private final EntityDeletionOrUpdateAdapter<HerbalClassic> __updateAdapterOfHerbalClassic;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  public HerbalClassicDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHerbalClassic = new EntityInsertionAdapter<HerbalClassic>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `herbal_classics` (`classicId`,`name`,`category`,`property`,`flavor`,`meridian`,`dosageMin`,`dosageMax`,`usageDetail`,`contraindications`,`attentionDetail`,`efficacy`,`processingVarieties`,`attachedHerbs`,`sourceClassics`,`classicExcerpts`,`modernResearch`,`notes`,`isToxic`,`sourceType`,`isDeleted`,`isMarked`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HerbalClassic entity) {
        statement.bindLong(1, entity.getClassicId());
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
        final int _tmp = entity.isToxic() ? 1 : 0;
        statement.bindLong(19, _tmp);
        statement.bindString(20, entity.getSourceType());
        final int _tmp_1 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        final int _tmp_2 = entity.isMarked() ? 1 : 0;
        statement.bindLong(22, _tmp_2);
        if (entity.getPresetId() == null) {
          statement.bindNull(23);
        } else {
          statement.bindLong(23, entity.getPresetId());
        }
        statement.bindLong(24, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfHerbalClassic = new EntityDeletionOrUpdateAdapter<HerbalClassic>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `herbal_classics` WHERE `classicId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HerbalClassic entity) {
        statement.bindLong(1, entity.getClassicId());
      }
    };
    this.__updateAdapterOfHerbalClassic = new EntityDeletionOrUpdateAdapter<HerbalClassic>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `herbal_classics` SET `classicId` = ?,`name` = ?,`category` = ?,`property` = ?,`flavor` = ?,`meridian` = ?,`dosageMin` = ?,`dosageMax` = ?,`usageDetail` = ?,`contraindications` = ?,`attentionDetail` = ?,`efficacy` = ?,`processingVarieties` = ?,`attachedHerbs` = ?,`sourceClassics` = ?,`classicExcerpts` = ?,`modernResearch` = ?,`notes` = ?,`isToxic` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ?,`presetId` = ?,`updatedAt` = ? WHERE `classicId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HerbalClassic entity) {
        statement.bindLong(1, entity.getClassicId());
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
        final int _tmp = entity.isToxic() ? 1 : 0;
        statement.bindLong(19, _tmp);
        statement.bindString(20, entity.getSourceType());
        final int _tmp_1 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(21, _tmp_1);
        final int _tmp_2 = entity.isMarked() ? 1 : 0;
        statement.bindLong(22, _tmp_2);
        if (entity.getPresetId() == null) {
          statement.bindNull(23);
        } else {
          statement.bindLong(23, entity.getPresetId());
        }
        statement.bindLong(24, entity.getUpdatedAt());
        statement.bindLong(25, entity.getClassicId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE herbal_classics SET isDeleted = 1 WHERE classicId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE herbal_classics SET isMarked = ? WHERE classicId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final HerbalClassic classic, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfHerbalClassic.insertAndReturnId(classic);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final HerbalClassic classic, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfHerbalClassic.handle(classic);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final HerbalClassic classic, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHerbalClassic.handle(classic);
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
  public Flow<List<HerbalClassic>> getAll() {
    final String _sql = "SELECT * FROM herbal_classics WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbal_classics"}, new Callable<List<HerbalClassic>>() {
      @Override
      @NonNull
      public List<HerbalClassic> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicId");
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
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<HerbalClassic> _result = new ArrayList<HerbalClassic>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HerbalClassic _item;
            final long _tmpClassicId;
            _tmpClassicId = _cursor.getLong(_cursorIndexOfClassicId);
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
            _item = new HerbalClassic(_tmpClassicId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<HerbalClassic>> search(final String keyword) {
    final String _sql = "SELECT * FROM herbal_classics WHERE isDeleted = 0 AND (name LIKE '%' || ? || '%' OR efficacy LIKE '%' || ? || '%') ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbal_classics"}, new Callable<List<HerbalClassic>>() {
      @Override
      @NonNull
      public List<HerbalClassic> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicId");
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
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<HerbalClassic> _result = new ArrayList<HerbalClassic>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HerbalClassic _item;
            final long _tmpClassicId;
            _tmpClassicId = _cursor.getLong(_cursorIndexOfClassicId);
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
            _item = new HerbalClassic(_tmpClassicId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<HerbalClassic>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM herbal_classics WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"herbal_classics"}, new Callable<List<HerbalClassic>>() {
      @Override
      @NonNull
      public List<HerbalClassic> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicId");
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
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<HerbalClassic> _result = new ArrayList<HerbalClassic>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HerbalClassic _item;
            final long _tmpClassicId;
            _tmpClassicId = _cursor.getLong(_cursorIndexOfClassicId);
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
            _item = new HerbalClassic(_tmpClassicId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super HerbalClassic> $completion) {
    final String _sql = "SELECT * FROM herbal_classics WHERE classicId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<HerbalClassic>() {
      @Override
      @Nullable
      public HerbalClassic call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicId");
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
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final HerbalClassic _result;
          if (_cursor.moveToFirst()) {
            final long _tmpClassicId;
            _tmpClassicId = _cursor.getLong(_cursorIndexOfClassicId);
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
            _result = new HerbalClassic(_tmpClassicId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getByName(final String name,
      final Continuation<? super HerbalClassic> $completion) {
    final String _sql = "SELECT * FROM herbal_classics WHERE isDeleted = 0 AND name = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<HerbalClassic>() {
      @Override
      @Nullable
      public HerbalClassic call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClassicId = CursorUtil.getColumnIndexOrThrow(_cursor, "classicId");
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
          final int _cursorIndexOfIsToxic = CursorUtil.getColumnIndexOrThrow(_cursor, "isToxic");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final HerbalClassic _result;
          if (_cursor.moveToFirst()) {
            final long _tmpClassicId;
            _tmpClassicId = _cursor.getLong(_cursorIndexOfClassicId);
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
            _result = new HerbalClassic(_tmpClassicId,_tmpName,_tmpCategory,_tmpProperty,_tmpFlavor,_tmpMeridian,_tmpDosageMin,_tmpDosageMax,_tmpUsageDetail,_tmpContraindications,_tmpAttentionDetail,_tmpEfficacy,_tmpProcessingVarieties,_tmpAttachedHerbs,_tmpSourceClassics,_tmpClassicExcerpts,_tmpModernResearch,_tmpNotes,_tmpIsToxic,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM herbal_classics";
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
