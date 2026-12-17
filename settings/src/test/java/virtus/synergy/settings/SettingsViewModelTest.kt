package virtus.synergy.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import virtus.synergy.core.NotificationCreator
import virtus.synergy.repository.SettingsRepository
import virtus.synergy.repository.model.SettingsPreferences
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSettingsRepository(
        private var notificationTime: ZonedDateTime = ZonedDateTime.of(2026, 6, 1, 9, 0, 0, 0, ZoneId.of("UTC")),
        private var emojiTime: ZonedDateTime = ZonedDateTime.of(2026, 6, 1, 8, 0, 0, 0, ZoneId.of("UTC")),
    ) : SettingsRepository {
        override suspend fun saveNotificationTime(hour: ZonedDateTime) {
            notificationTime = hour
        }

        override suspend fun saveEmojiTime(hour: ZonedDateTime) {
            emojiTime = hour
        }

        override suspend fun getSettings(): SettingsPreferences = SettingsPreferences(
            notificationTime = notificationTime,
            emojiTime = emojiTime,
        )

        override fun getNotificationTime(): ZonedDateTime = notificationTime
        override fun getEmojiTime(): ZonedDateTime = emojiTime
    }

    private class FakeNotificationCreator : NotificationCreator {
        var cancelCount = 0
        var createCount = 0
        override fun createNotification() {
            createCount++
        }

        override fun cancel() {
            cancelCount++
        }
    }

    @Test
    fun loadSettingsPopulatesFormattedTimes() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            notificationCreator = FakeNotificationCreator(),
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(SettingsIntent.LoadSettings)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(repository.getNotificationTime(), viewModel.state.value.notificationTime)
        assertEquals(repository.getEmojiTime(), viewModel.state.value.emojiTime)
    }

    @Test
    fun savingNotificationTimeReschedulesAlarm() = runTest {
        val repository = FakeSettingsRepository()
        val notifications = FakeNotificationCreator()
        val viewModel = SettingsViewModel(
            settingsRepository = repository,
            notificationCreator = notifications,
            ioDispatcher = testDispatcher,
        )
        val newTime = ZonedDateTime.of(2026, 6, 1, 20, 15, 0, 0, ZoneId.of("UTC"))

        viewModel.onIntent(SettingsIntent.NotificationTimeSelected(newTime))
        advanceUntilIdle()

        assertEquals(newTime, viewModel.state.value.notificationTime)
        assertEquals(1, notifications.cancelCount)
        assertEquals(1, notifications.createCount)
    }

    @Test
    fun togglingSwitchEmitsPermissionOrSystemSettingsEffect() = runTest {
        val viewModel = SettingsViewModel(
            settingsRepository = FakeSettingsRepository(),
            notificationCreator = FakeNotificationCreator(),
            ioDispatcher = testDispatcher,
        )

        viewModel.onIntent(SettingsIntent.NotificationSwitchToggled(true))
        advanceUntilIdle()
        assertEquals(SettingsEffect.RequestNotificationPermission, viewModel.effects.first())

        viewModel.onIntent(SettingsIntent.NotificationSwitchToggled(false))
        advanceUntilIdle()
        assertEquals(SettingsEffect.OpenAppNotificationSettings, viewModel.effects.first())
    }
}
