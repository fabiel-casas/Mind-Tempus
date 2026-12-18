package virtus.synergy.design_system.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent

/**
 * Pure Material 3 compatibility bridge for existing feature call sites.
 * New screens should prefer `virtus.synergy.design_system.components.atoms.MTSwitch`.
 */
@Composable
fun MTSwitch(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    Switch(
        modifier = modifier.currentAnalyticsEvent { event = it },
        checked = checked,
        onCheckedChange = onCheckedChange?.let { callback ->
            { newValue ->
                event?.let(AnalyticsHandler::trackEvent)
                callback(newValue)
            }
        },
        thumbContent = thumbContent,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
    )
}
