package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

enum class MTEmojiBadgeSize(val containerSize: Dp) {
    Small(36.dp),
    Medium(48.dp),
    Large(56.dp),
}

@Composable
fun MTEmojiBadge(
    emoji: String,
    emotionalLevel: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: MTEmojiBadgeSize = MTEmojiBadgeSize.Medium,
    label: String? = null,
) {
    val pair = MindTempusTheme.emotionColors.forLevel(emotionalLevel)
    val spacing = MindTempusTheme.spacing
    val emojiStyle = when (size) {
        MTEmojiBadgeSize.Small -> MaterialTheme.typography.titleSmall
        MTEmojiBadgeSize.Medium -> MaterialTheme.typography.titleLarge
        MTEmojiBadgeSize.Large -> MaterialTheme.typography.headlineSmall
    }

    val semanticsModifier = modifier.semantics(mergeDescendants = true) {
        this.contentDescription = contentDescription
    }

    if (label.isNullOrBlank()) {
        Box(
            modifier = semanticsModifier
                .defaultMinSize(minWidth = size.containerSize, minHeight = size.containerSize)
                .clip(CircleShape)
                .background(pair.container)
                .padding(spacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = emoji,
                style = emojiStyle,
                color = pair.onContainer,
            )
        }
    } else {
        Row(
            modifier = semanticsModifier
                .defaultMinSize(minHeight = size.containerSize)
                .clip(CircleShape)
                .background(pair.container)
                .padding(horizontal = spacing.md, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = emoji,
                style = emojiStyle,
                color = pair.onContainer,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = pair.onContainer,
            )
        }
    }
}

@MTComponentPreview
@Composable
private fun MTEmojiBadgePreview() {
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
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MTEmojiBadge(emoji = "😡", emotionalLevel = 1, contentDescription = "Level 1")
                    MTEmojiBadge(emoji = "😔", emotionalLevel = 2, contentDescription = "Level 2")
                    MTEmojiBadge(emoji = "😌", emotionalLevel = 3, contentDescription = "Level 3")
                    MTEmojiBadge(emoji = "😊", emotionalLevel = 4, contentDescription = "Level 4")
                    MTEmojiBadge(emoji = "🤩", emotionalLevel = 5, contentDescription = "Level 5")
                }

                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    MTEmojiBadge(
                        emoji = "😊",
                        emotionalLevel = 4,
                        contentDescription = "Positive mood",
                        label = "Contented",
                    )
                    MTEmojiBadge(
                        emoji = "🤩",
                        emotionalLevel = 5,
                        contentDescription = "Strong positive mood",
                        size = MTEmojiBadgeSize.Small,
                        label = "Elated",
                    )
                }
            }
        }
    }
}
