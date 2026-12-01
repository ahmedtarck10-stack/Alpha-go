package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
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
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()
    private var audioFocusRequest: AudioFocusRequest? = null
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isInitFailed = false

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

    private var pendingSpeak: Triple<String, String?, (() -> Unit)?>? = null
    private val pendingToken = Any()
    private val watchdogToken = Any()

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
                    applyArabicLanguageFallback()
                    try {
                        tts?.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                    } catch (_: Exception) {}

                    val preferredPitch = selectPreferredCharacterVoice(isEnglish = false)
                    tts?.setPitch(preferredPitch)
                    tts?.setSpeechRate(1.06f)
                    isInitialized = true
                    isInitFailed = false

                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            if (utteranceId != null && utteranceId == activeUtteranceId) {
                                _isSpeaking.value = true
                                receivedNativeRangeCallback = false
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
                            if (utteranceId != null && utteranceId != activeUtteranceId) return
                            mainHandler.removeCallbacks(fallbackProgressRunnable)
                            mainHandler.removeCallbacksAndMessages(watchdogToken)
                            abandonSpeechAudioFocus()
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
                            if (utteranceId != null && utteranceId != activeUtteranceId) return
                            mainHandler.removeCallbacks(fallbackProgressRunnable)
                            mainHandler.removeCallbacksAndMessages(watchdogToken)
                            abandonSpeechAudioFocus()
                            clearProgressState()
                            _isSpeaking.value = false
                            mainHandler.post {
                                val cb = currentDoneCallback
                                currentDoneCallback = null
                                cb?.invoke()
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (utteranceId != null && utteranceId != activeUtteranceId) return
                            mainHandler.removeCallbacks(fallbackProgressRunnable)
                            mainHandler.removeCallbacksAndMessages(watchdogToken)
                            abandonSpeechAudioFocus()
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

                    mainHandler.removeCallbacksAndMessages(pendingToken)
                    val queued = pendingSpeak
                    if (queued != null) {
                        pendingSpeak = null
                        mainHandler.post {
                            speak(queued.first, queued.second, queued.third)
                        }
                    }
                } else {
                    Log.e("TTS", "TextToSpeech init failed with status: $status")
                    isInitFailed = true
                    mainHandler.removeCallbacksAndMessages(pendingToken)
                    val queued = pendingSpeak
                    pendingSpeak = null
                    queued?.third?.let { cb -> mainHandler.post { cb.invoke() } }
                }
            }
        } catch (e: Exception) {
            Log.e("TTS", "TextToSpeech service unavailable: ${e.message}")
            tts = null
            isInitialized = false
            isInitFailed = true
        }
    }

    @Suppress("DEPRECATION")
    private fun requestSpeechAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAcceptsDelayedFocusGain(false)
                    .build()
                    .also { audioFocusRequest = it }
                am.requestAudioFocus(req)
            } else {
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun abandonSpeechAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                am.abandonAudioFocus(null)
            }
        }
    }

    fun isArabicVoiceAvailable(): Boolean {
        val engine = tts ?: return false
        if (!isInitialized || isInitFailed) return false
        val candidates = listOf(
            Locale.forLanguageTag("ar-EG"),
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar")
        )
        for (loc in candidates) {
            val res = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res >= TextToSpeech.LANG_AVAILABLE) return true
        }
        return runCatching {
            engine.voices?.any { voice ->
                voice.locale.language.equals("ar", ignoreCase = true) &&
                    voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
            } == true
        }.getOrDefault(false)
    }

    private fun applyArabicLanguageFallback(): Boolean {
        val engine = tts ?: return false
        val candidates = listOf(
            Locale.forLanguageTag("ar-EG"),
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar")
        )
        for (loc in candidates) {
            val res = runCatching { engine.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return true
            }
        }
        runCatching { engine.language = Locale.getDefault() }
        return false
    }

    private fun isLikelyMaleVoice(voiceName: String): Boolean {
        val lower = voiceName.lowercase(Locale.ROOT)
        return (lower.contains("male") && !lower.contains("female")) ||
            lower.contains("ard") ||
            lower.contains("are") ||
            lower.contains("iom") ||
            lower.contains("iol") ||
            lower.contains("tpd") ||
            lower.contains("boy") ||
            lower.contains("youth")
    }

    /**
     * Selects an installed voice (prioritizing local/offline voices so playback never silently
     * drops on disconnected/uninstalled network voices) and adjusts pitch for Hiro's teen cadence.
     */
    private fun selectPreferredCharacterVoice(isEnglish: Boolean): Float {
        val engine = tts ?: return 1.15f
        return runCatching {
            val allVoices = engine.voices ?: return 1.15f
            val installedVoices = allVoices.filter { voice ->
                val notInstalled = voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
                !notInstalled
            }
            val pool = installedVoices.ifEmpty { return 1.15f }

            val chosen = if (isEnglish) {
                pool
                    .filter { it.locale.language.equals("en", ignoreCase = true) }
                    .sortedWith(
                        compareBy<android.speech.tts.Voice> { it.isNetworkConnectionRequired }
                            .thenByDescending {
                                it.name.contains("boy", ignoreCase = true) ||
                                    it.name.contains("youth", ignoreCase = true) ||
                                    it.name.contains("iom", ignoreCase = true) ||
                                    it.name.contains("iol", ignoreCase = true) ||
                                    it.name.contains("tpd", ignoreCase = true)
                            }
                            .thenByDescending { isLikelyMaleVoice(it.name) }
                            .thenByDescending { it.quality }
                    )
                    .firstOrNull()
            } else {
                pool
                    .filter { it.locale.language.equals("ar", ignoreCase = true) }
                    .sortedWith(
                        compareBy<android.speech.tts.Voice> { it.isNetworkConnectionRequired }
                            .thenByDescending { isLikelyMaleVoice(it.name) }
                            .thenByDescending { it.locale.country.equals("EG", ignoreCase = true) }
                            .thenByDescending { it.quality }
                    )
                    .firstOrNull()
            }

            if (chosen != null) {
                val res = engine.setVoice(chosen)
                if (res == TextToSpeech.SUCCESS) {
                    if (isLikelyMaleVoice(chosen.name)) 1.24f else 0.98f
                } else {
                    1.15f
                }
            } else {
                1.15f
            }
        }.getOrDefault(1.15f)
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
        if (isInitFailed || tts == null) {
            mainHandler.post { onDoneCallback?.invoke() }
            return
        }
        if (!isInitialized) {
            mainHandler.removeCallbacksAndMessages(pendingToken)
            pendingSpeak = Triple(text, languageCode, onDoneCallback)
            mainHandler.postDelayed({
                val queued = pendingSpeak
                if (queued != null && isInitialized && tts != null) {
                    pendingSpeak = null
                    speak(queued.first, queued.second, queued.third)
                } else if (queued != null && (!isInitialized || tts == null)) {
                    pendingSpeak = null
                    queued.third?.invoke()
                }
            }, pendingToken, 4000L)
            return
        }
        mainHandler.removeCallbacksAndMessages(pendingToken)
        pendingSpeak = null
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
                tts?.setSpeechRate(1.06f)
            } else {
                applyArabicLanguageFallback()
                val pitch = selectPreferredCharacterVoice(isEnglish = false)
                tts?.setPitch(pitch)
                tts?.setSpeechRate(1.06f)
            }
        } catch (e: Exception) {
            Log.w("TTS", "Error setting language", e)
        }

        requestSpeechAudioFocus()

        val utteranceId = "ramses_speech_${System.currentTimeMillis()}"
        activeUtteranceId = utteranceId
        activeCleanedText = cleaned
        receivedNativeRangeCallback = false
        _currentSpokenText.value = cleaned
        _currentPhrase.value = extractPhraseAt(cleaned, 0)
        _spokenRange.value = IntRange.EMPTY
        _currentWord.value = cleaned.substringBefore(' ').trim()

        val speechParams = Bundle().apply {
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        _isSpeaking.value = true
        val speakStatus = runCatching {
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, speechParams, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (speakStatus == TextToSpeech.ERROR) {
            abandonSpeechAudioFocus()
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
                abandonSpeechAudioFocus()
                clearProgressState()
                _isSpeaking.value = false
                val cb = currentDoneCallback
                currentDoneCallback = null
                cb?.invoke()
            }
        }, watchdogToken, delayMs)
    }

    fun stop() {
        mainHandler.removeCallbacksAndMessages(pendingToken)
        pendingSpeak = null
        mainHandler.removeCallbacks(fallbackProgressRunnable)
        mainHandler.removeCallbacksAndMessages(watchdogToken)
        runCatching { tts?.stop() }
        abandonSpeechAudioFocus()
        clearProgressState()
        _isSpeaking.value = false
        currentDoneCallback = null
    }

    fun shutdown() {
        pendingSpeak = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        abandonSpeechAudioFocus()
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
