package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AvatarRigConfig
import com.example.data.model.CharacterAnimationEntry
import com.example.data.model.FacialExpressionProfile
import com.example.data.model.VoiceCallState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EgyptianCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLight
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Animated Gemini Audio Frequency Equalizer Bar
 */
@Composable
fun GeminiLiveEqualizerBars(
    state: VoiceCallState,
    rmsDb: Float,
    modifier: Modifier = Modifier
) {
    val barCount = 7
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer_bars")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val animProgress by infiniteTransition.animateFloat(
                initialValue = 0.28f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 340 + i * 105, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )

            val normalizedRms = (rmsDb.coerceIn(0f, 15f) / 15f)
            val baseHeight = when (state) {
                VoiceCallState.LISTENING -> (7f + normalizedRms * 26f * animProgress).dp
                VoiceCallState.SPEAKING -> (10f + (maxOf(0.42f, normalizedRms) * 26f * animProgress)).dp
                VoiceCallState.THINKING -> (6f + (10f * animProgress)).dp
                VoiceCallState.IDLE -> 5.dp
            }

            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .height(baseHeight)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        when (state) {
                            VoiceCallState.LISTENING -> Color(0xFF00E5FF)
                            VoiceCallState.SPEAKING -> RoyalGoldLight
                            VoiceCallState.THINKING -> Color(0xFF818CF8)
                            VoiceCallState.IDLE -> Color(0xFF475569)
                        }
                    )
            )
        }
    }
}

/**
 * Fullscreen Live Voice Screen rendering the interactive 3D `.glb` character model
 * (`models/sample_boy_rigged.glb`) synchronized with Gemini Live speech, lip-sync,
 * 159 animations, and touch interactions.
 */
