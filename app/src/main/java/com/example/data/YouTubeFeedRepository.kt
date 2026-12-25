package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class YouTubeVideo(
    val videoId: String,
    val title: String,
    val thumbnailUrl: String = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
    val publishedText: String = "",
    val durationText: String = "",
    val viewsText: String = ""
)

data class YouTubePlaylist(
    val playlistId: String,
    val title: String,
    val videoCountText: String = "",
    val thumbnailUrl: String = ""
)

data class ChannelFeedResult(
    val channelId: String? = null,
    val latestVideos: List<YouTubeVideo> = emptyList(),
    val playlists: List<YouTubePlaylist> = emptyList(),
    val errorMessage: String? = null
)

/**
 * Fetches live latest videos, playlists, and playlist items directly from
 * YouTube (@WEALTHORBITCENTRE) using public channel pages (ytInitialData)
 * combined with YouTube's official Atom RSS feeds.
 */
object YouTubeFeedRepository {

    const val CHANNEL_HANDLE = "@WEALTHORBITCENTRE"
    const val CHANNEL_URL = "https://www.youtube.com/$CHANNEL_HANDLE"
    const val CHANNEL_VIDEOS_URL = "https://www.youtube.com/$CHANNEL_HANDLE/videos"
    const val CHANNEL_PLAYLISTS_URL = "https://www.youtube.com/$CHANNEL_HANDLE/playlists"
    const val MOBILE_CHANNEL_PLAYLISTS_URL = "https://m.youtube.com/$CHANNEL_HANDLE/playlists"
    const val FACEBOOK_MOBILE_URL = "https://m.facebook.com/profile.php?id=61594869357037"

    private const val DESKTOP_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

    private const val CONSENT_COOKIE = "CONSENT=YES+cb.20210328-17-p0.en+FX+667; SOCS=CAI"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun fetchChannelFeed(): ChannelFeedResult = withContext(Dispatchers.IO) {
        try {
            coroutineScope {
                val videosPageDeferred = async { fetchHtml(CHANNEL_VIDEOS_URL) }
                val playlistsPageDeferred = async { fetchHtml(CHANNEL_PLAYLISTS_URL) }

                val videosHtml = videosPageDeferred.await()
                val playlistsHtml = playlistsPageDeferred.await()

                val channelId = extractChannelId(videosHtml) ?: extractChannelId(playlistsHtml)

                val parsedVideos = mutableListOf<YouTubeVideo>()
                videosHtml?.let { html ->
                    extractYtInitialData(html)?.let { json ->
                        parsedVideos.addAll(parseVideosFromJson(json))
                    }
                }

                // Supplement or recover via official YouTube Atom RSS feed
                if (channelId != null) {
                    val rssVideos = fetchRssVideos("https://www.youtube.com/feeds/videos.xml?channel_id=$channelId")
                    if (parsedVideos.isEmpty()) {
                        parsedVideos.addAll(rssVideos)
                    } else {
                        val existingIds = parsedVideos.mapTo(HashSet()) { it.videoId }
                        rssVideos.forEach { v ->
                            if (existingIds.add(v.videoId)) {
                                parsedVideos.add(v)
                            }
                        }
                    }
                }

                val parsedPlaylists = mutableListOf<YouTubePlaylist>()
                playlistsHtml?.let { html ->
                    extractYtInitialData(html)?.let { json ->
                        parsedPlaylists.addAll(parsePlaylistsFromJson(json))
                    }
                    if (parsedPlaylists.isEmpty()) {
                        parsedPlaylists.addAll(extractPlaylistsFallbackRegex(html))
                    }
                }

                // Also check videos page for playlists if playlists page had none
                if (parsedPlaylists.isEmpty() && videosHtml != null) {
                    extractYtInitialData(videosHtml)?.let { json ->
                        parsedPlaylists.addAll(parsePlaylistsFromJson(json))
                    }
                }

                ChannelFeedResult(
                    channelId = channelId,
                    latestVideos = parsedVideos.distinctBy { it.videoId },
                    playlists = parsedPlaylists.distinctBy { it.playlistId },
                    errorMessage = if (videosHtml == null && playlistsHtml == null) {
                        "Unable to reach YouTube right now. Check your internet connection or use Channel View."
                    } else null
                )
            }
        } catch (e: Exception) {
            ChannelFeedResult(
                errorMessage = e.localizedMessage ?: "Failed to load Wealth Orbit Centre YouTube feed."
            )
        }
    }

