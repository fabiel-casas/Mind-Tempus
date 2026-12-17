# `:analytics` — Anonymous Structural Telemetry

## Purpose
The `:analytics` module wraps Firebase Analytics with a privacy-first API that captures only **anonymous structural UI interactions** (flow, screen, element tags) under a fixed `"guest"` user ID.

## Responsibilities
- **Client Wrapper (`client/`):** `AnalyticsClient` and `AnalyticsClientImpl` (always bound to `"guest"` user ID).
- **Event Pipeline:** `AnalyticsHandler`, `AnalyticsEvent`, `AnalyticsAction`, `ElementType`.
- **Compose Modifiers (`ui/AnalyticsCompose.kt`):** `flowTag`, `screenTag`, `elementTag`, `trackOnDisplay`, and `trackableClick`.

## Privacy Rules (Non-Negotiable)
- **Zero PII or Journal Data:** Never attach journal note text, titles, emoji characters, `emotionalLevel`, custom emotion labels, or entry timestamps to analytics events or properties.
- **Anonymous Only:** `"guest"` is the only user ID ever set.

## Dependencies
- Internal: **None**.
