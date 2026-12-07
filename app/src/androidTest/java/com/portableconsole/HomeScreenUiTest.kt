package com.portableconsole

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

/**
 * UI test for what exists today: the Home screen. Library search, game details
 * launch and Settings navigation are placeholders in this build (see README /
 * AppNavigation.kt) and get real UI tests once those screens are implemented —
 * writing tests against placeholders now would only prove the placeholder works,
 * not the feature.
 */
class HomeScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_showsTitleAndAtLeastOneGameSection() {
        composeRule.onNodeWithText("PORTABLE CONSOLE").assertExists()
        composeRule.onNodeWithText("My Games").assertExists()
    }

    @Test
    fun homeScreen_platformsRowIsReachable() {
        composeRule.onNodeWithText("Gaming Platforms").assertExists()
    }
}
