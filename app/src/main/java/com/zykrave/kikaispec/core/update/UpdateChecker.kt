package com.zykrave.kikaispec.core.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String
)

object UpdateChecker {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/zykrave/kikaispec/releases/latest"
    private const val GITHUB_API_VERSION = "2026-03-10"
    private const val USER_AGENT = "KikaiSpec-Android"
    private const val TIMEOUT_MS = 5000

    suspend fun checkLatestRelease(currentVersion: String): AppUpdateInfo? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(LATEST_RELEASE_URL)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", GITHUB_API_VERSION)
                    setRequestProperty("User-Agent", USER_AGENT)
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)

                val tagName = json.optString("tag_name").trim()
                val latestVersion = normalizeVersion(tagName)
                val normalizedCurrent = normalizeVersion(currentVersion)

                if (latestVersion.isEmpty() || !isNewerVersion(latestVersion, normalizedCurrent)) {
                    return@withContext null
                }

                val releasePageUrl = json.optString("html_url").trim()
                val releaseNotes = json.optString("body").trim()
                val apkUrl = findApkDownloadUrl(json)
                val downloadUrl = apkUrl.ifBlank { releasePageUrl }

                if (downloadUrl.isBlank()) {
                    return@withContext null
                }

                AppUpdateInfo(
                    latestVersion = latestVersion,
                    releaseNotes = releaseNotes,
                    downloadUrl = downloadUrl,
                    releasePageUrl = releasePageUrl
                )
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    private fun findApkDownloadUrl(releaseJson: JSONObject): String {
        val assets = releaseJson.optJSONArray("assets") ?: return ""
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            if (name.endsWith(".apk", ignoreCase = true)) {
                val url = asset.optString("browser_download_url").trim()
                if (url.isNotEmpty()) return url
            }
        }
        return ""
    }

    private fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    private fun parseVersionParts(version: String): List<Int> {
        val core = version.substringBefore('-').substringBefore('+')
        return core.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = parseVersionParts(latest)
        val currentParts = parseVersionParts(current)
        val maxLen = maxOf(latestParts.size, currentParts.size, 3)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }
}
