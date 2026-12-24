package virtus.synergy.journal.editor.formatting

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.atoms.MTBadge
import virtus.synergy.design_system.components.atoms.MTBadgeTone
import virtus.synergy.design_system.components.atoms.MTDivider
import virtus.synergy.design_system.components.atoms.MTIconToggleButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.journal.editor.JournalParagraphTools
import virtus.synergy.journal.editor.JournalParagraphToolsState
import virtus.synergy.journal.editor.editing.headingLevelTextStyle
import virtus.synergy.journal.editor.journalTools

private data class HeadingOption(
    val level: Int?,
    @param:StringRes val labelRes: Int,
    @param:StringRes val badgeRes: Int?,
    val analyticsTag: String,
)

private val headingMenuOptions = listOf(
    HeadingOption(
        level = 1,
        labelRes = R.string.tools_heading_h1,
        badgeRes = R.string.tools_heading_badge_h1,
        analyticsTag = "headingH1",
    ),
    HeadingOption(
        level = 2,
        labelRes = R.string.tools_heading_h2,
        badgeRes = R.string.tools_heading_badge_h2,
        analyticsTag = "headingH2",
    ),
    HeadingOption(
        level = 3,
        labelRes = R.string.tools_heading_h3,
        badgeRes = R.string.tools_heading_badge_h3,
        analyticsTag = "headingH3",
    ),
    HeadingOption(
        level = null,
        labelRes = R.string.tools_heading_body,
        badgeRes = null,
        analyticsTag = "headingBody",
    ),
)

@Composable
internal fun TextEditorTools(
    modifier: Modifier,
    journalToolsState: List<JournalParagraphToolsState>,
    activeHeadingLevel: Int?,
    isHeadingPickerVisible: Boolean,
    onToolAction: (JournalParagraphToolsState) -> Unit,
    onHeadingLevelSelected: (Int?) -> Unit,
    onDismissHeadingPicker: () -> Unit,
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
                val baseDescription = stringResource(id = toolState.type.title)
                if (toolState.type == JournalParagraphTools.Title) {
                    val activeHeadingLabel = when (activeHeadingLevel) {
                        1 -> stringResource(id = R.string.tools_heading_h1)
                        2 -> stringResource(id = R.string.tools_heading_h2)
                        3 -> stringResource(id = R.string.tools_heading_h3)
                        else -> null
                    }
                    val titleDescription = if (activeHeadingLabel != null) {
                        "$baseDescription, $activeHeadingLabel"
                    } else {
                        baseDescription
                    }
                    Box {
                        MTIconToggleButton(
                            checked = toolState.isSelected || isHeadingPickerVisible,
                            onCheckedChange = { onToolAction(toolState) },
                            painter = painterResource(toolState.type.icon),
                            contentDescription = titleDescription,
                            modifier = Modifier.elementTag(baseDescription),
                        )
                        HeadingPickerMenu(
                            expanded = isHeadingPickerVisible,
                            activeHeadingLevel = activeHeadingLevel,
                            onSelect = onHeadingLevelSelected,
                            onDismiss = onDismissHeadingPicker,
                        )
                    }
                } else {
                    MTIconToggleButton(
                        checked = toolState.isSelected,
                        onCheckedChange = { onToolAction(toolState) },
                        painter = painterResource(toolState.type.icon),
                        contentDescription = baseDescription,
                        modifier = Modifier.elementTag(baseDescription),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeadingPickerMenu(
    expanded: Boolean,
    activeHeadingLevel: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = MindTempusTheme.elevation.level2,
        shadowElevation = MindTempusTheme.elevation.level2,
        modifier = Modifier.widthIn(min = 220.dp),
    ) {
        headingMenuOptions.forEach { option ->
            if (option.level == null) {
                MTDivider(modifier = Modifier.padding(vertical = spacing.xs))
            }
            val isSelected = activeHeadingLevel == option.level
            val optionLabel = stringResource(id = option.labelRes)
            val rowBackground = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val textColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            DropdownMenuItem(
                modifier = Modifier
                    .defaultMinSize(minHeight = spacing.minTouchTarget)
                    .background(rowBackground)
                    .elementTag(option.analyticsTag)
                    .semantics {
                        role = Role.RadioButton
                        selected = isSelected
                    },
                leadingIcon = option.badgeRes?.let { badgeRes ->
                    {
                        MTBadge(
                            text = stringResource(id = badgeRes),
                            tone = if (isSelected) MTBadgeTone.Primary else MTBadgeTone.Neutral,
                        )
                    }
                },
                text = {
                    Text(
                        text = optionLabel,
                        style = headingLevelTextStyle(option.level),
                        color = textColor,
                    )
                },
                trailingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(id = R.string.tools_heading_selected),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
                onClick = { onSelect(option.level) },
            )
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
                if (tool.type == JournalParagraphTools.Title) tool.copy(isSelected = true) else tool
            },
            activeHeadingLevel = 1,
            isHeadingPickerVisible = false,
            onToolAction = {},
            onHeadingLevelSelected = {},
            onDismissHeadingPicker = {},
        )
    }
}
