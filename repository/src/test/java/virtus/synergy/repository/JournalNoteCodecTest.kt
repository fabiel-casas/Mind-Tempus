package virtus.synergy.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.repository.codec.JournalNoteCodec
import virtus.synergy.repository.model.note.AudioTranscription
import virtus.synergy.repository.model.note.CURRENT_NOTE_SCHEMA_VERSION
import virtus.synergy.repository.model.note.InlineHtmlSanitizer
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock
import virtus.synergy.repository.model.note.TranscriptionStatus

class JournalNoteCodecTest {

    @Test
    fun decodeEmptyAndBlankReturnsSingleHeadingBlock() {
        val fromEmpty = JournalNoteCodec.decode("")
        val fromBlank = JournalNoteCodec.decode("   \n  ")

        assertEquals(CURRENT_NOTE_SCHEMA_VERSION, fromEmpty.schemaVersion)
        assertEquals(1, fromEmpty.blocks.size)
        assertTrue(fromEmpty.blocks.first() is NoteBlock.Heading)
        assertEquals("", (fromEmpty.blocks.first() as NoteBlock.Heading).contentHtml)

        assertEquals(1, fromBlank.blocks.size)
        assertTrue(fromBlank.blocks.first() is NoteBlock.Heading)
    }

    @Test
    fun encodeAndDecodeMultimodalV1DocumentRoundTripsLosslessly() {
        val original = JournalNoteDocument(
            schemaVersion = CURRENT_NOTE_SCHEMA_VERSION,
            blocks = listOf(
                NoteBlock.Heading(
                    id = "h-1",
                    level = 1,
                    contentHtml = "Morning <b>reset</b>",
                ),
                NoteBlock.Paragraph(
                    id = "p-1",
                    contentHtml = "Mood 3 &lt; 5 &amp; <i>very</i> <u>calm</u> <s>tense</s>",
                ),
                NoteBlock.Audio(
                    id = "a-1",
                    mediaId = "media-a-1",
                    relativePath = "media/audio/entry-1/media-a-1.m4a",
                    durationMs = 42500L,
                    recordedAt = "2026-12-19T14:25:00+01:00[Europe/Madrid]",
                    waveformPeaks = listOf(0.1f, 0.5f, 0.9f),
                    transcription = AudioTranscription(
                        status = TranscriptionStatus.COMPLETED,
                        text = "Feeling steady after a walk.",
                        languageTag = "en-US",
                        updatedAt = "2026-12-19T14:26:00+01:00[Europe/Madrid]",
                    ),
                ),
                NoteBlock.Image(
                    id = "i-1",
                    mediaId = "media-i-1",
                    relativePath = "media/images/entry-1/media-i-1.webp",
                    widthPx = 1440,
                    heightPx = 1080,
                    captionHtml = "Sunset &amp; <i>river</i>",
                    altText = "Sunset over a calm river",
                    capturedAt = "2026-12-19T17:40:00+01:00[Europe/Madrid]",
                ),
            ),
        )

        val encoded = JournalNoteCodec.encode(original)
        val decoded = JournalNoteCodec.decode(encoded)

        assertEquals(original, decoded)
        assertTrue(encoded.contains("\"schemaVersion\":1"))
    }

    @Test
    fun decodePreservesUnknownBlockTypesVerbatimOnRoundTrip() {
        val futureJson = """
            {
              "schemaVersion": 1,
              "blocks": [
                { "id": "h-1", "type": "heading", "level": 1, "contentHtml": "Daily focus" },
                { "id": "c-1", "type": "checklist", "items": [{ "text": "Breathe", "checked": true }] }
              ]
            }
        """.trimIndent()

        val decoded = JournalNoteCodec.decode(futureJson)
        assertEquals(2, decoded.blocks.size)
        val unknown = decoded.blocks[1] as NoteBlock.Unknown
        assertEquals("c-1", unknown.id)
        assertEquals("checklist", unknown.rawType)
        assertTrue(unknown.rawPayloadJson.contains("\"Breathe\""))

        val reEncoded = JournalNoteCodec.encode(decoded)
        val reDecoded = JournalNoteCodec.decode(reEncoded)
        assertEquals(decoded, reDecoded)
    }

