package com.youssef.naghma.util

import com.youssef.naghma.downloader.OkHttpDownloader
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Shared OkHttp client and NewPipe downloader. A single, lazily-built client
 * is reused across the app.
 */
object HttpClients {

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val downloader: OkHttpDownloader by lazy { OkHttpDownloader(client) }
}
