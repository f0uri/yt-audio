package com.youssef.naghma.util

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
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
 * Resolves the on-disk file for a stored history path.
 *
 * The stored path is usually a file:// URI into the public Downloads or
 * Music folder, but older entries (or a folder setting changed after the
 * download) may point at the wrong folder, and DownloadManager renames a
 * duplicate download (name-1.m4a / name (1).m4a). So: try the stored path
 * first, then the same file name in both public folders (plus the renamed
 * variants), then the app-private downloads dir. Returns the first existing
 * file, or the stored path itself when nothing exists (so the caller can
 * report "file not found" instead of crashing).
 */
fun resolveHistoryFile(context: Context, filePath: String): File {
    val candidates = mutableListOf<File>()
    val uri = Uri.parse(filePath)
    if (uri.scheme == "file" && !uri.path.isNullOrEmpty()) {
        candidates += File(uri.path!!)
    } else if (filePath.startsWith("/")) {
        candidates += File(filePath)
    }
    val name = filePath.substringAfterLast('/')
    if (name.isNotEmpty()) {
        val publicRoot = Environment.getExternalStorageDirectory()
        candidates += File(publicRoot, "${Environment.DIRECTORY_DOWNLOADS}/$name")
        candidates += File(publicRoot, "${Environment.DIRECTORY_MUSIC}/$name")
        // DownloadManager duplicate renames.
        val base = name.substringBeforeLast('.')
        val ext = name.substringAfterLast('.', "")
        for (suffix in listOf("-1", " (1)", "_1")) {
            val alt = if (ext.isNotEmpty()) "$base$suffix.$ext" else "$base$suffix"
            candidates += File(publicRoot, "${Environment.DIRECTORY_DOWNLOADS}/$alt")
            candidates += File(publicRoot, "${Environment.DIRECTORY_MUSIC}/$alt")
        }
        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let {
            candidates += File(it, name)
        }
    }
    return candidates.firstOrNull { it.exists() }
        ?: candidates.firstOrNull()
        ?: File(name)
}

/**
 * Finds the downloaded file in MediaStore by its display name and returns
 * its content:// URI, or null when MediaStore has no such entry.
 *
 * On Android 15 the player must be fed a content URI (or a file
 * descriptor): a raw path into the public Downloads/Music folder can
 * resolve with File.exists() yet fail to open inside MediaPlayer. The
 * download's own name is tried first, then DownloadManager's duplicate
 * renames (name-1 / name (1) / name_1).
 */
fun findHistoryUri(context: Context, fileName: String): Uri? {
    val names = mutableListOf(fileName)
    val base = fileName.substringBeforeLast('.')
    val ext = fileName.substringAfterLast('.', "")
    if (base != fileName) {
        for (suffix in listOf("-1", " (1)", "_1")) {
            names += if (ext.isNotEmpty()) "$base$suffix.$ext" else "$base$suffix"
        }
    }
    val projection = arrayOf(MediaStore.MediaColumns._ID)
    val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
    val resolver = context.contentResolver
    for (name in names) {
        val args = arrayOf(name)
        try {
            resolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection, selection, args, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    return ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cursor.getLong(0)
                    )
                }
            }
        } catch (_: Exception) {
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                resolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection, selection, args, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        return ContentUris.withAppendedId(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI, cursor.getLong(0)
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }
    }
    return null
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
