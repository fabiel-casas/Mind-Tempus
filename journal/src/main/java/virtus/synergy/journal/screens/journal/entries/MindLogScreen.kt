package virtus.synergy.journal.screens.journal.entries

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.components.NavigationTopAppBar
import virtus.synergy.design_system.components.atoms.MTAssistChip
import virtus.synergy.design_system.components.atoms.MTBadge
import virtus.synergy.design_system.components.atoms.MTBadgeTone
import virtus.synergy.design_system.components.atoms.MTButton
import virtus.synergy.design_system.components.atoms.MTButtonStyle
import virtus.synergy.design_system.components.atoms.MTCard
import virtus.synergy.design_system.components.atoms.MTCardStyle
import virtus.synergy.design_system.components.atoms.MTDivider
import virtus.synergy.design_system.components.atoms.MTIconButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

enum class Emotion(val label: String, val level: Int) {
    AWFUL("Awful", 1),
    BAD("Bad", 2),
    MEH("Meh", 3),
    GOOD("Good", 4),
    GREAT("Great", 5),
}

sealed interface EntryBlock {
    val id: String
    data class Text(override val id: String, val text: String) : EntryBlock
    data class VoiceNote(override val id: String, val localFilePath: String, val transcription: String?) : EntryBlock
}

data class MindLogState(
    val title: String = "",
    val selectedEmotion: Emotion? = null,
    val isEmotionSheetVisible: Boolean = false,
    val rankedItems: List<String> = emptyList(),
    val journalBlocks: List<EntryBlock> = listOf(EntryBlock.Text(id = "initial_text", text = "")),
    val hasMicPermission: Boolean = false,
    val isRecording: Boolean = false,
)

data class MindLogActions(
    val onTitleChanged: (newTitle: String) -> Unit = {},
    val onEmotionSelectorClicked: () -> Unit = {},
    val onEmotionSelected: (emotion: Emotion) -> Unit = {},
    val onEmotionSheetDismissed: () -> Unit = {},
    val onRankItemMoved: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    val onRankItemAdded: (item: String) -> Unit = {},
    val onRankItemDeleted: (index: Int) -> Unit = {},
    val onTextBlockContentChanged: (blockId: String, newText: String) -> Unit = { _, _ -> },
    val onBlockDeleted: (blockId: String) -> Unit = {},
    val onMicPermissionResult: (isGranted: Boolean) -> Unit = {},
    val onToggleVoiceRecording: () -> Unit = {},
    val onAddVoiceNoteBlock: (voiceNote: EntryBlock.VoiceNote) -> Unit = {},
    val onSaveEntryClicked: () -> Unit = {},
    val onBackClicked: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindLogScreen(
    state: MindLogState,
    actions: MindLogActions,
    modifier: Modifier = Modifier,
) {
    val spacing = MindTempusTheme.spacing

    if (state.isEmotionSheetVisible) {
        EmotionBottomSheet(
            selectedEmotion = state.selectedEmotion,
            onEmotionSelected = actions.onEmotionSelected,
            onDismiss = actions.onEmotionSheetDismissed,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { MindLogTopBar(actions) },
        bottomBar = { MindLogBottomTools(state, actions) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            item {
                MindLogMetaHeader(state, actions)
            }

            item {
                RankedFocusSection(state.rankedItems, actions)
            }

            item {
                MTDivider(modifier = Modifier.padding(vertical = spacing.sm))
            }

            itemsIndexed(items = state.journalBlocks, key = { _, block -> block.id }) { _, block ->
                BlockEditorItem(
                    block = block,
                    actions = actions,
                )
            }

            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}

@Composable
private fun MindLogMetaHeader(state: MindLogState, actions: MindLogActions) {
    val spacing = MindTempusTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        BasicTextField(
            value = state.title,
            onValueChange = actions.onTitleChanged,
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                if (state.title.isEmpty()) {
                    Text(
                        text = "Entry Title...",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        fontWeight = FontWeight.Bold,
                    )
                }
                innerTextField()
            },
            modifier = Modifier.fillMaxWidth(),
        )

        MTAssistChip(
            label = state.selectedEmotion?.label ?: "Add Emotion",
            onClick = actions.onEmotionSelectorClicked,
        )
    }
}

@Composable
private fun RankedFocusSection(items: List<String>, actions: MindLogActions) {
    val spacing = MindTempusTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            text = "RANKED FOCUS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        items.forEachIndexed { index, itemText ->
            RankedFocusItem(
                number = (index + 1).toString().padStart(2, '0'),
                title = itemText,
                onDelete = { actions.onRankItemDeleted(index) },
            )
        }

        MTButton(
            text = "Add focus item",
            onClick = { actions.onRankItemAdded("New Focus Item") },
            style = MTButtonStyle.Text,
            leadingIcon = Icons.Default.Add,
        )
    }
}

