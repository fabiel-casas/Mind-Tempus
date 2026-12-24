# `:journal` — Journal Entry Creation & Editor Feature

## Purpose
The `:journal` module is focused strictly on **creating and editing a journal entry** — capturing the user's emotional state, writing/formatting contextual notes, and saving them to `:repository`. Nothing else belongs in this module (no timeline listing, no settings, no database ownership).

## Vertical Slice Architecture (`ADR-006`)
Code inside `:journal` is organized by **vertical capability / slice** so every slice co-locates its UI, MVI contract/ViewModel, single-responsibility use cases, stateless mappers, helpers, Koin DI module, and mirrored unit tests:

```text
virtus.synergy.journal/
├── JournalModule.kt              // Composes slice modules via includes(editorModule, selectorModule)
├── editor/                       // Vertical Slice 1: Journal Entry Editor
│   ├── EditorModule.kt           // Slice Koin bindings (factory-first, zero single)
│   ├── JournalDetailsContract.kt // State, Intent, Effect, Editor UI models
│   ├── JournalDetailsViewModel.kt// Thin MVI orchestrator
│   ├── JournalEntryScreen.kt     // Stateful route + stateless JournalEntryScreenContent
│   ├── persistence/              // Load/save & canonical JournalNoteDocument mapping
│   │   ├── JournalNoteDocumentMapper.kt
│   │   ├── LoadJournalEntryUseCase.kt
│   │   └── SaveJournalEntryUseCase.kt
│   ├── editing/                  // Keyboard, single/double-Enter, Backspace merge, focus & row input
│   │   ├── EditParagraphTextUseCase.kt
│   │   ├── MergeParagraphOnBackspaceUseCase.kt
│   │   ├── FocusParagraphUseCase.kt
│   │   ├── RowSentinelCodec.kt
│   │   └── PageRowInput.kt
│   ├── formatting/               // Inline styles, H1-H3 headings & visual transformation
│   │   ├── ApplyHeadingLevelUseCase.kt
│   │   ├── ToggleInlineStyleUseCase.kt
│   │   ├── InlineSpanReducer.kt
│   │   └── StyledSpanVisualTransformation.kt
│   └── toolbar/                  // UI-ready toolbar state, ViewModel delegate & declarative bar
│       ├── EditorToolbarContract.kt
│       ├── EditorToolbarStateMapper.kt
│       ├── EditorToolbarDelegate.kt
│       └── ToolsBottomBar.kt
├── selector/                     // Vertical Slice 2: Emotion Selector (until retired in MT-209)
│   ├── SelectorModule.kt         // Slice Koin bindings
│   ├── EmotionsSelectorContract.kt
│   ├── EmotionsSelectorViewModel.kt
│   └── EmotionsSelectorScreen.kt
└── prototype/                    // Temporary visual reference (tracked for review & removal in MT-212)
    └── MindLogScreen.kt
```

## Architecture (MVI + Vertical Slices + ViewModel Delegates + Koin `factory`-First DI)
- UI dispatches `JournalDetailsIntent` / `EmotionsSelectorIntent` via `viewModel::onIntent` and keeps Compose strictly declarative (animations, show/hide, and Compose theme/resource resolution only).
- ViewModels stay thin orchestrators delegating business logic to co-located single-responsibility use cases, UI-ready mappers, and ViewModel delegates (such as `EditorToolbarDelegate` for bottom toolbar state, correlated menu options, and tool actions).
- Every slice owns its own Koin module (`editorModule`, `selectorModule`) using `factory { ... }` for mappers, delegates, and use cases (avoiding `single` for memory management) and composed via `includes(...)` in `journalModule`.

## Dependencies
- Internal: `:core`, `:repository`, `:design_system`, `:analytics`.
- Never depends on `:timeline`, `:settings`, or `:app`.
