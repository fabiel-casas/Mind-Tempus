package virtus.synergy.journal.editor.toolbar

import virtus.synergy.journal.editor.JournalDetailsState
import virtus.synergy.journal.editor.formatting.ApplyHeadingLevelUseCase
import virtus.synergy.journal.editor.formatting.ToggleInlineStyleUseCase
import virtus.synergy.journal.editor.persistence.EditorMutationResult
import virtus.synergy.journal.editor.persistence.PreservedNonTextBlock
import virtus.synergy.repository.model.note.InlineTextStyle

/**
 * ViewModel delegate encapsulating all editor toolbar state preparation, menu visibility, and
 * tool interaction routing so [virtus.synergy.journal.editor.JournalDetailsViewModel] stays lean.
 */
interface EditorToolbarDelegate {
    fun initialState(): EditorToolbarState

    fun syncWithEditor(
        state: JournalDetailsState,
        dismissMenus: Boolean = true,
    ): JournalDetailsState

    fun onIntent(
        intent: EditorToolbarIntent,
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): EditorMutationResult
}

class EditorToolbarDelegateImpl(
    private val toolbarStateMapper: EditorToolbarStateMapper,
    private val applyHeadingLevel: ApplyHeadingLevelUseCase,
    private val toggleInlineStyle: ToggleInlineStyleUseCase,
) : EditorToolbarDelegate {

    override fun initialState(): EditorToolbarState = toolbarStateMapper.map(
        headingLevel = null,
        activeStyles = emptySet(),
        expandedMenuToolId = null,
    )

    override fun syncWithEditor(
        state: JournalDetailsState,
        dismissMenus: Boolean,
    ): JournalDetailsState {
        val focusedHeadingLevel = state.journalInfo.paragraph
            .firstOrNull { it.isFocused }
            ?.headingLevel
        val expandedMenuToolId = if (dismissMenus) null else state.toolbar.expandedMenuToolId
        return state.copy(
            toolbar = toolbarStateMapper.map(
                headingLevel = focusedHeadingLevel,
                activeStyles = state.activeTypingStyles,
                expandedMenuToolId = expandedMenuToolId,
            ),
        )
    }

    override fun onIntent(
        intent: EditorToolbarIntent,
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): EditorMutationResult = when (intent) {
        is EditorToolbarIntent.ToolClicked -> handleToolClicked(
            toolId = intent.toolId,
            state = state,
            preservedBlocks = preservedBlocks,
        )
        is EditorToolbarIntent.MenuOptionSelected -> handleMenuOptionSelected(
            optionId = intent.optionId,
            state = state,
            preservedBlocks = preservedBlocks,
        )
        is EditorToolbarIntent.MenuDismissed -> handleMenuDismissed(
            toolId = intent.toolId,
            state = state,
            preservedBlocks = preservedBlocks,
        )
    }

    private fun handleToolClicked(
        toolId: EditorToolId,
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): EditorMutationResult {
        if (state.journalInfo.paragraph.none { it.isFocused }) {
            return EditorMutationResult(state, preservedBlocks)
        }

        return when (toolId) {
            EditorToolId.TITLE -> {
                val nextExpanded = if (state.toolbar.expandedMenuToolId == EditorToolId.TITLE) {
                    null
                } else {
                    EditorToolId.TITLE
                }
                val focusedHeadingLevel = state.journalInfo.paragraph
                    .firstOrNull { it.isFocused }
                    ?.headingLevel
                val nextState = state.copy(
                    toolbar = toolbarStateMapper.map(
                        headingLevel = focusedHeadingLevel,
                        activeStyles = state.activeTypingStyles,
                        expandedMenuToolId = nextExpanded,
                    ),
                )
                EditorMutationResult(nextState, preservedBlocks)
            }
            EditorToolId.BOLD -> applyInlineStyle(state, preservedBlocks, InlineTextStyle.BOLD)
            EditorToolId.ITALIC -> applyInlineStyle(state, preservedBlocks, InlineTextStyle.ITALIC)
            EditorToolId.UNDERLINE -> applyInlineStyle(state, preservedBlocks, InlineTextStyle.UNDERLINE)
            EditorToolId.STRIKETHROUGH -> applyInlineStyle(state, preservedBlocks, InlineTextStyle.STRIKETHROUGH)
        }
    }

    private fun handleMenuOptionSelected(
        optionId: EditorMenuOptionId,
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): EditorMutationResult = when (optionId) {
        is EditorMenuOptionId.Heading -> {
            val mutation = applyHeadingLevel(
                state = state,
                preservedBlocks = preservedBlocks,
                level = optionId.level,
            )
            mutation.copy(
                state = syncWithEditor(mutation.state, dismissMenus = true),
            )
        }
    }

    private fun handleMenuDismissed(
        toolId: EditorToolId,
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
    ): EditorMutationResult {
        val shouldClearExpanded = state.toolbar.expandedMenuToolId == toolId ||
            state.toolbar.expandedMenuToolId == null
        val nextState = syncWithEditor(
            state = state.copy(focusRequestVersion = state.focusRequestVersion + 1),
            dismissMenus = shouldClearExpanded,
        )
        return EditorMutationResult(nextState, preservedBlocks)
    }

    private fun applyInlineStyle(
        state: JournalDetailsState,
        preservedBlocks: List<PreservedNonTextBlock>,
        style: InlineTextStyle,
    ): EditorMutationResult {
        val styledState = toggleInlineStyle(state = state, style = style)
        return EditorMutationResult(
            state = syncWithEditor(styledState, dismissMenus = true),
            preservedBlocks = preservedBlocks,
        )
    }
}
