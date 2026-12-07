package com.youssef.naghma.util

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.youssef.naghma.data.VideoInfo
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.stream.StreamInfo
import java.io.File

/**
 * Extracts video metadata and audio URL from a YouTube link via NewPipe
 * Extractor, then hands the download off to Android's DownloadManager.
 *
 * All heavy work (extraction) must be called from a background coroutine.
 */
object DownloadEngine {

    /**
     * Initializes NewPipe once with the OkHttp-backed downloader.
     * Call from a background coroutine or before any extraction.
     */
    private var initialized = false

    fun init() {
        if (!initialized) {
            NewPipe.init(HttpClients.downloader)
            initialized = true
        }
    }

    /**
     * Extracts a [VideoInfo] for the given YouTube URL. Must run off-main.
     */
    fun extractInfo(url: String): VideoInfo {
        init()
        val info = StreamInfo.getInfo(url)
        val audioUrl = pickBestAudioUrl(info)
        val thumbnail = info.thumbnails.firstOrNull()?.url ?: ""
        return VideoInfo(
            title = info.name,
            thumbnailUrl = thumbnail,
            durationSeconds = info.duration,
            audioUrl = audioUrl
        )
    }

    private fun pickBestAudioUrl(info: StreamInfo): String {
        val candidates = info.audioStreams.filter { it.isUrl }
        if (candidates.isEmpty()) {
            throw java.io.IOException("لا يوجد مسار صوتي متاح لهذا الفيديو")
        }
        val preferred = candidates.filter { it.format == MediaFormat.M4A }
        val chosen = if (preferred.isNotEmpty()) {
            preferred.maxByOrNull { it.averageBitrate } ?: candidates.first()
        } else {
            candidates.maxByOrNull { it.averageBitrate } ?: candidates.first()
        }
        return chosen.content
    }

    /**
     * Queues an m4a audio download into the Downloads folder (or the Music
     * folder when [musicFolder] is on). Returns the DownloadManager enqueue id.
     */
    fun startDownload(context: Context, video: VideoInfo, musicFolder: Boolean = false): Long {
        val fileName = sanitizeFileName(video.title) + ".m4a"
        val dir = if (musicFolder) {
            Environment.DIRECTORY_MUSIC
        } else {
            Environment.DIRECTORY_DOWNLOADS
        }
        val request = DownloadManager.Request(Uri.parse(video.audioUrl)).apply {
            setTitle(video.title)
            setDestinationInExternalPublicDir(
                dir,
                fileName
            )
            setMimeType("audio/mp4")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        return dm.enqueue(request)
    }

    fun fileNameFor(title: String): String = sanitizeFileName(title) + ".m4a"

    fun downloadsDir(musicFolder: Boolean = false): File =
        File(
            Environment.getExternalStorageDirectory(),
            if (musicFolder) Environment.DIRECTORY_MUSIC
            else Environment.DIRECTORY_DOWNLOADS
        )
}