    @Test
    fun decodeLegacyGsonParagraphArrayMigratesLosslesslyAndNormalizesStrike() {
        val legacyJson = """
            [
              {
                "index": "legacy-1",
                "data": "My <b>Title</b>",
                "isTitle": true,
                "isFocused": true,
                "isBold": false,
                "textFieldValue": { "text": "My <b>Title</b>", "selection": 15 }
              },
              {
                "index": "legacy-2",
                "data": "Felt <strike>anxious</strike> & <i>better</i> now 3 < 5",
                "isTitle": false,
                "isFocused": false
              }
            ]
        """.trimIndent()

        val decoded = JournalNoteCodec.decode(legacyJson)

        assertEquals(2, decoded.blocks.size)
        val heading = decoded.blocks[0] as NoteBlock.Heading
        assertEquals("legacy-1", heading.id)
        assertEquals(1, heading.level)
        assertEquals("My <b>Title</b>", heading.contentHtml)

        val paragraph = decoded.blocks[1] as NoteBlock.Paragraph
        assertEquals("legacy-2", paragraph.id)
        assertEquals("Felt <s>anxious</s> &amp; <i>better</i> now 3 &lt; 5", paragraph.contentHtml)

        val reEncoded = JournalNoteCodec.encode(decoded)
        assertFalse(reEncoded.contains("textFieldValue"))
        assertFalse(reEncoded.contains("isFocused"))
        assertFalse(reEncoded.contains("<strike>"))
    }

    @Test
    fun decodeRawPlainTextAndMalformedJsonFallsBackWithoutDataLoss() {
        val rawText = "Simple note with 2 < 3 & 5 > 1"
        val decodedPlain = JournalNoteCodec.decode(rawText)

        assertEquals(1, decodedPlain.blocks.size)
        val paragraph = decodedPlain.blocks.first() as NoteBlock.Paragraph
        assertEquals("Simple note with 2 &lt; 3 &amp; 5 &gt; 1", paragraph.contentHtml)
        assertEquals(rawText, decodedPlain.toPlainTextPreview())

        val malformed = "{not valid json"
        val decodedMalformed = JournalNoteCodec.decode(malformed)
        assertEquals(malformed, decodedMalformed.toPlainTextPreview())
    }

