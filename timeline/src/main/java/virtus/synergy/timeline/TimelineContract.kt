package virtus.synergy.timeline

import virtus.synergy.core.mvi.MviEffect
import virtus.synergy.core.mvi.MviIntent
import virtus.synergy.core.mvi.MviState

data class TimelineState(
    val isLoading: Boolean = true,
    val groupedEntries: Map<String, List<JournalItemUi>> = emptyMap(),
) : MviState

data class JournalItemUi(
    val id: String,
    val emotion: String,
    val emotionalLevel: Int = 3,
    val dayOfTheWeek: String,
    val monthYear: String,
    val time: String,
    val description: String,
)

sealed interface TimelineIntent : MviIntent {
    data object CreateEntryClicked : TimelineIntent
    data object SettingsClicked : TimelineIntent
    data class EntryClicked(val journalId: String) : TimelineIntent
}

sealed interface TimelineEffect : MviEffect {
    data object NavigateToCreateEntry : TimelineEffect
    data object NavigateToSettings : TimelineEffect
    data class NavigateToEntry(val journalId: String) : TimelineEffect
}
