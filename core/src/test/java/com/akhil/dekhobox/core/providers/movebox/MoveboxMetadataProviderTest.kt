package com.akhil.dekhobox.core.providers.movebox

import com.akhil.dekhobox.core.model.MediaItem
import com.akhil.dekhobox.core.model.MediaType
import com.akhil.dekhobox.core.registry.PluginRegistry
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoveboxMetadataProviderTest {

    private val catalogBody = """
        {"metas":[
          {"id":"movebox:alpha","type":"movie","name":"Alpha Movie","poster":"https://img.test/a.jpg","releaseInfo":"2024","imdbRating":"7.5","genres":["Action"],"links":[{"url":"https://movebox.run/detail/alpha"}]},
          {"id":"movebox:anime-one","type":"series","name":"Anime One","poster":"https://img.test/b.jpg","genres":["Anime","Adventure"]}
        ]}
    """.trimIndent()

    private val metaBody = """
        {"meta":{"id":"movebox:alpha","type":"movie","name":"Alpha Movie","poster":"https://img.test/a.jpg","background":"https://img.test/a-wide.jpg","description":"A test synopsis.","releaseInfo":"2024","imdbRating":"7.5","genres":["Action"]}}
    """.trimIndent()

    private var calls = 0

    private fun provider(): MoveboxMetadataProvider {
        val interceptor = Interceptor { chain ->
            calls++
            val path = chain.request().url.encodedPath
            val body = when {
                path.startsWith("/meta/") -> metaBody
                path.startsWith("/catalog/") -> catalogBody
                else -> "{}"
            }
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(body.toResponseBody("application/json".toMediaType()))
                .build()
        }
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        return MoveboxMetadataProvider(baseUrl = "https://unit.test", client = client)
    }

    @Test
    fun `registers as a metadata-only plugin with movie series and anime support`() {
        val registry = PluginRegistry()
        val p = provider()
        registry.registerPlugin(p)
        assertEquals(MoveboxMetadataProvider.PROVIDER_NAME, registry.getPlugin("Movebox Metadata")?.name)
        assertTrue(p.providesMetadataDetails)
        assertTrue(p.supportedTypes.containsAll(listOf(MediaType.MOVIE, MediaType.TV_SERIES, MediaType.ANIME)))
    }

    @Test
    fun `search maps ids, posters, ratings and anime type`() = runBlocking {
        val results = provider().search("alpha")
        assertEquals(2, results.size)
        val movie = results.first { it.id == "movebox:alpha" }
        assertEquals(MediaType.ANIME, results.first { it.id == "movebox:anime-one" }.type)
        assertEquals("movebox:alpha", movie.id)
        assertEquals("Alpha Movie", movie.title)
        assertEquals("https://img.test/a.jpg", movie.posterUrl)
        assertEquals(2024, movie.year)
        assertEquals("7.5", movie.rating)
        assertEquals(MoveboxMetadataProvider.PROVIDER_NAME, movie.provider)
        assertEquals(MediaType.MOVIE, movie.type)
    }

    @Test
    fun `details map synopsis genres and backdrop`() = runBlocking {
        val detail = provider().getDetails(
            MediaItem(
                id = "movebox:alpha",
                title = "Alpha Movie",
                url = "https://movebox.run/detail/alpha",
                posterUrl = null,
                type = MediaType.MOVIE,
                provider = MoveboxMetadataProvider.PROVIDER_NAME
            )
        )
        assertEquals("Alpha Movie", detail.title)
        assertEquals("A test synopsis.", detail.synopsis)
        assertEquals("https://img.test/a-wide.jpg", detail.backdropUrl)
        assertEquals(listOf("Action"), detail.genres)
        assertTrue(detail.episodes.isEmpty())
    }

    @Test
    fun `responses are cached and repeat calls reuse them`() = runBlocking {
        val p = provider()
        p.search("alpha")
        val afterFirst = calls
        p.search("alpha")
        assertEquals(afterFirst, calls)
    }

    @Test
    fun `offline service returns empty results instead of throwing`() = runBlocking {
        val failing = OkHttpClient.Builder().addInterceptor { chain ->
            throw java.io.IOException("offline")
        }.build()
        val p = MoveboxMetadataProvider(baseUrl = "https://unit.test", client = failing)
        assertTrue(p.search("alpha").isEmpty())
        assertTrue(p.getHomeCatalog().isEmpty())
    }

    @Test
    fun `server SEO title wrapper is removed`() {
        assertEquals(
            "Raj Tilak",
            MoveboxMetadataProvider.cleanTitle("Watch Raj Tilak Streaming Online on Movebox")
        )
        assertEquals("Zen Courtyard", MoveboxMetadataProvider.cleanTitle("Zen Courtyard | Movebox"))
        assertEquals("Alpha Movie", MoveboxMetadataProvider.cleanTitle("Alpha Movie"))
    }

    @Test
    fun `streams are always empty`() = runBlocking {
        val result = provider().getStreamLinks("movebox:alpha")
        assertTrue(result.streams.isEmpty())
        assertTrue(result.subtitles.isEmpty())
    }
}
