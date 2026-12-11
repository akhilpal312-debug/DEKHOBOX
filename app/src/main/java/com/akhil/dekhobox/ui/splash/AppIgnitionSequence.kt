package com.akhil.dekhobox.ui.splash

import android.graphics.Matrix as AndroidMatrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.akhil.dekhobox.R
import com.akhil.dekhobox.ui.theme.DekhoBoxColors
import com.akhil.dekhobox.ui.theme.LocalAmoledMode
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import com.akhil.dekhobox.ui.theme.LocalUiBlurEnabled
import com.akhil.dekhobox.ui.theme.isLowEndHardware
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.intellij.lang.annotations.Language

enum class FluteTintKind {
    SILVER_PURE,
    SILVER_SAPPHIRE,
    SILVER_CRIMSON
}

@Immutable
data class FlutedGlassBarSpec(
    val centerFraction: Float,
    val widthDp: Float,
    val phaseOffset: Float,
    val baseWeight: Float,
    val tintKind: FluteTintKind
)

@Immutable
data class VolumetricRaySpec(
    val originOffsetFraction: Float,
    val angleDeg: Float,
    val halfSpreadDeg: Float,
    val freqMultiplier: Float,
    val phaseOffset: Float,
    val intensity: Float,
    val tintKind: FluteTintKind
)

/**
 * Calm timing, multi-plane depth, optical ray/flute specs, and portal curves
 * for the v2 Fluted Glass Aperture App Ignition (tuned for locked 120fps).
 */
object AppIgnitionTokens {
    const val AwakenFloorMs: Long = 570L
    const val PostReadySettleCushionMs: Long = 160L
    const val OpticalHoldSafetyCeilingMs: Long = 8000L
    const val SlowNetworkIndicatorDelayMs: Long = 2100L
    const val SlowNetworkIndicatorFadeMs: Int = 260
    const val PortalZoomDurationMs: Int = 460
    const val PortalTouchUnlockMs: Long = 350L
    const val PortalHeaderRevealMs: Long = 90L
    const val NonHomeHoldFloorMs: Long = 500L
    const val NonHomeExitDurationMs: Int = 260
    const val ReduceMotionHoldMs: Long = 360L
    const val ReduceMotionFadeMs: Int = 180

    const val WordmarkLetterSpacingEm: Float = 0.22f
    const val ObliqueCutDegrees: Float = -2.6f
    const val ObliqueCutThicknessDp: Float = 1.35f
    const val PrismGlassOffsetDp: Float = 0.50f
    const val ApertureNotchThicknessDp: Float = 1.90f
    const val MaxPortalZoomScale: Float = 28.0f
    const val HomeRevealInitialScale: Float = 0.962f
    const val HomeRevealMaxBlurDp: Float = 7f
    const val FlutePeakAlpha: Float = 0.22f
    const val FluteSettledAlpha: Float = 0.12f
    const val RayPeakAlpha: Float = 0.23f
    const val RaySettledAlpha: Float = 0.14f

    val AwakenEase = CubicBezierEasing(0.16f, 1f, 0.30f, 1f)
    val CurtainEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val PortalZoomEase = CubicBezierEasing(0.36f, 0.0f, 0.14f, 1f)
    val HomeRackEase = CubicBezierEasing(0.16f, 1f, 0.30f, 1f)

    // Diagonal overhead silver optical rays fanned cleanly across center DEKHO BOX
    val VolumetricRays: List<VolumetricRaySpec> = listOf(
        VolumetricRaySpec(-0.14f, -13.5f, 5.4f, 1.00f, 0.00f, 0.56f, FluteTintKind.SILVER_PURE),
        VolumetricRaySpec(-0.06f, -7.5f, 6.2f, 1.37f, 0.21f, 0.80f, FluteTintKind.SILVER_SAPPHIRE),
        VolumetricRaySpec(0.00f, 4.0f, 7.4f, 1.73f, 0.44f, 1.00f, FluteTintKind.SILVER_PURE),
        VolumetricRaySpec(0.06f, 9.5f, 5.0f, 1.19f, 0.63f, 0.74f, FluteTintKind.SILVER_CRIMSON),
        VolumetricRaySpec(0.13f, 14.0f, 5.8f, 1.51f, 0.81f, 0.60f, FluteTintKind.SILVER_PURE),
        VolumetricRaySpec(-0.10f, -16.5f, 5.2f, 0.89f, 0.55f, 0.48f, FluteTintKind.SILVER_SAPPHIRE)
    )

