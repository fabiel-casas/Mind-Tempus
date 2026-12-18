package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

@Composable
fun MTAssistChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    leadingIconContentDescription: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    AssistChip(
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        modifier = modifier
            .defaultMinSize(minHeight = MindTempusTheme.spacing.minTouchTarget)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = leadingIconContentDescription,
                    modifier = Modifier.size(AssistChipDefaults.IconSize),
                )
            }
        },
        shape = CircleShape,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            leadingIconContentColor = MaterialTheme.colorScheme.primary,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = enabled,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        interactionSource = interactionSource,
    )
}

@Composable
fun MTFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val resolvedIcon = if (selected) Icons.Default.Check else leadingIcon
    FilterChip(
        selected = selected,
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        modifier = modifier
            .defaultMinSize(minHeight = MindTempusTheme.spacing.minTouchTarget)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        leadingIcon = resolvedIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        interactionSource = interactionSource,
    )
}

@MTComponentPreview
@Composable
private fun MTChipsPreview() {
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            val spacing = MindTempusTheme.spacing
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = "Assist Chips",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    MTAssistChip(
                        label = "09:00 AM",
                        onClick = {},
                        leadingIcon = Icons.Default.Notifications,
                    )
                    MTAssistChip(
                        label = "Disabled",
                        onClick = {},
                        enabled = false,
                    )
                }

                Text(
                    text = "Filter Chips",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    MTFilterChip(label = "Day", selected = true, onClick = {})
                    MTFilterChip(label = "Week", selected = false, onClick = {})
                    MTFilterChip(label = "Month", selected = false, onClick = {}, enabled = false)
                }
            }
        }
    }
}
