package com.akhil.dekhobox.ui.donate

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

/**
 * Animated sad / pleading emoji built from the bundled Noto animated emoji Lottie files.
 *
 * The asset changes every [SupportContent.EMOJI_ROTATE_MS] so the screen does not look frozen.
 * When motion is reduced the emoji is drawn as a still frame, and if an animation cannot be
 * parsed a hand-drawn sad face is shown instead of an empty box.
 */
@Composable
fun AnimatedSupportEmoji(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp
) {
    val reduceMotion = LocalReduceMotion.current
    var index by remember { mutableIntStateOf(0) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        while (true) {
            delay(SupportContent.EMOJI_ROTATE_MS)
            index = (index + 1) % SupportContent.EMOJI_ASSETS.size
        }
    }

    val asset = SupportContent.EMOJI_ASSETS[index]
    val compositionResult = rememberLottieComposition(LottieCompositionSpec.Asset(asset))
    val composition = compositionResult.value

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Crossfade(
            targetState = if (composition != null) asset else FALLBACK_KEY,
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 420),
            label = "supportEmojiCrossfade",
            modifier = Modifier.fillMaxSize()
        ) { key ->
            if (key == FALLBACK_KEY) {
                DrawnSadFace(modifier = Modifier.fillMaxSize(), animate = !reduceMotion)
            } else {
                val current = composition
                if (current == null) {
                    DrawnSadFace(modifier = Modifier.fillMaxSize(), animate = !reduceMotion)
                } else {
                    LottieAnimation(
                        composition = current,
                        isPlaying = !reduceMotion,
                        iterations = LottieConstants.IterateForever,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

private const val FALLBACK_KEY = "fallback"

/**
 * Small vector fallback: a warm amber face with a frown and a falling tear.
 * Used only if a Lottie asset is missing or cannot be parsed.
 */
@Composable
private fun DrawnSadFace(
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "sadFaceFallback")
    val tear by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tearDrop"
    )
    val progress = if (animate) tear else 0.55f

    Canvas(modifier = modifier) {
        val d = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = d * 0.4f
        val facePaint = Color(0xFFFFC94D)
        val inkPaint = Color(0xFF3A2A10)

        drawCircle(color = facePaint, radius = radius, center = center)
        drawCircle(
            color = Color(0xFFE0A93A),
            radius = radius,
            center = center,
            style = Stroke(width = d * 0.035f)
        )

        val eyeY = center.y - radius * 0.25f
        val eyeDx = radius * 0.36f
        val eyeR = d * 0.042f
        drawCircle(inkPaint, eyeR, Offset(center.x - eyeDx, eyeY))
        drawCircle(inkPaint, eyeR, Offset(center.x + eyeDx, eyeY))

        // Frown
        val mouth = Path().apply {
            moveTo(center.x - radius * 0.34f, center.y + radius * 0.42f)
            quadraticTo(center.x, center.y + radius * 0.06f, center.x + radius * 0.34f, center.y + radius * 0.42f)
        }
        drawPath(
            path = mouth,
            color = inkPaint,
            style = Stroke(width = d * 0.035f, cap = StrokeCap.Round)
        )

        // Tear sliding down the left cheek
        val tearY = eyeY + eyeR + (radius * 0.55f) * progress
        val tearCenter = Offset(center.x - eyeDx, tearY)
        val tearW = d * 0.05f
        val tearH = d * 0.075f
        val tear = Path().apply {
            moveTo(tearCenter.x, tearCenter.y - tearH)
            quadraticTo(tearCenter.x + tearW, tearCenter.y + tearH * 0.2f, tearCenter.x, tearCenter.y + tearH * 0.65f)
            quadraticTo(tearCenter.x - tearW, tearCenter.y + tearH * 0.2f, tearCenter.x, tearCenter.y - tearH)
        }
        drawPath(tear, Color(0xFF6FC8FF))

        drawOval(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.66f),
            size = Size(radius * 0.42f, radius * 0.24f)
        )
    }
}
