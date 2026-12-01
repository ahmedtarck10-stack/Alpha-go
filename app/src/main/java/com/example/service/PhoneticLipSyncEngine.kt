package com.example.service

import com.example.data.model.AppLanguage
import com.example.data.model.FacialExpressionProfile
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Real-time Phonetics & Facial Prosody Engine driving all 20 morph targets of `sample_boy_rigged.glb`:
 * [0:jawOpen, 1:viseme_aa, 2:viseme_O, 3:viseme_E, 4:viseme_PP, 5:mouthSmile,
 *  6:browInnerUp, 7:browDown, 8:eyeBlinkLeft, 9:eyeBlinkRight, 10:noseSneer,
 *  11:earPerk, 12:mouthFrown, 13:cheekSquint, 14:viseme_FV, 15:viseme_TH,
 *  16:eyeLookUp, 17:eyeLookDown, 18:eyeLookIn, 19:eyeLookOut]
 */
object PhoneticLipSyncEngine {

    data class PhoneticVisemeSample(
        val jawOpen: Float = 0f,
        val visAA: Float = 0f,
        val visO: Float = 0f,
        val visE: Float = 0f,
        val visPP: Float = 0f,
        val visFV: Float = 0f,
        val visTH: Float = 0f
    )

    data class MorphFrameState(
        val weights: FloatArray = FloatArray(20),
        var blinkTimer: Float = 0f,
        var nextBlinkAt: Float = 2.2f,
        var winkBurstLeft: Float = 0f,
        var lastTrackedWord: String = "",
        var wordElapsedSec: Float = 0f
    )

    /**
     * Extracts exact phonetic viseme activations for a single spoken word (Arabic or English)
     * at [wordElapsedSec] into that word's articulation.
     */
    fun sampleWordPhonetics(
        word: String,
        wordElapsedSec: Float,
        rmsDb: Float,
        languageHint: AppLanguage = AppLanguage.ARABIC
    ): PhoneticVisemeSample {
        val clean = word.trim()
        if (clean.isEmpty()) {
            // Live audio fallback when waveform RMS is available without word text
            val energy = (rmsDb.coerceIn(0f, 15f) / 15f)
            val pulse = (sin(wordElapsedSec * 16f) + 1f) * 0.5f
            val jaw = max(energy * 0.72f, pulse * 0.45f).coerceIn(0.08f, 0.88f)
            return PhoneticVisemeSample(
                jawOpen = jaw,
                visAA = pulse * 0.58f,
                visO = ((cos(wordElapsedSec * 11f) + 1f) * 0.5f) * 0.42f,
                visE = ((sin(wordElapsedSec * 9f + 1.1f) + 1f) * 0.5f) * 0.38f,
                visPP = if (pulse < 0.20f) 0.45f else 0f,
                visFV = pulse * 0.18f,
                visTH = (1f - pulse) * 0.14f
            )
        }

        val tokens = tokenizePhonemes(clean, languageHint)
        if (tokens.isEmpty()) {
            return PhoneticVisemeSample(jawOpen = 0.25f, visAA = 0.30f)
        }

        // Advance ~13.5 phonemes per second through the spoken word
        val idxFloat = (wordElapsedSec * 13.5f)
        val idx = (idxFloat.toInt() % tokens.size).coerceIn(0, tokens.size - 1)
        val phoneme = tokens[idx]
        val audioBoost = (0.78f + (rmsDb.coerceIn(0f, 15f) / 15f) * 0.28f).coerceIn(0.75f, 1.15f)
        val microPulse = 0.85f + 0.15f * sin(wordElapsedSec * 22f)

        return mapPhonemeToViseme(phoneme, audioBoost * microPulse)
    }

    enum class PhonemeClass {
        BILABIAL_PP,    // ب م p b m
        LABIODENTAL_FV, // ف v f ph
        INTERDENTAL_TH, // ث ذ ظ th
        OPEN_AA,        // ا أ إ آ ى ع ح ه ة a h
        ROUNDED_O,      // و ؤ ق ط ص ض غ خ o u w
        SPREAD_E        // ي ئ ش س ج ز ت د ن ل ر ك e i y s z t d n l r k g c
    }

