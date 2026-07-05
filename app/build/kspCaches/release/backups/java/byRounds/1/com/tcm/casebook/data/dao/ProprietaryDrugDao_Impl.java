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
import com.tcm.casebook.data.entity.ProprietaryDrug;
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
public final class ProprietaryDrugDao_Impl implements ProprietaryDrugDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProprietaryDrug> __insertionAdapterOfProprietaryDrug;

  private final EntityDeletionOrUpdateAdapter<ProprietaryDrug> __deletionAdapterOfProprietaryDrug;

  private final EntityDeletionOrUpdateAdapter<ProprietaryDrug> __updateAdapterOfProprietaryDrug;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfSetMarked;

  public ProprietaryDrugDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProprietaryDrug = new EntityInsertionAdapter<ProprietaryDrug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `proprietary_drugs` (`proprietaryDrugId`,`name`,`brandName`,`composition`,`efficacy`,`indication`,`usage`,`contraindications`,`specification`,`category`,`sourceStandard`,`sourceType`,`isDeleted`,`isMarked`,`presetId`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProprietaryDrug entity) {
        statement.bindLong(1, entity.getProprietaryDrugId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBrandName());
        statement.bindString(4, entity.getComposition());
        statement.bindString(5, entity.getEfficacy());
        statement.bindString(6, entity.getIndication());
        statement.bindString(7, entity.getUsage());
        statement.bindString(8, entity.getContraindications());
        statement.bindString(9, entity.getSpecification());
        statement.bindString(10, entity.getCategory());
        statement.bindString(11, entity.getSourceStandard());
        statement.bindString(12, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        if (entity.getPresetId() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getPresetId());
        }
        statement.bindLong(16, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfProprietaryDrug = new EntityDeletionOrUpdateAdapter<ProprietaryDrug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `proprietary_drugs` WHERE `proprietaryDrugId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProprietaryDrug entity) {
        statement.bindLong(1, entity.getProprietaryDrugId());
      }
    };
    this.__updateAdapterOfProprietaryDrug = new EntityDeletionOrUpdateAdapter<ProprietaryDrug>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `proprietary_drugs` SET `proprietaryDrugId` = ?,`name` = ?,`brandName` = ?,`composition` = ?,`efficacy` = ?,`indication` = ?,`usage` = ?,`contraindications` = ?,`specification` = ?,`category` = ?,`sourceStandard` = ?,`sourceType` = ?,`isDeleted` = ?,`isMarked` = ?,`presetId` = ?,`updatedAt` = ? WHERE `proprietaryDrugId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProprietaryDrug entity) {
        statement.bindLong(1, entity.getProprietaryDrugId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBrandName());
        statement.bindString(4, entity.getComposition());
        statement.bindString(5, entity.getEfficacy());
        statement.bindString(6, entity.getIndication());
        statement.bindString(7, entity.getUsage());
        statement.bindString(8, entity.getContraindications());
        statement.bindString(9, entity.getSpecification());
        statement.bindString(10, entity.getCategory());
        statement.bindString(11, entity.getSourceStandard());
        statement.bindString(12, entity.getSourceType());
        final int _tmp = entity.isDeleted() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isMarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        if (entity.getPresetId() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getPresetId());
        }
        statement.bindLong(16, entity.getUpdatedAt());
        statement.bindLong(17, entity.getProprietaryDrugId());
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE proprietary_drugs SET isDeleted = 1 WHERE proprietaryDrugId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMarked = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE proprietary_drugs SET isMarked = ? WHERE proprietaryDrugId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProprietaryDrug drug, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProprietaryDrug.insertAndReturnId(drug);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ProprietaryDrug drug, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfProprietaryDrug.handle(drug);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ProprietaryDrug drug, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProprietaryDrug.handle(drug);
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
  public Flow<List<ProprietaryDrug>> getAll() {
    final String _sql = "SELECT * FROM proprietary_drugs WHERE isDeleted = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"proprietary_drugs"}, new Callable<List<ProprietaryDrug>>() {
      @Override
      @NonNull
      public List<ProprietaryDrug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfProprietaryDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "proprietaryDrugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrandName = CursorUtil.getColumnIndexOrThrow(_cursor, "brandName");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "usage");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfSpecification = CursorUtil.getColumnIndexOrThrow(_cursor, "specification");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceStandard");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ProprietaryDrug> _result = new ArrayList<ProprietaryDrug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProprietaryDrug _item;
            final long _tmpProprietaryDrugId;
            _tmpProprietaryDrugId = _cursor.getLong(_cursorIndexOfProprietaryDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrandName;
            _tmpBrandName = _cursor.getString(_cursorIndexOfBrandName);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpUsage;
            _tmpUsage = _cursor.getString(_cursorIndexOfUsage);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpSpecification;
            _tmpSpecification = _cursor.getString(_cursorIndexOfSpecification);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceStandard;
            _tmpSourceStandard = _cursor.getString(_cursorIndexOfSourceStandard);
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
            _item = new ProprietaryDrug(_tmpProprietaryDrugId,_tmpName,_tmpBrandName,_tmpComposition,_tmpEfficacy,_tmpIndication,_tmpUsage,_tmpContraindications,_tmpSpecification,_tmpCategory,_tmpSourceStandard,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<ProprietaryDrug>> search(final String keyword) {
    final String _sql = "SELECT * FROM proprietary_drugs WHERE isDeleted = 0 AND (name LIKE '%' || ? || '%' OR indication LIKE '%' || ? || '%' OR efficacy LIKE '%' || ? || '%') ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 2;
    _statement.bindString(_argIndex, keyword);
    _argIndex = 3;
    _statement.bindString(_argIndex, keyword);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"proprietary_drugs"}, new Callable<List<ProprietaryDrug>>() {
      @Override
      @NonNull
      public List<ProprietaryDrug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfProprietaryDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "proprietaryDrugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrandName = CursorUtil.getColumnIndexOrThrow(_cursor, "brandName");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "usage");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfSpecification = CursorUtil.getColumnIndexOrThrow(_cursor, "specification");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceStandard");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ProprietaryDrug> _result = new ArrayList<ProprietaryDrug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProprietaryDrug _item;
            final long _tmpProprietaryDrugId;
            _tmpProprietaryDrugId = _cursor.getLong(_cursorIndexOfProprietaryDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrandName;
            _tmpBrandName = _cursor.getString(_cursorIndexOfBrandName);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpUsage;
            _tmpUsage = _cursor.getString(_cursorIndexOfUsage);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpSpecification;
            _tmpSpecification = _cursor.getString(_cursorIndexOfSpecification);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceStandard;
            _tmpSourceStandard = _cursor.getString(_cursorIndexOfSourceStandard);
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
            _item = new ProprietaryDrug(_tmpProprietaryDrugId,_tmpName,_tmpBrandName,_tmpComposition,_tmpEfficacy,_tmpIndication,_tmpUsage,_tmpContraindications,_tmpSpecification,_tmpCategory,_tmpSourceStandard,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Flow<List<ProprietaryDrug>> getByCategory(final String category) {
    final String _sql = "SELECT * FROM proprietary_drugs WHERE isDeleted = 0 AND category = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"proprietary_drugs"}, new Callable<List<ProprietaryDrug>>() {
      @Override
      @NonNull
      public List<ProprietaryDrug> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfProprietaryDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "proprietaryDrugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrandName = CursorUtil.getColumnIndexOrThrow(_cursor, "brandName");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "usage");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfSpecification = CursorUtil.getColumnIndexOrThrow(_cursor, "specification");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceStandard");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ProprietaryDrug> _result = new ArrayList<ProprietaryDrug>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProprietaryDrug _item;
            final long _tmpProprietaryDrugId;
            _tmpProprietaryDrugId = _cursor.getLong(_cursorIndexOfProprietaryDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrandName;
            _tmpBrandName = _cursor.getString(_cursorIndexOfBrandName);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpUsage;
            _tmpUsage = _cursor.getString(_cursorIndexOfUsage);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpSpecification;
            _tmpSpecification = _cursor.getString(_cursorIndexOfSpecification);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceStandard;
            _tmpSourceStandard = _cursor.getString(_cursorIndexOfSourceStandard);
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
            _item = new ProprietaryDrug(_tmpProprietaryDrugId,_tmpName,_tmpBrandName,_tmpComposition,_tmpEfficacy,_tmpIndication,_tmpUsage,_tmpContraindications,_tmpSpecification,_tmpCategory,_tmpSourceStandard,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super ProprietaryDrug> $completion) {
    final String _sql = "SELECT * FROM proprietary_drugs WHERE proprietaryDrugId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProprietaryDrug>() {
      @Override
      @Nullable
      public ProprietaryDrug call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfProprietaryDrugId = CursorUtil.getColumnIndexOrThrow(_cursor, "proprietaryDrugId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBrandName = CursorUtil.getColumnIndexOrThrow(_cursor, "brandName");
          final int _cursorIndexOfComposition = CursorUtil.getColumnIndexOrThrow(_cursor, "composition");
          final int _cursorIndexOfEfficacy = CursorUtil.getColumnIndexOrThrow(_cursor, "efficacy");
          final int _cursorIndexOfIndication = CursorUtil.getColumnIndexOrThrow(_cursor, "indication");
          final int _cursorIndexOfUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "usage");
          final int _cursorIndexOfContraindications = CursorUtil.getColumnIndexOrThrow(_cursor, "contraindications");
          final int _cursorIndexOfSpecification = CursorUtil.getColumnIndexOrThrow(_cursor, "specification");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourceStandard = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceStandard");
          final int _cursorIndexOfSourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceType");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfIsMarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isMarked");
          final int _cursorIndexOfPresetId = CursorUtil.getColumnIndexOrThrow(_cursor, "presetId");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final ProprietaryDrug _result;
          if (_cursor.moveToFirst()) {
            final long _tmpProprietaryDrugId;
            _tmpProprietaryDrugId = _cursor.getLong(_cursorIndexOfProprietaryDrugId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBrandName;
            _tmpBrandName = _cursor.getString(_cursorIndexOfBrandName);
            final String _tmpComposition;
            _tmpComposition = _cursor.getString(_cursorIndexOfComposition);
            final String _tmpEfficacy;
            _tmpEfficacy = _cursor.getString(_cursorIndexOfEfficacy);
            final String _tmpIndication;
            _tmpIndication = _cursor.getString(_cursorIndexOfIndication);
            final String _tmpUsage;
            _tmpUsage = _cursor.getString(_cursorIndexOfUsage);
            final String _tmpContraindications;
            _tmpContraindications = _cursor.getString(_cursorIndexOfContraindications);
            final String _tmpSpecification;
            _tmpSpecification = _cursor.getString(_cursorIndexOfSpecification);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourceStandard;
            _tmpSourceStandard = _cursor.getString(_cursorIndexOfSourceStandard);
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
            _result = new ProprietaryDrug(_tmpProprietaryDrugId,_tmpName,_tmpBrandName,_tmpComposition,_tmpEfficacy,_tmpIndication,_tmpUsage,_tmpContraindications,_tmpSpecification,_tmpCategory,_tmpSourceStandard,_tmpSourceType,_tmpIsDeleted,_tmpIsMarked,_tmpPresetId,_tmpUpdatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM proprietary_drugs";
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
