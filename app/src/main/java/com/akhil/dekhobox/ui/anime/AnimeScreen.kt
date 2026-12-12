package com.akhil.dekhobox.ui.anime

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.akhil.dekhobox.core.model.CatalogRow
import com.akhil.dekhobox.core.model.MediaItem
import com.akhil.dekhobox.core.repository.ProviderRepository
import com.akhil.dekhobox.ui.components.ContentRow
import com.akhil.dekhobox.ui.theme.AppFontFamily
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.LocalNavigationLayout
import com.akhil.dekhobox.ui.theme.TextPrimary
import com.akhil.dekhobox.ui.theme.TextTertiary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Browse screen behind the Anime tab: every anime rail, all anime titles in one place.
 */
class AnimeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProviderRepository.Default

    private val _rows = MutableStateFlow<List<CatalogRow>>(emptyList())
    val rows: StateFlow<List<CatalogRow>> = _rows.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _rows.value = repository.getAnimeCatalog()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                android.util.Log.w("AnimeViewModel", "Failed to load anime catalog: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}

@Composable
fun AnimeScreen(
    onMediaClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnimeViewModel = viewModel()
) {
    val rows by viewModel.rows.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val navLayout = LocalNavigationLayout.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = statusBarTop + Dimens.spacing56 + Dimens.spacing16,
            bottom = navLayout.recommendedBottomContentPadding
        )
    ) {
        item(key = "anime_header", contentType = "header") {
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Anime",
                    color = TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AppFontFamily
                )
                Text(
                    text = "All anime in one place",
                    color = TextTertiary,
                    fontSize = 13.sp,
                    fontFamily = AppFontFamily
                )
            }
        }

        if (isLoading && rows.isEmpty()) {
            item(key = "anime_loading", contentType = "loader") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        if (!isLoading && rows.isEmpty()) {
            item(key = "anime_empty", contentType = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No anime found",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = AppFontFamily
                    )
                    Text(
                        text = "Check your connection or plugins, then open this tab again.",
                        color = TextTertiary,
                        fontSize = 13.sp,
                        fontFamily = AppFontFamily
                    )
                }
            }
        }

        itemsIndexed(
            items = rows,
            key = { _, row -> "anime_${row.title}_${row.subtitle.orEmpty()}" },
            contentType = { _, _ -> "anime_row" }
        ) { _, row ->
            ContentRow(
                row = row,
                onItemClick = onMediaClick
            )
        }

        item(key = "anime_bottom_spacer", contentType = "spacer") {
            Spacer(modifier = Modifier.height(Dimens.spacing16))
        }
    }
}
