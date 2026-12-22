package virtus.synergy.journal.domain.mapper

import virtus.synergy.journal.screens.journal.details.JournalParagraphTools
import virtus.synergy.journal.screens.journal.details.JournalParagraphToolsState
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * Maps the active block's heading level and resolved inline text styles onto the toolbar's
 * [JournalParagraphToolsState] selection flags.
 */
class JournalToolsStateMapper {

    fun map(
        tools: List<JournalParagraphToolsState>,
        headingLevel: Int?,
        activeStyles: Set<InlineTextStyle>,
    ): List<JournalParagraphToolsState> = tools.map { tool ->
        when (tool.type) {
            JournalParagraphTools.Title -> tool.copy(isSelected = headingLevel != null)
            JournalParagraphTools.Bold -> tool.copy(isSelected = InlineTextStyle.BOLD in activeStyles)
            JournalParagraphTools.Italic -> tool.copy(isSelected = InlineTextStyle.ITALIC in activeStyles)
            JournalParagraphTools.Underline -> tool.copy(isSelected = InlineTextStyle.UNDERLINE in activeStyles)
            JournalParagraphTools.StrikeThrough -> tool.copy(isSelected = InlineTextStyle.STRIKETHROUGH in activeStyles)
        }
    }
}
