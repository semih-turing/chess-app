package com.example.checkoutestimator

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class FenScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val testFen = "r1bqkbnr/p1pp1ppp/1pn5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 2 4"

    @Test
    fun fenButton_andScreen_areDisplayed() {
        composeTestRule.onNodeWithText("Load from FEN").assertIsDisplayed()
        composeTestRule.onNodeWithText("Load from FEN").performClick()
        composeTestRule.onNodeWithText("Enter FEN String").assertIsDisplayed()
        composeTestRule.onNodeWithText("FEN").assertIsDisplayed()
    }

    @Test
    fun fenInputField_acceptsText() {
        composeTestRule.onNodeWithText("Load from FEN").performClick()
        composeTestRule.onNodeWithText("FEN").performTextClearance()
        composeTestRule.onNodeWithText("FEN").performTextInput(testFen)
        composeTestRule.onNodeWithText(testFen).assertIsDisplayed()
    }

    @Test
    fun loadGame_fromFen_displaysBoard() {
        composeTestRule.onNodeWithText("Load from FEN").performClick()
        composeTestRule.onNodeWithText("FEN").performTextClearance()
        composeTestRule.onNodeWithText("FEN").performTextInput(testFen)
        composeTestRule.onNodeWithText("Load Game").performClick()
        composeTestRule.onNodeWithText("Status: Normal").assertIsDisplayed()
    }

    @Test
    fun backButton_fromFenScreen_returnsToMenu() {
        composeTestRule.onNodeWithText("Load from FEN").performClick()
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText("New Game").assertIsDisplayed()
    }

}