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
import com.tcm.casebook.data.entity.FavoriteFormula;
import java.lang.Class;
import java.lang.Exception;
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
public final class FavoriteFormulaDao_Impl implements FavoriteFormulaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FavoriteFormula> __insertionAdapterOfFavoriteFormula;

  private final EntityDeletionOrUpdateAdapter<FavoriteFormula> __deletionAdapterOfFavoriteFormula;

  private final EntityDeletionOrUpdateAdapter<FavoriteFormula> __updateAdapterOfFavoriteFormula;

  public FavoriteFormulaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFavoriteFormula = new EntityInsertionAdapter<FavoriteFormula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `favorite_formulas` (`id`,`name`,`sourceCaseId`,`sourceCaseTitle`,`sourceDoctor`,`sourceBook`,`medicines`,`customTags`,`remark`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FavoriteFormula entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getSourceCaseId());
        statement.bindString(4, entity.getSourceCaseTitle());
        statement.bindString(5, entity.getSourceDoctor());
        statement.bindString(6, entity.getSourceBook());
        statement.bindString(7, entity.getMedicines());
        statement.bindString(8, entity.getCustomTags());
        statement.bindString(9, entity.getRemark());
        statement.bindLong(10, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfFavoriteFormula = new EntityDeletionOrUpdateAdapter<FavoriteFormula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `favorite_formulas` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FavoriteFormula entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfFavoriteFormula = new EntityDeletionOrUpdateAdapter<FavoriteFormula>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `favorite_formulas` SET `id` = ?,`name` = ?,`sourceCaseId` = ?,`sourceCaseTitle` = ?,`sourceDoctor` = ?,`sourceBook` = ?,`medicines` = ?,`customTags` = ?,`remark` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FavoriteFormula entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getSourceCaseId());
        statement.bindString(4, entity.getSourceCaseTitle());
        statement.bindString(5, entity.getSourceDoctor());
        statement.bindString(6, entity.getSourceBook());
        statement.bindString(7, entity.getMedicines());
        statement.bindString(8, entity.getCustomTags());
        statement.bindString(9, entity.getRemark());
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final FavoriteFormula item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFavoriteFormula.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final FavoriteFormula item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfFavoriteFormula.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final FavoriteFormula item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFavoriteFormula.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FavoriteFormula>> getAll() {
    final String _sql = "SELECT * FROM favorite_formulas ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"favorite_formulas"}, new Callable<List<FavoriteFormula>>() {
      @Override
      @NonNull
      public List<FavoriteFormula> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSourceCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceCaseId");
          final int _cursorIndexOfSourceCaseTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceCaseTitle");
          final int _cursorIndexOfSourceDoctor = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceDoctor");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "medicines");
          final int _cursorIndexOfCustomTags = CursorUtil.getColumnIndexOrThrow(_cursor, "customTags");
          final int _cursorIndexOfRemark = CursorUtil.getColumnIndexOrThrow(_cursor, "remark");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<FavoriteFormula> _result = new ArrayList<FavoriteFormula>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FavoriteFormula _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpSourceCaseId;
            _tmpSourceCaseId = _cursor.getLong(_cursorIndexOfSourceCaseId);
            final String _tmpSourceCaseTitle;
            _tmpSourceCaseTitle = _cursor.getString(_cursorIndexOfSourceCaseTitle);
            final String _tmpSourceDoctor;
            _tmpSourceDoctor = _cursor.getString(_cursorIndexOfSourceDoctor);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpMedicines;
            _tmpMedicines = _cursor.getString(_cursorIndexOfMedicines);
            final String _tmpCustomTags;
            _tmpCustomTags = _cursor.getString(_cursorIndexOfCustomTags);
            final String _tmpRemark;
            _tmpRemark = _cursor.getString(_cursorIndexOfRemark);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new FavoriteFormula(_tmpId,_tmpName,_tmpSourceCaseId,_tmpSourceCaseTitle,_tmpSourceDoctor,_tmpSourceBook,_tmpMedicines,_tmpCustomTags,_tmpRemark,_tmpCreatedAt);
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
  public Object getById(final long id, final Continuation<? super FavoriteFormula> $completion) {
    final String _sql = "SELECT * FROM favorite_formulas WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FavoriteFormula>() {
      @Override
      @Nullable
      public FavoriteFormula call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSourceCaseId = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceCaseId");
          final int _cursorIndexOfSourceCaseTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceCaseTitle");
          final int _cursorIndexOfSourceDoctor = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceDoctor");
          final int _cursorIndexOfSourceBook = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceBook");
          final int _cursorIndexOfMedicines = CursorUtil.getColumnIndexOrThrow(_cursor, "medicines");
          final int _cursorIndexOfCustomTags = CursorUtil.getColumnIndexOrThrow(_cursor, "customTags");
          final int _cursorIndexOfRemark = CursorUtil.getColumnIndexOrThrow(_cursor, "remark");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final FavoriteFormula _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpSourceCaseId;
            _tmpSourceCaseId = _cursor.getLong(_cursorIndexOfSourceCaseId);
            final String _tmpSourceCaseTitle;
            _tmpSourceCaseTitle = _cursor.getString(_cursorIndexOfSourceCaseTitle);
            final String _tmpSourceDoctor;
            _tmpSourceDoctor = _cursor.getString(_cursorIndexOfSourceDoctor);
            final String _tmpSourceBook;
            _tmpSourceBook = _cursor.getString(_cursorIndexOfSourceBook);
            final String _tmpMedicines;
            _tmpMedicines = _cursor.getString(_cursorIndexOfMedicines);
            final String _tmpCustomTags;
            _tmpCustomTags = _cursor.getString(_cursorIndexOfCustomTags);
            final String _tmpRemark;
            _tmpRemark = _cursor.getString(_cursorIndexOfRemark);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new FavoriteFormula(_tmpId,_tmpName,_tmpSourceCaseId,_tmpSourceCaseTitle,_tmpSourceDoctor,_tmpSourceBook,_tmpMedicines,_tmpCustomTags,_tmpRemark,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
