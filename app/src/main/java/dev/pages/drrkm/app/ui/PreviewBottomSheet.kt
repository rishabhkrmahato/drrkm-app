package dev.pages.drrkm.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pages.drrkm.app.data.LinkPreviewRepository
import dev.pages.drrkm.app.data.LivePreviewData
import dev.pages.drrkm.app.util.LinkOpener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewBottomSheet(
    info: PreviewInfo,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onQr: (title: String, paths: List<String>) -> Unit,
    onCopyShort: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var isLoading by remember(info.targetUrl, info.primary) { mutableStateOf(true) }
    var liveData by remember(info.targetUrl, info.primary) { mutableStateOf<LivePreviewData?>(null) }
    var copiedDest by remember(info.targetUrl, info.primary) { mutableStateOf(false) }
    var copiedShort by remember(info.shortUrl) { mutableStateOf(false) }

    LaunchedEffect(info.targetUrl, info.primary) {
        isLoading = true
        liveData = null
        val fetched = runCatching {
            LinkPreviewRepository.fetchPreview(context, info)
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }.getOrNull()
        liveData = fetched
        isLoading = false
    }

    LaunchedEffect(copiedDest) {
        if (copiedDest) {
            delay(1500)
            copiedDest = false
        }
    }

    LaunchedEffect(copiedShort) {
        if (copiedShort) {
            delay(1500)
            copiedShort = false
        }
    }

    val displayTitle = liveData?.title?.takeIf { it.isNotBlank() } ?: info.title
    val displayDesc = liveData?.desc?.takeIf { it.isNotBlank() } ?: info.desc
    val displayUrl = if (info.isStaticPage) info.shortUrl else info.targetUrl
    val accent = Color(info.accentColor)
    val imageBitmap = remember(liveData?.imageBitmap) {
        liveData?.imageBitmap?.asImageBitmap()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row: label + live fetch indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Destination Preview",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                when {
                    isLoading -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .width(64.dp)
                                .height(2.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                    liveData?.isLive == true -> {
                        Surface(
                            shape = CircleShape,
                            color = emerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, emerald.copy(alpha = 0.38f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(emerald)
                                )
                                Text(
                                    text = "Live",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = emerald
                                )
                            }
                        }
                    }
                }
            }

            // Preview card
            val cardShape = RoundedCornerShape(22.dp)
            Surface(
                shape = cardShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedContent(
                        targetState = imageBitmap,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                        },
                        label = "previewBanner"
                    ) { bmp ->
                        if (bmp != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            ) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = displayTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xCC090B10))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(accent)
                                        .align(Alignment.TopCenter)
                                )
                                BannerOverlayPills(
                                    platform = info.platform,
                                    pathsLabel = info.paths.joinToString(" \u00B7 "),
                                    accent = accent,
                                    overImage = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                accent.copy(alpha = 0.22f),
                                                MaterialTheme.colorScheme.surfaceContainer
                                            )
                                        )
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(accent)
                                        .align(Alignment.TopCenter)
                                )
                                BannerOverlayPills(
                                    platform = info.platform,
                                    pathsLabel = info.paths.joinToString(" \u00B7 "),
                                    accent = accent,
                                    overImage = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.Center)
                                        .padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }

                    // Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = displayDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Tap-to-copy full destination URL box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (copiedDest) {
                                emerald.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = if (copiedDest) {
                                BorderStroke(1.dp, emerald.copy(alpha = 0.45f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    LinkOpener.copyToClipboard(context, "Destination URL", displayUrl)
                                    copiedDest = true
                                }
                        ) {
                            Text(
                                text = if (copiedDest) "Copied destination URL \u2713" else displayUrl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = if (copiedDest) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (copiedDest) emerald else MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Bottom action row: Open | QR | Copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpen()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(
                        text = "Open \u2197",
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDismiss()
                        onQr(displayTitle, info.paths)
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(
                        text = "QR",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCopyShort(info.shortUrl)
                        copiedShort = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = if (copiedShort) {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = emerald.copy(alpha = 0.18f),
                            contentColor = emerald
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors()
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(
                        text = if (copiedShort) "Copied \u2713" else "Copy",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerOverlayPills(
    platform: String,
    pathsLabel: String,
    accent: Color,
    overImage: Boolean,
    modifier: Modifier = Modifier
) {
    val pillBg = if (overImage) {
        Color(0xBF090B10)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f)
    }
    val pillInk = if (overImage) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurface
    val pillBorder = if (overImage) {
        BorderStroke(1.dp, Color(0x33FFFFFF))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = pillBg,
            border = pillBorder,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = platform,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = pillInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = CircleShape,
            color = pillBg,
            border = pillBorder
        ) {
            Text(
                text = pathsLabel,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (overImage) accent else MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
