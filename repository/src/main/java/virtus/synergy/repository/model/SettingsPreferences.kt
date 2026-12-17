package virtus.synergy.repository.model

import java.time.ZonedDateTime

/**
 * Local user preference values persisted in private SharedPreferences (`app.conf`).
 */
data class SettingsPreferences(
    val notificationTime: ZonedDateTime,
    val emojiTime: ZonedDateTime,
)
