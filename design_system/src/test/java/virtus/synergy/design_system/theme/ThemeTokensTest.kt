package virtus.synergy.design_system.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.design_system.theme.tokens.DarkEmotionColors
import virtus.synergy.design_system.theme.tokens.ElevationTokens
import virtus.synergy.design_system.theme.tokens.LightEmotionColors
import virtus.synergy.design_system.theme.tokens.MindTempusEmotionColors
import virtus.synergy.design_system.theme.tokens.SpacingTokens

class ThemeTokensTest {

    @Test
    fun lightColorSchemePassesWcagAaContrast() {
        val scheme = colorScheme(isDarkTheme = false)
        assertColorSchemePairsPassWcagAa(scheme, themeName = "Light")
        assertContrastAtLeast(scheme.primary, scheme.background, 4.5, "Light primary on background")
        assertContrastAtLeast(scheme.primary, scheme.surface, 4.5, "Light primary on surface")
    }

    @Test
    fun darkColorSchemePassesWcagAaContrast() {
        val scheme = colorScheme(isDarkTheme = true)
        assertColorSchemePairsPassWcagAa(scheme, themeName = "Dark")
        assertContrastAtLeast(scheme.primary, scheme.background, 4.5, "Dark primary on background")
        assertContrastAtLeast(scheme.primary, scheme.surface, 4.5, "Dark primary on surface")
        assertContrastAtLeast(scheme.secondary, scheme.background, 4.5, "Dark secondary on background")
        assertContrastAtLeast(scheme.secondary, scheme.surface, 4.5, "Dark secondary on surface")
    }

    @Test
    fun lightAndDarkEmotionColorsPassWcagAaContrast() {
        assertEmotionColorsPassWcagAa(LightEmotionColors, themeName = "Light")
        assertEmotionColorsPassWcagAa(DarkEmotionColors, themeName = "Dark")
    }

    @Test
    fun emotionColorsForLevelMapsAllFiveLevelsAndFallsBackToNeutral() {
        assertEquals(LightEmotionColors.level1, LightEmotionColors.forLevel(1))
        assertEquals(LightEmotionColors.level2, LightEmotionColors.forLevel(2))
        assertEquals(LightEmotionColors.level3, LightEmotionColors.forLevel(3))
        assertEquals(LightEmotionColors.level4, LightEmotionColors.forLevel(4))
        assertEquals(LightEmotionColors.level5, LightEmotionColors.forLevel(5))

        assertEquals(LightEmotionColors.level3, LightEmotionColors.forLevel(-1))
        assertEquals(LightEmotionColors.level3, LightEmotionColors.forLevel(0))
        assertEquals(LightEmotionColors.level3, LightEmotionColors.forLevel(6))

        assertEquals(DarkEmotionColors.level1, DarkEmotionColors.forLevel(1))
        assertEquals(DarkEmotionColors.level5, DarkEmotionColors.forLevel(5))
        assertEquals(DarkEmotionColors.level3, DarkEmotionColors.forLevel(99))
    }

    @Test
    fun spacingTokensFollowAscendingGridAndMinTouchTarget() {
        val spacing = SpacingTokens()
        assertEquals(2.dp, spacing.xxs)
        assertEquals(4.dp, spacing.xs)
        assertEquals(8.dp, spacing.sm)
        assertEquals(16.dp, spacing.md)
        assertEquals(24.dp, spacing.lg)
        assertEquals(32.dp, spacing.xl)
        assertEquals(48.dp, spacing.minTouchTarget)
        assertTrue(spacing.xxs < spacing.xs)
        assertTrue(spacing.xs < spacing.sm)
        assertTrue(spacing.sm < spacing.md)
        assertTrue(spacing.md < spacing.lg)
        assertTrue(spacing.lg < spacing.xl)
    }

    @Test
    fun elevationTokensFollowAscendingScale() {
        val elevation = ElevationTokens()
        assertEquals(0.dp, elevation.none)
        assertEquals(1.dp, elevation.level1)
        assertEquals(3.dp, elevation.level2)
        assertEquals(6.dp, elevation.level3)
        assertTrue(elevation.none < elevation.level1)
        assertTrue(elevation.level1 < elevation.level2)
        assertTrue(elevation.level2 < elevation.level3)
    }

