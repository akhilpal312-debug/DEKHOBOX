package com.akhil.dekhobox.ui.profile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.akhil.dekhobox.data.profile.CustomAvatarRepository
import com.akhil.dekhobox.ui.theme.AppGlassTypography
import com.akhil.dekhobox.ui.theme.ApplyWindowBlurEffect
import com.akhil.dekhobox.ui.theme.Dimens
import com.akhil.dekhobox.ui.theme.DekhoBoxColors
import com.akhil.dekhobox.ui.theme.DekhoBoxGlassTokens
import com.akhil.dekhobox.ui.theme.DekhoBoxMotionTokens
import com.akhil.dekhobox.ui.theme.LocalReduceMotion
import com.akhil.dekhobox.ui.theme.Motion
import com.akhil.dekhobox.ui.theme.ShapeDialog
import com.akhil.dekhobox.ui.theme.adaptiveHorizontalSafePadding
import com.akhil.dekhobox.ui.theme.dekhoboxGlassCard
import com.akhil.dekhobox.ui.theme.pressable
import com.akhil.dekhobox.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

/**
 * Avatar Upload Dialog matching canonical frosted glass & GPU motion design.
 */
@Composable
fun DetroitAvatarUploadDialog(
    currentAvatarId: String,
    onDismissRequest: () -> Unit,
    onAvatarSelected: (String) -> Unit,
    onChooseFromGallery: () -> Unit,
    hazeState: HazeState? = null,
) {
    val recentAvatars by CustomAvatarRepository.recentAvatars.collectAsState()
    val reduceMotion = LocalReduceMotion.current
    val coroutineScope = rememberCoroutineScope()
    val dialogAnim = remember { Animatable(if (reduceMotion) 1f else 0f) }
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!reduceMotion) {
            dialogAnim.animateTo(1f, DekhoBoxMotionTokens.SpringDialogScale)
        } else {
            dialogAnim.snapTo(1f)
        }
    }

    fun animateDismiss(action: () -> Unit = onDismissRequest) {
        if (isClosing) return
        isClosing = true
        coroutineScope.launch {
            if (!reduceMotion) {
                dialogAnim.animateTo(0f, tween(Motion.DurationExit, easing = Motion.EaseOutQuint))
            }
            action()
        }
    }

    val animVal = dialogAnim.value
    val scrimAlpha = if (reduceMotion) DekhoBoxGlassTokens.ScrimAlpha else (DekhoBoxGlassTokens.ScrimAlpha * animVal).coerceIn(0f, DekhoBoxGlassTokens.ScrimAlpha)
    val cardScale = if (reduceMotion) 1f else DekhoBoxMotionTokens.DialogInitialScale + (1f - DekhoBoxMotionTokens.DialogInitialScale) * animVal
    val cardTranslationY = if (reduceMotion) 0f else (1f - animVal) * 24f

    Dialog(
        onDismissRequest = { animateDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        ApplyWindowBlurEffect(dismissing = isClosing)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() }
                ),
            contentAlignment = Alignment.Center
        ) {
            val windowDims = rememberWindowDimensions()
            Box(
                modifier = Modifier
                    .adaptiveHorizontalSafePadding(baseStart = Dimens.spacing16, baseEnd = Dimens.spacing16, includeRailClearance = false)
                    .widthIn(max = Dimens.maxDialogWidth)
                    .fillMaxWidth()
                    .heightIn(max = windowDims.dialogMaxHeight())
                    .graphicsLayer {
                        alpha = animVal.coerceIn(0f, 1f)
                        scaleX = cardScale
                        scaleY = cardScale
                        translationY = cardTranslationY
                    }
                    .dekhoboxGlassCard(
                        shape = ShapeDialog,
                        hazeState = hazeState
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Dimens.spacing24, end = Dimens.spacing12, top = Dimens.spacing16, bottom = Dimens.spacing16),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Avatar",
                                style = AppGlassTypography.sheetTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(Dimens.spacing4))
                            Text(
                                text = "Upload image or reuse recent photos",
                                style = AppGlassTypography.sheetSubtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(Dimens.spacing8))

                        Box(
                            modifier = Modifier
                                .size(Dimens.minTouchTarget)
                                .pressable(
                                    scaleDown = DekhoBoxMotionTokens.PressScaleCompact,
                                    role = Role.Button,
                                    onClickLabel = "Close",
                                    onClick = { animateDismiss() }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(DekhoBoxColors.SurfaceSubtle)
                                    .border(DekhoBoxGlassTokens.HairlineWidth, DekhoBoxGlassTokens.HairlineBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Close",
                                    tint = DekhoBoxColors.TextWhite72,
                                    modifier = Modifier.size(Dimens.iconM),
                                )
                            }
                        }
                    }

                    HairlineDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.spacing24, vertical = Dimens.spacing20),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ProfileWhitePillButton(
                            text = "Choose from Gallery",
                            onClick = onChooseFromGallery
                        )

                        Spacer(modifier = Modifier.height(Dimens.spacing20))

                        if (recentAvatars.isNotEmpty()) {
                            Text(
                                text = "Recent uploads",
                                style = AppGlassTypography.sectionLabel,
                                modifier = Modifier.align(Alignment.Start),
                            )

                            Spacer(modifier = Modifier.height(Dimens.spacing12))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing16),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                recentAvatars.forEach { fileName ->
                                    val fullId = "custom:$fileName"
                                    val isSelected = currentAvatarId == fullId

                                    AvatarWithThinRing(
                                        avatarId = fullId,
                                        avatarSize = Dimens.spacing48,
                                        ringGap = Dimens.spacing4,
                                        isSelected = isSelected,
                                        showSelectedCheck = true,
                                        isAvatarOption = true,
                                        onClick = {
                                            animateDismiss {
                                                onAvatarSelected(fullId)
                                                onDismissRequest()
                                            }
                                        }
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Previously cropped photos appear here.",
                                style = AppGlassTypography.caption,
                                modifier = Modifier.align(Alignment.Start)
                            )
                        }
                    }
                }
            }
        }
    }
}