    @Test
    fun plainTextPreviewStripsHtmlAndFallsBackToMediaText() {
        val textDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "1", level = 1, contentHtml = "  "),
                NoteBlock.Paragraph(
                    id = "2",
                    contentHtml = "<b>Calm</b> &amp; <i>focused</i> <s>stressed</s>",
                ),
            ),
        )
        assertEquals("Calm & focused stressed", textDoc.toPlainTextPreview())

        val audioOnlyDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Audio(
                    id = "a1",
                    mediaId = "m1",
                    relativePath = "media/audio/e1/m1.m4a",
                    durationMs = 10000L,
                    recordedAt = "2026-12-19T10:00:00Z",
                    transcription = AudioTranscription(
                        status = TranscriptionStatus.COMPLETED,
                        text = "Spoken reflection",
                    ),
                ),
            ),
        )
        assertEquals("Spoken reflection", audioOnlyDoc.toPlainTextPreview())

        val metadata = audioOnlyDoc.extractSummaryMetadata()
        assertTrue(metadata.hasAudio)
        assertFalse(metadata.hasImages)
        assertEquals(1, metadata.audioCount)
        assertEquals(2, metadata.wordCount)
    }

    @Test
    fun inlineHtmlSanitizerEnforcesCanonicalNestingAndEntityRoundTrip() {
        val plain = "Hello world & <friends>"
        val spans = listOf(
            InlineStyleSpan(0, 11, InlineTextStyle.ITALIC),
            InlineStyleSpan(6, 11, InlineTextStyle.BOLD),
            InlineStyleSpan(6, 11, InlineTextStyle.UNDERLINE),
            InlineStyleSpan(6, 11, InlineTextStyle.STRIKETHROUGH),
        )

        val html = InlineHtmlSanitizer.encode(plain, spans)
        assertEquals("<i>Hello </i><b><i><u><s>world</s></u></i></b> &amp; &lt;friends&gt;", html)

        val decoded = InlineHtmlSanitizer.decode(html)
        assertEquals(plain, decoded.plainText)
        assertEquals(InlineHtmlSanitizer.normalizeSpans(spans, plain.length), decoded.spans)
    }

    @Test
    fun decodeClampsOutOfRangeHeadingLevelsAndAudioMetadata() {
        val raw = """
            {
              "schemaVersion": 1,
              "blocks": [
                { "id": "h-low", "type": "heading", "level": 0, "contentHtml": "Low" },
                { "id": "h-high", "type": "heading", "level": 9, "contentHtml": "High" },
                {
                  "id": "a-1",
                  "type": "audio",
                  "mediaId": "m-1",
                  "relativePath": "media/audio/e1/m-1.m4a",
                  "durationMs": -500,
                  "recordedAt": "2026-12-19T10:00:00Z",
                  "waveformPeaks": [-0.5, 0.4, 2.5]
                }
              ]
            }
        """.trimIndent()

        val decoded = JournalNoteCodec.decode(raw)
        assertEquals(1, (decoded.blocks[0] as NoteBlock.Heading).level)
        assertEquals(3, (decoded.blocks[1] as NoteBlock.Heading).level)

        val audio = decoded.blocks[2] as NoteBlock.Audio
        assertEquals(0L, audio.durationMs)
        assertEquals(listOf(0f, 0.4f, 1f), audio.waveformPeaks)
    }

    @Test
    fun decodeDegradesMalformedMediaBlocksToUnknownWithoutThrowing() {
        val raw = """
            {
              "schemaVersion": 1,
              "blocks": [
                { "id": "bad-audio", "type": "audio", "durationMs": 1000 },
                { "id": "bad-image", "type": "image", "mediaId": "m-2" }
              ]
            }
        """.trimIndent()

        val decoded = JournalNoteCodec.decode(raw)
        assertEquals(2, decoded.blocks.size)
        assertTrue(decoded.blocks[0] is NoteBlock.Unknown)
        assertEquals("audio", (decoded.blocks[0] as NoteBlock.Unknown).rawType)
        assertTrue(decoded.blocks[1] is NoteBlock.Unknown)
        assertEquals("image", (decoded.blocks[1] as NoteBlock.Unknown).rawType)
    }

    @Test
    fun previewTruncatesLongTextAndSkipsIncompleteTranscriptions() {
        val longDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(
                    id = "p-1",
                    contentHtml = "  <b>Mindful</b>   breathing   helps   settle   racing   thoughts  ",
                ),
            ),
        )
        assertEquals("Mindful breathing", longDoc.toPlainTextPreview(maxChars = 17))

        val mediaFallbackDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Audio(
                    id = "a-1",
                    mediaId = "m-1",
                    relativePath = "media/audio/e1/m-1.m4a",
                    durationMs = 5000L,
                    recordedAt = "2026-12-19T10:00:00Z",
                    transcription = AudioTranscription(
                        status = TranscriptionStatus.IN_PROGRESS,
                        text = "Partial hypothesis",
                    ),
                ),
                NoteBlock.Image(
                    id = "i-1",
                    mediaId = "m-2",
                    relativePath = "media/images/e1/m-2.webp",
                    widthPx = 800,
                    heightPx = 600,
                    captionHtml = "Quiet <i>park</i> walk",
                    capturedAt = "2026-12-19T10:05:00Z",
                ),
            ),
        )
        assertEquals("Quiet park walk", mediaFallbackDoc.toPlainTextPreview())

        val summary = mediaFallbackDoc.extractSummaryMetadata()
        assertTrue(summary.hasAudio)
        assertTrue(summary.hasImages)
        assertEquals(1, summary.audioCount)
        assertEquals(1, summary.imageCount)
        assertEquals(3, summary.wordCount)
    }
}
