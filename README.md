# MindTempus

**MindTempus** is a private, local-first Android emotional journaling app built with Jetpack Compose, Material 3, Room, Koin, and **MVI (Model–View–Intent)**.

All journal entries and preferences stay strictly on the user's device — zero backend servers, zero cloud database backups, and zero personal data in analytics or logs.

---

## Module Overview

| Module | Purpose | README |
| :--- | :--- | :--- |
| `:app` | Application entry point, Koin DI bootstrap, Navigation Compose host, reminder notifications, and backup rules. | [app/README.md](app/README.md) |
| `:repository` | Local-first data layer: Room database (`mindTempus.db`), `SharedPreferences` (`app.conf`), domain models, built-in `EmotionCatalog`, and Repository APIs. | [repository/README.md](repository/README.md) |
| `:journal` | Entry creation & editor feature: emotion selection and rich-text journal entry input saved to `:repository`. | [journal/README.md](journal/README.md) |
| `:timeline` | Chronological history listing of emotional entries (and upcoming on-device emotional summaries). | [timeline/README.md](timeline/README.md) |
| `:settings` | User preferences & configuration (check-in reminders, emoji timing, and upcoming world clock timezone & theme settings). | [settings/README.md](settings/README.md) |
| `:design_system` | Feature-agnostic Material 3 tokens, `MT*` Compose components, vector drawables, and localized strings. | [design_system/README.md](design_system/README.md) |
| `:core` | Lightweight shared utilities and pure-Kotlin MVI base primitives (`MviViewModel`, `MviState`, `MviIntent`, `MviEffect`). | [core/README.md](core/README.md) |
| `:analytics` | Anonymous structural Firebase Analytics wrapper (`guest` user ID only, zero PII). | [analytics/README.md](analytics/README.md) |

---

## Documentation

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Multi-module structure, MVI guide, and Architecture Decision Records (ADRs).
- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) — Layered Material 3 `:design_system` architecture.
- [`docs/DEFINITION_OF_DONE.md`](docs/DEFINITION_OF_DONE.md) — 6-gate engineering & privacy quality checklist.
- [MindTempus Trello Board](https://trello.com/b/PrUGpl2h/mindtempus) — Prioritized product & engineering backlog (`Backlog`, `Ready`, `In Progress`, `Done`).
- [`AGENTS.md`](AGENTS.md) — Engineering conventions, scientific basis, and privacy rules.

---

## Building & Testing

```bash
# Build all library modules and run unit tests (works without app/google-services.json)
./gradlew :core:assembleDebug :analytics:assembleDebug :design_system:assembleDebug :repository:assembleDebug :journal:assembleDebug :timeline:assembleDebug :settings:assembleDebug :core:testDebugUnitTest :repository:testDebugUnitTest :journal:testDebugUnitTest :timeline:testDebugUnitTest :settings:testDebugUnitTest

# Build full debug APK (requires local app/google-services.json)
./gradlew :app:assembleDebug
```
