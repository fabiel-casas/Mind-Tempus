# MindTempus — Architecture & Decision Records

This document defines MindTempus's multi-module project structure, its **Model–View–Intent (MVI)** UI architecture, and the recorded Architecture Decision Records (ADRs) behind these choices.

---

## 1. Multi-Module Structure

MindTempus separates concerns into focused Gradle modules so each module has one clear responsibility, fast incremental builds, and strict boundaries:

| Module | Layer | Responsibility | Documentation |
| :--- | :--- | :--- | :--- |
| `:app` | Composition Root | Application entry point, Koin bootstrap, `MainActivity`, Navigation Compose wiring (`MainNavigationHost`), reminder notifications, backup rules, and future Glance widget host. | [`app/README.md`](../app/README.md) |
| `:journal` | Feature | Creating and editing a single journal entry: emotion selection (`EmotionsSelectorScreen`), rich text input/formatting (`JournalEntryScreen`), and saving via `:repository`. Nothing else. | [`journal/README.md`](../journal/README.md) |
| `:timeline` | Feature | Chronological history listing of entries (grouped by Day/Week/Month) and future on-device emotional summaries (`TimelineScreen`). | [`timeline/README.md`](../timeline/README.md) |
| `:settings` | Feature | User preferences and app configuration: notification reminders, emoji timing, and upcoming world clock timezone & theme settings (`SettingsScreen`). | [`settings/README.md`](../settings/README.md) |
| `:repository` | Data / Domain | Single source of truth for local-first storage: Room database (`MindTempusDataBase` / `mindTempus.db`), DAOs, schemas, migrations, private `SharedPreferences` (`app.conf`), domain models, `EmotionCatalog`, and Repository APIs. | [`repository/README.md`](../repository/README.md) |
| `:design_system` | Shared UI | Feature-agnostic Material 3 tokens, `MT*` components, drawables, and localized string resources. | [`design_system/README.md`](../design_system/README.md) |
| `:core` | Foundation | Pure Kotlin/Android helpers (`DateFunctions`, `CatchFunctions`, `NotificationCreator`, `NotificationConstants`) and lightweight MVI base primitives (`MviViewModel`, `MviState`, `MviIntent`, `MviEffect`). | [`core/README.md`](../core/README.md) |
| `:analytics` | Shared Infra | Anonymous structural Firebase Analytics wrapper (`guest` user ID only, zero PII). | [`analytics/README.md`](../analytics/README.md) |

### Dependency Graph

```mermaid
flowchart TD
    app[":app (Wiring & Navigation)"]

    journal[":journal (Entry Editor & Emotion Input)"]
    timeline[":timeline (Entries List & Summaries)"]
    settings[":settings (App Preferences)"]

    repository[":repository (Room DB, Preferences & Catalog)"]
    designSystem[":design_system (Material 3 Tokens & MT* UI)"]
    analytics[":analytics (Anonymous Structural Events)"]
    core[":core (Utilities & MVI Base)"]

    app --> journal
    app --> timeline
    app --> settings
    app --> repository
    app --> designSystem
    app --> analytics
    app --> core

    journal --> repository
    journal --> designSystem
    journal --> analytics
    journal --> core

    timeline --> repository
    timeline --> designSystem
    timeline --> analytics
    timeline --> core

    settings --> repository
    settings --> designSystem
    settings --> analytics
    settings --> core

    repository --> core
    designSystem --> analytics
```

### Module Boundary Rules

1. **Feature modules never depend on each other:** `:journal`, `:timeline`, and `:settings` are independent siblings. Cross-feature navigation is emitted as an `MviEffect` and wired through callback lambdas inside `:app`'s `MainNavigationHost`.
2. **Only `:repository` touches Room and `SharedPreferences`:** Feature modules read/write through `JournalRepository` and `SettingsRepository` using domain models (`JournalEntry`, `SettingsPreferences`) — never directly importing `@Entity` tables or DAOs.
3. **`:design_system` is 100% feature-agnostic:** It never depends on `:repository` or any feature module.
4. **`:core` has zero internal project dependencies:** It stays lightweight so every module can depend on it safely.

---

