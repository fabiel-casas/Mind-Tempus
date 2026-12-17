package virtus.synergy.core.mvi

/**
 * Marker interface for an immutable UI state rendered by a Compose screen.
 *
 * All fields in an [MviState] implementation should be immutable (`val`, immutable collections)
 * so Compose can skip unnecessary recompositions and state transitions remain predictable.
 */
interface MviState

/**
 * Marker interface for user actions and screen lifecycle events dispatched from the UI
 * to an [MviViewModel] via [MviViewModel.onIntent].
 */
interface MviIntent

/**
 * Marker interface for one-shot side effects emitted by an [MviViewModel] and consumed once
 * by the UI (for example: navigation, snackbars, permission prompts, or external intents).
 */
interface MviEffect
