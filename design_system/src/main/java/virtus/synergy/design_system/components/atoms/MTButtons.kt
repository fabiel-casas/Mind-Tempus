package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

enum class MTButtonStyle {
    Primary,
    Secondary,
    Outlined,
    Text,
}

@Composable
fun MTButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: MTButtonStyle = MTButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val spacing = MindTempusTheme.spacing
    val isClickable = enabled && !loading
    val trackedModifier = modifier
        .defaultMinSize(minHeight = spacing.minTouchTarget)
        .currentAnalyticsEvent { event = it }
    val trackedClick: () -> Unit = {
        event?.let(AnalyticsHandler::trackEvent)
        onClick()
    }
    val contentPadding = PaddingValues(
        horizontal = spacing.lg,
        vertical = spacing.sm,
    )
    val buttonContent: @Composable () -> Unit = {
        if (loading) {
            MTCircularProgressIndicator(
                size = 18.dp,
                strokeWidth = 2.dp,
                color = LocalContentColor.current,
            )
            Spacer(modifier = Modifier.width(spacing.sm))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(spacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }

    when (style) {
        MTButtonStyle.Primary -> Button(
            onClick = trackedClick,
            modifier = trackedModifier,
            enabled = isClickable,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = { buttonContent() },
        )

        MTButtonStyle.Secondary -> FilledTonalButton(
            onClick = trackedClick,
            modifier = trackedModifier,
            enabled = isClickable,
            shape = CircleShape,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = { buttonContent() },
        )

        MTButtonStyle.Outlined -> OutlinedButton(
            onClick = trackedClick,
            modifier = trackedModifier,
            enabled = isClickable,
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isClickable) {
                    MaterialTheme.colorScheme.outlineVariant
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                },
            ),
            contentPadding = contentPadding,
            interactionSource = interactionSource,
            content = { buttonContent() },
        )

        MTButtonStyle.Text -> TextButton(
            onClick = trackedClick,
            modifier = trackedModifier,
            enabled = isClickable,
            shape = CircleShape,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            contentPadding = PaddingValues(
                horizontal = spacing.md,
                vertical = spacing.sm,
            ),
            interactionSource = interactionSource,
            content = { buttonContent() },
        )
    }
}

@Composable
fun MTIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = LocalContentColor.current,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    MTIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
        )
    }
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

@Composable
fun MTIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedImageVector: ImageVector = imageVector,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val minTouch = MindTempusTheme.spacing.minTouchTarget
    FilledTonalIconToggleButton(
        checked = checked,
        onCheckedChange = { newValue ->
            event?.let(AnalyticsHandler::trackEvent)
            onCheckedChange(newValue)
        },
        modifier = modifier
            .defaultMinSize(minWidth = minTouch, minHeight = minTouch)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = if (checked) checkedImageVector else imageVector,
            contentDescription = contentDescription,
        )
    }
}

@Composable
fun MTIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedPainter: Painter = painter,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val minTouch = MindTempusTheme.spacing.minTouchTarget
    FilledTonalIconToggleButton(
        checked = checked,
        onCheckedChange = { newValue ->
            event?.let(AnalyticsHandler::trackEvent)
            onCheckedChange(newValue)
        },
        modifier = modifier
            .defaultMinSize(minWidth = minTouch, minHeight = minTouch)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        interactionSource = interactionSource,
    ) {
        Icon(
            painter = if (checked) checkedPainter else painter,
            contentDescription = contentDescription,
        )
    }
}

@Composable
fun MTFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = MindTempusTheme.elevation.level2,
            pressedElevation = MindTempusTheme.elevation.level3,
        ),
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
fun MTExtendedFloatingActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    expanded: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    ExtendedFloatingActionButton(
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
            )
        },
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        modifier = modifier.currentAnalyticsEvent { event = it },
        expanded = expanded,
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = MindTempusTheme.elevation.level2,
            pressedElevation = MindTempusTheme.elevation.level3,
        ),
        interactionSource = interactionSource,
    )
}

@MTComponentPreview
@Composable
private fun MTButtonsPreview() {
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            val spacing = MindTempusTheme.spacing
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                MTButton(
                    text = "Primary Action",
                    onClick = {},
                    style = MTButtonStyle.Primary,
                    leadingIcon = Icons.Default.Add,
                    modifier = Modifier.fillMaxWidth(),
                )
                MTButton(
                    text = "Secondary Tonal",
                    onClick = {},
                    style = MTButtonStyle.Secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
                MTButton(
                    text = "Outlined Action",
                    onClick = {},
                    style = MTButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTButton(
                        text = "Text Action",
                        onClick = {},
                        style = MTButtonStyle.Text,
                    )
                    MTButton(
                        text = "Saving",
                        onClick = {},
                        loading = true,
                    )
                    MTButton(
                        text = "Disabled",
                        onClick = {},
                        enabled = false,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTIconButton(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit entry",
                        onClick = {},
                    )
                    MTIconToggleButton(
                        checked = false,
                        onCheckedChange = {},
                        imageVector = Icons.Default.FavoriteBorder,
                        checkedImageVector = Icons.Default.Favorite,
                        contentDescription = "Bookmark entry",
                    )
                    MTIconToggleButton(
                        checked = true,
                        onCheckedChange = {},
                        imageVector = Icons.Default.FavoriteBorder,
                        checkedImageVector = Icons.Default.Favorite,
                        contentDescription = "Bookmarked entry",
                    )
                    MTFloatingActionButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New entry",
                        )
                    }
                }
                MTExtendedFloatingActionButton(
                    text = "New Check-in",
                    icon = Icons.Default.Add,
                    onClick = {},
                )
            }
        }
    }
}
