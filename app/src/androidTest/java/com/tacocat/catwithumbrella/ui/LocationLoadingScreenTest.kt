package com.tacocat.catwithumbrella.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.weather.LocationRefreshError
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationLoadingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsLocationLoadingMessage() {
        composeTestRule.setContent {
            CatTheme {
                LocationLoadingScreen()
            }
        }

        composeTestRule.onNodeWithText("Finding location").assertIsDisplayed()
        composeTestRule.onNodeWithText("GETTING YOUR LOCATION").assertIsDisplayed()
    }

    @Test
    fun showsAppIcon() {
        composeTestRule.setContent {
            CatTheme {
                LocationLoadingScreen()
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Cat under an umbrella app icon")
            .assertIsDisplayed()
    }

    @Test
    fun doesNotShowRefreshLocationOption() {
        composeTestRule.setContent {
            CatTheme {
                LocationLoadingScreen()
            }
        }

        composeTestRule.onAllNodesWithText("Use current location").assertCountEquals(0)
    }

    @Test
    fun showsRefreshOptionWhenLocationIsUnavailable() {
        var refreshRequested = false
        composeTestRule.setContent {
            CatTheme {
                LocationLoadingScreen(
                    locationRefreshError = LocationRefreshError.Unavailable,
                    onRefreshLocation = { refreshRequested = true },
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Refresh location")
            .assertIsDisplayed()
            .performClick()
        assertTrue(refreshRequested)
    }
}
