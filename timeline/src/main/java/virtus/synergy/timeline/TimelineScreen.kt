package virtus.synergy.timeline

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.analytics.ui.flowTag
import virtus.synergy.analytics.ui.screenTag
import virtus.synergy.analytics.ui.trackOnDisplay
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.HeaderTopAppBar
import virtus.synergy.design_system.components.atoms.MTCard
import virtus.synergy.design_system.components.atoms.MTCardStyle
import virtus.synergy.design_system.components.atoms.MTEmojiBadge
import virtus.synergy.design_system.components.atoms.MTFloatingActionButton
import virtus.synergy.design_system.components.atoms.MTIconButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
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
    val spacing = MindTempusTheme.spacing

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
                    MTIconButton(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(id = R.string.mind_tempus_settings),
                        onClick = { onIntent(TimelineIntent.SettingsClicked) },
                        modifier = Modifier.elementTag("settingsButton"),
                    )
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = MutableWindowInsets(),
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                contentPadding = PaddingValues(bottom = spacing.xl),
            ) {
                state.groupedEntries.forEach { (monthName, itemsInMonth) ->
                    stickyHeader(key = monthName) {
                        SectionItem(monthName)
                    }
                    items(items = itemsInMonth, key = { it.id }) { item ->
                        JournalEntryItem(
                            journalItem = item,
                            onJournalEntryClick = {
                                onIntent(TimelineIntent.EntryClicked(item.id))
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionItem(monthName: String) {
    val spacing = MindTempusTheme.spacing
    MTSurface(
        modifier = Modifier.fillMaxWidth(),
        tone = MTSurfaceTone.PrimaryContainer,
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.xs),
            text = monthName,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun JournalEntryItem(
    journalItem: JournalItemUi,
    onJournalEntryClick: (JournalItemUi) -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    MTCard(
        onClick = { onJournalEntryClick(journalItem) },
        modifier = Modifier
            .padding(horizontal = spacing.md, vertical = spacing.xs)
            .fillMaxWidth()
            .elementTag("journalEntryCard"),
        style = MTCardStyle.Tonal,
        contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MTEmojiBadge(
                emoji = journalItem.emotion,
                emotionalLevel = journalItem.emotionalLevel,
                contentDescription = stringResource(id = R.string.emotional_status_title),
            )
            Spacer(modifier = Modifier.width(spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = journalItem.dayOfTheWeek,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = journalItem.time,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (journalItem.description.isNotBlank()) {
                    Text(
                        text = journalItem.description,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingButtons(
    onCreateEntryClick: () -> Unit,
) {
    MTFloatingActionButton(
        modifier = Modifier.elementTag("addNewEntry"),
        onClick = onCreateEntryClick,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.mind_tempus_add_new),
        )
    }
}

@MTComponentPreview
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
                            emotionalLevel = 4,
                            dayOfTheWeek = "Mon",
                            time = "09:30",
                            monthYear = "April",
                            description = "Quiet morning reflection",
                        ),
                        JournalItemUi(
                            id = "preview-2",
                            emotion = EmotionCatalog.defaultEmojiForLevel(2),
                            emotionalLevel = 2,
                            dayOfTheWeek = "Sun",
                            time = "21:15",
                            monthYear = "April",
                            description = "Felt a bit tired after a busy week",
                        ),
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
