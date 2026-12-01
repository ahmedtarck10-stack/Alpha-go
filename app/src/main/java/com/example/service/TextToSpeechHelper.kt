package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TextToSpeechHelper(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentSpokenText = MutableStateFlow("")
    val currentSpokenText: StateFlow<String> = _currentSpokenText.asStateFlow()

    private val _spokenRange = MutableStateFlow(IntRange.EMPTY)
    val spokenRange: StateFlow<IntRange> = _spokenRange.asStateFlow()

    private val _currentWord = MutableStateFlow("")
    val currentWord: StateFlow<String> = _currentWord.asStateFlow()

    private val _currentPhrase = MutableStateFlow("")
    val currentPhrase: StateFlow<String> = _currentPhrase.asStateFlow()

    @Volatile
    private var activeUtteranceId: String? = null

    @Volatile
    private var activeCleanedText: String = ""

    @Volatile
    private var receivedNativeRangeCallback = false

    private var currentDoneCallback: (() -> Unit)? = null

    private val fallbackProgressRunnable = object : Runnable {
        override fun run() {
            if (!_isSpeaking.value || receivedNativeRangeCallback) return
            val text = activeCleanedText
            if (text.isEmpty()) return

            val currentEnd = (_spokenRange.value.last + 1).coerceAtLeast(0)
            if (currentEnd >= text.length) return

            // Advance one word forward at natural speech cadence (~14 chars/sec -> ~240ms per word)
            var wordStart = currentEnd
            while (wordStart < text.length && text[wordStart].isWhitespace()) {
                wordStart++
            }
            if (wordStart >= text.length) return
            var wordEnd = wordStart
            while (wordEnd < text.length && !text[wordEnd].isWhitespace()) {
                wordEnd++
            }
            updateSpokenProgress(text, wordStart, wordEnd)

            val wordLen = (wordEnd - wordStart).coerceIn(1, 16)
            val nextDelayMs = (wordLen * 62L + 75L).coerceIn(160L, 650L)
            mainHandler.postDelayed(this, nextDelayMs)
        }
    }

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val arabicLocale = Locale.forLanguageTag("ar-EG")
                    val result = tts?.setLanguage(arabicLocale)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.language = Locale.getDefault()
                    }
                    try {
                        tts?.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                    } catch (_: Exception) {}

                    val preferredPitch = selectPreferredCharacterVoice(isEnglish = false)
                    // Hiro Hamada ("هيرو حمادة") energetic 13yo Egyptian boy cadence (~225 Hz F0)
                    tts?.setPitch(preferredPitch)
                    tts?.setSpeechRate(1.08f)
                    isInitialized = true

                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            if (utteranceId != null && utteranceId == activeUtteranceId) {
                                _isSpeaking.value = true
                                receivedNativeRangeCallback = false
                                // Start fallback word cursor in case OEM engine doesn't dispatch onRangeStart
                                mainHandler.postDelayed(fallbackProgressRunnable, 220L)
                            }
                        }

                        override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                            if (utteranceId == activeUtteranceId) {
                                receivedNativeRangeCallback = true
                                mainHandler.removeCallbacks(fallbackProgressRunnable)
                                updateSpokenProgress(activeCleanedText, start, end)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.removeCallbacksAndMessages(null)
                            clearProgressState()
                            _isSpeaking.value = false
                            mainHandler.post {
                                val cb = currentDoneCallback
                                currentDoneCallback = null
                                cb?.invoke()
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.removeCallbacksAndMessages(null)
                            clearProgressState()
                            _isSpeaking.value = false
                            mainHandler.post {
                                val cb = currentDoneCallback
                                currentDoneCallback = null
                                cb?.invoke()
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.removeCallbacksAndMessages(null)
                            clearProgressState()
                            _isSpeaking.value = false
                            Log.w("TTS", "TTS error code: $errorCode")
                            mainHandler.post {
                                val cb = currentDoneCallback
                                currentDoneCallback = null
                                cb?.invoke()
                            }
                        }
                    })
                } else {
                    Log.e("TTS", "TextToSpeech init failed with status: $status")
                }
            }
        } catch (e: Exception) {
            Log.e("TTS", "TextToSpeech service unavailable: ${e.message}")
            tts = null
            isInitialized = false
        }
    }

    private fun isLikelyMaleVoice(voiceName: String): Boolean {
        val lower = voiceName.lowercase(Locale.ROOT)
        return lower.contains("male") && !lower.contains("female") ||
            lower.contains("ard") ||
            lower.contains("are") ||
            lower.contains("iom") ||
            lower.contains("iol") ||
            lower.contains("tpd") ||
            lower.contains("boy") ||
            lower.contains("youth")
    }

    /**
     * Selects a crisp youth/male voice aligned with Hiro Hamada's vocal timbre (~225 Hz median F0)
     * and returns the exact pitch multiplier needed (raising adult male ~125 Hz base to ~225 Hz,
     * or slightly grounding a female fallback voice).
     */
    private fun selectPreferredCharacterVoice(isEnglish: Boolean): Float {
        val engine = tts ?: return 1.28f
        return runCatching {
            val allVoices = engine.voices ?: return 1.28f
            val chosen = if (isEnglish) {
                allVoices
                    .filter { it.locale.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired }
                    .sortedWith(
                        compareByDescending<android.speech.tts.Voice> {
                            it.name.contains("boy", ignoreCase = true) ||
                                it.name.contains("youth", ignoreCase = true) ||
                                it.name.contains("iom", ignoreCase = true) ||
                                it.name.contains("iol", ignoreCase = true) ||
                                it.name.contains("tpd", ignoreCase = true)
                        }.thenByDescending {
                            isLikelyMaleVoice(it.name)
                        }.thenByDescending { it.quality }
                    )
                    .firstOrNull()
            } else {
                val arVoices = allVoices.filter {
                    it.locale.language.equals("ar", ignoreCase = true)
                }
                arVoices
                    .sortedWith(
                        compareByDescending<android.speech.tts.Voice> {
                            isLikelyMaleVoice(it.name)
                        }.thenByDescending {
                            it.locale.country.equals("EG", ignoreCase = true)
                        }.thenBy { it.isNetworkConnectionRequired }
                            .thenByDescending { it.quality }
                    )
                    .firstOrNull()
            }
            if (chosen != null) {
                engine.voice = chosen
                if (isLikelyMaleVoice(chosen.name)) 1.32f else 0.96f
            } else {
                1.28f
            }
        }.getOrDefault(1.28f)
    }

    private fun updateSpokenProgress(text: String, start: Int, end: Int) {
        if (text.isEmpty()) return
        val safeStart = start.coerceIn(0, text.length - 1)
        val safeEnd = end.coerceIn(safeStart + 1, text.length)
        _spokenRange.value = safeStart until safeEnd
        _currentWord.value = text.substring(safeStart, safeEnd).trim()
        _currentPhrase.value = extractPhraseAt(text, safeStart)
    }

    private fun clearProgressState() {
        activeUtteranceId = null
        activeCleanedText = ""
        receivedNativeRangeCallback = false
        _currentSpokenText.value = ""
        _spokenRange.value = IntRange.EMPTY
        _currentWord.value = ""
        _currentPhrase.value = ""
    }

    fun speak(text: String, languageCode: String? = null, onDoneCallback: (() -> Unit)? = null) {
        if (!isInitialized || tts == null) {
            mainHandler.postDelayed({
                if (isInitialized && tts != null) {
                    speak(text, languageCode, onDoneCallback)
                } else {
                    onDoneCallback?.invoke()
                }
            }, 600)
            return
        }
        stop()

        currentDoneCallback = onDoneCallback

        val maxAllowed = runCatching {
            (TextToSpeech.getMaxSpeechInputLength() - 100).coerceIn(1000, 3800)
        }.getOrDefault(3800)

        // Strip hidden thinking/audio control tokens and markdown symbols for smooth natural speech
        val cleaned = text
            .replace(Regex("(?is)<thought>.*?</thought>"), " ")
            .replace(Regex("(?is)<thinking>.*?</thinking>"), " ")
            .replace(Regex("<\\|[^|>]*\\|>"), " ")
            .replace(Regex("(?i)\\[(audio_token|audio|thought|thinking|hidden_token)\\]"), " ")
            .replace(Regex("[*#_`~>\\[\\]()]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxAllowed)

        if (cleaned.isBlank()) {
            mainHandler.post { onDoneCallback?.invoke() }
            return
        }

        val isEnglish = when {
            languageCode?.startsWith("en", ignoreCase = true) == true -> true
            languageCode?.startsWith("ar", ignoreCase = true) == true -> false
            else -> {
                val arabicChars = cleaned.count { it in '\u0600'..'\u06FF' }
                val latinChars = cleaned.count { it in 'a'..'z' || it in 'A'..'Z' }
                latinChars > arabicChars
            }
        }

        try {
            if (isEnglish) {
                tts?.language = Locale.ENGLISH
                val pitch = selectPreferredCharacterVoice(isEnglish = true)
                tts?.setPitch(pitch)
                tts?.setSpeechRate(1.08f)
            } else {
                val arResult = tts?.setLanguage(Locale.forLanguageTag("ar-EG"))
                if (arResult == TextToSpeech.LANG_MISSING_DATA || arResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.forLanguageTag("ar")
                }
                val pitch = selectPreferredCharacterVoice(isEnglish = false)
                tts?.setPitch(pitch)
                tts?.setSpeechRate(1.08f)
            }
        } catch (e: Exception) {
            Log.w("TTS", "Error setting language", e)
        }

        val utteranceId = "ramses_speech_${System.currentTimeMillis()}"
        activeUtteranceId = utteranceId
        activeCleanedText = cleaned
        receivedNativeRangeCallback = false
        _currentSpokenText.value = cleaned
        _currentPhrase.value = extractPhraseAt(cleaned, 0)
        _spokenRange.value = IntRange.EMPTY
        _currentWord.value = cleaned.substringBefore(' ').trim()

        _isSpeaking.value = true
        val speakStatus = runCatching {
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (speakStatus == TextToSpeech.ERROR) {
            clearProgressState()
            _isSpeaking.value = false
            val cb = currentDoneCallback
            currentDoneCallback = null
            mainHandler.post { cb?.invoke() }
            return
        }

        val initialDelayMs = maxOf(8_000L, cleaned.length * 120L + 4000L).coerceAtMost(120_000L)
        scheduleWatchdogCheck(initialDelayMs)
    }

    private fun scheduleWatchdogCheck(delayMs: Long) {
        mainHandler.postDelayed({
            if (!_isSpeaking.value) return@postDelayed
            if (runCatching { tts?.isSpeaking == true }.getOrDefault(false)) {
                scheduleWatchdogCheck(2000L)
            } else {
                clearProgressState()
                _isSpeaking.value = false
                val cb = currentDoneCallback
                currentDoneCallback = null
                cb?.invoke()
            }
        }, delayMs)
    }

    fun stop() {
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        clearProgressState()
        _isSpeaking.value = false
        currentDoneCallback = null
    }

    fun shutdown() {
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        clearProgressState()
        _isSpeaking.value = false
        currentDoneCallback = null
    }

    companion object {
        private val PHRASE_DELIMITERS = charArrayOf('.', '،', '؛', '!', '؟', '?', '\n', ':')

        fun extractPhraseAt(text: String, index: Int): String {
            if (text.isBlank()) return ""
            val clamped = index.coerceIn(0, text.length - 1)
            var start = clamped
            while (start > 0 && text[start - 1] !in PHRASE_DELIMITERS) {
                start--
            }
            var end = clamped
            while (end < text.length && text[end] !in PHRASE_DELIMITERS) {
                end++
            }
            if (end < text.length && (text[end] == '؟' || text[end] == '?' || text[end] == '!')) {
                end++
            }
            return text.substring(start, end).trim()
        }
    }
}
