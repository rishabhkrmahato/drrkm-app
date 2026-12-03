package dev.pages.drrkm.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pages.drrkm.app.util.LinkOpener
import dev.pages.drrkm.app.util.QrCodeHelper
import kotlinx.coroutines.delay

data class QrRequest(
    val title: String,
    val paths: List<String>
)

private data class SheetBanner(
    val text: String,
    val isError: Boolean
)

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrBottomSheet(
    request: QrRequest,
    baseUrl: String,
    onDismiss: () -> Unit,
    onCopyUrl: (String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedIndex by remember(request) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, (request.paths.size - 1).coerceAtLeast(0))
    val activePath = request.paths.getOrNull(safeIndex).orEmpty()

    val fullUrl = remember(baseUrl, activePath) {
        if (activePath.isBlank()) baseUrl
        else "$baseUrl${if (activePath.startsWith("/")) activePath else "/$activePath"}"
    }

    val qrBitmap = remember(fullUrl) {
        QrCodeHelper.generateMatrixBitmap(fullUrl, 720)
    }

    var copiedInline by remember(fullUrl) { mutableStateOf(false) }
    var savedInline by remember(fullUrl) { mutableStateOf(false) }
    var statusBanner by remember(fullUrl) { mutableStateOf<SheetBanner?>(null) }

    LaunchedEffect(copiedInline) {
        if (copiedInline) {
            delay(2000)
            copiedInline = false
        }
    }

    LaunchedEffect(savedInline) {
        if (savedInline) {
            delay(2800)
            savedInline = false
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3200)
            statusBanner = null
        }
    }

    val successGreen = Color(0xFF10B981)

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
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Offline QR \u00B7 Always encodes permanent short link",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Alias switcher for merged cards (e.g. /upi and /pay)
            if (request.paths.size > 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    itemsIndexed(request.paths) { idx, alias ->
                        FilterChip(
                            selected = idx == safeIndex,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIndex = idx
                            },
                            label = {
                                Text(
                                    text = alias,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }

            // High-contrast pure white scannable QR frame
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .padding(18.dp)
                        .size(228.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR code for $fullUrl",
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }

            // Tap-to-copy short URL pill with instant inline feedback
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (copiedInline) successGreen.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceContainer,
                border = if (copiedInline) BorderStroke(1.dp, successGreen.copy(alpha = 0.5f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        LinkOpener.copyToClipboard(context, "DR.RKM Link", fullUrl)
                        copiedInline = true
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (copiedInline) "Copied short link!" else fullUrl.removePrefix("https://"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (copiedInline) successGreen else MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (copiedInline) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy short URL",
                        tint = if (copiedInline) successGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Inline status banner (rendered inside the sheet so it is immediately visible)
            AnimatedVisibility(
                visible = statusBanner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                statusBanner?.let { banner ->
                    val tint = if (banner.isError) MaterialTheme.colorScheme.error else successGreen
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tint.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (banner.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = banner.text,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = tint
                            )
                        }
                    }
                }
            }

            // Action buttons: Save PNG & Share PNG
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        QrCodeHelper.saveQrPng(context, fullUrl, request.title)
                            .onSuccess { msg ->
                                savedInline = true
                                statusBanner = SheetBanner(msg, isError = false)
                            }
                            .onFailure {
                                statusBanner = SheetBanner("Could not save QR image", isError = true)
                            }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = if (savedInline) {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = successGreen.copy(alpha = 0.18f),
                            contentColor = successGreen
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (savedInline) Icons.Rounded.Check else Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (savedInline) "Saved!" else "Save PNG",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        QrCodeHelper.shareQrPng(context, fullUrl, request.title)
                            .onFailure {
                                statusBanner = SheetBanner("Could not share QR image", isError = true)
                            }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share PNG", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
