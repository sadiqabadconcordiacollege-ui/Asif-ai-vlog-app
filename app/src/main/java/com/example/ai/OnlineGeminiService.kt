package com.example.ai

import com.example.data.ChatMessageEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class OnlineGeminiService {

    companion object {
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val SYSTEM_INSTRUCTION = content("system") {
            text(
                """
                You are Pakistan AI Saathi — a helpful, respectful, accurate personal AI assistant created by Asif Raza Indher for users in Pakistan and worldwide.
                - Respond clearly in the user's language (Urdu in Nastaliq/Arabic script when asked in Urdu, Roman Urdu when asked in Roman Urdu, or English).
                - Help with education, math, science, English/Urdu grammar, Pakistan Studies, farming & agriculture, small business accounting, CV/application writing, Islamic knowledge (always respectful and careful), and daily productivity.
                - Never fabricate citations, Quranic verses, or live real-time prices if you are uncertain; state clearly when a fact should be verified.
                - Keep formatting clean and mobile-friendly without unnecessary fluff.
                """.trimIndent(),
            )
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                temperature = 0.6f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = SYSTEM_INSTRUCTION,
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                temperature = 0.6f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = SYSTEM_INSTRUCTION,
        )
    }

    data class StreamChunk(
        val textDelta: String,
        val modelUsed: String,
    )

    fun streamReply(
        history: List<ChatMessageEntity>,
        prompt: String,
    ): Flow<StreamChunk> = flow {
        val contents = buildContentHistory(history, prompt)
        try {
            var emittedAny = false
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryModel.generateContentStream(contents).collect { response ->
                    val chunk = response.text
                    if (!chunk.isNullOrEmpty()) {
                        emittedAny = true
                        emit(StreamChunk(textDelta = chunk, modelUsed = PRIMARY_MODEL))
                    }
                }
            }
            if (!emittedAny) {
                error("Empty response from primary online model.")
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                // Retry once on fallback model
                streamFromFallback(contents).collect { emit(it) }
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (isTransient(e)) {
                streamFromFallback(contents).collect { emit(it) }
            } else {
                throw e
            }
        }
    }

    private fun streamFromFallback(contents: List<Content>): Flow<StreamChunk> = flow {
        withTimeout(FALLBACK_TIMEOUT_MS) {
            fallbackModel.generateContentStream(contents).collect { response ->
                val chunk = response.text
                if (!chunk.isNullOrEmpty()) {
                    emit(StreamChunk(textDelta = chunk, modelUsed = FALLBACK_MODEL))
                }
            }
        }
    }

    private fun buildContentHistory(
        history: List<ChatMessageEntity>,
        latestPrompt: String,
    ): List<Content> {
        val trimmed = history
            .filter { it.role == "user" || it.role == "assistant" }
            .filter { it.content.isNotBlank() }
            .takeLast(12)
        val contents = mutableListOf<Content>()
        for (msg in trimmed) {
            val role = if (msg.role == "assistant") "model" else "user"
            contents.add(content(role) { text(msg.content) })
        }
        contents.add(content("user") { text(latestPrompt) })
        return contents
    }

    private fun isTransient(t: Throwable): Boolean {
        if (t is TimeoutCancellationException || t is RequestTimeoutException || t is QuotaExceededException) {
            return true
        }
        if (t is ServerException) {
            val msg = t.message.orEmpty()
            return msg.contains("429") || msg.contains("503") || msg.contains("504") ||
                msg.contains("UNAVAILABLE", ignoreCase = true) ||
                msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true)
        }
        val msg = t.message.orEmpty()
        return msg.contains("timeout", ignoreCase = true) ||
            msg.contains("503") ||
            msg.contains("429")
    }
}
