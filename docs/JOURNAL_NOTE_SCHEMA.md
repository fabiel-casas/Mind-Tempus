# MindTempus — Journal Note JSON & Rich-Text Standard

This document defines the canonical, versioned JSON document schema (`schemaVersion = 1`) stored in `JournalEntryTable.note` (`:repository`), along with its inline HTML rich-text allowlist, multimodal media references (audio & images), privacy guarantees, and backward-compatible decoding rules.

Every module that reads or writes journal content (`:repository`, `:journal`, `:timeline`, and future on-device summaries, search, or widgets) **must** use this single standard via `:repository`'s shared `JournalNoteCodec`.

---

## 1. Motivation & Design Principles

Previously, `NoteParagraphCodec` inside `:journal` serialized Compose UI state (`Paragraph` including `TextFieldValue`, cursor selection, and `isFocused`) directly to SQLite using Gson, while `:timeline` duplicated a partial Gson parser to extract card previews.

This standard replaces that ad-hoc format with five core principles:

1. **Pure Data, Zero UI State:** Persisted JSON represents document semantics only. Never serialize Compose types (`TextFieldValue`, `TextRange`), ephemeral focus flags (`isFocused`), or toolbar toggle states.
2. **Single Source of Truth in `:repository`:** Canonical note models (`JournalNoteDocument`, `NoteBlock`) and `JournalNoteCodec` live in `:repository` using `kotlinx.serialization` (`libs.serializationJson`), never duplicated across feature modules.
3. **Unified Multimodal Block Hierarchy:** Every entry is an ordered list of typed blocks (`heading`, `paragraph`, `audio`, `image`, and future block types) inside a versioned envelope.
4. **Canonical Inline HTML + Clean Separation of Concerns:** Block hierarchy lives in JSON (`blocks[]`); inline character styling (`<b>`, `<i>`, `<u>`, `<s>`) lives strictly inside `contentHtml` strings using a minimal, sanitized allowlist.
5. **Local-First Privacy & Zero Data Loss:** Media binaries never go into SQLite (avoiding `CursorWindow` limits and bloat); files live in backup-excluded app-private storage via relative paths; legacy notes decode losslessly without a Room migration.

---

## 2. Top-Level Document Envelope (`schemaVersion = 1`)

Every serialized journal note is a UTF-8 JSON object with an explicit `schemaVersion` and an ordered `blocks` array:

```json
{
  "schemaVersion": 1,
  "blocks": [
    {
      "id": "a1b2c3d4-0001-4000-8000-000000000001",
      "type": "heading",
      "level": 1,
      "contentHtml": "Morning walk by the river"
    }
  ]
}
```

### Envelope Rules
- **Always an object, never a bare array:** The object wrapper distinguishes canonical v1+ documents from legacy Gson `[...]` arrays and raw plain text.
- **Document order = array order:** The visual and reading order of blocks is defined solely by their index in `blocks[]`. Do not store redundant numeric `order` fields inside blocks.
- **Stable Block IDs:** Every block carries a non-empty `id` (UUID v4 string) used as a stable Compose `LazyColumn` key and to correlate edits and media cleanup.
- **Polymorphic discriminator:** The field `"type"` identifies the block schema.
- **Explicit JSON serializer settings:** `kotlinx.serialization.json.Json` must be configured with:
  - `classDiscriminator = "type"`
  - `ignoreUnknownKeys = true`
  - `encodeDefaults = true`
  - `explicitNulls = false` (keeps stored JSON compact by omitting optional `null` fields)

---

## 3. Document Hierarchy & Block Types

### 3.1 Supported & Planned Block Types

| `type` | Status | Purpose | Hierarchy / Notes |
| :--- | :---: | :--- | :--- |
| `"heading"` | **v1 (Active)** | Entry title & section headers | `level`: `1` (Title), `2` (Section), `3` (Subsection). The first `heading` (or first non-empty text block) serves as the entry's derived preview title in `:timeline`. |
| `"paragraph"` | **v1 (Active)** | Standard body text block | Holds a single paragraph with optional inline HTML formatting. |
| `"audio"` | **v1 (Spec Ready — `MT-207` / `MT-208`)** | Local voice note recording | References an app-private `.m4a` file via relative path + optional waveform peaks & on-device transcription metadata. |
| `"image"` | **v1 (Spec Ready — Planned)** | Local photo / image attachment | References an app-private `.webp`/`.jpg` file via relative path + dimensions, optional inline HTML caption, and accessibility alt text. |
| `"bullet_list"` / `"numbered_list"` / `"checklist"` | **Reserved** | Structured lists / ranked focus items | Future additive block types (no `schemaVersion` bump required). |
| `"quote"` / `"divider"` | **Reserved** | Pull quotes & visual separators | Future additive block types (no `schemaVersion` bump required). |
| *(Any unrecognized `type`)* | **Forward-Compat** | Preserved as `NoteBlock.Unknown` | Never throws or drops data if an entry was created by a newer schema revision. |