## 2. MVI Architecture Guide (Pure Kotlin Coroutines)

Every feature screen in MindTempus uses **Model–View–Intent (MVI)** built on pure Kotlin Coroutines (`StateFlow` + `Channel`) via `MviViewModel` in `:core` (`virtus.synergy.core.mvi`).

### Core Loop

```mermaid
flowchart LR
    UI["Compose UI (View)"] -->|"onIntent(Intent)"| VM["MviViewModel"]
    VM -->|"calls"| Repo[":repository"]
    Repo -->|"data / Flow"| VM
    VM -->|"updateState { copy(...) }"| State["StateFlow<MviState>"]
    State -->|"collectAsStateWithLifecycle()"| UI
    VM -->|"emitEffect(Effect)"| Effects["Channel<MviEffect>"]
    Effects -->|"LaunchedEffect { collect }"| UI
```

### The 4 Building Blocks

1. **State (`MviState`):** A single immutable `data class` representing everything the screen needs to render right now (loading flags, list items, form values, selected filters). Always use immutable `val` properties and Kotlin read-only collections (`List`, `Map`).
2. **Intent (`MviIntent`):** A `sealed interface` listing every user action or lifecycle trigger the screen can send to the ViewModel (e.g., `SaveClicked`, `EmotionLevelChanged(level)`, `EntryClicked(id)`). The ViewModel exposes a single entry point: `onIntent(intent)`.
3. **Effect (`MviEffect`):** A `sealed interface` for **one-shot side effects** that should happen once and *not* replay on screen rotation (e.g., `NavigateBack`, `NavigateToJournal(id)`, `RequestNotificationPermission`, `ShowSnackbar`). Delivered via a buffered `Channel` exposed as `Flow<E>`.
4. **ViewModel (`MviViewModel<S, I, E>`):** Lives in `virtus.synergy.core.mvi.MviViewModel`. Owns state reduction via `updateState { copy(...) }` and emits one-shot effects via `emitEffect(...)`.

### Quick Cheat Sheet: State vs. Effect

| Question | Put it in `State` (`MviState`) | Put it in `Effect` (`MviEffect`) |
| :--- | :---: | :---: |
| Should it still be visible after rotating the screen? | Yes | No |
| Does it describe *what the UI looks like*? (text, list, toggle, loading) | Yes | No |
| Is it a one-time event? (navigate, open system settings, show snackbar) | No | Yes |

### Canonical Screen Template

Every feature screen is split into three clean pieces:

1. **`<Feature>Contract.kt`** — Defines `<Feature>State`, `<Feature>Intent`, and `<Feature>Effect`.
2. **`<Feature>ViewModel.kt`** — Extends `MviViewModel<State, Intent, Effect>`, receives repositories via constructor injection (plus `ioDispatcher: CoroutineDispatcher = Dispatchers.IO` for deterministic tests), and handles all intents inside `onIntent(intent)`.
3. **`<Feature>Screen.kt`**:
   - **Stateful Route (`<Feature>Screen`):** Obtains `koinViewModel()`, collects `state` with `collectAsStateWithLifecycle()`, handles `effects` inside `LaunchedEffect(viewModel)`, and passes `state` + `viewModel::onIntent` down.
   - **Stateless UI (`<Feature>Content`):** Takes **only** `(state: <Feature>State, onIntent: (<Feature>Intent) -> Unit)` — zero ViewModel, Koin, or repository imports. Keeps logic to a strict minimum (animations, show/hide transitions, and Compose theme/resource resolution); all view types, correlated sub-options, selection states, and interaction reactions are prepared in the ViewModel/Delegate/Mapper layer.
4. **ViewModel Delegates (for Rich Sub-Components):** When a screen hosts a cohesive interactive area (e.g., the journal editor toolbar), extract its UI-ready state preparation and intent routing into a Koin `factory`-injected delegate (`EditorToolbarDelegate`) so the primary ViewModel remains lean and every UI decision stays unit-testable.

---

## 3. Architecture Decision Records (ADRs)

