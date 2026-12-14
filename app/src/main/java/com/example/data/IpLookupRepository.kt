package com.example.data

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request

interface IpLookupRepository {
  suspend fun fetchPublicIp(): Result<IpLookupResult>
}

class ZumboIpRepository(
  private val client: OkHttpClient = createDefaultClient()
) : IpLookupRepository {

  @Volatile
  private var preferredScheme: String = SCHEME_HTTPS

  override suspend fun fetchPublicIp(): Result<IpLookupResult> = withContext(Dispatchers.IO) {
    val schemesToTry =
      if (preferredScheme == SCHEME_HTTP) {
        listOf(SCHEME_HTTP, SCHEME_HTTPS)
      } else {
        listOf(SCHEME_HTTPS, SCHEME_HTTP)
      }

    var lastError: Throwable? = null

    for (scheme in schemesToTry) {
      val attempt = executeCurlRequest(scheme)
      if (attempt.isSuccess) {
        preferredScheme = scheme
        return@withContext attempt
      }
      lastError = attempt.exceptionOrNull()
    }

    Result.failure(lastError ?: IOException("Unable to reach $TARGET_HOST"))
  }

  private fun executeCurlRequest(scheme: String): Result<IpLookupResult> {
    val url = "$scheme://$TARGET_HOST/"
    val request =
      Request.Builder()
        .url(url)
        .get()
        .cacheControl(CacheControl.FORCE_NETWORK)
        .header("User-Agent", CURL_USER_AGENT)
        .header("Accept", "*/*")
        .build()

    val startNanos = System.nanoTime()
    return try {
      client.newCall(request).execute().use { response ->
        val elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos).coerceAtLeast(1L)
        if (!response.isSuccessful) {
          return Result.failure(IOException("HTTP ${response.code}"))
        }
        val bodyText = response.body?.string()
        val parsedIp =
          IpResponseParser.parse(bodyText)
            ?: return Result.failure(IOException("Empty or invalid IP response"))

        val finalProtocol =
          if (response.request.url.isHttps) "HTTPS" else "HTTP"

        Result.success(
          IpLookupResult(
            ipAddress = parsedIp,
            ipVersion = IpResponseParser.detectVersion(parsedIp),
            protocol = finalProtocol,
            latencyMs = elapsedMs,
            fetchedAtMillis = System.currentTimeMillis()
          )
        )
      }
    } catch (e: IOException) {
      Result.failure(e)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  companion object {
    const val TARGET_HOST = "ip.zumbo.net"
    private const val SCHEME_HTTPS = "https"
    private const val SCHEME_HTTP = "http"
    private const val CURL_USER_AGENT = "curl/8.7.1"

    fun createDefaultClient(): OkHttpClient =
      OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .callTimeout(8, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()
  }
}
