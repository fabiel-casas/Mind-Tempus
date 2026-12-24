# MindTempus — Agent & Engineering Guide

## 1. Product Overview

**MindTempus** is a private, local-first Android emotional journaling application designed to help users take control of their emotions and track their progress over time:

1. **Effortless Emotional Logging:** Rapidly register emotional states throughout the day using curated pre-set emotion clusters (`EmotionCatalog.clusterOfEmotionsMap` in `:repository`) plus user-defined **custom emotions**, with an optional brief contextual note.
2. **Local-First Privacy (Non-Negotiable):** All personal journal data remains strictly on the user's device (`MindTempusDataBase` / `mindTempus.db` and private `SharedPreferences` `app.conf` inside `:repository`). Zero external backend servers, zero cloud backups of the journal database, and zero PII or journal content in analytics, Crashlytics, or logs.
3. **Timeline & Emotional Progress Tracking:** Chronological emotional history grouped by **day, week, and month** (using `ZonedDateTime` and explicit `ZoneId`), plus **long-term emotional summaries** computed 100% on-device in `:timeline`.
4. **World Time & Latest Emotional Status Widget:** Offline Jetpack Glance home screen widget (`glance-appwidget` in `gradle/libs.versions.toml`) displaying the current time in a user-selected country/timezone (`ZoneId`) alongside the latest emotional status, with a fast deep link into logging.
5. **Calm, Intuitive, Customizable UX:** Material 3 + Jetpack Compose (`:design_system`), Light & Dark themes, edge-to-edge layout, accessible copy, and customizable check-in reminder notifications in `:settings`.

---

## 2. Emotion Wheel & Scientific Foundation

The emotion wheel and emoji clustering (`EmotionCatalog.clusterOfEmotionsMap` in `:repository`) are grounded in peer-reviewed affective computing research:

- **Citation:** Kutsuzawa, G., Umemura, H., Eto, K., & Kobayashi, Y. (2022). *Classification of 74 facial emoji's emotional states on the valence-arousal axes.* **Scientific Reports**, 12, 398. https://www.nature.com/articles/s41598-021-04357-7 (DOI: `10.1038/s41598-021-04357-7`)
- **Theoretical Model:** Russell's core affect model (valence × arousal axes, U-shaped distribution: high arousal at strong negative and strong positive extremes; low arousal near neutral).

### Mapping from Paper's 6 Empirical Clusters to MindTempus's 5 Levels (`emotionalLevel` `1..5`)

| MindTempus Level | Empirical Cluster(s) (Kutsuzawa et al., 2022) | Affective Profile (Valence × Arousal) | Emoji Count |
| :---: | :--- | :--- | :---: |
| **1** | Cluster 1 — Strong negative sentiment | Very low valence, high arousal (angry, fearful, distressed) | 12 |
| **2** | Cluster 2 — Moderately negative sentiment | Low valence, moderate arousal (worried, pensive, sad) | 11 |
| **3** | Clusters 3 & 4 combined (`// Neutral negative 3` & `// Neutral positive 4`) | Neutral/moderate valence, low arousal (calm, ambivalent, surprised) | 30+ (neutral negative & neutral positive) |
| **4** | Cluster 5 — Moderately positive sentiment | High valence, moderate arousal (contented, happy, warm) | 10 |
| **5** | Cluster 6 — Strong positive sentiment | Very high valence, high arousal (elated, joyful, excited) | 11 |

### Scientific Rules
- **Preserve Built-in Clusters:** Never arbitrarily move, drop, or recategorize the built-in emojis in `EmotionCatalog.clusterOfEmotionsMap`; their cluster membership reflects the published empirical model.
- **Valence–Arousal Alignment:** Emotion wheel UX, semantic colors, and on-device emotional summaries must align with the valence–arousal axes (distinguishing negative/neutral/positive valence and low/high arousal extremes).
- **Custom Emotions:** User-defined custom emotions must be stored in a dedicated Room entity inside `:repository` (separate from the built-in `EmotionCatalog.clusterOfEmotionsMap`) and assigned an explicit `emotionalLevel` (`1..5`) so they integrate cleanly with timelines and summaries.

