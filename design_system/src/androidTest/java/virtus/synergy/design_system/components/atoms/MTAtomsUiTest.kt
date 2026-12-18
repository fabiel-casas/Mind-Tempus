package virtus.synergy.design_system.components.atoms

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import virtus.synergy.design_system.theme.MindTempusTheme

class MTAtomsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonFiresClickOnlyWhenEnabledAndNotLoading() {
        var clicks = 0
        composeRule.setContent {
            MindTempusTheme {
                MTButton(text = "Save", onClick = { clicks++ })
                MTButton(text = "Saving", onClick = { clicks++ }, loading = true)
            }
        }

        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithText("Saving").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun chipsAndCardInvokeCallbacks() {
        var chipClicks = 0
        var cardClicks = 0
        composeRule.setContent {
            MindTempusTheme {
                MTFilterChip(label = "Week", selected = true, onClick = { chipClicks++ })
                MTCard(onClick = { cardClicks++ }) {
                    Text(text = "Entry Summary")
                }
            }
        }

        composeRule.onNodeWithText("Week").performClick()
        composeRule.onNodeWithText("Entry Summary").performClick()

        assertEquals(1, chipClicks)
        assertEquals(1, cardClicks)
    }

    @Test
    fun textFieldDisplaysErrorAndEmojiBadgeExposesContentDescription() {
        composeRule.setContent {
            MindTempusTheme {
                MTTextField(
                    value = "",
                    onValueChange = {},
                    label = "Custom emotion",
                    errorText = "Name is required",
                )
                MTEmojiBadge(
                    emoji = "😊",
                    emotionalLevel = 4,
                    contentDescription = "Moderately positive mood",
                )
            }
        }

        composeRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Moderately positive mood").assertIsDisplayed()
    }
}