---

### 3.2 Block Schemas

#### A. `heading`
Represents the entry's main title (`level = 1`) or inline section headings (`level = 2`, `level = 3`).

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440001",
  "type": "heading",
  "level": 1,
  "contentHtml": "Grateful for a <b>calm</b> afternoon"
}
```

| Field | Type | Required | Constraints |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | UUID v4 |
| `type` | `String` | Yes | Literal `"heading"` |
| `level` | `Int` | Yes | `1..3` (default `1`; values outside `1..3` clamped on decode) |
| `contentHtml` | `String` | Yes | Sanitized inline HTML (Section 4); empty `""` allowed while editing |

---

#### B. `paragraph`
Represents a single body paragraph. Single Enter inserts a soft line break (`\n`) within the same `paragraph` block (never `<br>` or `<p>` HTML tags), while double Enter (`\n\n`) or switching to another block type splits/creates a new block. Pressing single Enter inside a `heading` immediately creates a new `paragraph` block below it.

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "type": "paragraph",
  "contentHtml": "Took a <i>20-minute break</i> away from screens and felt my tension <s>spike</s> drop."
}
```

| Field | Type | Required | Constraints |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | UUID v4 |
| `type` | `String` | Yes | Literal `"paragraph"` |
| `contentHtml` | `String` | Yes | Sanitized inline HTML (Section 4) |

---

#### C. `audio` (Voice Note — `MT-207` & `MT-208`)
Represents a locally recorded voice note interleaved anywhere in the entry.

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440003",
  "type": "audio",
  "mediaId": "9f1c2e34-7b8a-4c1d-9e0f-112233445566",
  "relativePath": "media/audio/entry-42/9f1c2e34-7b8a-4c1d-9e0f-112233445566.m4a",
  "mimeType": "audio/mp4",
  "durationMs": 42800,
  "recordedAt": "2026-12-19T14:25:00+01:00[Europe/Madrid]",
  "waveformPeaks": [0.12, 0.45, 0.78, 0.61, 0.30],
  "transcription": {
    "status": "completed",
    "text": "Talking it out made me realize I was mostly tired, not angry.",
    "languageTag": "en-US",
    "updatedAt": "2026-12-19T14:26:12+01:00[Europe/Madrid]"
  }
}
```

| Field | Type | Required | Constraints |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | UUID v4 (block identity) |
| `type` | `String` | Yes | Literal `"audio"` |
| `mediaId` | `String` | Yes | UUID v4 referencing the local file and future `MediaAttachmentTable.mediaId` |
| `relativePath` | `String` | Yes | Path relative to `context.filesDir` (`media/audio/<entryId>/<mediaId>.m4a`). **Never** an absolute path or `..` traversal segment. |
| `mimeType` | `String` | Yes | Default `"audio/mp4"` (AAC `.m4a`) |
| `durationMs` | `Long` | Yes | Non-negative duration in milliseconds (`>= 0`) |
| `recordedAt` | `String` | Yes | ISO-8601 `ZonedDateTime` with explicit `ZoneId` |
| `waveformPeaks` | `List<Float>` | No | Compact downsampled normalized peaks in `0.0..1.0` (recommended max 64 samples) for instant UI rendering without decoding audio |
| `transcription` | `Object` | No | On-device transcription payload (`MT-208`). `status` is one of `"none"`, `"in_progress"`, `"completed"`, `"failed"`, `"unavailable"`. `text` is plain text (editable by user). |

---

#### D. `image` (Planned Photo Attachment)
Represents a locally stored image interleaved anywhere in the entry.

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440004",
  "type": "image",
  "mediaId": "7a8b9c0d-1e2f-4a5b-8c9d-665544332211",
  "relativePath": "media/images/entry-42/7a8b9c0d-1e2f-4a5b-8c9d-665544332211.webp",
  "mimeType": "image/webp",
  "widthPx": 1440,
  "heightPx": 1080,
  "captionHtml": "Sunset from the <i>park bench</i>",
  "altText": "Warm orange sunset reflected across a quiet river",
  "capturedAt": "2026-12-19T17:40:00+01:00[Europe/Madrid]"
}
```