    suspend fun fetchPlaylistVideos(playlistId: String): List<YouTubeVideo> = withContext(Dispatchers.IO) {
        val cleanId = playlistId.replace(Regex("[^A-Za-z0-9_-]"), "")
        if (cleanId.isEmpty()) return@withContext emptyList()

        val result = mutableListOf<YouTubeVideo>()
        try {
            val html = fetchHtml("https://www.youtube.com/playlist?list=$cleanId")
            if (html != null) {
                extractYtInitialData(html)?.let { json ->
                    result.addAll(parseVideosFromJson(json))
                }
            }
        } catch (_: Exception) {
        }

        // Fallback or enrich with official playlist RSS feed
        if (result.isEmpty()) {
            try {
                result.addAll(fetchRssVideos("https://www.youtube.com/feeds/videos.xml?playlist_id=$cleanId"))
            } catch (_: Exception) {
            }
        }

        result.distinctBy { it.videoId }
    }

    private fun fetchHtml(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", DESKTOP_UA)
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Cookie", CONSENT_COOKIE)
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractChannelId(html: String?): String? {
        if (html.isNullOrBlank()) return null
        val patterns = listOf(
            Regex(""""externalId"\s*:\s*"(UC[A-Za-z0-9_-]{20,})""""),
            Regex(""""channelId"\s*:\s*"(UC[A-Za-z0-9_-]{20,})""""),
            Regex(""""browseId"\s*:\s*"(UC[A-Za-z0-9_-]{20,})""""),
            Regex("""channel_id=(UC[A-Za-z0-9_-]{20,})""")
        )
        for (regex in patterns) {
            val match = regex.find(html)
            if (match != null) return match.groupValues[1]
        }
        return null
    }

    /**
     * Extracts the balanced JSON object assigned to ytInitialData in YouTube HTML.
     */
    private fun extractYtInitialData(html: String): JSONObject? {
        val markers = listOf(
            "var ytInitialData = ",
            "window[\"ytInitialData\"] = ",
            "ytInitialData = "
        )
        for (marker in markers) {
            val markerIdx = html.indexOf(marker)
            if (markerIdx < 0) continue
            val startIdx = html.indexOf('{', markerIdx + marker.length)
            if (startIdx < 0) continue

            val jsonString = extractBalancedJsonObject(html, startIdx) ?: continue
            try {
                return JSONObject(jsonString)
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun extractBalancedJsonObject(text: String, startIndex: Int): String? {
        var depth = 0
        var inString = false
        var escaped = false
        val len = text.length

        for (i in startIndex until len) {
            val ch = text[i]
            if (inString) {
                if (escaped) {
                    escaped = false
                } else if (ch == '\\') {
                    escaped = true
                } else if (ch == '"') {
                    inString = false
                }
            } else {
                when (ch) {
                    '"' -> inString = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) {
                            return text.substring(startIndex, i + 1)
                        }
                    }
                }
            }
        }
        return null
    }

    private fun parseVideosFromJson(root: JSONObject): List<YouTubeVideo> {
        val videos = mutableListOf<YouTubeVideo>()
        val seen = HashSet<String>()

        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val videoObj = node.optJSONObject("videoRenderer")
                        ?: node.optJSONObject("gridVideoRenderer")
                        ?: node.optJSONObject("playlistVideoRenderer")

                    if (videoObj != null) {
                        val vid = videoObj.optString("videoId").trim()
                        if (vid.length >= 8 && seen.add(vid)) {
                            val title = extractText(videoObj.optJSONObject("title")).ifBlank { "Untitled Video" }
                            val duration = extractText(videoObj.optJSONObject("lengthText"))
                            val published = extractText(videoObj.optJSONObject("publishedTimeText"))
                            val views = extractText(videoObj.optJSONObject("shortViewCountText"))
                                .ifBlank { extractText(videoObj.optJSONObject("viewCountText")) }
                            val thumb = extractBestThumbnail(videoObj.optJSONObject("thumbnail"))
                                .ifBlank { "https://i.ytimg.com/vi/$vid/hqdefault.jpg" }

                            videos.add(
                                YouTubeVideo(
                                    videoId = vid,
                                    title = title,
                                    thumbnailUrl = thumb,
                                    publishedText = published,
                                    durationText = duration,
                                    viewsText = views
                                )
                            )
                        }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        walk(node.opt(key))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walk(node.opt(i))
                    }
                }
            }
        }

        walk(root)
        return videos
    }

    private fun parsePlaylistsFromJson(root: JSONObject): List<YouTubePlaylist> {
        val playlists = mutableListOf<YouTubePlaylist>()
        val seen = HashSet<String>()

        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    // 1. Classic gridPlaylistRenderer / playlistRenderer
                    val classic = node.optJSONObject("gridPlaylistRenderer")
                        ?: node.optJSONObject("playlistRenderer")
                    if (classic != null) {
                        val pid = classic.optString("playlistId").trim()
                        if (pid.isNotBlank() && seen.add(pid)) {
                            val title = extractText(classic.optJSONObject("title")).ifBlank { "Playlist" }
                            val count = extractText(classic.optJSONObject("videoCountText"))
                                .ifBlank { extractText(classic.optJSONObject("videoCountShortText")) }
                                .ifBlank {
                                    val rawCount = classic.optString("videoCount")
                                    if (rawCount.isNotBlank()) "$rawCount videos" else ""
                                }
                            val thumb = extractBestThumbnail(classic.optJSONObject("thumbnail"))
                                .ifBlank {
                                    val thumbsArr = classic.optJSONArray("thumbnails")
                                    if (thumbsArr != null && thumbsArr.length() > 0) {
                                        extractBestThumbnail(thumbsArr.optJSONObject(0))
                                    } else ""
                                }

                            playlists.add(
                                YouTubePlaylist(
                                    playlistId = pid,
                                    title = title,
                                    videoCountText = count,
                                    thumbnailUrl = thumb
                                )
                            )
                        }
                    }

                    // 2. Modern YouTube lockupViewModel (2024-2026 playlists tab layout)
                    val lockup = node.optJSONObject("lockupViewModel")
                    if (lockup != null) {
                        val contentType = lockup.optString("contentType")
                        val contentId = lockup.optString("contentId").trim()
                        val isPlaylist = contentType.contains("PLAYLIST", ignoreCase = true) ||
                            contentId.startsWith("PL") ||
                            contentId.startsWith("OLAK")

                        if (isPlaylist && contentId.isNotBlank() && seen.add(contentId)) {
                            val title = lockup.optJSONObject("metadata")
                                ?.optJSONObject("lockupMetadataViewModel")
                                ?.optJSONObject("title")
                                ?.optString("content")
                                ?.trim()
                                .orEmpty()
                                .ifBlank { "Playlist" }

                            val contentImage = lockup.optJSONObject("contentImage")
                            val thumb = findFirstImageSourceUrl(contentImage)
                            val badgeText = findBadgeText(contentImage)

                            playlists.add(
                                YouTubePlaylist(
                                    playlistId = contentId,
                                    title = title,
                                    videoCountText = badgeText,
                                    thumbnailUrl = thumb
                                )
                            )
                        }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        walk(node.opt(key))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walk(node.opt(i))
                    }
                }
            }
        }

