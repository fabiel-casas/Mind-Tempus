# `:design_system` — Material 3 UI Library & Theme Tokens

## Purpose
The `:design_system` module is MindTempus's **feature-agnostic Material 3 UI library**. Every reusable visual token, component, drawable, and localized string lives here so all feature screens look and behave consistently.

## Responsibilities
- **Theme Tokens (`theme/`):** Color schemes (Light & Dark), typography scale, shapes, spacing, elevation, and semantic emotion level colors (`1..5`).
- **Reusable Components (`components/`):** Stateless Material 3 composables prefixed with `MT*` (atoms, molecules, and organisms as defined in [`docs/DESIGN_SYSTEM.md`](../docs/DESIGN_SYSTEM.md)).
- **Shared Resources (`res/`):** Vector drawables, launcher assets, and localized strings (`values/strings.xml`, `values-es/strings.xml`).

## Boundaries
- **Pure Material 3 Only:** Use `androidx.compose.material3.*` and `androidx.compose.material.icons.*` (do not add Material 2 dependencies or imports).
- **100% Feature-Agnostic:** Never depend on `:repository`, `:journal`, `:timeline`, `:settings`, Room entities, or ViewModels.
- **Accessible by Default:** Enforce `>= 48.dp` interactive touch targets, localized `contentDescription` semantics, WCAG AA contrast, and `1.3x` font-scale legibility.

## Dependencies
- Internal: `:analytics` (for optional anonymous structural click tracking on `MT*` interactive wrappers).
