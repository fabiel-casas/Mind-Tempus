package virtus.synergy.repository.data.db;

import androidx.annotation.NonNull;
import androidx.room.EntityDeleteOrUpdateAdapter;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.coroutines.FlowUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import java.lang.Class;
import java.lang.NullPointerException;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;
import virtus.synergy.repository.data.ZonedDateTimeTypeConverter;
import virtus.synergy.repository.data.tables.JournalEntryTable;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class JournalDao_Impl implements JournalDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<JournalEntryTable> __insertAdapterOfJournalEntryTable;

  private final ZonedDateTimeTypeConverter __zonedDateTimeTypeConverter = new ZonedDateTimeTypeConverter();

  private final EntityDeleteOrUpdateAdapter<JournalEntryTable> __deleteAdapterOfJournalEntryTable;

  private final EntityDeleteOrUpdateAdapter<JournalEntryTable> __updateAdapterOfJournalEntryTable;

  public JournalDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfJournalEntryTable = new EntityInsertAdapter<JournalEntryTable>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `JournalEntryTable` (`id`,`emotionalLevel`,`emoji`,`note`,`creationTime`,`updateTime`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          @NonNull final JournalEntryTable entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindText(1, entity.getId());
        }
        statement.bindLong(2, entity.getEmotionalLevel());
        if (entity.getEmoji() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getEmoji());
        }
        if (entity.getNote() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getNote());
        }
        final String _tmp = __zonedDateTimeTypeConverter.write(entity.getCreationTime());
        if (_tmp == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, _tmp);
        }
        final String _tmp_1 = __zonedDateTimeTypeConverter.write(entity.getUpdateTime());
        if (_tmp_1 == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, _tmp_1);
        }
      }
    };
    this.__deleteAdapterOfJournalEntryTable = new EntityDeleteOrUpdateAdapter<JournalEntryTable>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `JournalEntryTable` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          @NonNull final JournalEntryTable entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindText(1, entity.getId());
        }
      }
    };
    this.__updateAdapterOfJournalEntryTable = new EntityDeleteOrUpdateAdapter<JournalEntryTable>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `JournalEntryTable` SET `id` = ?,`emotionalLevel` = ?,`emoji` = ?,`note` = ?,`creationTime` = ?,`updateTime` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          @NonNull final JournalEntryTable entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindText(1, entity.getId());
        }
        statement.bindLong(2, entity.getEmotionalLevel());
        if (entity.getEmoji() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getEmoji());
        }
        if (entity.getNote() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getNote());
        }
        final String _tmp = __zonedDateTimeTypeConverter.write(entity.getCreationTime());
        if (_tmp == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, _tmp);
        }
        final String _tmp_1 = __zonedDateTimeTypeConverter.write(entity.getUpdateTime());
        if (_tmp_1 == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, _tmp_1);
        }
        if (entity.getId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindText(7, entity.getId());
        }
      }
    };
  }

  @Override
  public Object createJournalEntry(final JournalEntryTable journalEntryTable,
      final Continuation<? super Unit> $completion) {
    if (journalEntryTable == null) throw new NullPointerException();
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      __insertAdapterOfJournalEntryTable.insert(_connection, journalEntryTable);
      return Unit.INSTANCE;
    }, $completion);
  }

  @Override
  public Object deleteEmotion(final JournalEntryTable journalEntryTable,
      final Continuation<? super Unit> $completion) {
    if (journalEntryTable == null) throw new NullPointerException();
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      __deleteAdapterOfJournalEntryTable.handle(_connection, journalEntryTable);
      return Unit.INSTANCE;
    }, $completion);
  }

  @Override
  public Object updateEmotion(final JournalEntryTable journalEntryTable,
      final Continuation<? super Unit> $completion) {
    if (journalEntryTable == null) throw new NullPointerException();
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      __updateAdapterOfJournalEntryTable.handle(_connection, journalEntryTable);
      return Unit.INSTANCE;
    }, $completion);
  }

  @Override
  public Flow<List<JournalEntryTable>> getJournalListFlow() {
    final String _sql = "SELECT * FROM JournalEntryTable ORDER BY creationTime DESC";
    return FlowUtil.createFlow(__db, false, new String[] {"JournalEntryTable"}, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfEmotionalLevel = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emotionalLevel");
        final int _columnIndexOfEmoji = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emoji");
        final int _columnIndexOfNote = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "note");
        final int _columnIndexOfCreationTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "creationTime");
        final int _columnIndexOfUpdateTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "updateTime");
        final List<JournalEntryTable> _result = new ArrayList<JournalEntryTable>();
        while (_stmt.step()) {
          final JournalEntryTable _item;
          final String _tmpId;
          if (_stmt.isNull(_columnIndexOfId)) {
            _tmpId = null;
          } else {
            _tmpId = _stmt.getText(_columnIndexOfId);
          }
          final int _tmpEmotionalLevel;
          _tmpEmotionalLevel = (int) (_stmt.getLong(_columnIndexOfEmotionalLevel));
          final String _tmpEmoji;
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null;
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji);
          }
          final String _tmpNote;
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null;
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote);
          }
          final ZonedDateTime _tmpCreationTime;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfCreationTime)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfCreationTime);
          }
          _tmpCreationTime = __zonedDateTimeTypeConverter.read(_tmp);
          final ZonedDateTime _tmpUpdateTime;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfUpdateTime)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfUpdateTime);
          }
          _tmpUpdateTime = __zonedDateTimeTypeConverter.read(_tmp_1);
          _item = new JournalEntryTable(_tmpId,_tmpEmotionalLevel,_tmpEmoji,_tmpNote,_tmpCreationTime,_tmpUpdateTime);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public Object getLastJournalEntry(final Continuation<? super JournalEntryTable> $completion) {
    final String _sql = "SELECT * FROM JournalEntryTable ORDER BY creationTime DESC LIMIT 1";
    return DBUtil.performSuspending(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfEmotionalLevel = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emotionalLevel");
        final int _columnIndexOfEmoji = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emoji");
        final int _columnIndexOfNote = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "note");
        final int _columnIndexOfCreationTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "creationTime");
        final int _columnIndexOfUpdateTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "updateTime");
        final JournalEntryTable _result;
        if (_stmt.step()) {
          final String _tmpId;
          if (_stmt.isNull(_columnIndexOfId)) {
            _tmpId = null;
          } else {
            _tmpId = _stmt.getText(_columnIndexOfId);
          }
          final int _tmpEmotionalLevel;
          _tmpEmotionalLevel = (int) (_stmt.getLong(_columnIndexOfEmotionalLevel));
          final String _tmpEmoji;
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null;
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji);
          }
          final String _tmpNote;
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null;
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote);
          }
          final ZonedDateTime _tmpCreationTime;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfCreationTime)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfCreationTime);
          }
          _tmpCreationTime = __zonedDateTimeTypeConverter.read(_tmp);
          final ZonedDateTime _tmpUpdateTime;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfUpdateTime)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfUpdateTime);
          }
          _tmpUpdateTime = __zonedDateTimeTypeConverter.read(_tmp_1);
          _result = new JournalEntryTable(_tmpId,_tmpEmotionalLevel,_tmpEmoji,_tmpNote,_tmpCreationTime,_tmpUpdateTime);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    }, $completion);
  }

  @Override
  public Object getJournalBy(final String journalId,
      final Continuation<? super JournalEntryTable> $completion) {
    final String _sql = "SELECT * FROM JournalEntryTable WHERE id = ?";
    return DBUtil.performSuspending(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (journalId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, journalId);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfEmotionalLevel = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emotionalLevel");
        final int _columnIndexOfEmoji = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "emoji");
        final int _columnIndexOfNote = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "note");
        final int _columnIndexOfCreationTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "creationTime");
        final int _columnIndexOfUpdateTime = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "updateTime");
        final JournalEntryTable _result;
        if (_stmt.step()) {
          final String _tmpId;
          if (_stmt.isNull(_columnIndexOfId)) {
            _tmpId = null;
          } else {
            _tmpId = _stmt.getText(_columnIndexOfId);
          }
          final int _tmpEmotionalLevel;
          _tmpEmotionalLevel = (int) (_stmt.getLong(_columnIndexOfEmotionalLevel));
          final String _tmpEmoji;
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null;
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji);
          }
          final String _tmpNote;
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null;
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote);
          }
          final ZonedDateTime _tmpCreationTime;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfCreationTime)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfCreationTime);
          }
          _tmpCreationTime = __zonedDateTimeTypeConverter.read(_tmp);
          final ZonedDateTime _tmpUpdateTime;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfUpdateTime)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfUpdateTime);
          }
          _tmpUpdateTime = __zonedDateTimeTypeConverter.read(_tmp_1);
          _result = new JournalEntryTable(_tmpId,_tmpEmotionalLevel,_tmpEmoji,_tmpNote,_tmpCreationTime,_tmpUpdateTime);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