@Composable
private fun RankedFocusItem(number: String, title: String, onDelete: () -> Unit) {
    val spacing = MindTempusTheme.spacing
    MTCard(
        style = MTCardStyle.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            MTBadge(
                text = number,
                tone = MTBadgeTone.Neutral,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            MTIconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_delete),
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BlockEditorItem(block: EntryBlock, actions: MindLogActions) {
    val spacing = MindTempusTheme.spacing
    when (block) {
        is EntryBlock.Text -> {
            BasicTextField(
                value = block.text,
                onValueChange = { newText -> actions.onTextBlockContentChanged(block.id, newText) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (block.text.isEmpty()) {
                            Text(
                                text = "Start typing...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is EntryBlock.VoiceNote -> {
            MTCard(
                style = MTCardStyle.Tonal,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_media_play),
                        contentDescription = "Play Voice Note",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(spacing.sm),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice Note",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!block.transcription.isNullOrBlank()) {
                            Text(
                                text = block.transcription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    MTIconButton(onClick = { actions.onBlockDeleted(block.id) }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = "Remove block",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MindLogTopBar(actions: MindLogActions) {
    NavigationTopAppBar(
        title = "Log Entry",
        onBackAction = actions.onBackClicked,
        actions = {
            MTIconButton(
                imageVector = Icons.Default.Check,
                contentDescription = "Save",
                onClick = actions.onSaveEntryClicked,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
    )
}

@Composable
private fun MindLogBottomTools(state: MindLogState, actions: MindLogActions) {
    val spacing = MindTempusTheme.spacing
    MTSurface(tone = MTSurfaceTone.Low) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTool(android.R.drawable.ic_menu_sort_by_size, "Format")
                IconTool(android.R.drawable.ic_menu_gallery, "Image")

                MTIconButton(
                    onClick = actions.onToggleVoiceRecording,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (state.isRecording) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ),
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_btn_speak_now),
                        contentDescription = "Record Voice",
                        tint = if (state.isRecording) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun IconTool(resId: Int, desc: String) {
    MTIconButton(onClick = {}) {
        Icon(
            painter = painterResource(id = resId),
            contentDescription = desc,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmotionBottomSheet(
    selectedEmotion: Emotion?,
    onEmotionSelected: (Emotion) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val spacing = MindTempusTheme.spacing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Text(
                text = "How are you feeling?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Emotion.entries.forEach { emotion ->
                    val isSelected = selectedEmotion == emotion
                    val pair = MindTempusTheme.emotionColors.forLevel(emotion.level)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onEmotionSelected(emotion) }
                            .padding(spacing.sm),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(spacing.minTouchTarget)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) pair.container else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = emotion.label.first().toString(),
                                color = if (isSelected) pair.onContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(spacing.sm))
                        Text(
                            text = emotion.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.lg))
        }
    }
}

@MTComponentPreview
@Composable
private fun MindLogScreenPreview() {
    MindTempusTheme {
        val mockState = MindLogState(
            title = "Architecting the new UI",
            selectedEmotion = Emotion.GREAT,
            isEmotionSheetVisible = false,
            rankedItems = listOf(
                "Refactor the block editor components",
                "Review the latest pull requests",
                "Sync with the design team",
            ),
            journalBlocks = listOf(
                EntryBlock.Text(
                    id = "block_1",
                    text = "Today was incredibly productive. We finally nailed the layout for the continuous block editor.",
                ),
                EntryBlock.VoiceNote(
                    id = "block_2",
                    localFilePath = "/storage/emulated/0/dummy_audio.m4a",
                    transcription = "Note to self: make sure we handle the microphone permissions gracefully before starting the recording service.",
                ),
                EntryBlock.Text(
                    id = "block_3",
                    text = "I'll tackle the offline-first caching layer first thing tomorrow.",
                ),
            ),
            hasMicPermission = true,
            isRecording = false,
        )

        MindLogScreen(
            state = mockState,
            actions = MindLogActions(),
        )
    }
}
