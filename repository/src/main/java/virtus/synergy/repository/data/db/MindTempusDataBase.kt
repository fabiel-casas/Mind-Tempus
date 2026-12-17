package virtus.synergy.repository.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import virtus.synergy.repository.data.ZonedDateTimeTypeConverter
import virtus.synergy.repository.data.tables.JournalEntryTable

@Database(
    entities = [
        JournalEntryTable::class
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(ZonedDateTimeTypeConverter::class)
abstract class MindTempusDataBase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
}
