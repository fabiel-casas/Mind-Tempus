package virtus.synergy.journal.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.core.mvi.MviEffect
import virtus.synergy.core.mvi.MviIntent
import virtus.synergy.core.mvi.MviState
import virtus.synergy.journal.editor.toolbar.EditorToolbarIntent
import virtus.synergy.journal.editor.toolbar.EditorToolbarState
import virtus.synergy.repository.model.note.InlineStyleSpan
import virtus.synergy.repository.model.note.InlineTextStyle
import java.util.UUID

data class JournalDetailsState(
    val journalInfo: JournalInfo = JournalInfo(),
    val toolbar: EditorToolbarState = EditorToolbarState(),
    val activeTypingStyles: Set<InlineTextStyle> = emptySet(),
    val focusRequestVersion: Long = 0L,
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
        val isFocused: Boolean = true,
    ) : JournalDetailsIntent
    data class BackspaceAtStart(val paragraphId: String) : JournalDetailsIntent
    data class AddNewRow(val index: Int) : JournalDetailsIntent
    data object FocusLastParagraph : JournalDetailsIntent
    data class Toolbar(val intent: EditorToolbarIntent) : JournalDetailsIntent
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
    val textFieldValue: TextFieldValue = TextFieldValue(""),
    val data: String = "",
    val spans: List<InlineStyleSpan> = emptyList(),
    val isFocused: Boolean = false,
    val headingLevel: Int? = null,
) {
    val isTitle: Boolean get() = headingLevel != null
}

fun Paragraph.newTextFieldValue(textRange: TextRange?): TextFieldValue {
    val safeSelection = textRange?.let {
        TextRange(
            start = it.start.coerceIn(0, data.length),
            end = it.end.coerceIn(0, data.length),
        )
    } ?: TextRange(data.length)
    return TextFieldValue(
        text = data,
        selection = safeSelection,
    )
}
