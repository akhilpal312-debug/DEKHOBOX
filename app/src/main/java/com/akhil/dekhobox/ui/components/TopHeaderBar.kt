package com.akhil.dekhobox.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.akhil.dekhobox.core.registry.PluginRegistry
import com.akhil.dekhobox.data.preferences.GlassStyle
import com.akhil.dekhobox.ui.icons.LucideIcons
import com.akhil.dekhobox.ui.splash.AppLaunchCoordinator
import com.akhil.dekhobox.ui.theme.AppFontFamily
import com.akhil.dekhobox.ui.theme.AppTypography
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.DekhoBoxColors
import com.akhil.dekhobox.ui.theme.DekhoBoxGlassTokens
import com.akhil.dekhobox.ui.theme.DekhoBoxHeaderHazeTokens
import com.akhil.dekhobox.ui.theme.DekhoBoxHeaderTokens
import com.akhil.dekhobox.ui.theme.DekhoBoxWordmarkFontFamily
import com.akhil.dekhobox.ui.theme.DekhoBoxMotionTokens
import com.akhil.dekhobox.ui.theme.GoldAccent
import com.akhil.dekhobox.ui.theme.LiquidBackdropController
import com.akhil.dekhobox.ui.theme.LiquidGlassBackdropLayer
import com.akhil.dekhobox.ui.theme.LiquidGlassPreset
import com.akhil.dekhobox.ui.theme.LocalAmoledMode
import com.akhil.dekhobox.ui.theme.LocalGlassStyle
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import com.akhil.dekhobox.ui.theme.LocalUiBlurEnabled
import com.akhil.dekhobox.ui.theme.ShapeFull
import com.akhil.dekhobox.ui.theme.adaptiveGlassPressable
import com.akhil.dekhobox.ui.theme.adaptiveGlassSurface
import com.akhil.dekhobox.ui.theme.adaptiveHorizontalSafePadding
import com.akhil.dekhobox.ui.theme.animateHeaderVisibilityProgress
import com.akhil.dekhobox.ui.theme.animateLiquidPressProgress
import com.akhil.dekhobox.ui.theme.appleFrostedEdgeIllumination
import com.akhil.dekhobox.ui.theme.glassElevationShadow
import com.akhil.dekhobox.ui.theme.headerBottomEdgeIllumination
import com.akhil.dekhobox.ui.theme.headerMotionGraphics
import com.akhil.dekhobox.ui.theme.headerScrollRevealTransform
import com.akhil.dekhobox.ui.theme.isLowEndHardware
import com.akhil.dekhobox.ui.theme.liquidButtonIconMotion
import com.akhil.dekhobox.ui.theme.liquidGlassPressable
import com.akhil.dekhobox.ui.theme.rememberLiquidPressState
import com.akhil.dekhobox.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

private val NotificationsIcon = Icons.Outlined.Notifications
private val SupportHeartIcon = Icons.Outlined.Favorite

/**
 * Shared Top Header Bar surface implementing DekhoBox's canonical Home Header design tokens:
 * - Supports both **Frosted Glass** ([DekhoBoxHeaderHazeTokens]: 36dp diffusion blur, smoked cool-grey tint, bottom-only edge glow & hairline)
 *   and **Liquid Glass** ([LiquidGlassPreset.HEADER_BAR]: optical AGSL backdrop bending along the bottom meniscus, smoked cool-grey rim).
 * - Drives continuous scroll activation & distinct Frosted vs Liquid appear/disappear transforms.
 */
