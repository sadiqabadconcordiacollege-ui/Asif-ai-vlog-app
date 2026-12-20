package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranBookmarkEntity
import com.example.model.QuranSurah
import com.example.ui.components.SaathiCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.NotoNaskhArabicFamily
import com.example.ui.theme.NotoNastaliqUrduFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurfaceHigh
import com.example.ui.theme.SaathiSurfaceVariant
import com.example.ui.theme.SaathiTextMuted
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary

@Composable
fun QuranScreen(
    surahs: List<QuranSurah>,
    bookmarks: List<QuranBookmarkEntity>,
    fontSizeSp: Float,
    fullPackInstalled: Boolean,
    downloadStatus: String?,
    onFontSizeChange: (Float) -> Unit,
    onToggleBookmark: (QuranSurah, Int, String, String, Boolean) -> Unit,
    onDownloadFullQuran: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedSurahNumber by remember { mutableStateOf<Int?>(null) }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    val selectedSurah = remember(selectedSurahNumber, surahs) {
        surahs.firstOrNull { it.number == selectedSurahNumber }
    }

    if (selectedSurah != null) {
        BackHandler { selectedSurahNumber = null }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            if (selectedSurah == null) {
                // Surah Index View
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        SaathiCard(containerColor = SaathiEmeraldContainer.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "القرآن الكريم",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = NotoNaskhArabicFamily,
                                        color = SaathiBrass,
                                    ),
                                )
                                Text(
                                    text = if (fullPackInstalled) {
                                        "Full 114 Surahs saved offline (Arabic + Urdu + English)"
                                    } else {
                                        "Core daily Surahs & Ayatul Kursi preloaded offline"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextPrimary),
                                )
                                if (!fullPackInstalled) {
                                    Spacer(Modifier.height(10.dp))
                                    if (downloadStatus != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.padding(2.dp).height(18.dp).width(18.dp),
                                                strokeWidth = 2.dp,
                                                color = SaathiBrass,
                                            )
                                            Text(downloadStatus, style = MaterialTheme.typography.bodySmall.copy(color = SaathiBrass))
                                        }
                                    } else {
                                        Button(
                                            onClick = onDownloadFullQuran,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = SaathiBrass,
                                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                            ),
                                            modifier = Modifier.testTag("download_full_quran_button"),
                                        ) {
                                            Icon(Icons.Filled.Download, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Download Full 114 Surahs (Offline)")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (!showBookmarksOnly) SaathiEmeraldContainer else SaathiSurfaceVariant,
                                border = BorderStroke(1.dp, if (!showBookmarksOnly) SaathiEmerald else SaathiOutline),
                                modifier = Modifier.clickable { showBookmarksOnly = false },
                            ) {
                                Text(
                                    text = "Surahs (${surahs.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (!showBookmarksOnly) SaathiEmerald else SaathiTextSecondary,
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (showBookmarksOnly) SaathiEmeraldContainer else SaathiSurfaceVariant,
                                border = BorderStroke(1.dp, if (showBookmarksOnly) SaathiEmerald else SaathiOutline),
                                modifier = Modifier.clickable { showBookmarksOnly = true },
                            ) {
                                Text(
                                    text = "Bookmarks (${bookmarks.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (showBookmarksOnly) SaathiEmerald else SaathiTextSecondary,
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    if (showBookmarksOnly) {
                        if (bookmarks.isEmpty()) {
                            item {
                                Text(
                                    text = "No Quran bookmarks saved yet. Open any Surah and tap the bookmark icon on an Ayah.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            items(bookmarks, key = { it.id }) { bm ->
                                SaathiCard(
                                    modifier = Modifier.clickable { selectedSurahNumber = bm.surahNumber },
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${bm.surahName} · Ayah ${bm.ayahNumber}",
                                            style = MaterialTheme.typography.labelLarge.copy(color = SaathiBrass),
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = bm.arabicSnippet,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = NotoNaskhArabicFamily,
                                                    color = SaathiTextPrimary,
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                        if (bm.urduSnippet.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = bm.urduSnippet,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = NotoNastaliqUrduFamily,
                                                        color = SaathiTextSecondary,
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(surahs, key = { it.number }) { surah ->
                            SaathiCard(
                                modifier = Modifier
                                    .testTag("surah_card_${surah.number}")
                                    .clickable { selectedSurahNumber = surah.number },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SaathiSurfaceHigh,
                                            border = BorderStroke(1.dp, SaathiBrass.copy(alpha = 0.4f)),
                                        ) {
                                            Text(
                                                text = surah.number.toString(),
                                                style = MaterialTheme.typography.labelMedium.copy(color = SaathiBrass),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = surah.nameEnglish,
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = "${surah.meaningEnglish} · ${surah.ayahs.size} Ayah · ${surah.revelationType}",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                    Text(
                                        text = surah.nameArabic,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = NotoNaskhArabicFamily,
                                            color = SaathiBrass,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Surah Reader View
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { selectedSurahNumber = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Surahs", tint = SaathiTextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedSurah.nameEnglish, style = MaterialTheme.typography.titleMedium)
                        Text(selectedSurah.meaningEnglish, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = selectedSurah.nameArabic,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NotoNaskhArabicFamily,
                            color = SaathiBrass,
                        ),
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }

                // Font size slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Arabic Size", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.width(10.dp))
                    Slider(
                        value = fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 20f..38f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = SaathiBrass,
                            activeTrackColor = SaathiEmerald,
                        ),
                    )
                    Text("${fontSizeSp.toInt()}sp", style = MaterialTheme.typography.labelSmall)
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(selectedSurah.ayahs, key = { "${selectedSurah.number}:${it.numberInSurah}" }) { ayah ->
                        val bmId = "${selectedSurah.number}:${ayah.numberInSurah}"
                        val isSaved = bookmarks.any { it.id == bmId }
                        val combinedCopy = "${selectedSurah.nameEnglish} (${selectedSurah.number}:${ayah.numberInSurah})\n${ayah.arabic}\n${ayah.urdu}\n${ayah.english}"

                        SaathiCard {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SaathiSurfaceHigh,
                                    ) {
                                        Text(
                                            text = "${selectedSurah.number}:${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SaathiBrass,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { copyToClipboard(context, "Quran Ayah", combinedCopy) }) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ayah", tint = SaathiTextMuted)
                                        }
                                        IconButton(onClick = { shareText(context, selectedSurah.nameEnglish, combinedCopy) }) {
                                            Icon(Icons.Filled.Share, contentDescription = "Share ayah", tint = SaathiTextMuted)
                                        }
                                        IconButton(
                                            onClick = {
                                                onToggleBookmark(selectedSurah, ayah.numberInSurah, ayah.arabic, ayah.urdu, isSaved)
                                            },
                                        ) {
                                            Icon(
                                                if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Bookmark ayah",
                                                tint = if (isSaved) SaathiBrass else SaathiTextMuted,
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.arabic,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = NotoNaskhArabicFamily,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp * 1.75f).sp,
                                            color = SaathiTextPrimary,
                                        ),
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                if (ayah.urdu.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ayah.urdu,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = NotoNastaliqUrduFamily,
                                                color = SaathiBrass.copy(alpha = 0.92f),
                                                lineHeight = 30.sp,
                                            ),
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }

                                if (ayah.english.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = ayah.english,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextSecondary),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
