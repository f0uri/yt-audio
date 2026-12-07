package com.youssef.naghma

import android.app.Application
import android.content.Context
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youssef.naghma.data.HistoryItem
import com.youssef.naghma.data.HistoryStore
import com.youssef.naghma.data.VideoInfo
import com.youssef.naghma.util.DownloadEngine
import com.youssef.naghma.util.UpdateChecker
import com.youssef.naghma.util.formatDate
import com.youssef.naghma.util.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Small settings store (SharedPreferences), for the Settings tab. */
object SettingsStore {
    private const val PREFS = "naghma_settings"
    private const val KEY_AUTO_DOWNLOAD = "auto_download"
    private const val KEY_MUSIC_FOLDER = "music_folder"
    private const val KEY_NOTIFY = "notify_on_finish"
    private const val KEY_THEME = "theme_override" // "light" | "dark" | null (system)
    private const val KEY_PENDING_UPDATE_ID = "pending_update_id"
    private const val KEY_PENDING_UPDATE_VERSION = "pending_update_version"

    // DownloadManager id + version of an update APK that finished
    // downloading but has not been installed yet. Persisted so the
    // in-app install button survives the app being closed or killed
    // while the download runs.
    fun pendingUpdateId(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_PENDING_UPDATE_ID, -1L)

    fun setPendingUpdateId(context: Context, id: Long) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_PENDING_UPDATE_ID, id).apply()

    fun pendingUpdateVersion(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PENDING_UPDATE_VERSION, null)

    fun setPendingUpdateVersion(context: Context, version: String?) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PENDING_UPDATE_VERSION, version).apply()

    fun autoDownload(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_DOWNLOAD, false)

    fun setAutoDownload(context: Context, value: Boolean) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AUTO_DOWNLOAD, value).apply()

    fun musicFolder(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_MUSIC_FOLDER, false)

    fun setMusicFolder(context: Context, value: Boolean) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MUSIC_FOLDER, value).apply()

    fun notifyOnFinish(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFY, true)

    fun setNotifyOnFinish(context: Context, value: Boolean) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_NOTIFY, value).apply()

    /** null = follow system, true = dark, false = light. */
    fun themeOverride(context: Context): Boolean? {
        val v = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, null)
        return when (v) {
            "dark" -> true
            "light" -> false
            else -> null
        }
    }

    fun setThemeOverride(context: Context, dark: Boolean?) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, if (dark == null) null else if (dark) "dark" else "light")
            .apply()
}

/**
 * Single ViewModel coordinating extraction, download and history for the app.
 */
class NaghmaViewModel(app: Application) : AndroidViewModel(app) {

    private val context: Context = app

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _currentVideo = MutableStateFlow<VideoInfo?>(null)
    val currentVideo: StateFlow<VideoInfo?> = _currentVideo.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    private val _downloading = MutableStateFlow(false)
    val downloading: StateFlow<Boolean> = _downloading.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private val _downloadStarted = MutableStateFlow(false)
    val downloadStarted: StateFlow<Boolean> = _downloadStarted.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private val _updateInfo = MutableStateFlow<UpdateChecker.UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateChecker.UpdateInfo?> = _updateInfo.asStateFlow()

    // Message shown in Settings after a manual update check:
    // "لا يوجد تحديث" when up to date, or the failure reason.
    private val _updateMessage = MutableStateFlow<String?>(null)
    val updateMessage: StateFlow<String?> = _updateMessage.asStateFlow()

    // Version of a downloaded update APK that is ready to install
    // from inside the app (shown as an install button in Settings).
    private val _pendingInstallVersion = MutableStateFlow<String?>(null)
    val pendingInstallVersion: StateFlow<String?> = _pendingInstallVersion.asStateFlow()

    // OTA update download tracking: the DownloadManager id of the
    // in-progress update APK, and the receiver that installs it from
    // inside the app as soon as the download finishes.
    private var updateDownloadId: Long? = null
    private var updateReceiver: android.content.BroadcastReceiver? = null