    @Test
    fun typographyDefinesExplicitLineHeightLetterSpacingAndAccessibleHierarchy() {
        val allStyles = listOf(
            "displayLarge" to Typography.displayLarge,
            "displayMedium" to Typography.displayMedium,
            "displaySmall" to Typography.displaySmall,
            "headlineLarge" to Typography.headlineLarge,
            "headlineMedium" to Typography.headlineMedium,
            "headlineSmall" to Typography.headlineSmall,
            "titleLarge" to Typography.titleLarge,
            "titleMedium" to Typography.titleMedium,
            "titleSmall" to Typography.titleSmall,
            "bodyLarge" to Typography.bodyLarge,
            "bodyMedium" to Typography.bodyMedium,
            "bodySmall" to Typography.bodySmall,
            "labelLarge" to Typography.labelLarge,
            "labelMedium" to Typography.labelMedium,
            "labelSmall" to Typography.labelSmall,
        )

        for ((name, style) in allStyles) {
            assertNotEquals("$name must define explicit lineHeight", TextUnit.Unspecified, style.lineHeight)
            assertNotEquals("$name must define explicit letterSpacing", TextUnit.Unspecified, style.letterSpacing)
            assertTrue("$name lineHeight must exceed fontSize", style.lineHeight.value > style.fontSize.value)
            assertTrue("$name fontSize must be >= 11.sp", style.fontSize.value >= 11.sp.value)
        }

        assertTrue(Typography.displayLarge.fontSize.value > Typography.displayMedium.fontSize.value)
        assertTrue(Typography.displayMedium.fontSize.value > Typography.displaySmall.fontSize.value)
        assertTrue(Typography.displaySmall.fontSize.value > Typography.headlineLarge.fontSize.value)
        assertTrue(Typography.headlineLarge.fontSize.value > Typography.headlineMedium.fontSize.value)
        assertTrue(Typography.headlineMedium.fontSize.value > Typography.headlineSmall.fontSize.value)
        assertTrue(Typography.headlineSmall.fontSize.value > Typography.titleLarge.fontSize.value)
        assertTrue(Typography.titleLarge.fontSize.value > Typography.titleMedium.fontSize.value)
        assertTrue(Typography.titleMedium.fontSize.value > Typography.titleSmall.fontSize.value)
        assertTrue(Typography.titleSmall.fontSize.value >= Typography.bodyLarge.fontSize.value)
        assertTrue(Typography.bodyLarge.fontSize.value > Typography.bodyMedium.fontSize.value)
        assertTrue(Typography.bodyMedium.fontSize.value > Typography.bodySmall.fontSize.value)
        assertTrue(Typography.labelLarge.fontSize.value > Typography.labelMedium.fontSize.value)
        assertTrue(Typography.labelMedium.fontSize.value > Typography.labelSmall.fontSize.value)
        assertEquals(11.sp, Typography.labelSmall.fontSize)
    }

    private fun assertColorSchemePairsPassWcagAa(
        scheme: ColorScheme,
        themeName: String,
    ) {
        assertContrastAtLeast(scheme.onPrimary, scheme.primary, 4.5, "$themeName onPrimary/primary")
        assertContrastAtLeast(
            scheme.onPrimaryContainer,
            scheme.primaryContainer,
            4.5,
            "$themeName onPrimaryContainer/primaryContainer",
        )
        assertContrastAtLeast(scheme.onSecondary, scheme.secondary, 4.5, "$themeName onSecondary/secondary")
        assertContrastAtLeast(
            scheme.onSecondaryContainer,
            scheme.secondaryContainer,
            4.5,
            "$themeName onSecondaryContainer/secondaryContainer",
        )
        assertContrastAtLeast(scheme.onTertiary, scheme.tertiary, 4.5, "$themeName onTertiary/tertiary")
        assertContrastAtLeast(
            scheme.onTertiaryContainer,
            scheme.tertiaryContainer,
            4.5,
            "$themeName onTertiaryContainer/tertiaryContainer",
        )
        assertContrastAtLeast(scheme.onError, scheme.error, 4.5, "$themeName onError/error")
        assertContrastAtLeast(
            scheme.onErrorContainer,
            scheme.errorContainer,
            4.5,
            "$themeName onErrorContainer/errorContainer",
        )
        assertContrastAtLeast(scheme.onBackground, scheme.background, 4.5, "$themeName onBackground/background")
        assertContrastAtLeast(scheme.onSurface, scheme.surface, 4.5, "$themeName onSurface/surface")
        assertContrastAtLeast(
            scheme.onSurfaceVariant,
            scheme.surfaceVariant,
            4.5,
            "$themeName onSurfaceVariant/surfaceVariant",
        )
    }

    private fun assertEmotionColorsPassWcagAa(
        emotions: MindTempusEmotionColors,
        themeName: String,
    ) {
        for (level in 1..5) {
            val pair = emotions.forLevel(level)
            assertContrastAtLeast(
                pair.onContainer,
                pair.container,
                4.5,
                "$themeName emotion level $level",
            )
        }
    }

    private fun assertContrastAtLeast(
        foreground: Color,
        background: Color,
        minimumRatio: Double,
        label: String,
    ) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(
            "$label contrast ratio was ${"%.2f".format(ratio)}:1, expected >= $minimumRatio:1",
            ratio >= minimumRatio,
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val lum1 = relativeLuminance(first)
        val lum2 = relativeLuminance(second)
        val lighter = max(lum1, lum2)
        val darker = min(lum1, lum2)
        return (lighter + 0.05) / (darker + 0.05)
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
