package virtus.synergy.design_system.text

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class UiTextTest {

    private val strings = mapOf(
        1 to "Title",
        2 to "Title 1",
        3 to "Hello %s",
        4 to "%s (%s)",
    )

    private val plurals = mapOf(
        10 to mapOf(
            1 to "1 entry",
            2 to "%d entries",
        ),
        11 to mapOf(
            1 to "1 %s",
            2 to "%d %s",
        ),
    )

    private fun resolveTest(text: UiText): String = text.resolve(
        resolveString = { resId, args ->
            val template = strings.getValue(resId)
            if (args.isEmpty()) template else template.format(*args)
        },
        resolvePlural = { resId, quantity, args ->
            val forms = plurals.getValue(resId)
            val template = if (quantity == 1) forms.getValue(1) else forms.getValue(2)
            if (args.isEmpty()) template else template.format(*args)
        },
    )

    @Test
    fun dynamicAndEmptyResolveVerbatim() {
        assertEquals("", resolveTest(UiText.Empty))
        assertEquals("Calm mind", resolveTest(UiText.dynamic("Calm mind")))
    }

    @Test
    fun resourceResolvesSimpleAndFormattedNestedArguments() {
        assertEquals("Title", resolveTest(UiText.resource(1)))
        assertEquals("Hello World", resolveTest(UiText.resource(3, "World")))
        assertEquals(
            "Title (Title 1)",
            resolveTest(UiText.resource(4, UiText.resource(1), UiText.resource(2))),
        )
    }

    @Test
    fun pluralResolvesQuantityAndNestedArguments() {
        assertEquals("1 entry", resolveTest(UiText.plural(10, 1)))
        assertEquals("5 entries", resolveTest(UiText.plural(10, 5, 5)))
        assertEquals(
            "3 Title",
            resolveTest(UiText.plural(11, 3, 3, UiText.resource(1))),
        )
    }

    @Test
    fun combinedJoinsMultipleUiTextVariantsWithOptionalSeparator() {
        val accessibilityLabel = UiText.combined(
            UiText.resource(1),
            UiText.resource(2),
            separator = ", ",
        )
        assertEquals("Title, Title 1", resolveTest(accessibilityLabel))

        val concatenated = UiText.combined(
            UiText.dynamic("Prefix: "),
            UiText.plural(10, 2, 2),
        )
        assertEquals("Prefix: 2 entries", resolveTest(concatenated))
    }

    @Test
    fun structuralEqualityWorksAcrossAllVariants() {
        assertEquals(
            UiText.resource(3, "MindTempus"),
            UiText.resource(3, "MindTempus"),
        )
        assertNotEquals(
            UiText.resource(3, "MindTempus"),
            UiText.resource(3, "Other"),
        )
        assertEquals(
            UiText.plural(10, 4, 4),
            UiText.Plural(resId = 10, quantity = 4, args = listOf(4)),
        )
        assertEquals(
            UiText.combined(UiText.resource(1), UiText.resource(2), separator = ", "),
            UiText.Combined(
                parts = listOf(UiText.Resource(1), UiText.Resource(2)),
                separator = ", ",
            ),
        )
    }
}
