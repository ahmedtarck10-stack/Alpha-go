package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Plays extracted Egyptian-Arabic voice lines of Hiro Hamada ("هيرو حمادة" / Big Hero 6)
 * from lightweight bundled AAC clips (`res/raw/hiro_*.m4a`) with real-time word/phrase
 * cursor updates so the 3D character's mouth animates seamlessly in sync.
 */
class HiroVoiceAudioHelper(context: Context) {

    enum class HiroClip(
        val rawResId: Int,
        val transcriptAr: String,
        val durationMs: Long
    ) {
        WELCOME(
            rawResId = R.raw.hiro_welcome,
            transcriptAr = "أهلاً شباب، أنتم منورين بجد",
            durationMs = 2150L
        ),
        NAME(
            rawResId = R.raw.hiro_name,
            transcriptAr = "هيرو، هيرو حمادة",
            durationMs = 2450L
        ),
        ROBOT(
            rawResId = R.raw.hiro_robot,
            transcriptAr = "معايا روبوت عملته في البيت",
            durationMs = 2400L
        ),
        TRY(
            rawResId = R.raw.hiro_try,
            transcriptAr = "ممكن أجرب؟",
            durationMs = 920L
        )
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()
    private var audioFocusRequest: AudioFocusRequest? = null
    private var mediaPlayer: MediaPlayer? = null
    private var tapClipIndex = 0

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPhrase = MutableStateFlow("")
    val currentPhrase: StateFlow<String> = _currentPhrase.asStateFlow()

    private val _currentWord = MutableStateFlow("")
    val currentWord: StateFlow<String> = _currentWord.asStateFlow()

    private fun isRobolectric(): Boolean {
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true) ||
            runCatching {
                Class.forName("org.robolectric.Robolectric")
                true
            }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun requestFocus() {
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
                    .build()
                    .also { audioFocusRequest = it }
                am.requestAudioFocus(req)
            } else {
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                am.abandonAudioFocus(null)
            }
        }
    }

    fun playGreeting(onFinished: (() -> Unit)? = null) {
        playClip(HiroClip.WELCOME, onFinished)
    }

    fun playNextTapReaction(onFinished: (() -> Unit)? = null) {
        val clips = listOf(HiroClip.NAME, HiroClip.ROBOT, HiroClip.TRY, HiroClip.WELCOME)
        val clip = clips[tapClipIndex % clips.size]
        tapClipIndex += 1
        playClip(clip, onFinished)
    }

    fun playClip(clip: HiroClip, onFinished: (() -> Unit)? = null) {
        if (isRobolectric()) {
            onFinished?.invoke()
            return
        }
        stop()

        runCatching {
            requestFocus()
            val afd = appContext.resources.openRawResourceFd(clip.rawResId)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                afd.use { fd ->
                    setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                }
                setVolume(1.0f, 1.0f)
                prepare()
            }

            mediaPlayer = player
            _isPlaying.value = true
            _currentPhrase.value = clip.transcriptAr

            val words = clip.transcriptAr.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.isNotEmpty()) {
                val stepMs = (clip.durationMs / words.size).coerceAtLeast(160L)
                words.forEachIndexed { idx, word ->
                    mainHandler.postDelayed({
                        if (_isPlaying.value && mediaPlayer === player) {
                            _currentWord.value = word
                        }
                    }, idx * stepMs)
                }
            }

            player.setOnCompletionListener {
                cleanupPlayer(player)
                onFinished?.invoke()
            }
            player.setOnErrorListener { _, _, _ ->
                cleanupPlayer(player)
                onFinished?.invoke()
                true
            }
            player.start()

            mainHandler.postDelayed({
                if (mediaPlayer === player) {
                    cleanupPlayer(player)
                    onFinished?.invoke()
                }
            }, clip.durationMs + 700L)
        }.onFailure { err ->
            Log.w("HiroVoice", "Playback notice: ${err.message}")
            stop()
            onFinished?.invoke()
        }
    }

    private fun cleanupPlayer(player: MediaPlayer) {
        mainHandler.removeCallbacksAndMessages(null)
        if (mediaPlayer === player) {
            mediaPlayer = null
            _isPlaying.value = false
            _currentPhrase.value = ""
            _currentWord.value = ""
        }
        runCatching {
            if (player.isPlaying) player.stop()
        }
        runCatching { player.release() }
        abandonFocus()
    }

    fun stop() {
        mainHandler.removeCallbacksAndMessages(null)
        val current = mediaPlayer
        mediaPlayer = null
        _isPlaying.value = false
        _currentPhrase.value = ""
        _currentWord.value = ""
        if (current != null) {
            runCatching {
                if (current.isPlaying) current.stop()
            }
            runCatching { current.release() }
        }
        abandonFocus()
    }

    fun release() {
        stop()
    }
}
