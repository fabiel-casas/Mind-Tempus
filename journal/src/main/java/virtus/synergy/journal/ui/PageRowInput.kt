package virtus.synergy.journal.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.extensions.RowImeEditResult
import virtus.synergy.journal.extensions.RowSentinelCodec
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.repository.model.note.InlineStyleSpan

/**
 * Resolves the MindTempus typography scale for a journal block's heading hierarchy:
 * - `1` (H1): top-level section title (`headlineLarge`)
 * - `2` (H2): section heading (`headlineSmall`)
 * - `3` (H3): subsection heading (`titleMedium`)
 * - `null`: standard body text (`bodyLarge`)
 */
@Composable
internal fun headingLevelTextStyle(headingLevel: Int?): TextStyle = when (headingLevel) {
    1 -> MaterialTheme.typography.headlineLarge
    2 -> MaterialTheme.typography.headlineSmall
    3 -> MaterialTheme.typography.titleMedium
    else -> MaterialTheme.typography.bodyLarge
}

/**
 * Page row input represents an editable journal text block supporting H1/H2/H3 heading hierarchy,
 * inline rich-text spans, standard Enter newlines (single Enter = new line in body, double Enter =
 * new row, single Enter in Heading = new body row), and reliable cross-row Backspace merging.
 */
@Composable
fun PageRowInput(
    modifier: Modifier,
    isFocused: Boolean = false,
    isFirstRow: Boolean = false,
    focusRequestVersion: Long = 0L,
    headingLevel: Int? = null,
    textField: TextFieldValue,
    spans: List<InlineStyleSpan> = emptyList(),
    onParagraphTextChanged: (textField: TextFieldValue) -> Unit,
    onParagraphFocusChanged: (isFocused: Boolean) -> Unit,
    onBackspaceAtStart: () -> Unit = {},
) {
    val spacing = MindTempusTheme.spacing
    val topSpacing = when (headingLevel) {
        1 -> if (isFirstRow) spacing.xs else spacing.md
        2 -> if (isFirstRow) spacing.xs else spacing.sm
        3 -> spacing.xs
        else -> spacing.xxs
    }
    val bottomSpacing = when (headingLevel) {
        1 -> spacing.xs
        else -> spacing.xxs
    }

    val canMergeWithPrevious = !isFirstRow
    val focusRequester = remember { FocusRequester() }
    val visualTransformation = remember(spans, canMergeWithPrevious) {
        StyledSpanVisualTransformation(
            spans = spans,
            stripLeadingSentinel = canMergeWithPrevious,
        )
    }
    val imeValue = remember(textField, canMergeWithPrevious) {
        RowSentinelCodec.wrapForIme(
            logicalValue = textField,
            enableSentinel = canMergeWithPrevious,
        )
    }

    LaunchedEffect(isFocused, focusRequestVersion) {
        if (isFocused) {
            focusRequester.requestFocus()
        }
    }

    val textStyle = headingLevelTextStyle(headingLevel).copy(
        color = MaterialTheme.colorScheme.onBackground,
    )

    Box(
        modifier = modifier.padding(top = topSpacing, bottom = bottomSpacing),
    ) {
        BasicTextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focusState ->
                    onParagraphFocusChanged(focusState.isFocused)
                }
                .onPreviewKeyEvent { keyEvent ->
                    if (
                        canMergeWithPrevious &&
                        keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.Backspace &&
                        textField.selection == TextRange(0)
                    ) {
                        onBackspaceAtStart()
                        true
                    } else {
                        false
                    }
                },
            value = imeValue,
            onValueChange = { incoming ->
                when (
                    val result = RowSentinelCodec.decodeFromIme(
                        previousLogical = textField,
                        rawIncoming = incoming,
                        enableSentinel = canMergeWithPrevious,
                    )
                ) {
                    RowImeEditResult.BackspaceAtStart -> onBackspaceAtStart()
                    is RowImeEditResult.Updated -> onParagraphTextChanged(result.value)
                }
            },
            textStyle = textStyle,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default,
            ),
            visualTransformation = visualTransformation,
        )
    }
}

@MTComponentPreview
@Composable
private fun PageRowInputPreview() {
    val text = remember {
        Paragraph(
            data = "Quiet reflection on today.",
            headingLevel = 1,
            textFieldValue = TextFieldValue("Quiet reflection on today."),
        )
    }
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            PageRowInput(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MindTempusTheme.spacing.md),
                textField = text.textFieldValue,
                headingLevel = text.headingLevel,
                isFirstRow = true,
                isFocused = false,
                onParagraphTextChanged = {},
                onParagraphFocusChanged = {},
                onBackspaceAtStart = {},
            )
        }
    }
}