    // Vertical reeded glass flutes modulated dynamically by crossing diagonal light rays
    val FlutedBars: List<FlutedGlassBarSpec> = listOf(
        FlutedGlassBarSpec(0.07f, 20f, 0.00f, 0.38f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.14f, 14f, 0.12f, 0.52f, FluteTintKind.SILVER_SAPPHIRE),
        FlutedGlassBarSpec(0.22f, 22f, 0.24f, 0.68f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.30f, 15f, 0.36f, 0.78f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.37f, 13f, 0.48f, 0.88f, FluteTintKind.SILVER_CRIMSON),
        FlutedGlassBarSpec(0.44f, 18f, 0.57f, 0.96f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.50f, 16f, 0.66f, 1.00f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.56f, 18f, 0.75f, 0.96f, FluteTintKind.SILVER_SAPPHIRE),
        FlutedGlassBarSpec(0.63f, 13f, 0.84f, 0.88f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.70f, 15f, 0.31f, 0.78f, FluteTintKind.SILVER_CRIMSON),
        FlutedGlassBarSpec(0.78f, 22f, 0.49f, 0.68f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.86f, 14f, 0.69f, 0.52f, FluteTintKind.SILVER_PURE),
        FlutedGlassBarSpec(0.93f, 20f, 0.90f, 0.38f, FluteTintKind.SILVER_PURE)
    )
}

internal enum class AppIgnitionPhase {
    AWAKEN,
    OPTICAL_HOLD,
    PORTAL_ZOOM,
    NON_HOME_EXIT,
    FINISHED
}

internal fun evaluatePortalZoomScale(
    exitProgress: Float,
    targetMaxScale: Float = AppIgnitionTokens.MaxPortalZoomScale
): Float {
    val t = exitProgress.coerceIn(0f, 1f)
    val scaleU = (t / 0.86f).coerceIn(0f, 1f)
    val eased = AppIgnitionTokens.PortalZoomEase.transform(scaleU).coerceIn(0f, 1f)
    return 1f + (targetMaxScale - 1f) * eased
}

/**
 * Normalized instantaneous radial zoom velocity (0..1) driving directional/radial motion blur.
 */
internal fun evaluatePortalZoomVelocity(exitProgress: Float): Float {
    val t = exitProgress.coerceIn(0f, 1f)
    if (t <= 0f || t >= 1f) return 0f
    val eps = 0.02f
    val a = evaluatePortalZoomScale((t - eps).coerceAtLeast(0f), 10f)
    val b = evaluatePortalZoomScale((t + eps).coerceAtMost(1f), 10f)
    return (((b - a) / (2f * eps)) / 18f).coerceIn(0f, 1f)
}

/**
 * Opens center 'O' void over 0 -> 30% of Portal Zoom so HomeScreen emerges cleanly.
 */
internal fun evaluatePortalHoleCoverage(exitProgress: Float): Float {
    val t = exitProgress.coerceIn(0f, 1f)
    val openU = (t / 0.30f).coerceIn(0f, 1f)
    return AppIgnitionTokens.HomeRackEase.transform(openU).coerceIn(0f, 1f)
}

internal fun evaluateFluteEnvelope(
    awakenProgress: Float,
    exitProgress: Float
): Float {
    val a = awakenProgress.coerceIn(0f, 1f)
    val wakeIn = AppIgnitionTokens.CurtainEase.transform((a / 0.34f).coerceIn(0f, 1f))
    val settleDown = ((a - 0.32f) / 0.68f).coerceIn(0f, 1f)
    val peakToRest = AppIgnitionTokens.FlutePeakAlpha +
        (AppIgnitionTokens.FluteSettledAlpha - AppIgnitionTokens.FlutePeakAlpha) *
        AppIgnitionTokens.AwakenEase.transform(settleDown)
    val exitFade = 1f - (exitProgress.coerceIn(0f, 1f) / 0.28f).coerceIn(0f, 1f)
    return (wakeIn * peakToRest * exitFade).coerceIn(0f, AppIgnitionTokens.FlutePeakAlpha)
}

