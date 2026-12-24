# `:design_system` — Material 3 UI Library & Theme Tokens

## Purpose
The `:design_system` module is MindTempus's **feature-agnostic Material 3 UI library**. Every reusable visual token, component, drawable, and localized string lives here so all feature screens look and behave consistently.

## Responsibilities
- **Theme Tokens (`theme/` & `theme/tokens/`):** WCAG AA Light & Dark color schemes, Compact Journaling typography scale, shapes, `SpacingTokens`, `ElevationTokens`, and Calm Wellness `MindTempusEmotionColors` (`1..5`), exposed via `MindTempusTheme.spacing`, `MindTempusTheme.elevation`, and `MindTempusTheme.emotionColors`.
- **Preview Kit (`preview/`):** `@MTComponentPreview` multipreview annotation (Light, Dark, `1.3x` font scale).
- **Reusable Components (`components/`):**
  - `components/atoms/`: Opinionated Calm Wellness Material 3 primitives (`MTButton`, `MTIconButton`, `MTIconToggleButton`, `MTFloatingActionButton`, `MTExtendedFloatingActionButton`, `MTRadioButton`, `MTSwitch`, `MTCheckbox`, `MTAssistChip`, `MTFilterChip`, `MTSurface`, `MTCard`, `MTDivider`, `MTTextField`, `MTEmojiBadge`, `MTCircularProgressIndicator`, `MTLinearProgressIndicator`, `MTBadge`).
  - `components/molecules/` & `components/organisms/`: Higher-level stateless composables defined in [`docs/DESIGN_SYSTEM.md`](../docs/DESIGN_SYSTEM.md).
- **Text Wrapper Slice (`text/`, `ADR-007`):** Self-contained `virtus.synergy.design_system.text` slice owning `UiText` (`Dynamic`, `Resource`, `Plural`, `Combined`, plus `asString(context)` / `asString(resources)`) and `@Composable fun UiText.asString()` (`UiTextCompose.kt`) so ViewModels prepare localized/formatted/pluralized text without `Context` and Composables resolve it cleanly.
- **Shared Resources (`res/`):** Vector drawables, launcher assets, and localized strings (`values/strings.xml`, `values-es/strings.xml`).

## Boundaries
- **Pure Material 3 Only:** Use `androidx.compose.material3.*` and `androidx.compose.material.icons.*` (do not add Material 2 dependencies or imports).
- **100% Feature-Agnostic:** Never depend on `:repository`, `:journal`, `:timeline`, `:settings`, Room entities, or ViewModels.
- **Accessible by Default:** Enforce `>= 48.dp` interactive touch targets, localized `contentDescription` semantics, WCAG AA contrast, and `1.3x` font-scale legibility.

## Dependencies
- Internal: `:analytics` (for optional anonymous structural click tracking on `MT*` interactive wrappers).
