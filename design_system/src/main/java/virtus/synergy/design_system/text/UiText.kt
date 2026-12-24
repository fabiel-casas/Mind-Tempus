package virtus.synergy.design_system.text

import android.content.Context
import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/**
 * Compose- and Context-free wrapper for user-visible text prepared in the ViewModel / Mapper
 * layer and resolved only at the UI boundary (Compose [asString] or Android [Context]).
 *
 * Lives in `:design_system` (`virtus.synergy.design_system.text`) alongside MindTempus's localized
 * string resources and Compose resolver. All variants use structural value equality (`List` instead
 * of `Array`) so [UiText] values are safe inside immutable MVI states and JUnit assertions.
 */
sealed interface UiText {

    /**
     * A raw, already-formatted runtime string (e.g., user input, emoji, or formatted date).
     */
    data class Dynamic(val value: String) : UiText

    /**
     * An Android string resource with optional format arguments.
     * Any argument that is itself a [UiText] is resolved recursively before formatting.
     */
    data class Resource(
        @param:StringRes val resId: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    /**
     * An Android plurals resource selected by [quantity] with optional format arguments.
     * Any argument that is itself a [UiText] is resolved recursively before formatting.
     */
    data class Plural(
        @param:PluralsRes val resId: Int,
        val quantity: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    /**
     * Multiple [UiText] segments concatenated in order with [separator].
     */
    data class Combined(
        val parts: List<UiText>,
        val separator: String = "",
    ) : UiText

    fun asString(context: Context): String = asString(context.resources)

    fun asString(resources: Resources): String = resolve(
        resolveString = { resId, args ->
            if (args.isEmpty()) {
                resources.getString(resId)
            } else {
                resources.getString(resId, *args)
            }
        },
        resolvePlural = { resId, quantity, args ->
            if (args.isEmpty()) {
                resources.getQuantityString(resId, quantity)
            } else {
                resources.getQuantityString(resId, quantity, *args)
            }
        },
    )

    companion object {
        val Empty: UiText = Dynamic("")

        fun dynamic(value: String): UiText = Dynamic(value)

        fun resource(
            @StringRes resId: Int,
            vararg args: Any,
        ): UiText = Resource(resId = resId, args = args.toList())

        fun plural(
            @PluralsRes resId: Int,
            quantity: Int,
            vararg args: Any,
        ): UiText = Plural(resId = resId, quantity = quantity, args = args.toList())

        fun combined(
            vararg parts: UiText,
            separator: String = "",
        ): UiText = Combined(parts = parts.toList(), separator = separator)
    }
}

internal fun UiText.resolve(
    resolveString: (resId: Int, args: Array<out Any>) -> String,
    resolvePlural: (resId: Int, quantity: Int, args: Array<out Any>) -> String,
): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> {
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.resolve(resolveString, resolvePlural) else arg
        }.toTypedArray()
        resolveString(resId, resolvedArgs)
    }
    is UiText.Plural -> {
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.resolve(resolveString, resolvePlural) else arg
        }.toTypedArray()
        resolvePlural(resId, quantity, resolvedArgs)
    }
    is UiText.Combined -> parts.joinToString(separator = separator) { part ->
        part.resolve(resolveString, resolvePlural)
    }
}
