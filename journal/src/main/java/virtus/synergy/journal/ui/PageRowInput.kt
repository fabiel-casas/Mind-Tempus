package virtus.synergy.journal.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.repository.model.note.InlineStyleSpan

/**
 * Page row input is a composable that represents a row of text input. It is used to display a paragraph
 * and allows the user to edit the text. It supports formatting options like bold and italic, and
 * supports adding new rows by pressing the enter key. This paragraph also supports Title formatting.
 */
@Composable
fun PageRowInput(
    modifier: Modifier,
    isFocused: Boolean = false,
    isTitle: Boolean = false,
    textField: TextFieldValue,
    spans: List<InlineStyleSpan> = emptyList(),
    onParagraphTextChanged: (textField: TextFieldValue) -> Unit,
    onParagraphFocusChanged: (isFocused: Boolean) -> Unit,
    onAddNewRow: () -> Unit,
) {
    Row(
        modifier = modifier,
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
        val textStyle = if (isTitle) {
            MaterialTheme.typography.titleLarge
        } else {
            MaterialTheme.typography.bodyLarge
        }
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
            textFieldValue = TextFieldValue("Quiet reflection on today."),
        )
    }
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            PageRowInput(
                modifier = Modifier.fillMaxWidth(),
                textField = text.textFieldValue,
                isTitle = false,
                isFocused = false,
                onParagraphTextChanged = {},
                onParagraphFocusChanged = {},
                onAddNewRow = {},
            )
        }
    }
}
