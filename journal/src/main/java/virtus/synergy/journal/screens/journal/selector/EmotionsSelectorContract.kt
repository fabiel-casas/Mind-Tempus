package virtus.synergy.journal.screens.journal.selector

import virtus.synergy.core.mvi.MviEffect
import virtus.synergy.core.mvi.MviIntent
import virtus.synergy.core.mvi.MviState

data class EmotionsSelectorState(
    val emotionalLevel: Float = 0f,
    val emotionalStatus: String = "",
    val emojis: List<String> = emptyList(),
) : MviState

sealed interface EmotionsSelectorIntent : MviIntent {
    data class EmotionLevelChanged(val level: Float) : EmotionsSelectorIntent
    data class EmojiSelected(val emoji: String) : EmotionsSelectorIntent
    data object BackClicked : EmotionsSelectorIntent
}

sealed interface EmotionsSelectorEffect : MviEffect {
    data object NavigateBack : EmotionsSelectorEffect
    data class NavigateToJournal(val journalId: String) : EmotionsSelectorEffect
}