@Composable
fun BoxScope.DekhoBoxHeaderBackdrop(
    glassFraction: () -> Float,
    hazeState: HazeState?,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAmoled = LocalAmoledMode.current
    val uiBlurEnabled = LocalUiBlurEnabled.current
    val reduceMotion = LocalReduceMotion.current
    val glassStyle = LocalGlassStyle.current
    val isLiquidGlass = glassStyle == GlassStyle.LIQUID
    val isLowEnd = remember(context) { context.isLowEndHardware() }
    val fallbackColor = DekhoBoxHeaderHazeTokens.fallbackColor(isAmoled)

    val canUseHeaderLiquidGpu = isLiquidGlass &&
        uiBlurEnabled &&
        !isLowEnd &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        liquidBackdropController != null
    val isUsingHaze = uiBlurEnabled && !isLowEnd && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val isBarGlassActive by remember(glassFraction) {
        derivedStateOf { glassFraction().coerceIn(0f, 1f) > DekhoBoxHeaderTokens.GlassActivationThreshold }
    }

    if (showArtworkScrim) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val currentFraction = glassFraction().coerceIn(0f, 1f)
                    val topScrimAlpha = (1f - currentFraction).coerceIn(0f, 1f) * DekhoBoxHeaderTokens.ArtworkScrimMaxAlpha
                    if (topScrimAlpha > 0.002f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = topScrimAlpha),
                                DekhoBoxHeaderTokens.ArtworkScrimMidStop to Color.Black.copy(
                                    alpha = topScrimAlpha * DekhoBoxHeaderTokens.ArtworkScrimMidAlphaFactor
                                ),
                                1.0f to Color.Transparent
                            )
                        )
                    }
                }
        )
    }

    if (isBarGlassActive) {
        Box(
            modifier = modifier
                .matchParentSize()
                .clipToBounds()
                .headerScrollRevealTransform(
                    fractionProvider = glassFraction,
                    glassStyle = glassStyle,
                    reduceMotion = reduceMotion
                )
        ) {
            if (canUseHeaderLiquidGpu) {
                LiquidGlassBackdropLayer(
                    shape = RectangleShape,
                    cornerRadius = 1.dp,
                    hazeState = hazeState,
                    preset = LiquidGlassPreset.HEADER_BAR,
                    backdropControllerOverride = liquidBackdropController,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                // Extend 1px past top/left (clipped cleanly by outer clipToBounds) so Haze 1.7.2 never sees
                // effect.positionOnScreen == Offset.Zero and skips the area draw loop.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .layout { measurable, constraints ->
                            val w = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 else constraints.minWidth + 2
                            val h = if (constraints.hasBoundedHeight) constraints.maxHeight + 2 else constraints.minHeight + 2
                            val placeable = measurable.measure(
                                androidx.compose.ui.unit.Constraints.fixed(w.coerceAtLeast(2), h.coerceAtLeast(2))
                            )
                            layout(constraints.maxWidth, constraints.maxHeight) {
                                placeable.place(-1, -1)
                            }
                        }
                        .clip(RectangleShape)
                        .then(
                            if (isUsingHaze) {
                                Modifier.hazeEffect(state = hazeState!!) {
                                    backgroundColor = DekhoBoxGlassTokens.backdropBaseColor(isAmoled)
                                    blurRadius = DekhoBoxHeaderHazeTokens.BlurRadius
                                    tints = DekhoBoxHeaderHazeTokens.tints(isAmoled)
                                    noiseFactor = DekhoBoxHeaderHazeTokens.NoiseFactor
                                    fallbackTint = HazeTint(fallbackColor)
                                }
                            } else {
                                Modifier.background(fallbackColor)
                            }
                        )
                )
            }
            if (!pixelBannerKey.isNullOrBlank()) {
                com.akhil.dekhobox.ui.gifts.PixelArtBannerBackdrop(
                    bannerKey = pixelBannerKey,
                    topScrimAlpha = 0.56f,
                    bottomScrimAlpha = 0.36f,
                    horizontalLeftScrimAlpha = 0.78f,
                    showBottomAccentHairline = true,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = 0.46f }
                )
            }
            if (!canUseHeaderLiquidGpu) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .headerBottomEdgeIllumination(
                            glowColor = DekhoBoxHeaderHazeTokens.BottomGlowColor,
                            glowAlpha = DekhoBoxHeaderHazeTokens.BottomGlowAlpha,
                            glowHeight = DekhoBoxHeaderHazeTokens.BottomGlowHeight,
                            rimBrush = DekhoBoxHeaderHazeTokens.bottomRimBrush(isAmoled),
                            rimWidth = DekhoBoxHeaderHazeTokens.BottomRimWidth
                        )
                )
            }
        }
    }
}

