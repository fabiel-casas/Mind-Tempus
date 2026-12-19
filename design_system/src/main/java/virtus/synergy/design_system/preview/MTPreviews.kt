package virtus.synergy.design_system.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.theme.MindTempusTheme

/**
 * Standard multipreview annotation for `:design_system` components covering
 * Light mode, Dark mode, and 1.3x accessible font scaling.
 */
@Preview(
    name = "1. Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    fontScale = 1.0f,
)
@Preview(
    name = "2. Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    fontScale = 1.0f,
)
@Preview(
    name = "3. Large Font (1.9x)",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    fontScale = 1.9f,
)
annotation class MTComponentPreview

@MTComponentPreview
@Composable
private fun MTThemeTokensPreview() {
    MindTempusTheme {
        MTSurface(tone = MTSurfaceTone.Canvas) {
            val spacing = MindTempusTheme.spacing
            val colors = MaterialTheme.colorScheme
            val emotions = MindTempusTheme.emotionColors

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = "MindTempus Theme Tokens",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    TokenSwatch(
                        label = "Primary",
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    TokenSwatch(
                        label = "Primary Ctr",
                        containerColor = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    TokenSwatch(
                        label = "Secondary",
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    TokenSwatch(
                        label = "Secondary Ctr",
                        containerColor = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    for (level in 1..5) {
                        val pair = emotions.forLevel(level)
                        TokenSwatch(
                            label = "L$level",
                            containerColor = pair.container,
                            contentColor = pair.onContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text(
                    text = "Title Medium — Calm daily reflection",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground,
                )
                Text(
                    text = "Body Large — Private, local-first emotional journaling.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onBackground,
                )
                Text(
                    text = "Label Small — 11.sp minimum accessible scale",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TokenSwatch(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .padding(
                horizontal = MindTempusTheme.spacing.sm,
                vertical = MindTempusTheme.spacing.xs,
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}
