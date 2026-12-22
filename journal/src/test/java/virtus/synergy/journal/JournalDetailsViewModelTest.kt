package virtus.synergy.journal

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import virtus.synergy.journal.domain.mapper.JournalNoteDocumentMapper
import virtus.synergy.journal.domain.mapper.JournalToolsStateMapper
import virtus.synergy.journal.domain.usecase.ApplyHeadingLevelUseCase
import virtus.synergy.journal.domain.usecase.EditParagraphTextUseCase
import virtus.synergy.journal.domain.usecase.FocusParagraphUseCase
import virtus.synergy.journal.domain.usecase.LoadJournalEntryUseCase
import virtus.synergy.journal.domain.usecase.MergeParagraphOnBackspaceUseCase
import virtus.synergy.journal.domain.usecase.SaveJournalEntryUseCase
import virtus.synergy.journal.domain.usecase.ToggleInlineStyleUseCase
import virtus.synergy.journal.screens.journal.details.JournalDetailsEffect
import virtus.synergy.journal.screens.journal.details.JournalDetailsIntent
import virtus.synergy.journal.screens.journal.details.JournalDetailsViewModel
import virtus.synergy.journal.screens.journal.details.JournalParagraphTools
import virtus.synergy.journal.screens.journal.details.JournalParagraphToolsState
import virtus.synergy.repository.JournalRepository
import virtus.synergy.repository.codec.JournalNoteCodec
import virtus.synergy.repository.model.JournalEntry
import virtus.synergy.repository.model.note.InlineTextStyle
import virtus.synergy.repository.model.note.JournalNoteDocument
import virtus.synergy.repository.model.note.NoteBlock
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class JournalDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeJournalRepository(
        initialNote: String = "",
    ) : JournalRepository {
        var savedNote: String? = null
        var savedDocument: JournalNoteDocument? = null
        private val sampleEntry = JournalEntry(
            id = "journal-1",
            emotionalLevel = 4,
            emoji = "\uD83D\uDE00",
            note = initialNote,
            creationTime = ZonedDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneId.of("UTC")),
        )

        override fun observeEntries(): Flow<List<JournalEntry>> = MutableStateFlow(listOf(sampleEntry))
        override suspend fun getLastEntry(): JournalEntry = sampleEntry
        override suspend fun getOrCreateEntry(journalId: String): JournalEntry = sampleEntry.copy(id = journalId)
        override suspend fun createEntry(emotionLevel: Int, emoji: String): String = sampleEntry.id
        override suspend fun updateNote(journalId: String, note: String) {
            savedNote = note
            savedDocument = JournalNoteCodec.decode(note)
        }
        override suspend fun updateNoteDocument(journalId: String, document: JournalNoteDocument) {
            savedDocument = document
            savedNote = JournalNoteCodec.encode(document)
        }
        override suspend fun deleteEntry(journalId: String) = Unit
    }

    private fun createViewModel(
        repository: JournalRepository,
    ): JournalDetailsViewModel {
        val documentMapper = JournalNoteDocumentMapper()
        val toolsStateMapper = JournalToolsStateMapper()
        return JournalDetailsViewModel(
            loadJournalEntry = LoadJournalEntryUseCase(repository, documentMapper, toolsStateMapper),
            saveJournalEntry = SaveJournalEntryUseCase(repository, documentMapper),
            editParagraphText = EditParagraphTextUseCase(documentMapper, toolsStateMapper),
            mergeParagraphOnBackspace = MergeParagraphOnBackspaceUseCase(documentMapper, toolsStateMapper),
            applyHeadingLevel = ApplyHeadingLevelUseCase(documentMapper, toolsStateMapper),
            toggleInlineStyle = ToggleInlineStyleUseCase(toolsStateMapper),
            focusParagraph = FocusParagraphUseCase(toolsStateMapper),
            ioDispatcher = testDispatcher,
        )
    }

    private fun isToolSelected(
        viewModel: JournalDetailsViewModel,
        tool: JournalParagraphTools,
    ): Boolean = viewModel.state.value.paragraphTools.first { it.type == tool }.isSelected

    @Test
    fun loadAndSaveJournalPersistsV1SchemaAndEmitsNavigateBack() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)

        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val initialParagraph = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = initialParagraph,
                textField = TextFieldValue("Grateful today", TextRange(14)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        assertTrue(repository.savedNote.orEmpty().contains("\"schemaVersion\":1"))
        assertEquals("Grateful today", repository.savedDocument?.toPlainTextPreview())
        assertEquals(JournalDetailsEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun selectionFormattingTogglesAllInlineStylesAndUpdatesToolbarState() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        var paragraph = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = paragraph,
                textField = TextFieldValue("Calm mind", TextRange(0, 4)),
            )
        )

        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Italic)))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))

        // Toggle Bold off while keeping Italic active
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))

        // Apply Underline & Strikethrough on the same selection
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Underline)))
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.StrikeThrough)))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Underline))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.StrikeThrough))

        // Move cursor to unstyled region ("mind") and verify toolbar clears inline highlights
        paragraph = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = paragraph,
                textField = TextFieldValue("Calm mind", TextRange(7)),
            )
        )
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Italic))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Underline))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.StrikeThrough))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlock = repository.savedDocument?.blocks?.first() as NoteBlock.Heading
        assertEquals("<i><u><s>Calm</s></u></i> mind", savedBlock.contentHtml)
    }

    @Test
    fun collapsedCursorTypingModeAppliesActiveStylesUntilToggledOffOrCursorMoves() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Toggle Bold & Italic at collapsed cursor 0
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Italic)))
        assertEquals(
            setOf(InlineTextStyle.BOLD, InlineTextStyle.ITALIC),
            viewModel.state.value.activeTypingStyles,
        )
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))

        var p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hi", TextRange(2)),
            )
        )

        // Turn off Italic, keep Bold on, and type more
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Italic)))
        assertEquals(setOf(InlineTextStyle.BOLD), viewModel.state.value.activeTypingStyles)

        p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hi there", TextRange(8)),
            )
        )

        // Move cursor back inside "Hi" -> both Bold and Italic highlight
        p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hi there", TextRange(1)),
            )
        )
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlock = repository.savedDocument?.blocks?.first() as NoteBlock.Heading
        assertEquals("<b><i>Hi</i> there</b>", savedBlock.contentHtml)
    }

    @Test
    fun backwardCompatibleLegacyGsonNoteLoadsAndResavesCleanlyWithoutDataLoss() = runTest {
        val legacyJson = """
            [
              {"index":"id-1","data":"<b>Morning</b> title","isTitle":true,"isFocused":false},
              {"index":"id-2","data":"Felt <strike>rushed</strike> then <u>calm</u>","isTitle":false,"isFocused":false}
            ]
        """.trimIndent()
        val repository = FakeJournalRepository(initialNote = legacyJson)
        val viewModel = createViewModel(repository)

        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertEquals("Morning title", paragraphs[0].data)
        assertTrue(paragraphs[0].isTitle)
        assertEquals("Felt rushed then calm", paragraphs[1].data)
        assertFalse(paragraphs[1].isTitle)

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlocks = repository.savedDocument?.blocks.orEmpty()
        assertEquals(2, savedBlocks.size)
        assertEquals("<b>Morning</b> title", (savedBlocks[0] as NoteBlock.Heading).contentHtml)
        assertEquals("Felt <s>rushed</s> then <u>calm</u>", (savedBlocks[1] as NoteBlock.Paragraph).contentHtml)
    }

    @Test
    fun editingTextPreservesNonTextMultimodalBlocksInOrder() = runTest {
        val audioBlock = NoteBlock.Audio(
            id = "audio-1",
            mediaId = "media-1",
            relativePath = "media/audio/journal-1/media-1.m4a",
            durationMs = 12000L,
            recordedAt = "2026-06-01T10:05:00Z",
        )
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h-1", level = 1, contentHtml = "Title"),
                audioBlock,
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Body"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)

        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val heading = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = heading,
                textField = TextFieldValue("Updated Title", TextRange(13)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlocks = repository.savedDocument?.blocks.orEmpty()
        assertEquals(3, savedBlocks.size)
        assertEquals("Updated Title", (savedBlocks[0] as NoteBlock.Heading).contentHtml)
        assertEquals(audioBlock, savedBlocks[1])
        assertEquals("Body", (savedBlocks[2] as NoteBlock.Paragraph).contentHtml)
    }

    @Test
    fun newlineSplitsStyledParagraphAndResetsTitleOnNewRow() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        var p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hello world", TextRange(0, 11)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))

        p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hello\nworld", TextRange(6)),
            )
        )

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertTrue(paragraphs[0].isTitle)
        assertFalse(paragraphs[1].isTitle)
        assertTrue(paragraphs[1].isFocused)
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlocks = repository.savedDocument?.blocks.orEmpty()
        assertEquals("<b>Hello</b>", (savedBlocks[0] as NoteBlock.Heading).contentHtml)
        assertEquals("<b>world</b>", (savedBlocks[1] as NoteBlock.Paragraph).contentHtml)
    }

    @Test
    fun titlePickerOpensAndSwitchesBlockBetweenH1H2H3AndParagraphWhilePreservingSpans() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // First block starts as an H1 heading and picker is closed
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertEquals(1, viewModel.state.value.activeHeadingLevel)
        assertFalse(viewModel.state.value.isHeadingPickerVisible)

        val initial = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = initial,
                textField = TextFieldValue("Daily reflection", TextRange(0, 5)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))

        // Tapping Title opens the floating heading menu
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Title)))
        assertTrue(viewModel.state.value.isHeadingPickerVisible)

        // Selecting H2 updates headingLevel to 2, closes menu, and preserves Bold
        viewModel.onIntent(JournalDetailsIntent.HeadingLevelSelected(2))
        assertFalse(viewModel.state.value.isHeadingPickerVisible)
        assertEquals(2, viewModel.state.value.activeHeadingLevel)
        assertEquals(2, viewModel.state.value.journalInfo.paragraph.first().headingLevel)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))

        // Selecting H3 updates headingLevel to 3
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Title)))
        viewModel.onIntent(JournalDetailsIntent.HeadingLevelSelected(3))
        assertEquals(3, viewModel.state.value.activeHeadingLevel)
        assertEquals(3, viewModel.state.value.journalInfo.paragraph.first().headingLevel)

        // Selecting Body (null) turns block into normal paragraph while retaining Bold on "Daily"
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Title)))
        viewModel.onIntent(JournalDetailsIntent.HeadingLevelSelected(null))
        assertFalse(viewModel.state.value.isHeadingPickerVisible)
        assertEquals(null, viewModel.state.value.activeHeadingLevel)
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlock = repository.savedDocument?.blocks?.first()
        assertTrue(savedBlock is NoteBlock.Paragraph)
        assertEquals("<b>Daily</b> reflection", (savedBlock as NoteBlock.Paragraph).contentHtml)
    }

    @Test
    fun headingHierarchyH1H2H3AndBodyRoundTripsAndUpdatesActiveLevelOnFocus() = runTest {
        val hierarchyDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h1", level = 1, contentHtml = "Main Section"),
                NoteBlock.Heading(id = "h2", level = 2, contentHtml = "Sub Section"),
                NoteBlock.Heading(id = "h3", level = 3, contentHtml = "Detail Heading"),
                NoteBlock.Paragraph(id = "p1", contentHtml = "Regular body text"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(hierarchyDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(4, paragraphs.size)
        assertEquals(1, paragraphs[0].headingLevel)
        assertEquals(2, paragraphs[1].headingLevel)
        assertEquals(3, paragraphs[2].headingLevel)
        assertEquals(null, paragraphs[3].headingLevel)
        assertEquals(1, viewModel.state.value.activeHeadingLevel)

        // Open picker, then dismiss cleanly via HeadingPickerDismissed
        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Title)))
        assertTrue(viewModel.state.value.isHeadingPickerVisible)
        viewModel.onIntent(JournalDetailsIntent.HeadingPickerDismissed)
        assertFalse(viewModel.state.value.isHeadingPickerVisible)

        // Focus H2 -> activeHeadingLevel becomes 2
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphFocusChanged(
                paragraph = paragraphs[1],
                cursorSelection = TextRange(0),
                isFocused = true,
            )
        )
        assertEquals(2, viewModel.state.value.activeHeadingLevel)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))

        // Focus H3 -> activeHeadingLevel becomes 3
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphFocusChanged(
                paragraph = paragraphs[2],
                cursorSelection = TextRange(0),
                isFocused = true,
            )
        )
        assertEquals(3, viewModel.state.value.activeHeadingLevel)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))

        // Focus Body -> activeHeadingLevel becomes null and Title unhighlights
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphFocusChanged(
                paragraph = paragraphs[3],
                cursorSelection = TextRange(0),
                isFocused = true,
            )
        )
        assertEquals(null, viewModel.state.value.activeHeadingLevel)
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))

        // Save and verify exact levels persist in JournalNoteDocument
        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()
        assertEquals(hierarchyDoc, repository.savedDocument)
    }

    @Test
    fun switchingFocusBetweenParagraphsUpdatesToolbarAndIgnoresFocusLossEvents() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h-1", level = 1, contentHtml = "<b>Bold Title</b>"),
                NoteBlock.Paragraph(id = "p-1", contentHtml = "<i>Italic Body</i>"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Initially focused on heading at end of "Bold Title"
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Italic))

        val heading = viewModel.state.value.journalInfo.paragraph[0]
        val body = viewModel.state.value.journalInfo.paragraph[1]

        // Focus moves to body paragraph, then Compose fires focus-lost for heading
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphFocusChanged(
                paragraph = body,
                cursorSelection = TextRange(3),
                isFocused = true,
            )
        )
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphFocusChanged(
                paragraph = heading,
                cursorSelection = TextRange(10),
                isFocused = false,
            )
        )

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertFalse(paragraphs[0].isFocused)
        assertTrue(paragraphs[1].isFocused)
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))
    }

    @Test
    fun addNewRowAndBackClickedUpdateStateAndEmitNavigateBackWithoutSaving() = runTest {
        val repository = FakeJournalRepository()
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        viewModel.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Bold)))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))

        viewModel.onIntent(JournalDetailsIntent.AddNewRow(index = 0))
        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertFalse(paragraphs[0].isFocused)
        assertTrue(paragraphs[1].isFocused)
        assertFalse(paragraphs[1].isTitle)
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Bold))

        viewModel.onIntent(JournalDetailsIntent.BackClicked)
        advanceUntilIdle()
        assertEquals(JournalDetailsEffect.NavigateBack, viewModel.effects.first())
        assertEquals(null, repository.savedNote)
    }

    @Test
    fun deletingCharactersInsideStyledSpanUpdatesSpansAndToolbarCleanly() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Hi <b>bold</b> end"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Delete "ld" from "bold" -> "Hi bo end" with cursor at 5 (inside bold)
        val p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hi bo end", TextRange(5)),
            )
        )
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlock = repository.savedDocument?.blocks?.first() as NoteBlock.Paragraph
        assertEquals("Hi <b>bo</b> end", savedBlock.contentHtml)
    }

    @Test
    fun saveAndReloadRoundTripsLiteralHtmlCharactersAndOverlappingStyles() = runTest {
        val repository = FakeJournalRepository()
        val firstEditor = createViewModel(repository)
        firstEditor.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val p = firstEditor.state.value.journalInfo.paragraph.first()
        val literalText = "2 < 3 & <b>raw</b>"
        firstEditor.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue(literalText, TextRange(0, 5)),
            )
        )
        firstEditor.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.Underline)))
        firstEditor.onIntent(JournalDetailsIntent.ToolActionSelected(JournalParagraphToolsState(JournalParagraphTools.StrikeThrough)))
        firstEditor.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedRaw = repository.savedNote.orEmpty()
        val reloadedRepository = FakeJournalRepository(initialNote = savedRaw)
        val secondEditor = createViewModel(reloadedRepository)
        secondEditor.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val reloadedParagraph = secondEditor.state.value.journalInfo.paragraph.first()
        assertEquals(literalText, reloadedParagraph.data)
        assertEquals(2, reloadedParagraph.spans.size)
        assertTrue(reloadedParagraph.spans.any { it.style == InlineTextStyle.UNDERLINE && it.start == 0 && it.end == 5 })
        assertTrue(reloadedParagraph.spans.any { it.style == InlineTextStyle.STRIKETHROUGH && it.start == 0 && it.end == 5 })
    }

    @Test
    fun singleEnterInBodyParagraphKeepsNewlineInSameRowAndPersistsSoftLineBreak() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "<b>First</b> line"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        var body = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = body,
                textField = TextFieldValue("First line\n", TextRange(11)),
            )
        )

        // Single Enter stays in the same paragraph row
        assertEquals(1, viewModel.state.value.journalInfo.paragraph.size)
        body = viewModel.state.value.journalInfo.paragraph.first()
        assertEquals("First line\n", body.data)
        assertTrue(body.isFocused)

        // Typing on the second line remains inside the same row
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = body,
                textField = TextFieldValue("First line\nSecond line", TextRange(22)),
            )
        )
        assertEquals(1, viewModel.state.value.journalInfo.paragraph.size)

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlocks = repository.savedDocument?.blocks.orEmpty()
        assertEquals(1, savedBlocks.size)
        assertEquals("<b>First</b> line\nSecond line", (savedBlocks.first() as NoteBlock.Paragraph).contentHtml)
        assertEquals("First line Second line", repository.savedDocument?.toPlainTextPreview())
    }

    @Test
    fun doubleEnterAtEndAndMiddleOfBodyParagraphCreatesNewRowTransparently() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "<b>Hello</b> world"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // First Enter at end -> stays in same row
        var p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hello world\n", TextRange(12)),
            )
        )
        assertEquals(1, viewModel.state.value.journalInfo.paragraph.size)

        // Second Enter -> transparently splits into a new empty paragraph row
        p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Hello world\n\n", TextRange(13)),
            )
        )
        var paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertEquals("Hello world", paragraphs[0].data)
        assertFalse(paragraphs[0].isFocused)
        assertEquals("", paragraphs[1].data)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(0), paragraphs[1].textFieldValue.selection)

        // Now test double Enter in the middle of row 0 ("Hello\n\n world")
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = paragraphs[0],
                textField = TextFieldValue("Hello\n\n world", TextRange(7)),
            )
        )
        paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(3, paragraphs.size)
        assertEquals("Hello", paragraphs[0].data)
        assertEquals(" world", paragraphs[1].data)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(0), paragraphs[1].textFieldValue.selection)
        assertEquals(listOf(virtus.synergy.repository.model.note.InlineStyleSpan(0, 5, InlineTextStyle.BOLD)), paragraphs[0].spans)
    }

    @Test
    fun multiLinePastePreservesSingleNewlinesAndSplitsOnBlankLinesWithAccurateCursor() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Start End"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Paste "A\nB\n\nC" at offset 6 (right before "End") -> cursor after "C" (offset 12)
        val p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Start A\nB\n\nCEnd", TextRange(12)),
            )
        )

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertEquals("Start A\nB", paragraphs[0].data)
        assertFalse(paragraphs[0].isFocused)
        assertEquals("CEnd", paragraphs[1].data)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(1), paragraphs[1].textFieldValue.selection)
    }

    @Test
    fun selectingHeadingInsideMultiLineParagraphSplitsOnlyActiveLineIntoHeadingRow() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Intro\n<b>Section</b>\nOutro"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Move cursor onto the middle line ("Section", offset 9) and pick H2
        val p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Intro\nSection\nOutro", TextRange(9)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.HeadingLevelSelected(2))

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(3, paragraphs.size)
        assertEquals("Intro", paragraphs[0].data)
        assertEquals(null, paragraphs[0].headingLevel)
        assertEquals("Section", paragraphs[1].data)
        assertEquals(2, paragraphs[1].headingLevel)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(3), paragraphs[1].textFieldValue.selection)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertEquals("Outro", paragraphs[2].data)
        assertEquals(null, paragraphs[2].headingLevel)
    }

    @Test
    fun selectingHeadingAfterSingleEnterCreatesNewHeadingRowBelowBodyParagraph() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "Morning note"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val p = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = p,
                textField = TextFieldValue("Morning note\n", TextRange(13)),
            )
        )
        viewModel.onIntent(JournalDetailsIntent.HeadingLevelSelected(3))

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertEquals("Morning note", paragraphs[0].data)
        assertEquals(null, paragraphs[0].headingLevel)
        assertEquals("", paragraphs[1].data)
        assertEquals(3, paragraphs[1].headingLevel)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(0), paragraphs[1].textFieldValue.selection)
        assertEquals(3, viewModel.state.value.activeHeadingLevel)
    }

    @Test
    fun backspaceAtStartDeletesEmptyRowMergesNonEmptyRowAndSafelyNoOpsOnFirstRow() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "<b>Calm</b> "),
                NoteBlock.Paragraph(id = "p-2", contentHtml = "<i>mind</i>"),
                NoteBlock.Paragraph(id = "p-3", contentHtml = ""),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Backspace at offset 0 of row 0 is a safe no-op
        viewModel.onIntent(JournalDetailsIntent.BackspaceAtStart("p-1"))
        assertEquals(3, viewModel.state.value.journalInfo.paragraph.size)

        // Backspace on empty row 2 deletes it and focuses end of row 1
        viewModel.onIntent(JournalDetailsIntent.BackspaceAtStart("p-3"))
        var paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(4), paragraphs[1].textFieldValue.selection)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Italic))

        // Backspace on non-empty row 1 merges onto row 0 with cursor at exact join boundary (offset 5)
        viewModel.onIntent(JournalDetailsIntent.BackspaceAtStart("p-2"))
        paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(1, paragraphs.size)
        assertEquals("Calm mind", paragraphs[0].data)
        assertTrue(paragraphs[0].isFocused)
        assertEquals(TextRange(5), paragraphs[0].textFieldValue.selection)

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val saved = repository.savedDocument?.blocks?.first() as NoteBlock.Paragraph
        assertEquals("<b>Calm</b> <i>mind</i>", saved.contentHtml)
    }

    @Test
    fun backspaceAtStartOfMultiLineBodyAfterHeadingPullsOnlyFirstLineIntoHeading() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h-1", level = 1, contentHtml = "Title"),
                NoteBlock.Paragraph(id = "p-1", contentHtml = " continuation\nSecond body line"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        viewModel.onIntent(JournalDetailsIntent.BackspaceAtStart("p-1"))

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertEquals(2, paragraphs.size)
        assertEquals(1, paragraphs[0].headingLevel)
        assertEquals("Title continuation", paragraphs[0].data)
        assertTrue(paragraphs[0].isFocused)
        assertEquals(TextRange(5), paragraphs[0].textFieldValue.selection)
        assertEquals(null, paragraphs[1].headingLevel)
        assertEquals("Second body line", paragraphs[1].data)
        assertFalse(paragraphs[1].isFocused)
    }

    @Test
    fun splitAndMergeReanchorPreservedNonTextBlocksInDocumentOrder() = runTest {
        val audioBlock = NoteBlock.Audio(
            id = "audio-1",
            mediaId = "media-1",
            relativePath = "media/audio/journal-1/media-1.m4a",
            durationMs = 9000L,
            recordedAt = "2026-06-01T10:05:00Z",
        )
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Paragraph(id = "p-1", contentHtml = "First"),
                audioBlock,
                NoteBlock.Paragraph(id = "p-2", contentHtml = "After audio"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        // Double Enter splits p-1 into two rows; audioBlock should stay right after the split group
        val first = viewModel.state.value.journalInfo.paragraph.first()
        viewModel.onIntent(
            JournalDetailsIntent.ParagraphTextChanged(
                paragraph = first,
                textField = TextFieldValue("First\n\nSecond", TextRange(13)),
            )
        )
        assertEquals(3, viewModel.state.value.journalInfo.paragraph.size)

        // Merge "Second" back into "First"; audioBlock should still remain between "FirstSecond" and "After audio"
        val secondId = viewModel.state.value.journalInfo.paragraph[1].index
        viewModel.onIntent(JournalDetailsIntent.BackspaceAtStart(secondId))

        viewModel.onIntent(JournalDetailsIntent.SaveClicked)
        advanceUntilIdle()

        val savedBlocks = repository.savedDocument?.blocks.orEmpty()
        assertEquals(3, savedBlocks.size)
        assertEquals("FirstSecond", (savedBlocks[0] as NoteBlock.Paragraph).contentHtml)
        assertEquals(audioBlock, savedBlocks[1])
        assertEquals("After audio", (savedBlocks[2] as NoteBlock.Paragraph).contentHtml)
    }

    @Test
    fun focusLastParagraphAndToolbarActionsIncrementFocusRequestVersion() = runTest {
        val initialDoc = JournalNoteDocument(
            blocks = listOf(
                NoteBlock.Heading(id = "h-1", level = 1, contentHtml = "Title"),
                NoteBlock.Paragraph(id = "p-1", contentHtml = "<b>Last</b>"),
            ),
        )
        val repository = FakeJournalRepository(initialNote = JournalNoteCodec.encode(initialDoc))
        val viewModel = createViewModel(repository)
        viewModel.onIntent(JournalDetailsIntent.LoadJournal("journal-1"))
        advanceUntilIdle()

        val initialVersion = viewModel.state.value.focusRequestVersion
        viewModel.onIntent(JournalDetailsIntent.FocusLastParagraph)

        val paragraphs = viewModel.state.value.journalInfo.paragraph
        assertFalse(paragraphs[0].isFocused)
        assertTrue(paragraphs[1].isFocused)
        assertEquals(TextRange(4), paragraphs[1].textFieldValue.selection)
        assertTrue(isToolSelected(viewModel, JournalParagraphTools.Bold))
        assertFalse(isToolSelected(viewModel, JournalParagraphTools.Title))
        assertTrue(viewModel.state.value.focusRequestVersion > initialVersion)

        val afterFocusVersion = viewModel.state.value.focusRequestVersion
        viewModel.onIntent(JournalDetailsIntent.HeadingPickerDismissed)
        assertTrue(viewModel.state.value.focusRequestVersion > afterFocusVersion)
    }
}
