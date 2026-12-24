package com.example.core.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Offline Android TextToSpeech controller for reading laws, judgments, books,
 * Constitution articles, and legal drafts aloud in English, Bengali, or Hindi.
 */
class LegalAudioReader(context: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val appContext = context.applicationContext

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeItemId = MutableStateFlow<String?>(null)
    val activeItemId: StateFlow<String?> = _activeItemId.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var pendingRequest: Triple<String, String, AppLanguage>? = null

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    tts?.setSpeechRate(_speechRate.value)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId?.endsWith("_last") == true) {
                                _isSpeaking.value = false
                                _activeItemId.value = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _activeItemId.value = null
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            _activeItemId.value = null
                        }
                    })
                    pendingRequest?.let { (id, text, lang) ->
                        pendingRequest = null
                        speakInternal(id, text, lang)
                    }
                } else {
                    _statusMessage.value = "Text-to-Speech engine unavailable on this device."
                }
            }
        }.onFailure {
            _statusMessage.value = "Audio reader could not start on this device."
        }
    }

    fun togglePlay(itemId: String, text: String, language: AppLanguage) {
        if (_isSpeaking.value && _activeItemId.value == itemId) {
            stop()
            return
        }
        play(itemId, text, language)
    }

    fun play(itemId: String, text: String, language: AppLanguage) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        _statusMessage.value = null
        if (!isInitialized) {
            pendingRequest = Triple(itemId, cleanText, language)
            _activeItemId.value = itemId
            _statusMessage.value = "Starting audio reader..."
            return
        }
        speakInternal(itemId, cleanText, language)
    }

    private fun speakInternal(itemId: String, text: String, language: AppLanguage) {
        val engine = tts ?: return
        val localeCandidates = when (language) {
            AppLanguage.BANGLA -> listOf(Locale("bn", "IN"), Locale("bn", "BD"), Locale("bn"))
            AppLanguage.HINDI -> listOf(Locale("hi", "IN"), Locale("hi"))
            AppLanguage.ENGLISH -> listOf(Locale("en", "IN"), Locale.ENGLISH, Locale.US)
        }

        var selectedLocale: Locale? = null
        for (loc in localeCandidates) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                selectedLocale = loc
                break
            }
        }
        if (selectedLocale == null) {
            _statusMessage.value =
                "${language.displayName} offline voice pack is not installed on this device. Install it in Android Settings → Text-to-speech."
            _isSpeaking.value = false
            _activeItemId.value = null
            return
        }

        engine.stop()
        engine.setSpeechRate(_speechRate.value)

        val chunks = splitIntoChunks(text, maxLength = (TextToSpeech.getMaxSpeechInputLength() - 100).coerceIn(500, 3200))
        _activeItemId.value = itemId
        _isSpeaking.value = true

        val sessionKey = UUID.randomUUID().toString().take(6)
        chunks.forEachIndexed { index, chunk ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val suffix = if (index == chunks.lastIndex) "_last" else "_$index"
            val uttId = "${itemId}_${sessionKey}$suffix"
            val params = Bundle()
            engine.speak(chunk, mode, params, uttId)
        }
    }

    fun cycleSpeed(): Float {
        val next = when (_speechRate.value) {
            0.85f -> 1.0f
            1.0f -> 1.25f
            1.25f -> 1.5f
            else -> 0.85f
        }
        _speechRate.value = next
        tts?.setSpeechRate(next)
        return next
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun stop() {
        pendingRequest = null
        runCatching { tts?.stop() }
        _isSpeaking.value = false
        _activeItemId.value = null
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        isInitialized = false
    }

    companion object {
        fun splitIntoChunks(text: String, maxLength: Int = 2500): List<String> {
            val normalized = text.replace(Regex("\\s+"), " ").trim()
            if (normalized.length <= maxLength) return listOf(normalized)

            val result = mutableListOf<String>()
            var remaining = normalized
            while (remaining.length > maxLength) {
                val window = remaining.substring(0, maxLength)
                val cut = maxOf(
                    window.lastIndexOf('।'),
                    window.lastIndexOf('.'),
                    window.lastIndexOf(';'),
                    window.lastIndexOf(' '),
                ).let { if (it > maxLength / 2) it + 1 else maxLength }
                result.add(remaining.substring(0, cut).trim())
                remaining = remaining.substring(cut).trim()
            }
            if (remaining.isNotEmpty()) result.add(remaining)
            return result
        }
    }
}

@Composable
fun rememberLegalAudioReader(): LegalAudioReader {
    val context = LocalContext.current
    val reader = remember { LegalAudioReader(context) }
    DisposableEffect(reader) {
        onDispose { reader.shutdown() }
    }
    return reader
}
