package com.youssef.naghma.util

import okhttp3.Request
import org.json.JSONObject

/**
 * Silently checks the latest release of f0uri/yt-audio on GitHub and compares
 * its versionName against the current build. Returns update info when a newer
 * release exists, or null when up to date or the check fails.
 */
object UpdateChecker {

    private const val GITHUB_API =
        "https://api.github.com/repos/f0uri/yt-audio/releases/latest"

    data class UpdateInfo(
        val versionName: String,
        val downloadUrl: String
    )

    fun check(currentVersionName: String): UpdateInfo? {
        return try {
            val req = okhttp3.Request.Builder().url(GITHUB_API).get().build()
            HttpClients.client.newCall(req).execute().use { resp ->
                if (resp.code != 200) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return null
                val obj = JSONObject(body)
                val tag = obj.optString("tag_name", "")
                val version = tag.trimStart('v')
                if (version.isEmpty()) return null
                if (!isNewerVersion(version, currentVersionName)) return null
                val assetUrl = obj.optJSONArray("assets")?.optJSONObject(0)
                    ?.optString("browser_download_url", "") ?: ""
                if (assetUrl.isBlank()) return null
                UpdateInfo(versionName = version, downloadUrl = assetUrl)
            }
        } catch (_: Exception) {
            null
        }
    }
}