| Field | Type | Required | Constraints |
| :--- | :--- | :---: | :--- |
| `id` | `String` | Yes | UUID v4 (block identity) |
| `type` | `String` | Yes | Literal `"image"` |
| `mediaId` | `String` | Yes | UUID v4 referencing the local file and future `MediaAttachmentTable.mediaId` |
| `relativePath` | `String` | Yes | Path relative to `context.filesDir` (`media/images/<entryId>/<mediaId>.webp`). **Never** an absolute path, external `content://` URI, or `..` traversal segment. |
| `mimeType` | `String` | Yes | `"image/webp"` (preferred) or `"image/jpeg"` |
| `widthPx` | `Int` | Yes | Positive pixel width (`> 0`) for stable aspect-ratio layout |
| `heightPx` | `Int` | Yes | Positive pixel height (`> 0`) for stable aspect-ratio layout |
| `captionHtml` | `String` | No | Optional sanitized inline HTML caption (Section 4) |
| `altText` | `String` | No | Optional accessibility description announced by TalkBack |
| `capturedAt` | `String` | Yes | ISO-8601 `ZonedDateTime` with explicit `ZoneId` |

> **Image Privacy Rule:** When copying a user-selected image into `filesDir/media/images/`, strip EXIF GPS/location and camera metadata by re-encoding to app-private WebP/JPEG so sensitive location data is never retained unintentionally.

---

### 3.3 Complete Multimodal Example

```json
{
  "schemaVersion": 1,
  "blocks": [
    {
      "id": "01941234-1000-7000-8000-000000000001",
      "type": "heading",
      "level": 1,
      "contentHtml": "End-of-week reset"
    },
    {
      "id": "01941234-1000-7000-8000-000000000002",
      "type": "paragraph",
      "contentHtml": "Started the morning feeling <b>overwhelmed</b>, but writing down <u>three priorities</u> helped calm my thoughts."
    },
    {
      "id": "01941234-1000-7000-8000-000000000003",
      "type": "audio",
      "mediaId": "01941234-2000-7000-8000-000000000010",
      "relativePath": "media/audio/entry-42/01941234-2000-7000-8000-000000000010.m4a",
      "mimeType": "audio/mp4",
      "durationMs": 31500,
      "recordedAt": "2026-12-19T09:15:00+01:00[Europe/Madrid]",
      "transcription": {
        "status": "completed",
        "text": "I notice my shoulders drop as soon as I step outside.",
        "languageTag": "en-US",
        "updatedAt": "2026-12-19T09:15:40+01:00[Europe/Madrid]"
      }
    },
    {
      "id": "01941234-1000-7000-8000-000000000004",
      "type": "heading",
      "level": 2,
      "contentHtml": "Evening snapshot"
    },
    {
      "id": "01941234-1000-7000-8000-000000000005",
      "type": "image",
      "mediaId": "01941234-3000-7000-8000-000000000020",
      "relativePath": "media/images/entry-42/01941234-3000-7000-8000-000000000020.webp",
      "mimeType": "image/webp",
      "widthPx": 1200,
      "heightPx": 900,
      "captionHtml": "Quiet tea &amp; notebook &lt;3",
      "capturedAt": "2026-12-19T20:05:00+01:00[Europe/Madrid]"
    }
  ]
}
```

---

## 4. Inline Rich-Text HTML Standard (`contentHtml` & `captionHtml`)

Inline formatting uses a strict, minimal HTML subset so rich text remains compact, human-readable, and easy to parse deterministically without a WebView or heavyweight HTML engine.

### 4.1 Strict Inline Tag Allowlist

| Semantic Style | Canonical Tag | Legacy Accepted on Decode | Forbidden Equivalents |
| :--- | :---: | :---: | :--- |
| Bold | `<b>...</b>` | `<strong>` (optional) | `<span style="font-weight:bold">` |
| Italic | `<i>...</i>` | `<em>` (optional) | `<span style="font-style:italic">` |
| Underline | `<u>...</u>` | — | `<span style="text-decoration:underline">` |
| Strikethrough | `<s>...</s>` | `<strike>...</strike>` | `<del>` (normalize to `<s>`) |

