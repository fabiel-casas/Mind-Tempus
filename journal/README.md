# `:journal` — Journal Entry Creation & Editor Feature

## Purpose
The `:journal` module is focused strictly on **creating and editing a journal entry** — capturing the user's emotional state, writing/formatting contextual notes, and saving them to `:repository`. Nothing else belongs in this module (no timeline listing, no settings, no database ownership).

## Responsibilities
- **Emotion Selection (`screens/journal/selector/`):** `EmotionsSelectorScreen`, `EmotionsSelectorViewModel`, and `EmotionsSelectorContract` (MVI) — reads clusters from `EmotionCatalog` and creates a new entry via `JournalRepository`.
- **Entry Text Editor (`screens/journal/details/`):** `JournalEntryScreen`, `JournalDetailsContract`, and thin MVI orchestrator `JournalDetailsViewModel` — routes intents to single-responsibility use cases and emits one-shot effects (`NavigateBack`).
- **Domain Mappers (`domain/mapper/`):**
  - `JournalNoteDocumentMapper` — maps losslessly between `:repository`'s canonical `JournalNoteDocument` (`schemaVersion = 1`) and editable `Paragraph` rows + anchored non-text multimodal blocks (`PreservedNonTextBlock`).
  - `JournalToolsStateMapper` — projects active heading level and inline styles onto toolbar toggle states.
- **Editor Use Cases (`domain/usecase/`):**
  - `LoadJournalEntryUseCase` & `SaveJournalEntryUseCase` — persistence boundary with `JournalRepository`.
  - `EditParagraphTextUseCase` — cursor tracking, inline span edits, single-Enter Heading split, double-Enter Paragraph split, and multi-line paste.
  - `MergeParagraphOnBackspaceUseCase` — cross-row Backspace deletion/merging at offset `0`.
  - `ApplyHeadingLevelUseCase` — H1/H2/H3/Body switching with active-line splitting on multi-line paragraphs.
  - `ToggleInlineStyleUseCase` — collapsed typing-mode and range inline formatting (`Bold`, `Italic`, `Underline`, `Strikethrough`).
  - `FocusParagraphUseCase` — row focus switching, empty-canvas trailing focus, and row insertion.
- **Rich Text Input Helpers (`ui/`, `extensions/`):** `PageRowInput` (`BasicTextField` with `ImeAction.Default`), `TextEditorTools`, `StyledSpanVisualTransformation`, `InlineSpanReducer`, and `RowSentinelCodec`.
- **DI Registration:** Exposes `journalModule` registering mappers, use cases, and ViewModels for Koin.

## Architecture (MVI + Single-Responsibility Use Cases)
Follows pure-Kotlin Coroutines MVI (`MviViewModel` from `:core`) with single-responsibility mappers and use cases:
- UI dispatches `EmotionsSelectorIntent` / `JournalDetailsIntent` via `viewModel::onIntent`.
- `JournalDetailsViewModel` delegates business/document logic to `domain/usecase/*` and `domain/mapper/*`, reduces immutable `StateFlow` state, and emits one-shot navigation effects (`NavigateBack`, `NavigateToJournal`).

## Dependencies
- Internal: `:core`, `:repository`, `:design_system`, `:analytics`.
- Never depends on `:timeline`, `:settings`, or `:app`.
