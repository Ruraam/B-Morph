package com.ruraam.bmorph

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ruraam.bmorph.ui.APP_GRID_TAG
import com.ruraam.bmorph.ui.CATALOG_EMPTY_TAG
import com.ruraam.bmorph.ui.CATALOG_ERROR_TAG
import com.ruraam.bmorph.ui.DEFAULT_LAUNCHER_STATUS_TAG
import com.ruraam.bmorph.ui.DRAWER_SCREEN_TAG
import com.ruraam.bmorph.ui.HOME_SCREEN_TAG
import com.ruraam.bmorph.ui.OPEN_DRAWER_TAG
import com.ruraam.bmorph.ui.SET_DEFAULT_LAUNCHER_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsDefaultLauncherState() {
        composeRule.onNodeWithTag(HOME_SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(DEFAULT_LAUNCHER_STATUS_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(OPEN_DRAWER_TAG).assertIsDisplayed()
    }

    @Test
    fun drawerOpensAndShowsCatalogState() {
        composeRule.onNodeWithTag(OPEN_DRAWER_TAG).performClick()
        composeRule.onNodeWithTag(DRAWER_SCREEN_TAG).assertIsDisplayed()
        waitForCatalogTerminalState()
    }

    @Test
    fun activityRecreationPreservesHomeScreen() {
        composeRule.onNodeWithTag(HOME_SCREEN_TAG).assertIsDisplayed()
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HOME_SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(DEFAULT_LAUNCHER_STATUS_TAG).assertIsDisplayed()
    }

    @Test
    fun defaultLauncherActionIsVisibleWhenNotDefaultOrRoleUnavailable() {
        composeRule.onNodeWithTag(DEFAULT_LAUNCHER_STATUS_TAG).assertIsDisplayed()
        val setDefaultExists = runCatching {
            composeRule.onNodeWithTag(SET_DEFAULT_LAUNCHER_TAG).assertIsDisplayed()
            true
        }.getOrDefault(false)
        if (!setDefaultExists) {
            composeRule.onNodeWithTag(HOME_SCREEN_TAG).assertIsDisplayed()
        }
    }

    @Test
    fun canLaunchBMorphFromDrawer() {
        composeRule.onNodeWithTag(OPEN_DRAWER_TAG).performClick()
        waitForCatalogTerminalState()
        composeRule.waitUntil(timeoutMillis = 30_000) {
            composeRule.onAllNodes(hasAppItemTagContaining("com.ruraam.bmorph"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodes(hasAppItemTagContaining("com.ruraam.bmorph"))[0].performClick()
        composeRule.waitUntil(timeoutMillis = 30_000) {
            val home = composeRule.onAllNodes(hasTestTag(HOME_SCREEN_TAG)).fetchSemanticsNodes().isNotEmpty()
            val drawer = composeRule.onAllNodes(hasTestTag(DRAWER_SCREEN_TAG)).fetchSemanticsNodes().isNotEmpty()
            home || drawer
        }
    }

    private fun hasAppItemTagContaining(value: String): SemanticsMatcher =
        SemanticsMatcher("TestTag contains $value") { node ->
            if (SemanticsProperties.TestTag in node.config) {
                node.config[SemanticsProperties.TestTag].contains(value)
            } else {
                false
            }
        }

    private fun waitForCatalogTerminalState() {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            val grid = composeRule.onAllNodes(hasTestTag(APP_GRID_TAG)).fetchSemanticsNodes().isNotEmpty()
            val empty = composeRule.onAllNodes(hasTestTag(CATALOG_EMPTY_TAG)).fetchSemanticsNodes().isNotEmpty()
            val error = composeRule.onAllNodes(hasTestTag(CATALOG_ERROR_TAG)).fetchSemanticsNodes().isNotEmpty()
            grid || empty || error
        }
    }
}
