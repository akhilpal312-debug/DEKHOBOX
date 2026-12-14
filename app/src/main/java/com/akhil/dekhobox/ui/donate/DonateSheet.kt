package com.akhil.dekhobox.ui.donate

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhil.dekhobox.ui.components.AppBottomSheet
import com.akhil.dekhobox.ui.components.PrimaryButton
import com.akhil.dekhobox.ui.theme.AppTypography
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import com.akhil.dekhobox.ui.theme.TextPrimary
import com.akhil.dekhobox.ui.theme.TextSecondary
import com.akhil.dekhobox.ui.theme.TextTertiary
import kotlinx.coroutines.delay

/**
 * Optional Support (Donate) sheet.
 *
 * Shown only when the user taps the heart in the top bar. It never opens by itself, never
 * repeats, and it does not process a payment: it shows the bundled UPI QR so the user can pay
 * in their own UPI application.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DonateSheet(onDismiss: () -> Unit) {
    var qrVisible by remember { mutableStateOf(false) }
    var messageIndex by remember { mutableIntStateOf(0) }
    val reduceMotion = LocalReduceMotion.current

    LaunchedEffect(reduceMotion, qrVisible) {
        if (reduceMotion) return@LaunchedEffect
        while (true) {
            delay(SupportContent.MESSAGE_ROTATE_MS)
            messageIndex = (messageIndex + 1) % SupportContent.MESSAGES.size
        }
    }

    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.spacing24)
                .padding(bottom = Dimens.spacing32),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Support Dekho Box",
                style = AppTypography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Dimens.spacing12))

            AnimatedSupportEmoji(size = 132.dp)

            Spacer(modifier = Modifier.height(Dimens.spacing8))

            AnimatedContent(
                targetState = messageIndex,
                transitionSpec = {
                    val spec = tween<Float>(durationMillis = if (reduceMotion) 0 else 420)
                    val slide = tween<androidx.compose.ui.unit.IntOffset>(
                        durationMillis = if (reduceMotion) 0 else 420
                    )
                    (fadeIn(spec) + slideInVertically(slide) { it / 6 })
                        .togetherWith(fadeOut(spec) + slideOutVertically(slide) { -it / 6 })
                },
                label = "supportMessage",
                modifier = Modifier.animateContentSize()
            ) { index ->
                Text(
                    text = SupportContent.MESSAGES[index % SupportContent.MESSAGES.size],
                    style = AppTypography.bodyMedium.copy(lineHeight = 22.sp),
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(Dimens.spacing24))

            if (!qrVisible) {
                PrimaryButton(
                    text = "Donate via UPI",
                    onClick = { qrVisible = true },
                    icon = Icons.Outlined.Favorite,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(Dimens.spacing8))
                Text(
                    text = "This is completely optional. Dekho Box stays free either way.",
                    style = AppTypography.bodySmall,
                    color = TextTertiary,
                    textAlign = TextAlign.Center
                )
            } else {
                UpiQrPanel()
            }

            Spacer(modifier = Modifier.height(Dimens.spacing12))

            Row2 {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = if (qrVisible) "Close" else "Maybe later",
                        style = AppTypography.labelLarge,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

/** Tiny wrapper so the row spacing stays in one place. */
@Composable
private fun Row2(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}
