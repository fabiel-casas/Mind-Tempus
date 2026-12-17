package virtus.synergy.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import virtus.synergy.repository.model.EmotionCatalog

class EmotionCatalogTest {

    @Test
    fun clusterOfEmotionsContainsAllFiveLevels() {
        assertEquals(setOf(1, 2, 3, 4, 5), EmotionCatalog.clusterOfEmotionsMap.keys)
        EmotionCatalog.clusterOfEmotionsMap.forEach { (_, emojis) ->
            assertTrue(emojis.isNotEmpty())
        }
    }

    @Test
    fun emojisForLevelReturnsEmptyListForOutOfRangeLevel() {
        assertTrue(EmotionCatalog.emojisForLevel(0).isEmpty())
        assertTrue(EmotionCatalog.emojisForLevel(6).isEmpty())
    }

    @Test
    fun defaultEmojiForLevelCoversLevelsOneThroughFive() {
        for (level in 1..5) {
            assertTrue(EmotionCatalog.defaultEmojiForLevel(level).isNotEmpty())
        }
        assertEquals("", EmotionCatalog.defaultEmojiForLevel(0))
    }
}
