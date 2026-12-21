package virtus.synergy.repository.model

import virtus.synergy.repository.codec.JournalNoteCodec
import virtus.synergy.repository.model.note.JournalNoteDocument
import java.time.ZonedDateTime

/**
 * Feature-agnostic domain model representing a single local emotional journal entry.
 */
data class JournalEntry(
    val id: String,
    val emotionalLevel: Int,
    val emoji: String,
    val note: String,
    val creationTime: ZonedDateTime,
    val updateTime: ZonedDateTime? = null,
    val noteDocument: JournalNoteDocument = JournalNoteCodec.decode(note),
)
