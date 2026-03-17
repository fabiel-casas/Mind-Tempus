package virtus.synergy.journal.screens.journal.entries

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.theme.MindTempusTheme

// --- Contract Data (Provided by User) ---

enum class Emotion(val label: String) {
    AWFUL("Awful"), BAD("Bad"), MEH("Meh"), GOOD("Good"), GREAT("Great")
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
    val isRecording: Boolean = false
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
    val onBackClicked: () -> Unit = {}
)

// --- UI Implementation ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindLogScreen(
    state: MindLogState,
    actions: MindLogActions,
    modifier: Modifier = Modifier
) {
    // Handle Emotion Bottom Sheet
    if (state.isEmotionSheetVisible) {
        EmotionBottomSheet(
            selectedEmotion = state.selectedEmotion,
            onEmotionSelected = actions.onEmotionSelected,
            onDismiss = actions.onEmotionSheetDismissed
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { MindLogTopBar(actions) },
        bottomBar = { MindLogBottomTools(state, actions) }
    ) { innerPadding ->
        // UNIFIED LAZY COLUMN: Prevents nested scrolling issues between the RankList and the Block Editor
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // 1. Meta Section (Title & Emotion Trigger)
            item {
                MindLogMetaHeader(state, actions)
            }

            // 2. Ranked Focus Section
            if (state.rankedItems.isNotEmpty() || true) { // Optional: Hide if empty depending on UX
                item {
                    RankedFocusSection(state.rankedItems, actions)
                }
            }

            // 3. Block Editor (Notion-Style)
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
            }

            itemsIndexed(items = state.journalBlocks, key = { _, block -> block.id }) { _, block ->
                BlockEditorItem(
                    block = block,
                    actions = actions
                )
            }

            // Padding at the bottom for comfortable typing above the keyboard
            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}

@Composable
private fun MindLogMetaHeader(state: MindLogState, actions: MindLogActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Notion-style seamless Title input
        BasicTextField(
            value = state.title,
            onValueChange = actions.onTitleChanged,
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                if (state.title.isEmpty()) {
                    Text(
                        text = "Entry Title...",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
                innerTextField()
            },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable { actions.onEmotionSelectorClicked() }
                .padding(vertical = 4.dp, horizontal = 8.dp)
        ) {
            Icon(
                painter = painterResource(id = android.R.drawable.ic_menu_today), // Replace with Mood Icon
                contentDescription = "Emotion",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = state.selectedEmotion?.label ?: "Add Emotion",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RankedFocusSection(items: List<String>, actions: MindLogActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "RANKED FOCUS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.outline
        )

        items.forEachIndexed { index, itemText ->
            RankedFocusItem(
                number = (index + 1).toString().padStart(2, '0'),
                title = itemText,
                onDelete = { actions.onRankItemDeleted(index) }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable { actions.onRankItemAdded("New Focus Item") } // Hook up to actual input logic
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(id = android.R.drawable.ic_input_add),
                contentDescription = "Add Focus",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Add focus item",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RankedFocusItem(number: String, title: String, onDelete: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_delete),
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun BlockEditorItem(block: EntryBlock, actions: MindLogActions) {
    when (block) {
        is EntryBlock.Text -> {
            BasicTextField(
                value = block.text,
                onValueChange = { newText -> actions.onTextBlockContentChanged(block.id, newText) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (block.text.isEmpty()) {
                            Text(
                                text = "Start typing...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        is EntryBlock.VoiceNote -> {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_media_play),
                        contentDescription = "Play Voice Note",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .padding(8.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice Note",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (!block.transcription.isNullOrBlank()) {
                            Text(
                                text = block.transcription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = { actions.onBlockDeleted(block.id) }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = "Remove block",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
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
    TopAppBar(
        title = {
            Text(
                text = "Log Entry",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        navigationIcon = {
            IconButton(onClick = actions.onBackClicked) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_media_previous), // Replace w/ actual back icon
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            IconButton(
                onClick = actions.onSaveEntryClicked,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_save),
                    contentDescription = "Save",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
private fun MindLogBottomTools(state: MindLogState, actions: MindLogActions) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Text Formatting Dummy Icons
                IconTool(android.R.drawable.ic_menu_sort_by_size, "Format")
                IconTool(android.R.drawable.ic_menu_gallery, "Image")

                HorizontalDivider(
                    modifier = Modifier
                        .size(width = 1.dp, height = 24.dp)
                        .padding(horizontal = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Voice Recording Toggle
                IconButton(
                    onClick = actions.onToggleVoiceRecording,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (state.isRecording) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_btn_speak_now),
                        contentDescription = "Record Voice",
                        tint = if (state.isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun IconTool(resId: Int, desc: String) {
    IconButton(onClick = { /* Not in contract, design only */ }) {
        Icon(
            painter = painterResource(id = resId),
            contentDescription = desc,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmotionBottomSheet(
    selectedEmotion: Emotion?,
    onEmotionSelected: (Emotion) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "How are you feeling?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Emotion.values().forEach { emotion ->
                    val isSelected = selectedEmotion == emotion
                    val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onEmotionSelected(emotion) }
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            // Dummy icon representation
                            Text(emotion.label.first().toString(), color = color, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = emotion.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = color
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@PreviewLightDark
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
                "Sync with the design team"
            ),
            journalBlocks = listOf(
                EntryBlock.Text(
                    id = "block_1",
                    text = "Today was incredibly productive. We finally nailed the layout for the continuous block editor."
                ),
                EntryBlock.VoiceNote(
                    id = "block_2",
                    localFilePath = "/storage/emulated/0/dummy_audio.m4a",
                    transcription = "Note to self: make sure we handle the microphone permissions gracefully before starting the recording service."
                ),
                EntryBlock.Text(
                    id = "block_3",
                    text = "I'll tackle the offline-first caching layer first thing tomorrow."
                )
            ),
            hasMicPermission = true,
            isRecording = false
        )

        MindLogScreen(
            state = mockState,
            actions = MindLogActions() // Relies on the default empty lambdas defined in the data class
        )
    }
}