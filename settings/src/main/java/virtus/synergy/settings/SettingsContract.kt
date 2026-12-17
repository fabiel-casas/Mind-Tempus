package virtus.synergy.settings

import virtus.synergy.core.mvi.MviEffect
import virtus.synergy.core.mvi.MviIntent
import virtus.synergy.core.mvi.MviState
import java.time.ZonedDateTime

data class SettingsState(
    val isLoading: Boolean = true,
    val isNotificationPermissionGranted: Boolean = false,
    val notificationDisplayTime: String = "",
    val notificationTime: ZonedDateTime = ZonedDateTime.now(),
    val emojiDisplayTime: String = "",
    val emojiTime: ZonedDateTime = ZonedDateTime.now(),
) : MviState

sealed interface SettingsIntent : MviIntent {
    data object LoadSettings : SettingsIntent
    data class NotificationPermissionUpdated(val isGranted: Boolean) : SettingsIntent
    data class NotificationSwitchToggled(val isChecked: Boolean) : SettingsIntent
    data class NotificationTimeSelected(val selectedTime: ZonedDateTime) : SettingsIntent
    data class EmojiTimeSelected(val selectedTime: ZonedDateTime) : SettingsIntent
    data object BackClicked : SettingsIntent
}

sealed interface SettingsEffect : MviEffect {
    data object NavigateBack : SettingsEffect
    data object RequestNotificationPermission : SettingsEffect
    data object OpenAppNotificationSettings : SettingsEffect
}
