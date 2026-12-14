package com.example.data

enum class IpVersion(val label: String) {
  IPv4("IPv4"),
  IPv6("IPv6"),
  UNKNOWN("IP")
}

data class IpLookupResult(
  val ipAddress: String,
  val ipVersion: IpVersion,
  val protocol: String,
  val latencyMs: Long,
  val fetchedAtMillis: Long
)
