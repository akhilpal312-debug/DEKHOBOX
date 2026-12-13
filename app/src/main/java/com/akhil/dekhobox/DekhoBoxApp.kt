package com.akhil.dekhobox

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import coil3.request.crossfade
import com.akhil.dekhobox.app.plugin.PluginRepositoryService
import com.akhil.dekhobox.core.network.DohDns
import com.akhil.dekhobox.core.registry.PluginRegistry
import com.akhil.dekhobox.core.util.AppSessionManager
import com.akhil.dekhobox.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okio.Path.Companion.toOkioPath
import java.util.concurrent.TimeUnit

class DekhoBoxApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("dekhobox_session", Context.MODE_PRIVATE)
        val lastIndex = prefs.getInt("launch_session_index", 0)
        val nextIndex = lastIndex + 1
        prefs.edit().putInt("launch_session_index", nextIndex).apply()
        AppSessionManager.initialize(nextIndex)

        // Initialize 50MB HTTP disk cache and connection pool immediately
        DohDns.initHttpCache(cacheDir)
        com.akhil.dekhobox.core.util.TmdbBridge.initDiskCache(cacheDir)
        com.akhil.dekhobox.core.util.TmdbBridge.configureStaticCatalog(com.akhil.dekhobox.core.BuildConfig.STATIC_CATALOG_BASE_URL)

        // Immediately warm DNS in parallel for all critical media, poster CDN, and metadata hosts
        // BEFORE any UI, catalog, or Coil image requests fire!
        DohDns.DEFAULT.prefetch(
            "euthopiar-vault.sehgalvansh716.workers.dev",
            "thearcreactorguy.github.io",
            "image.tmdb.org",
            "api.themoviedb.org",
            "graphql.anilist.co"
        )

        // Synchronously initialize JsPluginStorage, AddonRepository, and P2P engine instances
        com.akhil.dekhobox.core.js.JsPluginStorage.getInstance(this)
        com.akhil.dekhobox.core.addons.AddonRepository.getInstance(this)
        com.akhil.dekhobox.core.p2p.P2pStreamingEngine.initialize(this)
        com.akhil.dekhobox.core.p2p.P2pSettingsRepository.initialize(this)
        com.akhil.dekhobox.core.browser.HeadlessWebResolver.getInstance(this)
        com.akhil.dekhobox.data.tv.TvCompanionManager.getInstance(this)

        val appScope = CoroutineScope(Dispatchers.IO)

        // Critical startup path: initialize plugins & restore active provider immediately
        appScope.launch {
            try {
                com.akhil.dekhobox.core.js.JsPluginStorage.getInstance(this@DekhoBoxApp).initialize()
                com.akhil.dekhobox.core.addons.AddonRepository.getInstance(this@DekhoBoxApp).initialize()
            } catch (_: Exception) {}

            // Register the built-in metadata-only Movebox provider (no streams, no downloads).
            try {
                PluginRegistry.Default.registerPlugin(
                    com.akhil.dekhobox.core.providers.movebox.MoveboxMetadataProvider(
                        client = DohDns.metadataClient
                    )
                )
            } catch (e: Exception) {
                android.util.Log.w("DekhoBoxApp", "Movebox provider registration failed: ${e.message}")
            }

            try {
                val savedProvider = PreferencesRepository.getInstance(this@DekhoBoxApp).activeProvider.first()
                if (savedProvider.isNotBlank()) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                }
            } catch (_: Exception) {}

            try {
                PluginRepositoryService.getInstance(this@DekhoBoxApp).initializePlugins()
            } catch (_: Exception) {}

            try {
                val prefsRepo = PreferencesRepository.getInstance(this@DekhoBoxApp)
                val savedProvider = prefsRepo.activeProvider.first()
                if (savedProvider.isNotBlank() && PluginRegistry.Default.getPlugin(savedProvider) != null) {
                    PluginRegistry.Default.setActivePlugin(savedProvider)
                } else {
                    val firstPublic = PluginRepositoryService.getInstance(this@DekhoBoxApp)
                        .getInstalledPublicPlugins()
                        .firstOrNull { it.isEnabled }
                    if (firstPublic != null) {
                        PluginRegistry.Default.setActivePlugin(firstPublic.name)
                        prefsRepo.setActiveProvider(firstPublic.name)
                    }
                }
            } catch (_: Exception) {}

            // Non-blocking plugin auto-update check after startup settles
            launch {
                delay(6_000L)
                try {
                    val updated = PluginRepositoryService.getInstance(this@DekhoBoxApp)
                        .checkAndAutoUpdatePlugins(installNewFromRepos = false)
                    if (updated > 0) {
                        android.util.Log.i("DekhoBoxApp", "Auto-updated $updated provider plugin(s) on launch")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("DekhoBoxApp", "Startup plugin auto-update error: ${e.message}")
                }
            }
        }

        // Independent preference observers (P2P policy & Debrid) — never block plugin init
        appScope.launch {
            try {
                val prefsRepo = PreferencesRepository.getInstance(this@DekhoBoxApp)
                launch {
                    prefsRepo.p2pStreamsEnabled.collect { enabled ->
                        com.akhil.dekhobox.core.p2p.P2pSettingsRepository.setP2pEnabled(enabled)
                    }
                }
                launch {
                    kotlinx.coroutines.flow.combine(
                        prefsRepo.debridEnabled,
                        prefsRepo.activeDebridProvider,
                        prefsRepo.realDebridApiKey,
                        prefsRepo.allDebridApiKey,
                        prefsRepo.torBoxApiKey
                    ) { enabled, provider, rdKey, adKey, tbKey ->
                        if (!enabled) {
                            com.akhil.dekhobox.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
                            return@combine
                        }
                        val pType = com.akhil.dekhobox.core.debrid.DebridProviderType.fromId(provider)
                        val key = when (pType) {
                            com.akhil.dekhobox.core.debrid.DebridProviderType.REAL_DEBRID -> rdKey
                            com.akhil.dekhobox.core.debrid.DebridProviderType.ALL_DEBRID -> adKey
                            com.akhil.dekhobox.core.debrid.DebridProviderType.TORBOX -> tbKey
                            com.akhil.dekhobox.core.debrid.DebridProviderType.NONE -> ""
                        }
                        if (pType != com.akhil.dekhobox.core.debrid.DebridProviderType.NONE && key.isNotBlank()) {
                            com.akhil.dekhobox.core.debrid.DebridManager.getInstance().setActiveProviders(
                                listOf(com.akhil.dekhobox.core.debrid.DebridManager.ActiveDebridProvider(pType, true))
                            )
                        } else {
                            com.akhil.dekhobox.core.debrid.DebridManager.getInstance().setActiveProviders(emptyList())
                        }
                    }.collect { }
                }
            } catch (_: Exception) {}
        }

        // Deferred smart cache maintenance: runs well after Home catalog & posters finish hydrating
        // so it NEVER competes with startup disk I/O or network fetches.
        appScope.launch {
            delay(20_000L)
            try {
                com.akhil.dekhobox.data.cache.AppCacheManager.runAutomaticMaintenance(this@DekhoBoxApp)
            } catch (_: Exception) {}
        }
    }

    private val imageHttpClient by lazy {
        DohDns.sharedBaseClient.newBuilder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .dispatcher(
                okhttp3.Dispatcher().apply {
                    maxRequests = 64
                    maxRequestsPerHost = 20
                }
            )
            .addInterceptor { chain ->
                val orig = chain.request()
                val req = if (orig.header("User-Agent") == null) {
                    orig.newBuilder()
                        .header(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                        )
                        .build()
                } else {
                    orig
                }
                try {
                    val response = chain.proceed(req)
                    if (!response.isSuccessful && (response.code == 429 || response.code in 500..599)) {
                        response.close()
                        chain.proceed(req)
                    } else {
                        response
                    }
                } catch (e: java.io.IOException) {
                    if (chain.call().isCanceled()) throw e
                    chain.proceed(req)
                }
            }
            .build()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { imageHttpClient }
                    )
                )
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(com.akhil.dekhobox.data.cache.AppCacheManager.getCoilDiskCacheCapBytes(this))
                    .build()
            }
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    allowHardware(true)
                } else {
                    bitmapConfig(Bitmap.Config.ARGB_8888)
                    allowHardware(false)
                }
            }
            .crossfade(220)
            .build()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Coil 3 trims memory proportionally on routine trim events.
        // Only clear the entire bitmap cache under extreme background eviction pressure
        // so browsing between Home, Details, Search, and Library never forces poster reloads.
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            runCatching {
                coil3.SingletonImageLoader.get(this).memoryCache?.clear()
            }
        }
    }
}
