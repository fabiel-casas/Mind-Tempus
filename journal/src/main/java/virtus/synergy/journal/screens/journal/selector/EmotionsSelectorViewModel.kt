package virtus.synergy.journal.screens.journal.selector

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import virtus.synergy.core.mvi.MviViewModel
import virtus.synergy.core.resultCatching
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.model.EmotionCatalog

class EmotionsSelectorViewModel(
    private val journalRepository: JournalRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MviViewModel<EmotionsSelectorState, EmotionsSelectorIntent, EmotionsSelectorEffect>(
    initialState = EmotionsSelectorState()
) {

    override fun onIntent(intent: EmotionsSelectorIntent) {
        when (intent) {
            is EmotionsSelectorIntent.EmotionLevelChanged -> updateEmotionLevel(intent.level)
            is EmotionsSelectorIntent.EmojiSelected -> createJournalEntry(intent.emoji)
            EmotionsSelectorIntent.BackClicked -> emitEffect(EmotionsSelectorEffect.NavigateBack)
        }
    }

    private fun updateEmotionLevel(level: Float) {
        updateState {
            copy(
                emotionalLevel = level,
                emojis = EmotionCatalog.emojisForLevel(level.toInt()),
            )
        }
    }

    private fun createJournalEntry(emoji: String) {
        val level = currentState.emotionalLevel.toInt()
        viewModelScope.launch(ioDispatcher) {
            resultCatching {
                journalRepository.createEntry(
                    emotionLevel = level,
                    emoji = emoji,
                )
            }.onSuccess { createdId ->
                emitEffect(EmotionsSelectorEffect.NavigateToJournal(createdId))
            }
        }
    }
}
