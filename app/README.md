# `:app` — Application Shell & Wiring

## Purpose
The `:app` module is MindTempus's **composition root** and Android application shell. It wires all independent feature and infrastructure modules together without owning feature business logic or database tables.

## Responsibilities
- **Application Bootstrap:** `MindTempusApplication` initializes Firebase (anonymous structural analytics only) and starts Koin with `mainModule`, `repositoryModule`, `journalModule`, `timelineModule`, and `settingsModule`.
- **Navigation Wiring:** `MainNavigationHost` and `NavDestination` connect routes and deep links across `:timeline`, `:journal`, and `:settings`. Navigation lives here intentionally to keep feature modules decoupled (see `ADR-003` in [`docs/ARCHITECTURE.md`](../docs/ARCHITECTURE.md)).
- **Check-in Reminder Notifications:** `NotificationScheduler` (implementing `NotificationCreator` from `:core`) and `NotificationBroadcastReceiver`.
- **Data Safety Rules:** `backup_rules.xml` and `data_extraction_rules.xml` explicitly exclude Room databases (`<exclude domain="database" path="." />`) from cloud backups.
- **Future Home Screen Widget Host:** Will host the offline Jetpack Glance World Time + Latest Emotional Status widget (`MT-402`).

## Dependencies
Depends on all internal modules: `:core`, `:analytics`, `:design_system`, `:repository`, `:journal`, `:timeline`, `:settings`.
