package virtus.synergy.journal.editor.toolbar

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.design_system.components.atoms.MTBadge
import virtus.synergy.design_system.components.atoms.MTDivider
import virtus.synergy.design_system.components.atoms.MTIconToggleButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.text.asString
import virtus.synergy.design_system.theme.MindTempusTheme

/**
 * Purely declarative editor formatting toolbar.
 * Renders prepared [EditorToolItem] view types from [EditorToolbarState], resolves prepared
 * [virtus.synergy.design_system.text.UiText] values via [asString], and dispatches [EditorToolbarIntent].
 */
@Composable
internal fun TextEditorTools(
    modifier: Modifier,
    state: EditorToolbarState,
    onIntent: (EditorToolbarIntent) -> Unit,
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
            items(
                items = state.items,
                key = { it.id.name },
            ) { item ->
                when (item) {
                    is EditorToolItem.Toggle -> ToggleToolButton(
                        item = item,
                        onClick = { onIntent(EditorToolbarIntent.ToolClicked(item.id)) },
                    )
                    is EditorToolItem.Menu -> MenuToolButton(
                        item = item,
                        onClick = { onIntent(EditorToolbarIntent.ToolClicked(item.id)) },
                        onOptionSelected = { optionId ->
                            onIntent(EditorToolbarIntent.MenuOptionSelected(item.id, optionId))
                        },
                        onDismiss = {
                            onIntent(EditorToolbarIntent.MenuDismissed(item.id))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleToolButton(
    item: EditorToolItem.Toggle,
    onClick: () -> Unit,
) {
    MTIconToggleButton(
        checked = item.isSelected,
        onCheckedChange = { onClick() },
        painter = painterResource(item.iconRes),
        contentDescription = item.contentDescription.asString(),
        modifier = Modifier.elementTag(item.analyticsTag),
    )
}

@Composable
private fun MenuToolButton(
    item: EditorToolItem.Menu,
    onClick: () -> Unit,
    onOptionSelected: (EditorMenuOptionId) -> Unit,
    onDismiss: () -> Unit,
) {
    Box {
        MTIconToggleButton(
            checked = item.isChecked,
            onCheckedChange = { onClick() },
            painter = painterResource(item.iconRes),
            contentDescription = item.contentDescription.asString(),
            modifier = Modifier.elementTag(item.analyticsTag),
        )
        EditorToolMenu(
            expanded = item.isExpanded,
            options = item.options,
            onSelect = onOptionSelected,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun EditorToolMenu(
    expanded: Boolean,
    options: List<EditorToolMenuOption>,
    onSelect: (EditorMenuOptionId) -> Unit,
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
        options.forEach { option ->
            if (option.hasDividerBefore) {
                MTDivider(modifier = Modifier.padding(vertical = spacing.xs))
            }
            val rowBackground = if (option.isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val textColor = if (option.isSelected) {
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
                        selected = option.isSelected
                    },
                leadingIcon = option.badge?.let { badgeText ->
                    {
                        MTBadge(
                            text = badgeText.asString(),
                            tone = option.badgeTone,
                        )
                    }
                },
                text = {
                    Text(
                        text = option.label.asString(),
                        style = option.textStyle.toComposeTextStyle(),
                        color = textColor,
                    )
                },
                trailingIcon = if (option.isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = option.selectedContentDescription.asString(),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
                onClick = { onSelect(option.id) },
            )
        }
    }
}

@Composable
private fun EditorMenuTextStyle.toComposeTextStyle(): TextStyle = when (this) {
    EditorMenuTextStyle.HEADING_1 -> MaterialTheme.typography.headlineLarge
    EditorMenuTextStyle.HEADING_2 -> MaterialTheme.typography.headlineSmall
    EditorMenuTextStyle.HEADING_3 -> MaterialTheme.typography.titleMedium
    EditorMenuTextStyle.BODY -> MaterialTheme.typography.bodyLarge
}

@MTComponentPreview
@Composable
private fun TextEditorToolsPreview() {
    MindTempusTheme {
        TextEditorTools(
            modifier = Modifier,
            state = EditorToolbarStateMapper().map(
                headingLevel = 1,
                activeStyles = emptySet(),
                expandedMenuToolId = null,
            ),
            onIntent = {},
        )
    }
}
