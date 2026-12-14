package com.akhil.dekhobox.ui.donate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.akhil.dekhobox.ui.theme.AppTypography
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.TextPrimary
import com.akhil.dekhobox.ui.theme.TextSecondary
import com.akhil.dekhobox.ui.theme.TextTertiary

/**
 * Small support popup shown once every [SupportPromptPrefs.LAUNCHES_PER_PROMPT] cold launches.
 *
 * It shows the same bundled UPI QR as the support sheet plus a short note, and it closes with
 * one tap. It never blocks the player, it never repeats in the same launch, and it does not
 * confirm or request a payment.
 */
@Composable
fun SupportLaunchPopup(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val qrBitmap = remember(context) { loadQrBitmap(context) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = true)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing20),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A small request \uD83E\uDD7A",
                    style = AppTypography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.padding(top = Dimens.spacing8),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = SupportContent.LAUNCH_POPUP_NOTE,
                        style = AppTypography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(top = Dimens.spacing16)
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(Dimens.spacing8),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "UPI QR code to support Dekho Box",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        Text(
                            text = "QR image is not available in this build.",
                            style = AppTypography.bodySmall,
                            color = Color(0xFF4A4C55),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(Dimens.spacing12)
                        )
                    }
                }

                Text(
                    text = "UPI ID: ${SupportContent.UPI_ID}",
                    style = AppTypography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = Dimens.spacing12)
                )

                Text(
                    text = "Optional only. Dekho Box stays free either way.",
                    style = AppTypography.bodySmall,
                    color = TextTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = Dimens.spacing4)
                )

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimens.spacing8),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Not now",
                            style = AppTypography.labelLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
