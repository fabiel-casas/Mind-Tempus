package virtus.synergy.repository

import virtus.synergy.repository.model.SettingsPreferences
import java.time.ZonedDateTime

interface SettingsRepository {
    suspend fun saveNotificationTime(hour: ZonedDateTime)
    suspend fun saveEmojiTime(hour: ZonedDateTime)
    suspend fun getSettings(): SettingsPreferences
    fun getNotificationTime(): ZonedDateTime
    fun getEmojiTime(): ZonedDateTime
}
