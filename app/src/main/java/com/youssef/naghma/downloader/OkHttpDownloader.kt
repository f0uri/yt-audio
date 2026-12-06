package com.youssef.naghma.downloader

import okhttp3.OkHttpClient
import okhttp3.Request as OkHttpRequest
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response

/**
 * A [Downloader] implementation backed by OkHttp. NewPipe Extractor v0.27.0
 * ships an abstract [Downloader] with no bundled implementation, so this class
 * bridges NewPipe's request/response model to OkHttp.
 */
class OkHttpDownloader(private val client: OkHttpClient) : Downloader() {

    override fun execute(request: Request): Response {
        val builder = OkHttpRequest.Builder().url(request.url())

        for ((name, values) in request.headers().entries) {
            for (value in values) {
                builder.addHeader(name, value)
            }
        }

        val okRequest = when (request.httpMethod()) {
            "POST" -> {
                val data = request.dataToSend() ?: ByteArray(0)
                val body = data.toRequestBody()
                builder.post(body).build()
            }
            "HEAD" -> builder.method("HEAD", null).build()
            else -> builder.get().build()
        }

        client.newCall(okRequest).execute().use { resp ->
            val headers = LinkedHashMap<String, MutableList<String>>()
            resp.headers.forEach { (name, value) ->
                headers.getOrPut(name) { mutableListOf() }.add(value)
            }
            val bodyStr = try {
                resp.body?.string().orEmpty()
            } catch (_: Exception) {
                ""
            }
            return Response(
                resp.code,
                resp.message ?: "",
                headers,
                bodyStr,
                request.url()
            )
        }
    }
}
