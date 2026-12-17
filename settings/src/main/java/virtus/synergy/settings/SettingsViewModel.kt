package virtus.synergy.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import virtus.synergy.core.NotificationCreator
import virtus.synergy.core.mvi.MviViewModel
import virtus.synergy.core.runCatch
import virtus.synergy.core.toHourMinutes
import virtus.synergy.repository.SettingsRepository
import java.time.ZonedDateTime

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val notificationCreator: NotificationCreator,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(
    initialState = SettingsState()
) {

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.LoadSettings -> loadSettings()
            is SettingsIntent.NotificationPermissionUpdated -> updateState {
                copy(isNotificationPermissionGranted = intent.isGranted)
            }
            is SettingsIntent.NotificationSwitchToggled -> handleNotificationSwitch(intent.isChecked)
            is SettingsIntent.NotificationTimeSelected -> saveNotificationTime(intent.selectedTime)
            is SettingsIntent.EmojiTimeSelected -> saveEmojiTime(intent.selectedTime)
            SettingsIntent.BackClicked -> emitEffect(SettingsEffect.NavigateBack)
        }
    }

    private fun handleNotificationSwitch(isChecked: Boolean) {
        if (isChecked) {
            emitEffect(SettingsEffect.RequestNotificationPermission)
        } else {
            emitEffect(SettingsEffect.OpenAppNotificationSettings)
        }
    }

    private fun loadSettings() {
        viewModelScope.launch(ioDispatcher) {
            runCatch {
                val preferences = settingsRepository.getSettings()
                updateState {
                    copy(
                        isLoading = false,
                        notificationDisplayTime = preferences.notificationTime.toHourMinutes(),
                        notificationTime = preferences.notificationTime,
                        emojiDisplayTime = preferences.emojiTime.toHourMinutes(),
                        emojiTime = preferences.emojiTime,
                    )
                }
            }
        }
    }

    private fun saveNotificationTime(selectedTime: ZonedDateTime) {
        viewModelScope.launch(ioDispatcher) {
            runCatch {
                settingsRepository.saveNotificationTime(selectedTime)
                loadSettings()
                notificationCreator.cancel()
                notificationCreator.createNotification()
            }
        }
    }

    private fun saveEmojiTime(selectedTime: ZonedDateTime) {
        viewModelScope.launch(ioDispatcher) {
            runCatch {
                settingsRepository.saveEmojiTime(selectedTime)
                loadSettings()
            }
        }
    }
}
