package com.example.adminapp.network

import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import java.io.File

/** Sends a file and reports how much of it has been sent, from 0 to 100. */
class ProgressRequestBody(
    private val file: File,
    private val mediaType: MediaType?,
    private val onProgress: (percent: Int) -> Unit
) : RequestBody() {

    override fun contentType(): MediaType? = mediaType

    override fun contentLength(): Long = file.length()

    override fun writeTo(sink: BufferedSink) {
        // The logging interceptor first writes the body to a memory buffer; that isn't an upload.
        val isUpload = sink !is Buffer
        val total = contentLength()
        var sent = 0L
        var lastPercent = -1

        file.source().use { source ->
            while (true) {
                val read = source.read(sink.buffer, CHUNK_SIZE)
                if (read == -1L) break
                sink.emitCompleteSegments()
                sent += read
                val percent = if (total > 0) (sent * 100 / total).toInt() else 100
                if (isUpload && percent != lastPercent) {
                    lastPercent = percent
                    onProgress(percent)
                }
            }
        }
    }

    private companion object {
        const val CHUNK_SIZE = 8L * 1024
    }
}
