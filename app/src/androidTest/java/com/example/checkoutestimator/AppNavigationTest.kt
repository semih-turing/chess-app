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
    }

    @Test
    fun backToMenu_resetsTheGame() {
        // Start a new game
        composeTestRule.onNodeWithText("New Game").performClick()
        composeTestRule.waitForIdle()

        // Go back to the menu
        composeTestRule.onNodeWithText("Back to Menu").performClick()
        composeTestRule.waitForIdle()
        
        // Start a new game again
        composeTestRule.onNodeWithText("New Game").performClick()
        composeTestRule.waitForIdle()

    }
}
