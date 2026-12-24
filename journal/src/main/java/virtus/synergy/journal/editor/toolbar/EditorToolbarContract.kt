package virtus.synergy.journal.editor.toolbar

import androidx.annotation.DrawableRes
import virtus.synergy.design_system.components.atoms.MTBadgeTone
import virtus.synergy.design_system.text.UiText

/**
 * Stable identifiers for every tool rendered in the journal editor's bottom toolbar.
 */
enum class EditorToolId {
    TITLE,
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKETHROUGH,
}

/**
 * Opaque identifiers for selectable options inside a toolbar [EditorToolItem.Menu].
 */
sealed interface EditorMenuOptionId {
    data class Heading(val level: Int?) : EditorMenuOptionId
}

/**
 * Compose-agnostic typography style tokens resolved to [androidx.compose.material3.MaterialTheme.typography]
 * at the Compose boundary.
 */
enum class EditorMenuTextStyle {
    HEADING_1,
    HEADING_2,
    HEADING_3,
    BODY,
}

/**
 * UI-ready model for a single selectable option inside an [EditorToolItem.Menu].
 * All text, selection, divider, badge tone, typography token, and analytics tag decisions are
 * prepared outside Compose so they are 100% unit-testable.
 */
data class EditorToolMenuOption(
    val id: EditorMenuOptionId,
    val label: UiText,
    val badge: UiText? = null,
    val badgeTone: MTBadgeTone = MTBadgeTone.Neutral,
    val textStyle: EditorMenuTextStyle = EditorMenuTextStyle.BODY,
    val isSelected: Boolean = false,
    val selectedContentDescription: UiText = UiText.Empty,
    val hasDividerBefore: Boolean = false,
    val analyticsTag: String,
)

/**
 * Sealed view-type hierarchy representing every item displayed by the editor toolbar.
 * The UI switches purely on this type without inspecting individual tool semantics or formatting text.
 */
sealed interface EditorToolItem {
    val id: EditorToolId

    @get:DrawableRes
    val iconRes: Int
    val contentDescription: UiText
    val isSelected: Boolean
    val analyticsTag: String

    /**
     * Binary toggle button (e.g., Bold, Italic, Underline, Strikethrough).
     */
    data class Toggle(
        override val id: EditorToolId,
        @param:DrawableRes override val iconRes: Int,
        override val contentDescription: UiText,
        override val isSelected: Boolean = false,
        override val analyticsTag: String,
    ) : EditorToolItem

    /**
     * Tool button directly correlated with an anchored dropdown menu of selectable [options]
     * (e.g., Title -> H1 / H2 / H3 / Normal text).
     */
    data class Menu(
        override val id: EditorToolId,
        @param:DrawableRes override val iconRes: Int,
        override val contentDescription: UiText,
        override val isSelected: Boolean = false,
        val isChecked: Boolean = false,
        val isExpanded: Boolean = false,
        val options: List<EditorToolMenuOption>,
        override val analyticsTag: String,
    ) : EditorToolItem
}

/**
 * Complete UI-ready snapshot of the journal editor bottom toolbar.
 */
data class EditorToolbarState(
    val items: List<EditorToolItem> = emptyList(),
    val activeHeadingLevel: Int? = null,
    val expandedMenuToolId: EditorToolId? = null,
) {
    val isHeadingPickerVisible: Boolean
        get() = expandedMenuToolId == EditorToolId.TITLE

    fun item(id: EditorToolId): EditorToolItem? = items.firstOrNull { it.id == id }

    fun isToolSelected(id: EditorToolId): Boolean = item(id)?.isSelected == true
}

/**
 * User actions emitted by the journal editor bottom toolbar and handled by [EditorToolbarDelegate].
 */
sealed interface EditorToolbarIntent {
    data class ToolClicked(val toolId: EditorToolId) : EditorToolbarIntent
    data class MenuOptionSelected(
        val toolId: EditorToolId,
        val optionId: EditorMenuOptionId,
    ) : EditorToolbarIntent
    data class MenuDismissed(val toolId: EditorToolId) : EditorToolbarIntent
}
