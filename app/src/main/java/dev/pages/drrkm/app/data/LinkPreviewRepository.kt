package dev.pages.drrkm.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import dev.pages.drrkm.app.ui.PreviewInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.Charset
import java.security.MessageDigest

data class LivePreviewData(
    val title: String?,
    val desc: String?,
    val imageBitmap: Bitmap?,
    val isLive: Boolean
)

object LinkPreviewRepository {

    private const val CACHE_DIR_NAME = "og_cache"
    private const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L
    private const val MAX_CACHE_PAIRS = 30
    private const val MAX_REDIRECTS = 3
    private const val CONNECT_TIMEOUT_MS = 3000
    private const val READ_TIMEOUT_MS = 3500
    private const val MAX_HEAD_BYTES = 65_536
    private const val MAX_IMAGE_BYTES = 2_000_000
    private const val MAX_IMAGE_WIDTH = 720
    private const val USER_AGENT = "Mozilla/5.0 (compatible; DRRKM-App/1.1)"

    private val JUNK_KEYWORDS = listOf(
        "log in",
        "login",
        "sign in",
        "sign up",
        "just a moment",
        "attention required",
        "access denied",
        "verify you are human",
        "captcha",
        "page not found",
        "403 forbidden"
    )

    private val BARE_BRAND_TITLES = setOf(
        "instagram",
        "linkedin",
        "x",
        "facebook",
        "threads"
    )

    private val DESC_WALL_PHRASES = listOf(
        "log in to",
        "sign in to",
        "create an account",
        "just a moment",
        "attention required",
        "access denied",
        "verify you are human",
        "captcha",
        "enable javascript",
        "403 forbidden"
    )

