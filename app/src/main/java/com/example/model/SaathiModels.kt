package com.example.model

enum class SaathiTab(val labelEn: String, val labelUr: String) {
    CHAT("AI Saathi", "اے آئی ساتھی"),
    QURAN("Quran", "قرآن"),
    LIBRARY("Library", "لائبریری"),
    TOOLS("Tools", "ٹولز"),
    OFFLINE("Offline", "آف لائن"),
}

enum class AiMode(val label: String, val description: String) {
    AUTO("Auto", "Online Gemini when connected, Offline LiteRT-LM when offline"),
    OFFLINE("Offline AI", "Run strictly on-device using your local .litertlm model"),
    ONLINE("Online AI", "Use cloud Gemini AI when internet is connected"),
}

enum class ActiveEngine(val badge: String) {
    ONLINE_GEMINI("ONLINE AI"),
    OFFLINE_LITERT("OFFLINE AI"),
    SYSTEM("SYSTEM"),
}

enum class LibrarySubTab(val label: String) {
    BOOKS("Books & PDFs"),
    FARMING("Farming"),
    CV("CV & Letters"),
    DICTIONARY("Dictionary"),
}

enum class ToolsSubTab(val label: String) {
    CALCULATOR("Calculator"),
    LEDGER("Ledger"),
    NOTES("Notes & Alerts"),
}

enum class LocalModelState {
    IDLE,
    LOADING,
    READY,
    GENERATING,
    ERROR,
}

data class DeviceSpecs(
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val isLowRamDevice: Boolean = false,
    val totalStorageMb: Long = 0L,
    val freeStorageMb: Long = 0L,
    val deviceLabel: String = "",
    val supportedAbis: String = "",
) {
    val totalRamGb: Double get() = totalRamMb / 1024.0
    val freeStorageGb: Double get() = freeStorageMb / 1024.0
    val recommendedTier: String
        get() = when {
            totalRamMb < 4800L -> "Compact 0.5B–1B (Q4 / INT4) — ideal for 4GB RAM"
            totalRamMb < 7200L -> "Balanced 1B–2B (INT4) — ideal for 6GB RAM"
            else -> "Standard 2B–4B (INT4) — smooth on 8GB+ RAM"
        }
}

data class ModelPreset(
    val id: String,
    val name: String,
    val fileName: String,
    val sizeLabel: String,
    val approxSizeBytes: Long,
    val minRamMb: Long,
    val summary: String,
    val recommendedFor: String,
    val downloadUrl: String,
    val requiresManualUrlNote: String = "",
)

data class DownloadProgress(
    val id: String,
    val label: String,
    val bytesRead: Long,
    val totalBytes: Long,
    val isRunning: Boolean,
    val error: String? = null,
) {
    val fraction: Float
        get() = if (totalBytes > 0L) (bytesRead.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else -1f
}

data class QuranAyah(
    val numberInSurah: Int,
    val arabic: String,
    val urdu: String,
    val english: String,
)

data class QuranSurah(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val revelationType: String,
    val ayahs: List<QuranAyah>,
    val isFromFullPack: Boolean = false,
)

data class FarmingGuide(
    val id: String,
    val cropName: String,
    val urduName: String,
    val season: String,
    val soilType: String,
    val sowingWindow: String,
    val irrigationPlan: String,
    val fertilizerPlan: String,
    val pestControl: String,
    val harvestTips: String,
)

data class EduBook(
    val id: String,
    val title: String,
    val urduTitle: String,
    val subject: String,
    val level: String,
    val sections: List<Pair<String, String>>,
)

data class CvTemplate(
    val id: String,
    val title: String,
    val category: String,
    val fields: List<String>,
    val bodyTemplate: String,
)

data class DictEntry(
    val english: String,
    val urdu: String,
    val pronunciation: String,
    val category: String,
    val exampleEn: String,
)

data class UnitConversionItem(
    val label: String,
    val value: String,
)

data class SaathiBannerMessage(
    val text: String,
    val isError: Boolean = false,
)

object CuratedModelPresets {
    val presets: List<ModelPreset> = listOf(
        ModelPreset(
            id = "qwen25_1_5b",
            name = "Qwen 2.5 1.5B Instruct (INT4)",
            fileName = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            sizeLabel = "~1.6 GB",
            approxSizeBytes = 1_650_000_000L,
            minRamMb = 3600L,
            summary = "Strong multilingual reasoning including English and Urdu basics. Best all-rounder for 4GB–6GB Android phones.",
            recommendedFor = "4GB+ RAM",
            downloadUrl = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
        ),
        ModelPreset(
            id = "gemma3_1b",
            name = "Gemma 3 1B IT (INT4)",
            fileName = "Gemma3-1B-IT_multi-prefill-seq_q4_ekv4096.litertlm",
            sizeLabel = "~555 MB",
            approxSizeBytes = 582_000_000L,
            minRamMb = 3200L,
            summary = "Ultra-lightweight model tuned for fast on-device Q&A, study notes, and summarization on 4GB RAM devices.",
            recommendedFor = "4GB RAM (Fastest)",
            downloadUrl = "",
            requiresManualUrlNote = "Gemma 3 requires accepting Google's license on Hugging Face first. Download the .litertlm file in your browser and use 'Import Local .litertlm', or paste your direct URL below.",
        ),
        ModelPreset(
            id = "llama32_1b",
            name = "Llama 3.2 1B Instruct (INT4)",
            fileName = "Llama-3.2-1B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            sizeLabel = "~1.2 GB",
            approxSizeBytes = 1_280_000_000L,
            minRamMb = 3600L,
            summary = "Compact English assistant for explanations, drafting, and offline brainstorming.",
            recommendedFor = "4GB–6GB RAM",
            downloadUrl = "",
            requiresManualUrlNote = "Llama 3.2 requires accepting Meta's license. Import the downloaded .litertlm file or paste a direct HTTPS link below.",
        ),
        ModelPreset(
            id = "smollm2_360m",
            name = "SmolLM2 360M / Custom .litertlm",
            fileName = "custom_model.litertlm",
            sizeLabel = "250 MB–2 GB",
            approxSizeBytes = 350_000_000L,
            minRamMb = 2500L,
            summary = "Bring any quantized .litertlm model package from storage or a direct HTTPS mirror for older phones.",
            recommendedFor = "Low RAM / Custom",
            downloadUrl = "",
            requiresManualUrlNote = "Use 'Import Local .litertlm' or paste any direct .litertlm HTTPS download URL.",
        ),
    )
}
