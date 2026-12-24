package virtus.synergy.journal.editor.toolbar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.atoms.MTBadgeTone
import virtus.synergy.design_system.text.UiText
import virtus.synergy.repository.model.note.InlineTextStyle

class EditorToolbarStateMapperTest {

    private val mapper = EditorToolbarStateMapper()

    @Test
    fun mapBuildsExpectedOrderAndViewTypesForAllTools() {
        val state = mapper.map(
            headingLevel = null,
            activeStyles = emptySet(),
            expandedMenuToolId = null,
        )

        assertEquals(
            listOf(
                EditorToolId.TITLE,
                EditorToolId.BOLD,
                EditorToolId.ITALIC,
                EditorToolId.UNDERLINE,
                EditorToolId.STRIKETHROUGH,
            ),
            state.items.map { it.id },
        )
        assertTrue(state.items[0] is EditorToolItem.Menu)
        assertTrue(state.items.drop(1).all { it is EditorToolItem.Toggle })
        assertEquals(
            listOf("title", "bold", "italic", "underline", "strikethrough"),
            state.items.map { it.analyticsTag },
        )
        assertEquals(
            UiText.resource(R.string.tools_text_formating_bold),
            state.item(EditorToolId.BOLD)?.contentDescription,
        )
    }

    @Test
    fun titleMenuCorrelatesHeadingOptionsWithUiTextBadgesDividersStylesAndSelection() {
        val state = mapper.map(
            headingLevel = 2,
            activeStyles = setOf(InlineTextStyle.BOLD, InlineTextStyle.UNDERLINE),
            expandedMenuToolId = EditorToolId.TITLE,
        )

        val titleItem = state.item(EditorToolId.TITLE) as EditorToolItem.Menu
        assertTrue(titleItem.isSelected)
        assertTrue(titleItem.isChecked)
        assertTrue(titleItem.isExpanded)
        assertEquals(
            UiText.combined(
                UiText.resource(R.string.tools_text_formating_title),
                UiText.resource(R.string.tools_heading_h2),
                separator = ", ",
            ),
            titleItem.contentDescription,
        )

        assertEquals(4, titleItem.options.size)

        val h1 = titleItem.options[0]
        assertEquals(EditorMenuOptionId.Heading(1), h1.id)
        assertEquals(UiText.resource(R.string.tools_heading_h1), h1.label)
        assertEquals(UiText.resource(R.string.tools_heading_badge_h1), h1.badge)
        assertEquals(MTBadgeTone.Neutral, h1.badgeTone)
        assertEquals(EditorMenuTextStyle.HEADING_1, h1.textStyle)
        assertFalse(h1.isSelected)
        assertEquals(UiText.resource(R.string.tools_heading_selected), h1.selectedContentDescription)
        assertFalse(h1.hasDividerBefore)
        assertEquals("headingH1", h1.analyticsTag)

        val h2 = titleItem.options[1]
        assertEquals(EditorMenuOptionId.Heading(2), h2.id)
        assertEquals(UiText.resource(R.string.tools_heading_h2), h2.label)
        assertEquals(UiText.resource(R.string.tools_heading_badge_h2), h2.badge)
        assertEquals(MTBadgeTone.Primary, h2.badgeTone)
        assertEquals(EditorMenuTextStyle.HEADING_2, h2.textStyle)
        assertTrue(h2.isSelected)
        assertFalse(h2.hasDividerBefore)
        assertEquals("headingH2", h2.analyticsTag)

        val h3 = titleItem.options[2]
        assertEquals(EditorMenuOptionId.Heading(3), h3.id)
        assertEquals(UiText.resource(R.string.tools_heading_h3), h3.label)
        assertEquals(UiText.resource(R.string.tools_heading_badge_h3), h3.badge)
        assertEquals(MTBadgeTone.Neutral, h3.badgeTone)
        assertEquals(EditorMenuTextStyle.HEADING_3, h3.textStyle)
        assertFalse(h3.isSelected)
        assertFalse(h3.hasDividerBefore)
        assertEquals("headingH3", h3.analyticsTag)

        val body = titleItem.options[3]
        assertEquals(EditorMenuOptionId.Heading(null), body.id)
        assertEquals(UiText.resource(R.string.tools_heading_body), body.label)
        assertNull(body.badge)
        assertEquals(MTBadgeTone.Neutral, body.badgeTone)
        assertEquals(EditorMenuTextStyle.BODY, body.textStyle)
        assertFalse(body.isSelected)
        assertTrue(body.hasDividerBefore)
        assertEquals("headingBody", body.analyticsTag)

        assertTrue(state.isToolSelected(EditorToolId.BOLD))
        assertFalse(state.isToolSelected(EditorToolId.ITALIC))
        assertTrue(state.isToolSelected(EditorToolId.UNDERLINE))
        assertFalse(state.isToolSelected(EditorToolId.STRIKETHROUGH))
    }

    @Test
    fun bodyLevelSelectsNormalTextOptionAndUsesBaseTitleDescription() {
        val collapsed = mapper.map(
            headingLevel = null,
            activeStyles = emptySet(),
            expandedMenuToolId = null,
        )
        val collapsedTitle = collapsed.item(EditorToolId.TITLE) as EditorToolItem.Menu
        assertFalse(collapsedTitle.isSelected)
        assertFalse(collapsedTitle.isChecked)
        assertFalse(collapsedTitle.isExpanded)
        assertEquals(
            UiText.resource(R.string.tools_text_formating_title),
            collapsedTitle.contentDescription,
        )
        assertTrue(collapsedTitle.options.last().isSelected)
        assertTrue(collapsed.items.none { it.isSelected })

        val expanded = mapper.map(
            headingLevel = null,
            activeStyles = emptySet(),
            expandedMenuToolId = EditorToolId.TITLE,
        )
        val expandedTitle = expanded.item(EditorToolId.TITLE) as EditorToolItem.Menu
        assertFalse(expandedTitle.isSelected)
        assertTrue(expandedTitle.isChecked)
        assertTrue(expandedTitle.isExpanded)
        assertEquals(
            UiText.resource(R.string.tools_text_formating_title),
            expandedTitle.contentDescription,
        )
    }
}