    private val _checkingUpdate = MutableStateFlow(false)
    val checkingUpdate: StateFlow<Boolean> = _checkingUpdate.asStateFlow()

    // Settings
    private val _autoDownload = MutableStateFlow(false)
    val autoDownload: StateFlow<Boolean> = _autoDownload.asStateFlow()

    private val _musicFolder = MutableStateFlow(false)
    val musicFolder: StateFlow<Boolean> = _musicFolder.asStateFlow()

    private val _notifyOnFinish = MutableStateFlow(true)
    val notifyOnFinish: StateFlow<Boolean> = _notifyOnFinish.asStateFlow()

    /** null = follow system, true = dark, false = light. */
    private val _darkThemeOverride = MutableStateFlow<Boolean?>(null)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    // Library filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _favOnly = MutableStateFlow(false)
    val favOnly: StateFlow<Boolean> = _favOnly.asStateFlow()

    /** 0 = newest, 1 = name, 2 = oldest. */
    private val _sortMode = MutableStateFlow(0)
    val sortMode: StateFlow<Int> = _sortMode.asStateFlow()

    // Mini player
    private val _playingItem = MutableStateFlow<HistoryItem?>(null)
    val playingItem: StateFlow<HistoryItem?> = _playingItem.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playProgress = MutableStateFlow(0f)
    val playProgress: StateFlow<Float> = _playProgress.asStateFlow()

    // Pre-download preview (streams the audio URL, no file saved yet)
    private val _previewPlaying = MutableStateFlow(false)
    val previewPlaying: StateFlow<Boolean> = _previewPlaying.asStateFlow()

    private val _previewTitle = MutableStateFlow<String?>(null)
    val previewTitle: StateFlow<String?> = _previewTitle.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var playerJob: Job? = null
    private var downloadPollJob: Job? = null
    private var currentDownloadId: Long = -1L
    private var pendingHistoryId: Long = -1L

    init {
        _autoDownload.value = SettingsStore.autoDownload(context)
        _musicFolder.value = SettingsStore.musicFolder(context)
        _notifyOnFinish.value = SettingsStore.notifyOnFinish(context)
        _darkThemeOverride.value = SettingsStore.themeOverride(context)
        loadHistory()
        checkUpdate()
        restorePendingUpdate()
    }

    /**
     * After an app restart, recover a pending update download: if it
     * already finished, show the in-app install button; if it is still
     * running, listen for its completion again; otherwise forget it.
     * Also forgets the pending state once the update is installed
     * (the pending version then equals the running version).
     */
    private fun restorePendingUpdate() {
        val id = SettingsStore.pendingUpdateId(context)
        val version = SettingsStore.pendingUpdateVersion(context)
        if (id < 0L || version.isNullOrBlank()) return
        if (version == com.youssef.naghma.BuildConfig.VERSION_NAME) {
            clearPendingUpdate()
            return
        }
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
            as android.app.DownloadManager
        when (downloadStatus(manager, id)) {
            android.app.DownloadManager.STATUS_SUCCESSFUL -> {
                updateDownloadId = id
                _pendingInstallVersion.value = version
            }
            android.app.DownloadManager.STATUS_RUNNING,
            android.app.DownloadManager.STATUS_PENDING,
            android.app.DownloadManager.STATUS_PAUSED -> {
                updateDownloadId = id
                registerUpdateReceiver()
            }
            else -> clearPendingUpdate()
        }
    }