    fun tokenizePhonemes(word: String, languageHint: AppLanguage): List<PhonemeClass> {
        val result = mutableListOf<PhonemeClass>()
        val lower = word.lowercase()
        var i = 0
        while (i < lower.length) {
            val ch = lower[i]
            val next = if (i + 1 < lower.length) lower[i + 1] else '\u0000'

            // Check English multi-letter digraphs first
            if (ch == 't' && next == 'h') {
                result.add(PhonemeClass.INTERDENTAL_TH)
                i += 2
                continue
            }
            if (ch == 'p' && next == 'h') {
                result.add(PhonemeClass.LABIODENTAL_FV)
                i += 2
                continue
            }
            if ((ch == 's' && next == 'h') || (ch == 'c' && next == 'h')) {
                result.add(PhonemeClass.SPREAD_E)
                i += 2
                continue
            }
            if ((ch == 'o' && next == 'o') || (ch == 'o' && next == 'u')) {
                result.add(PhonemeClass.ROUNDED_O)
                i += 2
                continue
            }

            val cls = when (ch) {
                // Arabic bilabial
                '\u0628', '\u0645', '\u067E', 'p', 'b', 'm' -> PhonemeClass.BILABIAL_PP
                // Labiodental
                '\u0641', '\u06A4', 'f', 'v' -> PhonemeClass.LABIODENTAL_FV
                // Arabic interdental
                '\u062B', '\u0630', '\u0638' -> PhonemeClass.INTERDENTAL_TH
                // Arabic & English rounded/emphatic
                '\u0648', '\u0624', '\u064F', '\u064C', '\u0642', '\u0637', '\u0635', '\u0636', '\u063A', '\u062E',
                'o', 'u', 'w', 'q' -> PhonemeClass.ROUNDED_O
                // Arabic & English open vowels / pharyngeals
                '\u0627', '\u0623', '\u0625', '\u0622', '\u0649', '\u0639', '\u062D', '\u0647', '\u0629',
                '\u064E', '\u064B', 'a', 'h' -> PhonemeClass.OPEN_AA
                // Arabic & English spread/palatal/dental consonants & vowels
                in '\u0621'..'\u0652', in 'a'..'z' -> PhonemeClass.SPREAD_E
                in '0'..'9', in '\u0660'..'\u0669' -> {
                    if (languageHint == AppLanguage.ARABIC) PhonemeClass.OPEN_AA else PhonemeClass.SPREAD_E
                }
                else -> null
            }
            if (cls != null) result.add(cls)
            i++
        }
        return result
    }

    private fun mapPhonemeToViseme(cls: PhonemeClass, intensity: Float): PhoneticVisemeSample {
        return when (cls) {
            PhonemeClass.BILABIAL_PP -> PhoneticVisemeSample(
                jawOpen = (0.07f * intensity).coerceIn(0f, 1f),
                visPP = (0.88f * intensity).coerceIn(0f, 1f)
            )
            PhonemeClass.LABIODENTAL_FV -> PhoneticVisemeSample(
                jawOpen = (0.24f * intensity).coerceIn(0f, 1f),
                visFV = (0.84f * intensity).coerceIn(0f, 1f)
            )
            PhonemeClass.INTERDENTAL_TH -> PhoneticVisemeSample(
                jawOpen = (0.32f * intensity).coerceIn(0f, 1f),
                visTH = (0.82f * intensity).coerceIn(0f, 1f)
            )
            PhonemeClass.OPEN_AA -> PhoneticVisemeSample(
                jawOpen = (0.82f * intensity).coerceIn(0f, 1f),
                visAA = (0.88f * intensity).coerceIn(0f, 1f)
            )
            PhonemeClass.ROUNDED_O -> PhoneticVisemeSample(
                jawOpen = (0.54f * intensity).coerceIn(0f, 1f),
                visO = (0.84f * intensity).coerceIn(0f, 1f)
            )
            PhonemeClass.SPREAD_E -> PhoneticVisemeSample(
                jawOpen = (0.42f * intensity).coerceIn(0f, 1f),
                visE = (0.78f * intensity).coerceIn(0f, 1f)
            )
        }
    }

