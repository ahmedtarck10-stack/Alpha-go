package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.Prep2ChallengeType
import com.example.data.model.Prep2GameProgress
import com.example.data.model.Prep2GameQuestion
import com.example.data.model.Prep2GameWorld
import com.example.data.model.Prep2LeaderboardEntry
import com.example.service.Prep2GameContentProvider
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CosmicBg
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicDark
import com.example.ui.theme.CosmicLight
import com.example.ui.theme.EgyptianCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

private enum class Prep2GameSubTab {
    WORLDS,
    ARENA,
    LEADERBOARD
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Prep2GameDialog(
    appLanguage: AppLanguage,
    progress: Prep2GameProgress,
    leaderboard: List<Prep2LeaderboardEntry>,
    aiBonusQuestions: List<Prep2GameQuestion>,
    isGeneratingAiRound: Boolean,
    syncStatusMessage: String?,
    isUserSignedIn: Boolean,
    currentUid: String?,
    onGetRagHint: (chunkId: String) -> String,
    onStageFinished: (
        worldId: String,
        starsEarned: Int,
        scoreEarned: Int,
        correctCount: Int,
        answeredCount: Int,
        maxStreak: Int
    ) -> Unit,
    onGenerateAiRound: () -> Unit,
    onSyncNow: () -> Unit,
    onSignInClick: () -> Unit,
    onOpenPrep2Book: () -> Unit,
    onAskAlphaGo: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = appLanguage == AppLanguage.ARABIC
    var subTab by rememberSaveable { mutableStateOf(Prep2GameSubTab.WORLDS) }
    var activeWorldId by rememberSaveable { mutableStateOf("world_1") }
    var activeQuestions by remember { mutableStateOf<List<Prep2GameQuestion>>(Prep2GameContentProvider.getQuestionsForWorld("world_1")) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableIntStateOf(-1) }
    var hearts by rememberSaveable { mutableIntStateOf(3) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var runMaxStreak by rememberSaveable { mutableIntStateOf(0) }
    var runScore by rememberSaveable { mutableIntStateOf(0) }
    var runCorrect by rememberSaveable { mutableIntStateOf(0) }
    var runAnswered by rememberSaveable { mutableIntStateOf(0) }
    var showHint by rememberSaveable { mutableStateOf(false) }
    var stageFinished by rememberSaveable { mutableStateOf(false) }
    var resultReported by rememberSaveable { mutableStateOf(false) }
    var waitingForAiRound by remember { mutableStateOf(false) }

    fun launchWorld(worldId: String, customList: List<Prep2GameQuestion>? = null) {
        val list = customList ?: when (worldId) {
            "mixed_blitz" -> Prep2GameContentProvider.allQuestions.shuffled().take(8)
            else -> Prep2GameContentProvider.getQuestionsForWorld(worldId)
        }
        activeWorldId = worldId
        activeQuestions = list
        questionIndex = 0
        selectedOption = -1
        hearts = 3
        streak = 0
        runMaxStreak = 0
        runScore = 0
        runCorrect = 0
        runAnswered = 0
        showHint = false
        stageFinished = false
        resultReported = false
        subTab = Prep2GameSubTab.ARENA
    }

    LaunchedEffect(aiBonusQuestions, isGeneratingAiRound) {
        if (waitingForAiRound && !isGeneratingAiRound && aiBonusQuestions.isNotEmpty()) {
            waitingForAiRound = false
            launchWorld("ai_bonus", aiBonusQuestions)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1F0E33), CosmicBg, Color(0xFF120721))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("prep2_game_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldAccent.copy(alpha = 0.18f))
                                .border(1.2.dp, GoldAccent, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "لعبة مغامرة تانية إعدادي" else "Prep 2 Explorer Game",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = GoldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${progress.rankTitle} • ${if (isUserSignedIn) "☁️ Firebase متزامن" else "💾 حفظ محلي"}",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = if (isUserSignedIn) EgyptianCyan else GoldGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("prep2_game_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isAr) "إغلاق اللعبة" else "Close Game",
                            tint = GoldAccent
                        )
                    }
                }

