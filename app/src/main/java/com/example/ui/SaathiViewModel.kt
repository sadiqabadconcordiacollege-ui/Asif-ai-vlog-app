package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.OfflineLiteRtService
import com.example.ai.OnlineGeminiService
import com.example.data.CalcHistoryEntity
import com.example.data.ChatMessageEntity
import com.example.data.ChatSessionEntity
import com.example.data.CustomWordEntity
import com.example.data.LedgerEntryEntity
import com.example.data.LibraryFileEntity
import com.example.data.LocalModelEntity
import com.example.data.NoteEntity
import com.example.data.QuranBookmarkEntity
import com.example.data.ReminderEntity
import com.example.data.SaathiDatabase
import com.example.data.SaathiRepository
import com.example.data.content.QuranPreloadedData
import com.example.media.DeviceSpecsInspector
import com.example.media.ModelDownloadManager
import com.example.media.NetworkMonitor
import com.example.media.QuranDownloader
import com.example.model.ActiveEngine
import com.example.model.AiMode
import com.example.model.DeviceSpecs
import com.example.model.DownloadProgress
import com.example.model.LocalModelState
import com.example.model.ModelPreset
import com.example.model.QuranSurah
import com.example.model.SaathiBannerMessage
import com.example.model.SaathiTab
import com.example.util.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SaathiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SaathiDatabase.getInstance(application)
    private val repo = SaathiRepository(db)
    private val networkMonitor = NetworkMonitor(application)
    private val onlineGemini = OnlineGeminiService()
    private val offlineLiteRt = OfflineLiteRtService(application)
    private val modelManager = ModelDownloadManager(application)
    private val quranDownloader = QuranDownloader(application)

    // Navigation
    private val _selectedTab = MutableStateFlow(SaathiTab.CHAT)
    val selectedTab: StateFlow<SaathiTab> = _selectedTab.asStateFlow()

    // Connectivity & preferences
    val networkOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val preferences: StateFlow<Map<String, String>> = repo.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val aiMode: StateFlow<AiMode> = preferences
        .map { SaathiRepository.parseAiMode(it[SaathiRepository.PREF_AI_MODE]) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AiMode.AUTO)

    val forceOffline: StateFlow<Boolean> = preferences
        .map { it[SaathiRepository.PREF_FORCE_OFFLINE] == "true" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val urduRtlUi: StateFlow<Boolean> = preferences
        .map { it[SaathiRepository.PREF_URDU_RTL_UI] == "true" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val preferGpu: StateFlow<Boolean> = preferences
        .map { it[SaathiRepository.PREF_PREFER_GPU] == "true" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val quranFontSp: StateFlow<Float> = preferences
        .map { it[SaathiRepository.PREF_QURAN_FONT_SP]?.toFloatOrNull()?.coerceIn(20f, 38f) ?: 26f }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 26f)

    // Device specs
    private val _deviceSpecs = MutableStateFlow(DeviceSpecsInspector.inspect(application))
    val deviceSpecs: StateFlow<DeviceSpecs> = _deviceSpecs.asStateFlow()

    // Local LiteRT-LM status
    val localModelState: StateFlow<LocalModelState> = offlineLiteRt.state
    val localModelStatus: StateFlow<String> = offlineLiteRt.statusMessage
    val loadedModelName: StateFlow<String?> = offlineLiteRt.loadedModelName
    val localBackendLabel: StateFlow<String> = offlineLiteRt.backendLabel

    val localModels: StateFlow<List<LocalModelEntity>> = repo.localModels
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Chat state
    val sessions: StateFlow<List<ChatSessionEntity>> = repo.sessions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.observeMessages(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _streamingEngine = MutableStateFlow<ActiveEngine>(ActiveEngine.ONLINE_GEMINI)
    val streamingEngine: StateFlow<ActiveEngine> = _streamingEngine.asStateFlow()

    private var generationJob: Job? = null
    private var downloadJob: Job? = null

    // Banner / snackbar feedback
    private val _banner = MutableStateFlow<SaathiBannerMessage?>(null)
    val banner: StateFlow<SaathiBannerMessage?> = _banner.asStateFlow()

    // Download state
    private val _downloadProgress = MutableStateFlow<DownloadProgress?>(null)
    val downloadProgress: StateFlow<DownloadProgress?> = _downloadProgress.asStateFlow()

    // Quran state
    private val _quranSurahs = MutableStateFlow<List<QuranSurah>>(QuranPreloadedData.surahs)
    val quranSurahs: StateFlow<List<QuranSurah>> = _quranSurahs.asStateFlow()

    private val _fullQuranInstalled = MutableStateFlow(quranDownloader.isFullPackInstalled())
    val fullQuranInstalled: StateFlow<Boolean> = _fullQuranInstalled.asStateFlow()

    private val _fullQuranSizeBytes = MutableStateFlow(quranDownloader.fullPackSizeBytes())
    val fullQuranSizeBytes: StateFlow<Long> = _fullQuranSizeBytes.asStateFlow()

    private val _quranDownloadStatus = MutableStateFlow<String?>(null)
    val quranDownloadStatus: StateFlow<String?> = _quranDownloadStatus.asStateFlow()

    val quranBookmarks: StateFlow<List<QuranBookmarkEntity>> = repo.quranBookmarks
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Library / Tools Room streams
    val libraryFiles: StateFlow<List<LibraryFileEntity>> = repo.libraryFiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val notes: StateFlow<List<NoteEntity>> = repo.notes
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = repo.reminders
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val ledgerEntries: StateFlow<List<LedgerEntryEntity>> = repo.ledgerEntries
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val calcHistory: StateFlow<List<CalcHistoryEntity>> = repo.calcHistory
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val customWords: StateFlow<List<CustomWordEntity>> = repo.customWords
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            // Ensure at least one chat session exists for instant offline opening.
            val savedId = repo.getPref(SaathiRepository.PREF_ACTIVE_SESSION_ID)?.toLongOrNull()
            if (savedId != null) {
                _activeSessionId.value = savedId
            } else {
                val created = repo.createSession("Daily Saathi Chat")
                repo.setPref(SaathiRepository.PREF_ACTIVE_SESSION_ID, created.toString())
                _activeSessionId.value = created
            }

            // Load downloaded full Quran pack if already installed locally.
            if (quranDownloader.isFullPackInstalled()) {
                quranDownloader.loadFullPack()?.let { loaded ->
                    if (loaded.size >= 114) {
                        _quranSurahs.value = loaded
                    }
                }
            }
        }
    }

    fun selectTab(tab: SaathiTab) {
        _selectedTab.value = tab
    }

    fun clearBanner() {
        _banner.value = null
    }

    private fun postBanner(text: String, isError: Boolean = false) {
        _banner.value = SaathiBannerMessage(text, isError)
    }

    fun refreshDeviceSpecs() {
        networkMonitor.refresh()
        _deviceSpecs.value = DeviceSpecsInspector.inspect(getApplication())
        _fullQuranInstalled.value = quranDownloader.isFullPackInstalled()
        _fullQuranSizeBytes.value = quranDownloader.fullPackSizeBytes()
    }

    // Preferences
    fun setAiMode(mode: AiMode) {
        viewModelScope.launch {
            repo.setPref(SaathiRepository.PREF_AI_MODE, mode.name)
            postBanner("AI mode set to ${mode.label}")
        }
    }

    fun setForceOffline(enabled: Boolean) {
        viewModelScope.launch {
            repo.setPref(SaathiRepository.PREF_FORCE_OFFLINE, enabled.toString())
            postBanner(if (enabled) "Force Offline Mode enabled — zero network requests." else "Online detection resumed.")
        }
    }

    fun setUrduRtlUi(enabled: Boolean) {
        viewModelScope.launch {
            repo.setPref(SaathiRepository.PREF_URDU_RTL_UI, enabled.toString())
        }
    }

    fun setPreferGpu(enabled: Boolean) {
        viewModelScope.launch {
            repo.setPref(SaathiRepository.PREF_PREFER_GPU, enabled.toString())
        }
    }

    fun setQuranFontSp(size: Float) {
        viewModelScope.launch {
            repo.setPref(SaathiRepository.PREF_QURAN_FONT_SP, size.coerceIn(20f, 38f).toString())
        }
    }

    // Effective connectivity
    fun isEffectivelyOnline(): Boolean = networkOnline.value && !forceOffline.value

    // Sessions
    fun startNewSession() {
        viewModelScope.launch {
            stopGeneration()
            val id = repo.createSession("New Chat")
            _activeSessionId.value = id
            repo.setPref(SaathiRepository.PREF_ACTIVE_SESSION_ID, id.toString())
            offlineLiteRt.resetConversation()
        }
    }

    fun selectSession(sessionId: Long) {
        viewModelScope.launch {
            stopGeneration()
            _activeSessionId.value = sessionId
            repo.setPref(SaathiRepository.PREF_ACTIVE_SESSION_ID, sessionId.toString())
            offlineLiteRt.resetConversation()
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repo.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                val remaining = sessions.value.firstOrNull { it.id != sessionId }
                val nextId = remaining?.id ?: repo.createSession("Daily Saathi Chat")
                _activeSessionId.value = nextId
                repo.setPref(SaathiRepository.PREF_ACTIVE_SESSION_ID, nextId.toString())
            }
        }
    }

    fun clearActiveChat() {
        viewModelScope.launch {
            val id = _activeSessionId.value ?: return@launch
            repo.clearSessionMessages(id)
            offlineLiteRt.resetConversation()
            postBanner("Chat cleared locally.")
        }
    }

    // Dual-engine AI send message
    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isGenerating.value) return

        generationJob = viewModelScope.launch {
            val sessionId = _activeSessionId.value ?: repo.createSession("Daily Saathi Chat").also {
                _activeSessionId.value = it
                repo.setPref(SaathiRepository.PREF_ACTIVE_SESSION_ID, it.toString())
            }

            val existing = repo.getMessages(sessionId)
            if (existing.isEmpty()) {
                repo.updateSessionTitle(sessionId, prompt)
            }
            repo.addMessage(sessionId, role = "user", content = prompt, engineBadge = "")

            val online = isEffectivelyOnline()
            val mode = aiMode.value

            val useOnline = when (mode) {
                AiMode.ONLINE -> true
                AiMode.OFFLINE -> false
                AiMode.AUTO -> online
            }

            if (useOnline) {
                if (!online) {
                    val reason = if (forceOffline.value) {
                        "Force Offline Mode is ON. Switch to Auto/Offline AI in the Offline tab to chat locally."
                    } else {
                        "No internet connection detected. Online AI cannot run while offline — switch to Offline AI or connect Wi-Fi/mobile data."
                    }
                    repo.addMessage(sessionId, "assistant", reason, ActiveEngine.SYSTEM.badge)
                    return@launch
                }

                val onlineOk = runOnlineStream(sessionId, existing, prompt)
                if (!onlineOk && mode == AiMode.AUTO) {
                    // Online failed — try real offline LiteRT-LM automatically if a model is ready/present.
                    val hasLocal = ensureActiveModelLoadedForFallback()
                    if (hasLocal) {
                        postBanner("Online AI unavailable — switched to OFFLINE AI.", isError = false)
                        runOfflineStream(sessionId, prompt)
                    } else {
                        repo.addMessage(
                            sessionId,
                            "assistant",
                            "Online AI could not complete this request right now. To answer while offline or when online AI is unavailable, download or import a .litertlm model in the Offline tab.",
                            ActiveEngine.SYSTEM.badge,
                        )
                    }
                }
            } else {
                val ready = ensureActiveModelLoadedForFallback()
                if (!ready) {
                    repo.addMessage(
                        sessionId,
                        "assistant",
                        "No on-device .litertlm AI model is downloaded or loaded yet.\n\nOpen the Offline tab to:\n• Download Qwen 2.5 1.5B (~1.6 GB), or\n• Import any local .litertlm model file (e.g., Gemma 3 1B or Llama 3.2 1B).\n\nAll non-AI tools (Quran, Books/PDFs, Farming Guides, CV Templates, Dictionary, Calculator, Ledger, Notes & Reminders) already work 100% offline.",
                        ActiveEngine.SYSTEM.badge,
                    )
                    return@launch
                }
                runOfflineStream(sessionId, prompt)
            }
        }
    }

    private suspend fun runOnlineStream(
        sessionId: Long,
        history: List<ChatMessageEntity>,
        prompt: String,
    ): Boolean {
        _isGenerating.value = true
        _streamingEngine.value = ActiveEngine.ONLINE_GEMINI
        _streamingText.value = ""
        val builder = StringBuilder()
        var modelUsed = ""

        return try {
            onlineGemini.streamReply(history, prompt).collect { chunk ->
                modelUsed = chunk.modelUsed
                builder.append(chunk.textDelta)
                _streamingText.value = builder.toString()
            }
            val finalText = builder.toString().trim()
            if (finalText.isNotEmpty()) {
                repo.addMessage(
                    sessionId = sessionId,
                    role = "assistant",
                    content = finalText,
                    engineBadge = ActiveEngine.ONLINE_GEMINI.badge,
                    modelLabel = modelUsed,
                )
                true
            } else {
                false
            }
        } catch (e: CancellationException) {
            val partial = builder.toString().trim()
            if (partial.isNotEmpty()) {
                repo.addMessage(sessionId, "assistant", partial, ActiveEngine.ONLINE_GEMINI.badge, modelUsed)
            }
            throw e
        } catch (t: Throwable) {
            postBanner("Online AI error: ${t.message ?: "Request failed"}", isError = true)
            false
        } finally {
            _isGenerating.value = false
            _streamingText.value = ""
        }
    }

    private suspend fun runOfflineStream(
        sessionId: Long,
        prompt: String,
    ) {
        _isGenerating.value = true
        _streamingEngine.value = ActiveEngine.OFFLINE_LITERT
        _streamingText.value = ""
        val builder = StringBuilder()
        val label = loadedModelName.value ?: "LiteRT-LM"

        try {
            offlineLiteRt.generateStream(prompt).collect { chunk ->
                builder.append(chunk)
                _streamingText.value = builder.toString()
            }
            val finalText = builder.toString().trim()
            if (finalText.isNotEmpty()) {
                repo.addMessage(
                    sessionId = sessionId,
                    role = "assistant",
                    content = finalText,
                    engineBadge = ActiveEngine.OFFLINE_LITERT.badge,
                    modelLabel = "$label (${localBackendLabel.value})",
                )
            } else {
                repo.addMessage(
                    sessionId,
                    "assistant",
                    "The offline model returned an empty reply. Try rephrasing or resetting the chat context.",
                    ActiveEngine.SYSTEM.badge,
                )
            }
        } catch (e: CancellationException) {
            val partial = builder.toString().trim()
            if (partial.isNotEmpty()) {
                repo.addMessage(sessionId, "assistant", partial, ActiveEngine.OFFLINE_LITERT.badge, label)
            }
            throw e
        } catch (t: Throwable) {
            repo.addMessage(
                sessionId,
                "assistant",
                "Offline AI error: ${t.message ?: "Native inference failed"}. Check available RAM or try a smaller .litertlm model.",
                ActiveEngine.SYSTEM.badge,
            )
        } finally {
            _isGenerating.value = false
            _streamingText.value = ""
        }
    }

    private suspend fun ensureActiveModelLoadedForFallback(): Boolean {
        if (offlineLiteRt.isReady) return true
        val active = repo.getActiveLocalModel() ?: localModels.value.firstOrNull() ?: return false
        val result = offlineLiteRt.loadModel(
            modelPath = active.absolutePath,
            displayName = active.name,
            preferGpu = preferGpu.value,
        )
        return result.isSuccess
    }

    fun stopGeneration() {
        offlineLiteRt.cancelGeneration()
        generationJob?.cancel()
        generationJob = null
        _isGenerating.value = false
        _streamingText.value = ""
    }

    // Local LiteRT-LM Model Management
    fun downloadPresetModel(preset: ModelPreset, overrideUrl: String = "") {
        val url = overrideUrl.trim().ifBlank { preset.downloadUrl }
        if (url.isBlank()) {
            postBanner(preset.requiresManualUrlNote.ifBlank { "Enter a direct https:// URL or import a local .litertlm file." }, isError = true)
            return
        }
        startModelDownload(
            id = preset.id,
            name = preset.name,
            url = url,
            fileName = preset.fileName,
        )
    }

    fun downloadCustomModelUrl(name: String, url: String) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://")) {
            postBanner("Please enter a valid https:// link to a .litertlm model file.", isError = true)
            return
        }
        val cleanName = name.trim().ifBlank { "Custom Offline Model" }
        val fileName = cleanUrl.substringAfterLast('/').substringBefore('?').ifBlank { "custom_model.litertlm" }
        startModelDownload(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            url = cleanUrl,
            fileName = fileName,
        )
    }

    private fun startModelDownload(id: String, name: String, url: String, fileName: String) {
        if (!isEffectivelyOnline()) {
            postBanner("Connect to Wi-Fi/mobile data (and disable Force Offline Mode) to download a model.", isError = true)
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _downloadProgress.value = DownloadProgress(id = id, label = name, bytesRead = 0L, totalBytes = -1L, isRunning = true)
            val result = modelManager.downloadModel(id, name, url, fileName) { read, total ->
                _downloadProgress.value = DownloadProgress(id = id, label = name, bytesRead = read, totalBytes = total, isRunning = true)
            }
            result.fold(
                onSuccess = { entity ->
                    repo.saveLocalModel(entity, makeActive = true)
                    _downloadProgress.value = null
                    refreshDeviceSpecs()
                    postBanner("Downloaded $name (${DeviceSpecsInspector.formatBytes(entity.sizeBytes)}). Tap Load to run offline!")
                    loadLocalModel(entity)
                },
                onFailure = { err ->
                    _downloadProgress.value = DownloadProgress(id = id, label = name, bytesRead = 0L, totalBytes = 0L, isRunning = false, error = err.message)
                    postBanner(err.message ?: "Model download failed.", isError = true)
                },
            )
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _downloadProgress.value = null
        postBanner("Download cancelled.")
    }

    fun importLocalModel(uri: Uri) {
        viewModelScope.launch {
            _downloadProgress.value = DownloadProgress("import", "Importing local .litertlm...", 0L, -1L, true)
            val result = modelManager.importModelFromUri(uri)
            _downloadProgress.value = null
            result.fold(
                onSuccess = { entity ->
                    repo.saveLocalModel(entity, makeActive = true)
                    refreshDeviceSpecs()
                    postBanner("Imported ${entity.name}. Initializing offline engine...")
                    loadLocalModel(entity)
                },
                onFailure = { err ->
                    postBanner(err.message ?: "Failed to import model.", isError = true)
                },
            )
        }
    }

    fun loadLocalModel(model: LocalModelEntity) {
        viewModelScope.launch {
            repo.setActiveLocalModel(model.id)
            val res = offlineLiteRt.loadModel(model.absolutePath, model.name, preferGpu.value)
            res.fold(
                onSuccess = { postBanner("${model.name} is ready for 100% offline AI!") },
                onFailure = { err -> postBanner(err.message ?: "Failed to initialize model.", isError = true) },
            )
        }
    }

    fun unloadLocalModel() {
        viewModelScope.launch {
            offlineLiteRt.unloadModel()
            postBanner("Offline model unloaded from RAM.")
        }
    }

    fun deleteLocalModel(model: LocalModelEntity) {
        viewModelScope.launch {
            if (loadedModelName.value == model.name) {
                offlineLiteRt.unloadModel()
            }
            repo.deleteLocalModel(model)
            refreshDeviceSpecs()
            postBanner("Deleted ${model.name} and freed storage.")
        }
    }

    // Quran actions
    fun toggleQuranBookmark(surah: QuranSurah, ayahNum: Int, arabic: String, urdu: String, isBookmarked: Boolean) {
        viewModelScope.launch {
            repo.toggleQuranBookmark(surah.number, surah.nameEnglish, ayahNum, arabic, urdu, isBookmarked)
        }
    }

    fun downloadFullQuran() {
        if (!isEffectivelyOnline()) {
            postBanner("Internet required once to download the full 114-Surah Quran offline bundle.", isError = true)
            return
        }
        if (_quranDownloadStatus.value != null) return
        viewModelScope.launch {
            _quranDownloadStatus.value = "Starting full Quran download..."
            val result = quranDownloader.downloadFullPack { status ->
                _quranDownloadStatus.value = status
            }
            _quranDownloadStatus.value = null
            result.fold(
                onSuccess = { surahs ->
                    _quranSurahs.value = surahs
                    _fullQuranInstalled.value = true
                    _fullQuranSizeBytes.value = quranDownloader.fullPackSizeBytes()
                    refreshDeviceSpecs()
                    postBanner("Full 114-Surah Quran saved offline (Arabic + Urdu + English).")
                },
                onFailure = { err ->
                    postBanner("Quran download failed: ${err.message}", isError = true)
                },
            )
        }
    }

    fun deleteFullQuranPack() {
        quranDownloader.deleteFullPack()
        _quranSurahs.value = QuranPreloadedData.surahs
        _fullQuranInstalled.value = false
        _fullQuranSizeBytes.value = 0L
        refreshDeviceSpecs()
        postBanner("Removed full Quran pack. Core daily Surahs remain offline.")
    }

    // Library PDF/TXT actions
    fun importLibraryDocument(uri: Uri) {
        viewModelScope.launch {
            val result = modelManager.importLibraryFile(uri)
            result.fold(
                onSuccess = { file ->
                    repo.addLibraryFile(file)
                    refreshDeviceSpecs()
                    postBanner("Saved '${file.displayName}' for offline reading.")
                },
                onFailure = { err ->
                    postBanner(err.message ?: "Failed to import file.", isError = true)
                },
            )
        }
    }

    fun deleteLibraryDocument(file: LibraryFileEntity) {
        viewModelScope.launch {
            repo.deleteLibraryFile(file)
            refreshDeviceSpecs()
            postBanner("Deleted '${file.displayName}'.")
        }
    }

    // Dictionary custom words
    fun addCustomWord(english: String, urdu: String, note: String) {
        if (english.isBlank() || urdu.isBlank()) return
        viewModelScope.launch {
            repo.addCustomWord(english, urdu, note)
            postBanner("Saved '$english' to offline dictionary.")
        }
    }

    fun deleteCustomWord(id: Long) {
        viewModelScope.launch { repo.deleteCustomWord(id) }
    }

    // Notes
    fun saveNote(id: Long = 0L, title: String, body: String, tag: String = "General", isPinned: Boolean = false) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repo.saveNote(NoteEntity(id = id, title = title.trim().ifBlank { "Untitled Note" }, body = body.trim(), tag = tag, isPinned = isPinned))
            postBanner("Note saved locally.")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repo.deleteNote(id) }
    }

    // Reminders
    fun addReminder(title: String, details: String, triggerAtMillis: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val id = repo.saveReminder(ReminderEntity(title = title.trim(), details = details.trim(), triggerAtMillis = triggerAtMillis))
            ReminderScheduler.schedule(getApplication(), id, title.trim(), details.trim(), triggerAtMillis)
            postBanner("Reminder scheduled offline.")
        }
    }

    fun toggleReminderDone(item: ReminderEntity) {
        viewModelScope.launch {
            val newDone = !item.isDone
            repo.setReminderDone(item.id, newDone)
            if (newDone) ReminderScheduler.cancel(getApplication(), item.id)
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), id)
            repo.deleteReminder(id)
        }
    }

    // Ledger
    fun addLedgerEntry(title: String, category: String, amount: Double, isIncome: Boolean, note: String) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            repo.saveLedgerEntry(
                LedgerEntryEntity(
                    title = title.trim(),
                    category = category.trim().ifBlank { "General" },
                    amountPkr = amount,
                    isIncome = isIncome,
                    note = note.trim(),
                ),
            )
            postBanner("Entry recorded in offline Roznamcha.")
        }
    }

    fun deleteLedgerEntry(id: Long) {
        viewModelScope.launch { repo.deleteLedgerEntry(id) }
    }

    // Calc history
    fun recordCalculation(expression: String, result: String) {
        viewModelScope.launch { repo.addCalcHistory(expression, result) }
    }

    fun clearCalcHistory() {
        viewModelScope.launch { repo.clearCalcHistory() }
    }

    override fun onCleared() {
        networkMonitor.unregister()
        generationJob?.cancel()
        downloadJob?.cancel()
        offlineLiteRt.release()
        super.onCleared()
    }
}