- **Zero attributes allowed:** Tags must never carry attributes (`class`, `style`, `id`, `onclick`, etc.).
- **Zero block/media HTML tags allowed:** Never emit `<p>`, `<div>`, `<br>`, `<h1>`..`<h6>`, `<ul>`, `<li>`, `<img>`, `<audio>`, or `<script>` inside `contentHtml`. Structural hierarchy belongs exclusively to JSON `blocks[]`.
- **Legacy `<strike>` normalization:** Existing MindTempus notes stored with `<strike>...</strike>` decode identically to `<s>...</s>` and re-encode canonically as `<s>...</s>`.

### 4.2 Entity Escaping Rules

Literal characters typed by the user **must** be escaped on encode and unescaped on decode:

| Literal Character | Encoded Entity |
| :---: | :---: |
| `&` | `&amp;` |
| `<` | `&lt;` |
| `>` | `&gt;` |

This guarantees that user notes containing expressions like `"2 < 3 & 4 > 1"` or `"<b>literal</b>"` round-trip without corrupting tags or losing text.

### 4.3 Canonical Tag Nesting & Edit-Time Model

When multiple inline styles overlap on the same character range, encoders must emit well-formed, non-overlapping tags in deterministic outer-to-inner priority order:

```text
<b>  →  <i>  →  <u>  →  <s>
```

- **Valid:** `<b>bold <i>both</i></b><i> italic</i>`
- **Invalid (forbidden):** `<b>bold <i>both</b> italic</i>`

**Edit-Time Architecture (`MT-205` & `MT-206`):** Inside `:journal`, `contentHtml` should be decoded into a pure-Kotlin `(plainText: String, spans: List<InlineStyleSpan>)` model while editing, and serialized back to canonical `contentHtml` when persisting. Editing spans in memory eliminates hidden-tag cursor drift, prevents Backspace from slicing closing tags like `</b>`, and guarantees valid canonical HTML on every save.

---

## 5. Local-First Media Storage, Hybrid Room Index & Privacy

### 5.1 App-Private Storage Layout

Media files live exclusively inside app-private internal storage (`context.filesDir`), grouped by media kind and `entryId`:

```text
<context.filesDir>/
└── media/
    ├── audio/
    │   └── <entryId>/<mediaId>.m4a
    └── images/
        └── <entryId>/<mediaId>.webp
```

