# MindTempus Design System Architecture (`:design_system`)

This document defines the layered Material 3 Compose architecture for the `:design_system` module (`virtus.synergy.design_system`). Every component in `:design_system` must be **stateless**, **feature-agnostic** (no imports from `:journal` or Room entities), and built exclusively on **Material 3** (`androidx.compose.material3.*`).

---

## Architecture Overview

```text
Layer 4: Organisms  ──► components/organisms/  (MTEmotionWheel, MTJournalEntryCard, MTEmotionSummaryCard, MTMoodDistribution, MTWorldClockCard)
Layer 3: Molecules  ──► components/molecules/  (MTTopAppBar, MTTimePickerDialog, MTSettingsRow, MTSectionHeader, MTTimeRangeSelector, MTEmptyState)
Layer 2: Atoms      ──► components/atoms/      (Buttons & FABs, Selection Controls, Surfaces & Cards, Inputs & Badges, Feedback & Indicators)
Layer 1: Tokens     ──► theme/tokens/          (ColorTokens, EmotionColors, SpacingTokens, Typography, Shapes, Elevation)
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

## Layer 2 — Foundational Atoms & Surfaces (`components/atoms/`)

Opinionated, feature-agnostic Material 3 primitives with the `MT*` prefix designed around MindTempus's **Calm Wellness** visual language (soft pill/rounded geometry, tonal Material 3 surfaces with minimal drop shadows, generous `MindTempusTheme.spacing`, locked `>= 48.dp` interactive touch targets, and built-in anonymous structural analytics click tracking):

### 2.1 Buttons & FABs (`MTButtons.kt`)
- **`MTButton`** — Opinionated MindTempus button with explicit `MTButtonStyle` (`Primary` filled, `Secondary` filled tonal, `Outlined`, `Text`), locked pill/rounded shape, `>= 48.dp` min height, `labelLarge` typography, optional leading icon, loading/disabled states, and automatic `currentAnalyticsEvent` tracking.
- **`MTIconButton` & `MTIconToggleButton`** — `48.dp` minimum touch targets with localized `contentDescription`, clear selected/unselected tonal states, and analytics tracking.
- **`MTFloatingActionButton` & `MTExtendedFloatingActionButton`** — Softly rounded Material 3 primary-container FABs using tonal elevation tokens and analytics tracking.

### 2.2 Selection Controls (`MTSelectionControls.kt`, `MTChips.kt`)
- **`MTRadioButton`** — MindTempus-styled Material 3 radio button with `>= 48.dp` interactive target, `primary` selected / `onSurfaceVariant` unselected tokens, and analytics tracking.
- **`MTSwitch`** — Pure Material 3 `Switch` with `currentAnalyticsEvent` properly wired to the modifier (fixing the previously unused `event` state in `Switch.kt`).
- **`MTCheckbox`** — Pure Material 3 `Checkbox` using MindTempus shape/color tokens and `>= 48.dp` touch target.
- **`MTAssistChip` & `MTFilterChip`** — Pure Material 3 chips (**zero** Material 2 `ChipDefaults` / `ExperimentalMaterialApi` imports), using `AssistChipDefaults.assistChipBorder(enabled = enabled)` / `FilterChipDefaults`, calm pill corners, and analytics tracking.

### 2.3 Surfaces & Containers (`MTSurfaces.kt`, `MTDivider.kt`)
- **`MTSurface`** — Encapsulated Material 3 `Surface` with named tonal tiers (`MTSurfaceTone`: `Canvas`, `Low`, `Default`, `High`, `PrimaryContainer`) so every screen shares the same soft tonal hierarchy instead of ad-hoc background colors or heavy shadows.
- **`MTCard`** — Opinionated MindTempus card with explicit `MTCardStyle` (`Tonal` default, `Outlined`, `Elevated`), large rounded corners (`MaterialTheme.shapes.large`), standard inner padding (`MindTempusTheme.spacing.md`), and clickable overload with `>= 48.dp` target and analytics tracking.
- **`MTDivider`** — Wrapper over Material 3 `HorizontalDivider` using `MaterialTheme.colorScheme.outlineVariant` and subtle `1.dp` hairline thickness.

### 2.4 Inputs & Badges (`MTTextField.kt`, `MTEmojiBadge.kt`)
- **`MTTextField`** — Calm Material 3 outlined/filled text field with MindTempus rounded corners, label, placeholder, helper text, error state (with icon + supporting copy, never color alone), and optional leading/trailing icons.
- **`MTEmojiBadge`** — Circular/soft-rounded container rendering an emoji or custom emotion glyph tinted with `MindTempusTheme.emotionColors.forLevel(level)` (`1..5`) and required accessible `contentDescription`.

### 2.5 Feedback & Indicators (`MTIndicators.kt`)
- **`MTProgressIndicator`** — Calm Material 3 circular and linear progress indicators (`MTCircularProgressIndicator`, `MTLinearProgressIndicator`) with rounded stroke caps and theme color tokens.
- **`MTBadge`** — Compact pill tag / status badge (`MTBadgeTone`: `Neutral`, `Primary`, `Secondary`, `Emotion(level)`) pairing tonal container + on-container text contrast (`>= 4.5:1`) for counts, labels, and metadata chips.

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