                // Player Summary Bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CosmicCard.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadgePill(
                            label = if (isAr) "النقاط" else "Score",
                            value = "${progress.totalScore}",
                            accent = GoldAccent
                        )
                        StatBadgePill(
                            label = if (isAr) "النجوم" else "Stars",
                            value = "⭐ ${progress.recomputedTotalStars()}/12",
                            accent = GoldGlow
                        )
                        StatBadgePill(
                            label = if (isAr) "أقوى سلسلة" else "Streak",
                            value = "🔥 ${progress.bestStreak}",
                            accent = EgyptianCyan
                        )
                        StatBadgePill(
                            label = if (isAr) "الوحدات" else "Worlds",
                            value = "${progress.completedWorlds.size}/4",
                            accent = EmeraldSuccess
                        )
                    }
                }

                // Guest Sync Prompt OR Sync Feedback
                if (!isUserSignedIn) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF331B4D),
                        border = BorderStroke(1.dp, EgyptianCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "سجّل بحساب Google لحفظ نقاطك على سيرفر Firebase ودخول لوحة الشرف" else "Sign in with Google to save scores to Firebase Leaderboard",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = TextPrimary,
                                lineHeight = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onSignInClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EgyptianCyan,
                                    contentColor = CosmicBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("prep2_game_signin_button")
                            ) {
                                Text(
                                    text = if (isAr) "دخول Google" else "Sign In",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                } else if (!syncStatusMessage.isNullOrBlank()) {
                    Text(
                        text = syncStatusMessage,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // 3 Inner Sub-Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(Prep2GameSubTab.WORLDS, if (isAr) "🗺️ المراحل" else "🗺️ Worlds", "prep2_game_worlds_tab"),
                        Triple(Prep2GameSubTab.ARENA, if (isAr) "⚔️ التحدي" else "⚔️ Arena", "prep2_game_arena_tab"),
                        Triple(Prep2GameSubTab.LEADERBOARD, if (isAr) "🏆 الشرف والأوسمة" else "🏆 Leaderboard", "prep2_game_leaderboard_tab")
                    )
                    for ((tabEnum, label, tag) in tabs) {
                        val selected = subTab == tabEnum
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) GoldAccent else CosmicCard)
                                .border(
                                    width = 1.2.dp,
                                    color = if (selected) GoldAccent else GoldBorderSubtle,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { subTab = tabEnum }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (selected) CosmicBg else GoldGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Tab Body
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (subTab) {
                        Prep2GameSubTab.WORLDS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item(key = "quick_actions") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { launchWorld("mixed_blitz") },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GoldAccent,
                                                contentColor = CosmicBg
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("prep2_game_quick_play_button")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isAr) "تحدي سريع شامل" else "Quick Blitz",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                waitingForAiRound = true
                                                onGenerateAiRound()
                                            },
                                            enabled = !isGeneratingAiRound,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EgyptianCyan,
                                                contentColor = CosmicBg
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("prep2_game_ai_challenge_button")
                                        ) {
                                            if (isGeneratingAiRound) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    color = CosmicBg,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            } else {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = if (isAr) "جولة ذكاء Gemini" else "AI Round",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                items(Prep2GameContentProvider.worlds, key = { it.worldId }) { world ->
                                    val stars = progress.starsForWorld(world.worldId)
                                    val isDone = world.worldId in progress.completedWorlds
                                    Prep2WorldCard(
                                        world = world,
                                        starsEarned = stars,
                                        isCompleted = isDone,
                                        isArabic = isAr,
                                        onPlayWorld = { launchWorld(world.worldId) }
                                    )
                                }

                                item(key = "open_book_cta") {
                                    OutlinedButton(
                                        onClick = onOpenPrep2Book,
                                        border = BorderStroke(1.dp, GoldBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("prep2_game_open_book_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isAr) "مراجعة كتاب تانية إعدادي (نسخة RAG)" else "Review Prep 2 Textbook (RAG)",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        Prep2GameSubTab.ARENA -> {
                            if (activeQuestions.isEmpty()) {
                                launchWorld("world_1")
                            }
                            if (stageFinished || hearts <= 0) {
                                val accuracy = if (runAnswered > 0) (runCorrect * 100) / runAnswered else 0
                                val starsEarned = when {
                                    hearts <= 0 && accuracy < 50 -> 0
                                    accuracy >= 85 && hearts >= 2 -> 3
                                    accuracy >= 65 -> 2
                                    runCorrect > 0 -> 1
                                    else -> 0
                                }
                                if (!resultReported) {
                                    resultReported = true
                                    onStageFinished(
                                        activeWorldId,
                                        starsEarned,
                                        runScore,
                                        runCorrect,
                                        runAnswered,
                                        runMaxStreak
                                    )
                                }

                                Prep2StageCompleteView(
                                    isArabic = isAr,
                                    starsEarned = starsEarned,
                                    runScore = runScore,
                                    runCorrect = runCorrect,
                                    runTotal = activeQuestions.size,
                                    runMaxStreak = runMaxStreak,
                                    heartsLeft = hearts,
                                    isUserSignedIn = isUserSignedIn,
                                    onReplay = { launchWorld(activeWorldId, if (activeWorldId == "ai_bonus") activeQuestions else null) },
                                    onBackToMap = { subTab = Prep2GameSubTab.WORLDS },
                                    onSignInClick = onSignInClick
                                )
                            } else {
                                val safeIdx = questionIndex.coerceIn(0, activeQuestions.lastIndex)
                                val question = activeQuestions[safeIdx]
                                val options = if (isAr) question.optionsAr else question.optionsEn
                                val hasAnswered = selectedOption != -1
                                val multiplier = when {
                                    streak >= 4 -> 3
                                    streak >= 2 -> 2
                                    else -> 1
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Arena HUD
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = CosmicDark.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, GoldBorderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Hearts
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    repeat(3) { idx ->
                                                        Icon(
                                                            imageVector = if (idx < hearts) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                            contentDescription = null,
                                                            tint = if (idx < hearts) RoseError else TextTertiary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                // Streak & Score
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(50))
                                                            .background(EgyptianCyan.copy(alpha = 0.16f))
                                                            .border(1.dp, EgyptianCyan.copy(alpha = 0.5f), RoundedCornerShape(50))
                                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(
                                                            text = "🔥 $streak (x$multiplier)",
                                                            fontFamily = InterFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            color = EgyptianCyan
                                                        )
                                                    }
                                                    Text(
                                                        text = "$runScore pts",
                                                        fontFamily = InterFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp,
                                                        color = GoldAccent
                                                    )
                                                }
                                            }
                                            LinearProgressIndicator(
                                                progress = { (safeIdx + 1).toFloat() / activeQuestions.size.toFloat() },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = GoldAccent,
                                                trackColor = CosmicLight
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (isAr) "سؤال ${safeIdx + 1} من ${activeQuestions.size}" else "Question ${safeIdx + 1}/${activeQuestions.size}",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                                Text(
                                                    text = "📖 ${question.bookPageRange}",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = EgyptianCyan
                                                )
                                            }
                                        }
                                    }

                                    // Question Card
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = CosmicCard.copy(alpha = 0.94f),
                                        border = BorderStroke(1.2.dp, GoldBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            val typeLabel = when (question.challengeType) {
                                                Prep2ChallengeType.TRUE_FALSE -> if (isAr) "✓✕ صواب أم خطأ" else "True / False"
                                                Prep2ChallengeType.TIMELINE_MATCH -> if (isAr) "⏳ تحليل وربط" else "Concept Link"
                                                Prep2ChallengeType.MULTIPLE_CHOICE -> if (isAr) "🎯 اختيار من متعدد" else "Multiple Choice"
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(GoldAccent.copy(alpha = 0.14f))
                                                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(50))
                                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = if (question.isAiGenerated) "✨ $typeLabel • Gemini RAG" else typeLabel,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = GoldGlow
                                                )
                                            }

                                            Text(
                                                text = if (isAr) question.questionAr else question.questionEn,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                lineHeight = 24.sp,
                                                color = TextPrimary,
                                                modifier = Modifier.testTag("prep2_game_question_text")
                                            )

                                            // Hint button from RAG textbook
                                            if (!hasAnswered && question.ragHintChunkId.isNotBlank()) {
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(CosmicDark.copy(alpha = 0.7f))
                                                        .border(1.dp, EgyptianCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                                        .clickable { showHint = !showHint }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        .testTag("prep2_game_hint_button"),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lightbulb,
                                                        contentDescription = null,
                                                        tint = EgyptianCyan,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isAr) {
                                                            if (showHint) "إخفاء التلميح من كتاب RAG" else "تلميح من كتاب تانية إعدادي (RAG)"
                                                        } else {
                                                            if (showHint) "Hide Textbook Hint" else "Textbook RAG Hint"
                                                        },
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        color = EgyptianCyan
                                                    )
                                                }
                                                AnimatedVisibility(visible = showHint) {
                                                    val snippet = remember(question.ragHintChunkId) {
                                                        onGetRagHint(question.ragHintChunkId)
                                                    }
                                                    if (snippet.isNotBlank()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = CosmicDark,
                                                            border = BorderStroke(1.dp, EgyptianCyan.copy(alpha = 0.35f)),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Text(
                                                                text = snippet,
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.5.sp,
                                                                lineHeight = 18.sp,
                                                                color = TextSecondary,
                                                                modifier = Modifier.padding(10.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Options
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                options.forEachIndexed { idx, optText ->
                                                    val isCorrect = idx == question.correctIndex
                                                    val isChosen = idx == selectedOption
                                                    val borderCol = when {
                                                        !hasAnswered -> GoldBorderSubtle
                                                        isCorrect -> EmeraldSuccess
                                                        isChosen -> RoseError
                                                        else -> GoldBorderSubtle
                                                    }
                                                    val bgCol = when {
                                                        !hasAnswered -> CosmicLight.copy(alpha = 0.55f)
                                                        isCorrect -> EmeraldSuccess.copy(alpha = 0.18f)
                                                        isChosen -> RoseError.copy(alpha = 0.18f)
                                                        else -> CosmicLight.copy(alpha = 0.30f)
                                                    }
                                                    val txtCol = when {
                                                        !hasAnswered -> TextPrimary
                                                        isCorrect -> EmeraldSuccess
                                                        isChosen -> RoseError
                                                        else -> TextTertiary
                                                    }

                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .heightIn(min = 48.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(bgCol)
                                                            .border(1.4.dp, borderCol, RoundedCornerShape(14.dp))
                                                            .clickable(enabled = !hasAnswered) {
                                                                selectedOption = idx
                                                                runAnswered++
                                                                if (idx == question.correctIndex) {
                                                                    val nextStreak = streak + 1
                                                                    streak = nextStreak
                                                                    if (nextStreak > runMaxStreak) runMaxStreak = nextStreak
                                                                    val earned = 100 * when {
                                                                        nextStreak >= 4 -> 3
                                                                        nextStreak >= 2 -> 2
                                                                        else -> 1
                                                                    }
                                                                    runScore += earned
                                                                    runCorrect++
                                                                } else {
                                                                    streak = 0
                                                                    hearts = (hearts - 1).coerceAtLeast(0)
                                                                }
                                                            }
                                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                                            .testTag("prep2_game_option_$idx"),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = optText,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = if (hasAnswered && (isCorrect || isChosen)) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 13.sp,
                                                            color = txtCol,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Icon(
                                                            imageVector = when {
                                                                !hasAnswered -> Icons.Default.RadioButtonUnchecked
                                                                isCorrect -> Icons.Default.CheckCircle
                                                                isChosen -> Icons.Default.Cancel
                                                                else -> Icons.Default.RadioButtonUnchecked
                                                            },
                                                            contentDescription = null,
                                                            tint = txtCol,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            // Post-answer Explanation & Next
                                            if (hasAnswered) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = CosmicDark.copy(alpha = 0.88f),
                                                    border = BorderStroke(1.dp, GoldBorderSubtle),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = if (selectedOption == question.correctIndex) {
                                                                if (isAr) "✅ إجابة ممتازة! (+${100 * multiplier} نقطة)" else "✅ Great! (+${100 * multiplier} pts)"
                                                            } else {
                                                                if (isAr) "💡 الإجابة من كتاب تانية إعدادي (${question.bookPageRange}):" else "💡 Explanation (${question.bookPageRange}):"
                                                            },
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            color = if (selectedOption == question.correctIndex) EmeraldSuccess else GoldAccent
                                                        )
                                                        Text(
                                                            text = if (isAr) question.explanationAr else question.explanationEn,
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 12.sp,
                                                            lineHeight = 19.sp,
                                                            color = TextSecondary
                                                        )
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            val p = if (isAr) {
                                                                "اشرح لي بالعامية وبشكل مختصر هذا السؤال من كتاب التاريخ تانية إعدادي (${question.bookPageRange}): ${question.questionAr}"
                                                            } else {
                                                                "Explain briefly this Prep 2 History question (${question.bookPageRange}): ${question.questionEn}"
                                                            }
                                                            onAskAlphaGo(p)
                                                        },
                                                        border = BorderStroke(1.dp, GoldBorderSubtle),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldGlow),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("prep2_game_ask_alphago_button")
                                                    ) {
                                                        Text(
                                                            text = if (isAr) "اسأل ألفا جو" else "Ask Alpha Go",
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        )
                                                    }

                                                    Button(
                                                        onClick = {
                                                            if (hearts <= 0 || safeIdx >= activeQuestions.lastIndex) {
                                                                stageFinished = true
                                                            } else {
                                                                questionIndex++
                                                                selectedOption = -1
                                                                showHint = false
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = GoldAccent,
                                                            contentColor = CosmicBg
                                                        ),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("prep2_game_next_button")
                                                    ) {
                                                        Text(
                                                            text = if (hearts <= 0 || safeIdx >= activeQuestions.lastIndex) {
                                                                if (isAr) "إنهاء المرحلة" else "Finish Stage"
                                                            } else {
                                                                if (isAr) "السؤال التالي" else "Next"
                                                            },
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }

                        Prep2GameSubTab.LEADERBOARD -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isUserSignedIn) {
                                    item(key = "sync_now_banner") {
                                        Button(
                                            onClick = onSyncNow,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EgyptianCyan,
                                                contentColor = CosmicBg
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("prep2_game_sync_now_button")
                                        ) {
                                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isAr) "مزامنة النتيجة والترتيب مع سيرفر Firebase" else "Sync Score to Firebase Leaderboard",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }

                                item(key = "badges_header") {
                                    Text(
                                        text = if (isAr) "🏅 الأوسمة المكتسبة (${progress.earnedBadges.size}/${Prep2GameContentProvider.badgesCatalog.size})" else "🏅 Earned Badges",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = GoldAccent
                                    )
                                }

                                item(key = "badges_flow") {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (badge in Prep2GameContentProvider.badgesCatalog) {
                                            val unlocked = badge.id in progress.earnedBadges
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (unlocked) GoldAccent.copy(alpha = 0.16f) else CosmicCard.copy(alpha = 0.6f),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (unlocked) GoldAccent else GoldBorderSubtle
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(text = badge.emoji, fontSize = 16.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Column {
                                                        Text(
                                                            text = if (isAr) badge.titleAr else badge.titleEn,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            color = if (unlocked) GoldAccent else TextTertiary
                                                        )
                                                        Text(
                                                            text = if (isAr) badge.descriptionAr else badge.descriptionEn,
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 10.sp,
                                                            color = TextSecondary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "leaderboard_header") {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isAr) "🏆 لوحة شرف أبطال تانية إعدادي (Firebase)" else "🏆 Prep 2 Firebase Leaderboard",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = GoldAccent
                                    )
                                }

                                if (!isUserSignedIn) {
                                    item(key = "leaderboard_guest_note") {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = CosmicCard,
                                            border = BorderStroke(1.dp, GoldBorderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (isAr) {
                                                    "سجّل الدخول بحساب Google لمشاهدة ترتيب زملائك المباشر من سيرفرات Firebase وحفظ ترتيبك."
                                                } else {
                                                    "Sign in with Google to view the live Firebase leaderboard and compete with classmates."
                                                },
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                } else if (leaderboard.isEmpty()) {
                                    item(key = "leaderboard_empty") {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = CosmicCard,
                                            border = BorderStroke(1.dp, GoldBorderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (isAr) "كن أول المتصدرين! أكمل مرحلة لحفظ نتيجتك في لوحة الشرف السحابية." else "Be the first on the board! Complete a stage to post your score.",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                } else {
                                    itemsIndexed(leaderboard, key = { _, e -> e.userId }) { rankIdx, entry ->
                                        val isMe = currentUid != null && entry.userId == currentUid
                                        val medal = when (rankIdx) {
                                            0 -> "🥇"
                                            1 -> "🥈"
                                            2 -> "🥉"
                                            else -> "#${rankIdx + 1}"
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isMe) GoldAccent.copy(alpha = 0.16f) else CosmicCard,
                                            border = BorderStroke(1.dp, if (isMe) GoldAccent else GoldBorderSubtle),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = medal,
                                                        fontFamily = InterFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 15.sp,
                                                        color = GoldAccent
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = entry.displayName + if (isMe) (if (isAr) " (أنت)" else " (You)") else "",
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = TextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${entry.rankTitle} • ⭐ ${entry.totalStars}/12",
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 11.sp,
                                                            color = TextSecondary
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${entry.totalScore} pts",
                                                    fontFamily = InterFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = GoldGlow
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

@Composable
private fun StatBadgePill(
    label: String,
    value: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = accent
        )
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 10.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun Prep2WorldCard(
    world: Prep2GameWorld,
    starsEarned: Int,
    isCompleted: Boolean,
    isArabic: Boolean,
    onPlayWorld: () -> Unit
) {
    val accentColor = Color(world.accentHex)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CosmicCard.copy(alpha = 0.94f),
        border = BorderStroke(1.3.dp, if (isCompleted) EmeraldSuccess.copy(alpha = 0.7f) else accentColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onPlayWorld() }
            .testTag("prep2_game_world_${world.worldNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isArabic) world.bookUnitLabelAr else world.bookUnitLabelEn,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = accentColor
                        )
                    }
                    if (isCompleted) {
                        Text(
                            text = if (isArabic) "مكتمل ✅" else "Done ✅",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = EmeraldSuccess
                        )
                    }
                }

                Text(
                    text = "${world.worldNumber}. ${if (isArabic) world.titleAr else world.titleEn}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = GoldAccent
                )

                Text(
                    text = if (isArabic) world.subtitleAr else world.subtitleEn,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = if (idx < starsEarned) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = null,
                            tint = if (idx < starsEarned) GoldAccent else TextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onPlayWorld,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = CosmicBg
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("prep2_game_play_world_${world.worldNumber}")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isArabic) "العب" else "Play",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun Prep2StageCompleteView(
    isArabic: Boolean,
    starsEarned: Int,
    runScore: Int,
    runCorrect: Int,
    runTotal: Int,
    runMaxStreak: Int,
    heartsLeft: Int,
    isUserSignedIn: Boolean,
    onReplay: () -> Unit,
    onBackToMap: () -> Unit,
    onSignInClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CosmicCard.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, GoldAccent),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("prep2_game_stage_complete")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = if (starsEarned > 0) GoldAccent else RoseError,
                modifier = Modifier.size(56.dp)
            )

            Text(
                text = when {
                    heartsLeft <= 0 -> if (isArabic) "انتهت المحاولات! حاول مجدداً" else "Out of Hearts! Try Again"
                    starsEarned == 3 -> if (isArabic) "أداء أسطوري! 3 نجوم كاملة 🏆" else "Legendary! 3 Full Stars 🏆"
                    starsEarned >= 1 -> if (isArabic) "أحسنت يا بطل تانية إعدادي! 🎉" else "Well Done, Explorer! 🎉"
                    else -> if (isArabic) "نتيجة الجولة" else "Round Summary"
                },
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = GoldAccent,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = if (idx < starsEarned) Icons.Default.Star else Icons.Default.StarOutline,
                        contentDescription = null,
                        tint = if (idx < starsEarned) GoldAccent else TextTertiary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CosmicDark,
                border = BorderStroke(1.dp, GoldBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) "نقاط الجولة: +$runScore نقطة" else "Round Score: +$runScore pts",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GoldGlow
                    )
                    Text(
                        text = if (isArabic) "الإجابات الصحيحة: $runCorrect من $runTotal • أقوى سلسلة: 🔥 $runMaxStreak" else "Correct: $runCorrect/$runTotal • Best Streak: 🔥 $runMaxStreak",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isUserSignedIn) {
                            if (isArabic) "☁️ تم حفظ تقدمك ونقاطك تلقائياً على سيرفر Firebase!" else "☁️ Progress synced automatically to Firebase!"
                        } else {
                            if (isArabic) "💾 محفوظ محلياً — سجّل الدخول بـ Google لمزامنة Firebase" else "💾 Saved locally — sign in with Google for Firebase sync"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = if (isUserSignedIn) EmeraldSuccess else EgyptianCyan,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!isUserSignedIn) {
                OutlinedButton(
                    onClick = onSignInClick,
                    border = BorderStroke(1.dp, EgyptianCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EgyptianCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArLabel(isArabic)) "مزامنة مع سيرفر Firebase عبر Google" else "Sync to Firebase via Google",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToMap,
                    border = BorderStroke(1.dp, GoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isArabic) "خريطة المراحل" else "Worlds Map",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = CosmicBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "العب مجدداً" else "Play Again",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

private fun isArLabel(isAr: Boolean): Boolean = isAr
