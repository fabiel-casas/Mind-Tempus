package virtus.synergy.design_system.theme

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import virtus.synergy.design_system.theme.tokens.ElevationTokens

/**
 *
 * Created on 10/05/2023.
 */

@Deprecated(
    message = "Use MindTempusTheme.elevation tokens instead.",
    replaceWith = ReplaceWith(
        "CardDefaults.cardElevation(defaultElevation = MindTempusTheme.elevation.level2)"
    ),
)
@Composable
fun getCardElevation(defaultElevation: Dp = ElevationTokens().level2): CardElevation {
    return CardDefaults.cardElevation(
        defaultElevation = defaultElevation,
        pressedElevation = defaultElevation,
        focusedElevation = defaultElevation,
        hoveredElevation = defaultElevation,
        draggedElevation = defaultElevation,
        disabledElevation = defaultElevation,
    )
}
