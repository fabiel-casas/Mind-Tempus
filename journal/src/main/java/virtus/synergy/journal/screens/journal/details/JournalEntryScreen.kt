package virtus.synergy.journal.screens.journal.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.mandatorySystemGesturesPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.analytics.ui.flowTag
import virtus.synergy.analytics.ui.screenTag
import virtus.synergy.analytics.ui.trackOnDisplay
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.NavigationTopAppBar
import virtus.synergy.design_system.components.atoms.MTIconButton
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.ui.PageRowInput
import virtus.synergy.journal.ui.TextEditorTools

@Composable
fun JournalEntryScreen(
    viewModel: JournalDetailsViewModel = koinViewModel(),
    onBackAction: () -> Unit,
    journalId: String,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(journalId) {
        viewModel.onIntent(JournalDetailsIntent.LoadJournal(journalId = journalId))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                JournalDetailsEffect.NavigateBack -> onBackAction()
            }
        }
    }

    JournalEntryScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalEntryScreenContent(
    state: JournalDetailsState,
    onIntent: (JournalDetailsIntent) -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .mandatorySystemGesturesPadding()
            .flowTag("journal")
            .screenTag("createJournalEntry")
            .trackOnDisplay(),
        topBar = {
            NavigationTopAppBar(
                modifier = Modifier.elementTag("topBar"),
                title = state.journalInfo.emoji,
                onBackAction = { onIntent(JournalDetailsIntent.BackClicked) },
                actions = {
                    MTIconButton(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(id = R.string.emotional_status_save),
                        onClick = { onIntent(JournalDetailsIntent.SaveClicked) },
                        modifier = Modifier.elementTag("save"),
                    )
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    JournalPage(
                        modifier = Modifier,
                        paragraphs = state.journalInfo.paragraph,
                        onJournalEntryTextChanged = { paragraph, textField ->
                            onIntent(JournalDetailsIntent.ParagraphTextChanged(paragraph, textField))
                        },
                        onParagraphFocusChanged = { paragraph, cursorSelection, isFocused ->
                            onIntent(
                                JournalDetailsIntent.ParagraphFocusChanged(
                                    paragraph = paragraph,
                                    cursorSelection = cursorSelection,
                                    isFocused = isFocused,
                                )
                            )
                        },
                        onNewRowAdded = { index ->
                            onIntent(JournalDetailsIntent.AddNewRow(index))
                        },
                    )
                }
                TextEditorTools(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding(),
                    journalToolsState = state.paragraphTools,
                    activeHeadingLevel = state.activeHeadingLevel,
                    isHeadingPickerVisible = state.isHeadingPickerVisible,
                    onToolAction = { tool ->
                        onIntent(JournalDetailsIntent.ToolActionSelected(tool))
                    },
                    onHeadingLevelSelected = { level ->
                        onIntent(JournalDetailsIntent.HeadingLevelSelected(level))
                    },
                    onDismissHeadingPicker = {
                        onIntent(JournalDetailsIntent.HeadingPickerDismissed)
                    },
                )
            }
        },
    )
}

@Composable
fun JournalPage(
    modifier: Modifier = Modifier,
    paragraphs: List<Paragraph>,
    onJournalEntryTextChanged: (paragraph: Paragraph, textField: TextFieldValue) -> Unit,
    onParagraphFocusChanged: (paragraph: Paragraph, cursorSelection: TextRange, isFocused: Boolean) -> Unit,
    onNewRowAdded: (index: Int) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = MindTempusTheme.spacing.sm),
    ) {
        itemsIndexed(paragraphs, key = { _, item -> item.index }) { index, paragraph ->
            PageRowInput(
                modifier = Modifier.fillMaxWidth(),
                headingLevel = paragraph.headingLevel,
                isFocused = paragraph.isFocused,
                textField = paragraph.textFieldValue,
                spans = paragraph.spans,
                onParagraphTextChanged = {
                    onJournalEntryTextChanged(paragraph, it)
                },
                onParagraphFocusChanged = { isFocused ->
                    onParagraphFocusChanged(
                        paragraph,
                        paragraph.textFieldValue.selection,
                        isFocused,
                    )
                },
                onAddNewRow = {
                    onNewRowAdded(index)
                },
            )
        }
    }
}

@MTComponentPreview
@Composable
private fun JournalContentPreview() {
    MindTempusTheme {
        JournalEntryScreenContent(
            state = JournalDetailsState(
                journalInfo = JournalInfo(
                    title = "Title",
                    paragraph = listOf(
                        Paragraph(
                            headingLevel = 1,
                            data = "Title",
                            textFieldValue = TextFieldValue("Title"),
                        ),
                        Paragraph(
                            headingLevel = 2,
                            data = "Section",
                            textFieldValue = TextFieldValue("Section"),
                        ),
                        Paragraph(
                            headingLevel = 3,
                            data = "Subsection",
                            textFieldValue = TextFieldValue("Subsection"),
                        ),
                        Paragraph(
                            data = "Body",
                            textFieldValue = TextFieldValue("Body"),
                        ),
                    ),
                    emoji = "\uD83D\uDE0A",
                    emotionalIndex = 5,
                ),
            ),
            onIntent = {},
        )
    }
}
