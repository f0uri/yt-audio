package com.youssef.naghma.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Returns true when the given string looks like a YouTube video link.
 * Supports both youtu.be short links and full youtube.com watch URLs.
 */
fun isYouTubeUrl(url: String): Boolean {
    val normalized = url.trim().lowercase()
    return normalized.contains("youtube.com") || normalized.contains("youtu.be")
}

/**
 * Sanitizes a video title into a safe file name by removing characters that
 * are not allowed on file systems, collapsing whitespace and capping length.
 */
fun sanitizeFileName(title: String): String {
    val cleaned = title.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
    val collapsed = cleaned.replace(Regex("\\s+"), " ")
    return when {
        collapsed.isEmpty() -> "audio"
        collapsed.length > 80 -> collapsed.substring(0, 80)
        else -> collapsed
    }
}

/**
 * Formats a duration in seconds as either H:MM:SS or MM:SS.
 */
fun formatDuration(totalSeconds: Long): String {
    if (totalSeconds <= 0) return ""
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

/**
 * Formats an epoch-millis timestamp into a readable Arabic date-time string.
 */
fun formatDate(millis: Long): String {
    return try {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar"))
        sdf.format(Date(millis))
    } catch (_: Exception) {
        ""
    }
}

/**
 * Extracts the numeric segments of a version string, e.g. "v1.2.3" -> [1, 2, 3].
 */
fun parseVersion(version: String): List<Int> {
    return Regex("\\d+").findAll(version).map { it.value.toInt() }.toList()
}

/**
 * Returns true when [release] is strictly newer than [current] by numeric
 * segment comparison (e.g. "1.2.0" > "1.0.0").
 */
fun isNewerVersion(release: String, current: String): Boolean {
    val r = parseVersion(release)
    val c = parseVersion(current)
    if (r.isEmpty() || c.isEmpty()) return false
    val max = maxOf(r.size, c.size)
    for (i in 0 until max) {
        val rv = r.getOrElse(i) { 0 }
        val cv = c.getOrElse(i) { 0 }
        if (rv != cv) return rv > cv
    }
    return false
}

/**
 * Resolves the on-disk file for a stored history path, handling the
 * scoped DownloadManager file:/// pattern used by the provider.
 */
fun resolveHistoryFile(context: Context, filePath: String): File {
    val uri = Uri.parse(filePath)
    return if (uri.scheme == "file") {
        File(uri.path ?: "")
    } else {
        File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            filePath.substringAfterLast('/')
        )
    }
}

/**
 * Formats a byte count into a readable Arabic size string.
 */
fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "—"
    val mb = bytes / (1024.0 * 1024.0)
    if (mb < 1) {
        val kb = bytes / 1024.0
        return String.format(Locale.US, "%.0f ك.ب", kb)
    }
    return String.format(Locale.US, "%.1f م.ب", mb)
}
