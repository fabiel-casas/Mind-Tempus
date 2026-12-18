package virtus.synergy.design_system.components.atoms

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.design_system.theme.colorScheme
import virtus.synergy.design_system.theme.tokens.DarkEmotionColors
import virtus.synergy.design_system.theme.tokens.LightEmotionColors

class AtomsContractTest {

    @Test
    fun buttonStylesCoverFullHierarchy() {
        assertEquals(
            listOf(
                MTButtonStyle.Primary,
                MTButtonStyle.Secondary,
                MTButtonStyle.Outlined,
                MTButtonStyle.Text,
            ),
            MTButtonStyle.entries,
        )
    }

    @Test
    fun surfaceTonesAndCardStylesCoverCalmWellnessTiers() {
        assertEquals(
            listOf(
                MTSurfaceTone.Canvas,
                MTSurfaceTone.Low,
                MTSurfaceTone.Default,
                MTSurfaceTone.High,
                MTSurfaceTone.PrimaryContainer,
            ),
            MTSurfaceTone.entries,
        )
        assertEquals(
            listOf(
                MTCardStyle.Tonal,
                MTCardStyle.Outlined,
                MTCardStyle.Elevated,
            ),
            MTCardStyle.entries,
        )
    }

    @Test
    fun emojiBadgeSizesAreAscendingWithAccessibleDefault() {
        assertEquals(36.dp, MTEmojiBadgeSize.Small.containerSize)
        assertEquals(48.dp, MTEmojiBadgeSize.Medium.containerSize)
        assertEquals(56.dp, MTEmojiBadgeSize.Large.containerSize)
        assertTrue(MTEmojiBadgeSize.Small.containerSize < MTEmojiBadgeSize.Medium.containerSize)
        assertTrue(MTEmojiBadgeSize.Medium.containerSize < MTEmojiBadgeSize.Large.containerSize)
    }

    @Test
    fun badgeTonesPassWcagAaContrastInLightAndDarkThemes() {
        val tones = listOf(
            MTBadgeTone.Neutral,
            MTBadgeTone.Primary,
            MTBadgeTone.Secondary,
            MTBadgeTone.Emotion(1),
            MTBadgeTone.Emotion(2),
            MTBadgeTone.Emotion(3),
            MTBadgeTone.Emotion(4),
            MTBadgeTone.Emotion(5),
            MTBadgeTone.Emotion(-1),
        )

        for (isDark in listOf(false, true)) {
            val scheme = colorScheme(isDarkTheme = isDark)
            val emotions = if (isDark) DarkEmotionColors else LightEmotionColors
            val themeLabel = if (isDark) "Dark" else "Light"

            for (tone in tones) {
                val (container, content) = when (tone) {
                    MTBadgeTone.Neutral -> scheme.surfaceVariant to scheme.onSurfaceVariant
                    MTBadgeTone.Primary -> scheme.primaryContainer to scheme.onPrimaryContainer
                    MTBadgeTone.Secondary -> scheme.secondaryContainer to scheme.onSecondaryContainer
                    is MTBadgeTone.Emotion -> {
                        val pair = emotions.forLevel(tone.level)
                        pair.container to pair.onContainer
                    }
                }
                val ratio = contrastRatio(content, container)
                assertTrue(
                    "$themeLabel $tone contrast was ${"%.2f".format(ratio)}:1, expected >= 4.5:1",
                    ratio >= 4.5,
                )
            }
        }
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val lum1 = relativeLuminance(first)
        val lum2 = relativeLuminance(second)
        return (max(lum1, lum2) + 0.05) / (min(lum1, lum2) + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }
}
