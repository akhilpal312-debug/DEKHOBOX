package com.akhil.dekhobox.core.providers.movebox

import com.akhil.dekhobox.core.model.CatalogRow
import com.akhil.dekhobox.core.model.MediaDetail
import com.akhil.dekhobox.core.model.MediaItem
import com.akhil.dekhobox.core.model.MediaType
import com.akhil.dekhobox.core.model.StreamResult
import com.akhil.dekhobox.core.model.UniversalPlugin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Metadata-only Movebox provider.
 *
 * Reads the deployed Movebox metadata service (Stremio-compatible manifest, catalogs and meta
 * resources) and maps it onto [UniversalPlugin]. It never resolves streams, downloads or DRM:
 * [getStreamLinks] always returns an empty result so the existing playback engine is untouched.
 *
 * Responses are cached in memory for [cacheTtlMs] and every request has a short timeout, so a
 * slow or offline service never blocks search, home or detail screens.
 */
class MoveboxMetadataProvider(
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(12, TimeUnit.SECONDS)
        .build(),
    private val cacheTtlMs: Long = 5 * 60 * 1000L
) : UniversalPlugin {

    override val name: String = PROVIDER_NAME
    override val mainUrl: String = DEFAULT_BASE_URL
    override val supportedTypes: Set<MediaType> =
        setOf(MediaType.MOVIE, MediaType.TV_SERIES, MediaType.ANIME)
    override val providesMetadataDetails: Boolean = true

    private data class CacheEntry(val at: Long, val body: String?)

    private val cache = ConcurrentHashMap<String, CacheEntry>()

    private suspend fun getJsonObject(path: String): JsonObject? = withContext(Dispatchers.IO) {
        val url = baseUrl.trimEnd('/') + path
        val cached = cache[url]
        if (cached != null && System.currentTimeMillis() - cached.at < cacheTtlMs) {
            return@withContext cached.body?.let { body -> runCatching { parseObject(body) }.getOrNull() }
        }
        val body = runCatching {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "DekhoBox/1.3 MoveboxMetadata")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
        cache[url] = CacheEntry(System.currentTimeMillis(), body)
        body?.let { raw -> runCatching { parseObject(raw) }.getOrNull() }
    }

    private fun parseObject(raw: String): JsonObject? =
        runCatching { Json.parseToJsonElement(raw).jsonObject }.getOrNull()

    private fun mapMeta(obj: JsonObject, fallbackType: MediaType): MediaItem? {
        val id = obj.string("id")?.takeIf { it.isNotBlank() } ?: return null
        val title = cleanTitle(obj.string("name") ?: return null).takeIf { it.isNotBlank() } ?: return null
        val genres = obj.stringList("genres")

        val type = when {
            obj.string("type").equals("series", ignoreCase = true) ->
                if (genres.any { it.contains("anime", ignoreCase = true) }) MediaType.ANIME else MediaType.TV_SERIES
            fallbackType == MediaType.ANIME -> MediaType.ANIME
            else -> fallbackType
        }

        return MediaItem(
            id = id,
            title = title,
            url = runCatching { obj.array("links")?.firstOrNull()?.jsonObject?.string("url") }
                .getOrNull()?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL,
            posterUrl = obj.httpUrl("poster"),
            backdropUrl = obj.httpUrl("background"),
            type = type,
            year = obj.string("releaseInfo")?.toIntOrNull(),
            rating = obj.string("imdbRating")?.takeIf { it.isNotBlank() },
            provider = PROVIDER_NAME,
            genres = genres
        )
    }

    private suspend fun catalog(type: String, catalogId: String, search: String? = null): List<MediaItem> {
        val query = search?.takeIf { it.isNotBlank() }?.let {
            "?search=" + URLEncoder.encode(it, "UTF-8")
        }.orEmpty()
        val payload = getJsonObject("/catalog/$type/$catalogId.json$query") ?: return emptyList()
        val metas = payload.array("metas") ?: return emptyList()
        val fallbackType = if (type == "movie") MediaType.MOVIE else MediaType.TV_SERIES
        return metas.mapNotNull { element ->
            runCatching { element.jsonObject }.getOrNull()?.let { mapMeta(it, fallbackType) }
        }
    }

    override suspend fun getHomeCatalog(): List<CatalogRow> = coroutineScope {
        val movies = async { catalog("movie", "movebox_movies") }
        val series = async { catalog("series", "movebox_series") }
        val anime = async { catalog("series", "movebox_anime") }
        listOf(
            CatalogRow("Movebox Movies", movies.await(), eyebrow = "MOVEBOX"),
            CatalogRow("Movebox Series", series.await(), eyebrow = "MOVEBOX"),
            CatalogRow("Movebox Anime", anime.await(), eyebrow = "ANIME")
        ).filter { it.items.isNotEmpty() }
    }

    override suspend fun search(query: String): List<MediaItem> {
        if (query.isBlank()) return emptyList()
        return coroutineScope {
            val movies = async { catalog("movie", "movebox_movies", query) }
            val series = async { catalog("series", "movebox_series", query) }
            val anime = async { catalog("series", "movebox_anime", query) }
            (movies.await() + series.await() + anime.await()).distinctBy { it.id }
        }
    }

    override suspend fun getDetails(mediaItem: MediaItem): MediaDetail = withContext(Dispatchers.IO) {
        val type = if (mediaItem.type == MediaType.MOVIE) "movie" else "series"
        val meta = getJsonObject("/meta/$type/${URLEncoder.encode(mediaItem.id, "UTF-8")}.json")
            ?.obj("meta")
        val genres = meta?.stringList("genres").orEmpty()

        MediaDetail(
            id = mediaItem.id,
            title = cleanTitle(meta?.string("name") ?: mediaItem.title)
                .ifBlank { mediaItem.title },
            url = mediaItem.url,
            posterUrl = meta?.httpUrl("poster") ?: mediaItem.posterUrl,
            backdropUrl = meta?.httpUrl("background") ?: mediaItem.backdropUrl,
            type = mediaItem.type,
            year = meta?.string("releaseInfo")?.toIntOrNull() ?: mediaItem.year,
            synopsis = meta?.string("description")?.takeIf { it.isNotBlank() },
            genres = genres.ifEmpty { mediaItem.genres },
            rating = meta?.string("imdbRating")?.takeIf { it.isNotBlank() } ?: mediaItem.rating,
            provider = mediaItem.provider ?: PROVIDER_NAME
        )
    }

    /** Metadata only: Movebox never provides playable sources. */
    override suspend fun getStreamLinks(episodeData: String): StreamResult =
        StreamResult(emptyList(), emptyList())

    companion object {
        const val PROVIDER_NAME = "Movebox Metadata"
        const val DEFAULT_BASE_URL = "https://movebox-metadata-provider.vercel.app"

        private val watchPrefix = Regex("""^watch\s+""", RegexOption.IGNORE_CASE)
        private val streamingSuffix = Regex("""\s+streaming\s+online.*$""", RegexOption.IGNORE_CASE)
        private val siteSuffix = Regex("""\s*\|\s*movebox.*$""", RegexOption.IGNORE_CASE)

        /** Strips the site's SEO wrapper, for example "Watch X Streaming Online on Movebox". */
        internal fun cleanTitle(raw: String): String {
            var title = raw.trim()
            title = title.replace(watchPrefix, "")
            title = title.replace(streamingSuffix, "")
            title = title.replace(siteSuffix, "")
            return title.trim()
        }
    }
}

private fun JsonObject.string(key: String): String? =
    runCatching { this[key]?.jsonPrimitive?.contentOrNull }.getOrNull()

private fun JsonObject.obj(key: String): JsonObject? =
    runCatching { this[key]?.jsonObject }.getOrNull()

private fun JsonObject.array(key: String): JsonArray? =
    runCatching { this[key]?.jsonArray }.getOrNull()

private fun JsonObject.httpUrl(key: String): String? =
    string(key)?.takeIf { it.startsWith("http://") || it.startsWith("https://") }

private fun JsonObject.stringList(key: String): List<String> {
    val arr = array(key) ?: return emptyList()
    return arr.mapNotNull { element ->
        runCatching { element.jsonPrimitive.contentOrNull }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