/**
 * Canonical Sticky Screen Header Container matching Home Header geometry, status bar inset,
 * optional toggle appear/disappear physics (Frosted matte vs Liquid meniscus), and adaptive bottom-edge lighting.
 */
@Composable
fun DekhoBoxStickyHeaderBar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    glassFraction: () -> Float = { 1f },
    hazeState: HazeState? = null,
    liquidBackdropController: LiquidBackdropController? = null,
    showArtworkScrim: Boolean = false,
    pixelBannerKey: String? = null,
    horizontalBasePadding: Dp? = null,
    includeRailClearance: Boolean = true,
    maxContentWidth: Dp = Dp.Unspecified,
    extraBottomContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.(isFloatingOverArtwork: Boolean) -> Unit
) {
    val windowDimensions = rememberWindowDimensions()
    val reduceMotion = LocalReduceMotion.current
    val glassStyle = LocalGlassStyle.current

    val visibilityProgress = animateHeaderVisibilityProgress(
        visible = visible,
        glassStyle = glassStyle,
        reduceMotion = reduceMotion
    )

    if (!visible && visibilityProgress <= DekhoBoxHeaderTokens.GlassActivationThreshold) return

    val resolvedHorizontalMargin = horizontalBasePadding ?: windowDimensions.horizontalMargin
    val isFloatingOverArtwork by remember(glassFraction) {
        derivedStateOf { glassFraction().coerceIn(0f, 1f) < DekhoBoxHeaderTokens.FloatingButtonsThreshold }
    }
    val resolvedBarHeight = DekhoBoxHeaderTokens.barHeight(windowDimensions.isCompactHeight)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .headerMotionGraphics(
                progress = visibilityProgress,
                isAppearing = visible,
                glassStyle = glassStyle,
                reduceMotion = reduceMotion
            )
    ) {
        DekhoBoxHeaderBackdrop(
            glassFraction = glassFraction,
            hazeState = hazeState,
            liquidBackdropController = liquidBackdropController,
            showArtworkScrim = showArtworkScrim,
            pixelBannerKey = pixelBannerKey
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(resolvedBarHeight)
                    .adaptiveHorizontalSafePadding(
                        baseStart = resolvedHorizontalMargin,
                        baseEnd = resolvedHorizontalMargin,
                        includeRailClearance = includeRailClearance
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = if (maxContentWidth != Dp.Unspecified) {
                        Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    content(isFloatingOverArtwork)
                }
            }

            if (extraBottomContent != null) {
                extraBottomContent()
            }
        }
    }
}

/**
 * Top Header Bar over the Home feed.
 */
