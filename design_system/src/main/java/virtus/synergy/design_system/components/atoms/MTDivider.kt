package virtus.synergy.design_system.components.atoms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

@Composable
fun MTDivider(
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@MTComponentPreview
@Composable
private fun MTDividerPreview() {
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
                    text = "Section A",
                    style = MaterialTheme.typography.bodyMedium,
                )
                MTDivider()
                Text(
                    text = "Section B",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
