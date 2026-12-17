package virtus.synergy.repository.model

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
)