- **Relative paths only:** JSON blocks store `media/audio/<entryId>/<mediaId>.m4a`, resolved at runtime via `File(context.filesDir, relativePath)`. Resolve and validate `canonicalPath` stays inside `context.filesDir/media/` to prevent path traversal.
- **No binary blobs in SQLite:** Never Base64-encode audio or images into `JournalEntryTable.note` (Android's `CursorWindow` enforces a ~2 MB row/window cap).

### 5.2 Hybrid Room Index (`MediaAttachmentTable` — Planned)

When `MT-207` (Voice Notes) or Image attachments are implemented, `:repository` will pair the JSON document with a lightweight Room table:

| Column | Type | Purpose |
| :--- | :--- | :--- |
| `mediaId` | `String` (`@PrimaryKey`) | Matches `NoteBlock.Audio.mediaId` / `NoteBlock.Image.mediaId` |
| `entryId` | `String` (`ForeignKey` → `JournalEntryTable.id`, `ON DELETE CASCADE`, indexed) | Fast lookups & relational integrity |
| `kind` | `String` (`"audio"` \| `"image"`) | Fast timeline badge queries without parsing JSON |
| `relativePath` | `String` | Exact file to delete on hard deletion or orphan sweep |
| `mimeType` | `String` | MIME type |
| `sizeBytes` | `Long` | Storage accounting / limits |
| `createdAt` | `ZonedDateTime` | Creation timestamp with explicit `ZoneId` |

**Responsibility Split:**
- **`JournalEntryTable.note` JSON** is the source of truth for **block ordering, inline text, captions, and display metadata**.
- **`MediaAttachmentTable`** is the local index for **fast media queries** (e.g., filtering entries with voice notes/photos in `:timeline`) and **guaranteed physical file cleanup** when a block or journal entry is deleted.
- Adding `MediaAttachmentTable` later will follow `mindtempus-room-migration` (explicit non-destructive `Migration(N, N+1)`, exported schema JSON, migration unit tests). Adopting the v1 JSON document format in `JournalEntryTable.note` today requires **zero** Room database version change.

### 5.3 Non-Negotiable Privacy Guardrails

1. **Cloud Backup Exclusion:** Before shipping audio or image capture, both `app/src/main/res/xml/backup_rules.xml` (`<full-backup-content>`) and `app/src/main/res/xml/data_extraction_rules.xml` (`<cloud-backup>`) **must** include:
   ```xml
   <exclude domain="file" path="media/" />
   ```
   alongside the existing `<exclude domain="database" path="." />`.
2. **Hard File Deletion:** Deleting an `audio`/`image` block or deleting a `JournalEntry` must immediately delete the corresponding physical file(s) from `context.filesDir/media/`.
3. **Zero Sensitive Logging / Analytics:** Never log raw `note` JSON, `contentHtml`, `transcription.text`, `captionHtml`, `altText`, or `relativePath` via `android.util.Log`, `println`, Crashlytics, or `:analytics`.

---

## 6. Backward Compatibility & Forward Compatibility

### 6.1 Decoding Matrix (`JournalNoteCodec.decode`)

`JournalNoteCodec.decode(rawNote: String): JournalNoteDocument` must handle **every** historical and future input losslessly without throwing:

| Input Shape in `JournalEntryTable.note` | Detection Rule | Decoded Result |
| :--- | :--- | :--- |
| Empty or blank (`""`, `"   "`) | `rawNote.isBlank()` | `JournalNoteDocument(blocks = listOf(NoteBlock.Heading(level = 1, contentHtml = "")))` |
| **Canonical v1+ envelope** (`{"schemaVersion":1,"blocks":[...]}`) | Trimmed text starts with `{` and parses as envelope | Decoded via `kotlinx.serialization` into typed `NoteBlock`s |
| **Legacy Gson `Paragraph[]` array** (`[{"index":"...","data":"<b>Hi</b>","isTitle":true,"textFieldValue":{...}}]`) | Trimmed text starts with `[` | Each element maps to `NoteBlock.Heading(id = index, level = 1, contentHtml = normalize(data))` if `isTitle == true`, else `NoteBlock.Paragraph(id = index, contentHtml = normalize(data))`. Legacy `<strike>` is normalized to `<s>`; Compose UI fields (`textFieldValue`, `isFocused`, `isBold`, etc.) are discarded. |
| **Raw plain text** (or corrupt/unrecognized string) | Fallback when JSON parsing fails | Single `NoteBlock.Paragraph` with `&`, `<`, `>` escaped into `contentHtml` so zero user words are ever lost. |

When a legacy entry is edited and saved, `JournalNoteCodec.encode(...)` transparently upgrades it to `schemaVersion = 1`.

### 6.2 Forward Compatibility & Schema Evolution

- **Additive changes stay on `schemaVersion = 1`:**
  - Adding optional nullable fields (with defaults) to existing blocks is safe because `ignoreUnknownKeys = true`.
  - Adding new block `type` values (e.g., `"checklist"`, `"quote"`) is safe because unknown `type` values deserialize into `NoteBlock.Unknown(id, rawType, rawJsonObject)`, which is preserved verbatim if the user edits other blocks and saves.
- **Breaking changes increment `schemaVersion`:**
  - Any breaking structural change increments `schemaVersion` (`1` → `2`) and adds a pure-Kotlin `upgradeV1ToV2(jsonObject)` step inside `JournalNoteCodec` before deserialization. Never drop user content during schema upgrades.

---

## 7. Plain-Text Extraction & Timeline Previews (`:repository` → `:timeline`)

Instead of parsing JSON inside `TimelineViewModel`, `:repository` exposes pure-Kotlin extraction helpers on `JournalNoteDocument`:

- **`toPlainTextPreview(maxChars: Int = 160): String`**
  - Finds the first non-blank `Heading` or `Paragraph`, strips allowlisted inline HTML tags (`<b>`, `<i>`, `<u>`, `<s>`, `<strike>`), unescapes `&amp;` / `&lt;` / `&gt;`, collapses redundant whitespace, and trims cleanly.
  - Falls back to the first completed `Audio.transcription.text` or `Image.captionHtml` if the entry contains only media blocks.
- **`extractSummaryMetadata(): NoteSummaryMetadata`**
  - Returns lightweight structural flags (`hasAudio: Boolean`, `hasImages: Boolean`, `audioCount: Int`, `imageCount: Int`, `wordCount: Int`) so `:timeline` cards and future on-device summaries can render attachment badges cleanly without re-parsing JSON.

---

## 8. Kotlin Implementation Blueprint (`:repository`)

Target packages inside `:repository` (`virtus.synergy.repository`):

```text
repository/src/main/java/virtus/synergy/repository/
├── model/
│   └── note/
│       ├── JournalNoteDocument.kt     // @Serializable envelope + preview helpers
│       ├── NoteBlock.kt               // @Serializable sealed interface (Heading, Paragraph, Audio, Image, Unknown)
│       └── InlineHtmlSanitizer.kt     // Pure-Kotlin allowlist sanitizer, entity escaper & plain-text stripper
└── codec/
    └── JournalNoteCodec.kt            // kotlinx.serialization encode/decode + legacy Gson-array/plain-text fallback
```

### Reference Kotlin Model Shape

```kotlin
package virtus.synergy.repository.model.note

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.util.UUID

const val CURRENT_NOTE_SCHEMA_VERSION = 1

@Serializable
data class JournalNoteDocument(
    val schemaVersion: Int = CURRENT_NOTE_SCHEMA_VERSION,
    val blocks: List<NoteBlock> = emptyList(),
)

@Serializable
sealed interface NoteBlock {
    val id: String

    @Serializable
    @SerialName("heading")
    data class Heading(
        override val id: String = UUID.randomUUID().toString(),
        val level: Int = 1,
        val contentHtml: String = "",
    ) : NoteBlock

    @Serializable
    @SerialName("paragraph")
    data class Paragraph(
        override val id: String = UUID.randomUUID().toString(),
        val contentHtml: String = "",
    ) : NoteBlock

    @Serializable
    @SerialName("audio")
    data class Audio(
        override val id: String = UUID.randomUUID().toString(),
        val mediaId: String,
        val relativePath: String,
        val mimeType: String = "audio/mp4",
        val durationMs: Long,
        val recordedAt: String,
        val waveformPeaks: List<Float> = emptyList(),
        val transcription: AudioTranscription? = null,
    ) : NoteBlock

    @Serializable
    @SerialName("image")
    data class Image(
        override val id: String = UUID.randomUUID().toString(),
        val mediaId: String,
        val relativePath: String,
        val mimeType: String = "image/webp",
        val widthPx: Int,
        val heightPx: Int,
        val captionHtml: String? = null,
        val altText: String? = null,
        val capturedAt: String,
    ) : NoteBlock

    /** Forward-compatibility fallback for unrecognized block types from newer versions. */
    data class Unknown(
        override val id: String,
        val rawType: String,
        val rawPayload: JsonObject,
    ) : NoteBlock
}

@Serializable
data class AudioTranscription(
    val status: TranscriptionStatus = TranscriptionStatus.NONE,
    val text: String? = null,
    val languageTag: String? = null,
    val updatedAt: String? = null,
)

@Serializable
enum class TranscriptionStatus {
    @SerialName("none") NONE,
    @SerialName("in_progress") IN_PROGRESS,
    @SerialName("completed") COMPLETED,
    @SerialName("failed") FAILED,
    @SerialName("unavailable") UNAVAILABLE,
}
```

> **Note on `NoteBlock.Unknown`:** Because `kotlinx.serialization` polymorphic deserialization requires handling unregistered `type` discriminators explicitly, `JournalNoteCodec` parses `blocks` via `JsonElement` / a custom `JsonContentPolymorphicSerializer<NoteBlock>` so unknown block types round-trip cleanly through `NoteBlock.Unknown` without losing JSON fields.

---

## 9. Related Documentation & Roadmap Links

- [`docs/ARCHITECTURE.md`](ARCHITECTURE.md) — See **ADR-005** for the architectural decision behind this standard.
- [`repository/README.md`](../repository/README.md) — Single persistence owner for `MindTempusDataBase` and `JournalNoteCodec`.
- **Backlog Tasks:** `MT-205` (Rich Text Formatting), `MT-206` (Keyboard & Line Editing), `MT-207` (Local-First Voice Note Recording), `MT-208` (Local-First Voice Note Transcription).