### ADR-001: Feature-by-Concern Multi-Module Split
- **Date:** 2026-12-17
- **Status:** Accepted
- **Context:** Previously, `:journal` acted as a monolith holding Room entities/DAOs, SharedPreferences logic, the entries list, settings, emotion selection, and the journal entry editor. This blurred boundaries and slowed feature iteration.
- **Decision:** Split the monolith into focused modules:
  - `:repository` owns Room (`MindTempusDataBase`), schemas, migrations, `SharedPreferences` (`app.conf`), domain models, `EmotionCatalog`, and Repository contracts.
  - `:journal` owns strictly entry creation & text editing (`EmotionsSelectorScreen`, `JournalEntryScreen`) and saving via `JournalRepository`.
  - `:timeline` owns chronological entry listing and future on-device summaries (`TimelineScreen`).
  - `:settings` owns app configuration (`SettingsScreen`).
- **Consequences:** Feature modules are decoupled siblings that compile independently, cannot leak persistence details across features, and map cleanly to the product roadmap.

### ADR-002: Pure Kotlin Coroutines MVI Architecture
- **Date:** 2026-12-17
- **Status:** Accepted
- **Context:** Previous ViewModels mixed `mutableStateOf` Compose holders, multiple public mutation functions, and nullable state flags for navigation (`navigationEvent = mutableStateOf<String?>(null)`), making state transitions harder to reason about and test.
- **Decision:** Standardize all feature screens on **MVI** implemented with pure Kotlin Coroutines (`StateFlow<S>`, `onIntent(I)`, `Channel<E>`) using a shared `MviViewModel` base class in `:core` — with zero third-party MVI library dependencies.
- **Consequences:** Every screen has a single unidirectional data flow (`Intent → ViewModel → State / Effect`), immutable Compose-friendly states, clean one-shot navigation effects, and fast deterministic JUnit tests.

### ADR-003: Keep Navigation Wiring in `:app`
- **Date:** 2026-12-17
- **Status:** Accepted
- **Context:** With multiple independent feature modules (`:journal`, `:timeline`, `:settings`), something must connect routes and handle cross-feature navigation.
- **Decision:** Keep `NavDestination` and `MainNavigationHost` inside `:app` for now rather than introducing a separate `:navigation` module. Feature modules emit navigation intents as `MviEffect`s and expose plain Kotlin callback lambdas (`navigateToJournal`, `onBackAction`, etc.).
- **Consequences:** Minimal boilerplate and zero circular dependencies today; if navigation grows significantly later, it can be extracted cleanly without changing feature module APIs.

### ADR-004: Local-First Persistence & Non-Destructive Schema Ownership in `:repository`
- **Date:** 2026-12-17
- **Status:** Accepted
- **Context:** MindTempus's privacy guarantee requires 100% on-device storage with zero cloud sync, zero cloud backup of journal databases, and zero destructive Room migrations.
- **Decision:** Centralize `MindTempusDataBase` (`mindTempus.db`), `exportSchema = true`, exported JSON schemas (`repository/schemas/`), and explicit `Migration(N, N+1)` definitions inside `:repository`. Preserve the exact `JournalEntryTable` v2 schema and `identityHash` (`09f98b1ef9ae40a0d1f218e8ff84a54f`) so existing on-device databases open seamlessly.
- **Consequences:** All persistence safety checks, privacy invariants, and Room migrations live in one predictable module.

