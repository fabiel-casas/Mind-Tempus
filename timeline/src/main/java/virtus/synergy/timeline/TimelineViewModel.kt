package virtus.synergy.timeline

import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import virtus.synergy.core.logError
import virtus.synergy.core.mvi.MviViewModel
import virtus.synergy.core.toDayOfTheWeek
import virtus.synergy.core.toHourMinutes
import virtus.synergy.core.toMonthYear
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.JournalEntry

class TimelineViewModel(
    private val journalRepository: JournalRepository,
) : MviViewModel<TimelineState, TimelineIntent, TimelineEffect>(
    initialState = TimelineState()
) {

    private val gson = Gson()

    init {
        observeEntries()
    }

    override fun onIntent(intent: TimelineIntent) {
        when (intent) {
            TimelineIntent.CreateEntryClicked -> emitEffect(TimelineEffect.NavigateToCreateEntry)
            TimelineIntent.SettingsClicked -> emitEffect(TimelineEffect.NavigateToSettings)
            is TimelineIntent.EntryClicked -> emitEffect(TimelineEffect.NavigateToEntry(intent.journalId))
        }
    }

    private fun observeEntries() {
        journalRepository.observeEntries()
            .catch { error ->
                error.logError()
                updateState { copy(isLoading = false) }
            }
            .onEach { entries ->
                val grouped = entries
                    .map { it.toUiItem() }
                    .groupBy { it.monthYear }
                updateState {
                    copy(
                        isLoading = false,
                        groupedEntries = grouped,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun JournalEntry.toUiItem(): JournalItemUi = JournalItemUi(
        id = id,
        emotion = emoji,
        emotionalLevel = emotionalLevel,
        dayOfTheWeek = creationTime.toDayOfTheWeek(),
        monthYear = creationTime.toMonthYear(),
        time = creationTime.toHourMinutes(),
        description = extractNotePreview(note),
    )

    private fun extractNotePreview(rawNote: String): String {
        if (rawNote.isBlank()) return ""
        return try {
            val type = object : TypeToken<List<NoteParagraphPreview>>() {}.type
            val paragraphs: List<NoteParagraphPreview> = gson.fromJson(rawNote, type)
            paragraphs.firstOrNull { !it.data.isNullOrBlank() }?.data.orEmpty()
        } catch (_: JsonSyntaxException) {
            rawNote
        }
    }

    private data class NoteParagraphPreview(
        val data: String? = null,
    )
}
