package com.ruraam.bmorph

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ruraam.bmorph.ui.NORMALIZED_OUTPUT_TAG
import com.ruraam.bmorph.ui.PHASE0_SCREEN_TAG
import com.ruraam.bmorph.ui.PHASE0_TITLE_TAG
import com.ruraam.bmorph.ui.SAMPLE_INPUT_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun phase0ScreenIsDisplayed() {
        composeRule.onNodeWithTag(PHASE0_SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(PHASE0_TITLE_TAG).assertTextEquals("B-Morph")
    }

    @Test
    fun normalizationDiagnosticUpdates() {
        composeRule.onNodeWithTag(SAMPLE_INPUT_TAG).performTextClearance()
        composeRule.onNodeWithTag(SAMPLE_INPUT_TAG).performTextInput("Café  au lait")
        composeRule.onNodeWithTag(NORMALIZED_OUTPUT_TAG).assertTextEquals("cafe au lait")
    }
}
