package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

sealed interface MTBadgeTone {
    data object Neutral : MTBadgeTone
    data object Primary : MTBadgeTone
    data object Secondary : MTBadgeTone
    data class Emotion(val level: Int) : MTBadgeTone
}

@Composable
fun MTCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        color = color,
        strokeWidth = strokeWidth,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

@Composable
fun MTLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
) {
    val clampedProgress = progress?.coerceIn(0f, 1f)
    if (clampedProgress != null) {
        LinearProgressIndicator(
            progress = { clampedProgress },
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )
    }
}

@Composable
fun MTBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: MTBadgeTone = MTBadgeTone.Neutral,
) {
    val (containerColor, contentColor) = resolveBadgeColors(tone)
    val spacing = MindTempusTheme.spacing

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = spacing.sm, vertical = spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

@Composable
private fun resolveBadgeColors(tone: MTBadgeTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        MTBadgeTone.Neutral -> scheme.surfaceVariant to scheme.onSurfaceVariant
        MTBadgeTone.Primary -> scheme.primaryContainer to scheme.onPrimaryContainer
        MTBadgeTone.Secondary -> scheme.secondaryContainer to scheme.onSecondaryContainer
        is MTBadgeTone.Emotion -> {
            val pair = MindTempusTheme.emotionColors.forLevel(tone.level)
            pair.container to pair.onContainer
        }
    }
}

@MTComponentPreview
@Composable
private fun MTIndicatorsPreview() {
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            val spacing = MindTempusTheme.spacing
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTCircularProgressIndicator()
                    MTLinearProgressIndicator(
                        progress = 0.65f,
                        modifier = Modifier.weight(1f),
                    )
                }

                MTLinearProgressIndicator()

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    MTBadge(text = "Neutral", tone = MTBadgeTone.Neutral)
                    MTBadge(text = "Primary", tone = MTBadgeTone.Primary)
                    MTBadge(text = "Secondary", tone = MTBadgeTone.Secondary)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    for (level in 1..5) {
                        MTBadge(
                            text = "L$level",
                            tone = MTBadgeTone.Emotion(level),
                        )
                    }
                }
            }
        }
    }
}
