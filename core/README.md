# `:core` — Foundation Utilities & MVI Primitives

## Purpose
The `:core` module provides lightweight, shared Kotlin and Android primitives used across all other modules, including MindTempus's pure-Kotlin **MVI base contract**.

## Responsibilities
- **MVI Base Layer (`virtus.synergy.core.mvi`):**
  - `MviState` — Marker interface for immutable UI state data classes.
  - `MviIntent` — Marker interface for sealed user actions / lifecycle intents.
  - `MviEffect` — Marker interface for one-shot side effects (navigation, snackbars, system intents).
  - `MviViewModel<S, I, E>` — Lightweight `ViewModel` base class exposing `StateFlow<S>`, `onIntent(I)`, `updateState { ... }`, and buffered `Channel<E>` `effects`.
- **Date & Time Helpers (`DateFunctions.kt`):** `ZonedDateTime` formatting extensions (`toDayMonthYearTime`, `toDayOfTheWeek`, `toMonthYear`, `toHourMinutes`).
- **Error & Context Helpers:** `CatchFunctions.kt` (`resultCatching`, `runCatch`, `logError`), `ContextFunctions.kt`, `StringFunctions.kt`, `DataClass.kt`.
- **Notification Contracts:** `NotificationCreator` interface and `NotificationConstants` shared between `:settings` and `:app`.

## Dependencies
- Internal: **None** (root foundation module with zero dependencies on any other project module).
