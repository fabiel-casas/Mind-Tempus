# `:settings` — User Preferences & App Configuration Feature

## Purpose
The `:settings` module owns the **Settings screen** where users configure local app behavior, check-in reminders, and personalization options.

## Responsibilities
- **Settings Screen (`SettingsScreen`, `SettingsViewModel`, `SettingsContract`):**
  - Reads and persists user preferences via `SettingsRepository` (`:repository`).
  - Manages daily check-in reminder scheduling via `NotificationCreator` (`:core`) and Android notification permission flows.
  - Manages emoji reminder/expiration time preferences.
  - Will host upcoming offline World Clock `ZoneId` timezone selection (`MT-401`) and Android 12+ dynamic color toggle (`MT-501`).
- **DI Registration:** Exposes `settingsModule` for Koin.

## Architecture (MVI)
Follows pure-Kotlin Coroutines MVI (`MviViewModel` from `:core`):
- `SettingsState` holds immutable preference values and permission state.
- `SettingsIntent` captures `LoadSettings`, `NotificationPermissionUpdated`, `NotificationSwitchToggled`, `NotificationTimeSelected`, `EmojiTimeSelected`, and `BackClicked`.
- `SettingsEffect` emits one-shot UI/system actions (`NavigateBack`, `RequestNotificationPermission`, `OpenAppNotificationSettings`).

## Dependencies
- Internal: `:core`, `:repository`, `:design_system`, `:analytics`.
- Never depends on `:journal`, `:timeline`, or `:app`.
