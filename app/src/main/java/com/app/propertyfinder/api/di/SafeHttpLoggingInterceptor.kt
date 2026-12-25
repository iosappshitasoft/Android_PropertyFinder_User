package com.app.propertyfinder.api.di

import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor

/**
 * Logs JSON/text API traffic in debug builds, but never buffers multipart or large
 * binary bodies. [HttpLoggingInterceptor.Level.BODY] copies the entire request into
 * memory, which crashes the app with [OutOfMemoryError] when uploading videos.
 */
class SafeHttpLoggingInterceptor(
    private val enabled: Boolean
) : Interceptor {

    private val bodyLogger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val headersLogger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.HEADERS
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!enabled) {
            return chain.proceed(chain.request())
        }

        val requestBody = chain.request().body
        val skipBodyLogging = requestBody != null && shouldSkipBodyLogging(
            contentType = requestBody.contentType(),
            contentLength = requestBody.contentLength()
        )

        return if (skipBodyLogging) {
            headersLogger.intercept(chain)
        } else {
            bodyLogger.intercept(chain)
        }
    }

    private fun shouldSkipBodyLogging(contentType: MediaType?, contentLength: Long): Boolean {
        if (contentLength > MAX_LOGGABLE_BODY_BYTES) {
            return true
        }

        if (contentType == null) {
            return contentLength != 0L
        }

        val type = contentType.type.lowercase()
        val subtype = contentType.subtype.lowercase()

        if (type == "multipart" || type == "video" || type == "image" || type == "audio") {
            return true
        }
        if (subtype.contains("octet-stream")) {
            return true
        }

        val isTextBody = type == "text" ||
            subtype.contains("json") ||
            subtype.contains("xml") ||
            subtype.contains("x-www-form-urlencoded")

        if (!isTextBody) {
            return true
        }

        // Unknown length text bodies can still be large; avoid buffering them.
        return contentLength < 0L
    }

    companion object {
        private const val MAX_LOGGABLE_BODY_BYTES = 256 * 1024L
    }
}