---

## 3. Privacy & Data Handling Rules (Non-Negotiable)

1. **Zero Personal Data in Analytics or Crashlytics:**
   - Firebase Analytics (`:analytics` / `AnalyticsClientImpl`) is restricted to anonymous structural interaction events using the `"guest"` user ID only.
   - **Never** attach journal note text, titles, emoji characters, `emotionalLevel`, custom emotion labels, timestamps of entries, or any PII to `analyticsProperties(...)`, Firebase events, or Crashlytics custom keys/logs.
2. **Zero Sensitive Logging:**
   - **Never** log journal notes, user keystrokes, emoji selections, custom emotions, or DB rows via `android.util.Log`, `println`, or crash reporters.
3. **Local-Only Storage & Backup Exclusion:**
   - All journal data lives exclusively in Room (`mindTempus.db`) and private `SharedPreferences` (`app.conf`, `Context.MODE_PRIVATE`), owned by `:repository`.
   - Both `app/src/main/res/xml/backup_rules.xml` (`<full-backup-content>`) and `app/src/main/res/xml/data_extraction_rules.xml` (`<cloud-backup>`) must exclude the database (`<exclude domain="database" path="." />`) so personal journals are never uploaded to cloud backup services.
4. **Non-Destructive Database Evolution:**
   - **Never** call `.fallbackToDestructiveMigration(...)` on `MindTempusDataBase`.
   - Always keep `exportSchema = true`, commit exported Room schema JSONs under `repository/schemas/`, and write explicit `Migration(N, N+1)` objects for every schema change.
5. **No Secrets in VCS:**
   - Never commit `key.properties`, keystores (`*.jks`, `*.keystore`), `app/google-services.json`, or `app/mind-tempus.json`.

---

## 4. Architecture & Module Map

MindTempus is a multi-module Gradle Android project (`settings.gradle.kts`). See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for the dependency graph, MVI + Vertical Slice guide, and Architecture Decision Records (`ADR-001`–`ADR-007`). Every module also carries its own `README.md`.

| Module | Package / Namespace | Responsibility |
| :--- | :--- | :--- |
| `:app` | `virtus.synergy.mindtempus` | Composition root: `MindTempusApplication`, Koin bootstrap (`mainModule` + all feature/data modules), `MainActivity`, Navigation Compose host (`MainNavigationHost`, `NavDestination`), reminder notifications (`NotificationScheduler`, `NotificationBroadcastReceiver`), backup/extraction rules, and future Glance widget host. |
| `:repository` | `virtus.synergy.repository` | Local-first data layer: Room database (`MindTempusDataBase`, `JournalDao`, `JournalEntryTable`, `ZonedDateTimeTypeConverter`, exported schemas), private `SharedPreferences` (`app.conf`), domain models (`JournalEntry`, `SettingsPreferences`), `EmotionCatalog`, Repository APIs (`JournalRepository`, `SettingsRepository`), and Koin `repositoryModule`. |
| `:journal` | `virtus.synergy.journal` | Entry creation & editor feature ONLY, organized by **vertical slices**: `editor/` (`JournalEntryScreen`, `JournalDetailsViewModel`, `JournalDetailsContract`, `EditorModule`, plus capability sub-slices `persistence/`, `editing/`, `formatting/`, `toolbar/`), `selector/` (`EmotionsSelectorScreen`, `SelectorModule`), and aggregator `journalModule`. |
| `:timeline` | `virtus.synergy.timeline` | Chronological entries listing and future on-device emotional summaries: `TimelineScreen`, `TimelineViewModel`, `TimelineContract`, and Koin `timelineModule`. |
| `:settings` | `virtus.synergy.settings` | User preferences & configuration feature: `SettingsScreen`, `SettingsViewModel`, `SettingsContract`, and Koin `settingsModule`. |
| `:design_system` | `virtus.synergy.design_system` | Feature-agnostic Material 3 UI library: theme tokens (`Color.kt`, `Theme.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Elevation.kt`, `EmotionColors.kt`), reusable `MT*` Compose components, `UiText` string resource wrapper & Compose resolver (`text/UiText.kt`, `text/UiTextCompose.kt`), vector drawables, and localized string resources (`values/strings.xml`, `values-es/strings.xml`). |
| `:core` | `virtus.synergy.core` | Lightweight shared Android/Kotlin utilities (`DateFunctions.kt`, `ContextFunctions.kt`, `CatchFunctions.kt`, `StringFunctions.kt`, `NotificationCreator`, `NotificationConstants`, `DataClass`) and pure-Kotlin MVI base abstractions (`MviViewModel`, `MviState`, `MviIntent`, `MviEffect`). |
| `:analytics` | `virtus.synergy.analytics` | Anonymous structural event tracking wrapper around Firebase Analytics (`AnalyticsClientImpl` with `guest` user ID, `AnalyticsHandler`, Compose modifiers `flowTag`, `screenTag`, `elementTag`, `trackOnDisplay`, `trackableClick`). |

