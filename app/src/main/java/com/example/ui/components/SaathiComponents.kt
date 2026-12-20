package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.LibraryFileEntity
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurface
import com.example.ui.theme.SaathiSurfaceVariant
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary
import com.example.ui.theme.StatusLocalAiBg
import com.example.ui.theme.StatusLocalAiFg
import com.example.ui.theme.StatusOfflineBg
import com.example.ui.theme.StatusOfflineFg
import com.example.ui.theme.StatusOnlineBg
import com.example.ui.theme.StatusOnlineFg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun SaathiTopBar(
    isOnline: Boolean,
    forceOffline: Boolean,
    localModelLoaded: Boolean,
    onStatusClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectiveOnline = isOnline && !forceOffline
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SaathiSurface,
        tonalElevation = 0.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Image(
                        painter = painterResource(R.drawable.saathi_icon_src_1797735588475),
                        contentDescription = "Pakistan AI Saathi logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, SaathiBrass.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PAKISTAN AI SAATHI",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SaathiTextPrimary,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Offline + Online • By Asif Raza Indher",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (effectiveOnline) StatusOnlineBg else StatusOfflineBg,
                    border = BorderStroke(
                        1.dp,
                        if (effectiveOnline) StatusOnlineFg.copy(alpha = 0.5f) else StatusOfflineFg.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier
                        .testTag("network_status_pill")
                        .clickable(onClick = onStatusClick),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (effectiveOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            contentDescription = if (effectiveOnline) "Online" else "Offline",
                            tint = if (effectiveOnline) StatusOnlineFg else StatusOfflineFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = when {
                                forceOffline -> "FORCED OFF"
                                effectiveOnline -> "ONLINE"
                                localModelLoaded -> "OFFLINE AI"
                                else -> "OFFLINE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = if (effectiveOnline) StatusOnlineFg else StatusOfflineFg,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SaathiOutline.copy(alpha = 0.7f)),
            )
        }
    }
}

@Composable
fun EngineBadgePill(
    badge: String,
    modelLabel: String = "",
    modifier: Modifier = Modifier,
) {
    if (badge.isBlank()) return
    val (bg, fg, icon) = when (badge) {
        "ONLINE AI" -> Triple(StatusOnlineBg, StatusOnlineFg, Icons.Filled.CloudDone)
        "OFFLINE AI" -> Triple(StatusLocalAiBg, StatusLocalAiFg, Icons.Filled.Memory)
        else -> Triple(StatusOfflineBg, StatusOfflineFg, Icons.Filled.CloudOff)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            Text(
                text = if (modelLabel.isNotBlank()) "$badge · $modelLabel" else badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = fg,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SaathiCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SaathiSurfaceVariant,
    borderColor: Color = SaathiOutline,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        content()
    }
}

@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color),
    )
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

fun shareText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}

/**
 * Real offline document reader using Android native PdfRenderer for PDFs and plain UTF-8 reader for TXT files.
 */
@Composable
fun DocumentViewerDialog(
    file: LibraryFileEntity,
    onDismiss: () -> Unit,
) {
    val isPdf = file.displayName.endsWith(".pdf", ignoreCase = true) ||
        file.mimeType.contains("pdf", ignoreCase = true)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SaathiSurface)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close reader", tint = SaathiTextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isPdf) "Offline PDF Reader" else "Offline Text Reader",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }

                if (isPdf) {
                    PdfPagesContent(filePath = file.absolutePath, modifier = Modifier.weight(1f))
                } else {
                    var textContent by remember(file.absolutePath) { mutableStateOf("Loading...") }
                    LaunchedEffect(file.absolutePath) {
                        textContent = withContext(Dispatchers.IO) {
                            runCatching { File(file.absolutePath).readText(Charsets.UTF_8) }
                                .getOrElse { "Could not read file: ${it.message}" }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    ) {
                        Text(
                            text = textContent,
                            style = MaterialTheme.typography.bodyLarge.copy(color = SaathiTextPrimary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfPagesContent(
    filePath: String,
    modifier: Modifier = Modifier,
) {
    var pageIndex by remember(filePath) { mutableIntStateOf(0) }
    var pageCount by remember(filePath) { mutableIntStateOf(0) }
    var bitmap by remember(filePath) { mutableStateOf<Bitmap?>(null) }
    var errorMsg by remember(filePath) { mutableStateOf<String?>(null) }
    var loading by remember(filePath) { mutableStateOf(true) }

    var pfdHolder by remember(filePath) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var rendererHolder by remember(filePath) { mutableStateOf<PdfRenderer?>(null) }

    DisposableEffect(filePath) {
        onDispose {
            runCatching { rendererHolder?.close() }
            runCatching { pfdHolder?.close() }
            rendererHolder = null
            pfdHolder = null
        }
    }

    LaunchedEffect(filePath, pageIndex) {
        loading = true
        errorMsg = null
        withContext(Dispatchers.IO) {
            try {
                if (rendererHolder == null) {
                    val f = File(filePath)
                    if (!f.exists()) throw IllegalStateException("PDF file no longer exists on device.")
                    val pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
                    val renderer = PdfRenderer(pfd)
                    pfdHolder = pfd
                    rendererHolder = renderer
                    pageCount = renderer.pageCount
                }
                val renderer = rendererHolder ?: throw IllegalStateException("PDF renderer unavailable.")
                if (renderer.pageCount <= 0) throw IllegalStateException("PDF has no readable pages.")
                val clamped = pageIndex.coerceIn(0, renderer.pageCount - 1)
                renderer.openPage(clamped).use { page ->
                    val targetWidth = 1080
                    val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val targetHeight = (page.height * scale).toInt().coerceIn(200, 2600)
                    val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap = bmp
                }
            } catch (t: Throwable) {
                errorMsg = t.message ?: "Unable to render PDF."
            }
        }
        loading = false
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0A1410))
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                loading -> CircularProgressIndicator(color = SaathiEmerald)
                errorMsg != null -> Text(
                    text = errorMsg ?: "",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.error),
                )
                bitmap != null -> Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "PDF page ${pageIndex + 1}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SaathiSurface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = { if (pageIndex > 0) pageIndex-- },
                enabled = pageIndex > 0,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous page",
                    tint = if (pageIndex > 0) SaathiTextPrimary else SaathiTextSecondary.copy(alpha = 0.4f),
                )
            }
            Text(
                text = if (pageCount > 0) "Page ${pageIndex + 1} / $pageCount" else "—",
                style = MaterialTheme.typography.labelMedium.copy(color = SaathiTextPrimary),
            )
            IconButton(
                onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
                enabled = pageIndex < pageCount - 1,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next page",
                    tint = if (pageIndex < pageCount - 1) SaathiTextPrimary else SaathiTextSecondary.copy(alpha = 0.4f),
                )
            }
        }
    }
}
