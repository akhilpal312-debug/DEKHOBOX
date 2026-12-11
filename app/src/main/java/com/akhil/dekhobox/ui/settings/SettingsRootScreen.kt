package com.akhil.dekhobox.ui.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhil.dekhobox.data.profile.ProfileManager
import com.akhil.dekhobox.ui.components.tvFocusable
import com.akhil.dekhobox.ui.profile.AvatarWithThinRing
import com.akhil.dekhobox.ui.profile.ProfileGlassChip
import com.akhil.dekhobox.ui.profile.ProfileGlassPill
import com.akhil.dekhobox.ui.profile.ProfileManagementSheet
import com.akhil.dekhobox.ui.profile.SettingsHairlineRow
import com.akhil.dekhobox.ui.settings.components.settingsPressable
import com.akhil.dekhobox.ui.settings.models.SettingsCategory
import com.akhil.dekhobox.ui.settings.models.SettingsPage
import com.akhil.dekhobox.ui.settings.models.isVisibleFor
import com.akhil.dekhobox.ui.settings.search.SettingsSearchBar
import com.akhil.dekhobox.ui.settings.search.getAllSettingsSearchEntries
import com.akhil.dekhobox.ui.theme.AppFontFamily
import com.akhil.dekhobox.ui.theme.AppGlassTypography
import com.akhil.dekhobox.ui.theme.AppTypography
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.DekhoBoxColors
import com.akhil.dekhobox.ui.theme.DekhoBoxGlassTokens
import com.akhil.dekhobox.ui.theme.DekhoBoxMotionTokens
import com.akhil.dekhobox.ui.theme.GoldAccent
import com.akhil.dekhobox.ui.theme.LocalAmoledMode
import com.akhil.dekhobox.ui.theme.LocalNavigationLayout
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import com.akhil.dekhobox.ui.theme.Motion
import com.akhil.dekhobox.ui.theme.ShapeCard
import com.akhil.dekhobox.ui.theme.ShapeM
import com.akhil.dekhobox.ui.theme.gpuStaggeredEntrance
import com.akhil.dekhobox.ui.theme.rememberCenteredContentPadding
import com.akhil.dekhobox.ui.theme.tabularNumbers

