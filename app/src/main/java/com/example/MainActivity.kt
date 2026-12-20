package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.LocalModelState
import com.example.model.SaathiTab
import com.example.ui.SaathiViewModel
import com.example.ui.components.SaathiTopBar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.PakistanSaathiTheme
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiSurface
import com.example.ui.theme.SaathiTextMuted

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            PakistanSaathiTheme {
                PakistanSaathiApp()
            }
        }
    }
}

private fun SaathiTab.icon(): ImageVector = when (this) {
    SaathiTab.CHAT -> Icons.Filled.AutoAwesome
    SaathiTab.QURAN -> Icons.Filled.Mosque
    SaathiTab.LIBRARY -> Icons.Filled.MenuBook
    SaathiTab.TOOLS -> Icons.Filled.Calculate
    SaathiTab.OFFLINE -> Icons.Filled.CloudOff
}

@Composable
private fun PakistanSaathiApp(vm: SaathiViewModel = viewModel()) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val networkOnline by vm.networkOnline.collectAsStateWithLifecycle()
    val forceOffline by vm.forceOffline.collectAsStateWithLifecycle()
    val urduRtlUi by vm.urduRtlUi.collectAsStateWithLifecycle()
    val preferGpu by vm.preferGpu.collectAsStateWithLifecycle()
    val aiMode by vm.aiMode.collectAsStateWithLifecycle()
    val quranFontSp by vm.quranFontSp.collectAsStateWithLifecycle()

    val deviceSpecs by vm.deviceSpecs.collectAsStateWithLifecycle()
    val localModels by vm.localModels.collectAsStateWithLifecycle()
    val localModelState by vm.localModelState.collectAsStateWithLifecycle()
    val localModelStatus by vm.localModelStatus.collectAsStateWithLifecycle()
    val loadedModelName by vm.loadedModelName.collectAsStateWithLifecycle()
    val downloadProgress by vm.downloadProgress.collectAsStateWithLifecycle()

    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val activeSessionId by vm.activeSessionId.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val isGenerating by vm.isGenerating.collectAsStateWithLifecycle()
    val streamingText by vm.streamingText.collectAsStateWithLifecycle()
    val streamingEngine by vm.streamingEngine.collectAsStateWithLifecycle()

    val quranSurahs by vm.quranSurahs.collectAsStateWithLifecycle()
    val quranBookmarks by vm.quranBookmarks.collectAsStateWithLifecycle()
    val fullQuranInstalled by vm.fullQuranInstalled.collectAsStateWithLifecycle()
    val fullQuranSizeBytes by vm.fullQuranSizeBytes.collectAsStateWithLifecycle()
    val quranDownloadStatus by vm.quranDownloadStatus.collectAsStateWithLifecycle()

    val libraryFiles by vm.libraryFiles.collectAsStateWithLifecycle()
    val customWords by vm.customWords.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val ledgerEntries by vm.ledgerEntries.collectAsStateWithLifecycle()
    val calcHistory by vm.calcHistory.collectAsStateWithLifecycle()

    val banner by vm.banner.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(banner) {
        banner?.let {
            snackbarHostState.showSnackbar(it.text)
            vm.clearBanner()
        }
    }

    if (selectedTab != SaathiTab.CHAT) {
        BackHandler { vm.selectTab(SaathiTab.CHAT) }
    }

    val effectiveOnline = networkOnline && !forceOffline
    val hasLocalModel = localModels.isNotEmpty() || localModelState == LocalModelState.READY

    CompositionLocalProvider(
        LocalLayoutDirection provides if (urduRtlUi) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = SaathiEmeraldContainer,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = SaathiSurface) {
                            SaathiTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = {
                                        Icon(tab.icon(), contentDescription = tab.labelEn)
                                    },
                                    label = {
                                        Text(
                                            text = if (urduRtlUi) tab.labelUr else tab.labelEn,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SaathiEmerald,
                                        selectedTextColor = SaathiEmerald,
                                        indicatorColor = SaathiEmeraldContainer,
                                        unselectedIconColor = SaathiTextMuted,
                                        unselectedTextColor = SaathiTextMuted,
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = SaathiSurface) {
                            SaathiTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = { Icon(tab.icon(), contentDescription = tab.labelEn) },
                                    label = { Text(if (urduRtlUi) tab.labelUr else tab.labelEn) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = SaathiEmerald,
                                        selectedTextColor = SaathiEmerald,
                                        indicatorColor = SaathiEmeraldContainer,
                                        unselectedIconColor = SaathiTextMuted,
                                        unselectedTextColor = SaathiTextMuted,
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        SaathiTopBar(
                            isOnline = networkOnline,
                            forceOffline = forceOffline,
                            localModelLoaded = localModelState == LocalModelState.READY,
                            onStatusClick = { vm.selectTab(SaathiTab.OFFLINE) },
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (selectedTab) {
                                SaathiTab.CHAT -> ChatScreen(
                                    messages = messages,
                                    sessions = sessions,
                                    activeSessionId = activeSessionId,
                                    aiMode = aiMode,
                                    effectiveOnline = effectiveOnline,
                                    hasLocalModel = hasLocalModel,
                                    localModelName = loadedModelName,
                                    isGenerating = isGenerating,
                                    streamingText = streamingText,
                                    streamingEngine = streamingEngine,
                                    onSelectAiMode = vm::setAiMode,
                                    onSendPrompt = vm::sendMessage,
                                    onStopGeneration = vm::stopGeneration,
                                    onNewSession = vm::startNewSession,
                                    onSelectSession = vm::selectSession,
                                    onDeleteSession = vm::deleteSession,
                                    onSaveToNote = { title, body -> vm.saveNote(0L, title, body, "AI", false) },
                                    onOpenOfflineTab = { vm.selectTab(SaathiTab.OFFLINE) },
                                )
                                SaathiTab.QURAN -> QuranScreen(
                                    surahs = quranSurahs,
                                    bookmarks = quranBookmarks,
                                    fontSizeSp = quranFontSp,
                                    fullPackInstalled = fullQuranInstalled,
                                    downloadStatus = quranDownloadStatus,
                                    onFontSizeChange = vm::setQuranFontSp,
                                    onToggleBookmark = vm::toggleQuranBookmark,
                                    onDownloadFullQuran = vm::downloadFullQuran,
                                )
                                SaathiTab.LIBRARY -> LibraryScreen(
                                    libraryFiles = libraryFiles,
                                    customWords = customWords,
                                    onImportDocument = vm::importLibraryDocument,
                                    onDeleteDocument = vm::deleteLibraryDocument,
                                    onAddCustomWord = vm::addCustomWord,
                                    onDeleteCustomWord = vm::deleteCustomWord,
                                )
                                SaathiTab.TOOLS -> ToolsScreen(
                                    calcHistory = calcHistory,
                                    ledgerEntries = ledgerEntries,
                                    notes = notes,
                                    reminders = reminders,
                                    onRecordCalc = vm::recordCalculation,
                                    onClearCalcHistory = vm::clearCalcHistory,
                                    onAddLedgerEntry = vm::addLedgerEntry,
                                    onDeleteLedgerEntry = vm::deleteLedgerEntry,
                                    onSaveNote = vm::saveNote,
                                    onDeleteNote = vm::deleteNote,
                                    onAddReminder = vm::addReminder,
                                    onToggleReminderDone = vm::toggleReminderDone,
                                    onDeleteReminder = vm::deleteReminder,
                                )
                                SaathiTab.OFFLINE -> OfflineScreen(
                                    deviceSpecs = deviceSpecs,
                                    localModels = localModels,
                                    localModelState = localModelState,
                                    localModelStatus = localModelStatus,
                                    loadedModelName = loadedModelName,
                                    downloadProgress = downloadProgress,
                                    fullQuranInstalled = fullQuranInstalled,
                                    fullQuranSizeBytes = fullQuranSizeBytes,
                                    quranDownloadStatus = quranDownloadStatus,
                                    forceOffline = forceOffline,
                                    urduRtlUi = urduRtlUi,
                                    preferGpu = preferGpu,
                                    onRefreshSpecs = vm::refreshDeviceSpecs,
                                    onDownloadPreset = { vm.downloadPresetModel(it) },
                                    onDownloadCustomUrl = vm::downloadCustomModelUrl,
                                    onCancelDownload = vm::cancelDownload,
                                    onImportLocalModel = vm::importLocalModel,
                                    onLoadModel = vm::loadLocalModel,
                                    onUnloadModel = vm::unloadLocalModel,
                                    onDeleteModel = vm::deleteLocalModel,
                                    onDownloadFullQuran = vm::downloadFullQuran,
                                    onDeleteFullQuran = vm::deleteFullQuranPack,
                                    onSetForceOffline = vm::setForceOffline,
                                    onSetUrduRtlUi = vm::setUrduRtlUi,
                                    onSetPreferGpu = vm::setPreferGpu,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
