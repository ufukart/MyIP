package com.example.data

object IpResponseParser {
  private val ipv4Regex =
    Regex("""\b(?:(?:25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)\.){3}(?:25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)\b""")

  private val ipv6ExtractRegex =
    Regex("""(?<![0-9a-fA-F:])([0-9a-fA-F]{0,4}:){2,7}[0-9a-fA-F]{0,4}(?![0-9a-fA-F:])""")

  private val hexGroupRegex = Regex("""^[0-9a-fA-F]{1,4}$""")

  fun parse(rawBody: String?): String? {
    if (rawBody.isNullOrBlank()) return null

    val trimmed = rawBody.trim()

    // Fast path for plain-text curl responses like "88.242.114.65\n" or IPv6
    val firstLine = trimmed.lineSequence().firstOrNull()?.trim().orEmpty()
    if (isValidIp(firstLine)) {
      return firstLine
    }

    // Fallback extraction if server responds with HTML, JSON, or wrapper text
    ipv4Regex.find(trimmed)?.value?.let { return it }
    ipv6ExtractRegex
      .findAll(trimmed)
      .map { it.value }
      .firstOrNull { isValidIpv6(it) }
      ?.let { return it }

    // If plain short non-HTML text was returned, surface it cleanly
    if (!trimmed.contains('<') && trimmed.length <= 64 && !trimmed.contains('\n')) {
      return trimmed
    }

    return null
  }

  fun detectVersion(ip: String): IpVersion {
    val value = ip.trim()
    return when {
      ipv4Regex.matches(value) -> IpVersion.IPv4
      isValidIpv6(value) -> IpVersion.IPv6
      else -> IpVersion.UNKNOWN
    }
  }

  private fun isValidIp(candidate: String): Boolean {
    if (candidate.isEmpty() || candidate.length > 45) return false
    return ipv4Regex.matches(candidate) || isValidIpv6(candidate)
  }

  private fun isValidIpv6(candidate: String): Boolean {
    if (!candidate.contains(':') || candidate.length < 2 || candidate.length > 45) return false
    if (candidate.contains(":::")) return false

    val parts = candidate.split("::")
    if (parts.size > 2) return false

    val leftGroups = if (parts[0].isEmpty()) emptyList() else parts[0].split(':')
    val rightGroups =
      if (parts.size == 2 && parts[1].isNotEmpty()) parts[1].split(':') else emptyList()

    val allGroups = leftGroups + rightGroups
    if (allGroups.any { !hexGroupRegex.matches(it) }) return false

    return if (parts.size == 1) {
      leftGroups.size == 8
    } else {
      allGroups.size < 8
    }
  }
}
