package com.example.checkoutestimator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun newGameButton_navigatesToGameScreen() {
        composeTestRule.onNodeWithText("New Game").performClick()
        composeTestRule.onNodeWithText("Back to Menu").assertIsDisplayed()
        composeTestRule.onNodeWithText("Status: Normal").assertIsDisplayed()
    }

    @Test
    fun aboutButton_navigatesToAboutScreen() {
        composeTestRule.onNodeWithText("About").performClick()
        composeTestRule.onNodeWithText("This is a simple chess app.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText("New Game").assertIsDisplayed()
    }

    @Test
    fun backToMenu_resetsTheGame() {
        // Start a new game
        composeTestRule.onNodeWithText("New Game").performClick()
        composeTestRule.waitForIdle()
        
        // Verify the initial game status
        composeTestRule.onNodeWithText("Status: Normal").assertIsDisplayed()

        // Go back to the menu
        composeTestRule.onNodeWithText("Back to Menu").performClick()
        composeTestRule.waitForIdle()
        
        // Start a new game again
        composeTestRule.onNodeWithText("New Game").performClick()
        composeTestRule.waitForIdle()
        
        // Verify the game screen is shown again with a reset status
        composeTestRule.onNodeWithText("Status: Normal").assertIsDisplayed()
    }
}
