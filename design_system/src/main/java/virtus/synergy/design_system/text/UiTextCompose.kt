package virtus.synergy.design_system.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/**
 * Resolves a [UiText] into a localized [String] inside Compose using [stringResource] and
 * [pluralStringResource], recursively resolving any nested [UiText] format arguments.
 */
@Composable
@ReadOnlyComposable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> {
        if (args.isEmpty()) {
            stringResource(id = resId)
        } else {
            val resolvedArgs = arrayOfNulls<Any>(args.size)
            for (index in args.indices) {
                val arg = args[index]
                resolvedArgs[index] = if (arg is UiText) arg.asString() else arg
            }
            @Suppress("UNCHECKED_CAST")
            stringResource(id = resId, formatArgs = resolvedArgs as Array<Any>)
        }
    }
    is UiText.Plural -> {
        if (args.isEmpty()) {
            pluralStringResource(id = resId, count = quantity)
        } else {
            val resolvedArgs = arrayOfNulls<Any>(args.size)
            for (index in args.indices) {
                val arg = args[index]
                resolvedArgs[index] = if (arg is UiText) arg.asString() else arg
            }
            @Suppress("UNCHECKED_CAST")
            pluralStringResource(id = resId, count = quantity, formatArgs = resolvedArgs as Array<Any>)
        }
    }
    is UiText.Combined -> {
        val builder = StringBuilder()
        for (index in parts.indices) {
            if (index > 0 && separator.isNotEmpty()) {
                builder.append(separator)
            }
            builder.append(parts[index].asString())
        }
        builder.toString()
    }
}
