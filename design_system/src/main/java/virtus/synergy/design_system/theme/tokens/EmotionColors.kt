package virtus.synergy.design_system.theme.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class EmotionColorPair(
    val container: Color,
    val onContainer: Color,
)

/**
 * Calm Wellness semantic colors aligned with Kutsuzawa et al. (2022)
 * valence × arousal emotional levels 1..5.
 */
@Immutable
data class MindTempusEmotionColors(
    val level1: EmotionColorPair,
    val level2: EmotionColorPair,
    val level3: EmotionColorPair,
    val level4: EmotionColorPair,
    val level5: EmotionColorPair,
) {
    fun forLevel(level: Int): EmotionColorPair = when (level) {
        1 -> level1
        2 -> level2
        3 -> level3
        4 -> level4
        5 -> level5
        else -> level3
    }
}

val LightEmotionColors = MindTempusEmotionColors(
    level1 = EmotionColorPair(
        container = Color(0xFFF9DEDC),
        onContainer = Color(0xFF5C1916),
    ),
    level2 = EmotionColorPair(
        container = Color(0xFFDEE4F3),
        onContainer = Color(0xFF1F2E4D),
    ),
    level3 = EmotionColorPair(
        container = Color(0xFFE8E7E3),
        onContainer = Color(0xFF363532),
    ),
    level4 = EmotionColorPair(
        container = Color(0xFFD2EFEA),
        onContainer = Color(0xFF0E3F39),
    ),
    level5 = EmotionColorPair(
        container = Color(0xFFF7E9C4),
        onContainer = Color(0xFF473500),
    ),
)

val DarkEmotionColors = MindTempusEmotionColors(
    level1 = EmotionColorPair(
        container = Color(0xFF5C2320),
        onContainer = Color(0xFFFFDAD6),
    ),
    level2 = EmotionColorPair(
        container = Color(0xFF263452),
        onContainer = Color(0xFFDAE2FF),
    ),
    level3 = EmotionColorPair(
        container = Color(0xFF3C3B38),
        onContainer = Color(0xFFE6E4DF),
    ),
    level4 = EmotionColorPair(
        container = Color(0xFF164A43),
        onContainer = Color(0xFFBCECE4),
    ),
    level5 = EmotionColorPair(
        container = Color(0xFF4D3B08),
        onContainer = Color(0xFFF9E29C),
    ),
)

val LocalEmotionColors = staticCompositionLocalOf { LightEmotionColors }
