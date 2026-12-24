package virtus.synergy.journal.editor.toolbar

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.journal.editor.JournalDetailsState
import virtus.synergy.journal.editor.JournalInfo
import virtus.synergy.journal.editor.Paragraph
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.JournalNoteDocumentMapper
import virtus.synergy.repository.model.note.InlineTextStyle

class EditorToolbarDelegateTest {

    private val documentMapper = JournalNoteDocumentMapper()
    private val toolbarStateMapper = EditorToolbarStateMapper()
    private val delegate: EditorToolbarDelegate = EditorToolbarDelegateImpl(
        toolbarStateMapper = toolbarStateMapper,
        applyHeadingLevel = ApplyHeadingLevelUseCase(documentMapper),
        toggleInlineStyle = ToggleInlineStyleUseCase(),
    )

    private fun editorState(
        paragraphs: List<Paragraph>,
        activeTypingStyles: Set<InlineTextStyle> = emptySet(),
        expandedMenuToolId: EditorToolId? = null,
    ): JournalDetailsState {
        val focusedHeadingLevel = paragraphs.firstOrNull { it.isFocused }?.headingLevel
        return JournalDetailsState(
            journalInfo = JournalInfo(paragraph = paragraphs),
            activeTypingStyles = activeTypingStyles,
            toolbar = toolbarStateMapper.map(
                headingLevel = focusedHeadingLevel,
                activeStyles = activeTypingStyles,
                expandedMenuToolId = expandedMenuToolId,
            ),
        )
    }

    @Test
    fun clickingTitleToolTogglesHeadingMenuExpansionWhenParagraphIsFocused() {
        val focused = Paragraph(
            index = "p-1",
            data = "Morning thoughts",
            textFieldValue = TextFieldValue("Morning thoughts", TextRange(0)),
            headingLevel = 1,
            isFocused = true,
        )
        val initial = editorState(paragraphs = listOf(focused))

        val opened = delegate.onIntent(
            intent = EditorToolbarIntent.ToolClicked(EditorToolId.TITLE),
            state = initial,
            preservedBlocks = emptyList(),
        ).state
        assertTrue(opened.toolbar.isHeadingPickerVisible)
        assertTrue((opened.toolbar.item(EditorToolId.TITLE) as EditorToolItem.Menu).isExpanded)

        val closed = delegate.onIntent(
            intent = EditorToolbarIntent.ToolClicked(EditorToolId.TITLE),
            state = opened,
            preservedBlocks = emptyList(),
        ).state
        assertFalse(closed.toolbar.isHeadingPickerVisible)
        assertFalse((closed.toolbar.item(EditorToolId.TITLE) as EditorToolItem.Menu).isExpanded)
    }

    @Test
    fun clickingToolsIsIgnoredWhenNoParagraphIsFocused() {
        val unfocused = Paragraph(
            index = "p-1",
            data = "Unfocused",
            textFieldValue = TextFieldValue("Unfocused", TextRange(0)),
            isFocused = false,
        )
        val initial = editorState(paragraphs = listOf(unfocused))

        val afterTitle = delegate.onIntent(
            intent = EditorToolbarIntent.ToolClicked(EditorToolId.TITLE),
            state = initial,
            preservedBlocks = emptyList(),
        ).state
        assertEquals(initial, afterTitle)

        val afterBold = delegate.onIntent(
            intent = EditorToolbarIntent.ToolClicked(EditorToolId.BOLD),
            state = initial,
            preservedBlocks = emptyList(),
        ).state
        assertEquals(initial, afterBold)
    }

    @Test
    fun selectingHeadingMenuOptionAppliesHeadingLevelClosesMenuAndSyncsCorrelatedOption() {
        val focused = Paragraph(
            index = "p-1",
            data = "Section title",
            textFieldValue = TextFieldValue("Section title", TextRange(5)),
            headingLevel = 1,
            isFocused = true,
        )
        val opened = editorState(
            paragraphs = listOf(focused),
            expandedMenuToolId = EditorToolId.TITLE,
        )

        val afterH3 = delegate.onIntent(
            intent = EditorToolbarIntent.MenuOptionSelected(
                toolId = EditorToolId.TITLE,
                optionId = EditorMenuOptionId.Heading(3),
            ),
            state = opened,
            preservedBlocks = emptyList(),
        ).state

        assertFalse(afterH3.toolbar.isHeadingPickerVisible)
        assertEquals(3, afterH3.toolbar.activeHeadingLevel)
        assertEquals(3, afterH3.journalInfo.paragraph.first().headingLevel)
        val titleMenu = afterH3.toolbar.item(EditorToolId.TITLE) as EditorToolItem.Menu
        assertTrue(titleMenu.options.first { it.id == EditorMenuOptionId.Heading(3) }.isSelected)
        assertFalse(titleMenu.options.first { it.id == EditorMenuOptionId.Heading(1) }.isSelected)
    }

    @Test
    fun togglingInlineToolClosesOpenMenuAndHighlightsStyle() {
        val focused = Paragraph(
            index = "p-1",
            data = "Calm",
            textFieldValue = TextFieldValue("Calm", TextRange(0, 4)),
            headingLevel = null,
            isFocused = true,
        )
        val opened = editorState(
            paragraphs = listOf(focused),
            expandedMenuToolId = EditorToolId.TITLE,
        )

        val updated = delegate.onIntent(
            intent = EditorToolbarIntent.ToolClicked(EditorToolId.ITALIC),
            state = opened,
            preservedBlocks = emptyList(),
        ).state

        assertFalse(updated.toolbar.isHeadingPickerVisible)
        assertTrue(updated.toolbar.isToolSelected(EditorToolId.ITALIC))
        assertEquals(setOf(InlineTextStyle.ITALIC), updated.activeTypingStyles)
    }

    @Test
    fun dismissingMenuClosesExpansionAndIncrementsFocusRequestVersion() {
        val focused = Paragraph(
            index = "p-1",
            data = "Text",
            textFieldValue = TextFieldValue("Text", TextRange(4)),
            headingLevel = 2,
            isFocused = true,
        )
        val opened = editorState(
            paragraphs = listOf(focused),
            expandedMenuToolId = EditorToolId.TITLE,
        )

        val dismissed = delegate.onIntent(
            intent = EditorToolbarIntent.MenuDismissed(EditorToolId.TITLE),
            state = opened,
            preservedBlocks = emptyList(),
        ).state

        assertFalse(dismissed.toolbar.isHeadingPickerVisible)
        assertNull(dismissed.toolbar.expandedMenuToolId)
        assertEquals(2, dismissed.toolbar.activeHeadingLevel)
        assertEquals(opened.focusRequestVersion + 1, dismissed.focusRequestVersion)
    }
}