@Composable
fun TopHeaderBar(
    registry: PluginRegistry = PluginRegistry.Default,
    modifier: Modifier = Modifier,
    isScrolled: Boolean = false,
    scrollFraction: () -> Float = { if (isScrolled) 1f else 0f },
    hazeState: HazeState? = null,
    hasUpdateAvailable: Boolean = false,
    onUpdateBadgeClick: (() -> Unit)? = null,
    liquidBackdropController: LiquidBackdropController? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val snackbarController = LocalSnackbarController.current
    val profileManager = remember { com.akhil.dekhobox.data.profile.ProfileManager.getInstance(context) }
    val activeProfile by profileManager.activeProfile.collectAsState()
    var showDonateSheet by remember { mutableStateOf(false) }
    val isIgnitionActive by AppLaunchCoordinator.isIgnitionActive.collectAsState()
    val isHeaderRevealReady by AppLaunchCoordinator.isHeaderRevealReady.collectAsState()

    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current
    val headerRevealTarget = !isIgnitionActive || isHeaderRevealReady || reduceMotion
    val headerRevealAnim = remember { Animatable(if (headerRevealTarget) 1f else 0f) }

    LaunchedEffect(headerRevealTarget, reduceMotion) {
        if (!headerRevealTarget) {
            headerRevealAnim.snapTo(0f)
        } else if (reduceMotion || !isIgnitionActive) {
            headerRevealAnim.snapTo(1f)
        } else {
            headerRevealAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            )
        }
    }

    DekhoBoxStickyHeaderBar(
        modifier = modifier,
        visible = true,
        glassFraction = scrollFraction,
        hazeState = hazeState,
        liquidBackdropController = liquidBackdropController,
        showArtworkScrim = true,
        pixelBannerKey = activeProfile.equippedPixelBannerKey()
    ) { isButtonsFloatingOverArtwork ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val headerEntitlements = com.akhil.dekhobox.data.gifts.LocalEntitlements.current
            val hasCollectorLook = (activeProfile.avatarId.startsWith("gift:") &&
                headerEntitlements.hasCosmetic(com.akhil.dekhobox.core.gifts.CosmeticSlot.AVATAR_PRESET, activeProfile.avatarId)) ||
                (activeProfile.equippedPixelBannerKey()?.let { key ->
                    headerEntitlements.hasCosmetic(com.akhil.dekhobox.core.gifts.CosmeticSlot.PIXEL_BANNER, key)
                } == true)
            val headerButtonsModifier = if (isIgnitionActive && !reduceMotion) {
                Modifier.graphicsLayer {
                    val hp = headerRevealAnim.value
                    alpha = hp
                    translationY = if (hp < 0.999f) {
                        (1f - hp) * with(density) { -3.dp.toPx() }
                    } else {
                        0f
                    }
                }
            } else {
                Modifier
            }

            // Left: balanced spacer so the wordmark stays optically centred
            // (the right cluster holds two 48dp action buttons).
            Spacer(
                modifier = Modifier
                    .width(Dimens.minTouchTarget * 2 + Dimens.spacing4)
                    .height(Dimens.minTouchTarget)
            )

            // Centre: brand wordmark. The right cluster takes two buttons now, so the wordmark
            // shrinks on narrow screens instead of getting cut off.
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val wordmarkFontSize = when {
                    maxWidth < 120.dp -> 18.sp
                    maxWidth < 150.dp -> 21.sp
                    maxWidth < 190.dp -> 24.sp
                    else -> 26.sp
                }
                Text(
                    text = "\uD835\uDD07\uD835\uDD22\uD835\uDD28\uD835\uDD2C\uD835\uDD1F\uD835\uDD2C\uD835\uDD35",
                    style = AppTypography.wordmark.copy(
                        fontFamily = DekhoBoxWordmarkFontFamily,
                        fontSize = wordmarkFontSize,
                        letterSpacing = 0.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            AppLaunchCoordinator.reportWordmarkTarget(pos)
                        }
                        .graphicsLayer {
                            val hp = headerRevealAnim.value
                            alpha = hp
                            translationY = if (!reduceMotion && hp < 0.999f) {
                                (1f - hp) * with(density) { -3.dp.toPx() }
                            } else {
                                0f
                            }
                        }
                )
            }

            // Right: support (heart) and notifications bell (dot = update available)
            Row(
                modifier = headerButtonsModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
            ) {
                HeaderGlassActionButton(
                    onClickLabel = "Support Dekho Box",
                    onClick = { showDonateSheet = true },
                    floatingOverArtwork = isButtonsFloatingOverArtwork,
                    hazeState = hazeState,
                    isAmoled = isAmoled,
                    reduceMotion = reduceMotion
                ) { pressProgress ->
                    Icon(
                        imageVector = SupportHeartIcon,
                        contentDescription = "Support Dekho Box",
                        tint = Color.White,
                        modifier = Modifier
                            .size(Dimens.iconS)
                            .liquidButtonIconMotion(
                                pressProgress = pressProgress,
                                scaleBoost = 0.22f,
                                reduceMotion = reduceMotion
                            )
                    )
                }

                HeaderGlassActionButton(
                    onClickLabel = "Notifications",
                    onClick = {
                        if (hasUpdateAvailable && onUpdateBadgeClick != null) {
                            onUpdateBadgeClick()
                        } else {
                            snackbarController.show("No new notifications")
                        }
                    },
                    floatingOverArtwork = isButtonsFloatingOverArtwork,
                    hazeState = hazeState,
                    isAmoled = isAmoled,
                    reduceMotion = reduceMotion
                ) { pressProgress ->
                    Icon(
                        imageVector = NotificationsIcon,
                        contentDescription = "Notifications",
                        tint = Color.White,
                        modifier = Modifier
                            .size(Dimens.iconS)
                            .liquidButtonIconMotion(
                                pressProgress = pressProgress,
                                nudgeY = 2.dp,
                                scaleBoost = 0.16f,
                                reduceMotion = reduceMotion
                            )
                    )
                    if (hasUpdateAvailable) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = Dimens.spacing8, end = Dimens.spacing8)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(com.akhil.dekhobox.ui.theme.Accent)
                        )
                    }
                }
            }
        }
    }

    if (showDonateSheet) {
        com.akhil.dekhobox.ui.donate.DonateSheet(
            onDismiss = { showDonateSheet = false }
        )
    }
}

