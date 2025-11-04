package com.example.unidb.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Double;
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
public final class UniversityDao_Impl implements UniversityDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<University> __insertionAdapterOfUniversity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  private final SharedSQLiteStatement __preparedStmtOfUpdateExternalRanking;

  private final SharedSQLiteStatement __preparedStmtOfUpdateTuition;

  public UniversityDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUniversity = new EntityInsertionAdapter<University>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `universities` (`id`,`name`,`city`,`ranking`,`tuition`,`externalRank`,`externalScore`,`rankUpdatedAt`,`rankSourcesJson`,`imageUrl`,`imageDescription`,`imageUpdatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final University entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCity());
        statement.bindLong(4, entity.getRanking());
        statement.bindLong(5, entity.getTuition());
        if (entity.getExternalRank() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getExternalRank());
        }
        if (entity.getExternalScore() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getExternalScore());
        }
        if (entity.getRankUpdatedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRankUpdatedAt());
        }
        if (entity.getRankSourcesJson() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getRankSourcesJson());
        }
        if (entity.getImageUrl() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getImageUrl());
        }
        if (entity.getImageDescription() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getImageDescription());
        }
        if (entity.getImageUpdatedAt() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getImageUpdatedAt());
        }
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM universities";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateExternalRanking = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE universities SET externalRank = ?, externalScore = ?, rankUpdatedAt = ?, rankSourcesJson = ? WHERE name = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateTuition = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE universities SET tuition = ? WHERE name = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<University> universities,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUniversity.insert(universities);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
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
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateExternalRanking(final String name, final Integer rank, final Double score,
      final long updatedAt, final String sources, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateExternalRanking.acquire();
        int _argIndex = 1;
        if (rank == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, rank);
        }
        _argIndex = 2;
        if (score == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindDouble(_argIndex, score);
        }
        _argIndex = 3;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 4;
        if (sources == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, sources);
        }
        _argIndex = 5;
        _stmt.bindString(_argIndex, name);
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
          __preparedStmtOfUpdateExternalRanking.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTuition(final String name, final int tuition,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateTuition.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, tuition);
        _argIndex = 2;
        _stmt.bindString(_argIndex, name);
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
          __preparedStmtOfUpdateTuition.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<University>> searchByNameAsc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByNameDesc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY name DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByRankingAsc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY (externalRank IS NULL), externalRank ASC, ranking ASC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByRankingDesc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY (externalRank IS NULL), externalRank DESC, ranking DESC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByTuitionAsc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY tuition ASC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByTuitionDesc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY tuition DESC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByExternalRankAsc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY (externalRank IS NULL), externalRank ASC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByExternalRankDesc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY (externalRank IS NULL), externalRank DESC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> searchByExternalScoreDesc(final String q) {
    final String _sql = "SELECT * FROM universities WHERE name LIKE ? ORDER BY (externalScore IS NULL), externalScore DESC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, q);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Flow<List<University>> getAll() {
    final String _sql = "SELECT * FROM universities ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"universities"}, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM universities";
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

  @Override
  public Object getAllUniversities(final Continuation<? super List<University>> $completion) {
    final String _sql = "SELECT * FROM universities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<University>>() {
      @Override
      @NonNull
      public List<University> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
          final int _cursorIndexOfRanking = CursorUtil.getColumnIndexOrThrow(_cursor, "ranking");
          final int _cursorIndexOfTuition = CursorUtil.getColumnIndexOrThrow(_cursor, "tuition");
          final int _cursorIndexOfExternalRank = CursorUtil.getColumnIndexOrThrow(_cursor, "externalRank");
          final int _cursorIndexOfExternalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "externalScore");
          final int _cursorIndexOfRankUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "rankUpdatedAt");
          final int _cursorIndexOfRankSourcesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "rankSourcesJson");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfImageDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "imageDescription");
          final int _cursorIndexOfImageUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUpdatedAt");
          final List<University> _result = new ArrayList<University>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final University _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCity;
            _tmpCity = _cursor.getString(_cursorIndexOfCity);
            final int _tmpRanking;
            _tmpRanking = _cursor.getInt(_cursorIndexOfRanking);
            final int _tmpTuition;
            _tmpTuition = _cursor.getInt(_cursorIndexOfTuition);
            final Integer _tmpExternalRank;
            if (_cursor.isNull(_cursorIndexOfExternalRank)) {
              _tmpExternalRank = null;
            } else {
              _tmpExternalRank = _cursor.getInt(_cursorIndexOfExternalRank);
            }
            final Double _tmpExternalScore;
            if (_cursor.isNull(_cursorIndexOfExternalScore)) {
              _tmpExternalScore = null;
            } else {
              _tmpExternalScore = _cursor.getDouble(_cursorIndexOfExternalScore);
            }
            final Long _tmpRankUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfRankUpdatedAt)) {
              _tmpRankUpdatedAt = null;
            } else {
              _tmpRankUpdatedAt = _cursor.getLong(_cursorIndexOfRankUpdatedAt);
            }
            final String _tmpRankSourcesJson;
            if (_cursor.isNull(_cursorIndexOfRankSourcesJson)) {
              _tmpRankSourcesJson = null;
            } else {
              _tmpRankSourcesJson = _cursor.getString(_cursorIndexOfRankSourcesJson);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final String _tmpImageDescription;
            if (_cursor.isNull(_cursorIndexOfImageDescription)) {
              _tmpImageDescription = null;
            } else {
              _tmpImageDescription = _cursor.getString(_cursorIndexOfImageDescription);
            }
            final Long _tmpImageUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfImageUpdatedAt)) {
              _tmpImageUpdatedAt = null;
            } else {
              _tmpImageUpdatedAt = _cursor.getLong(_cursorIndexOfImageUpdatedAt);
            }
            _item = new University(_tmpId,_tmpName,_tmpCity,_tmpRanking,_tmpTuition,_tmpExternalRank,_tmpExternalScore,_tmpRankUpdatedAt,_tmpRankSourcesJson,_tmpImageUrl,_tmpImageDescription,_tmpImageUpdatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
