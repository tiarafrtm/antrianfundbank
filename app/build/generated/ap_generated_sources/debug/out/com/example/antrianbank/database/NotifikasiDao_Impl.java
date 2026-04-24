package com.example.antrianbank.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class NotifikasiDao_Impl implements NotifikasiDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<NotifikasiEntity> __insertionAdapterOfNotifikasiEntity;

  private final SharedSQLiteStatement __preparedStmtOfTandaiSemuaDibaca;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfHapusByUser;

  public NotifikasiDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNotifikasiEntity = new EntityInsertionAdapter<NotifikasiEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `notifikasi` (`id`,`userId`,`tipe`,`judul`,`isi`,`timestamp`,`sudahDibaca`,`nomorAntrian`,`layanan`,`loketNumber`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final NotifikasiEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.userId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.userId);
        }
        if (entity.tipe == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.tipe);
        }
        if (entity.judul == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.judul);
        }
        if (entity.isi == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.isi);
        }
        statement.bindLong(6, entity.timestamp);
        final int _tmp = entity.sudahDibaca ? 1 : 0;
        statement.bindLong(7, _tmp);
        statement.bindLong(8, entity.nomorAntrian);
        if (entity.layanan == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.layanan);
        }
        if (entity.loketNumber == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.loketNumber);
        }
      }
    };
    this.__preparedStmtOfTandaiSemuaDibaca = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE notifikasi SET sudahDibaca = 1 WHERE userId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM notifikasi WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfHapusByUser = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM notifikasi WHERE userId = ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final NotifikasiEntity notif) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfNotifikasiEntity.insert(notif);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void tandaiSemuaDibaca(final String userId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfTandaiSemuaDibaca.acquire();
    int _argIndex = 1;
    if (userId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, userId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfTandaiSemuaDibaca.release(_stmt);
    }
  }

  @Override
  public void deleteById(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public void hapusByUser(final String userId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfHapusByUser.acquire();
    int _argIndex = 1;
    if (userId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, userId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfHapusByUser.release(_stmt);
    }
  }

  @Override
  public List<NotifikasiEntity> getByUser(final String userId) {
    final String _sql = "SELECT * FROM notifikasi WHERE userId = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfTipe = CursorUtil.getColumnIndexOrThrow(_cursor, "tipe");
      final int _cursorIndexOfJudul = CursorUtil.getColumnIndexOrThrow(_cursor, "judul");
      final int _cursorIndexOfIsi = CursorUtil.getColumnIndexOrThrow(_cursor, "isi");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfSudahDibaca = CursorUtil.getColumnIndexOrThrow(_cursor, "sudahDibaca");
      final int _cursorIndexOfNomorAntrian = CursorUtil.getColumnIndexOrThrow(_cursor, "nomorAntrian");
      final int _cursorIndexOfLayanan = CursorUtil.getColumnIndexOrThrow(_cursor, "layanan");
      final int _cursorIndexOfLoketNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "loketNumber");
      final List<NotifikasiEntity> _result = new ArrayList<NotifikasiEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final NotifikasiEntity _item;
        _item = new NotifikasiEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfUserId)) {
          _item.userId = null;
        } else {
          _item.userId = _cursor.getString(_cursorIndexOfUserId);
        }
        if (_cursor.isNull(_cursorIndexOfTipe)) {
          _item.tipe = null;
        } else {
          _item.tipe = _cursor.getString(_cursorIndexOfTipe);
        }
        if (_cursor.isNull(_cursorIndexOfJudul)) {
          _item.judul = null;
        } else {
          _item.judul = _cursor.getString(_cursorIndexOfJudul);
        }
        if (_cursor.isNull(_cursorIndexOfIsi)) {
          _item.isi = null;
        } else {
          _item.isi = _cursor.getString(_cursorIndexOfIsi);
        }
        _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSudahDibaca);
        _item.sudahDibaca = _tmp != 0;
        _item.nomorAntrian = _cursor.getInt(_cursorIndexOfNomorAntrian);
        if (_cursor.isNull(_cursorIndexOfLayanan)) {
          _item.layanan = null;
        } else {
          _item.layanan = _cursor.getString(_cursorIndexOfLayanan);
        }
        if (_cursor.isNull(_cursorIndexOfLoketNumber)) {
          _item.loketNumber = null;
        } else {
          _item.loketNumber = _cursor.getInt(_cursorIndexOfLoketNumber);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int countBelumDibaca(final String userId) {
    final String _sql = "SELECT COUNT(*) FROM notifikasi WHERE userId = ? AND sudahDibaca = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
