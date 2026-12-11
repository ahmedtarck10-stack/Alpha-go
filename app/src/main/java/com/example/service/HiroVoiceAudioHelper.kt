package com.example.service

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Legacy audio clip helper kept as a silent stub after removing bundled startup voice clips.
 */
@Suppress("UNUSED_PARAMETER")
class HiroVoiceAudioHelper(context: Context) {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPhrase = MutableStateFlow("")
    val currentPhrase: StateFlow<String> = _currentPhrase.asStateFlow()

    private val _currentWord = MutableStateFlow("")
    val currentWord: StateFlow<String> = _currentWord.asStateFlow()

    fun playGreeting(onFinished: (() -> Unit)? = null) {
        onFinished?.invoke()
    }

    fun playNextTapReaction(onFinished: (() -> Unit)? = null) {
        onFinished?.invoke()
    }

    fun stop() {
        _isPlaying.value = false
        _currentPhrase.value = ""
        _currentWord.value = ""
    }

    fun release() {
        stop()
    }
}

