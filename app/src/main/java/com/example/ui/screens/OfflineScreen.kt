package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalModelEntity
import com.example.media.DeviceSpecsInspector
import com.example.model.CuratedModelPresets
import com.example.model.DeviceSpecs
import com.example.model.DownloadProgress
import com.example.model.LocalModelState
import com.example.model.ModelPreset
import com.example.ui.components.SaathiCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurfaceHigh
import com.example.ui.theme.SaathiTextMuted
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary
import java.util.Locale

@Composable
fun OfflineScreen(
    deviceSpecs: DeviceSpecs,
    localModels: List<LocalModelEntity>,
    localModelState: LocalModelState,
    localModelStatus: String,
    loadedModelName: String?,
    downloadProgress: DownloadProgress?,
    fullQuranInstalled: Boolean,
    fullQuranSizeBytes: Long,
    quranDownloadStatus: String?,
    forceOffline: Boolean,
    urduRtlUi: Boolean,
    preferGpu: Boolean,
    onRefreshSpecs: () -> Unit,
    onDownloadPreset: (ModelPreset) -> Unit,
    onDownloadCustomUrl: (String, String) -> Unit,
    onCancelDownload: () -> Unit,
    onImportLocalModel: (Uri) -> Unit,
    onLoadModel: (LocalModelEntity) -> Unit,
    onUnloadModel: () -> Unit,
    onDeleteModel: (LocalModelEntity) -> Unit,
    onDownloadFullQuran: () -> Unit,
    onDeleteFullQuran: () -> Unit,
    onSetForceOffline: (Boolean) -> Unit,
    onSetUrduRtlUi: (Boolean) -> Unit,
    onSetPreferGpu: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var customModelName by remember { mutableStateOf("") }
    var customModelUrl by remember { mutableStateOf("") }

    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportLocalModel(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Device RAM & Storage Inspector
                SaathiCard(containerColor = SaathiEmeraldContainer.copy(alpha = 0.55f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Device Storage & RAM", style = MaterialTheme.typography.titleMedium.copy(color = SaathiBrass))
                            IconButton(onClick = onRefreshSpecs) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh specs", tint = SaathiEmerald)
                            }
                        }
                        Text(deviceSpecs.deviceLabel, style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "RAM: ${String.format(Locale.US, "%.1f", deviceSpecs.totalRamGb)} GB (${deviceSpecs.availableRamMb} MB free)",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, color = SaathiTextPrimary),
                            )
                            Text(
                                "Free: ${String.format(Locale.US, "%.1f", deviceSpecs.freeStorageGb)} GB",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, color = SaathiEmerald),
                            )
                        }
                        Text(
                            "Recommendation: ${deviceSpecs.recommendedTier}",
                            style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextSecondary),
                        )
                    }
                }

                // Active Offline Engine Card
                SaathiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = SaathiEmerald)
                            Text("On-Device LiteRT-LM Engine", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "State: ${localModelState.name} · $localModelStatus",
                            style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextSecondary),
                        )
                        if (loadedModelName != null) {
                            OutlinedButton(onClick = onUnloadModel) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Unload $loadedModelName from RAM")
                            }
                        }
                    }
                }

                // Active download progress
                if (downloadProgress != null) {
                    SaathiCard(containerColor = SaathiSurfaceHigh, borderColor = SaathiBrass) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(downloadProgress.label, style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass), modifier = Modifier.weight(1f))
                                if (downloadProgress.isRunning) {
                                    IconButton(onClick = onCancelDownload) {
                                        Icon(Icons.Filled.Cancel, contentDescription = "Cancel download", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (downloadProgress.fraction >= 0f) {
                                LinearProgressIndicator(
                                    progress = { downloadProgress.fraction },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = SaathiEmerald,
                                )
                            } else if (downloadProgress.isRunning) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = SaathiEmerald)
                            }
                            Text(
                                downloadProgress.error ?: buildString {
                                    append(DeviceSpecsInspector.formatBytes(downloadProgress.bytesRead))
                                    if (downloadProgress.totalBytes > 0L) {
                                        append(" / ${DeviceSpecsInspector.formatBytes(downloadProgress.totalBytes)}")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }

                // Local Imported / Downloaded Models
                if (localModels.isNotEmpty()) {
                    Text("Installed Local Models", style = MaterialTheme.typography.titleSmall.copy(color = SaathiEmerald))
                    localModels.forEach { model ->
                        val isLoaded = loadedModelName == model.name && localModelState == LocalModelState.READY
                        SaathiCard(borderColor = if (isLoaded) SaathiEmerald else SaathiOutline) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(model.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${DeviceSpecsInspector.formatBytes(model.sizeBytes)}${if (isLoaded) " · LOADED" else ""}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isLoaded) SaathiEmerald else SaathiTextMuted,
                                        ),
                                    )
                                }
                                if (!isLoaded) {
                                    IconButton(onClick = { onLoadModel(model) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Load model", tint = SaathiEmerald)
                                    }
                                }
                                IconButton(onClick = { onDeleteModel(model) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete model", tint = SaathiTextMuted)
                                }
                            }
                        }
                    }
                }

                // Import local .litertlm button
                Button(
                    onClick = { modelPicker.launch(arrayOf("*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = SaathiBrass, contentColor = MaterialTheme.colorScheme.onSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_local_model_button"),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Import Local .litertlm Model File")
                }

                // Model Catalog
                Text("Downloadable Offline AI Models", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                CuratedModelPresets.presets.forEach { preset ->
                    SaathiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(preset.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Surface(shape = RoundedCornerShape(999.dp), color = SaathiSurfaceHigh) {
                                    Text(
                                        preset.sizeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(color = SaathiBrass),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Text(preset.summary, style = MaterialTheme.typography.bodySmall)
                            Text("Target: ${preset.recommendedFor}", style = MaterialTheme.typography.labelSmall.copy(color = SaathiEmerald))
                            if (preset.downloadUrl.isNotBlank()) {
                                Button(
                                    onClick = { onDownloadPreset(preset) },
                                    enabled = downloadProgress?.isRunning != true,
                                    colors = ButtonDefaults.buttonColors(containerColor = SaathiEmerald),
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download ${preset.sizeLabel}")
                                }
                            } else {
                                Text(
                                    preset.requiresManualUrlNote,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SaathiBrass.copy(alpha = 0.85f)),
                                )
                            }
                        }
                    }
                }

                // Custom HTTPS URL downloader
                SaathiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Custom .litertlm Download URL", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = customModelName,
                            onValueChange = { customModelName = it },
                            label = { Text("Model Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = customModelUrl,
                            onValueChange = { customModelUrl = it },
                            label = { Text("Direct HTTPS URL (.litertlm)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(
                            onClick = { onDownloadCustomUrl(customModelName, customModelUrl) },
                            enabled = downloadProgress?.isRunning != true && customModelUrl.isNotBlank(),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Download from URL")
                        }
                    }
                }

                // Offline Content Packs (Quran + Built-in)
                Text("Offline Content Packages", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                SaathiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Quran Package (Arabic + Urdu + English)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (fullQuranInstalled) {
                                "Full 114 Surahs installed offline (${DeviceSpecsInspector.formatBytes(fullQuranSizeBytes)})."
                            } else {
                                "Core daily Surahs & Ayatul Kursi included. Download full 114 Surahs once for complete offline reading."
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (quranDownloadStatus != null) {
                            Text(quranDownloadStatus, style = MaterialTheme.typography.labelSmall.copy(color = SaathiBrass))
                        } else if (fullQuranInstalled) {
                            OutlinedButton(onClick = onDeleteFullQuran) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Remove Full Pack")
                            }
                        } else {
                            Button(
                                onClick = onDownloadFullQuran,
                                colors = ButtonDefaults.buttonColors(containerColor = SaathiEmerald),
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Download Full 114 Surahs")
                            }
                        }
                    }
                }

                // Settings
                Text("Settings & Controls", style = MaterialTheme.typography.titleSmall.copy(color = SaathiEmerald))
                SaathiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingToggleRow(
                            title = "Force Offline Mode",
                            subtitle = "Block all cloud requests and test pure offline behavior.",
                            checked = forceOffline,
                            onCheckedChange = onSetForceOffline,
                            testTag = "toggle_force_offline",
                        )
                        SettingToggleRow(
                            title = "Urdu RTL Interface Layout",
                            subtitle = "Mirror screen layout direction for Urdu-first reading.",
                            checked = urduRtlUi,
                            onCheckedChange = onSetUrduRtlUi,
                            testTag = "toggle_urdu_rtl",
                        )
                        SettingToggleRow(
                            title = "Try GPU Acceleration (LiteRT-LM)",
                            subtitle = "Attempts GPU backend first; safely falls back to CPU if unsupported.",
                            checked = preferGpu,
                            onCheckedChange = onSetPreferGpu,
                            testTag = "toggle_prefer_gpu",
                        )
                    }
                }

                // User Guide, APK Instructions & Credits
                SaathiCard(containerColor = SaathiSurfaceHigh) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("User Guide & APK Installation", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                        Text(
                            "1. Export or generate the APK from AI Studio's settings menu.\n" +
                                "2. Install the APK on your Android phone (enable 'Install unknown apps' once).\n" +
                                "3. Open once with Wi-Fi to download Qwen 2.5 1.5B (~1.6 GB) and the Full 114-Surah Quran pack.\n" +
                                "4. Turn off Wi-Fi and mobile data — chat locally with OFFLINE AI, read Quran, PDFs, Farming Guides, CV Templates, Dictionary, Calculator, Ledger, Notes & Reminders.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextSecondary),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "PAKISTAN AI SAATHI · v1.0",
                            style = MaterialTheme.typography.labelLarge.copy(color = SaathiEmerald, fontWeight = FontWeight.Bold),
                        )
                        Text(
                            "Developer: ASIF RAZA INDHER",
                            style = MaterialTheme.typography.labelMedium.copy(color = SaathiBrass),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = SaathiEmerald,
            ),
        )
    }
}