@Composable
fun SettingsRootScreen(
    onNavigateToPage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profileManager = remember { ProfileManager.getInstance(context) }
    val activeProfile by profileManager.activeProfile.collectAsState()
    val tvManager = remember { com.akhil.dekhobox.data.tv.TvCompanionManager.getInstance(context) }
    val tvConnectionState by tvManager.connectionState.collectAsState()
    val tvConnectedDevice by tvManager.connectedTv.collectAsState()
    val tvSavedDevice by tvManager.savedTv.collectAsState()
    val giftManager = remember(context) { com.akhil.dekhobox.data.gifts.GiftManager.getInstance(context) }
    val unopenedGiftsCount by giftManager.unopenedGiftsCount.collectAsState()

    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current

    var showProfileSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val allSearchEntries = remember { getAllSettingsSearchEntries() }
    val filteredSearchEntries = remember(searchQuery, activeProfile) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            val q = searchQuery.trim().lowercase()
            allSearchEntries.filter { entry ->
                entry.page.isVisibleFor(activeProfile) && entry.searchableText.contains(q)
            }
        }
    }

    // One-shot GPU entrance tracking across scroll/subpage returns
    val revealedKeys = remember { mutableSetOf<Any>() }
    var hasAnimatedHeader by rememberSaveable { mutableStateOf(false) }
    var headerTriggered by remember { mutableStateOf(hasAnimatedHeader || reduceMotion) }

    LaunchedEffect(Unit) {
        if (!hasAnimatedHeader && !reduceMotion) {
            headerTriggered = true
            hasAnimatedHeader = true
        }
    }

    val headerAlpha by animateFloatAsState(
        targetValue = if (headerTriggered || hasAnimatedHeader || reduceMotion) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = Motion.DurationEnter, easing = Motion.EaseOutQuint),
        label = "headerAlpha"
    )
    val headerTranslationY by animateFloatAsState(
        targetValue = if (headerTriggered || hasAnimatedHeader || reduceMotion) 0f else 10f,
        animationSpec = if (reduceMotion) snap() else DekhoBoxMotionTokens.SpringSnappy,
        label = "headerTranslationY"
    )

    val backgroundColor = if (isAmoled) DekhoBoxColors.AmoledBackground else DekhoBoxColors.Background

    val navLayout = LocalNavigationLayout.current
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = if (navLayout.hasBottomNav) {
        Dimens.bottomClearanceFloating + Dimens.spacing24 + navBarBottomInset
    } else {
        Dimens.spacing24 + navBarBottomInset
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .then(
                if (!isAmoled) {
                    Modifier.drawBehind {
                        val maxDim = maxOf(size.width, size.height)
                        drawRect(
                            brush = Brush.radialGradient(
                                0.00f to DekhoBoxColors.AmbientIndigo.copy(alpha = 0.14f),
                                0.45f to DekhoBoxColors.AmbientIndigo.copy(alpha = 0.06f),
                                0.80f to Color.Transparent,
                                center = Offset(size.width * 0.90f, size.height * 0.15f),
                                radius = maxDim * 0.90f
                            )
                        )
                    }
                } else Modifier
            )
    ) {
        val centeredPadding = rememberCenteredContentPadding(
            maxContentWidth = Dimens.maxContentWidth,
            bottom = listBottomPadding
        )
        val settingsListState = rememberLazyListState()
        val walkthroughStep by com.akhil.dekhobox.ui.walkthrough.WalkthroughCoordinator.instance
            .currentStep.collectAsState()

        // The Plugins row sits below the fold. When the setup tour reaches its step, scroll the
        // row into view so its spotlight target exists and the guide never stalls on a blank step.
        LaunchedEffect(walkthroughStep) {
            if (walkthroughStep != com.akhil.dekhobox.ui.walkthrough.WalkthroughStep.STEP_2_PLUGINS_TILE) {
                return@LaunchedEffect
            }
            repeat(12) {
                val info = settingsListState.layoutInfo
                val row = info.visibleItemsInfo.firstOrNull { it.key == "row_plugins" }
                if (row != null) {
                    val target = row.offset - (info.viewportSize.height - row.size) / 2
                    settingsListState.animateScrollBy(target.toFloat())
                    return@LaunchedEffect
                }
                if (info.visibleItemsInfo.isEmpty()) return@LaunchedEffect
                settingsListState.animateScrollBy(info.viewportSize.height * 0.7f)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = settingsListState,
            contentPadding = centeredPadding
        ) {
            // 1. Headline "Settings"
            item(key = "header_title") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = Dimens.spacing20)
                        .padding(top = Dimens.spacing24, bottom = Dimens.spacing16)
                        .graphicsLayer {
                            alpha = headerAlpha
                            translationY = headerTranslationY * density
                        }
                ) {
                    Text(
                        text = "Settings",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 38.sp,
                            lineHeight = 40.sp,
                            letterSpacing = (-0.8).sp,
                            color = DekhoBoxColors.TextWhite96
                        ),
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }

            // 2. Search Field
            item(key = "header_search") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.spacing20)
                        .padding(bottom = Dimens.spacing20)
                        .graphicsLayer {
                            alpha = headerAlpha
                            translationY = headerTranslationY * density
                        }
                ) {
                    SettingsSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it }
                    )
                }
            }

            // Search Results Mode
            if (searchQuery.isNotBlank()) {
                if (filteredSearchEntries.isEmpty()) {
                    item(key = "search_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing48),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No matching settings",
                                style = AppTypography.titleSmall.copy(color = DekhoBoxColors.TextWhite96),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(Dimens.spacing8))

                            Text(
                                text = "Try searching for playback, card scale, or plugins",
                                style = AppGlassTypography.caption,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredSearchEntries, key = { "search_${it.id}" }) { entry ->
                        Box(modifier = Modifier.animateItem()) {
                            Column {
                                SettingsHairlineRow(
                                    title = entry.title,
                                    subtitle = "${entry.page.title}: ${entry.description}",
                                    icon = entry.icon,
                                    onClick = {
                                        searchQuery = ""
                                        onNavigateToPage(entry.page.route)
                                    }
                                )
                                SettingsRowHairline()
                            }
                        }
                    }
                }
            } else {
                // Normal Hub Categories Mode

                // 3. Account Row
                item(key = "account_row") {
                    val entitlements = com.akhil.dekhobox.data.gifts.LocalEntitlements.current
                    val rawBannerKey = activeProfile.equippedPixelBannerKey()
                    val hasUnlockedBanner = !rawBannerKey.isNullOrBlank() &&
                        entitlements.hasCosmetic(com.akhil.dekhobox.core.gifts.CosmeticSlot.PIXEL_BANNER, rawBannerKey)
                    val activeBannerTitle = remember(rawBannerKey, hasUnlockedBanner) {
                        if (hasUnlockedBanner) {
                            com.akhil.dekhobox.data.gifts.PixelArtCatalog.resolveBanner(rawBannerKey!!).title
                        } else {
                            null
                        }
                    }
                    val hasCollectorAvatar = activeProfile.avatarId.startsWith("gift:") &&
                        entitlements.hasCosmetic(com.akhil.dekhobox.core.gifts.CosmeticSlot.AVATAR_PRESET, activeProfile.avatarId)
                    val profileCardBg = if (isAmoled) {
                        DekhoBoxColors.GlassAmoledBase.copy(alpha = 0.92f)
                    } else {
                        DekhoBoxColors.SurfaceLow.copy(alpha = 0.86f)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.spacing20)
                            .gpuStaggeredEntrance(
                                key = "account_row",
                                index = 0,
                                revealedKeys = revealedKeys
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ShapeCard)
                                .background(profileCardBg)
                                .border(
                                    width = DekhoBoxGlassTokens.HairlineWidth,
                                    color = if (hasUnlockedBanner) {
                                        GoldAccent.copy(alpha = 0.34f)
                                    } else {
                                        DekhoBoxGlassTokens.HairlineBorder
                                    },
                                    shape = ShapeCard
                                )
                        ) {
                            if (hasUnlockedBanner) {
                                com.akhil.dekhobox.ui.gifts.PixelArtBannerBackdrop(
                                    bannerKey = rawBannerKey,
                                    animate = true,
                                    topScrimAlpha = 0.18f,
                                    bottomScrimAlpha = 0.62f,
                                    horizontalLeftScrimAlpha = 0.68f,
                                    showBottomAccentHairline = true,
                                    modifier = Modifier.matchParentSize()
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .settingsPressable(
                                        scaleDown = DekhoBoxMotionTokens.PressScaleCard,
                                        role = Role.Button,
                                        onClickLabel = "Switch or manage accounts",
                                        onClick = { showProfileSheet = true }
                                    )
                                    .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing16)
                                    .tvFocusable(shape = ShapeCard),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarWithThinRing(
                                    avatarId = activeProfile.avatarId,
                                    avatarSize = 50.dp,
                                    ringGap = Dimens.spacing4,
                                    ringBorderWidth = if (hasCollectorAvatar || hasUnlockedBanner) 1.dp else Dimens.HairlineWidth,
                                    ringColor = if (hasCollectorAvatar || hasUnlockedBanner) {
                                        GoldAccent.copy(alpha = 0.65f)
                                    } else {
                                        Color.White.copy(alpha = 0.30f)
                                    }
                                )

                                Spacer(modifier = Modifier.width(Dimens.spacing16))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                    ) {
                                        Text(
                                            text = activeProfile.name,
                                            style = AppTypography.titleMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                color = DekhoBoxColors.TextWhite96
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )

                                        ProfileGlassChip(
                                            text = if (activeProfile.isKids) "Kids" else activeProfile.type.displayName,
                                            showLockIcon = activeProfile.isPinLocked
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(Dimens.spacing4))

                                    if (activeBannerTitle != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldAccent)
                                            )
                                            Text(
                                                text = activeBannerTitle,
                                                style = AppGlassTypography.caption.copy(
                                                    color = DekhoBoxColors.TextWhite82,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Switch or manage accounts",
                                            style = AppGlassTypography.caption,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(Dimens.spacing12))

                                ProfileGlassPill(
                                    text = "Switch",
                                    onClick = { showProfileSheet = true },
                                    visualHeight = 32.dp,
                                    horizontalPadding = Dimens.spacing16,
                                    fontSize = 13
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacing12))
                    }
                }

                // 4. Settings Groups

                // Group 1: General
                item(key = "group_general_header") {
                    SettingsSectionHeader(title = SettingsCategory.General.title)
                }

                item(key = "row_playback") {
                    Box(
                        modifier = Modifier.gpuStaggeredEntrance(
                            key = "row_playback",
                            index = 2,
                            revealedKeys = revealedKeys
                        )
                    ) {
                        SettingsHairlineRow(
                            title = SettingsPage.Playback.title,
                            subtitle = SettingsPage.Playback.subtitle,
                            icon = SettingsPage.Playback.icon,
                            onClick = { onNavigateToPage(SettingsPage.Playback.route) }
                        )
                    }
                    SettingsRowHairline()
                }

                item(key = "row_appearance") {
                    Box(
                        modifier = Modifier.gpuStaggeredEntrance(
                            key = "row_appearance",
                            index = 3,
                            revealedKeys = revealedKeys
                        )
                    ) {
                        SettingsHairlineRow(
                            title = SettingsPage.Appearance.title,
                            subtitle = SettingsPage.Appearance.subtitle,
                            icon = SettingsPage.Appearance.icon,
                            onClick = { onNavigateToPage(SettingsPage.Appearance.route) }
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimens.spacing24))
                }

                // Group 2: Ecosystem & Plugins (Hidden for Kids)
                if (SettingsPage.Plugins.isVisibleFor(activeProfile)) {
                    item(key = "group_ecosystem_header") {
                        SettingsSectionHeader(title = SettingsCategory.Ecosystem.title)
                    }

                    item(key = "row_integrations") {
                        Box(
                            modifier = Modifier.gpuStaggeredEntrance(
                                key = "row_integrations",
                                index = 4,
                                revealedKeys = revealedKeys
                            )
                        ) {
                            SettingsHairlineRow(
                                title = SettingsPage.Integrations.title,
                                subtitle = SettingsPage.Integrations.subtitle,
                                icon = SettingsPage.Integrations.icon,
                                onClick = { onNavigateToPage(SettingsPage.Integrations.route) }
                            )
                        }
                        SettingsRowHairline()
                    }

                    item(key = "row_plugins") {
                        val rowDensity = LocalDensity.current
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .gpuStaggeredEntrance(
                                    key = "row_plugins",
                                    index = 5,
                                    revealedKeys = revealedKeys
                                )
                                .clip(ShapeCard)
                                .onGloballyPositioned { coordinates ->
                                    val bounds = coordinates.boundsInRoot()
                                    val radiusPx = with(rowDensity) { 16.dp.toPx() }
                                    com.akhil.dekhobox.ui.walkthrough.WalkthroughCoordinator.instance.reportTarget(
                                        step = com.akhil.dekhobox.ui.walkthrough.WalkthroughStep.STEP_2_PLUGINS_TILE,
                                        bounds = bounds,
                                        cornerRadiusPx = radiusPx,
                                        isInteractive = false
                                    )
                                }
                        ) {
                            SettingsHairlineRow(
                                title = SettingsPage.Plugins.title,
                                subtitle = SettingsPage.Plugins.subtitle,
                                icon = SettingsPage.Plugins.icon,
                                contentPadding = PaddingValues(horizontal = Dimens.spacing20, vertical = Dimens.spacing16),
                                onClick = {
                                    com.akhil.dekhobox.ui.walkthrough.WalkthroughCoordinator.instance.onTargetTapped(
                                        com.akhil.dekhobox.ui.walkthrough.WalkthroughStep.STEP_2_PLUGINS_TILE
                                    )
                                    onNavigateToPage(SettingsPage.Plugins.route)
                                }
                            )
                        }
                        SettingsRowHairline()
                    }

                    item(key = "row_gifts") {
                        Box(
                            modifier = Modifier.gpuStaggeredEntrance(
                                key = "row_gifts",
                                index = 6,
                                revealedKeys = revealedKeys
                            )
                        ) {
                            SettingsHairlineRow(
                                title = SettingsPage.Gifts.title,
                                subtitle = if (unopenedGiftsCount == 1) {
                                    "1 gift waiting to unwrap"
                                } else if (unopenedGiftsCount > 1) {
                                    "$unopenedGiftsCount gifts waiting to unwrap"
                                } else {
                                    SettingsPage.Gifts.subtitle
                                },
                                icon = SettingsPage.Gifts.icon,
                                onClick = { onNavigateToPage(SettingsPage.Gifts.route) }
                            )
                        }
                        SettingsRowHairline()
                    }

                    item(key = "row_supporters") {
                        Box(
                            modifier = Modifier.gpuStaggeredEntrance(
                                key = "row_supporters",
                                index = 6,
                                revealedKeys = revealedKeys
                            )
                        ) {
                            SettingsHairlineRow(
                                title = SettingsPage.Supporters.title,
                                subtitle = SettingsPage.Supporters.subtitle,
                                icon = SettingsPage.Supporters.icon,
                                onClick = { onNavigateToPage(SettingsPage.Supporters.route) }
                            )
                        }
                        SettingsRowHairline()
                    }

                    item(key = "row_tv_companion") {
                        Box(
                            modifier = Modifier.gpuStaggeredEntrance(
                                key = "row_tv_companion",
                                index = 6,
                                revealedKeys = revealedKeys
                            )
                        ) {
                            val tvSubtitle = when {
                                tvConnectionState == com.akhil.dekhobox.data.tv.TvConnectionState.CONNECTED && tvConnectedDevice != null ->
                                    "Connected · ${tvConnectedDevice?.name}"
                                tvConnectionState == com.akhil.dekhobox.data.tv.TvConnectionState.RECONNECTING && tvSavedDevice != null ->
                                    "Reconnecting to ${tvSavedDevice?.name}…"
                                tvSavedDevice != null ->
                                    "Paired · ${tvSavedDevice?.name}"
                                else -> SettingsPage.TvCompanion.subtitle
                            }
                            SettingsHairlineRow(
                                title = SettingsPage.TvCompanion.title,
                                subtitle = tvSubtitle,
                                icon = SettingsPage.TvCompanion.icon,
                                onClick = { onNavigateToPage(SettingsPage.TvCompanion.route) }
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.spacing24))
                    }
                }

                // Group 3: Advanced
                item(key = "group_advanced_header") {
                    SettingsSectionHeader(title = SettingsCategory.Advanced.title)
                }

                item(key = "row_storage") {
                    Box(
                        modifier = Modifier.gpuStaggeredEntrance(
                            key = "row_storage",
                            index = 6,
                            revealedKeys = revealedKeys
                        )
                    ) {
                        SettingsHairlineRow(
                            title = SettingsPage.Storage.title,
                            subtitle = SettingsPage.Storage.subtitle,
                            icon = SettingsPage.Storage.icon,
                            onClick = { onNavigateToPage(SettingsPage.Storage.route) }
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimens.spacing24))
                }

                // Group 4: About
                item(key = "group_about_header") {
                    SettingsSectionHeader(title = SettingsCategory.About.title)
                }

                item(key = "row_updates") {
                    Box(
                        modifier = Modifier.gpuStaggeredEntrance(
                            key = "row_updates",
                            index = 6,
                            revealedKeys = revealedKeys
                        )
                    ) {
                        SettingsHairlineRow(
                            title = SettingsPage.Updates.title,
                            subtitle = SettingsPage.Updates.subtitle,
                            icon = SettingsPage.Updates.icon,
                            onClick = { onNavigateToPage(SettingsPage.Updates.route) }
                        )
                    }
                    SettingsRowHairline()
                }

                item(key = "row_about") {
                    Box(
                        modifier = Modifier.gpuStaggeredEntrance(
                            key = "row_about",
                            index = 6,
                            revealedKeys = revealedKeys
                        )
                    ) {
                        SettingsHairlineRow(
                            title = SettingsPage.About.title,
                            subtitle = SettingsPage.About.subtitle,
                            icon = SettingsPage.About.icon,
                            onClick = { onNavigateToPage(SettingsPage.About.route) }
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimens.spacing24))
                }

                // App version caption
                item(key = "app_version_caption") {
                    val appVersionCaption = remember(context) {
                        try {
                            val ver = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                            "DEKHO BOX v$ver (Production)"
                        } catch (_: Exception) {
                            "DEKHO BOX (Production)"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Dimens.spacing12),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appVersionCaption,
                            style = AppTypography.labelSmall.tabularNumbers().copy(
                                color = DekhoBoxColors.TextWhite42
                            )
                        )
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        ProfileManagementSheet(
            onDismiss = { showProfileSheet = false }
        )
    }
}

/**
 * Clean sentence-case section label followed by a 0.5dp hairline divider.
 */
@Composable
private fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing20)
    ) {
        Text(
            text = title,
            style = AppGlassTypography.sectionLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )

        Spacer(modifier = Modifier.height(Dimens.spacing8))

        HorizontalDivider(
            thickness = Dimens.HairlineWidth,
            color = DekhoBoxColors.HairlineDivider
        )
    }
}

/**
 * Hairline separator between setting rows.
 */
@Composable
private fun SettingsRowHairline() {
    Box(modifier = Modifier.padding(horizontal = Dimens.spacing20)) {
        HorizontalDivider(
            thickness = Dimens.HairlineWidth,
            color = DekhoBoxColors.HairlineDivider
        )
    }
}

