package com.youssef.naghma.util

import okhttp3.Request
import org.json.JSONObject

/**
 * Silently checks the latest release of f0uri/yt-audio on GitHub and compares
 * its versionName against the current build. Returns a CheckResult: Available
 * with update info when a newer release exists, UpToDate when current, or
 * Failed when the check itself fails.
 */
object UpdateChecker {

    private const val GITHUB_API =
        "https://api.github.com/repos/f0uri/yt-audio/releases/latest"

    data class UpdateInfo(
        val versionName: String,
        val downloadUrl: String
    )

    /**
     * Outcome of an update check. UpToDate and Failed both used to come
     * back as null, so the app could not tell the user "no update" apart
     * from a failed check.
     */
    sealed interface CheckResult {
        data object UpToDate : CheckResult
        data class Available(val info: UpdateInfo) : CheckResult
        data object Failed : CheckResult
    }

    fun check(currentVersionName: String): CheckResult {
        return try {
            val req = okhttp3.Request.Builder().url(GITHUB_API).get().build()
            HttpClients.client.newCall(req).execute().use { resp ->
                if (resp.code != 200) return CheckResult.Failed
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return CheckResult.Failed
                val obj = JSONObject(body)
                val tag = obj.optString("tag_name", "")
                val version = tag.trimStart('v')
                if (version.isEmpty()) return CheckResult.Failed
                if (!isNewerVersion(version, currentVersionName)) return CheckResult.UpToDate
                val assetUrl = obj.optJSONArray("assets")?.optJSONObject(0)
                    ?.optString("browser_download_url", "") ?: ""
                if (assetUrl.isBlank()) return CheckResult.Failed
                CheckResult.Available(UpdateInfo(versionName = version, downloadUrl = assetUrl))
            }
        } catch (_: Exception) {
            CheckResult.Failed
        }
    }
}
