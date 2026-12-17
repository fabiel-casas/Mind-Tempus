package virtus.synergy.repository.data.tables

import androidx.room.Entity
import androidx.room.PrimaryKey
import virtus.synergy.core.DataClass
import java.time.ZonedDateTime
import java.util.UUID

@Entity
data class JournalEntryTable(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val emotionalLevel: Int = -1,
    val emoji: String = "",
    val note: String,
    val creationTime: ZonedDateTime,
    val updateTime: ZonedDateTime? = null,
) : DataClass
