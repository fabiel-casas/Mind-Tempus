# MindTempus Design System Architecture (`:design_system`)

This document defines the layered Material 3 Compose architecture for the `:design_system` module (`virtus.synergy.design_system`). Every component in `:design_system` must be **stateless**, **feature-agnostic** (no imports from `:journal` or Room entities), and built exclusively on **Material 3** (`androidx.compose.material3.*`).

---

## Architecture Overview

```text
Layer 4: Organisms  ──► components/organisms/  (MTEmotionWheel, MTJournalEntryCard, MTEmotionSummaryCard, MTMoodDistribution, MTWorldClockCard)
Layer 3: Molecules  ──► components/molecules/  (MTTopAppBar, MTTimePickerDialog, MTSettingsRow, MTSectionHeader, MTTimeRangeSelector, MTEmptyState)
Layer 2: Atoms      ──► components/atoms/      (MTButton, MTChip, MTSwitch, MTDivider, MTEmojiBadge, MTTextField)
Layer 1: Tokens     ──► theme/tokens/          (ColorTokens, SpacingTokens, Typography, Shapes, Elevation)
Preview Kit         ──► preview/MTPreviews.kt  (@MTComponentPreview: Light + Dark + 1.3x fontScale)
```

---

## Layer 1 — Theme & Tokens (`theme/tokens/` & `theme/`)

All visual values must come from theme tokens rather than hardcoded `Color(...)`, `dp`, or `sp` literals inside components or screens.

### 1.1 `ColorTokens` (`theme/tokens/ColorTokens.kt` / `theme/Color.kt`)
- **Dark Primary Container Fix:** `md_theme_dark_primaryContainer` is currently set to `Color(0xFFFFDCC0)` (a light peach container copied from light mode), which breaks dark-mode surface hierarchy and visual calm. Update `md_theme_dark_primaryContainer` to a deep dark-mode amber-brown container (e.g., `Color(0xFF6F2B00)`) paired with a high-contrast `md_theme_dark_onPrimaryContainer` (e.g., `Color(0xFFFFDCC0)`), verified for WCAG AA contrast (`>= 4.5:1` for text).
- **Semantic Emotion Colors (`MindTempusEmotionColors`):** Provide a `CompositionLocal` (`LocalEmotionColors`, exposed via `MindTempusTheme.emotionColors`) mapping the 5 scientific emotion levels (`1..5`, aligned with Kutsuzawa et al., 2022 valence–arousal clusters) to Light and Dark container + on-container color pairs:
  - `level1` / `onLevel1` — Strong negative (high arousal, very low valence)
  - `level2` / `onLevel2` — Moderately negative (moderate arousal, low valence)
  - `level3` / `onLevel3` — Neutral (low arousal, neutral valence)
  - `level4` / `onLevel4` — Moderately positive (moderate arousal, high valence)
  - `level5` / `onLevel5` — Strong positive (high arousal, very high valence)
- **Dynamic Color:** Support an optional user-controlled `dynamicColor: Boolean` parameter in `MindTempusTheme` (Android 12+ / API 31+), falling back cleanly to MindTempus brand palettes while keeping `MindTempusEmotionColors` consistent.

### 1.2 `SpacingTokens` (`theme/tokens/SpacingTokens.kt`)
Standard 4dp-grid spacing tokens (exposed via `LocalSpacing` / `MindTempusTheme.spacing`):

| Token | Value | Intended Use |
| :--- | :---: | :--- |
| `xxs` | `2.dp` | Hairline/micro spacing, badge inner padding |
| `xs` | `4.dp` | Tight spacing between related labels/chips |
| `sm` | `8.dp` | Standard inner gaps, icon-to-label spacing |
| `md` | `16.dp` | Default screen horizontal padding, card content padding |
| `lg` | `24.dp` | Section separation, sheet/dialog spacing |
| `xl` | `32.dp` | Hero spacing, empty-state breathing room |
| `minTouchTarget` | `48.dp` | Minimum interactive target size for accessibility |

### 1.3 `Typography` (`theme/Type.kt`)
Address current typography issues (`titleLarge = 28.sp` larger than `headlineSmall = 22.sp`, missing `lineHeight`, and unreadable `labelMedium = 10.sp` / `labelSmall = 8.sp`):
- Define explicit `lineHeight` and `letterSpacing` on every `TextStyle`.
- Enforce a **strict descending visual hierarchy** (`displayLarge > displayMedium > displaySmall > headlineLarge > headlineMedium > headlineSmall > titleLarge > titleMedium > titleSmall > bodyLarge > bodyMedium > bodySmall > labelLarge > labelMedium > labelSmall`).
- Enforce a minimum readable label size of **`11.sp`–`12.sp`** (`labelSmall >= 11.sp`, `labelMedium >= 12.sp`).

### 1.4 `Shapes` (`theme/Shape.kt`) & `Elevation` (`theme/tokens/ElevationTokens.kt`)
- Standardize rounded corners (`extraSmall`, `small`, `medium`, `large`, `extraLarge`) in `Shapes`.
- Replace ad-hoc `getCardElevation(...)` helpers with named elevation tokens (`none = 0.dp`, `level1 = 1.dp`, `level2 = 3.dp`, `level3 = 6.dp`) favoring Material 3 tonal elevation over heavy drop shadows.

