package dev.pages.drrkm.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class HubData(
    val baseUrl: String,
    val count: Int,
    val sections: List<RouteSection>,
    val routes: List<FlatRoute>,
    val lastUpdatedMillis: Long,
    val isFromCache: Boolean
)

data class RouteSection(
    val title: String,
    val items: List<RouteItem>
)

data class RouteItem(
    val paths: List<String>,
    val target: String,
    val status: String,
    val dynamic: Boolean,
    val isStaticPage: Boolean
) {
    val primaryPath: String get() = paths.firstOrNull().orEmpty()
    val wildcardPrefix: String get() = primaryPath.removeSuffix("*").trimEnd('/') + "/"
}

data class FlatRoute(
    val path: String,
    val target: String,
    val section: String,
    val dynamic: Boolean,
    val isStaticPage: Boolean
)

object RoutesRepository {
    const val BASE_URL = "https://drrkm.pages.dev"
    private const val ROUTES_ENDPOINT = "$BASE_URL/routes.json"
    private const val CACHE_FILE_NAME = "routes_cache.json"

    suspend fun loadCached(context: Context): HubData? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.filesDir, CACHE_FILE_NAME)
            if (!file.exists()) return@withContext null
            val raw = file.readText(Charsets.UTF_8)
            parseRoutesJson(raw, file.lastModified(), isFromCache = true)
        }.getOrNull()
    }

    suspend fun fetchLive(context: Context): Result<HubData> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(ROUTES_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                useCaches = false
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "DR.RKM-Android")
            }

            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("Server returned HTTP $code")
                }
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val now = System.currentTimeMillis()
                val parsed = parseRoutesJson(body, now, isFromCache = false)
                if (parsed.sections.isEmpty()) {
                    error("Received empty routes list")
                }
                val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
                cacheFile.writeText(body, Charsets.UTF_8)
                parsed
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun parseRoutesJson(raw: String, timestamp: Long, isFromCache: Boolean): HubData {
        val root = JSONObject(raw)
        val baseUrl = root.optString("baseUrl", BASE_URL).trimEnd('/')
        val count = root.optInt("count", 0)

        val sections = mutableListOf<RouteSection>()
        val sectionsArr = root.optJSONArray("sections")
        if (sectionsArr != null) {
            for (i in 0 until sectionsArr.length()) {
                val secObj = sectionsArr.getJSONObject(i)
                val title = secObj.optString("title", "Links")
                val itemsArr = secObj.optJSONArray("items")
                val items = mutableListOf<RouteItem>()
                if (itemsArr != null) {
                    for (j in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.getJSONObject(j)
                        val pathsArr = itemObj.optJSONArray("paths")
                        val paths = mutableListOf<String>()
                        if (pathsArr != null) {
                            for (k in 0 until pathsArr.length()) {
                                paths.add(pathsArr.getString(k))
                            }
                        }
                        if (paths.isNotEmpty()) {
                            items.add(
                                RouteItem(
                                    paths = paths,
                                    target = itemObj.optString("target", ""),
                                    status = itemObj.optString("status", "302"),
                                    dynamic = itemObj.optBoolean("dynamic", false),
                                    isStaticPage = itemObj.optBoolean("isStaticPage", false)
                                )
                            )
                        }
                    }
                }
                if (items.isNotEmpty()) {
                    sections.add(RouteSection(title = title, items = items))
                }
            }
        }

        val routes = mutableListOf<FlatRoute>()
        val routesArr = root.optJSONArray("routes")
        if (routesArr != null) {
            for (i in 0 until routesArr.length()) {
                val r = routesArr.getJSONObject(i)
                routes.add(
                    FlatRoute(
                        path = r.optString("path", ""),
                        target = r.optString("target", ""),
                        section = r.optString("section", ""),
                        dynamic = r.optBoolean("dynamic", false),
                        isStaticPage = r.optBoolean("isStaticPage", false)
                    )
                )
            }
        }

        return HubData(
            baseUrl = baseUrl,
            count = if (count > 0) count else routes.size,
            sections = sections,
            routes = routes,
            lastUpdatedMillis = timestamp,
            isFromCache = isFromCache
        )
    }
}