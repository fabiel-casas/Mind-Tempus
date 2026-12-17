package virtus.synergy.repository

import android.content.SharedPreferences
import virtus.synergy.repository.data.ZonedDateTimeDeserializer
import virtus.synergy.repository.model.SettingsPreferences
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class SettingsRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
    private val clock: Clock = Clock.systemDefaultZone(),
) : SettingsRepository {

    private val deserializer = ZonedDateTimeDeserializer(
        readZoneOffset = clock.zone,
    )

    override suspend fun saveNotificationTime(hour: ZonedDateTime) {
        val serialized = deserializer.write(hour)
        sharedPreferences.edit()
            .putString(KEY_NOTIFICATION_TIME, serialized)
            .apply()
    }

    override suspend fun saveEmojiTime(hour: ZonedDateTime) {
        val serialized = deserializer.write(hour)
        sharedPreferences.edit()
            .putString(KEY_EMOJI_TIME, serialized)
            .apply()
    }

    override suspend fun getSettings(): SettingsPreferences {
        val notificationTime = getNotificationTime()
        val rawEmojiTime = sharedPreferences.getString(KEY_EMOJI_TIME, null)
        val savedEmojiTime = deserializer.read(rawEmojiTime) ?: ZonedDateTime.now(clock)
        return SettingsPreferences(
            notificationTime = notificationTime,
            emojiTime = savedEmojiTime,
        )
    }

    override fun getNotificationTime(): ZonedDateTime {
        val rawNotificationTime = sharedPreferences.getString(KEY_NOTIFICATION_TIME, null)
        val defaultTime = ZonedDateTime.of(
            LocalDate.now(clock),
            LocalTime.of(9, 0),
            clock.zone,
        )
        return deserializer.read(rawNotificationTime) ?: defaultTime
    }

    override fun getEmojiTime(): ZonedDateTime {
        val rawEmojiTime = sharedPreferences.getString(KEY_EMOJI_TIME, null)
        val savedTime = deserializer.read(rawEmojiTime)
        val localTime = savedTime?.toLocalTime() ?: LocalTime.of(8, 0)
        return ZonedDateTime.of(
            LocalDate.now(clock),
            localTime,
            ZoneId.of(clock.zone.id),
        )
    }

    companion object {
        const val KEY_NOTIFICATION_TIME = "notification_time"
        const val KEY_EMOJI_TIME = "emoji_time"
    }
}