    /**
     * Advances and smoothly interpolates all 20 morph targets for a single 30fps tick.
     */
    fun stepMorphFrame(
        state: MorphFrameState,
        dt: Float,
        elapsed: Float,
        isSpeaking: Boolean,
        spokenWord: String,
        spokenPhrase: String,
        rmsDb: Float,
        facialProfile: FacialExpressionProfile?,
        languageHint: AppLanguage
    ): FloatArray {
        if (spokenWord != state.lastTrackedWord) {
            state.lastTrackedWord = spokenWord
            state.wordElapsedSec = 0f
        } else {
            state.wordElapsedSec += dt
        }

        // Natural blinking
        state.blinkTimer += dt
        var blink = 0f
        val blinkDur = 0.14f
        if (state.blinkTimer >= state.nextBlinkAt) {
            val bElapsed = state.blinkTimer - state.nextBlinkAt
            if (bElapsed < blinkDur) {
                blink = sin((bElapsed / blinkDur) * PI.toFloat()).coerceIn(0f, 1f)
            } else {
                state.blinkTimer = 0f
                val jitter = abs(sin(elapsed * 12.9898f) * 43758.5453f) % 1f
                state.nextBlinkAt = 1.9f + jitter * 2.5f
            }
        }

        var tapWink = 0f
        if (state.winkBurstLeft > 0f) {
            val p = 1f - (state.winkBurstLeft / 0.28f)
            tapWink = sin(p.coerceIn(0f, 1f) * PI.toFloat())
            state.winkBurstLeft = (state.winkBurstLeft - dt).coerceAtLeast(0f)
        }

        // Phonetic viseme sampling (scaled cleanly so jaw & cheek morphs never over-stack)
        val rawViseme = if (isSpeaking) {
            sampleWordPhonetics(
                word = spokenWord,
                wordElapsedSec = state.wordElapsedSec.coerceAtLeast(elapsed * 0.05f),
                rmsDb = rmsDb,
                languageHint = languageHint
            )
        } else {
            PhoneticVisemeSample(
                jawOpen = (facialProfile?.mouthRestOpen ?: 0f).coerceIn(0f, 0.18f),
                visO = (facialProfile?.mouthRestO ?: 0f).coerceIn(0f, 0.16f)
            )
        }
        val visemeScale = if (isSpeaking) 0.54f else 1.0f
        val viseme = PhoneticVisemeSample(
            jawOpen = (rawViseme.jawOpen * visemeScale).coerceIn(0f, 0.52f),
            visAA = (rawViseme.visAA * visemeScale).coerceIn(0f, 0.50f),
            visO = (rawViseme.visO * visemeScale).coerceIn(0f, 0.48f),
            visE = (rawViseme.visE * visemeScale).coerceIn(0f, 0.46f),
            visPP = (rawViseme.visPP * visemeScale).coerceIn(0f, 0.50f),
            visFV = (rawViseme.visFV * visemeScale).coerceIn(0f, 0.46f),
            visTH = (rawViseme.visTH * visemeScale).coerceIn(0f, 0.46f)
        )

        // Subtle, distortion-free facial prosody
        val isQuestion = spokenPhrase.contains('؟') || spokenPhrase.contains('?')
        val isExclaim = spokenPhrase.contains('!')

        val smileBase = (facialProfile?.smile ?: 0.14f).coerceIn(0f, 0.20f)
        val frown = (facialProfile?.frown ?: 0f).coerceIn(0f, 0.18f)
        val cheekSquint = ((facialProfile?.cheekSquint ?: 0.04f) + if (isExclaim && isSpeaking) 0.05f else 0f)
            .coerceIn(0f, 0.12f)
        val browLift = ((facialProfile?.browLift ?: 0.08f) +
            (if (isQuestion && isSpeaking) 0.12f else 0f) +
            (if (isSpeaking) sin(elapsed * 3.1f) * 0.04f else 0f))
            .coerceIn(-0.20f, 0.25f)
        val noseSneer = (facialProfile?.noseTwitch ?: 0f).coerceIn(0f, 0.10f)
        val earPerk = 0f
        val exprWinkR = (facialProfile?.winkRight ?: 0f).coerceIn(0f, 0.85f)

        val saccadeX = sin(elapsed * 1.4f) * 0.14f + (facialProfile?.eyeGazeX ?: 0f)
        val saccadeY = cos(elapsed * 1.1f) * 0.07f + (facialProfile?.eyeGazeY ?: 0f)

        val target = floatArrayOf(
            viseme.jawOpen,
            viseme.visAA,
            viseme.visO,
            viseme.visE,
            viseme.visPP,
            (smileBase + if (isSpeaking) 0.04f else 0f).coerceIn(0f, 0.22f),
            browLift.coerceAtLeast(0f).coerceIn(0f, 0.25f),
            (-browLift).coerceAtLeast(0f).coerceIn(0f, 0.22f),
            blink,
            maxOf(blink, exprWinkR, tapWink).coerceIn(0f, 1f),
            noseSneer,
            earPerk,
            frown,
            cheekSquint,
            viseme.visFV,
            viseme.visTH,
            saccadeY.coerceAtLeast(0f).coerceIn(0f, 0.35f),
            (-saccadeY).coerceAtLeast(0f).coerceIn(0f, 0.35f),
            (-saccadeX).coerceAtLeast(0f).coerceIn(0f, 0.35f),
            saccadeX.coerceAtLeast(0f).coerceIn(0f, 0.35f)
        )

        // Fast mouth smoothing (0.48) + instant blink snap (0.85)
        for (i in 0 until 20) {
            val alpha = when (i) {
                8, 9 -> 0.85f
                0, 1, 2, 3, 4, 14, 15 -> if (isSpeaking) 0.52f else 0.28f
                else -> 0.25f
            }
            state.weights[i] = state.weights[i] + (target[i] - state.weights[i]) * alpha
        }
        return state.weights
    }
}
