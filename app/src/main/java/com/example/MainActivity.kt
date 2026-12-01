package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.AppLanguage
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CharacterAnimationCatalog
import com.example.data.model.MessageSender
import com.example.data.model.VoiceCallState
import com.example.service.CharacterSpeechChoreographer
import com.example.ui.components.AlphaGoBottomBar
import com.example.ui.components.AlphaGoGlbStageCard
import com.example.ui.components.AlphaGoTab
import com.example.ui.components.AnimationLibraryDialog
import com.example.ui.components.ApiKeyManagementDialog
import com.example.ui.components.InteractiveCharacter3DView
import com.example.ui.components.AppSettingsDialog
import com.example.ui.components.AuthSignInDialog
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.ContactUsDialog
import com.example.ui.components.CurriculumRagReaderDialog
import com.example.ui.components.GeminiLiveVoiceScreen
import com.example.ui.components.LibraryTabView
import com.example.ui.components.LiquidGlassBackground
import com.example.service.GeminiLiveWebSocketClient
import com.example.ui.components.Prep2GameDialog
import com.example.ui.components.QuizzesTabView
import com.example.ui.components.RagKnowledgeDialog
import com.example.ui.components.RamsesHeader
import com.example.ui.components.RamsesInputBar
import com.example.ui.components.RiggingStudioDialog
import com.example.ui.components.SideMenuDrawer
import com.example.ui.components.BrandIntroSplashScreen
import com.example.ui.components.VideosTabView
import com.example.ui.components.WelcomeJourneyScreen
import com.example.ui.components.isRobolectricRuntime
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CosmicBg
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicLight
import com.example.ui.theme.EgyptianCyan
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PharaonicMidnight
import com.example.ui.theme.RamsesTheme
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLight
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.firebase.configureAppCheck
import com.example.ui.viewmodel.RamsesViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: RamsesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()

        setContent {
            RamsesTheme {
                RamsesApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RamsesApp(viewModel: RamsesViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isSearchGroundingEnabled by viewModel.isSearchGroundingEnabled.collectAsStateWithLifecycle()
    val selectedImageBitmap by viewModel.selectedImageBitmap.collectAsStateWithLifecycle()
    val customApiKey by viewModel.customApiKey.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val currentSessionId by viewModel.currentSessionId.collectAsStateWithLifecycle()
    val ragDocuments by viewModel.ragDocuments.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val isGeminiLiveActive by viewModel.isGeminiLiveActive.collectAsStateWithLifecycle()
    val voiceCallState by viewModel.voiceCallState.collectAsStateWithLifecycle()
    val currentVoiceTranscript by viewModel.currentVoiceTranscript.collectAsStateWithLifecycle()
    val liveModelSpeechTranscript by viewModel.liveModelSpeechTranscript.collectAsStateWithLifecycle()
    val liveConnectionStatus by viewModel.liveConnectionStatus.collectAsStateWithLifecycle()
    val isLiveMicMuted by viewModel.isLiveMicMuted.collectAsStateWithLifecycle()
    val isLiveSpeakerMuted by viewModel.isLiveSpeakerMuted.collectAsStateWithLifecycle()
    val isVoiceTyping by viewModel.isVoiceTyping.collectAsStateWithLifecycle()
    val liveRmsDb by viewModel.combinedRmsDb.collectAsStateWithLifecycle()
    val streamingMessage by viewModel.streamingMessage.collectAsStateWithLifecycle()
    val is3DViewMode by viewModel.is3DViewMode.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val selectedGem by viewModel.selectedGem.collectAsStateWithLifecycle()
    val avatarRigConfig by viewModel.avatarRigConfig.collectAsStateWithLifecycle()
    val fileSearchPipelineState by viewModel.fileSearchPipelineState.collectAsStateWithLifecycle()
    val linkedSearchInstance by viewModel.linkedSearchInstance.collectAsStateWithLifecycle()
    val searchInstanceConfig by viewModel.searchInstanceConfig.collectAsStateWithLifecycle()
    val cloudRagBooks by viewModel.cloudRagBooks.collectAsStateWithLifecycle()
    val cloudRagFolders by viewModel.cloudRagFolders.collectAsStateWithLifecycle()
    val cloudRagSyncState by viewModel.cloudRagSyncState.collectAsStateWithLifecycle()
    val curriculumRagBooks by viewModel.curriculumRagBooks.collectAsStateWithLifecycle()
    val curriculumRagFolders by viewModel.curriculumRagFolders.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val videoUploadState by viewModel.videoUploadState.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val selectedQuizBookId by viewModel.selectedQuizBookId.collectAsStateWithLifecycle()
    val isGeneratingQuiz by viewModel.isGeneratingQuiz.collectAsStateWithLifecycle()
    val quizGenerationError by viewModel.quizGenerationError.collectAsStateWithLifecycle()
    val quizXpScore by viewModel.quizXpScore.collectAsStateWithLifecycle()
    val prep2GameProgress by viewModel.prep2GameProgress.collectAsStateWithLifecycle()
    val prep2Leaderboard by viewModel.prep2Leaderboard.collectAsStateWithLifecycle()
    val prep2AiBonusQuestions by viewModel.prep2AiBonusQuestions.collectAsStateWithLifecycle()
    val isGeneratingPrep2AiRound by viewModel.isGeneratingPrep2AiRound.collectAsStateWithLifecycle()
    val prep2GameSyncStatus by viewModel.prep2GameSyncStatus.collectAsStateWithLifecycle()
    val isCharacterSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val spokenText by viewModel.spokenText.collectAsStateWithLifecycle()
    val spokenRange by viewModel.spokenRange.collectAsStateWithLifecycle()
    val currentSpokenWord by viewModel.currentSpokenWord.collectAsStateWithLifecycle()
    val currentSpokenPhrase by viewModel.currentSpokenPhrase.collectAsStateWithLifecycle()
    val currentUid = remember(userProfile.isSignedIn) {
        runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    }

    val animationCatalog = remember(context) {
        CharacterAnimationCatalog.loadFromAssets(context)
    }
    var activeAnimGlbIndex by rememberSaveable { mutableIntStateOf(9) } // Idle_Normal
    var facialOverrideId by rememberSaveable { mutableStateOf<String?>(null) }
    var choreographedFacialId by rememberSaveable { mutableStateOf<String?>(null) }
    var characterPlaybackSpeed by rememberSaveable { mutableFloatStateOf(1.0f) }
    var showAnimationLibraryDialog by remember { mutableStateOf(false) }
    var isHomeChatCharacterExpanded by rememberSaveable { mutableStateOf(false) }
    // Preserved in code but hidden from UI per user request (kid-friendly simplified UI)
    val showHomeAnimationWidgets = false
    val showPrep2GameEntry = false
    val showLibraryUploadAndServerControls = false
    val showBookDownloadControls = false
    val showVideoUploadControls = false
    var tapReactionIndex by remember { mutableIntStateOf(0) }
    var doubleTapReactionIndex by remember { mutableIntStateOf(0) }
    var choreoSegmentIndex by remember { mutableIntStateOf(0) }
    var lastManualActionAtMs by remember { mutableStateOf(0L) }
    var userPromptActionHoldUntilMs by remember { mutableStateOf(0L) }

    val activeCharacterAnimation = remember(animationCatalog, activeAnimGlbIndex) {
        animationCatalog.findByGlbIndex(activeAnimGlbIndex) ?: animationCatalog.animations.firstOrNull()
    }
    val activeFacialProfile = remember(animationCatalog, activeCharacterAnimation, facialOverrideId, choreographedFacialId) {
        val exprId = facialOverrideId ?: choreographedFacialId ?: activeCharacterAnimation?.facialExpression ?: "calm"
        animationCatalog.findExpression(exprId)
    }
    val tapReactionIds = remember {
        listOf(
            "Wave_Hello",
            "Backflip_Enhanced",
            "Happy_Clap",
            "Dance_Victory",
            "Hero_Confident",
            "Celebrate_Correct_Answer",
            "Think_IdeaExcited",
            "React_HighFive",
            "Happy_Jump",
            "Robot_Fun",
            "Spin_Happy",
            "Happy_Monkey",
            "Salute",
            "Explain_OpenHands",
            "Point_AtBoard",
            "Wave_DoubleJump",
            "Happy_FistPump",
            "Wave_Friendly",
            "Triumph_Pose",
            "Happy_DanceSmall",
            "React_Bravo",
            "Encourage_Student",
            "Present_Lesson",
            "React_RespectfulBow"
        )
    }
    val doubleTapActionIds = remember {
        listOf(
            "Backflip_Enhanced",
            "Hero_Confident",
            "Wave_DoubleJump",
            "Salute",
            "Dance_Victory"
        )
    }

    val activeStreamingRamses = streamingMessage?.text?.takeIf { it.isNotBlank() } ?: ""
    val latestRamsesMessage = messages.lastOrNull { it.sender == MessageSender.RAMSES }?.text ?: ""
    val effectiveFullSpeech = remember(spokenText, liveModelSpeechTranscript, activeStreamingRamses, latestRamsesMessage) {
        when {
            spokenText.isNotBlank() -> spokenText
            liveModelSpeechTranscript.isNotBlank() -> liveModelSpeechTranscript
            activeStreamingRamses.isNotBlank() -> activeStreamingRamses
            else -> latestRamsesMessage
        }
    }
    val effectiveSpokenPhrase = remember(currentSpokenPhrase, spokenRange, spokenText, liveModelSpeechTranscript, activeStreamingRamses) {
        when {
            currentSpokenPhrase.isNotBlank() -> currentSpokenPhrase
            spokenText.isNotBlank() && !spokenRange.isEmpty() -> {
                val end = spokenRange.last.coerceIn(0, spokenText.length - 1)
                spokenText.substring(0, end + 1)
                    .split(Regex("[.!?؟،,;:\\n]+"))
                    .lastOrNull { it.isNotBlank() }
                    ?.trim()
                    .orEmpty()
            }
            liveModelSpeechTranscript.isNotBlank() -> {
                liveModelSpeechTranscript
                    .split(Regex("[.!?؟،,;:\\n]+"))
                    .lastOrNull { it.isNotBlank() }
                    ?.trim()
                    .orEmpty()
            }
            activeStreamingRamses.isNotBlank() -> {
                activeStreamingRamses
                    .split(Regex("[.!?؟،,;:\\n]+"))
                    .lastOrNull { it.isNotBlank() }
                    ?.trim()
                    .orEmpty()
            }
            else -> ""
        }
    }
    val effectiveSpokenWord = remember(currentSpokenWord, liveModelSpeechTranscript, activeStreamingRamses) {
        when {
            currentSpokenWord.isNotBlank() -> currentSpokenWord
            liveModelSpeechTranscript.isNotBlank() -> {
                liveModelSpeechTranscript.trim().split(Regex("\\s+")).lastOrNull().orEmpty()
            }
            activeStreamingRamses.isNotBlank() -> {
                activeStreamingRamses.trim().split(Regex("\\s+")).lastOrNull().orEmpty()
            }
            else -> ""
        }
    }

    val isListeningState = isVoiceTyping || (isGeminiLiveActive && voiceCallState == VoiceCallState.LISTENING)
    val isThinkingState = isLoading || (isGeminiLiveActive && voiceCallState == VoiceCallState.THINKING)
    val isModelSpeakingNow = isCharacterSpeaking || activeStreamingRamses.isNotBlank() ||
        (isGeminiLiveActive && voiceCallState == VoiceCallState.SPEAKING)
    val effectiveSpeechLanguage = remember(effectiveFullSpeech, appLanguage) {
        val arabicCount = effectiveFullSpeech.count { it in '\u0600'..'\u06FF' }
        val latinCount = effectiveFullSpeech.count { it in 'a'..'z' || it in 'A'..'Z' }
        when {
            arabicCount > latinCount -> AppLanguage.ARABIC
            latinCount > arabicCount -> AppLanguage.ENGLISH
            else -> appLanguage
        }
    }
    val lastUserMessage = messages.lastOrNull { it.sender == MessageSender.USER }
    val latestFullSpeech by rememberUpdatedState(effectiveFullSpeech)
    val latestSpokenPhrase by rememberUpdatedState(effectiveSpokenPhrase)
    val latestSpokenWord by rememberUpdatedState(effectiveSpokenWord)
    val latestLanguage by rememberUpdatedState(effectiveSpeechLanguage)

    // Immediate action reaction whenever user sends a chat/action prompt
    LaunchedEffect(lastUserMessage?.id) {
        val promptText = lastUserMessage?.text ?: return@LaunchedEffect
        val actionCue = CharacterSpeechChoreographer.pickActionForUserPrompt(
            catalog = animationCatalog,
            userPrompt = promptText,
            beatIndex = choreoSegmentIndex
        )
        if (actionCue != null) {
            userPromptActionHoldUntilMs = System.currentTimeMillis() + 2200L
            lastManualActionAtMs = System.currentTimeMillis()
            activeAnimGlbIndex = actionCue.animation.glbIndex
            choreographedFacialId = actionCue.facialExpressionId
            choreoSegmentIndex += 1
        }
    }

    // Trigger initial speech/listening/thinking cue cleanly on state transitions (no per-token animation thrashing)
    LaunchedEffect(
        isModelSpeakingNow,
        isThinkingState,
        isListeningState
    ) {
        when {
            isListeningState -> {
                val cue = CharacterSpeechChoreographer.pickListeningAnimation(animationCatalog, choreoSegmentIndex)
                activeAnimGlbIndex = cue.animation.glbIndex
                choreographedFacialId = cue.facialExpressionId
            }
            isModelSpeakingNow -> {
                val cue = CharacterSpeechChoreographer.pickForSpokenSegment(
                    catalog = animationCatalog,
                    phrase = latestSpokenPhrase,
                    word = latestSpokenWord,
                    fullText = latestFullSpeech,
                    segmentIndex = choreoSegmentIndex,
                    appLanguage = latestLanguage
                )
                activeAnimGlbIndex = cue.animation.glbIndex
                choreographedFacialId = cue.facialExpressionId
                choreoSegmentIndex += 1
            }
            isThinkingState -> {
                val remainingHold = userPromptActionHoldUntilMs - System.currentTimeMillis()
                if (remainingHold > 0L) {
                    delay(remainingHold)
                }
                if (isThinkingState && !isModelSpeakingNow && !isListeningState) {
                    val cue = CharacterSpeechChoreographer.pickThinkingAnimation(animationCatalog, choreoSegmentIndex)
                    activeAnimGlbIndex = cue.animation.glbIndex
                    choreographedFacialId = cue.facialExpressionId
                }
            }
        }
    }

    // Continuous cadence ticker during active speaking/thinking/listening/idle so the 159 animations stay alive & natural
    LaunchedEffect(isModelSpeakingNow, isThinkingState, isListeningState) {
        if (!isModelSpeakingNow && !isThinkingState && !isListeningState) {
            val manualAge = System.currentTimeMillis() - lastManualActionAtMs
            if (manualAge > 6000L) {
                animationCatalog.findById("Idle_Normal")?.let {
                    activeAnimGlbIndex = it.glbIndex
                    choreographedFacialId = it.facialExpression
                }
            }
            while (true) {
                delay(9500L)
                if (System.currentTimeMillis() - lastManualActionAtMs >= 6000L) {
                    choreoSegmentIndex += 1
                    val cue = CharacterSpeechChoreographer.pickIdleAnimation(animationCatalog, choreoSegmentIndex)
                    activeAnimGlbIndex = cue.animation.glbIndex
                    choreographedFacialId = cue.facialExpressionId
                }
            }
        } else {
            while (true) {
                val stepMs = when {
                    isListeningState -> 2400L
                    isThinkingState && !isModelSpeakingNow -> 2100L
                    else -> 2400L
                }
                delay(stepMs)
                if (isThinkingState && !isModelSpeakingNow && System.currentTimeMillis() < userPromptActionHoldUntilMs) {
                    continue
                }
                choreoSegmentIndex += 1
                val cue = when {
                    isListeningState -> CharacterSpeechChoreographer.pickListeningAnimation(animationCatalog, choreoSegmentIndex)
                    isThinkingState && !isModelSpeakingNow -> CharacterSpeechChoreographer.pickThinkingAnimation(animationCatalog, choreoSegmentIndex)
                    else -> CharacterSpeechChoreographer.pickForSpokenSegment(
                        catalog = animationCatalog,
                        phrase = latestSpokenPhrase,
                        word = latestSpokenWord,
                        fullText = latestFullSpeech,
                        segmentIndex = choreoSegmentIndex,
                        appLanguage = latestLanguage
                    )
                }
                activeAnimGlbIndex = cue.animation.glbIndex
                choreographedFacialId = cue.facialExpressionId
            }
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(AlphaGoTab.HOME) }
    var inputText by remember { mutableStateOf("") }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var showRagDialog by remember { mutableStateOf(false) }
    var showPrep2GameDialog by rememberSaveable { mutableStateOf(false) }
    var activeCurriculumBook by remember { mutableStateOf<com.example.data.model.CloudRagBook?>(null) }
    var showModelSelectorDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showBrandIntroSplash by rememberSaveable { mutableStateOf(!isRobolectricRuntime()) }
    var showOpeningSplash by rememberSaveable { mutableStateOf(true) }
    val uiPrefs = remember {
        context.getSharedPreferences("alpha_go_ui_prefs", android.content.Context.MODE_PRIVATE)
    }
    var selectedGrade by rememberSaveable {
        mutableStateOf(uiPrefs.getString("selected_grade", "") ?: "")
    }

    val homeListState = rememberLazyListState()
    val activeListState = homeListState
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var autoFollowStream by remember { mutableStateOf(true) }
    val canScrollDown by remember {
        derivedStateOf { activeListState.canScrollForward }
    }

    // Track manual user scroll gestures so streaming never fights or blocks manual scrolling
    LaunchedEffect(activeListState) {
        snapshotFlow {
            activeListState.isScrollInProgress to activeListState.canScrollForward
        }.collect { (scrolling, canForward) ->
            if (scrolling && canForward) {
                autoFollowStream = false
            } else if (!canForward) {
                autoFollowStream = true
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen && !isGeminiLiveActive) {
        coroutineScope.launch { drawerState.close() }
    }

    BackHandler(enabled = selectedTab != AlphaGoTab.HOME && !isGeminiLiveActive && !drawerState.isOpen) {
        selectedTab = AlphaGoTab.HOME
    }

    BackHandler(enabled = isGeminiLiveActive) {
        viewModel.endGeminiLiveCall()
    }

    // Scroll to bottom when a new message is sent/added
    LaunchedEffect(messages.size, is3DViewMode) {
        if (!isGeminiLiveActive && messages.isNotEmpty()) {
            autoFollowStream = true
            kotlinx.coroutines.yield()
            val total = activeListState.layoutInfo.totalItemsCount
            if (total > 0) {
                try {
                    activeListState.animateScrollToItem((total - 1).coerceAtLeast(0))
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {}
            }
        }
    }

    // Follow streaming text smoothly only when user has not scrolled up
    LaunchedEffect(streamingMessage?.text?.length, isLoading, is3DViewMode) {
        if (!isGeminiLiveActive && autoFollowStream && !activeListState.isScrollInProgress) {
            kotlinx.coroutines.yield()
            val total = activeListState.layoutInfo.totalItemsCount
            if (total > 0) {
                try {
                    activeListState.scrollToItem((total - 1).coerceAtLeast(0))
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {}
            }
        }
    }

    // Audio record permission launcher for Gemini Live call
    val geminiLivePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startGeminiLiveCall()
        } else {
            Toast.makeText(context, if (appLanguage == AppLanguage.ARABIC) "إذن الميكروفون مطلوب للتفاعل الصوتي" else "Microphone permission required for voice interaction", Toast.LENGTH_SHORT).show()
        }
    }

    // Audio record permission launcher for voice typing
    val voiceTypingPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startVoiceTyping()
        } else {
            Toast.makeText(context, "Audio permission required for voice typing", Toast.LENGTH_SHORT).show()
        }
    }

    // Android Photo Picker launcher for multimodal analysis (clamped to <= 1536px to prevent OOM)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val maxDimension = 1536
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        val width = info.size.width
                        val height = info.size.height
                        if (width > maxDimension || height > maxDimension) {
                            val scale = maxDimension.toFloat() / maxOf(width, height).toFloat()
                            decoder.setTargetSize(
                                (width * scale).toInt().coerceAtLeast(1),
                                (height * scale).toInt().coerceAtLeast(1)
                            )
                        }
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        decoder.isMutableRequired = true
                    }
                } else {
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOpts)
                    }
                    var sampleSize = 1
                    while (
                        boundsOpts.outWidth / sampleSize > maxDimension ||
                        boundsOpts.outHeight / sampleSize > maxDimension
                    ) {
                        sampleSize *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    } ?: throw IllegalStateException("Unable to open image stream")
                }
                viewModel.attachImage(bitmap)
                Toast.makeText(context, "Image attached for analysis", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Could not load image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val appLayoutDirection = if (appLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides appLayoutDirection
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (!isGeminiLiveActive) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                drawerContent = {
                    SideMenuDrawer(
                        userProfile = userProfile,
                        hasPersonalApiKey = customApiKey.isNotBlank(),
                        sessions = sessions,
                        currentSessionId = currentSessionId,
                        selectedGem = selectedGem,
                        onSelectGem = { gemId -> viewModel.selectGem(gemId) },
                        appLanguage = appLanguage,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSelectSession = { sid -> viewModel.switchSession(sid) },
                        onDeleteSession = { sid -> viewModel.deleteSession(sid) },
                        onClearAllChats = { viewModel.clearAllConversations() },
                        isSearchGroundingEnabled = isSearchGroundingEnabled,
                        onToggleSearchGrounding = { viewModel.toggleSearchGrounding() },
                        onOpenAuthDialog = { showAuthDialog = true },
                        onSignOut = { viewModel.signOut() },
                        onOpenContactDialog = { showContactDialog = true },
                        onOpenSettingsDialog = { showSettingsDialog = true },
                        onOpenApiKeyDialog = { showApiKeyDialog = true },
                        onOpenRagDialog = { selectedTab = AlphaGoTab.LIBRARY },
                        onOpen3DArtifactsDialog = {},
                        onNewChatClick = {
                            selectedTab = AlphaGoTab.HOME
                            viewModel.startNewSession()
                        },
                        onVoiceCallClick = {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                viewModel.startGeminiLiveCall()
                            } else {
                                geminiLivePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        onCloseDrawer = {
                            coroutineScope.launch { drawerState.close() }
                        },
                        quizXpScore = quizXpScore,
                        onSelectTab = { tab -> selectedTab = tab },
                        onOpenPrep2Game = { showPrep2GameDialog = true },
                        showPrep2Game = showPrep2GameEntry
                    )
                }
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides appLayoutDirection) {
                LiquidGlassBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            RamsesHeader(
                                hasPersonalApiKey = customApiKey.isNotBlank(),
                                userProfile = userProfile,
                                appLanguage = appLanguage,
                                selectedModelName = selectedModel,
                                onModelClick = { showModelSelectorDialog = true },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onProfileClick = { showAuthDialog = true },
                                onOpen3DArtifactsClick = {},
                                is3DAvatarMode = is3DViewMode,
                                onToggle3DAvatarMode = { viewModel.toggle3DViewMode() },
                                onApiKeyClick = { showApiKeyDialog = true },
                                onMenuClick = {
                                    coroutineScope.launch { drawerState.open() }
                                },
                                onLogoClick = { selectedTab = AlphaGoTab.HOME }
                            )
                        },
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (selectedTab == AlphaGoTab.HOME) {
                            RamsesInputBar(
                                inputText = inputText,
                                onInputTextChanged = { inputText = it },
                                onSendMessage = { text ->
                                    viewModel.sendMessage(text)
                                    inputText = ""
                                },
                                onAttachClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onMicVoiceTypingClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (hasPermission) {
                                        if (isVoiceTyping) {
                                            viewModel.stopVoiceTyping()
                                        } else {
                                            viewModel.startVoiceTyping()
                                        }
                                    } else {
                                        voiceTypingPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                onGeminiLiveClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (hasPermission) {
                                        viewModel.startGeminiLiveCall()
                                    } else {
                                        geminiLivePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                selectedImageBitmap = selectedImageBitmap,
                                onClearAttachedImage = { viewModel.clearAttachedImage() },
                                isListeningVoiceTyping = isVoiceTyping,
                                isSearchGroundingEnabled = isSearchGroundingEnabled,
                                onToggleSearchGrounding = { viewModel.toggleSearchGrounding() },
                                onOpenRagDialog = { selectedTab = AlphaGoTab.LIBRARY },
                                appLanguage = appLanguage
                            )
                        }
                        AlphaGoBottomBar(
                            selectedTab = selectedTab,
                            appLanguage = appLanguage,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        AlphaGoTab.QUIZZES -> {
                            QuizzesTabView(
                                appLanguage = appLanguage,
                                xpScore = quizXpScore,
                                quizQuestions = quizQuestions,
                                cloudRagBooks = cloudRagBooks,
                                curriculumBooks = curriculumRagBooks,
                                curriculumFolders = curriculumRagFolders,
                                selectedBookId = selectedQuizBookId,
                                isGeneratingQuiz = isGeneratingQuiz,
                                quizGenerationError = quizGenerationError,
                                onSelectBookFilter = { bookId -> viewModel.selectQuizBookFilter(bookId) },
                                onGenerateQuizFromBooks = { bookId -> viewModel.generateQuizFromBooks(bookId) },
                                onGenerateCurriculumQuiz = { bookId, unitCat ->
                                    viewModel.generateQuizFromBooks(bookId = bookId, unitCategory = unitCat)
                                },
                                onResetQuiz = { viewModel.clearQuiz() },
                                onEarnXp = { points -> viewModel.addQuizXp(points) },
                                onAskAlphaGoAboutQuiz = { prompt ->
                                    selectedTab = AlphaGoTab.HOME
                                    viewModel.sendMessage(prompt)
                                },
                                onGoToLibrary = { selectedTab = AlphaGoTab.LIBRARY },
                                onOpenPrep2Game = { showPrep2GameDialog = true },
                                showUploadLibraryPrompt = showLibraryUploadAndServerControls,
                                showPrep2Game = showPrep2GameEntry
                            )
                        }
                        AlphaGoTab.VIDEOS -> {
                            VideosTabView(
                                appLanguage = appLanguage,
                                videos = videos,
                                uploadState = videoUploadState,
                                currentUid = currentUid,
                                isUserSignedIn = userProfile.isSignedIn,
                                onSignInClick = { showAuthDialog = true },
                                onUploadVideo = { uri, title, desc, isShared ->
                                    viewModel.uploadVideo(uri, title, desc, isShared) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                onDeleteVideo = { video ->
                                    viewModel.deleteVideo(video) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onResetUploadState = { viewModel.resetVideoUploadState() },
                                onAskAlphaGoAboutVideo = { prompt ->
                                    selectedTab = AlphaGoTab.HOME
                                    viewModel.sendMessage(prompt)
                                },
                                curriculumBooks = curriculumRagBooks,
                                curriculumFolders = curriculumRagFolders,
                                showUploadControls = showVideoUploadControls
                            )
                        }
                        AlphaGoTab.LIBRARY -> {
                            LibraryTabView(
                                appLanguage = appLanguage,
                                cloudRagBooks = cloudRagBooks,
                                curriculumBooks = curriculumRagBooks,
                                cloudRagSyncState = cloudRagSyncState,
                                currentUid = currentUid,
                                isUserSignedIn = userProfile.isSignedIn,
                                onSignInClick = { showAuthDialog = true },
                                onUploadAndConvertPdfs = { uris ->
                                    viewModel.convertAndUploadPdfsToCloudFirebase(uris) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                onDeleteBook = { book ->
                                    viewModel.deleteCloudBook(book.bookId) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onOpenFullRagHub = { showRagDialog = true },
                                onOpenCurriculumReader = { book -> activeCurriculumBook = book },
                                onSyncCurriculumToCloud = { bookId ->
                                    viewModel.syncCurriculumToCloud(bookId) { _, msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                onOpenPrep2Game = { showPrep2GameDialog = true },
                                onAskAlphaGoAboutBook = { prompt ->
                                    selectedTab = AlphaGoTab.HOME
                                    viewModel.sendMessage(prompt)
                                },
                                showUploadAndServerControls = showLibraryUploadAndServerControls,
                                showBookDownloadControls = showBookDownloadControls,
                                showCloudUploadedBooks = showLibraryUploadAndServerControls,
                                showPrep2Game = showPrep2GameEntry
                            )
                        }
                        AlphaGoTab.HOME -> {
                            val hasMessages = messages.isNotEmpty() || streamingMessage != null
                            val suppressCharacterOverlay =
                                showBrandIntroSplash ||
                                    showOpeningSplash ||
                                    isGeminiLiveActive ||
                                    drawerState.isOpen ||
                                    drawerState.currentValue == DrawerValue.Open ||
                                    drawerState.targetValue == DrawerValue.Open ||
                                    showAuthDialog ||
                                    showApiKeyDialog ||
                                    showRagDialog ||
                                    showPrep2GameDialog ||
                                    activeCurriculumBook != null ||
                                    showModelSelectorDialog ||
                                    showContactDialog ||
                                    showSettingsDialog ||
                                    showAnimationLibraryDialog

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                if (!hasMessages) {
                                    BoxWithConstraints(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        val adaptiveStageHeight = (maxHeight * 0.96f).coerceIn(300.dp, 680.dp)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 2.dp, vertical = 0.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AlphaGoGlbStageCard(
                                                appLanguage = appLanguage,
                                                speechLanguage = effectiveSpeechLanguage,
                                                catalog = animationCatalog,
                                                activeAnimation = activeCharacterAnimation,
                                                facialProfile = activeFacialProfile,
                                                playbackSpeed = characterPlaybackSpeed,
                                                isSpeaking = isModelSpeakingNow,
                                                rmsDb = liveRmsDb,
                                                spokenWord = effectiveSpokenWord,
                                                spokenPhrase = effectiveSpokenPhrase,
                                                stageHeight = adaptiveStageHeight,
                                                showPurpleStageCard = showHomeAnimationWidgets,
                                                showAnimationControls = showHomeAnimationWidgets,
                                                showGradeSection = showHomeAnimationWidgets,
                                                mountCharacterViewport = !isGeminiLiveActive && !showOpeningSplash && !showBrandIntroSplash,
                                                suppressOverlay = suppressCharacterOverlay,
                                                onSelectAnimation = { entry ->
                                                    lastManualActionAtMs = System.currentTimeMillis()
                                                    activeAnimGlbIndex = entry.glbIndex
                                                    choreographedFacialId = entry.facialExpression
                                                },
                                                onTapCharacter = {
                                                    lastManualActionAtMs = System.currentTimeMillis()
                                                    val nextId = tapReactionIds[tapReactionIndex % tapReactionIds.size]
                                                    tapReactionIndex += 1
                                                    animationCatalog.findById(nextId)?.let {
                                                        activeAnimGlbIndex = it.glbIndex
                                                        choreographedFacialId = it.facialExpression
                                                    }
                                                    if (!isGeminiLiveActive && !isLoading) {
                                                        viewModel.playHiroTapClip()
                                                    }
                                                },
                                                onDoubleTapCharacter = {
                                                    lastManualActionAtMs = System.currentTimeMillis()
                                                    val nextId = doubleTapActionIds[doubleTapReactionIndex % doubleTapActionIds.size]
                                                    doubleTapReactionIndex += 1
                                                    animationCatalog.findById(nextId)?.let {
                                                        activeAnimGlbIndex = it.glbIndex
                                                        choreographedFacialId = it.facialExpression
                                                    }
                                                },
                                                onOneShotFinished = {
                                                    if (isModelSpeakingNow) {
                                                        choreoSegmentIndex += 1
                                                        val cue = CharacterSpeechChoreographer.pickForSpokenSegment(
                                                            catalog = animationCatalog,
                                                            phrase = effectiveSpokenPhrase,
                                                            word = effectiveSpokenWord,
                                                            fullText = effectiveFullSpeech,
                                                            segmentIndex = choreoSegmentIndex,
                                                            appLanguage = effectiveSpeechLanguage
                                                        )
                                                        activeAnimGlbIndex = cue.animation.glbIndex
                                                        choreographedFacialId = cue.facialExpressionId
                                                    } else {
                                                        animationCatalog.findById("Idle_Normal")?.let {
                                                            activeAnimGlbIndex = it.glbIndex
                                                            choreographedFacialId = it.facialExpression
                                                        }
                                                    }
                                                },
                                                onOpenAnimationLibrary = { showAnimationLibraryDialog = true },
                                                selectedGrade = selectedGrade,
                                                onSelectGrade = { grade ->
                                                    selectedGrade = grade
                                                    uiPrefs.edit().putString("selected_grade", grade).apply()
                                                },
                                                hasPrep1Curriculum = curriculumRagBooks.any {
                                                    it.bookId == com.example.service.BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID
                                                },
                                                onOpenPrep1Curriculum = {
                                                    curriculumRagBooks.firstOrNull {
                                                        it.bookId == com.example.service.BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID
                                                    }?.let { book ->
                                                        activeCurriculumBook = book
                                                    }
                                                },
                                                hasPrep2Curriculum = curriculumRagBooks.any {
                                                    it.bookId == com.example.service.BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID
                                                },
                                                onOpenPrep2Curriculum = {
                                                    curriculumRagBooks.firstOrNull {
                                                        it.bookId == com.example.service.BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID
                                                    }?.let { book ->
                                                        activeCurriculumBook = book
                                                    }
                                                },
                                                hasPrep3Curriculum = curriculumRagBooks.any {
                                                    it.bookId == com.example.service.BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID
                                                },
                                                onOpenPrep3Curriculum = {
                                                    curriculumRagBooks.firstOrNull {
                                                        it.bookId == com.example.service.BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID
                                                    }?.let { book ->
                                                        activeCurriculumBook = book
                                                    }
                                                },
                                                onOpenPrep2Game = { showPrep2GameDialog = true }
                                            )
                                        }
                                    }
                                } else {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        if (showHomeAnimationWidgets) {
                                            // Collapsible interactive 3D Character Bar during active chat (hidden, preserved in code)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .padding(bottom = 6.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color(0xAA26133D))
                                                    .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                                    .clickable { isHomeChatCharacterExpanded = !isHomeChatCharacterExpanded }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = activeCharacterAnimation?.let {
                                                        val lbl = if (appLanguage == AppLanguage.ARABIC) it.labelAr else it.labelEn
                                                        "3D • $lbl (${it.glbIndex + 1}/159)"
                                                    } ?: "3D Character (159)",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = GoldAccent,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(Color(0x55160A24))
                                                        .clickable { showAnimationLibraryDialog = true }
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (appLanguage == AppLanguage.ARABIC) "159 حركة" else "159 Anims",
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        color = EgyptianCyan
                                                    )
                                                }
                                            }
                                        }

                                        if ((!showHomeAnimationWidgets || isHomeChatCharacterExpanded) && !isGeminiLiveActive) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(268.dp)
                                                    .padding(bottom = 4.dp)
                                            ) {
                                                InteractiveCharacter3DView(
                                                    activeAnimation = activeCharacterAnimation,
                                                    facialProfile = activeFacialProfile,
                                                    appLanguage = appLanguage,
                                                    speechLanguage = effectiveSpeechLanguage,
                                                    playbackSpeed = characterPlaybackSpeed,
                                                    isSpeaking = isModelSpeakingNow,
                                                    rmsDb = liveRmsDb,
                                                    spokenWord = effectiveSpokenWord,
                                                    spokenPhrase = effectiveSpokenPhrase,
                                                    transparentStage = !showHomeAnimationWidgets,
                                                    showControlBar = showHomeAnimationWidgets,
                                                    suppressOverlay = suppressCharacterOverlay,
                                                    onTapCharacter = {
                                                        lastManualActionAtMs = System.currentTimeMillis()
                                                        val nextId = tapReactionIds[tapReactionIndex % tapReactionIds.size]
                                                        tapReactionIndex += 1
                                                        animationCatalog.findById(nextId)?.let {
                                                            activeAnimGlbIndex = it.glbIndex
                                                            choreographedFacialId = it.facialExpression
                                                        }
                                                        if (!isGeminiLiveActive && !isLoading) {
                                                            viewModel.playHiroTapClip()
                                                        }
                                                    },
                                                    onDoubleTapCharacter = {
                                                        lastManualActionAtMs = System.currentTimeMillis()
                                                        val nextId = doubleTapActionIds[doubleTapReactionIndex % doubleTapActionIds.size]
                                                        doubleTapReactionIndex += 1
                                                        animationCatalog.findById(nextId)?.let {
                                                            activeAnimGlbIndex = it.glbIndex
                                                            choreographedFacialId = it.facialExpression
                                                        }
                                                    },
                                                    onOneShotFinished = {
                                                        if (isModelSpeakingNow) {
                                                            choreoSegmentIndex += 1
                                                            val cue = CharacterSpeechChoreographer.pickForSpokenSegment(
                                                                catalog = animationCatalog,
                                                                phrase = effectiveSpokenPhrase,
                                                                word = effectiveSpokenWord,
                                                                fullText = effectiveFullSpeech,
                                                                segmentIndex = choreoSegmentIndex,
                                                                appLanguage = effectiveSpeechLanguage
                                                            )
                                                            activeAnimGlbIndex = cue.animation.glbIndex
                                                            choreographedFacialId = cue.facialExpressionId
                                                        } else {
                                                            animationCatalog.findById("Idle_Normal")?.let {
                                                                activeAnimGlbIndex = it.glbIndex
                                                                choreographedFacialId = it.facialExpression
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxSize(),
                                                    sceneSlot = "shared_alpha_go_character"
                                                )
                                            }
                                        }

                                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        val allDisplayedMessages = remember(messages, streamingMessage) {
                                            val streamMsg = streamingMessage
                                            val combined = if (
                                                streamMsg != null &&
                                                messages.none { it.id == streamMsg.id || "streaming_${it.id}" == streamMsg.id }
                                            ) {
                                                messages + streamMsg
                                            } else {
                                                messages
                                            }
                                            combined.distinctBy { it.id }
                                        }

                                        Box(modifier = Modifier.fillMaxSize()) {
                                            LazyColumn(
                                                state = homeListState,
                                                modifier = Modifier.fillMaxSize(),
                                                contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                items(allDisplayedMessages, key = { it.id }) { message ->
                                                    ChatMessageBubble(
                                                        message = message,
                                                        appLanguage = appLanguage,
                                                        onSpeakClick = { textToSpeak ->
                                                            viewModel.speakMessage(textToSpeak)
                                                        },
                                                        onOpenApiKeyClick = {
                                                            showApiKeyDialog = true
                                                        },
                                                        onRetryClick = {
                                                            val lastUserMessage = messages.findLast { it.sender == MessageSender.USER }
                                                            if (lastUserMessage != null) {
                                                                viewModel.sendMessage(lastUserMessage.text)
                                                            }
                                                        },
                                                        onDismissErrorClick = {
                                                            viewModel.deleteMessage(message.id)
                                                        }
                                                    )
                                                }

                                                if (isLoading && streamingMessage == null) {
                                                    item {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 8.dp),
                                                            horizontalArrangement = Arrangement.Start,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(16.dp))
                                                                    .background(SurfaceGlass)
                                                                    .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                                            ) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    CircularProgressIndicator(
                                                                        modifier = Modifier.size(16.dp),
                                                                        color = RoyalGold,
                                                                        strokeWidth = 2.dp
                                                                    )
                                                                    Spacer(modifier = Modifier.width(8.dp))
                                                                    Text(
                                                                        text = com.example.data.model.AppStrings.thinkingMessage(appLanguage, false),
                                                                        fontFamily = AmiriFontFamily,
                                                                        fontSize = 13.sp,
                                                                        color = RoyalGold
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                item(key = "chat_bottom_anchor_home") {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                }
                                            }

                                            androidx.compose.animation.AnimatedVisibility(
                                                visible = canScrollDown,
                                                enter = fadeIn(),
                                                exit = fadeOut(),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(end = 8.dp, bottom = 8.dp)
                                            ) {
                                                SmallFloatingActionButton(
                                                    onClick = {
                                                        autoFollowStream = true
                                                        coroutineScope.launch {
                                                            val total = homeListState.layoutInfo.totalItemsCount
                                                            if (total > 0) {
                                                                try {
                                                                    homeListState.animateScrollToItem((total - 1).coerceAtLeast(0))
                                                                } catch (e: kotlinx.coroutines.CancellationException) {
                                                                    throw e
                                                                } catch (_: Exception) {}
                                                            }
                                                        }
                                                    },
                                                    shape = CircleShape,
                                                    containerColor = RoyalGold,
                                                    contentColor = PharaonicMidnight,
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("scroll_to_bottom_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.KeyboardArrowDown,
                                                        contentDescription = stringResource(R.string.scroll_to_bottom_desc)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
            }
                }
                }
            }
                }
            }

            // Full-Screen Full-Duplex Gemini Live Voice Overlay - Above Drawer & Scaffold
            if (isGeminiLiveActive) {
                val liveSpeech = liveModelSpeechTranscript.takeIf { it.isNotBlank() }
                    ?: streamingMessage?.text?.takeIf { it.isNotBlank() }
                    ?: messages.lastOrNull { it.sender == com.example.data.model.MessageSender.RAMSES }?.text
                    ?: ""

                GeminiLiveVoiceScreen(
                    voiceCallState = voiceCallState,
                    lastTranscript = currentVoiceTranscript,
                    lastRamsesSpeech = liveSpeech,
                    rmsDb = liveRmsDb,
                    appLanguage = appLanguage,
                    speechLanguage = effectiveSpeechLanguage,
                    activeAnimation = activeCharacterAnimation,
                    facialProfile = activeFacialProfile,
                    playbackSpeed = characterPlaybackSpeed,
                    spokenWord = effectiveSpokenWord,
                    spokenPhrase = effectiveSpokenPhrase,
                    onTapCharacter = {
                        lastManualActionAtMs = System.currentTimeMillis()
                        val nextId = tapReactionIds[tapReactionIndex % tapReactionIds.size]
                        tapReactionIndex += 1
                        animationCatalog.findById(nextId)?.let {
                            activeAnimGlbIndex = it.glbIndex
                            choreographedFacialId = it.facialExpression
                        }
                    },
                    onDoubleTapCharacter = {
                        lastManualActionAtMs = System.currentTimeMillis()
                        val nextId = doubleTapActionIds[doubleTapReactionIndex % doubleTapActionIds.size]
                        doubleTapReactionIndex += 1
                        animationCatalog.findById(nextId)?.let {
                            activeAnimGlbIndex = it.glbIndex
                            choreographedFacialId = it.facialExpression
                        }
                    },
                    onOneShotFinished = {
                        if (isModelSpeakingNow) {
                            choreoSegmentIndex += 1
                            val cue = CharacterSpeechChoreographer.pickForSpokenSegment(
                                catalog = animationCatalog,
                                phrase = effectiveSpokenPhrase,
                                word = effectiveSpokenWord,
                                fullText = effectiveFullSpeech,
                                segmentIndex = choreoSegmentIndex,
                                appLanguage = effectiveSpeechLanguage
                            )
                            activeAnimGlbIndex = cue.animation.glbIndex
                            choreographedFacialId = cue.facialExpressionId
                        } else {
                            animationCatalog.findById("Idle_Normal")?.let {
                                activeAnimGlbIndex = it.glbIndex
                                choreographedFacialId = it.facialExpression
                            }
                        }
                    },
                    rigConfig = avatarRigConfig,
                    selectedGem = selectedGem,
                    isNativeLiveConnected = liveConnectionStatus == GeminiLiveWebSocketClient.LiveConnectionStatus.CONNECTED,
                    isConnectingLive = liveConnectionStatus == GeminiLiveWebSocketClient.LiveConnectionStatus.CONNECTING,
                    isMicMuted = isLiveMicMuted,
                    isSpeakerMuted = isLiveSpeakerMuted,
                    onToggleMicMute = { viewModel.toggleLiveMicMute() },
                    onToggleSpeakerMute = { viewModel.toggleLiveSpeakerMute() },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onStartListening = { viewModel.startListeningForGeminiLive() },
                    onStopListening = { viewModel.stopListeningForGeminiLive() },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onQuickPromptClick = { prompt -> viewModel.sendLiveVoicePrompt(prompt) },
                    onEndCall = { viewModel.endGeminiLiveCall() }
                )
            }

            // Contact Us Dialog (from Control Center drawer)
            if (showContactDialog) {
                ContactUsDialog(
                    appLanguage = appLanguage,
                    onDismiss = { showContactDialog = false }
                )
            }

            // App Settings Dialog (from Control Center drawer)
            if (showSettingsDialog) {
                AppSettingsDialog(
                    appLanguage = appLanguage,
                    hasPersonalApiKey = customApiKey.isNotBlank(),
                    isSearchGroundingEnabled = isSearchGroundingEnabled,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleSearchGrounding = { viewModel.toggleSearchGrounding() },
                    onOpenApiKeyDialog = { showApiKeyDialog = true },
                    onStartVoiceCall = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            viewModel.startGeminiLiveCall()
                        } else {
                            geminiLivePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onNewChatClick = {
                        selectedTab = AlphaGoTab.HOME
                        viewModel.startNewSession()
                    },
                    onClearAllChats = { viewModel.clearAllConversations() },
                    onDismiss = { showSettingsDialog = false }
                )
            }

            // Google Sign-In & Profile Account Dialog
            if (showAuthDialog) {
                AuthSignInDialog(
                    userProfile = userProfile,
                    hasPersonalApiKey = customApiKey.isNotBlank(),
                    onSignInWithGoogle = { email, name ->
                        viewModel.signInWithGoogle(email, name)
                    },
                    onSignInWithApple = { email, name ->
                        viewModel.signInWithApple(email, name)
                    },
                    onSignOut = { viewModel.signOut() },
                    onDismiss = { showAuthDialog = false },
                    onGoogleSignInClick = {
                        val act = context as? android.app.Activity
                        if (act != null) {
                            viewModel.launchGoogleSignIn(act) { success, errorMsg ->
                                if (success) {
                                    showAuthDialog = false
                                    Toast.makeText(
                                        context,
                                        if (appLanguage == AppLanguage.ARABIC) "تم تسجيل الدخول بنجاح عبر Google" else "Successfully signed in with Google",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else if (errorMsg != null) {
                                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    onOpenApiKeyDialog = { showApiKeyDialog = true },
                    onUpdateLocalProfile = { name, uri ->
                        viewModel.updateLocalUserProfile(name, uri)
                    }
                )
            }

            // Dedicated API Key & Profile Photo Management Dialog
            if (showApiKeyDialog) {
                ApiKeyManagementDialog(
                    currentApiKey = customApiKey,
                    userProfile = userProfile,
                    onSaveApiKey = { newKey ->
                        viewModel.setCustomApiKey(newKey)
                    },
                    onUpdateLocalProfile = { name, uri ->
                        viewModel.updateLocalUserProfile(name, uri)
                    },
                    onDismiss = { showApiKeyDialog = false },
                    appLanguage = appLanguage
                )
            }

            // RAG Knowledge Dialog
            if (showRagDialog) {
                RagKnowledgeDialog(
                    documents = ragDocuments,
                    onAddDocument = { title, content, cat ->
                        viewModel.addRagDocument(title, content, cat)
                    },
                    onToggleDocument = { doc ->
                        viewModel.toggleRagDocument(doc)
                    },
                    onDeleteDocument = { id ->
                        viewModel.deleteRagDocument(id)
                    },
                    onDismiss = { showRagDialog = false },
                    pipelineState = fileSearchPipelineState,
                    linkedInstance = linkedSearchInstance,
                    searchConfig = searchInstanceConfig,
                    onUploadPdfUris = { uris ->
                        viewModel.uploadPdfBooksToCloudAndLink(uris) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSaveSearchConfig = { updatedCfg ->
                        viewModel.updateSearchInstanceConfig(updatedCfg)
                    },
                    cloudRagBooks = cloudRagBooks,
                    cloudRagFolders = cloudRagFolders,
                    cloudRagSyncState = cloudRagSyncState,
                    isUserSignedIn = userProfile.isSignedIn,
                    onSignInClick = {
                        showRagDialog = false
                        showAuthDialog = true
                    },
                    onConvertPdfUrisToCloud = { uris ->
                        viewModel.convertAndUploadPdfsToCloudFirebase(uris) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    },
                    onLoadFolderChunks = { folderId, callback ->
                        viewModel.loadChunksForFolderPreview(folderId, callback)
                    }
                )
            }

            // Curriculum Study Reader Dialog (Pre-converted RAG Lessons & Study Paragraphs)
            activeCurriculumBook?.let { cBook ->
                val bookFolders = remember(curriculumRagFolders, cBook.bookId) {
                    curriculumRagFolders.filter { it.bookId == cBook.bookId }
                }
                val allBookChunks = remember(cBook.bookId) {
                    com.example.service.BundledCurriculumRagProvider.getAllCurriculumChunks(context, cBook.bookId)
                }
                val isSyncedToCloud = remember(cloudRagBooks, cBook.bookId) {
                    cloudRagBooks.any { it.bookId == cBook.bookId }
                }
                CurriculumRagReaderDialog(
                    appLanguage = appLanguage,
                    book = cBook,
                    folders = bookFolders,
                    getChunksForFolder = { fId -> viewModel.getCurriculumChunksForFolder(fId) },
                    allChunks = allBookChunks,
                    isAlreadySyncedToCloud = isSyncedToCloud,
                    isUserSignedIn = userProfile.isSignedIn,
                    onSyncToCloud = {
                        if (!userProfile.isSignedIn) {
                            activeCurriculumBook = null
                            showAuthDialog = true
                        } else {
                            viewModel.syncCurriculumToCloud(cBook.bookId) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onAskAlphaGo = { prompt ->
                        activeCurriculumBook = null
                        selectedTab = AlphaGoTab.HOME
                        viewModel.sendMessage(prompt)
                    },
                    onStartLessonQuiz = { bookId, folderId ->
                        activeCurriculumBook = null
                        selectedTab = AlphaGoTab.QUIZZES
                        viewModel.generateQuizFromBooks(bookId = bookId, folderId = folderId)
                    },
                    onSpeakParagraph = { textToSpeak ->
                        viewModel.speakMessage(textToSpeak)
                    },
                    onDismiss = { activeCurriculumBook = null },
                    showCloudSyncButton = showLibraryUploadAndServerControls
                )
            }

            if (showPrep2GameDialog) {
                Prep2GameDialog(
                    appLanguage = appLanguage,
                    progress = prep2GameProgress,
                    leaderboard = prep2Leaderboard,
                    aiBonusQuestions = prep2AiBonusQuestions,
                    isGeneratingAiRound = isGeneratingPrep2AiRound,
                    syncStatusMessage = prep2GameSyncStatus,
                    isUserSignedIn = userProfile.isSignedIn,
                    currentUid = currentUid,
                    onGetRagHint = { chunkId -> viewModel.getPrep2RagHint(chunkId) },
                    onStageFinished = { worldId, starsEarned, scoreEarned, correctCount, answeredCount, maxStreak ->
                        viewModel.recordPrep2StageResult(
                            worldId = worldId,
                            starsEarned = starsEarned,
                            scoreEarned = scoreEarned,
                            correctCount = correctCount,
                            answeredCount = answeredCount,
                            maxStreak = maxStreak
                        )
                    },
                    onGenerateAiRound = { viewModel.generatePrep2AiChallengeRound() },
                    onSyncNow = {
                        if (!userProfile.isSignedIn) {
                            showAuthDialog = true
                        } else {
                            viewModel.syncPrep2GameNow()
                        }
                    },
                    onSignInClick = { showAuthDialog = true },
                    onOpenPrep2Book = {
                        showPrep2GameDialog = false
                        curriculumRagBooks.firstOrNull {
                            it.bookId == com.example.service.BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID
                        }?.let { prep2Book ->
                            activeCurriculumBook = prep2Book
                        } ?: run {
                            selectedTab = AlphaGoTab.LIBRARY
                        }
                    },
                    onAskAlphaGo = { prompt ->
                        showPrep2GameDialog = false
                        selectedTab = AlphaGoTab.HOME
                        viewModel.sendMessage(prompt)
                    },
                    onDismiss = { showPrep2GameDialog = false }
                )
            }

            // Google Gemini Model Selector Dialog (3.1 Flash Lite vs 3.8 Flash)
            if (showModelSelectorDialog) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showModelSelectorDialog = false }
                ) {
                    androidx.compose.material3.Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF1E1F20),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF333538)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFF8AB4F8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (appLanguage == AppLanguage.ARABIC) "اختيار نموذج Gemini" else "Select Gemini Model",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = { showModelSelectorDialog = false },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Option 1: Gemini 3.1 Flash Lite (Sub-second ~0.5s TTFT)
                            val isFastFlash = selectedModel != "gemini-3.8-flash"
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isFastFlash) Color(0x334285F4) else Color(0xFF282A2C))
                                    .border(1.dp, if (isFastFlash) Color(0xFF8AB4F8) else Color(0xFF3C4043), RoundedCornerShape(16.dp))
                                    .clickable {
                                        viewModel.selectModel("gemini-3.1-flash-lite")
                                        showModelSelectorDialog = false
                                    }
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Gemini 3.1 Flash Lite",
                                            fontFamily = CinzelFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (appLanguage == AppLanguage.ARABIC) "موصى به • فائق السرعة" else "Recommended • Ultra Fast",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 11.sp,
                                            color = Color(0xFF8AB4F8)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (appLanguage == AppLanguage.ARABIC) "أسرع استجابة لحظية للمحادثات اليومية والبرمجة والمكالمات الصوتية المباشرة." else "Fastest sub-second responses for daily chats, coding, and live stream voice calls.",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Option 2: Gemini 3.8 Flash
                            val is38Flash = selectedModel == "gemini-3.8-flash"
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (is38Flash) Color(0x334285F4) else Color(0xFF282A2C))
                                    .border(1.dp, if (is38Flash) Color(0xFF8AB4F8) else Color(0xFF3C4043), RoundedCornerShape(16.dp))
                                    .clickable {
                                        viewModel.selectModel("gemini-3.8-flash")
                                        showModelSelectorDialog = false
                                    }
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Gemini 3.8 Flash",
                                            fontFamily = CinzelFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (appLanguage == AppLanguage.ARABIC) "تفكير عميق • Firebase AI" else "Deep Reasoning • Firebase AI",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 11.sp,
                                            color = Color(0xFFF59E0B)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (appLanguage == AppLanguage.ARABIC) "الأفضل في التحليل التاريخي العميق، فهرسة كتب الـ RAG السحابية، والبحوث المفصلة." else "Best for deep Egyptology synthesis, Cloud Firebase RAG analysis, and detailed research.",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-Screen 159-Animation Library & Expressions Dialog
            if (showAnimationLibraryDialog) {
                AnimationLibraryDialog(
                    catalog = animationCatalog,
                    activeAnimation = activeCharacterAnimation,
                    selectedFacialOverrideId = facialOverrideId,
                    playbackSpeed = characterPlaybackSpeed,
                    appLanguage = appLanguage,
                    onSelectAnimation = { entry ->
                        activeAnimGlbIndex = entry.glbIndex
                    },
                    onSelectFacialOverride = { exprId ->
                        facialOverrideId = exprId
                    },
                    onSelectSpeed = { spd ->
                        characterPlaybackSpeed = spd
                    },
                    onDismiss = { showAnimationLibraryDialog = false }
                )
            }

            // Step 3: IMG_1049 Welcome Screen with "ابدأ الآن" CTA
            AnimatedVisibility(
                visible = !showBrandIntroSplash && showOpeningSplash,
                enter = fadeIn(animationSpec = tween(220)),
                exit = fadeOut(animationSpec = tween(320))
            ) {
                WelcomeJourneyScreen(
                    appLanguage = appLanguage,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onStartJourney = {
                        showOpeningSplash = false
                        viewModel.playHiroWelcomeClip()
                    }
                )
            }

            // Step 2: Branded Intro Splash Screen (E0DCBD62) shown right when app opens
            AnimatedVisibility(
                visible = showBrandIntroSplash,
                enter = fadeIn(animationSpec = tween(120)),
                exit = fadeOut(animationSpec = tween(320))
            ) {
                BrandIntroSplashScreen(
                    appLanguage = appLanguage,
                    onFinished = { showBrandIntroSplash = false }
                )
            }
        }
    }
}