### Module Boundary Rules
- **No feature-to-feature dependencies:** `:journal`, `:timeline`, and `:settings` never depend on one another; cross-feature navigation is wired in `:app`'s `MainNavigationHost`.
- **Single persistence owner:** Only `:repository` accesses Room and `SharedPreferences`. Feature modules consume repository interfaces (`JournalRepository`, `SettingsRepository`).
- **Keep module READMEs current:** Whenever a module's responsibility or public API changes meaningfully, update its `<module>/README.md`.

---

## 5. Engineering Conventions

- **SDK & Toolchain:** `minSdk = 28`, `compileSdk = 36`, `targetSdk = 36`, JVM toolchain **21**, Kotlin **2.2.0**, AGP **8.12.3**, Compose BOM **2025.06.01**, Room **2.7.2**, Koin **4.1.0**.
- **Dependency Catalog:** Declare all dependency versions and artifacts in `gradle/libs.versions.toml` — never hardcode version numbers in module `build.gradle.kts` files.
- **Architecture Pattern (MVI):** Pure Kotlin Coroutines **Model–View–Intent** using `MviViewModel<S, I, E>` from `:core`:
  - `<Feature>Contract.kt` defines immutable `<Feature>State : MviState`, sealed `<Feature>Intent : MviIntent`, and sealed `<Feature>Effect : MviEffect`.
  - `<Feature>ViewModel.kt` extends `MviViewModel`, stays a **thin orchestrator** that routes `onIntent(...)` to use cases and ViewModel delegates, reduces state via `updateState { copy(...) }`, and emits one-shot side effects via `emitEffect(...)` (injecting `ioDispatcher: CoroutineDispatcher = Dispatchers.IO` for deterministic testing).
  - Screens split into a stateful route wrapper (`<Name>Screen`, collecting `state` with `collectAsStateWithLifecycle()` and handling `effects` in `LaunchedEffect`) and a stateless, previewable `<Name>Content(state, onIntent)` composable.
- **Minimal UI Logic & ViewModel Delegates (Non-Negotiable):**
  - **Keep Composables Dumb & Declarative:** Put the least possible logic in Compose UI. Only strictly Compose-dependent concerns belong in UI: animations, hide/show visual transitions, and resolving Compose theme/resources (`MaterialTheme.colorScheme`, `MaterialTheme.typography`, `painterResource`, `UiText.asString()`).
  - **Prepare Everything in the ViewModel / Mapper Layer:** All UI states, view/item types (e.g., sealed hierarchies such as `Toggle` vs `Menu`), correlated child items/options, selection/checked/expanded flags, divider placement, analytics tags, text composition, and how events react must be pre-computed in pure Kotlin outside Compose so they are 100% unit-testable. Never hardcode option lists or switch on domain identities inside Composables when a prepared UI model can drive the view directly.
  - **Wrap User-Facing Text in `UiText` (`ADR-007`):** Never format, pluralize, or concatenate user-visible strings inside Composables, and never inject `Context` into ViewModels for string resolution. Prepare raw text, `@StringRes` (with format args), `@PluralsRes` (with quantity/args), and concatenated segments using `UiText` (`virtus.synergy.design_system.text.UiText` in `:design_system/text/`) in the ViewModel/Mapper layer, and resolve it at the UI boundary via `UiText.asString()` (Compose) or `UiText.asString(context)`.
  - **Extract ViewModel Delegates for Rich Sub-Components:** When a screen has a cohesive interactive sub-area (such as the editor formatting toolbar), encapsulate its state preparation, menu/tool state, and intent handling inside a dedicated **ViewModel Delegate** (e.g., `EditorToolbarDelegate`, bound via Koin `factory`) so the primary ViewModel stays small and focused.
