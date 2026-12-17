# MindTempus — Prioritized Product & Engineering Backlog

Every item below must meet [`docs/DEFINITION_OF_DONE.md`](DEFINITION_OF_DONE.md) before being checked off.

---

## Epic 0 — Foundations, Privacy Hotfix, Room Data Safety & Build Health

- [x] **MT-001 — Custom Agent Skills Setup:** Create `AGENTS.md` and 6 project-specific Android skills under `.agents/skills/` (`mindtempus-compose-component`, `mindtempus-feature-screen`, `mindtempus-room-migration`, `mindtempus-privacy-audit`, `mindtempus-glance-widget`, `mindtempus-verify-dod`).
- [x] **MT-002 — Persistent Engineering Docs:** Create `docs/DESIGN_SYSTEM.md`, `docs/DEFINITION_OF_DONE.md`, and `docs/BACKLOG.md` aligned with the product vision, scientific foundation, and layered `:design_system` architecture.
- [x] **MT-003 — Privacy Hotfix:** Remove `emotionalLevel` and `emoji` analytics properties from `EmotionsSelectorScreen.kt`, remove raw note keystroke `Log.d` in `PageRowInput.kt`, and exclude Room databases in `app/src/main/res/xml/backup_rules.xml` and `app/src/main/res/xml/data_extraction_rules.xml`.
- [x] **MT-004 — Room Data Safety:** Remove `.fallbackToDestructiveMigration(true)` from `JournalModule.kt`, set `exportSchema = true` on `MindTempusDataBase`, configure `room.schemaLocation` in `journal/build.gradle.kts`, and export baseline schema `journal/schemas/.../2.json`.
- [x] **MT-005 — Build Health & Compile Fixes:** Guard `key.properties` in `app/build.gradle.kts`; add missing `ic_text_formatting_underline.xml` and `ic_text_formatting_strikethrough.xml` drawables in `:design_system`; implement `Regex.addOrRemoveHtmlFormatting` in `MarkdownFormatting.kt`, `HtmlVisualTransformation.kt` with bounds-safe `OffsetMapping`, and unit tests in `HtmlFormattingTest.kt`.
- [x] **MT-006 — Multi-Module Restructure & Pure-Kotlin MVI Adoption:** Extract `:repository` (Room DB, schemas, preferences, `EmotionCatalog`), `:timeline` (entries listing), and `:settings` from `:journal`; keep `:journal` focused solely on entry creation & text editing; add pure-Kotlin `MviViewModel` (`StateFlow` + `onIntent` + `Channel`) in `:core`; refactor all feature screens to MVI with unit tests; document ADRs in `docs/ARCHITECTURE.md` and add a `README.md` to every module.

---

## Epic 1 — Design System Foundation (`:design_system`)

- [ ] **MT-101 — Theme Tokens & Preview Kit:** Fix `md_theme_dark_primaryContainer` contrast, add `MindTempusEmotionColors` (`LocalEmotionColors` for levels `1..5`), add `SpacingTokens` (`xxs`–`xl`, `minTouchTarget = 48.dp`), fix `Typography` descending scale with explicit `lineHeight` and `>= 11.sp` labels, add `ElevationTokens`, and create `@MTComponentPreview` (Light, Dark, `1.3x` font scale).
- [ ] **MT-102 — Atoms Cleanup (Pure Material 3):** Migrate `MTAssistChip` off Material 2 `ChipDefaults` to pure Material 3, fix `MTSwitch` analytics wiring, add `MTDivider` (`HorizontalDivider`), `MTEmojiBadge`, and `MTTextField`, and remove Material 2 dependency from `:design_system` where unused.
- [ ] **MT-103 — Core Molecules:** Consolidate `MTTopAppBar` variants, build Material 3 `MTTimePickerDialog` replacing legacy `alertDatePicker`, and add `MTSettingsRow` (`Switch` & `Value`), `MTSectionHeader`, `MTTimeRangeSelector`, and `MTEmptyState`.
- [ ] **MT-104 — Screen Adoption (`TimelineScreen` & `SettingsScreen`):** Refactor `TimelineScreen` (`:timeline`) and `SettingsScreen` (`:settings`) to adopt `:design_system` tokens, `MTSettingsRow`, `MTTimePickerDialog`, `MTSectionHeader`, `MTJournalEntryCard`, and `MTEmptyState` with zero Material 2 imports.

---

