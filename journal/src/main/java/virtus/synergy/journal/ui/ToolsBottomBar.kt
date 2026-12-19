package virtus.synergy.journal.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.design_system.components.atoms.MTIconButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.screens.journal.details.JournalParagraphToolsState
import virtus.synergy.journal.screens.journal.details.journalTools

@Composable
internal fun TextEditorTools(
    modifier: Modifier,
    journalToolsState: List<JournalParagraphToolsState>,
    onToolAction: (JournalParagraphToolsState) -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    MTSurface(
        modifier = modifier
            .fillMaxWidth()
            .elementTag("bottomBar"),
        tone = MTSurfaceTone.Low,
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            items(journalToolsState) { toolState ->
                val contentDescription = stringResource(id = toolState.type.title)
                val selectedColor = if (toolState.isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
                val animatedColor by animateColorAsState(
                    targetValue = selectedColor,
                    label = "toolAnimationColor",
                )
                Box(
                    modifier = Modifier.requiredSize(spacing.minTouchTarget),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .drawBehind {
                                drawCircle(
                                    color = animatedColor,
                                    radius = (spacing.minTouchTarget / 2).toPx(),
                                    center = center,
                                )
                            },
                    )
                    MTIconButton(
                        modifier = Modifier.elementTag(contentDescription),
                        onClick = { onToolAction(toolState) },
                    ) {
                        Icon(
                            painter = painterResource(toolState.type.icon),
                            contentDescription = contentDescription,
                            tint = contentColorFor(selectedColor),
                        )
                    }
                }
            }
        }
    }
}

@MTComponentPreview
@Composable
private fun TextEditorToolsPreview() {
    MindTempusTheme {
        TextEditorTools(
            modifier = Modifier,
            journalToolsState = journalTools,
            onToolAction = {},
        )
    }
}
