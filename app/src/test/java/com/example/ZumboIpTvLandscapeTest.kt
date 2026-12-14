package com.example

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.IpLookupResult
import com.example.data.IpVersion
import com.example.ui.IpDashboardState
import com.example.ui.IpUiState
import com.example.ui.ZumboIpScreen
import com.example.ui.theme.ZumboIpTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w960dp-h540dp-land-television-xhdpi")
class ZumboIpTvLandscapeTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun `google tv 16x9 landscape fits hero IP and all action buttons on single screen without clipping`() {
    val sampleState =
      IpDashboardState(
        uiState =
          IpUiState.Success(
            result =
              IpLookupResult(
                ipAddress = "88.242.114.65",
                ipVersion = IpVersion.IPv4,
                protocol = "HTTPS",
                latencyMs = 38L,
                fetchedAtMillis = 1_700_000_000_000L
              ),
            previousIp = "88.242.110.12"
          )
      )

    composeRule.setContent {
      ZumboIpTheme {
        ZumboIpScreen(
          state = sampleState,
          onRefresh = {},
          onCycleAutoRefresh = {}
        )
      }
    }

    val rootBounds = composeRule.onNodeWithTag("ip_display_card").getUnclippedBoundsInRoot()
    val ipNode = composeRule.onNodeWithTag("ip_address_text")
    val ipBounds = ipNode.getUnclippedBoundsInRoot()
    val refreshBounds = composeRule.onNodeWithTag("refresh_button").getUnclippedBoundsInRoot()
    val copyBounds = composeRule.onNodeWithTag("copy_ip_button").getUnclippedBoundsInRoot()
    val autoBounds = composeRule.onNodeWithTag("auto_refresh_button").getUnclippedBoundsInRoot()

    val debugSummary =
      "card=$rootBounds, ip=$ipBounds, refresh=$refreshBounds, copy=$copyBounds, auto=$autoBounds"

    assertTrue(
      "IP must have positive size: $debugSummary",
      (ipBounds.bottom - ipBounds.top) > 0.dp && (ipBounds.right - ipBounds.left) > 0.dp
    )
    assertTrue("IP bottom must fit within 540dp TV height: $debugSummary", ipBounds.bottom <= 540.dp)
    assertTrue("Refresh button bottom must fit within 540dp TV height: $debugSummary", refreshBounds.bottom <= 540.dp)
    assertTrue("Copy button bottom must fit within 540dp TV height: $debugSummary", copyBounds.bottom <= 540.dp)
    assertTrue("Auto-refresh button bottom must fit within 540dp TV height: $debugSummary", autoBounds.bottom <= 540.dp)

    ipNode.assertIsDisplayed()
    composeRule.onNodeWithTag("refresh_button").assertIsDisplayed()
    composeRule.onNodeWithTag("copy_ip_button").assertIsDisplayed()
    composeRule.onNodeWithTag("auto_refresh_button").assertIsDisplayed()

    // Action buttons must sit neatly on the same horizontal row on Google TV landscape
    assertEquals("Refresh and Copy buttons should align horizontally ($debugSummary)", refreshBounds.top.value, copyBounds.top.value, 4f)
    assertEquals("Refresh and Auto buttons should align horizontally ($debugSummary)", refreshBounds.top.value, autoBounds.top.value, 4f)
  }

  @Test
  fun `copy button copies public IP to Android clipboard and shows confirmation`() {
    val sampleState =
      IpDashboardState(
        uiState =
          IpUiState.Success(
            result =
              IpLookupResult(
                ipAddress = "185.125.190.42",
                ipVersion = IpVersion.IPv4,
                protocol = "HTTPS",
                latencyMs = 45L,
                fetchedAtMillis = 1_700_000_000_000L
              )
          )
      )

    composeRule.setContent {
      ZumboIpTheme {
        ZumboIpScreen(
          state = sampleState,
          onRefresh = {},
          onCycleAutoRefresh = {}
        )
      }
    }

    composeRule.onNodeWithTag("copy_ip_button").performClick()

    val context = ApplicationProvider.getApplicationContext<Context>()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    assertEquals("185.125.190.42", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
    composeRule.onNodeWithText("Kopyalandı").assertIsDisplayed()
  }
}
