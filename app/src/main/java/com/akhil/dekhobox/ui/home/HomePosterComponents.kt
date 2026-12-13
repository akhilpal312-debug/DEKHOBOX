package com.akhil.dekhobox.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.akhil.dekhobox.core.model.MediaItem
import com.akhil.dekhobox.core.model.MediaType
import com.akhil.dekhobox.ui.icons.LucideIcons
import com.akhil.dekhobox.ui.theme.AppFontFamily
import com.akhil.dekhobox.ui.theme.Accent
import com.akhil.dekhobox.ui.theme.DekhoBoxColors
import com.akhil.dekhobox.ui.theme.SurfaceLow
import com.akhil.dekhobox.ui.theme.SurfaceMid
import com.akhil.dekhobox.ui.theme.TextPrimary
import com.akhil.dekhobox.ui.theme.TextSecondary
import com.akhil.dekhobox.ui.theme.TextTertiary
import com.akhil.dekhobox.ui.theme.GoldAccent
import kotlin.math.absoluteValue

/**
 * Horizontal pill selector used at the top of the Home feed.
 * Selected pill uses the warm ember accent, unselected pills use a quiet glass tint.
 */
@Composable
fun HomeCategoryPills(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(items = options, key = { _, label -> label }) { index, label ->
            val selected = index == selectedIndex
            val background by animateColorAsState(
                targetValue = if (selected) Accent else Color.White.copy(alpha = 0.08f),
                animationSpec = tween(durationMillis = 180),
                label = "pillBackground"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) DekhoBoxColors.Background else TextSecondary,
                animationSpec = tween(durationMillis = 180),
                label = "pillContent"
            )
            Text(
                text = label,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = AppFontFamily,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(background)
                    .clickable(
                        role = Role.Tab,
                        onClickLabel = label,
                        onClick = { onSelected(index) }
                    )
                    .padding(horizontal = 15.dp, vertical = 8.dp)
            )
        }
    }
}

/**
 * Large centred poster hero, matching the reference Home layout:
 * a tall rounded poster card with dimmed peeking neighbours, then the title,
 * a short meta line and a rating capsule underneath.
 */
@Composable
fun PosterHeroPager(
    items: List<MediaItem>,
    pagerState: PagerState,
    onItemClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val item = items[page % items.size]
            val distance = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                .absoluteValue
                .coerceIn(0f, 1f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val scale = 1f - 0.08f * distance
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - 0.5f * distance
                }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceLow)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Open ${item.title}",
                            onClick = { onItemClick(item) }
                        )
                ) {
                    AsyncImage(
                        model = item.backdropUrl ?: item.posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.55f)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = item.title,
                    color = TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AppFontFamily,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val meta = buildMetaLine(item)
                if (meta.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = meta,
                        color = TextTertiary,
                        fontSize = 13.sp,
                        fontFamily = AppFontFamily,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val rating = item.rating?.trim().orEmpty()
                if (rating.isNotBlank() || item.year != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(13.dp))
                            .background( SurfaceMid.copy(alpha = 0.92f))
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Rating",
                                color = TextTertiary,
                                fontSize = 10.sp,
                                fontFamily = AppFontFamily
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = LucideIcons.StarFilled,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = rating.ifBlank { "N/A" },
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = AppFontFamily
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color.White.copy(alpha = 0.16f))
                        )
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Year",
                                color = TextTertiary,
                                fontSize = 10.sp,
                                fontFamily = AppFontFamily
                            )
                            Text(
                                text = item.year?.toString() ?: "—",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = AppFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * "May you like" rail: normal streaming-app poster cards (2:3), several on screen at once.
 */
@Composable
fun PosterGridSection(
    title: String,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFontFamily,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(items = items, key = { _, item -> "grid_${item.id}_${item.provider ?: ""}" }) { _, item ->
                Column(
                    modifier = Modifier
                        .width(132.dp)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Open ${item.title}",
                            onClick = { onItemClick(item) }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceLow)
                    ) {
                        AsyncImage(
                            model = item.posterUrl ?: item.backdropUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = AppFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = listOfNotNull(
                        item.year?.toString(),
                        item.type.takeIf { it == MediaType.MOVIE }?.let { "Movie" }
                            ?: item.type.takeIf { it == MediaType.TV_SERIES }?.let { "Series" }
                            ?: item.type.takeIf { it == MediaType.ANIME }?.let { "Anime" }
                    ).joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = meta,
                            color = TextTertiary,
                            fontSize = 11.sp,
                            fontFamily = AppFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cinematic hero backdrop: the artwork of the poster page that is active right now.
 * Strong blur plus a dark gradient keeps the foreground text readable,
 * and a crossfade avoids black frames while the next image decodes.
 */
@Composable
fun HeroBackdrop(
    items: List<MediaItem>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val activeItem = items[pagerState.currentPage % items.size]
    val activeArt = activeItem.backdropUrl ?: activeItem.posterUrl

    Box(modifier = modifier) {
        Crossfade(
            targetState = activeArt,
            animationSpec = tween(durationMillis = 450),
            label = "heroBackdropCrossfade"
        ) { art ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (!art.isNullOrBlank()) {
                    AsyncImage(
                        model = art,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(36.dp)
                            .graphicsLayer { alpha = 0.55f }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to DekhoBoxColors.Background.copy(alpha = 0.35f),
                                0.55f to DekhoBoxColors.Background.copy(alpha = 0.85f),
                                1f to DekhoBoxColors.Background
                            )
                        )
                )
            }
        }
    }
}

private fun buildMetaLine(item: MediaItem): String {
    val typeLabel = when (item.type) {
        MediaType.MOVIE -> "Movie"
        MediaType.TV_SERIES -> "Series"
        MediaType.ANIME -> "Anime"
        MediaType.LIVE_TV -> "Live TV"
    }
    return listOfNotNull(
        item.year?.toString(),
        typeLabel,
        item.genres.firstOrNull()
    ).joinToString("  •  ")
}

/** Small centred page indicator for the hero pager. */
@Composable
fun PosterHeroDots(count: Int, selectedIndex: Int, modifier: Modifier = Modifier) {
    if (count <= 1) return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count.coerceAtMost(6)) { index ->
            val active = index == selectedIndex % count
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (active) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(if (active) Accent else Color.White.copy(alpha = 0.28f))
            )
        }
    }
}
