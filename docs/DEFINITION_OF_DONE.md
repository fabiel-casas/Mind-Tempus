# MindTempus — Definition of Done (DoD)

A backlog item (`MT-XXX`) is only **Done** when it satisfies all applicable gates below. Use the [`mindtempus-verify-dod`](../.agents/skills/mindtempus-verify-dod/SKILL.md) skill to run automated checks before closing a ticket.

---

## Gate 1 — Functional & UX Completeness
- [ ] All acceptance criteria for the backlog ticket are implemented end-to-end.
- [ ] UI handles loading, empty, populated, and error states gracefully (no blank screens or uncaught crashes).
- [ ] Works 100% offline with local persistence surviving process death and configuration changes (rotation, dark mode switch).
- [ ] Edge-to-edge layout respects system bars, display cutouts, and IME insets without clipped controls.
- [ ] User-facing copy is stored in `design_system/src/main/res/values/strings.xml` (no hardcoded strings in Composables).

## Gate 2 — Design System & Code Quality
- [ ] Reusable UI lives in `:design_system` with the `MT*` prefix, is stateless, and has zero dependencies on `:repository`, feature modules, or Room entities.
- [ ] Screens follow the pure-Kotlin MVI pattern (`MviViewModel`, `MviState`, `MviIntent`, `MviEffect`) with `:repository` + Koin and a stateless, previewable `<Name>Content(state, onIntent)` composable.
- [ ] Uses `:design_system` theme tokens (colors, spacing, typography, shapes, elevation) — no arbitrary hardcoded colors or magic padding.
- [ ] Zero new Material 2 (`androidx.compose.material.*`) imports (only `androidx.compose.material3.*` and `androidx.compose.material.icons.*`).
- [ ] Conforms to `detekt.yaml` (`FunctionNaming` pattern `^[a-zA-Z][a-zA-Z0-9]*`, no underscores in function names).
- [ ] All new dependencies are declared in `gradle/libs.versions.toml`.

## Gate 3 — Local-First Privacy & Data Safety
- [ ] **Zero PII or journal data in analytics:** No note text, titles, emoji characters, `emotionalLevel`, or custom emotion labels passed to `analyticsProperties(...)`, Firebase Analytics, or Crashlytics.
- [ ] **Zero sensitive logs:** No `Log.*` or `println` calls printing journal entries, user text, emojis, or custom emotions.
- [ ] **Local-only storage:** No external network sync for journal data; `backup_rules.xml` and `data_extraction_rules.xml` exclude `<exclude domain="database" path="." />`.
- [ ] **Non-destructive Room migrations:** `exportSchema = true`, updated `repository/schemas/.../<version>.json` committed, explicit `Migration(N, N+1)` implemented and tested, and zero `.fallbackToDestructiveMigration(...)` calls.
- [ ] **No committed secrets:** `key.properties`, keystores, `google-services.json`, and service account JSONs remain untracked/ignored.

## Gate 4 — Scientific & Timezone Accuracy
- [ ] Built-in emoji cluster assignments in `EmotionCatalog.clusterOfEmotionsMap` (`:repository`) remain faithful to Kutsuzawa et al. (2022) (*Scientific Reports*, 12, 398, `10.1038/s41598-021-04357-7`) and the 5-level valence–arousal mapping (`1..5`).
- [ ] Custom emotions are stored separately from built-in clusters and carry an explicit `emotionalLevel` (`1..5`).
- [ ] All date/time logic (timeline Day/Week/Month grouping, summaries, reminders, world clock widget) uses `java.time.ZonedDateTime` and explicit `java.time.ZoneId`, handling DST transitions, midnight boundaries, and timezone changes accurately.

## Gate 5 — Accessibility
- [ ] Interactive controls meet the `>= 48.dp` minimum touch target size.
- [ ] All meaningful icons, emoji badges, and custom controls declare localized `contentDescription` / semantics (decorative icons explicitly pass `contentDescription = null`).
- [ ] Light and Dark themes meet WCAG AA contrast (`>= 4.5:1` normal text, `>= 3:1` large text / UI graphics).
- [ ] Information is never conveyed by color alone (emotion levels and charts pair color with emoji, text labels, or percentages).
- [ ] UI remains readable and untruncated at `1.3x` font scale (verified via `@MTComponentPreview`).

## Gate 6 — Testing & Build Verification
- [ ] Unit tests cover new repository, MVI ViewModel, formatting, grouping, summary, and migration logic (with deterministic `Clock` / `ZoneId` / `CoroutineDispatcher` where applicable).
- [ ] Compose UI tests cover critical interactions for new components/screens where applicable.
- [ ] Verification commands pass cleanly:
  - `./gradlew :core:assembleDebug :analytics:assembleDebug :design_system:assembleDebug :repository:assembleDebug :journal:assembleDebug :timeline:assembleDebug :settings:assembleDebug :core:testDebugUnitTest :repository:testDebugUnitTest :journal:testDebugUnitTest :timeline:testDebugUnitTest :settings:testDebugUnitTest`
  - `./gradlew :app:assembleDebug` (when `app/google-services.json` is present locally)
- [ ] The completed `MT-XXX` card is updated and moved to `Done` on the [MindTempus Trello board](https://trello.com/b/PrUGpl2h/mindtempus) using [`mindtempus-trello-backlog`](../.agents/skills/mindtempus-trello-backlog/SKILL.md).