@Composable
fun GeminiLiveVoiceScreen(
    voiceCallState: VoiceCallState,
    lastTranscript: String,
    lastRamsesSpeech: String,
    rmsDb: Float = 0f,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    speechLanguage: AppLanguage = appLanguage,
    activeAnimation: CharacterAnimationEntry? = null,
    facialProfile: FacialExpressionProfile? = null,
    playbackSpeed: Float = 1.0f,
    spokenWord: String = "",
    spokenPhrase: String = "",
    onTapCharacter: () -> Unit = {},
    onDoubleTapCharacter: () -> Unit = {},
    onOneShotFinished: () -> Unit = {},
    rigConfig: AvatarRigConfig = AvatarRigConfig(),
    selectedGem: String = "ALPHA_GO",
    isNativeLiveConnected: Boolean = false,
    isConnectingLive: Boolean = false,
    isMicMuted: Boolean = false,
    isSpeakerMuted: Boolean = false,
    onToggleMicMute: () -> Unit = {},
    onToggleSpeakerMute: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onStopSpeaking: () -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onEndCall: () -> Unit
) {
    var inCallTextInput by remember { mutableStateOf("") }
    var showKeyboardInput by remember { mutableStateOf(false) }
    var callSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            callSeconds++
        }
    }

    val isArabic = appLanguage == AppLanguage.ARABIC

    BackHandler(onBack = onEndCall)

    val rootBackgroundModifier = Modifier.background(
        Brush.verticalGradient(
            colors = listOf(
                com.example.ui.theme.CosmicBg,
                com.example.ui.theme.CosmicDark,
                com.example.ui.theme.CosmicBg
            )
        )
    )

    val pillBgColor = com.example.ui.theme.CosmicCard
    val responseCardBgColor = com.example.ui.theme.CosmicCard
    val chipBgColor = com.example.ui.theme.CosmicCard

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gemini_live_overlay"),
        color = com.example.ui.theme.CosmicBg,
        contentColor = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(rootBackgroundModifier)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top Bar: Close Button, Timer/Status Pill & Language Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEndCall,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(pillBgColor)
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .testTag("gemini_live_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Call",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    val mins = callSeconds / 60
                    val secs = callSeconds % 60
                    val timeLabel = String.format(Locale.US, "%02d:%02d", mins, secs)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isNativeLiveConnected) Color(0xFF0A1F17)
                                else if (isConnectingLive) Color(0xFF1F1606)
                                else pillBgColor
                            )
                            .border(
                                1.dp,
                                if (isNativeLiveConnected) Color(0xFF10B981).copy(alpha = 0.6f)
                                else if (isConnectingLive) RoyalGold.copy(alpha = 0.6f)
                                else Color.White.copy(alpha = 0.18f),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isConnectingLive) RoyalGold
                                        else EgyptianCyan
                                    )
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = when {
                                    isConnectingLive -> if (isArabic) "جاري الاتصال..." else "Connecting..."
                                    isNativeLiveConnected -> if (isArabic) "بث حي • $timeLabel" else "Live • $timeLabel"
                                    else -> timeLabel
                                },
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(pillBgColor)
                            .border(1.dp, RoyalGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .clickable { onToggleLanguage() }
                            .padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = RoyalGoldLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "🇪🇬 عربي" else "🇬🇧 EN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                // 2. Centerpiece: Interactive 3D Character (.GLB) + Alpha Go Live Label + Equalizer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.18f)
                        .padding(top = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("gemini_live_character_stage"),
                        contentAlignment = Alignment.Center
                    ) {
                        InteractiveCharacter3DView(
                            activeAnimation = activeAnimation,
                            facialProfile = facialProfile,
                            appLanguage = appLanguage,
                            speechLanguage = speechLanguage,
                            playbackSpeed = playbackSpeed,
                            isSpeaking = voiceCallState == VoiceCallState.SPEAKING,
                            rmsDb = rmsDb,
                            spokenWord = spokenWord,
                            spokenPhrase = spokenPhrase,
                            transparentStage = true,
                            showControlBar = false,
                            suppressOverlay = false,
                            onTapCharacter = onTapCharacter,
                            onDoubleTapCharacter = onDoubleTapCharacter,
                            onOneShotFinished = onOneShotFinished,
                            sceneSlot = "shared_alpha_go_character",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "ألفا جو لايف • Alpha Go Live",
                        fontFamily = com.example.ui.theme.CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = com.example.ui.theme.GoldAccent,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    GeminiLiveEqualizerBars(
                        state = voiceCallState,
                        rmsDb = rmsDb
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Dedicated AI & Conversation Response Section
                val responseScrollState = rememberScrollState()

                LaunchedEffect(lastRamsesSpeech.length) {
                    if (lastRamsesSpeech.isNotBlank() && !responseScrollState.isScrollInProgress && responseScrollState.maxValue > 0) {
                        responseScrollState.animateScrollTo(responseScrollState.maxValue)
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = responseCardBgColor,
                    border = BorderStroke(
                        1.dp,
                        RoyalGold.copy(alpha = 0.55f)
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(responseScrollState)
                                .testTag("live_voice_response_scroll")
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (lastTranscript.isNotBlank()) {
                                Text(
                                    text = "« $lastTranscript »",
                                    fontFamily = if (isArabic) AmiriFontFamily else CinzelFontFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFF93C5FD),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }

                            when {
                                lastRamsesSpeech.isNotBlank() && (voiceCallState == VoiceCallState.SPEAKING || voiceCallState == VoiceCallState.LISTENING || voiceCallState == VoiceCallState.IDLE) -> {
                                    Text(
                                        text = lastRamsesSpeech,
                                        fontFamily = if (isArabic) AmiriFontFamily else CinzelFontFamily,
                                        fontSize = 15.sp,
                                        color = RoyalGoldLight,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 23.sp
                                    )
                                }
                                voiceCallState == VoiceCallState.THINKING -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = EgyptianCyan,
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = if (isConnectingLive) {
                                                if (isArabic) "جاري الاتصال بصوت Gemini Live المباشر..." else "Connecting to real Gemini Live audio..."
                                            } else {
                                                if (isArabic) "جاري الاستجابة الآن..." else "Responding now..."
                                            },
                                            fontFamily = if (isArabic) AmiriFontFamily else CinzelFontFamily,
                                            fontSize = 13.sp,
                                            color = EgyptianCyan
                                        )
                                    }
                                }
                                voiceCallState == VoiceCallState.LISTENING -> {
                                    Text(
                                        text = if (isArabic) {
                                            "أهلاً بيك يا بطل! أنا ألفا جو، اسألني أي سؤال في التاريخ أو قولّي أعرفك بنفسي."
                                        } else {
                                            "Welcome, hero! I'm Alpha Go—ask any History question or ask me to introduce myself."
                                        },
                                        fontFamily = if (isArabic) com.example.ui.theme.CairoFontFamily else com.example.ui.theme.InterFontFamily,
                                        fontSize = 14.sp,
                                        color = RoyalGoldLight,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                else -> {
                                    Text(
                                        text = if (isArabic) "الميكروفون مكتوم مؤقتاً — اضغط زر الميكروفون للمتابعة" else "Microphone muted — tap the mic button to resume",
                                        fontFamily = if (isArabic) com.example.ui.theme.CairoFontFamily else com.example.ui.theme.InterFontFamily,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.55f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4. Expandable In-Call Text Input Bar
                AnimatedVisibility(
                    visible = showKeyboardInput,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(chipBgColor)
                            .border(1.dp, com.example.ui.theme.GoldBorder, RoundedCornerShape(22.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (inCallTextInput.isEmpty()) {
                                    Text(
                                        text = if (isArabic) "اكتب سؤالك من كتب المكتبة لألفا جو..." else "Ask Alpha Go from Library books...",
                                        fontFamily = com.example.ui.theme.CairoFontFamily,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.45f)
                                    )
                                }
                                BasicTextField(
                                    value = inCallTextInput,
                                    onValueChange = { inCallTextInput = it },
                                    textStyle = TextStyle(
                                        fontFamily = com.example.ui.theme.CairoFontFamily,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    ),
                                    cursorBrush = SolidColor(RoyalGold),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (inCallTextInput.isNotBlank()) {
                                                val text = inCallTextInput
                                                inCallTextInput = ""
                                                showKeyboardInput = false
                                                onQuickPromptClick(text)
                                            }
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (inCallTextInput.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        val text = inCallTextInput
                                        inCallTextInput = ""
                                        showKeyboardInput = false
                                        onQuickPromptClick(text)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = RoyalGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Quick voice prompt chips grounded strictly in History books + Alpha Go self-intro
                val quickPrompts = if (isArabic) listOf(
                    "👋 عرفني بنفسك يا ألفا جو",
                    "🏺 احكيلي قصة تاريخية باختصار",
                    "❓ اسألني سؤال سريع في التاريخ"
                ) else listOf(
                    "👋 Introduce yourself Alpha Go",
                    "🏺 Tell me a short History story",
                    "❓ Quiz me quickly in History"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (prompt in quickPrompts) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(chipBgColor)
                                .border(1.dp, RoyalGold.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                                .clickable { onQuickPromptClick(prompt) }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                fontFamily = if (isArabic) AmiriFontFamily else CinzelFontFamily,
                                color = RoyalGoldLight,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // 6. Gemini Live Bottom Control Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onToggleSpeakerMute() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isSpeakerMuted) Color(0x33DC2626) else pillBgColor)
                            .border(1.dp, if (isSpeakerMuted) Color(0xFFDC2626) else Color.White.copy(alpha = 0.16f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isSpeakerMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isArabic) "كتم الصوت" else "Mute/Unmute Speaker",
                            tint = if (isSpeakerMuted) Color(0xFFF87171) else Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = { showKeyboardInput = !showKeyboardInput },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (showKeyboardInput) Color(0xFF092226) else pillBgColor)
                            .border(1.dp, if (showKeyboardInput) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.16f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = if (isArabic) "كتابة رسالة" else "Keyboard Input",
                            tint = if (showKeyboardInput) Color(0xFF00E5FF) else Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Box(contentAlignment = Alignment.Center) {
                        if (voiceCallState == VoiceCallState.LISTENING && !isMicMuted) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E5FF).copy(alpha = 0.22f))
                            )
                        }

                        IconButton(
                            onClick = {
                                if (voiceCallState == VoiceCallState.SPEAKING) {
                                    onStopSpeaking()
                                } else if (isNativeLiveConnected) {
                                    onToggleMicMute()
                                } else if (voiceCallState == VoiceCallState.LISTENING) {
                                    onStopListening()
                                } else {
                                    onStartListening()
                                }
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        voiceCallState == VoiceCallState.SPEAKING -> RoyalGoldLight
                                        isMicMuted -> Color(0xFF1F1F1F)
                                        voiceCallState == VoiceCallState.LISTENING -> Color(0xFF00E5FF)
                                        else -> pillBgColor
                                    }
                                )
                                .border(
                                    2.dp,
                                    if (voiceCallState == VoiceCallState.LISTENING && !isMicMuted) Color(0xFFE0F7FA) else RoyalGold,
                                    CircleShape
                                )
                                .testTag("gemini_live_mic_action")
                        ) {
                            Icon(
                                imageVector = when {
                                    voiceCallState == VoiceCallState.SPEAKING -> Icons.Default.Stop
                                    isMicMuted -> Icons.Default.MicOff
                                    else -> Icons.Default.Mic
                                },
                                contentDescription = if (isArabic) "الميكروفون" else "Mic Action",
                                tint = if ((voiceCallState == VoiceCallState.LISTENING && !isMicMuted) || voiceCallState == VoiceCallState.SPEAKING) Color.Black else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Dedicated Silence / Stop-Speaking button ("اسكت")
                    val isSpeakingActive = voiceCallState == VoiceCallState.SPEAKING
                    Surface(
                        onClick = { onStopSpeaking() },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSpeakingActive) RoyalGoldLight else pillBgColor,
                        border = BorderStroke(
                            1.2.dp,
                            if (isSpeakingActive) RoyalGold else RoyalGold.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("live_silence_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = if (isArabic) "اسكت" else "Silence",
                                tint = if (isSpeakingActive) Color.Black else RoyalGoldLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isArabic) "اسكت" else "Silence",
                                fontFamily = com.example.ui.theme.CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isSpeakingActive) Color.Black else RoyalGoldLight
                            )
                        }
                    }

                    IconButton(
                        onClick = onEndCall,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .border(1.dp, Color(0xFFEF4444), CircleShape)
                            .testTag("gemini_live_end_call")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = if (isArabic) "إنهاء المكالمة" else "End Live Call",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
