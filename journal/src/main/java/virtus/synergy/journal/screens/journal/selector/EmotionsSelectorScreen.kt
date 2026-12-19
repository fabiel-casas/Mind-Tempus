package virtus.synergy.journal.screens.journal.selector

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGesturesPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.analytics.ui.flowTag
import virtus.synergy.analytics.ui.screenTag
import virtus.synergy.analytics.ui.trackOnDisplay
import virtus.synergy.analytics.ui.trackableClick
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.NavigationTopAppBar
import virtus.synergy.design_system.components.atoms.MTCard
import virtus.synergy.design_system.components.atoms.MTCardStyle
import virtus.synergy.design_system.components.atoms.MTEmojiBadge
import virtus.synergy.design_system.components.atoms.MTEmojiBadgeSize
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

@Composable
fun EmotionsSelectorScreen(
    viewModel: EmotionsSelectorViewModel = koinViewModel(),
    onBackAction: () -> Unit,
    onNavigateToJournal: (journalId: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                EmotionsSelectorEffect.NavigateBack -> onBackAction()
                is EmotionsSelectorEffect.NavigateToJournal -> onNavigateToJournal(effect.journalId)
            }
        }
    }

    EmotionsSelectorContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmotionsSelectorContent(
    state: EmotionsSelectorState,
    onIntent: (EmotionsSelectorIntent) -> Unit,
) {
    val spacing = MindTempusTheme.spacing

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .mandatorySystemGesturesPadding()
            .flowTag("journal")
            .screenTag("emotionalLevel")
            .elementTag("emotionalLevelScreen")
            .trackOnDisplay(),
        topBar = {
            NavigationTopAppBar(
                title = "",
                onBackAction = { onIntent(EmotionsSelectorIntent.BackClicked) },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .padding(spacing.md),
        ) {
            Spacer(modifier = Modifier.height(spacing.xl))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.emotionSelector_text_what_is_your_emotional_level),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            val slideValue = remember(state.emotionalLevel) {
                mutableFloatStateOf(state.emotionalLevel)
            }
            val interactionSource: MutableInteractionSource =
                remember { MutableInteractionSource() }
            Slider(
                value = slideValue.floatValue,
                onValueChange = {
                    slideValue.floatValue = it
                },
                valueRange = 1f..5f,
                onValueChangeFinished = {
                    onIntent(EmotionsSelectorIntent.EmotionLevelChanged(slideValue.floatValue))
                },
                interactionSource = interactionSource,
                thumb = {
                    SliderDefaults.Thumb(
                        interactionSource = interactionSource,
                        modifier = Modifier.size(24.dp),
                    )
                },
                steps = 3,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.emotional_selector_slider_negative),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.emotional_selector_slider_positive),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(modifier = Modifier.height(spacing.md))
            if (state.emojis.isNotEmpty()) {
                AnimatedCard(
                    state = state,
                    onEmotionSelectedAction = { emoji ->
                        onIntent(EmotionsSelectorIntent.EmojiSelected(emoji))
                    },
                )
            }
        }
    }
}

// Keep this; is required for production builds.
@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedCard(
    state: EmotionsSelectorState,
    onEmotionSelectedAction: (String) -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    val emotionLevel = state.emotionalLevel.toInt()
    val emotionLabel = stringResource(R.string.emotional_status_title)

    AnimatedContent(targetState = state.emotionalLevel, label = "emotionClusterCard") {
        MTCard(
            modifier = Modifier
                .padding(horizontal = spacing.lg)
                .aspectRatio(1f),
            style = MTCardStyle.Elevated,
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 64.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                content = {
                    items(state.emojis) { item ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            MTEmojiBadge(
                                emoji = item,
                                emotionalLevel = emotionLevel,
                                contentDescription = emotionLabel,
                                size = MTEmojiBadgeSize.Large,
                                modifier = Modifier
                                    .elementTag("emoji")
                                    .trackableClick { onEmotionSelectedAction(item) },
                            )
                        }
                    }
                },
            )
        }
    }
}

@MTComponentPreview
@Composable
private fun EmotionsSelectorScreenPreview() {
    MindTempusTheme {
        EmotionsSelectorContent(
            state = EmotionsSelectorState(),
            onIntent = {},
        )
    }
}
