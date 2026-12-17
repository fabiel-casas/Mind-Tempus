package virtus.synergy.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lightweight, pure-Kotlin MVI base [ViewModel].
 *
 * Unidirectional data flow:
 * 1. The UI dispatches user actions via [onIntent].
 * 2. The ViewModel runs domain/repository work and reduces immutable state via [updateState].
 * 3. The UI observes [state] (`StateFlow<S>`) to render declaratively.
 * 4. One-shot side effects (navigation, external intents, messages) are sent via [emitEffect]
 *    and collected from [effects].
 */
abstract class MviViewModel<S : MviState, I : MviIntent, E : MviEffect>(
    initialState: S,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    protected val currentState: S
        get() = _state.value

    private val _effects = Channel<E>(capacity = Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    abstract fun onIntent(intent: I)

    protected fun updateState(reducer: S.() -> S) {
        _state.update { current -> current.reducer() }
    }

    protected fun emitEffect(effect: E) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }
}
