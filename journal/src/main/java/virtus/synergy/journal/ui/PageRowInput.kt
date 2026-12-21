package virtus.synergy.journal.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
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
 * inline rich-text spans, and creating new rows via Enter.
 */
@Composable
fun PageRowInput(
    modifier: Modifier,
    isFocused: Boolean = false,
    headingLevel: Int? = null,
    textField: TextFieldValue,
    spans: List<InlineStyleSpan> = emptyList(),
    onParagraphTextChanged: (textField: TextFieldValue) -> Unit,
    onParagraphFocusChanged: (isFocused: Boolean) -> Unit,
    onAddNewRow: () -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    val topSpacing = when (headingLevel) {
        1 -> spacing.sm
        2 -> spacing.xs
        else -> 0.dp
    }
    Row(
        modifier = modifier.padding(top = topSpacing),
    ) {
        val focusRequester = remember { FocusRequester() }
        val visualTransformation = remember(spans) {
            StyledSpanVisualTransformation(spans = spans)
        }
        LaunchedEffect(isFocused) {
            if (isFocused) {
                focusRequester.requestFocus()
            }
        }
        val textStyle = headingLevelTextStyle(headingLevel)
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focusState ->
                    onParagraphFocusChanged(focusState.isFocused)
                },
            value = textField,
            onValueChange = { newTextField ->
                onParagraphTextChanged(newTextField)
            },
            placeholder = {},
            textStyle = textStyle,
            colors = TextFieldDefaults.paragraphInputColors(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Go,
            ),
            visualTransformation = visualTransformation,
            keyboardActions = KeyboardActions(
                onGo = {
                    onAddNewRow()
                },
            ),
        )
    }
}

@Composable
private fun TextFieldDefaults.paragraphInputColors() = colors(
    focusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    errorContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
)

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
                modifier = Modifier.fillMaxWidth(),
                textField = text.textFieldValue,
                headingLevel = text.headingLevel,
                isFocused = false,
                onParagraphTextChanged = {},
                onParagraphFocusChanged = {},
                onAddNewRow = {},
            )
        }
    }
}