---

## Layer 2 — Atoms (`components/atoms/`)

Low-level interactive and visual primitives with the `MT*` prefix:

- **`MTButton`** (`MTButton`, `MTOutlinedButton`, `MTTextButton`, `MTIconButton`, `MTFloatingActionButton`, `MTExtendedFloatingActionButton`) — Pure Material 3 wrappers preserving anonymous analytics click tracking (`currentAnalyticsEvent` + `AnalyticsHandler::trackEvent`) and enforcing `>= 48.dp` touch targets.
- **`MTChip`** (`MTAssistChip`, `MTFilterChip`) — Pure Material 3 chips. **Remove all Material 2 (`androidx.compose.material.ChipDefaults` / `ExperimentalMaterialApi`) imports** and use `AssistChipDefaults.assistChipBorder(enabled = enabled)` / `FilterChipDefaults`.
- **`MTSwitch`** — Pure Material 3 `Switch` with `currentAnalyticsEvent` properly wired to the modifier (fixing the current unused `event` state in `Switch.kt`).
- **`MTDivider`** — Wrapper over Material 3 `HorizontalDivider` (replacing deprecated `Divider`) using `MaterialTheme.colorScheme.outlineVariant`.
- **`MTEmojiBadge`** — Circular/rounded container rendering an emoji (or custom emotion glyph) tinted with the corresponding `MindTempusEmotionColors` level token and accessible `contentDescription`.
- **`MTTextField`** — Material 3 outlined/filled text field supporting clear labels, helper/error states, and calm surfaces for custom emotions and search inputs.

---

## Layer 3 — Molecules (`components/molecules/`)

Combinations of atoms solving recurring UI patterns:

- **`MTTopAppBar`** — Consolidated top app bars (`MTHeaderTopAppBar`, `MTNavigationTopAppBar`, `MTCloseTopAppBar`) with consistent Material 3 `TopAppBarDefaults` colors, accessible navigation/action icon descriptions, and edge-to-edge status-bar handling.
- **`MTTimePickerDialog`** — Pure Material 3 Compose `TimePicker` wrapped in a themed dialog, replacing the legacy Android View `alertDatePicker` (`android.app.TimePickerDialog`) in `Alerts.kt`.
- **`MTSettingsRow`** — Standardized settings rows with leading icon, title, optional subtitle, and trailing control:
  - `MTSettingsSwitchRow` (leading icon + label + `MTSwitch`)
  - `MTSettingsValueRow` (leading icon + label + `MTAssistChip` / value pill)
- **`MTSectionHeader`** — Sticky/inline timeline and settings section header using `surfaceVariant` / `secondaryContainer` tokens and proper `on*` contrast.
- **`MTTimeRangeSelector`** — Material 3 `SingleChoiceSegmentedButtonRow` (or `MTFilterChip` row) switching between **Day**, **Week**, and **Month** timeline views.
- **`MTEmptyState`** — Calm illustration/icon, headline, supportive body copy, and optional primary CTA button for empty journal timelines or filtered ranges.

---

## Layer 4 — Organisms (`components/organisms/`)

Complex, domain-aligned but still feature-agnostic UI sections (receiving plain immutable display models and callbacks, never ViewModels or Room entities):

- **`MTEmotionWheel`** — Valence–arousal emotion selector organizing the 5 scientific levels (`1..5`) and their emoji clusters (plus a dedicated section/trigger for user-defined custom emotions) with smooth selection feedback and full TalkBack/keyboard accessibility.
- **`MTJournalEntryCard`** — Chronological timeline card combining `MTEmojiBadge`, timestamp/day-of-week metadata, optional emotion label, and single-line or expandable note preview with `>= 48.dp` click target.
- **`MTEmotionSummaryCard`** — On-device summary card surfacing period metrics (total check-ins, dominant emotional level, streak/active days, valence trend) for Day, Week, or Month ranges.
- **`MTMoodDistribution`** — Accessible horizontal bar / segmented visual breakdown of check-ins across levels `1..5` using `MindTempusEmotionColors` plus text percentages (never relying on color alone).
- **`MTWorldClockCard`** — In-app preview/settings card showing the selected `ZoneId` city/country name, live formatted local time, UTC offset, and latest emotional status badge (mirroring the Glance widget layout).

---

## Preview Kit (`preview/MTPreviews.kt`)

Provide a reusable Compose multipreview annotation `@MTComponentPreview` that renders every `:design_system` component in three configurations:

1. **Light mode** (`uiMode = Configuration.UI_MODE_NIGHT_NO`, `fontScale = 1.0f`)
2. **Dark mode** (`uiMode = Configuration.UI_MODE_NIGHT_YES`, `fontScale = 1.0f`)
3. **Large font accessibility** (`uiMode = Configuration.UI_MODE_NIGHT_NO`, `fontScale = 1.3f`)

Every new atom, molecule, and organism must include a private `@MTComponentPreview` wrapped in `MindTempusTheme` and a `Surface`.
