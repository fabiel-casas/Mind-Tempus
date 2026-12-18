package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

@Composable
fun MTRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val minTouch = MindTempusTheme.spacing.minTouchTarget
    RadioButton(
        selected = selected,
        onClick = onClick?.let { callback ->
            {
                event?.let(AnalyticsHandler::trackEvent)
                callback()
            }
        },
        modifier = modifier
            .defaultMinSize(minWidth = minTouch, minHeight = minTouch)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        colors = RadioButtonDefaults.colors(
            selectedColor = MaterialTheme.colorScheme.primary,
            unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        interactionSource = interactionSource,
    )
}

@Composable
fun MTSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    thumbContent: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange?.let { callback ->
            { newValue ->
                event?.let(AnalyticsHandler::trackEvent)
                callback(newValue)
            }
        },
        modifier = modifier.currentAnalyticsEvent { event = it },
        thumbContent = thumbContent,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        interactionSource = interactionSource,
    )
}

@Composable
fun MTCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val minTouch = MindTempusTheme.spacing.minTouchTarget
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange?.let { callback ->
            { newValue ->
                event?.let(AnalyticsHandler::trackEvent)
                callback(newValue)
            }
        },
        modifier = modifier
            .defaultMinSize(minWidth = minTouch, minHeight = minTouch)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.primary,
            checkmarkColor = MaterialTheme.colorScheme.onPrimary,
            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        interactionSource = interactionSource,
    )
}

@MTComponentPreview
@Composable
private fun MTSelectionControlsPreview() {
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
                    text = "Radio Buttons",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTRadioButton(selected = true, onClick = {})
                    MTRadioButton(selected = false, onClick = {})
                    MTRadioButton(selected = true, onClick = {}, enabled = false)
                }

                Text(
                    text = "Switches",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTSwitch(checked = true, onCheckedChange = {})
                    MTSwitch(checked = false, onCheckedChange = {})
                    MTSwitch(checked = true, onCheckedChange = {}, enabled = false)
                }

                Text(
                    text = "Checkboxes",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTCheckbox(checked = true, onCheckedChange = {})
                    MTCheckbox(checked = false, onCheckedChange = {})
                    MTCheckbox(checked = true, onCheckedChange = {}, enabled = false)
                }
            }
        }
    }
}