    private fun downloadStatus(manager: android.app.DownloadManager, id: Long): Int {
        return try {
            val query = android.app.DownloadManager.Query().setFilterById(id)
            manager.query(query)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                            android.app.DownloadManager.COLUMN_STATUS
                        )
                    )
                } else -1
            } ?: -1
        } catch (_: Exception) {
            -1
        }
    }

    private fun clearPendingUpdate() {
        updateDownloadId = null
        _pendingInstallVersion.value = null
        SettingsStore.setPendingUpdateId(context, -1L)
        SettingsStore.setPendingUpdateVersion(context, null)
    }

    override fun onCleared() {
        super.onCleared()
        unregisterUpdateReceiver()
        playerJob?.cancel()
        downloadPollJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    fun setAutoDownload(value: Boolean) {
        _autoDownload.value = value
        SettingsStore.setAutoDownload(context, value)
    }

    fun setMusicFolder(value: Boolean) {
        _musicFolder.value = value
        SettingsStore.setMusicFolder(context, value)
    }

    fun setNotifyOnFinish(value: Boolean) {
        _notifyOnFinish.value = value
        SettingsStore.setNotifyOnFinish(context, value)
    }

    fun setThemeOverride(dark: Boolean?) {
        _darkThemeOverride.value = dark
        SettingsStore.setThemeOverride(context, dark)
    }

    fun setSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun setFavOnly(value: Boolean) {
        _favOnly.value = value
    }

    fun setSortMode(value: Int) {
        _sortMode.value = value
    }

    fun toggleFavorite(id: Long) {
        _history.update { list ->
            list.map { if (it.id == id) it.copy(favorite = !it.favorite) else it }
        }
        viewModelScope.launch {
            HistoryStore.save(context, _history.value)
        }
    }

    fun clearError() {
        _error.value = ""
    }

    fun setUrl(text: String) {
        _urlInput.value = text
        if (_error.value.isNotEmpty()) _error.value = ""
    }

    fun pasteFromClipboard() {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                as? android.content.ClipboardManager
            if (clipboard?.hasPrimaryClip() != true) {
                _error.value = "الحافظة فارغة — انسخ رابط الفيديو أولاً"
                return
            }
            val item = clipboard.primaryClip?.getItemAt(0)
            // 1. Plain text (the common "copy link" case).
            var text = item?.text?.toString()?.trim().orEmpty()
            // 2. Shared intent (YouTube's Share copies an intent carrying
            //    the link in EXTRA_TEXT, not plain text).
            if (text.isEmpty()) {
                text = item?.intent
                    ?.getStringExtra(android.content.Intent.EXTRA_TEXT)
                    ?.trim().orEmpty()
            }
            // 3. URI clip.
            if (text.isEmpty()) {
                text = item?.uri?.toString()?.trim().orEmpty()
            }
            // 4. Last resort: coerce whatever the item holds to text.
            if (text.isEmpty()) {
                text = item?.coerceToText(context)?.toString()?.trim().orEmpty()
            }
            // 5. If the text is an intent URI or a sentence containing a
            //    link, pull the YouTube URL out of it.
            if (text.isNotEmpty() && !com.youssef.naghma.util.isYouTubeUrl(text)) {
                extractYouTubeUrl(text)?.let { text = it }
            }
            if (text.isEmpty()) {
                _error.value = "الحافظة فارغة — انسخ رابط الفيديو أولاً"
                return
            }
            _urlInput.value = text
            _error.value = ""
        } catch (_: Exception) {
            _error.value = "تعذّر الوصول إلى الحافظة"
        }
    }

    private fun extractYouTubeUrl(text: String): String? {
        val regex = Regex(
            "https?://(?:www\\.)?(?:youtube\\.com/watch\\?[^\\s\"']*|youtu\\.be/[^\\s\"']*)"
        )
        return regex.find(text)?.value
    }

    fun clearInput() {
        stopPreview()
        _urlInput.value = ""
        _currentVideo.value = null
        _error.value = ""
    }

    /**
     * Extracts the video for the current URL. Runs entirely off-main.
     */
    fun loadVideo() {
        val url = _urlInput.value.trim()
        if (url.isEmpty()) {
            _error.value = "الرجاء إدخال رابط الفيديو"
            return
        }
        if (!com.youssef.naghma.util.isYouTubeUrl(url)) {
            _error.value = "الرابط غير صحيح، تأكد أنه رابط فيديو يوتيوب"
            return
        }
        stopPreview()
        _loading.value = true
        _error.value = ""
        viewModelScope.launch {
            try {
                // Extraction does blocking network I/O: it MUST run on
                // Dispatchers.IO. Running it on the Main dispatcher throws
                // NetworkOnMainThreadException and every video fails to load.
                val video = withContext(Dispatchers.IO) {
                    DownloadEngine.extractInfo(url)
                }
                _currentVideo.value = video
            } catch (e: Exception) {
                _currentVideo.value = null
                _error.value = "تعذّر تحميل معلومات الفيديو، حاول مرة أخرى"
            } finally {
                _loading.value = false
            }
        }
    }

    /**
     * Starts the download for the currently loaded video, then polls
     * DownloadManager for real progress.
     */
    fun startDownload() {
        val video = _currentVideo.value
        if (video == null) {
            _error.value = "لا يوجد فيديو محمَّل للتنزيله"
            return
        }
        try {
            stopPreview()
            val musicFolder = _musicFolder.value
            val id = DownloadEngine.startDownload(
                context, video, musicFolder
            )
            currentDownloadId = id
            _downloadStarted.value = true
            _progress.value = 0
            _downloading.value = true
            // History is added now so the item shows at once; if the
            // download fails, the poll below removes it again.
            pendingHistoryId = addHistory(
                video.title, DownloadEngine.fileNameFor(video.title), musicFolder
            )
            pollDownloadProgress(id)
        } catch (e: Exception) {
            _downloading.value = false
            _error.value = "تعذّر بدء التنزيل، حاول مرة أخرى"
        }
    }

    private fun pollDownloadProgress(id: Long) {
        downloadPollJob?.cancel()
        downloadPollJob = viewModelScope.launch {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
                as android.app.DownloadManager
            while (true) {
                delay(500)
                try {
                    val query = android.app.DownloadManager.Query()
                        .setFilterById(id)
                    manager.query(query).use { cursor ->
                        if (!cursor.moveToFirst()) {
                            _downloading.value = false
                            return@launch
                        }
                        val status = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                android.app.DownloadManager.COLUMN_STATUS
                            )
                        )
                        val done = cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR
                            )
                        )
                        val total = cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES
                            )
                        )
                        if (total > 0) {
                            _progress.value = ((done * 100) / total).toInt()
                                .coerceIn(0, 100)
                        }
                        when (status) {
                            android.app.DownloadManager.STATUS_SUCCESSFUL -> {
                                _progress.value = 100
                                _downloading.value = false
                                // Record the real file size on the entry.
                                val entryId = pendingHistoryId
                                if (entryId >= 0 && total > 0) {
                                    _history.update { list ->
                                        list.map {
                                            if (it.id == entryId) it.copy(sizeBytes = total)
                                            else it
                                        }
                                    }
                                    viewModelScope.launch {
                                        HistoryStore.save(context, _history.value)
                                    }
                                }
                                return@launch
                            }
                            android.app.DownloadManager.STATUS_FAILED -> {
                                _downloading.value = false
                                // The file never arrived: drop the entry so
                                // the library never shows a dead item.
                                val entryId = pendingHistoryId
                                if (entryId >= 0) deleteHistory(entryId)
                                _error.value = "فشل التنزيل، حاول مرة أخرى"
                                return@launch
                            }
                        }
                    }
                } catch (_: Exception) {
                    return@launch
                }
            }
        }
    }

    fun cancelDownload() {
        try {
            if (currentDownloadId >= 0) {
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
                    as android.app.DownloadManager
                manager.remove(currentDownloadId)
            }
        } catch (_: Exception) {
        }
        downloadPollJob?.cancel()
        _downloading.value = false
        _downloadStarted.value = false
        _progress.value = 0
    }

    fun dismissDownloaded() {
        _downloading.value = false
        _downloadStarted.value = false
    }

    // ---- Mini player ----

    /**
     * Streams the loaded video's audio so the user can listen BEFORE
     * downloading. No file is saved. Uses prepareAsync because the source
     * is a network stream.
     */
    fun playPreview() {
        val video = _currentVideo.value ?: return
        // Same video, already prepared: just resume.
        if (_previewTitle.value == video.title && mediaPlayer != null) {
            togglePreview()
            return
        }
        try {
            stopPlaybackInternal()
            _previewTitle.value = video.title
            _previewPlaying.value = false
            _playProgress.value = 0f
            val player = MediaPlayer().apply {
                setDataSource(video.audioUrl)
                setOnPreparedListener {
                    it.start()
                    _previewPlaying.value = true
                    pollPlayerProgress()
                }
                setOnCompletionListener {
                    _previewPlaying.value = false
                    _isPlaying.value = false
                    _playProgress.value = 0f
                }
                setOnErrorListener { _, _, _ ->
                    _previewPlaying.value = false
                    _error.value = "تعذّر تشغيل المعاينة"
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            _previewPlaying.value = false
            _previewTitle.value = null
            _error.value = "تعذّر تشغيل المعاينة"
        }
    }

    fun togglePreview() {
        val player = mediaPlayer ?: return
        if (_previewTitle.value == null) return
        try {
            if (player.isPlaying) {
                player.pause()
                _previewPlaying.value = false
            } else {
                player.start()
                _previewPlaying.value = true
            }
        } catch (_: Exception) {
            _previewPlaying.value = false
        }
    }

    fun stopPreview() {
        if (_previewTitle.value == null && mediaPlayer == null) return
        stopPlaybackInternal()
        _previewTitle.value = null
        _previewPlaying.value = false
        _playProgress.value = 0f
    }

    fun playItem(item: HistoryItem) {
        if (_playingItem.value?.id == item.id) {
            togglePlayPause()
            return
        }
        _error.value = ""
        try {
            stopPlaybackInternal()
            _previewTitle.value = null
            _previewPlaying.value = false
            _playProgress.value = 0f
            val player = MediaPlayer()
            var sourceSet = false
            var lastError: Exception? = null
            // 1. MediaStore content URI — the Android 15-safe path. A raw
            // path into the public Downloads/Music folder can resolve with
            // File.exists() yet fail to open inside the player.
            val contentUri =
                com.youssef.naghma.util.findHistoryUri(context, item.fileName)
            if (contentUri != null) {
                try {
                    player.setDataSource(context, contentUri)
                    sourceSet = true
                } catch (e: Exception) {
                    lastError = e
                }
            }
            // 2. File descriptor of the resolved file, then 3. raw path.
            if (!sourceSet) {
                val file = com.youssef.naghma.util.resolveHistoryFile(
                    context, item.filePath
                )
                if (!file.exists()) {
                    player.release()
                    _error.value = "تعذّر العثور على الملف"
                    return
                }
                if (file.length() == 0L) {
                    player.release()
                    _error.value = "الملف فارغ — احذفه وأعد التنزيل"
                    return
                }
                try {
                    java.io.FileInputStream(file).use { input ->
                        player.setDataSource(input.fd)
                    }
                    sourceSet = true
                } catch (e: Exception) {
                    lastError = e
                }
                if (!sourceSet) {
                    try {
                        player.setDataSource(file.absolutePath)
                        sourceSet = true
                    } catch (e: Exception) {
                        lastError = e
                    }
                }
            }
            if (!sourceSet) {
                player.release()
                _error.value = "تعذّر تشغيل الملف" +
                    (lastError?.message?.let { ": $it" } ?: "")
                return
            }
            player.apply {
                setOnPreparedListener {
                    it.start()
                    _playingItem.value = item
                    _isPlaying.value = true
                    pollPlayerProgress()
                }
                setOnCompletionListener {
                    _isPlaying.value = false
                    _previewPlaying.value = false
                    _playProgress.value = 0f
                }
                setOnErrorListener { _, what, extra ->
                    _isPlaying.value = false
                    _error.value = "تعذّر تشغيل الملف ($what/$extra)"
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _error.value = "تعذّر تشغيل الملف" +
                (e.message?.let { ": $it" } ?: "")
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _isPlaying.value = false
            } else {
                player.start()
                _isPlaying.value = true
            }
        } catch (_: Exception) {
            _isPlaying.value = false
        }
    }

    fun stopPlayback() {
        stopPlaybackInternal()
        _playingItem.value = null
        _isPlaying.value = false
        _playProgress.value = 0f
    }

    private fun stopPlaybackInternal() {
        playerJob?.cancel()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun pollPlayerProgress() {
        playerJob?.cancel()
        playerJob = viewModelScope.launch {
            while (true) {
                delay(500)
                val player = mediaPlayer ?: return@launch
                try {
                    val duration = player.duration
                    if (duration > 0) {
                        _playProgress.value =
                            (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
                    }
                    if (!player.isPlaying && (_isPlaying.value || _previewPlaying.value)) {
                        _isPlaying.value = false
                        _previewPlaying.value = false
                    }
                } catch (_: Exception) {
                    return@launch
                }
            }
        }
    }

    private fun addHistory(title: String, fileName: String, musicFolder: Boolean): Long {
        val now = System.currentTimeMillis()
        val dir = DownloadEngine.downloadsDir(musicFolder).absolutePath
        val filePath = "file://" + dir + java.io.File.separator + fileName
        val item = HistoryItem(
            id = now,
            title = title,
            fileName = fileName,
            filePath = filePath,
            dateMillis = now,
            sizeBytes = 0L
        )
        _history.update { list ->
            (list + item).take(200)
        }
        viewModelScope.launch {
            HistoryStore.save(context, _history.value)
        }
        return now
    }

    fun loadHistory() {
        _history.value = HistoryStore.load(context)
    }

    fun deleteHistory(id: Long) {
        _history.update { list -> list.filterNot { it.id == id } }
        viewModelScope.launch {
            HistoryStore.save(context, _history.value)
        }
    }

    /**
     * Opens the downloaded file via FileProvider + ACTION_VIEW.
     */
    fun openDownloaded(item: HistoryItem) {
        try {
            val file = com.youssef.naghma.util.resolveHistoryFile(context, item.filePath)
            if (!file.exists()) {
                _error.value = "تعذّر العثور على الملف"
                return
            }
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "audio/mp4")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(intent, "فتح الملف"))
        } catch (e: Exception) {
            _error.value = "تعذّر فتح الملف"
        }
    }

    fun openCurrentVideo() {
        val video = _currentVideo.value ?: return
        val fileName = DownloadEngine.fileNameFor(video.title)
        val file = com.youssef.naghma.util.resolveHistoryFile(
            context,
            android.net.Uri.parse(
                "file://" +
                    com.youssef.naghma.util.DownloadEngine.downloadsDir(_musicFolder.value).absolutePath + "/" +
                    fileName
            ).toString()
        )
        if (file.exists()) {
            try {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "audio/mp4")
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(android.content.Intent.createChooser(intent, "فتح الملف"))
            } catch (_: Exception) {
                _error.value = "تعذّر فتح الملف"
            }
        } else {
            _error.value = "لا يزال الملف قيد التنزيل"
        }
    }

    /**
     * Checks for a newer release. Only a manual check (the button in
     * Settings) shows a message: "لا يوجد تحديث" when up to date, or
     * the failure reason. The automatic check on app start stays silent.
     */
    fun checkUpdate(manual: Boolean = false) {
        if (_checkingUpdate.value) return
        _checkingUpdate.value = true
        _updateMessage.value = null
        viewModelScope.launch {
            // Same main-thread rule: the GitHub API call is blocking I/O,
            // so it runs on Dispatchers.IO or the check silently never works.
            val result = withContext(Dispatchers.IO) {
                UpdateChecker.check(com.youssef.naghma.BuildConfig.VERSION_NAME)
            }
            when (result) {
                is UpdateChecker.CheckResult.Available -> {
                    _updateInfo.value = result.info
                }
                UpdateChecker.CheckResult.UpToDate -> {
                    _updateInfo.value = null
                    if (manual) _updateMessage.value = "لا يوجد تحديث — أنت على أحدث إصدار"
                }
                UpdateChecker.CheckResult.Failed -> {
                    _updateInfo.value = null
                    if (manual) _updateMessage.value = "تعذّر التحقق من التحديث"
                }
            }
            _checkingUpdate.value = false
        }
    }

    fun dismissUpdate() {
        _updateInfo.value = null
    }

    /**
     * Downloads the newer release APK with DownloadManager, then installs
     * it from inside the app as soon as the download finishes — the user
     * never has to open the Downloads folder and install it by hand.
     *
     * The old code only listened with a receiver that lived while the
     * app process lived: if the app was closed or killed while the
     * download ran, the receiver died with it and no installer ever
     * appeared. Now the download is persisted, so a finished download
     * always surfaces an install button in Settings, even after a
     * restart — and the receiver is re-registered for downloads that
     * are still running.
     */
    fun downloadUpdate() {
        val info = _updateInfo.value ?: return
        try {
            val request = android.app.DownloadManager.Request(
                android.net.Uri.parse(info.downloadUrl)
            )
                .setTitle("نغمة ${info.versionName}")
                .setNotificationVisibility(
                    android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                .setDestinationInExternalPublicDir(
                    android.os.Environment.DIRECTORY_DOWNLOADS,
                    "naghma-${info.versionName}.apk"
                )
                .setMimeType("application/vnd.android.package-archive")
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
                as android.app.DownloadManager
            val downloadId = manager.enqueue(request)
            updateDownloadId = downloadId
            SettingsStore.setPendingUpdateId(context, downloadId)
            SettingsStore.setPendingUpdateVersion(context, info.versionName)
            _updateInfo.value = null
            // Install from inside the app when the download completes.
            registerUpdateReceiver()
        } catch (_: Exception) {
            _error.value = "تعذّر تنزيل التحديث"
        }
    }

    private fun registerUpdateReceiver() {
        // Install from inside the app when the download completes.
        unregisterUpdateReceiver()
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: android.content.Intent?) {
                val doneId = intent?.getLongExtra(
                    android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1
                ) ?: -1
                if (doneId != updateDownloadId) return
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
                    as android.app.DownloadManager
                if (downloadStatus(manager, doneId) !=
                    android.app.DownloadManager.STATUS_SUCCESSFUL
                ) {
                    // Download failed: forget it and say so in Settings.
                    unregisterUpdateReceiver()
                    clearPendingUpdate()
                    _updateMessage.value = "تعذّر تنزيل التحديث"
                    return
                }
                unregisterUpdateReceiver()
                _pendingInstallVersion.value =
                    SettingsStore.pendingUpdateVersion(context)
                // Open the installer from inside the app right away.
                if (!installUpdateApk(doneId)) {
                    _updateMessage.value = "تعذّر فتح المثبّت — اضغط تثبيت من الإعدادات"
                }
            }
        }
        updateReceiver = receiver
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter(
                android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE
            ),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    /** Opens the system installer for a downloaded update APK. */
    private fun installUpdateApk(downloadId: Long): Boolean {
        return try {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
                as android.app.DownloadManager
            val uri = manager.getUriForDownloadedFile(downloadId) ?: return false
            val install = android.content.Intent(
                android.content.Intent.ACTION_VIEW
            ).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(
                    android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            context.startActivity(install)
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Install button in Settings: installs the downloaded update APK. */
    fun installUpdate() {
        val downloadId = updateDownloadId
            ?: SettingsStore.pendingUpdateId(context).takeIf { it >= 0L }
            ?: return
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE)
            as android.app.DownloadManager
        if (manager.getUriForDownloadedFile(downloadId) == null) {
            clearPendingUpdate()
            _updateMessage.value = "تعذّر العثور على ملف التحديث — جرّب تنزيل التحديث من جديد"
            return
        }
        if (!installUpdateApk(downloadId)) {
            _updateMessage.value = "تعذّر فتح المثبّت — جرّب تنزيل التحديث من جديد"
        }
    }

    private fun unregisterUpdateReceiver() {
        val receiver = updateReceiver ?: return
        updateReceiver = null
        try {
            context.unregisterReceiver(receiver)
        } catch (_: Exception) {
            // Already unregistered.
        }
    }
}
