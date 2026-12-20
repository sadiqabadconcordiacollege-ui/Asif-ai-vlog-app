package com.example.media

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.LibraryFileEntity
import com.example.data.LocalModelEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class ModelDownloadManager(context: Context) {

    private val appContext = context.applicationContext
    val modelsDir: File = File(appContext.filesDir, "models").apply { mkdirs() }
    val libraryDir: File = File(appContext.filesDir, "library").apply { mkdirs() }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadModel(
        id: String,
        displayName: String,
        url: String,
        suggestedFileName: String,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
    ): Result<LocalModelEntity> = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Please provide a valid https:// direct download URL."))
        }

        val safeName = sanitizeFileName(
            suggestedFileName.ifBlank { cleanUrl.substringAfterLast('/').substringBefore('?') },
        ).let { if (it.endsWith(".litertlm", ignoreCase = true)) it else "$it.litertlm" }

        val targetFile = File(modelsDir, safeName)
        val tmpFile = File(modelsDir, "$safeName.part")

        try {
            val request = Request.Builder()
                .url(cleanUrl)
                .header("User-Agent", "PakistanAISaathi-Android/1.0")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val hint = when (response.code) {
                        401, 403 -> " (Server requires license acceptance or login — download in browser & use Import Local .litertlm)"
                        404 -> " (File URL not found)"
                        else -> ""
                    }
                    return@withContext Result.failure(
                        IllegalStateException("Download failed: HTTP ${response.code}$hint"),
                    )
                }

                val body = response.body ?: return@withContext Result.failure(
                    IllegalStateException("Empty download stream"),
                )
                val total = body.contentLength()
                var bytesRead = 0L
                val buffer = ByteArray(64 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        var lastReport = 0L
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count == -1) break
                            output.write(buffer, 0, count)
                            bytesRead += count
                            val now = System.currentTimeMillis()
                            if (now - lastReport >= 150L || (total > 0L && bytesRead == total)) {
                                lastReport = now
                                onProgress(bytesRead, total)
                            }
                        }
                        output.flush()
                    }
                }

                if (bytesRead < 1024L * 1024L) {
                    tmpFile.delete()
                    return@withContext Result.failure(
                        IllegalStateException("Downloaded file is too small (${DeviceSpecsInspector.formatBytes(bytesRead)}) to be a valid .litertlm model."),
                    )
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tmpFile.renameTo(targetFile)) {
                    tmpFile.copyTo(targetFile, overwrite = true)
                    tmpFile.delete()
                }

                Result.success(
                    LocalModelEntity(
                        id = id,
                        name = displayName,
                        fileName = targetFile.name,
                        absolutePath = targetFile.absolutePath,
                        sizeBytes = targetFile.length(),
                        isActive = true,
                    ),
                )
            }
        } catch (e: CancellationException) {
            tmpFile.delete()
            throw e
        } catch (t: Throwable) {
            tmpFile.delete()
            Result.failure(t)
        }
    }

    suspend fun importModelFromUri(uri: Uri): Result<LocalModelEntity> = withContext(Dispatchers.IO) {
        try {
            val rawName = queryDisplayName(uri) ?: "imported_model_${System.currentTimeMillis()}.litertlm"
            val safeName = sanitizeFileName(rawName)
            val target = File(modelsDir, safeName)
            var bytes = 0L
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        bytes += read
                    }
                    output.flush()
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file."))

            if (bytes < 1024L * 1024L) {
                target.delete()
                return@withContext Result.failure(IllegalStateException("Selected file is too small to be a .litertlm model."))
            }

            Result.success(
                LocalModelEntity(
                    id = "local_${System.currentTimeMillis()}",
                    name = safeName.removeSuffix(".litertlm").removeSuffix(".bin").replace('_', ' '),
                    fileName = safeName,
                    absolutePath = target.absolutePath,
                    sizeBytes = target.length(),
                    isActive = true,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun importLibraryFile(uri: Uri): Result<LibraryFileEntity> = withContext(Dispatchers.IO) {
        try {
            val rawName = queryDisplayName(uri) ?: "document_${System.currentTimeMillis()}.pdf"
            val safeName = sanitizeFileName(rawName)
            val target = File(libraryDir, "${System.currentTimeMillis()}_$safeName")
            val mime = appContext.contentResolver.getType(uri) ?: if (safeName.endsWith(".pdf", true)) {
                "application/pdf"
            } else {
                "text/plain"
            }

            var bytes = 0L
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        bytes += read
                    }
                    output.flush()
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to open selected document."))

            Result.success(
                LibraryFileEntity(
                    displayName = rawName,
                    absolutePath = target.absolutePath,
                    mimeType = mime,
                    sizeBytes = bytes,
                ),
            )
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80).ifBlank { "file_${System.currentTimeMillis()}" }
}
