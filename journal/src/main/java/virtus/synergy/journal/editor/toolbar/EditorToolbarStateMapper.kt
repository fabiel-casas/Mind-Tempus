package virtus.synergy.journal.editor.toolbar

import androidx.annotation.StringRes
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.atoms.MTBadgeTone
import virtus.synergy.design_system.text.UiText
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * Pure-Kotlin stateless mapper that prepares the complete UI-ready [EditorToolbarState]
 * — including tool view types, [UiText] labels/content descriptions, selection states, menu
 * expansion, correlated heading menu options, divider placement, badge tones, typography tokens,
 * and analytics tags.
 */
class EditorToolbarStateMapper {

    fun map(
        headingLevel: Int?,
        activeStyles: Set<InlineTextStyle>,
        expandedMenuToolId: EditorToolId? = null,
    ): EditorToolbarState {
        val isTitleSelected = headingLevel != null
        val isTitleExpanded = expandedMenuToolId == EditorToolId.TITLE
        val headingOptions = buildHeadingOptions(activeHeadingLevel = headingLevel)
        val activeHeadingOption = headingOptions.firstOrNull { option ->
            option.isSelected && option.id != EditorMenuOptionId.Heading(null)
        }
        val titleBaseLabel = UiText.resource(R.string.tools_text_formating_title)
        val titleContentDescription = if (activeHeadingOption != null) {
            UiText.combined(
                titleBaseLabel,
                activeHeadingOption.label,
                separator = ", ",
            )
        } else {
            titleBaseLabel
        }

        val items: List<EditorToolItem> = listOf(
            EditorToolItem.Menu(
                id = EditorToolId.TITLE,
                iconRes = R.drawable.ic_text_formatting_title,
                contentDescription = titleContentDescription,
                isSelected = isTitleSelected,
                isChecked = isTitleSelected || isTitleExpanded,
                isExpanded = isTitleExpanded,
                options = headingOptions,
                analyticsTag = "title",
            ),
            EditorToolItem.Toggle(
                id = EditorToolId.BOLD,
                iconRes = R.drawable.ic_text_formatting_bold,
                contentDescription = UiText.resource(R.string.tools_text_formating_bold),
                isSelected = InlineTextStyle.BOLD in activeStyles,
                analyticsTag = "bold",
            ),
            EditorToolItem.Toggle(
                id = EditorToolId.ITALIC,
                iconRes = R.drawable.ic_text_formatting_italic,
                contentDescription = UiText.resource(R.string.tools_text_formating_italic),
                isSelected = InlineTextStyle.ITALIC in activeStyles,
                analyticsTag = "italic",
            ),
            EditorToolItem.Toggle(
                id = EditorToolId.UNDERLINE,
                iconRes = R.drawable.ic_text_formatting_underline,
                contentDescription = UiText.resource(R.string.tools_text_formating_underline),
                isSelected = InlineTextStyle.UNDERLINE in activeStyles,
                analyticsTag = "underline",
            ),
            EditorToolItem.Toggle(
                id = EditorToolId.STRIKETHROUGH,
                iconRes = R.drawable.ic_text_formatting_strikethrough,
                contentDescription = UiText.resource(R.string.tools_text_formating_strikethrough),
                isSelected = InlineTextStyle.STRIKETHROUGH in activeStyles,
                analyticsTag = "strikethrough",
            ),
        )

        return EditorToolbarState(
            items = items,
            activeHeadingLevel = headingLevel,
            expandedMenuToolId = expandedMenuToolId,
        )
    }

    private fun buildHeadingOptions(
        activeHeadingLevel: Int?,
    ): List<EditorToolMenuOption> = headingOptionSpecs.map { spec ->
        val isSelected = activeHeadingLevel == spec.level
        EditorToolMenuOption(
            id = EditorMenuOptionId.Heading(spec.level),
            label = UiText.resource(spec.labelRes),
            badge = spec.badgeRes?.let(UiText::resource),
            badgeTone = if (isSelected) MTBadgeTone.Primary else MTBadgeTone.Neutral,
            textStyle = spec.textStyle,
            isSelected = isSelected,
            selectedContentDescription = selectedOptionDescription,
            hasDividerBefore = spec.hasDividerBefore,
            analyticsTag = spec.analyticsTag,
        )
    }

    private data class HeadingOptionSpec(
        val level: Int?,
        @param:StringRes val labelRes: Int,
        @param:StringRes val badgeRes: Int?,
        val textStyle: EditorMenuTextStyle,
        val hasDividerBefore: Boolean,
        val analyticsTag: String,
    )

    private companion object {
        val selectedOptionDescription: UiText = UiText.resource(R.string.tools_heading_selected)

        val headingOptionSpecs = listOf(
            HeadingOptionSpec(
                level = 1,
                labelRes = R.string.tools_heading_h1,
                badgeRes = R.string.tools_heading_badge_h1,
                textStyle = EditorMenuTextStyle.HEADING_1,
                hasDividerBefore = false,
                analyticsTag = "headingH1",
            ),
            HeadingOptionSpec(
                level = 2,
                labelRes = R.string.tools_heading_h2,
                badgeRes = R.string.tools_heading_badge_h2,
                textStyle = EditorMenuTextStyle.HEADING_2,
                hasDividerBefore = false,
                analyticsTag = "headingH2",
            ),
            HeadingOptionSpec(
                level = 3,
                labelRes = R.string.tools_heading_h3,
                badgeRes = R.string.tools_heading_badge_h3,
                textStyle = EditorMenuTextStyle.HEADING_3,
                hasDividerBefore = false,
                analyticsTag = "headingH3",
            ),
            HeadingOptionSpec(
                level = null,
                labelRes = R.string.tools_heading_body,
                badgeRes = null,
                textStyle = EditorMenuTextStyle.BODY,
                hasDividerBefore = true,
                analyticsTag = "headingBody",
            ),
        )
    }
}
