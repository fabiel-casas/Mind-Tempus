package virtus.synergy.repository.data.db;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\'\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\b\u0010\u0004\u001a\u00020\u0005H&\u00a8\u0006\u0006"}, d2 = {"Lvirtus/synergy/repository/data/db/MindTempusDataBase;", "Landroidx/room/RoomDatabase;", "<init>", "()V", "journalDao", "Lvirtus/synergy/repository/data/db/JournalDao;", "repository_debug"})
@androidx.room.Database(entities = {virtus.synergy.repository.data.tables.JournalEntryTable.class}, version = 2, exportSchema = true)
@androidx.room.TypeConverters(value = {virtus.synergy.repository.data.ZonedDateTimeTypeConverter.class})
public abstract class MindTempusDataBase extends androidx.room.RoomDatabase {
    
    public MindTempusDataBase() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract virtus.synergy.repository.data.db.JournalDao journalDao();
}