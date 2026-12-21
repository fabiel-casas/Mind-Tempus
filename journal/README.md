# `:journal` — Journal Entry Creation & Editor Feature

## Purpose
The `:journal` module is focused strictly on **creating and editing a journal entry** — capturing the user's emotional state, writing/formatting contextual notes, and saving them to `:repository`. Nothing else belongs in this module (no timeline listing, no settings, no database ownership).

## Responsibilities
- **Emotion Selection (`screens/journal/selector/`):** `EmotionsSelectorScreen`, `EmotionsSelectorViewModel`, and `EmotionsSelectorContract` (MVI) — reads clusters from `EmotionCatalog` and creates a new entry via `JournalRepository`.
- **Entry Text Editor (`screens/journal/details/`):** `JournalEntryScreen`, `JournalDetailsViewModel`, and `JournalDetailsContract` (MVI) — loads/creates an entry by ID, manages paragraph editing & rich text formatting, and saves notes via `JournalRepository`.
- **Rich Text Input Helpers (`ui/`, `extensions/`):** `PageRowInput`, `TextEditorTools`, `StyledSpanVisualTransformation`, and `InlineSpanReducer` (converting losslessly to/from `:repository`'s `JournalNoteDocument` via `InlineHtmlSanitizer` and `JournalNoteCodec`).
- **DI Registration:** Exposes `journalModule` for Koin.

## Architecture (MVI)
Follows pure-Kotlin Coroutines MVI (`MviViewModel` from `:core`):
- UI dispatches `EmotionsSelectorIntent` / `JournalDetailsIntent` via `viewModel::onIntent`.
- ViewModels reduce immutable `StateFlow` state and emit one-shot navigation effects (`NavigateBack`, `NavigateToJournal`).

## Dependencies
- Internal: `:core`, `:repository`, `:design_system`, `:analytics`.
- Never depends on `:timeline`, `:settings`, or `:app`.
