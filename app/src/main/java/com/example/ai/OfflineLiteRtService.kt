package com.example.ai

import android.content.Context
import com.example.model.LocalModelState
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors

/**
 * Real on-device LLM inference wrapper powered by LiteRT-LM (com.google.ai.edge.litertlm).
 * All engine lifecycle calls (initialize, sendMessageAsync, cancelProcess, close) are serialized
 * onto one dedicated background single-thread executor to satisfy native memory safety.
 */
class OfflineLiteRtService(context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, "litertlm_cache").apply { mkdirs() }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "saathi-litertlm-worker").apply { isDaemon = true }
    }
    private val llmDispatcher = executor.asCoroutineDispatcher()
    private val cleanupScope = CoroutineScope(SupervisorJob() + llmDispatcher)
    private val mutex = Mutex()

    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var activeModelPath: String? = null
    private var activeBackendLabel: String = "CPU"
    @Volatile private var ready: Boolean = false

    private val _state = MutableStateFlow(LocalModelState.IDLE)
    val state: StateFlow<LocalModelState> = _state.asStateFlow()

    private val _statusMessage = MutableStateFlow("No offline .litertlm model loaded yet.")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _loadedModelName = MutableStateFlow<String?>(null)
    val loadedModelName: StateFlow<String?> = _loadedModelName.asStateFlow()

    private val _backendLabel = MutableStateFlow("CPU")
    val backendLabel: StateFlow<String> = _backendLabel.asStateFlow()

    val isReady: Boolean get() = ready && engine != null && conversation != null

    suspend fun loadModel(
        modelPath: String,
        displayName: String,
        preferGpu: Boolean = false,
    ): Result<Unit> = withContext(llmDispatcher) {
        mutex.withLock {
            val file = File(modelPath)
            if (!file.exists() || file.length() < 1024L * 1024L) {
                ready = false
                _state.value = LocalModelState.ERROR
                val msg = "Model file missing or incomplete: ${file.name}"
                _statusMessage.value = msg
                return@withLock Result.failure(IllegalStateException(msg))
            }

            if (ready && activeModelPath == modelPath && engine != null && conversation != null) {
                _state.value = LocalModelState.READY
                return@withLock Result.success(Unit)
            }

            closeInternal()
            _state.value = LocalModelState.LOADING
            _statusMessage.value = "Initializing $displayName on device..."

            // Try GPU only if requested, then fall back cleanly to CPU.
            val backendsToTry = if (preferGpu) {
                listOf(Pair("GPU") { Backend.GPU() }, Pair("CPU") { Backend.CPU() })
            } else {
                listOf(Pair("CPU") { Backend.CPU() })
            }

            var lastError: Throwable? = null
            for ((label, provider) in backendsToTry) {
                var candidateEngine: Engine? = null
                try {
                    val config = EngineConfig(
                        modelPath = file.absolutePath,
                        backend = provider(),
                        cacheDir = cacheDir.absolutePath,
                    )
                    candidateEngine = Engine(config)
                    candidateEngine.initialize()

                    val conv = candidateEngine.createConversation(buildConversationConfig())
                    engine = candidateEngine
                    conversation = conv
                    activeModelPath = modelPath
                    activeBackendLabel = label
                    _backendLabel.value = label
                    _loadedModelName.value = displayName
                    ready = true
                    _state.value = LocalModelState.READY
                    _statusMessage.value = "$displayName ready offline ($label)."
                    return@withLock Result.success(Unit)
                } catch (e: CancellationException) {
                    throw e
                } catch (t: Throwable) {
                    lastError = t
                    // Do NOT call close() on an engine whose initialize() failed.
                    candidateEngine = null
                }
            }

            ready = false
            activeModelPath = null
            _loadedModelName.value = null
            _state.value = LocalModelState.ERROR
            val message = "Failed to load $displayName: ${lastError?.message ?: "Unknown native error"}"
            _statusMessage.value = message
            Result.failure(lastError ?: IllegalStateException(message))
        }
    }

    fun generateStream(prompt: String): Flow<String> = flow {
        val conv = mutex.withLock {
            if (!ready || conversation == null) {
                throw IllegalStateException("Offline model is not loaded. Download or import a .litertlm model in Offline tab.")
            }
            _state.value = LocalModelState.GENERATING
            _statusMessage.value = "Generating offline on $activeBackendLabel..."
            conversation!!
        }

        try {
            conv.sendMessageAsync(prompt).collect { message ->
                val chunk = message.toString()
                if (chunk.isNotEmpty()) {
                    emit(chunk)
                }
            }
        } catch (e: CancellationException) {
            runCatching { conv.cancelProcess() }
            throw e
        } finally {
            mutex.withLock {
                if (ready) {
                    _state.value = LocalModelState.READY
                    _statusMessage.value = "${_loadedModelName.value ?: "Model"} ready offline ($activeBackendLabel)."
                }
            }
        }
    }.flowOn(llmDispatcher)

    fun cancelGeneration() {
        cleanupScope.launch {
            runCatching { conversation?.cancelProcess() }
        }
    }

    suspend fun resetConversation() = withContext(llmDispatcher) {
        mutex.withLock {
            val eng = engine ?: return@withLock
            runCatching { conversation?.cancelProcess() }
            runCatching { conversation?.close() }
            conversation = null
            try {
                conversation = eng.createConversation(buildConversationConfig())
                ready = true
                _state.value = LocalModelState.READY
            } catch (t: Throwable) {
                ready = false
                _state.value = LocalModelState.ERROR
                _statusMessage.value = "Could not reset local chat context: ${t.message}"
            }
        }
    }

    suspend fun unloadModel() = withContext(llmDispatcher) {
        mutex.withLock {
            closeInternal()
            _state.value = LocalModelState.IDLE
            _statusMessage.value = "Offline model unloaded."
        }
    }

    fun release() {
        val job = cleanupScope.launch {
            mutex.withLock {
                closeInternal()
                _state.value = LocalModelState.IDLE
                _statusMessage.value = "Offline model released."
            }
        }
        job.invokeOnCompletion {
            cleanupScope.cancel()
            executor.shutdown()
        }
    }

    private fun closeInternal() {
        ready = false
        val conv = conversation
        conversation = null
        val eng = engine
        engine = null
        activeModelPath = null
        _loadedModelName.value = null
        if (conv != null) {
            runCatching { conv.cancelProcess() }
            runCatching { conv.close() }
        }
        if (eng != null) {
            runCatching { eng.close() }
        }
    }

    private fun buildConversationConfig(): ConversationConfig = ConversationConfig(
        systemInstruction = Contents.of(
            "You are Pakistan AI Saathi, a helpful offline personal AI assistant built by Asif Raza Indher. Answer clearly and concisely in English or Urdu to match the user.",
        ),
        samplerConfig = SamplerConfig(
            topK = 40,
            topP = 0.9,
            temperature = 0.7,
        ),
    )
}
