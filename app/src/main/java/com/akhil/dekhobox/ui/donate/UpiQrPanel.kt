package com.akhil.dekhobox.ui.donate

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.akhil.dekhobox.ui.components.LocalSnackbarController
import com.akhil.dekhobox.ui.components.SecondaryButton
import com.akhil.dekhobox.ui.theme.AppTypography
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.ShapeL
import com.akhil.dekhobox.ui.theme.TextPrimary
import com.akhil.dekhobox.ui.theme.TextSecondary
import com.akhil.dekhobox.ui.theme.TextTertiary
import java.io.File

/**
 * QR display area for optional UPI support.
 *
 * The QR is shown straight from the bundled asset, so nothing is generated at runtime and no
 * payment detail is ever read, stored or sent. The app cannot confirm a payment: the user pays
 * in their own UPI application, and this screen only shows the code.
 */
@Composable
fun UpiQrPanel(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbar = LocalSnackbarController.current
    val qrBitmap = remember(context) { loadQrBitmap(context) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = saveQrToUri(context, uri)
        snackbar.show(
            if (ok) "QR image saved" else "Could not save the QR image"
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Scan to Support",
            style = AppTypography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dimens.spacing4))
        Text(
            text = "Open any UPI app and scan this code.",
            style = AppTypography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dimens.spacing16))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ShapeL)
                .background(Color.White)
                .padding(Dimens.spacing16),
            contentAlignment = Alignment.Center
        ) {
            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap,
                    contentDescription = "UPI QR code to support Dekho Box",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF2F3F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "QR image is not available in this build.\nPlease update the app.",
                        style = AppTypography.bodySmall,
                        color = Color(0xFF4A4C55),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(Dimens.spacing16)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spacing12))
        Text(
            text = "UPI ID: ${SupportContent.UPI_ID}",
            style = AppTypography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dimens.spacing16))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
        ) {
            SecondaryButton(
                text = "Save",
                onClick = {
                    if (qrBitmap == null) {
                        snackbar.show("QR image is not available")
                    } else {
                        saveLauncher.launch("dekhobox-support-qr.png")
                    }
                },
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.SaveAlt,
                enabled = qrBitmap != null
            )
            SecondaryButton(
                text = "Share",
                onClick = {
                    val shared = shareQr(context)
                    if (!shared) snackbar.show("Could not share the QR image")
                },
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Share,
                enabled = qrBitmap != null
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spacing12))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(Dimens.spacing12)
            )
            Spacer(modifier = Modifier.size(Dimens.spacing4))
            Text(
                text = "Payments happen inside your UPI app. Dekho Box cannot see or confirm them.",
                style = AppTypography.bodySmall,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    }
}

internal fun loadQrBitmap(context: Context) = runCatching {
    context.assets.open(SupportContent.QR_ASSET_PATH).use { stream ->
        BitmapFactory.decodeStream(stream)?.asImageBitmap()
    }
}.getOrNull()

private fun qrAssetBytes(context: Context): ByteArray? = runCatching {
    context.assets.open(SupportContent.QR_ASSET_PATH).use { it.readBytes() }
}.getOrNull()

private fun saveQrToUri(context: Context, uri: Uri): Boolean {
    val bytes = qrAssetBytes(context) ?: return false
    return runCatching {
        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } != null
    }.getOrDefault(false)
}

private fun shareQr(context: Context): Boolean {
    val bytes = qrAssetBytes(context) ?: return false
    val file = runCatching {
        val dir = File(context.cacheDir, "donate").apply { mkdirs() }
        File(dir, "dekhobox-support-qr.png").apply { writeBytes(bytes) }
    }.getOrNull() ?: return false

    return runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Support Dekho Box on UPI: ${SupportContent.UPI_ID}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share support QR"))
        true
    }.getOrDefault(false)
}