internal fun evaluateRayEnvelope(
    awakenProgress: Float,
    exitProgress: Float
): Float {
    val a = awakenProgress.coerceIn(0f, 1f)
    val wakeIn = AppIgnitionTokens.CurtainEase.transform((a / 0.30f).coerceIn(0f, 1f))
    val settleDown = ((a - 0.30f) / 0.70f).coerceIn(0f, 1f)
    val peakToRest = AppIgnitionTokens.RayPeakAlpha +
        (AppIgnitionTokens.RaySettledAlpha - AppIgnitionTokens.RayPeakAlpha) *
        AppIgnitionTokens.AwakenEase.transform(settleDown)
    val exitFade = 1f - (exitProgress.coerceIn(0f, 1f) / 0.28f).coerceIn(0f, 1f)
    return (wakeIn * peakToRest * exitFade).coerceIn(0f, AppIgnitionTokens.RayPeakAlpha)
}

internal fun evaluateRayFieldAt(
    xFraction: Float,
    elapsedSec: Float
): Float {
    var accum = 0f
    AppIgnitionTokens.VolumetricRays.forEach { ray ->
        val rayCenterAtMid = 0.5f + ray.originOffsetFraction -
            sin((ray.angleDeg + sin(elapsedSec * ray.freqMultiplier + ray.phaseOffset * 6.283f) * 1.4f) * PI / 180.0).toFloat() * 0.46f
        val dist = abs(xFraction - rayCenterAtMid)
        val halfW = (ray.halfSpreadDeg / 45f).coerceAtLeast(0.06f)
        if (dist < halfW) {
            val falloff = 1f - (dist / halfW)
            val breath = 0.65f + 0.35f * sin(elapsedSec * ray.freqMultiplier * 1.15f + ray.phaseOffset * 6.283f)
            accum += falloff * falloff * ray.intensity * breath
        }
    }
    return accum.coerceIn(0f, 1f)
}

internal fun computeHomeRevealProgress(exitProgress: Float): Float {
    val t = exitProgress.coerceIn(0f, 1f)
    val revealU = ((t - 0.06f) / 0.82f).coerceIn(0f, 1f)
    return AppIgnitionTokens.HomeRackEase.transform(revealU).coerceIn(0f, 1f)
}

internal fun computeTargetPortalZoomScale(
    screenWidthPx: Float,
    screenHeightPx: Float,
    oInnerMinRadiusPx: Float
): Float {
    val halfDiag = hypot(screenWidthPx.toDouble(), screenHeightPx.toDouble()).toFloat() * 0.5f
    val minR = oInnerMinRadiusPx.coerceAtLeast(8f)
    return maxOf(AppIgnitionTokens.MaxPortalZoomScale, (halfDiag / minR) * 1.12f)
}

// Fast elliptical SDF with cohesive velocity-softened single silver-glass iris ring (zero bullseye splits or notches)
@Language("AGSL")
private const val O_APERTURE_PORTAL_AGSL = """
uniform float2 uCenter;
uniform float2 uInvRadii;
uniform float uMinScaledR;
uniform float uStrokeHalf;
uniform float uHoleOpen;
uniform float uFeatherPx;
uniform float uBlurSpan;
uniform float uRimAlpha;
uniform float uScrimAlpha;

half4 main(float2 fragCoord) {
    float2 p = fragCoord - uCenter;
    float2 q = p * uInvRadii;
    float dist = (length(q) - 1.0) * uMinScaledR;

    float softHalf = uStrokeHalf + uBlurSpan * 0.90;
    float innerEdge = -softHalf;
    float clearBound = innerEdge - uFeatherPx - 4.0;
    if (dist < clearBound) {
        return half4(0.0, 0.0, 0.0, half((1.0 - clamp(uHoleOpen, 0.0, 1.0)) * uScrimAlpha));
    }

    float outerRimBound = softHalf * 1.55 + uFeatherPx + 2.0;
    if (dist > outerRimBound) {
        return half4(0.0, 0.0, 0.0, half(uScrimAlpha));
    }

    float openMask = smoothstep(innerEdge - uFeatherPx, innerEdge + 4.0, dist);
    float bgAlpha = mix(1.0, openMask, uHoleOpen) * uScrimAlpha;

    if (uRimAlpha <= 0.005) {
        return half4(0.0, 0.0, 0.0, half(bgAlpha));
    }

    float prismShift = min(uBlurSpan * 0.22, softHalf * 0.34);
    float wInner = 1.0 - smoothstep(0.0, softHalf * 1.35, abs(dist - prismShift));
    float wMid   = 1.0 - smoothstep(0.0, softHalf * 1.20, abs(dist));
    float wOuter = 1.0 - smoothstep(0.0, softHalf * 1.35, abs(dist + prismShift));

    half3 ringRgb = (
        half3(0.58, 0.78, 1.00) * half(wInner * 0.20) +
        half3(0.95, 0.97, 1.00) * half(wMid   * 1.00) +
        half3(0.90, 0.14, 0.20) * half(wOuter * 0.14)
    ) * half(0.76 * uRimAlpha);

    float ringAlpha = clamp(wMid * 0.82 * uRimAlpha, 0.0, 1.0);
    half outAlpha = half(clamp(max(bgAlpha, ringAlpha), 0.0, 1.0));
    return half4(clamp(ringRgb, half3(0.0), half3(outAlpha)), outAlpha);
}
"""