## Epic 2 — Emotion Wheel & Custom Emotions

- [ ] **MT-201 — Valence–Arousal `MTEmotionWheel`:** Design and implement `MTEmotionWheel` in `:design_system` aligned with Kutsuzawa et al. (2022) valence × arousal axes across levels `1..5`, preserving all built-in emoji cluster assignments in `EmotionCatalog.clusterOfEmotionsMap` (`:repository`), and integrate into `EmotionsSelectorScreen` (`:journal`).
- [ ] **MT-202 — `CustomEmotionTable` & Room Migration v2 → v3 (`:repository`):** Add `CustomEmotionTable` entity (`id`, `label`, `emoji`, `emotionalLevel` `1..5`, `createdAt`) and `CustomEmotionDao` in `:repository`, increment `MindTempusDataBase` to version `3`, write explicit `MIGRATION_2_3` in `Migrations.kt`, export `repository/schemas/.../3.json`, and add migration unit tests.
- [ ] **MT-203 — Custom Emotions Management UI:** Allow users to create, edit, and delete custom emotions assigned to an emotional level (`1..5`) directly from the emotion selector / settings, storing them 100% locally.
- [ ] **MT-204 — `JournalEntryScreen` Polish:** Refine contextual note editing (`HtmlVisualTransformation` + `TextEditorTools`), clean up unused Markdown legacy code, ensure smooth IME/edge-to-edge behavior, and surface emotion badge + timestamp header cleanly.

---

## Epic 3 — Chronological Timeline & On-Device Emotional Summaries

- [ ] **MT-301 — Day / Week / Month Timeline Grouping (`:timeline`):** Refactor `TimelineViewModel` and `JournalRepository` grouping logic to group chronological entries by **Day**, **Week**, and **Month** using `ZonedDateTime` and explicit `ZoneId` (with deterministic `Clock` injection and DST/boundary unit tests), wired to `MTTimeRangeSelector`.
- [ ] **MT-302 — On-Device Emotional Summaries (`:timeline`):** Compute long-term emotional summaries 100% locally (entry counts, level `1..5` distribution, dominant cluster, average valence trend, active logging days/streaks) across Day, Week, and Month ranges with comprehensive unit tests.
- [ ] **MT-303 — Summary UI (`MTEmotionSummaryCard` & `MTMoodDistribution`):** Build stateless `MTEmotionSummaryCard` and `MTMoodDistribution` organisms in `:design_system` and integrate them into the timeline / summary view with accessible text labels and Light/Dark/1.3x previews.

---

## Epic 4 — Offline World Time & Latest Emotional Status Widget (Jetpack Glance)

- [ ] **MT-401 — Offline `ZoneId` Timezone Picker in Settings (`:settings` / `:repository`):** Add an offline searchable country/city timezone (`ZoneId.getAvailableZoneIds()`) picker in `SettingsScreen` persisted to private `SharedPreferences` (`app.conf`) via `SettingsRepository`, plus `MTWorldClockCard` preview.
- [ ] **MT-402 — Jetpack Glance World Time + Latest Emotional Status Widget:** Add `glance-appwidget` dependencies (already versioned in `gradle/libs.versions.toml`), implement the offline Glance widget displaying current time in the user-selected `ZoneId` alongside the latest `JournalEntryTable` emotional status, with responsive sizing and a deep link to `EmotionsSelectorScreen`.
- [ ] **MT-403 — Automatic Widget Refresh Hooks:** Trigger Glance widget updates automatically whenever a journal entry is created/updated/deleted, whenever the selected timezone changes, and on periodic/time-change events, ensuring zero stale state.

---

## Epic 5 — Polish, Dynamic Color & Final Quality Gate

- [ ] **MT-501 — Dynamic Color Preference Toggle (`:settings` / `:repository`):** Wire Android 12+ Material You dynamic color toggle in `SettingsScreen` (`SettingsRepository` + `app.conf`) into `MindTempusTheme`, preserving `MindTempusEmotionColors` legibility.
- [ ] **MT-502 — Compose UI Journey Tests:** Add instrumented Compose UI tests covering core user journeys (log emotion + optional note, switch Day/Week/Month timeline, create custom emotion, configure reminder & world clock timezone).
- [ ] **MT-503 — Full Accessibility & Privacy Audit Pass:** Run `mindtempus-privacy-audit` and full WCAG/TalkBack/1.3x font-scale review across all screens and the Glance widget before release.