/**
 * Canonical header action button extracted from the Home Header.
 * Renders a 48dp accessible hit target housing an adaptive 40dp glass circle (or custom shape)
 * with crisp hold-only pure-white fill and dark icon contrast inversion.
 */
@Composable
fun HeaderGlassActionButton(
    onClickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    floatingOverArtwork: Boolean = false,
    hazeState: HazeState? = null,
    isAmoled: Boolean = LocalAmoledMode.current,
    reduceMotion: Boolean = LocalReduceMotion.current,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    cornerRadius: Dp = DekhoBoxHeaderTokens.ActionButtonCornerRadius,
    size: Dp = DekhoBoxHeaderTokens.ActionButtonSize,
    innerPadding: Dp = 0.dp,
    content: @Composable BoxScope.(Float) -> Unit
) {
    val pressState = rememberLiquidPressState()
    val pressProgress = animateLiquidPressProgress(
        isPressed = pressState.isPressed,
        enabled = enabled
    )

    val buttonSurface = Modifier
        .glassElevationShadow(
            cornerRadius = cornerRadius,
            elevationAlpha = if (floatingOverArtwork) DekhoBoxHeaderTokens.ActionButtonElevationAlpha else 0.05f
        )
        .adaptiveGlassSurface(
            shape = shape,
            cornerRadius = cornerRadius,
            hazeState = hazeState,
            appleHazeMaterial = if (floatingOverArtwork) {
                DekhoBoxGlassTokens.AppleHazeMaterial.ULTRA_THIN
            } else {
                DekhoBoxGlassTokens.AppleHazeMaterial.THIN
            },
            pressProgress = pressProgress,
            isAmoled = isAmoled,
            touchPointNormalized = pressState.touchNormalized,
            pressState = pressState
        )

    Box(
        modifier = modifier
            .size(Dimens.minTouchTarget)
            .aspectRatio(1f)
            .adaptiveGlassPressable(
                pressState = pressState,
                enabled = enabled,
                liquidSwellScale = DekhoBoxMotionTokens.LiquidButtonSwellScaleCircle,
                frostedScaleDown = DekhoBoxMotionTokens.PressScaleCompact,
                onClickLabel = onClickLabel,
                onClick = onClick
            )
            .tvFocusable(shape = ShapeFull),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .aspectRatio(1f)
                .then(buttonSurface)
                .let { if (innerPadding > 0.dp) it.padding(innerPadding) else it },
            contentAlignment = Alignment.Center,
            content = { content(pressProgress) }
        )
    }
}
