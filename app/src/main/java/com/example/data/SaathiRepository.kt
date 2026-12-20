package com.example.data

import com.example.model.AiMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class SaathiRepository(private val db: SaathiDatabase) {

    // Chats
    val sessions: Flow<List<ChatSessionEntity>> = db.chatDao().observeSessions()

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> =
        db.chatDao().observeMessages(sessionId)

    suspend fun getMessages(sessionId: Long): List<ChatMessageEntity> =
        db.chatDao().getMessages(sessionId)

    suspend fun createSession(title: String = "New Chat"): Long =
        db.chatDao().insertSession(ChatSessionEntity(title = title))

    suspend fun updateSessionTitle(id: Long, title: String) {
        val cleaned = title.replace("\n", " ").trim().take(42).ifBlank { "New Chat" }
        db.chatDao().updateSessionTitle(id, cleaned)
    }

    suspend fun addMessage(
        sessionId: Long,
        role: String,
        content: String,
        engineBadge: String,
        modelLabel: String = "",
    ): Long {
        db.chatDao().touchSession(sessionId)
        return db.chatDao().insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = role,
                content = content,
                engineBadge = engineBadge,
                modelLabel = modelLabel,
            ),
        )
    }

    suspend fun deleteSession(id: Long) = db.chatDao().deleteSession(id)

    suspend fun clearSessionMessages(sessionId: Long) = db.chatDao().clearSessionMessages(sessionId)

    // Notes
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeNotes()
    suspend fun saveNote(note: NoteEntity): Long = db.noteDao().upsertNote(note.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteNote(id: Long) = db.noteDao().deleteNote(id)

    // Reminders
    val reminders: Flow<List<ReminderEntity>> = db.reminderDao().observeReminders()
    suspend fun saveReminder(reminder: ReminderEntity): Long = db.reminderDao().upsertReminder(reminder)
    suspend fun setReminderDone(id: Long, done: Boolean) = db.reminderDao().setDone(id, done)
    suspend fun deleteReminder(id: Long) = db.reminderDao().deleteReminder(id)

    // Ledger
    val ledgerEntries: Flow<List<LedgerEntryEntity>> = db.ledgerDao().observeEntries()
    suspend fun saveLedgerEntry(entry: LedgerEntryEntity): Long = db.ledgerDao().upsertEntry(entry)
    suspend fun deleteLedgerEntry(id: Long) = db.ledgerDao().deleteEntry(id)

    // Calc history
    val calcHistory: Flow<List<CalcHistoryEntity>> = db.calcHistoryDao().observeHistory()
    suspend fun addCalcHistory(expr: String, result: String) {
        db.calcHistoryDao().insert(CalcHistoryEntity(expression = expr, result = result))
    }
    suspend fun clearCalcHistory() = db.calcHistoryDao().clear()

    // Quran bookmarks
    val quranBookmarks: Flow<List<QuranBookmarkEntity>> = db.quranBookmarkDao().observeBookmarks()
    suspend fun toggleQuranBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        arabicSnippet: String,
        urduSnippet: String,
        currentlyBookmarked: Boolean,
    ) {
        val id = "$surahNumber:$ayahNumber"
        if (currentlyBookmarked) {
            db.quranBookmarkDao().delete(id)
        } else {
            db.quranBookmarkDao().insert(
                QuranBookmarkEntity(
                    id = id,
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayahNumber,
                    arabicSnippet = arabicSnippet.take(120),
                    urduSnippet = urduSnippet.take(120),
                ),
            )
        }
    }

    // Custom dictionary words
    val customWords: Flow<List<CustomWordEntity>> = db.customWordDao().observeWords()
    suspend fun addCustomWord(english: String, urdu: String, note: String) {
        db.customWordDao().insert(CustomWordEntity(english = english.trim(), urdu = urdu.trim(), note = note.trim()))
    }
    suspend fun deleteCustomWord(id: Long) = db.customWordDao().delete(id)

    // Library files
    val libraryFiles: Flow<List<LibraryFileEntity>> = db.libraryFileDao().observeFiles()
    suspend fun addLibraryFile(file: LibraryFileEntity): Long = db.libraryFileDao().insert(file)
    suspend fun deleteLibraryFile(entity: LibraryFileEntity) {
        runCatching { File(entity.absolutePath).delete() }
        db.libraryFileDao().delete(entity.id)
    }

    // Local LiteRT-LM models
    val localModels: Flow<List<LocalModelEntity>> = db.localModelDao().observeModels()
    suspend fun getActiveLocalModel(): LocalModelEntity? = db.localModelDao().getActiveModel()
    suspend fun saveLocalModel(model: LocalModelEntity, makeActive: Boolean = true) {
        if (makeActive) {
            db.localModelDao().clearActiveFlags()
        }
        db.localModelDao().upsert(model.copy(isActive = makeActive))
    }
    suspend fun setActiveLocalModel(id: String) {
        db.localModelDao().clearActiveFlags()
        db.localModelDao().markActive(id)
    }
    suspend fun deleteLocalModel(model: LocalModelEntity) {
        runCatching { File(model.absolutePath).delete() }
        db.localModelDao().delete(model.id)
    }

    // Preferences
    val preferences: Flow<Map<String, String>> =
        db.preferenceDao().observeAll().map { list -> list.associate { it.key to it.value } }

    suspend fun setPref(key: String, value: String) =
        db.preferenceDao().set(AppPreferenceEntity(key = key, value = value))

    suspend fun getPref(key: String): String? = db.preferenceDao().getValue(key)

    companion object {
        const val PREF_AI_MODE = "ai_mode"
        const val PREF_FORCE_OFFLINE = "force_offline"
        const val PREF_URDU_RTL_UI = "urdu_rtl_ui"
        const val PREF_QURAN_FONT_SP = "quran_font_sp"
        const val PREF_PREFER_GPU = "prefer_gpu"
        const val PREF_ACTIVE_SESSION_ID = "active_session_id"

        fun parseAiMode(raw: String?): AiMode =
            AiMode.entries.firstOrNull { it.name == raw } ?: AiMode.AUTO
    }
}