private data class SlicedWordmarkGeometry(
    val leftAndroidPath: AndroidPath,
    val centerOAndroidPath: AndroidPath,
    val rightAndroidPath: AndroidPath,
    val leftPath: Path,
    val centerOPath: Path,
    val rightPath: Path,
    val combinedCutPath: Path,
    val seamLipPath: Path,
    val oCenter: Offset,
    val oRadii: Size,
    val oStrokeHalf: Float,
    val oInnerMinRadius: Float,
    val wordBounds: Rect
)

/**
 * v2 Fluted Glass Aperture App Ignition tuned for locked 120fps:
 * - Zero Compose recompositions via snapshot-backed AppLaunchCoordinator FloatStates.
 * - Zero dynamic BlurMaskFilter path misses (soft hardware rotated ray gradients instead).
 * - Early-out analytical AGSL 'O' portal on API 33+ and feathered DstOut fallback on API 26-32.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun AppIgnitionSequence(
    onIgnitionFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val isAmoled = LocalAmoledMode.current
    val background = if (isAmoled) DekhoBoxColors.AmoledBackground else Color.Black
    var isFinished by remember { mutableStateOf(false) }

    fun finishIgnition() {
        if (isFinished) return
        isFinished = true
        AppLaunchCoordinator.notifyHeaderRevealReady()
        AppLaunchCoordinator.notifyIgnitionFinished()
        onIgnitionFinished()
    }

    // Static DEKHO BOX splash behind the animation. It is always visible if the video
    // cannot play, so the user never sees a black or frozen screen.
    Box(modifier = modifier.fillMaxSize().background(background), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.app_logo),
            contentDescription = "DEKHO BOX",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.42f)
        )

        if (!reduceMotion) {
            val exoPlayer = remember {
                androidx.media3.exoplayer.ExoPlayer.Builder(context).build().apply {
                    setMediaItem(
                        androidx.media3.common.MediaItem.fromUri(
                            android.net.Uri.parse("android.resource://${context.packageName}/${R.raw.dekho_box_splash}")
                        )
                    )
                    volume = 0f
                    prepare()
                    playWhenReady = true
                }
            }

            androidx.compose.runtime.DisposableEffect(exoPlayer) {
                val listener = object : androidx.media3.common.Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == androidx.media3.common.Player.STATE_ENDED) {
                            finishIgnition()
                        }
                    }

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        // Keep the static splash visible and release the curtain quickly.
                        finishIgnition()
                    }
                }
                exoPlayer.addListener(listener)
                onDispose {
                    exoPlayer.removeListener(listener)
                    exoPlayer.release()
                }
            }

            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    androidx.media3.ui.PlayerView(ctx).apply {
                        useController = false
                        setShutterBackgroundColor(android.graphics.Color.BLACK)
                        player = exoPlayer
                    }
                },
                update = { view -> view.player = exoPlayer },
                modifier = Modifier.fillMaxSize()
            )
        }

        androidx.compose.runtime.LaunchedEffect(Unit) {
            if (reduceMotion) {
                delay(AppIgnitionTokens.ReduceMotionHoldMs + 400L)
                finishIgnition()
            } else {
                // Watchdog: never hold the splash if a decoder stalls.
                delay(AppIgnitionTokens.OpticalHoldSafetyCeilingMs)
                finishIgnition()
            }
        }
    }
}