- **Vertical Slice Architecture & Clean Responsibilities (SRP):**
  - Inside feature modules (`:journal`, `:timeline`, `:settings`), organize code by **vertical capability / slice** (e.g., `editor/`, `editor/persistence/`, `editor/editing/`, `editor/formatting/`, `editor/toolbar/`, `selector/`) rather than module-wide horizontal technical buckets (`domain/`, `ui/`, `extensions/`).
  - Keep every slice self-contained with its UI, state/contract, single-responsibility use cases, pure-Kotlin mappers, ViewModel delegates, slice-private helpers, slice Koin module (e.g., `editorModule`, `selectorModule` composed via `includes(...)`), and mirrored unit tests co-located by capability:
    - **Use Cases:** Single-responsibility classes (e.g., `LoadJournalEntryUseCase`, `EditParagraphTextUseCase`) encapsulating one business rule, repository operation, or complex state transition each.
    - **Mappers:** Pure-Kotlin, stateless translators converting between `:repository` domain models and UI-ready presentation models (or vice versa) without side effects.
    - **ViewModel Delegates:** Cohesive sub-area controllers injected into a primary ViewModel to own a specific UI component's prepared state and intent routing (e.g., `EditorToolbarDelegate`).
    - **ViewModels & Composables:** ViewModels coordinate intents, delegates, coroutines, state, and effects; Composables render prepared UI-ready state and dispatch intents only.
  - Keep `:repository` as the single shared persistence owner (`MindTempusDataBase`, schemas, migrations, `JournalNoteCodec`, `EmotionCatalog`) — never duplicate Room/persistence across slices.
- **Dependency Injection & Memory Management (Koin):**
  - Delegate instance creation of all collaborators (repositories, use cases, mappers, helpers) to Koin via required `private val` constructor parameters—never instantiate collaborators via default constructor values (e.g., avoid `= MyUseCase()` or `= MyMapper()`; `ioDispatcher: CoroutineDispatcher = Dispatchers.IO` is the only exception for testability).
  - Use **`factory { ... }` / `factoryOf(...)`** by default for use cases, mappers, and helpers so instances are created on demand and garbage-collected when no longer needed to manage app memory.
  - **Avoid `single { ... }`** unless explicitly instructed by the user or strictly necessary for shared stateful infrastructure (e.g., Room `MindTempusDataBase`, DAOs, `SharedPreferences`, or long-lived SDK/system clients).
- **Material 3 Only:** All new and refactored UI must use `androidx.compose.material3.*` and `:design_system` tokens/components. Do not add new `androidx.compose.material.*` (Material 2) imports (except `androidx.compose.material.icons.*`).
- **Date & Time Handling:** Use `java.time.ZonedDateTime` and explicit `java.time.ZoneId` for all entry timestamps, timeline grouping, reminders, and world clock calculations. Never use `java.util.Date` or implicit millisecond arithmetic for calendar grouping.
- **Code Style & Naming:** Follow `detekt.yaml` (`FunctionNaming` pattern `^[a-zA-Z][a-zA-Z0-9]*` — no underscores in function names, including tests).
- **Resources & Localization:** Place user-visible strings in `design_system/src/main/res/values/strings.xml` (and keep `values-es/strings.xml` in sync where applicable). Never hardcode user-facing copy inside Composables.

---

## 6. Feature Implementation Guidelines

