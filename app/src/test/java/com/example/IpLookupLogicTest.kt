package com.example

import com.example.data.IpLookupRepository
import com.example.data.IpLookupResult
import com.example.data.IpResponseParser
import com.example.data.IpVersion
import com.example.ui.IpUiState
import com.example.ui.IpViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IpLookupLogicTest {

  private val dispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `parser handles plain curl IPv4 response with trailing newline`() {
    val parsed = IpResponseParser.parse("88.242.114.65\n")
    assertEquals("88.242.114.65", parsed)
    assertEquals(IpVersion.IPv4, IpResponseParser.detectVersion(parsed!!))
  }

  @Test
  fun `parser extracts IPv4 from HTML fallback response`() {
    val parsed = IpResponseParser.parse("<html><body>Your IP: 185.125.190.42</body></html>")
    assertEquals("185.125.190.42", parsed)
  }

  @Test
  fun `parser handles IPv6 response`() {
    val parsed = IpResponseParser.parse("2001:db8:85a3::8a2e:370:7334\n")
    assertEquals("2001:db8:85a3::8a2e:370:7334", parsed)
    assertEquals(IpVersion.IPv6, IpResponseParser.detectVersion(parsed!!))
  }

  @Test
  fun `parser returns null for empty input`() {
    assertNull(IpResponseParser.parse("   \n  "))
  }

  @Test
  fun `viewModel fetches initial IP and updates on refresh`() = runTest(dispatcher) {
    var callCount = 0
    val fakeRepo =
      object : IpLookupRepository {
        override suspend fun fetchPublicIp(): Result<IpLookupResult> {
          callCount++
          val ip = if (callCount == 1) "78.180.12.45" else "78.180.19.99"
          return Result.success(
            IpLookupResult(
              ipAddress = ip,
              ipVersion = IpVersion.IPv4,
              protocol = "HTTPS",
              latencyMs = 42L,
              fetchedAtMillis = 1_700_000_000_000L
            )
          )
        }
      }

    val viewModel = IpViewModel(fakeRepo)
    advanceUntilIdle()

    val firstState = viewModel.state.value.uiState
    assertTrue(firstState is IpUiState.Success)
    assertEquals("78.180.12.45", (firstState as IpUiState.Success).result.ipAddress)
    assertNull(firstState.previousIp)

    viewModel.refreshIp()
    advanceUntilIdle()

    val refreshedState = viewModel.state.value.uiState as IpUiState.Success
    assertEquals("78.180.19.99", refreshedState.result.ipAddress)
    assertEquals("78.180.12.45", refreshedState.previousIp)
  }
}
