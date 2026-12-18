package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `main activity launches and member login loads dashboard with top nav and subscreens`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertExists()
    composeTestRule.onNodeWithTag("member_name_input").performScrollTo().performTextInput("Chitungu")
    composeTestRule.onNodeWithTag("member_login_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("top_nav_dashboard").assertExists()
    composeTestRule.onNodeWithTag("join_whatsapp_group_button").assertExists()
    composeTestRule.onNodeWithTag("view_reports_button").assertExists()
    composeTestRule.onNodeWithTag("view_member_button").assertExists()

    composeTestRule.onNodeWithTag("top_nav_view_member").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("view_member_search_button").assertExists()

    composeTestRule.onNodeWithTag("top_nav_auto_reports").performScrollTo().performClick()
    composeTestRule.waitForIdle()
  }
}
