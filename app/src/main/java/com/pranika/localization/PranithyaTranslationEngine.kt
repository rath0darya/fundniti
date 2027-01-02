package com.pranika

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Isolated, on-device UI translation service.
 * Only strings explicitly passed through uiText() are translated. Financial
 * records, database values, calculations and user-entered fields are untouched.
 * The Telugu model can be downloaded over any available internet connection once and then runs offline.
 */
internal object PranithyaTranslationEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val translatorMutex = Mutex()
    private val requested = ConcurrentHashMap.newKeySet<String>()
    private val translations = mutableStateMapOf<String, String>()

    @Volatile private var appContext: Context? = null
    private var translator: Translator? = null
    @Volatile private var modelDownloadFailed = false

    var status by mutableStateOf("Offline translation is not prepared.")
        private set

    fun initialize(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /** Returns cached text immediately and translates missing UI strings asynchronously. */
    fun text(source: String, targetLanguage: String): String {
        if (targetLanguage != "te" || source.isBlank()) return source
        translations[source]?.let { return it }

        if (appContext == null || modelDownloadFailed) return source
        if (requested.add(source)) {
            if (status == "Offline translation is not prepared." ||
                status == "Telugu model download failed. Check your internet connection and retry.") {
                status = "Preparing Telugu offline translation…"
            }
            scope.launch {
                try {
                    val client = getTranslator()
                    val translated = client.translate(source).awaitResult()
                    withContext(Dispatchers.Main.immediate) {
                        translations[source] = translated
                        status = "Telugu offline translation is ready."
                    }
                } catch (_: Exception) {
                    requested.remove(source)
                    modelDownloadFailed = true
                    withContext(Dispatchers.Main.immediate) {
                        status = "Telugu model download failed. Check your internet connection and retry."
                    }
                }
            }
        }
        return source
    }

    fun retryModelDownload() {
        modelDownloadFailed = false
        status = "Preparing Telugu offline translation…"
        requested.clear()
    }

    /** Exposes a real failed state when the background model task cannot complete. */
    suspend fun reportBackgroundDownloadFailure() {
        modelDownloadFailed = true
        withContext(Dispatchers.Main.immediate) {
            status = "Telugu model download failed. Check your internet connection; retrying in background."
        }
    }

    /** Called by the persistent WorkManager job; the model transfer remains owned by ML Kit. */
    suspend fun prepareModelInBackground() {
        modelDownloadFailed = false
        withContext(Dispatchers.Main.immediate) {
            status = "Downloading Telugu language model…"
        }
        getTranslator()
    }

    private suspend fun getTranslator(): Translator = translatorMutex.withLock {
        translator?.let { return@withLock it }

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.TELUGU)
            .build()
        val candidate = Translation.getClient(options)
        try {
            withContext(Dispatchers.Main.immediate) {
                status = "Downloading Telugu language model…"
            }
            val anyNetwork = DownloadConditions.Builder().build()
            candidate.downloadModelIfNeeded(anyNetwork).awaitResult()
            translator = candidate
            withContext(Dispatchers.Main.immediate) {
                status = "Telugu offline translation is ready."
            }
            candidate
        } catch (error: Exception) {
            candidate.close()
            throw error
        }
    }

    private suspend fun <T> Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                if (continuation.isActive) continuation.resume(result)
            }
            addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
            addOnCanceledListener { continuation.cancel() }
        }
}