- **Design System First:** Build reusable stateless atoms, molecules, and organisms in `:design_system` using the `MT*` naming prefix and theme tokens before composing feature screens. See [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md).
- **Accessibility by Default:** Enforce `>= 48.dp` interactive touch targets, meaningful `contentDescription` / semantics for icons and custom controls, WCAG AA contrast in Light & Dark themes, and legibility at `1.3x` font scale.
- **Offline & Local-First:** Every feature (logging, timeline, summaries, world time widget) must work 100% offline without network calls.
- **Definition of Done:** Every completed backlog item must satisfy all 6 gates in [`docs/DEFINITION_OF_DONE.md`](docs/DEFINITION_OF_DONE.md) before moving its card to `Done` on the [MindTempus Trello board](https://trello.com/b/PrUGpl2h/mindtempus) via [`mindtempus-trello-backlog`](.agents/skills/mindtempus-trello-backlog/SKILL.md).

---

## 7. Building & Testing

Run targeted Gradle tasks from the repository root:

```bash
# Compile all library & feature modules and run unit tests (works without google-services.json)
./gradlew :core:assembleDebug :analytics:assembleDebug :design_system:assembleDebug :repository:assembleDebug :journal:assembleDebug :timeline:assembleDebug :settings:assembleDebug :core:testDebugUnitTest :repository:testDebugUnitTest :journal:testDebugUnitTest :timeline:testDebugUnitTest :settings:testDebugUnitTest

# Build the full debug APK (requires local app/google-services.json)
./gradlew :app:assembleDebug
```

> **Note:** `app/build.gradle.kts` guards `key.properties` so debug builds do not require release signing credentials. Building `:app:assembleDebug` still requires a local `app/google-services.json` due to the `google-services` Gradle plugin.

---

## 8. Documentation & Custom Skills

### Persistent Documentation (`docs/`)
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Multi-module structure, dependency graph, MVI guide, and ADRs (`ADR-001`–`ADR-007`).
- [`docs/JOURNAL_NOTE_SCHEMA.md`](docs/JOURNAL_NOTE_SCHEMA.md) — Canonical versioned JSON schema (`schemaVersion = 1`) for multimodal journal notes (`heading`, `paragraph`, `audio`, `image`), inline HTML allowlist, media privacy rules, and legacy decoding.
- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) — Layered `:design_system` architecture (Tokens → Atoms → Molecules → Organisms → Previews).
- [`docs/DEFINITION_OF_DONE.md`](docs/DEFINITION_OF_DONE.md) — 6-gate release & PR quality checklist.
- **Product & Engineering Backlog:** Managed on Trello ([MindTempus board](https://trello.com/b/PrUGpl2h/mindtempus)) across `Backlog` (with `Needs Refinement` label), `Ready`, `In Progress`, and `Done` — use [`mindtempus-trello-backlog`](.agents/skills/mindtempus-trello-backlog/SKILL.md) to read or update tasks without bloating context.

### Custom Agent Skills (`.agents/skills/`)
- [`mindtempus-trello-backlog`](.agents/skills/mindtempus-trello-backlog/SKILL.md) — Reading, refining, creating, and updating MindTempus backlog cards (`MT-XXX`) on Trello.
- [`mindtempus-compose-component`](.agents/skills/mindtempus-compose-component/SKILL.md) — Authoring stateless Material 3 `MT*` components in `:design_system`.
- [`mindtempus-feature-screen`](.agents/skills/mindtempus-feature-screen/SKILL.md) — Building MVI + `:repository` + Koin + Navigation Compose feature screens.
- [`mindtempus-room-migration`](.agents/skills/mindtempus-room-migration/SKILL.md) — Non-destructive Room schema evolution and migration testing in `:repository`.
- [`mindtempus-privacy-audit`](.agents/skills/mindtempus-privacy-audit/SKILL.md) — Static audit verifying local-first privacy invariants.
- [`mindtempus-glance-widget`](.agents/skills/mindtempus-glance-widget/SKILL.md) — Building and wiring the offline Jetpack Glance World Time + Emotional Status widget.
- [`mindtempus-verify-dod`](.agents/skills/mindtempus-verify-dod/SKILL.md) — Automated Definition of Done verification runbook.
