package virtus.synergy.timeline

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.mandatorySystemGesturesPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.analytics.ui.flowTag
import virtus.synergy.analytics.ui.screenTag
import virtus.synergy.analytics.ui.trackOnDisplay
import virtus.synergy.analytics.ui.trackableClick
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.HeaderTopAppBar
import virtus.synergy.design_system.components.MTFloatingActionButton
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.design_system.theme.getCardElevation
import virtus.synergy.repository.model.EmotionCatalog

@Composable
fun TimelineScreen(
    viewModel: TimelineViewModel = koinViewModel(),
    navigateToCreateEntry: () -> Unit,
    navigateToSetting: () -> Unit,
    navigateToJournal: (journalId: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TimelineEffect.NavigateToCreateEntry -> navigateToCreateEntry()
                TimelineEffect.NavigateToSettings -> navigateToSetting()
                is TimelineEffect.NavigateToEntry -> navigateToJournal(effect.journalId)
            }
        }
    }

    TimelineContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun TimelineContent(
    state: TimelineState,
    onIntent: (TimelineIntent) -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .mandatorySystemGesturesPadding()
            .flowTag("journal")
            .screenTag("journal_list")
            .elementTag("journalListScreen")
            .trackOnDisplay(),
        floatingActionButton = {
            FloatingButtons(
                onCreateEntryClick = { onIntent(TimelineIntent.CreateEntryClicked) }
            )
        },
        topBar = {
            HeaderTopAppBar(
                title = stringResource(id = R.string.mindTempus_journal_title),
                actions = {
                    IconButton(
                        onClick = { onIntent(TimelineIntent.SettingsClicked) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(id = R.string.mind_tempus_settings)
                        )
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = MutableWindowInsets()
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding)
        ) {
            LazyColumn {
                state.groupedEntries.forEach { (monthName, itemsInMonth) ->
                    stickyHeader(key = monthName) {
                        SectionItem(monthName)
                    }
                    items(items = itemsInMonth, key = { it.id }) { item ->
                        JournalEntryItem(
                            journalItem = item,
                            onJournalEntryClick = {
                                onIntent(TimelineIntent.EntryClicked(item.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionItem(monthName: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            text = monthName,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun JournalEntryItem(
    journalItem: JournalItemUi,
    onJournalEntryClick: (JournalItemUi) -> Unit,
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .elementTag("journalEntryCard")
            .trackableClick { onJournalEntryClick(journalItem) },
        shape = MaterialTheme.shapes.medium,
        elevation = getCardElevation(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = journalItem.emotion,
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = journalItem.dayOfTheWeek,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = journalItem.time,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Text(
                    text = journalItem.description,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun FloatingButtons(
    onCreateEntryClick: () -> Unit
) {
    MTFloatingActionButton(
        modifier = Modifier.elementTag("addNewEntry"),
        onClick = onCreateEntryClick,
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.mind_tempus_add_new)
        )
    }
}

@PreviewScreenSizes
@Composable
private fun TimelineContentPreview() {
    MindTempusTheme {
        TimelineContent(
            state = TimelineState(
                isLoading = false,
                groupedEntries = mapOf(
                    "April" to listOf(
                        JournalItemUi(
                            id = "preview-1",
                            emotion = EmotionCatalog.defaultEmojiForLevel(4),
                            dayOfTheWeek = "Mon",
                            time = "09:30",
                            monthYear = "April",
                            description = "Quiet morning reflection"
                        )
                    )
                )
            ),
            onIntent = {},
        )
    }
}