        walk(root)
        return playlists
    }

    private fun extractPlaylistsFallbackRegex(html: String): List<YouTubePlaylist> {
        val regex = Regex(""""playlistId"\s*:\s*"(PL[A-Za-z0-9_-]{10,})"""")
        val seen = HashSet<String>()
        val list = mutableListOf<YouTubePlaylist>()
        regex.findAll(html).forEach { match ->
            val pid = match.groupValues[1]
            if (seen.add(pid)) {
                list.add(
                    YouTubePlaylist(
                        playlistId = pid,
                        title = "Wealth Orbit Playlist ${list.size + 1}",
                        videoCountText = "Playlist",
                        thumbnailUrl = ""
                    )
                )
            }
        }
        return list
    }

    private fun findFirstImageSourceUrl(node: Any?): String {
        var bestUrl = ""
        var bestWidth = -1

        fun walk(n: Any?) {
            when (n) {
                is JSONObject -> {
                    val sources = n.optJSONArray("sources")
                    if (sources != null) {
                        for (i in 0 until sources.length()) {
                            val item = sources.optJSONObject(i) ?: continue
                            val url = item.optString("url")
                            val w = item.optInt("width", 0)
                            if (url.startsWith("http") && w >= bestWidth) {
                                bestWidth = w
                                bestUrl = url
                            }
                        }
                    }
                    val keys = n.keys()
                    while (keys.hasNext()) {
                        walk(n.opt(keys.next()))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until n.length()) {
                        walk(n.opt(i))
                    }
                }
            }
        }

        walk(node)
        return bestUrl
    }

    private fun findBadgeText(node: Any?): String {
        var found = ""
        fun walk(n: Any?) {
            if (found.isNotBlank()) return
            when (n) {
                is JSONObject -> {
                    val badge = n.optJSONObject("thumbnailBadgeViewModel")
                    if (badge != null) {
                        val t = badge.optString("text").trim()
                        if (t.isNotBlank()) {
                            found = t
                            return
                        }
                    }
                    val keys = n.keys()
                    while (keys.hasNext()) {
                        walk(n.opt(keys.next()))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until n.length()) {
                        walk(n.opt(i))
                    }
                }
            }
        }
        walk(node)
        return found
    }

    private fun extractText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText")
        if (simple.isNotBlank()) return simple.trim()
        val content = obj.optString("content")
        if (content.isNotBlank()) return content.trim()
        val runs = obj.optJSONArray("runs")
        if (runs != null) {
            val sb = StringBuilder()
            for (i in 0 until runs.length()) {
                sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
            }
            return sb.toString().trim()
        }
        return ""
    }

    private fun extractBestThumbnail(obj: JSONObject?): String {
        val arr = obj?.optJSONArray("thumbnails") ?: return ""
        var best = ""
        var maxW = -1
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val url = item.optString("url")
            val w = item.optInt("width", 0)
            if (url.isNotBlank() && w >= maxW) {
                maxW = w
                best = if (url.startsWith("//")) "https:$url" else url
            }
        }
        return best
    }

    private fun fetchRssVideos(rssUrl: String): List<YouTubeVideo> {
        val xml = fetchHtml(rssUrl) ?: return emptyList()
        val results = mutableListOf<YouTubeVideo>()

        try {
            val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var inEntry = false
            var videoId = ""
            var title = ""
            var published = ""
            var thumbnail = ""
            var views = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name
                        if (tag == "entry") {
                            inEntry = true
                            videoId = ""
                            title = ""
                            published = ""
                            thumbnail = ""
                            views = ""
                        } else if (inEntry) {
                            when (tag) {
                                "yt:videoId" -> videoId = parser.nextText().trim()
                                "title" -> if (title.isBlank()) title = parser.nextText().trim()
                                "published" -> published = formatIsoDate(parser.nextText().trim())
                                "media:thumbnail" -> {
                                    val url = parser.getAttributeValue(null, "url")
                                    if (!url.isNullOrBlank()) thumbnail = url
                                }
                                "media:statistics" -> {
                                    val rawViews = parser.getAttributeValue(null, "views")?.toLongOrNull()
                                    if (rawViews != null && rawViews > 0) {
                                        views = formatViews(rawViews)
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "entry" && inEntry) {
                            inEntry = false
                            if (videoId.isNotBlank()) {
                                results.add(
                                    YouTubeVideo(
                                        videoId = videoId,
                                        title = title.ifBlank { "Wealth Orbit Video" },
                                        thumbnailUrl = thumbnail.ifBlank {
                                            "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                                        },
                                        publishedText = published,
                                        viewsText = views
                                    )
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
        }

        return results
    }

    private fun formatIsoDate(iso: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = input.parse(iso.take(19))
            val output = SimpleDateFormat("MMM d, yyyy", Locale.US)
            if (parsed != null) output.format(parsed) else iso.take(10)
        } catch (_: Exception) {
            iso.take(10)
        }
    }

    private fun formatViews(count: Long): String = when {
        count >= 1_000_000 -> String.format(Locale.US, "%.1fM views", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.US, "%.1fK views", count / 1_000.0)
        else -> "$count views"
    }
}
