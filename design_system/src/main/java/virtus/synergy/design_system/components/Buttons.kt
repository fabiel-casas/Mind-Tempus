package virtus.synergy.design_system.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ChipElevation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent
import virtus.synergy.design_system.theme.MindTempusTheme

/**
 * Pure Material 3 compatibility bridges for existing feature call sites.
 * New screens should prefer the opinionated atoms under
 * `virtus.synergy.design_system.components.atoms`.
 */
@Composable
fun MTAssistChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = CircleShape,
    colors: ChipColors = AssistChipDefaults.assistChipColors(),
    elevation: ChipElevation? = AssistChipDefaults.assistChipElevation(),
    border: BorderStroke? = AssistChipDefaults.assistChipBorder(enabled = enabled),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    AssistChip(
        modifier = modifier
            .defaultMinSize(minHeight = MindTempusTheme.spacing.minTouchTarget)
            .currentAnalyticsEvent { event = it },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        label = label,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        interactionSource = interactionSource,
    )
}

@Composable
fun MTExtendedFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(
        defaultElevation = MindTempusTheme.elevation.level2,
    ),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    ExtendedFloatingActionButton(
        modifier = modifier.currentAnalyticsEvent { event = it },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation,
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
fun MTFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(
        defaultElevation = MindTempusTheme.elevation.level2,
    ),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    FloatingActionButton(
        modifier = modifier.currentAnalyticsEvent { event = it },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation,
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
fun MTButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    Button(
        modifier = modifier
            .defaultMinSize(minHeight = MindTempusTheme.spacing.minTouchTarget)
            .currentAnalyticsEvent { event = it },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
fun MTIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val minTouch = MindTempusTheme.spacing.minTouchTarget
    IconButton(
        modifier = modifier
            .defaultMinSize(minWidth = minTouch, minHeight = minTouch)
            .currentAnalyticsEvent { event = it },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        content = content,
    )
}
