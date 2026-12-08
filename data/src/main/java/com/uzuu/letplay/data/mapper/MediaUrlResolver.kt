package com.uzuu.letplay.data.keo.mapper

import java.net.URI

/**
 * Resolves relative media paths (e.g. `/api/media/files/...`) against the configured API base URL
 * while keeping absolute `http(s)://` URLs intact.
 */
class MediaUrlResolver(private val baseUrl: String) {

    fun resolve(rawUrl: String?): String {
        val url = rawUrl?.trim().orEmpty()
        if (url.isEmpty()) return ""
        if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
            return url
        }
        return runCatching { URI(baseUrl).resolve(url).toString() }.getOrElse { url }
    }

    fun resolveOrNull(rawUrl: String?): String? = resolve(rawUrl).takeIf { it.isNotEmpty() }
}
