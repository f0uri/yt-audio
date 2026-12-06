package com.youssef.naghma

import android.app.Application
import com.youssef.naghma.util.DownloadEngine

/**
 * Application entry point. Initializes NewPipe Extractor on startup so that
 * the first extraction is fast and runs off the main thread.
 */
class NaghmaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // NewPipe init touches the network stack; kick it off eagerly but
        // it is safe to call from the main thread as it only builds objects.
        try {
            DownloadEngine.init()
        } catch (_: Exception) {
            // initialization is retried lazily inside extractInfo
        }
    }
}
