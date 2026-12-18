package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import virtus.synergy.analytics.AnalyticsEvent
import virtus.synergy.analytics.AnalyticsHandler
import virtus.synergy.analytics.ui.currentAnalyticsEvent
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

enum class MTSurfaceTone {
    Canvas,
    Low,
    Default,
    High,
    PrimaryContainer,
}

enum class MTCardStyle {
    Tonal,
    Outlined,
    Elevated,
}

@Composable
fun MTSurface(
    modifier: Modifier = Modifier,
    tone: MTSurfaceTone = MTSurfaceTone.Default,
    shape: Shape = RectangleShape,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val containerColor = resolveSurfaceContainerColor(tone)
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColorFor(containerColor),
        border = border,
        content = content,
    )
}

@Composable
fun MTCard(
    modifier: Modifier = Modifier,
    style: MTCardStyle = MTCardStyle.Tonal,
    contentPadding: PaddingValues = PaddingValues(MindTempusTheme.spacing.md),
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = resolveCardContainerColor(style)
    val border = resolveCardBorder(style)
    val elevation = resolveCardElevation(style)

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColorFor(containerColor),
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation,
        ),
        border = border,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun MTCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: MTCardStyle = MTCardStyle.Tonal,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(MindTempusTheme.spacing.md),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable ColumnScope.() -> Unit,
) {
    var event by remember { mutableStateOf<AnalyticsEvent?>(null) }
    val containerColor = resolveCardContainerColor(style)
    val border = resolveCardBorder(style)
    val elevation = resolveCardElevation(style)

    Card(
        onClick = {
            event?.let(AnalyticsHandler::trackEvent)
            onClick()
        },
        modifier = modifier
            .defaultMinSize(minHeight = MindTempusTheme.spacing.minTouchTarget)
            .currentAnalyticsEvent { event = it },
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColorFor(containerColor),
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation,
        ),
        border = border,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
private fun resolveSurfaceContainerColor(tone: MTSurfaceTone): Color {
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        MTSurfaceTone.Canvas -> scheme.background
        MTSurfaceTone.Low -> scheme.surfaceContainerLow
        MTSurfaceTone.Default -> scheme.surface
        MTSurfaceTone.High -> scheme.surfaceContainerHigh
        MTSurfaceTone.PrimaryContainer -> scheme.primaryContainer
    }
}

@Composable
private fun resolveCardContainerColor(style: MTCardStyle): Color {
    val scheme = MaterialTheme.colorScheme
    return when (style) {
        MTCardStyle.Tonal -> scheme.surfaceContainerLow
        MTCardStyle.Outlined -> scheme.surface
        MTCardStyle.Elevated -> scheme.surfaceContainerLow
    }
}

@Composable
private fun resolveCardBorder(style: MTCardStyle): BorderStroke? {
    return when (style) {
        MTCardStyle.Outlined -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        MTCardStyle.Tonal, MTCardStyle.Elevated -> null
    }
}

@Composable
private fun resolveCardElevation(style: MTCardStyle) = when (style) {
    MTCardStyle.Tonal, MTCardStyle.Outlined -> MindTempusTheme.elevation.none
    MTCardStyle.Elevated -> MindTempusTheme.elevation.level1
}

@MTComponentPreview
@Composable
private fun MTSurfacesPreview() {
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            val spacing = MindTempusTheme.spacing
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                MTCard(
                    style = MTCardStyle.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Tonal Card (Default)",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Soft tonal elevation with calm breathing room.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                MTCard(
                    style = MTCardStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Outlined Card",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Subtle outlineVariant border on surface.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                MTCard(
                    onClick = {},
                    style = MTCardStyle.Elevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Clickable Elevated Card",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Interactive card with >= 48.dp height and analytics hook.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                MTSurface(
                    tone = MTSurfaceTone.PrimaryContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Primary Container Surface",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(spacing.md),
                    )
                }
            }
        }
    }
}
