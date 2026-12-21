package virtus.synergy.journal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.design_system.components.atoms.MTIconToggleButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.screens.journal.details.JournalParagraphTools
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
                MTIconToggleButton(
                    checked = toolState.isSelected,
                    onCheckedChange = { onToolAction(toolState) },
                    painter = painterResource(toolState.type.icon),
                    contentDescription = contentDescription,
                    modifier = Modifier.elementTag(contentDescription),
                )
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
            journalToolsState = journalTools.map { tool ->
                if (tool.type == JournalParagraphTools.Bold) tool.copy(isSelected = true) else tool
            },
            onToolAction = {},
        )
    }
}
