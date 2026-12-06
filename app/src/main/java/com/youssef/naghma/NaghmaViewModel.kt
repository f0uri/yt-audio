package com.youssef.naghma

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youssef.naghma.data.HistoryItem
import com.youssef.naghma.data.HistoryStore
import com.youssef.naghma.data.VideoInfo
import com.youssef.naghma.util.DownloadEngine
import com.youssef.naghma.util.UpdateChecker
import com.youssef.naghma.util.formatDate
import com.youssef.naghma.util.formatSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

    init {
        loadHistory()
        checkUpdate()
    }

    fun setUrl(text: String) {
        _urlInput.value = text
        if (_error.value.isNotEmpty()) _error.value = ""
    }

    fun pasteFromClipboard() {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                as? android.content.ClipboardManager
            val clip = clipboard?.primaryClip
            val item = clip?.getItemAt(0)
            val text = (item?.coerceToText(context)?.toString()
                ?: item?.uri?.toString().orEmpty()).trim()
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

    fun clearInput() {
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
        _loading.value = true
        _error.value = ""
        viewModelScope.launch {
            try {
                val video = DownloadEngine.extractInfo(url)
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
     * Starts the download for the currently loaded video.
     */
    fun startDownload() {
        val video = _currentVideo.value
        if (video == null) {
            _error.value = "لا يوجد فيديو محمَّل للتنزيله"
            return
        }
        try {
            DownloadEngine.startDownload(context, video)
            _downloadStarted.value = true
            _progress.value = 0
            _downloading.value = true
            addHistory(video.title, DownloadEngine.fileNameFor(video.title))
        } catch (e: Exception) {
            _downloading.value = false
            _error.value = "تعذّر بدء التنزيل، حاول مرة أخرى"
        }
    }

    fun dismissDownloaded() {
        _downloading.value = false
        _downloadStarted.value = false
    }

    private fun addHistory(title: String, fileName: String) {
        val now = System.currentTimeMillis()
        val downloadsDir = android.os.Environment.getExternalStorageDirectory().absolutePath +
            java.io.File.separator + android.os.Environment.DIRECTORY_DOWNLOADS
        val filePath = "file://" + downloadsDir + java.io.File.separator + fileName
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
                    com.youssef.naghma.util.DownloadEngine.downloadsDir().absolutePath + "/" +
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

    fun checkUpdate() {
        viewModelScope.launch {
            val info = UpdateChecker.check("1.0.0")
            _updateInfo.value = info
        }
    }

    fun dismissUpdate() {
        _updateInfo.value = null
    }
}
