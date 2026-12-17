# `:timeline` — Entries Listing & Emotional Summaries Feature

## Purpose
The `:timeline` module owns the **chronological emotional history screen** — displaying saved journal entries grouped over time and presenting on-device emotional summaries.

## Responsibilities
- **Entries Listing (`TimelineScreen`, `TimelineViewModel`, `TimelineContract`):**
  - Observes local journal entries reactively from `JournalRepository.observeEntries()`.
  - Groups entries chronologically (currently by month/year; expanding to Day / Week / Month views using `ZonedDateTime` and explicit `ZoneId` in `MT-301`).
  - Emits navigation effects for creating a new entry, opening an existing entry, or opening settings.
- **Upcoming On-Device Summaries (`MT-302` / `MT-303`):** Will compute and display 100% local emotional progress summaries (level distribution, dominant cluster, streaks) with zero cloud calls.
- **DI Registration:** Exposes `timelineModule` for Koin.

## Architecture (MVI)
Follows pure-Kotlin Coroutines MVI (`MviViewModel` from `:core`):
- `TimelineState` holds immutable loading flag and grouped `JournalItemUi` entries.
- `TimelineIntent` captures `CreateEntryClicked`, `SettingsClicked`, and `EntryClicked(journalId)`.
- `TimelineEffect` emits one-shot navigation events wired in `:app`.

## Dependencies
- Internal: `:core`, `:repository`, `:design_system`, `:analytics`.
- Never depends on `:journal`, `:settings`, or `:app`.