    private val META_TAG_REGEX = Regex(
        """<meta\s+([^>]*?)/?>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val ATTR_REGEX = Regex(
        """([a-zA-Z0-9_:-]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'>]+))"""
    )

    private val TITLE_TAG_REGEX = Regex(
        """<title[^>]*>(.*?)</title>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val COMMENT_REGEX = Regex(
        """<!--[\s\S]*?-->"""
    )

    private val ENTITY_REGEX = Regex(
        """&(#x[0-9a-fA-F]+|#\d+|amp|quot|apos|lt|gt|nbsp);""",
        RegexOption.IGNORE_CASE
    )

    private val WHITESPACE_REGEX = Regex("""\s+""")

    suspend fun fetchPreview(context: Context, info: PreviewInfo): LivePreviewData =
        withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
            val cacheKey = sha256(info.targetUrl)
            val metaFile = File(cacheDir, "$cacheKey.json")
            val imgFile = File(cacheDir, "$cacheKey.img")
            val now = System.currentTimeMillis()

            // 1. Check 24h disk cache
            if (metaFile.exists() && (now - metaFile.lastModified()) in 0L until CACHE_TTL_MS) {
                val cached = readCachedPreview(metaFile, imgFile, info)
                if (cached != null) return@withContext cached
            }

            // 2. Lean head-only HTML fetch (skipped for static pages)
            var scrapedMeta: ScrapedOg? = null
            var htmlAttemptSucceeded = false
            if (!info.isStaticPage) {
                val headResult = fetchHeadHtml(info.targetUrl)
                if (headResult != null) {
                    htmlAttemptSucceeded = true
                    scrapedMeta = parseOgHead(headResult.html, headResult.finalUrl)
                }
            }

            val rawTitle = scrapedMeta?.title
            val rawDesc = scrapedMeta?.desc
            val cleanTitle = rawTitle?.takeUnless(::isJunkTitle)
            val titleWasJunk = rawTitle != null && cleanTitle == null
            val cleanDesc = rawDesc?.takeUnless { isJunkDesc(it, titleWasJunk) }

            val resolvedTitle = if (info.isCurated) {
                info.title
            } else {
                cleanTitle ?: info.title
            }
            val resolvedDesc = if (info.isCurated) {
                info.desc
            } else {
                cleanDesc ?: info.desc
            }

            // 3. Download curated imageUrl first, falling back to scraped og:image
            val candidates = listOfNotNull(
                info.imageUrl?.takeIf { it.isNotBlank() },
                scrapedMeta?.imageUrl?.takeIf { it.isNotBlank() }
            ).distinct()

            var imageBytes: ByteArray? = null
            var bitmap: Bitmap? = null
            for (imgUrl in candidates) {
                val downloaded = downloadImageBytes(imgUrl) ?: continue
                val decoded = decodeSampledBitmap(downloaded, MAX_IMAGE_WIDTH)
                if (decoded != null) {
                    imageBytes = downloaded
                    bitmap = decoded
                    break
                }
            }

            val hasLiveContent = bitmap != null || (!info.isCurated && (cleanTitle != null || cleanDesc != null))
            val shouldCache = htmlAttemptSucceeded || bitmap != null

            // Persist to disk cache when network fetch succeeded (or image loaded)
            if (shouldCache) {
                try {
                    if (imageBytes != null) {
                        imgFile.writeBytes(imageBytes)
                    } else if (imgFile.exists()) {
                        imgFile.delete()
                    }
                    val json = JSONObject().apply {
                        put("title", cleanTitle ?: "")
                        put("desc", cleanDesc ?: "")
                        put("isLive", hasLiveContent)
                    }
                    metaFile.writeText(json.toString(), Charsets.UTF_8)
                    pruneCache(cacheDir)
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    // Non-fatal cache write failure
                }
            }

            LivePreviewData(
                title = resolvedTitle,
                desc = resolvedDesc,
                imageBitmap = bitmap,
                isLive = hasLiveContent
            )
        }

    private fun readCachedPreview(
        metaFile: File,
        imgFile: File,
        info: PreviewInfo
    ): LivePreviewData? {
        return try {
            val json = JSONObject(metaFile.readText(Charsets.UTF_8))
            val rawCachedTitle = json.optString("title", "").takeIf { it.isNotBlank() }
            val rawCachedDesc = json.optString("desc", "").takeIf { it.isNotBlank() }
            val cachedTitle = rawCachedTitle?.takeUnless(::isJunkTitle)
            val cachedTitleWasJunk = rawCachedTitle != null && cachedTitle == null
            val cachedDesc = rawCachedDesc?.takeUnless { isJunkDesc(it, cachedTitleWasJunk) }
            val isLive = json.optBoolean("isLive", false)

            val bitmap = if (imgFile.exists() && imgFile.length() in 1L..MAX_IMAGE_BYTES.toLong()) {
                decodeSampledBitmap(imgFile.readBytes(), MAX_IMAGE_WIDTH)
            } else {
                null
            }

            LivePreviewData(
                title = if (info.isCurated) info.title else (cachedTitle ?: info.title),
                desc = if (info.isCurated) info.desc else (cachedDesc ?: info.desc),
                imageBitmap = bitmap,
                isLive = isLive
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            null
        }
    }

    private data class HeadFetchResult(
        val finalUrl: String,
        val html: String
    )

    private data class ScrapedOg(
        val title: String?,
        val desc: String?,
        val imageUrl: String?
    )

    private fun fetchHeadHtml(startUrl: String): HeadFetchResult? {
        var currentUrl = startUrl
        var redirects = 0

        while (redirects <= MAX_REDIRECTS) {
            val parsed = try {
                URL(currentUrl)
            } catch (_: Exception) {
                return null
            }
            if (parsed.protocol.lowercase() !in setOf("http", "https")) return null

            val conn = try {
                (parsed.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", USER_AGENT)
                    setRequestProperty("Accept", "text/html,application/xhtml+xml")
                }
            } catch (_: Exception) {
                return null
            }

            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")?.trim()
                    if (location.isNullOrEmpty() || redirects >= MAX_REDIRECTS) {
                        return null
                    }
                    currentUrl = URL(parsed, location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) return null

                val contentType = conn.contentType?.lowercase().orEmpty()
                if (contentType.isNotEmpty() &&
                    !contentType.contains("html") &&
                    !contentType.contains("xml") &&
                    !contentType.contains("text")
                ) {
                    return null
                }

                val charset = parseCharset(conn.contentType)
                val out = ByteArrayOutputStream()
                val buf = ByteArray(4096)
                var headEndByteOffset = -1

                conn.inputStream.use { input ->
                    while (out.size() < MAX_HEAD_BYTES) {
                        val remaining = MAX_HEAD_BYTES - out.size()
                        val read = input.read(buf, 0, minOf(buf.size, remaining))
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        val latin1 = out.toByteArray().toString(Charsets.ISO_8859_1)
                        val idx = latin1.indexOf("</head>", ignoreCase = true)
                        if (idx >= 0) {
                            headEndByteOffset = idx + 7
                            break
                        }
                    }
                }

                val rawBytes = out.toByteArray()
                val sliceLength = if (headEndByteOffset in 0..rawBytes.size) headEndByteOffset else rawBytes.size
                val htmlText = String(rawBytes, 0, sliceLength, charset)

                return HeadFetchResult(finalUrl = currentUrl, html = htmlText)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                return null
            } finally {
                conn.disconnect()
            }
        }
        return null
    }

    private fun parseOgHead(rawHtml: String, finalUrl: String): ScrapedOg {
        val cleanedHtml = COMMENT_REGEX.replace(rawHtml, " ")
        var ogTitle: String? = null
        var twTitle: String? = null
        var ogDesc: String? = null
        var twDesc: String? = null
        var metaDesc: String? = null
        var ogImage: String? = null
        var twImage: String? = null

        for (match in META_TAG_REGEX.findAll(cleanedHtml)) {
            val attrBlock = match.groupValues[1]
            val attrs = mutableMapOf<String, String>()
            for (attr in ATTR_REGEX.findAll(attrBlock)) {
                val name = attr.groupValues[1].lowercase()
                val rawVal = attr.groupValues[2].ifEmpty {
                    attr.groupValues[3].ifEmpty { attr.groupValues[4] }
                }
                attrs[name] = decodeHtmlEntities(rawVal).trim()
            }
            val key = (attrs["property"] ?: attrs["name"] ?: "").lowercase()
            val content = attrs["content"]?.takeIf { it.isNotBlank() } ?: continue
            when (key) {
                "og:title" -> if (ogTitle == null) ogTitle = content
                "twitter:title" -> if (twTitle == null) twTitle = content
                "og:description" -> if (ogDesc == null) ogDesc = content
                "twitter:description" -> if (twDesc == null) twDesc = content
                "description" -> if (metaDesc == null) metaDesc = content
                "og:image", "og:image:secure_url" -> if (ogImage == null) ogImage = content
                "twitter:image", "twitter:image:src" -> if (twImage == null) twImage = content
            }
        }

        val htmlTitle = TITLE_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)
            ?.let { decodeHtmlEntities(it) }
            ?.replace(WHITESPACE_REGEX, " ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        val chosenTitle = (ogTitle ?: twTitle ?: htmlTitle)
            ?.replace(WHITESPACE_REGEX, " ")
            ?.trim()

        val chosenDesc = (ogDesc ?: twDesc ?: metaDesc)
            ?.replace(WHITESPACE_REGEX, " ")
            ?.trim()

        val rawImage = ogImage ?: twImage
        val resolvedImage = rawImage?.let { resolveAbsoluteHttpUrl(finalUrl, it) }

        return ScrapedOg(
            title = chosenTitle,
            desc = chosenDesc,
            imageUrl = resolvedImage
        )
    }

    private fun downloadImageBytes(startUrl: String): ByteArray? {
        var currentUrl = startUrl
        var redirects = 0

        while (redirects <= MAX_REDIRECTS) {
            val parsed = try {
                URL(currentUrl)
            } catch (_: Exception) {
                return null
            }
            if (parsed.protocol.lowercase() !in setOf("http", "https")) return null

            val conn = try {
                (parsed.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", USER_AGENT)
                    setRequestProperty("Accept", "image/*")
                }
            } catch (_: Exception) {
                return null
            }

            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")?.trim()
                    if (location.isNullOrEmpty() || redirects >= MAX_REDIRECTS) {
                        return null
                    }
                    currentUrl = URL(parsed, location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) return null

                val contentType = conn.contentType?.lowercase().orEmpty()
                if (contentType.isNotEmpty() &&
                    !contentType.startsWith("image/") &&
                    !contentType.contains("octet-stream")
                ) {
                    return null
                }

                val declaredLength = conn.contentLengthLong
                if (declaredLength > MAX_IMAGE_BYTES) return null

                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                conn.inputStream.use { input ->
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        if (out.size() + read > MAX_IMAGE_BYTES) return null
                        out.write(buf, 0, read)
                    }
                }
                val bytes = out.toByteArray()
                return bytes.takeIf { it.isNotEmpty() }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                return null
            } finally {
                conn.disconnect()
            }
        }
        return null
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxWidth: Int): Bitmap? {
        if (bytes.isEmpty()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while ((bounds.outWidth + sampleSize - 1) / sampleSize > maxWidth) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (_: Exception) {
            null
        }
    }

    private fun isJunkTitle(text: String?): Boolean {
        val trimmed = text?.trim().orEmpty()
        if (trimmed.length < 2) return true
        val lower = trimmed.lowercase()
        if (lower in BARE_BRAND_TITLES) return true
        return JUNK_KEYWORDS.any { lower.contains(it) }
    }

    private fun isJunkDesc(text: String?, titleWasJunk: Boolean): Boolean {
        if (titleWasJunk) return true
        val trimmed = text?.trim().orEmpty()
        if (trimmed.length < 2) return true
        val lower = trimmed.lowercase()
        return DESC_WALL_PHRASES.any { lower.contains(it) }
    }

    private fun decodeHtmlEntities(raw: String): String {
        if (!raw.contains('&')) return raw
        return ENTITY_REGEX.replace(raw) { match ->
            val token = match.groupValues[1]
            when (token.lowercase()) {
                "amp" -> "&"
                "quot" -> "\""
                "apos" -> "'"
                "lt" -> "<"
                "gt" -> ">"
                "nbsp" -> " "
                else -> when {
                    token.startsWith("#x", ignoreCase = true) -> {
                        val code = token.substring(2).toIntOrNull(16)
                        if (code != null && Character.isValidCodePoint(code)) {
                            String(Character.toChars(code))
                        } else {
                            match.value
                        }
                    }
                    token.startsWith("#") -> {
                        val code = token.substring(1).toIntOrNull()
                        if (code != null && Character.isValidCodePoint(code)) {
                            String(Character.toChars(code))
                        } else {
                            match.value
                        }
                    }
                    else -> match.value
                }
            }
        }
    }

    private fun resolveAbsoluteHttpUrl(baseUrl: String, raw: String): String? {
        return try {
            val resolved = URL(URL(baseUrl), raw.trim())
            if (resolved.protocol.lowercase() in setOf("http", "https")) {
                resolved.toString()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseCharset(contentType: String?): Charset {
        if (contentType.isNullOrBlank()) return Charsets.UTF_8
        val match = Regex("""charset\s*=\s*["']?([a-zA-Z0-9._-]+)""", RegexOption.IGNORE_CASE)
            .find(contentType)
        val name = match?.groupValues?.getOrNull(1) ?: return Charsets.UTF_8
        return try {
            Charset.forName(name)
        } catch (_: Exception) {
            Charsets.UTF_8
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun pruneCache(cacheDir: File) {
        val files = cacheDir.listFiles() ?: return
        val metaFiles = files.filter { it.extension == "json" }.sortedBy { it.lastModified() }
        if (metaFiles.size > MAX_CACHE_PAIRS) {
            val toDelete = metaFiles.size - MAX_CACHE_PAIRS
            for (i in 0 until toDelete) {
                val meta = metaFiles[i]
                val img = File(cacheDir, "${meta.nameWithoutExtension}.img")
                meta.delete()
                if (img.exists()) img.delete()
            }
        }
        val activeKeys = cacheDir.listFiles()
            ?.filter { it.extension == "json" }
            ?.mapTo(mutableSetOf()) { it.nameWithoutExtension }
            .orEmpty()
        files.filter { it.extension == "img" && it.nameWithoutExtension !in activeKeys }
            .forEach { it.delete() }
    }
}
