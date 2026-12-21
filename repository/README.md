# `:repository` — Local-First Data & Persistence Layer

## Purpose
The `:repository` module is the **single source of truth** for all on-device data access in MindTempus. Feature modules never touch Room DAOs or `SharedPreferences` directly — they interact solely through repository interfaces and domain models exposed here.

## Responsibilities
- **Room Database (`MindTempusDataBase` / `mindTempus.db`):**
  - Owns `@Entity` tables (`JournalEntryTable`, and future `CustomEmotionTable`), DAOs (`JournalDao`), `ZonedDateTimeTypeConverter`, and explicit non-destructive `Migration(N, N+1)` objects.
  - Keeps `exportSchema = true` and stores versioned schema JSON snapshots under `repository/schemas/`.
  - **Never** uses `.fallbackToDestructiveMigration(...)`.
- **Local Preferences (`SettingsRepository`):** Persists user preferences (reminder times, emoji time, and upcoming world clock `ZoneId` / dynamic color toggle) in private `SharedPreferences` (`app.conf`).
- **Domain Models (`model/`) & Note Codec:** Feature-agnostic data classes (`JournalEntry`, `SettingsPreferences`) decoupled from Room annotations and Compose UI types, plus canonical ownership of the versioned multimodal JSON note schema (`JournalNoteDocument`, `NoteBlock`, `JournalNoteCodec` — see [`docs/JOURNAL_NOTE_SCHEMA.md`](../docs/JOURNAL_NOTE_SCHEMA.md)).
- **Empirical Emotion Catalog (`EmotionCatalog`):** Preserves the built-in 5-level emoji clustering grounded in Kutsuzawa et al. (2022) (*Scientific Reports*, 12, 398).
- **DI Registration:** Exposes `repositoryModule` for Koin.

## Dependencies
- Internal: `:core` only.
- External: Room (`roomRuntime`, `roomKtx`, `roomCompiler`), Koin, Coroutines.

## Boundaries
- Must remain **100% offline** (no network clients or cloud sync).
- Must never depend on Compose UI, `:design_system`, or any feature module (`:journal`, `:timeline`, `:settings`).
