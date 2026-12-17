package virtus.synergy.journal.screens.journal.details

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.core.mvi.MviEffect
import virtus.synergy.core.mvi.MviIntent
import virtus.synergy.core.mvi.MviState
import virtus.synergy.design_system.R
import java.util.UUID

data class JournalDetailsState(
    val journalInfo: JournalInfo = JournalInfo(),
    val paragraphTools: List<JournalParagraphToolsState> = journalTools,
) : MviState

sealed interface JournalDetailsIntent : MviIntent {
    data class LoadJournal(val journalId: String) : JournalDetailsIntent
    data class ParagraphTextChanged(
        val paragraph: Paragraph,
        val textField: TextFieldValue,
    ) : JournalDetailsIntent
    data class ParagraphFocusChanged(
        val paragraph: Paragraph,
        val cursorSelection: TextRange,
    ) : JournalDetailsIntent
    data class AddNewRow(val index: Int) : JournalDetailsIntent
    data class ToolActionSelected(val tool: JournalParagraphToolsState) : JournalDetailsIntent
    data object SaveClicked : JournalDetailsIntent
    data object BackClicked : JournalDetailsIntent
}

sealed interface JournalDetailsEffect : MviEffect {
    data object NavigateBack : JournalDetailsEffect
}

data class JournalInfo(
    val title: String = "",
    val paragraph: List<Paragraph> = emptyList(),
    val emoji: String = "",
    val emotionalIndex: Int? = null,
)

data class Paragraph(
    val index: String = UUID.randomUUID().toString(),
    val textFieldValue: TextFieldValue,
    val data: String,
    val isFocused: Boolean = false,
    val isTitle: Boolean = false,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isStrike: Boolean = false,
)

fun Paragraph.newTextFieldValue(textRange: TextRange?): TextFieldValue {
    return TextFieldValue(
        text = data,
        selection = textRange ?: TextRange(data.length),
    )
}

sealed class JournalParagraphTools(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
) {
    object Title : JournalParagraphTools(
        icon = R.drawable.ic_text_formatting_title,
        title = R.string.tools_text_formating_title,
    )

    object Bold : JournalParagraphTools(
        icon = R.drawable.ic_text_formatting_bold,
        title = R.string.tools_text_formating_bold,
    )

    object Italic : JournalParagraphTools(
        icon = R.drawable.ic_text_formatting_italic,
        title = R.string.tools_text_formating_italic,
    )

    object Underline : JournalParagraphTools(
        icon = R.drawable.ic_text_formatting_underline,
        title = R.string.tools_text_formating_underline,
    )

    object StrikeThrough : JournalParagraphTools(
        icon = R.drawable.ic_text_formatting_strikethrough,
        title = R.string.tools_text_formating_strikethrough,
    )
}

data class JournalParagraphToolsState(
    val type: JournalParagraphTools,
    val isSelected: Boolean = false,
    val isVisible: Boolean = true,
)

val journalTools = listOf(
    JournalParagraphToolsState(JournalParagraphTools.Title),
    JournalParagraphToolsState(JournalParagraphTools.Bold),
    JournalParagraphToolsState(JournalParagraphTools.Italic),
    JournalParagraphToolsState(JournalParagraphTools.Underline),
    JournalParagraphToolsState(JournalParagraphTools.StrikeThrough),
)