### ADR-005: Versioned Multimodal JSON Note Document Standard (`schemaVersion = 1`)
- **Date:** 2026-12-19
- **Status:** Accepted
- **Context:** Previously, `NoteParagraphCodec` inside `:journal` persisted Compose UI state (`Paragraph` including `TextFieldValue` and `isFocused`) directly to `JournalEntryTable.note` via Gson, while `:timeline` duplicated a partial Gson parser for card previews. Upcoming features require rich text formatting (`MT-205`), smooth multi-line editing (`MT-206`), interleaved voice notes & transcriptions (`MT-207`, `MT-208`), and local image attachments.
- **Decision:** Standardize `JournalEntryTable.note` on a versioned JSON document envelope (`schemaVersion = 1`) containing an ordered, polymorphic `blocks[]` array (`heading` with `level = 1..3`, `paragraph`, `audio`, `image`, plus forward-compatible `Unknown` fallback), using a strict inline HTML allowlist (`<b>`, `<i>`, `<u>`, `<s>` with `&`, `<`, `>` entity escaping) inside text fields. Own the canonical models (`JournalNoteDocument`, `NoteBlock`) and `JournalNoteCodec` exclusively inside `:repository` using `kotlinx.serialization`, with lossless backward-compatible decoding of legacy Gson `Paragraph[]` arrays and raw plain text. Store audio/image binaries exclusively as relative paths under backup-excluded `context.filesDir/media/`, paired with a planned Room `MediaAttachmentTable` index for cascade deletion and fast media filtering. Full specification: [`docs/JOURNAL_NOTE_SCHEMA.md`](JOURNAL_NOTE_SCHEMA.md).
- **Consequences:** Zero Compose UI state leaks into SQLite; `:journal`, `:timeline`, and future on-device summaries share one codec; new block types can be added without Room migrations; adopting v1 JSON requires no immediate database migration.

### ADR-006: Vertical Slice Architecture Inside Feature Modules
- **Date:** 2026-12-24
- **Status:** Accepted
- **Context:** Organizing feature modules by horizontal technical layers (`domain/usecase/`, `domain/mapper/`, `ui/`, `extensions/`, `screens/`) scatters a single user capability across 4–5 directories, increasing cognitive load and context-switching for both engineers and AI coding agents as new capabilities (voice notes, bullet lists, emotional summaries, world clock) are added.
- **Decision:** Organize code inside feature modules (`:journal`, and organically inside `:timeline` and `:settings` as new capabilities are added) by **vertical slices / capabilities** rather than module-wide horizontal layer folders. Each slice co-locates its MVI contract, thin ViewModel, Compose UI, single-responsibility use cases, stateless mappers, helpers, slice-level Koin module (composed via `includes(...)` into the feature's module and loaded at the application level), and mirrored unit tests. Preserve `:repository` (`ADR-004`, `ADR-005`), `:design_system`, `:core`, and `:analytics` as shared foundation modules.
- **Consequences:** High locality of behavior (one directory per capability), cleaner AI-assisted development, preserved SRP and Koin `factory`-first DI, and frictionless addition of new roadmap slices (`editor/bulletlist`, `editor/voicenote`, `timeline/summary`, `settings/worldclock`) without polluting unrelated features.

### ADR-007: `UiText` String Resource Wrapper in `:design_system`
- **Date:** 2026-12-24
- **Status:** Accepted
- **Context:** Keeping Compose UI declarative and unit-testable requires preparing labels, formatted strings, pluralized counts, and accessibility descriptions in the ViewModel/Mapper layer without injecting Android `Context` into ViewModels or leaking string formatting/concatenation logic into Composables. Meanwhile, `:core` must remain Compose-free, and `:design_system` already owns MindTempus's localized string resources and Compose setup.
- **Decision:** Co-locate the sealed `UiText` wrapper and its resolvers in a dedicated `text/` slice inside `:design_system` (`virtus.synergy.design_system.text`: `UiText.kt` + `UiTextCompose.kt`), supporting four value-equality-safe variants:
  - `UiText.Dynamic(value)` — raw runtime strings (user text, emoji, pre-formatted values).
  - `UiText.Resource(resId, args)` — `@StringRes` with optional format arguments (recursively resolving nested `UiText` arguments).
  - `UiText.Plural(resId, quantity, args)` — `@PluralsRes` with quantity and optional format arguments (recursively resolving nested `UiText` arguments).
  - `UiText.Combined(parts, separator)` — ordered concatenation of multiple `UiText` parts with an optional separator.
  Expose `@Composable fun UiText.asString()` (backed by `stringResource` / `pluralStringResource`) alongside `UiText.asString(context)` / `UiText.asString(resources)` for non-Compose Android layers (notifications, Glance widgets).
- **Consequences:** `:core` stays clean and Compose-free; all `UiText` types, resolvers, and string resources live together in one discoverable `:design_system` slice (`design_system/.../text/`); ViewModels and mappers stay 100% `Context`-free and unit-testable with structural `assertEquals`; Composables resolve prepared text in a single `.asString()` call.
