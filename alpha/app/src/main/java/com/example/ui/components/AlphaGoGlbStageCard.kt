package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterAnimationCatalog
import com.example.data.model.CharacterAnimationEntry
import com.example.data.model.FacialExpressionProfile
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EgyptianCyan
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.LiquidGlassBottom
import com.example.ui.theme.LiquidGlassTop
import com.example.ui.theme.RoyalGoldDark

private val QUICK_FEATURED_ANIM_IDS = listOf(
    "Idle_Normal",
    "Wave_Hello",
    "Happy_Clap",
    "Explain_OpenHands",
    "Think_HandOnChin",
    "Celebrate_Correct_Answer",
    "Dance_Victory",
    "Backflip_Enhanced",
    "Hero_Confident",
    "Happy_Monkey",
    "Salute",
    "React_HighFive",
    "Present_Lesson"
)

/**
 * Interactive Home Stage Card:
 * - Hosts the live 3D Character (`sample_boy_rigged.glb`) with all 159 animations enabled
 * - Quick-action animation bar + full 159-Animation Studio launcher
 * - Grade selection pills & curriculum CTAs
 */
@Composable
fun AlphaGoGlbStageCard(
    appLanguage: AppLanguage,
    speechLanguage: AppLanguage = appLanguage,
    catalog: CharacterAnimationCatalog,
    activeAnimation: CharacterAnimationEntry?,
    facialProfile: FacialExpressionProfile?,
    playbackSpeed: Float = 1.0f,
    isSpeaking: Boolean = false,
    rmsDb: Float = 0f,
    spokenWord: String = "",
    spokenPhrase: String = "",
    stageHeight: Dp = 320.dp,
    showPurpleStageCard: Boolean = false,
    showAnimationControls: Boolean = false,
    showGradeSection: Boolean = false,
    mountCharacterViewport: Boolean = true,
    suppressOverlay: Boolean = false,
    onSelectAnimation: (CharacterAnimationEntry) -> Unit = {},
    onTapCharacter: () -> Unit = {},
    onDoubleTapCharacter: () -> Unit = {},
    onOneShotFinished: () -> Unit = {},
    onOpenAnimationLibrary: () -> Unit = {},
    selectedGrade: String = "",
    onSelectGrade: (String) -> Unit = {},
    hasPrep1Curriculum: Boolean = false,
    onOpenPrep1Curriculum: () -> Unit = {},
    hasPrep2Curriculum: Boolean = false,
    onOpenPrep2Curriculum: () -> Unit = {},
    hasPrep3Curriculum: Boolean = false,
    onOpenPrep3Curriculum: () -> Unit = {},
    onOpenPrep2Game: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isArabic = appLanguage == AppLanguage.ARABIC
    val grades = if (isArabic) {
        listOf("أولى إعدادي", "تانية إعدادي", "تالتة إعدادي")
    } else {
        listOf("Prep 1", "Prep 2", "Prep 3")
    }

    val quickAnimations = remember(catalog) {
        QUICK_FEATURED_ANIM_IDS.mapNotNull { catalog.findById(it) }
    }

    val cardShape = RoundedCornerShape(28.dp)
    val goldMetallicTextBrush = Brush.linearGradient(
        colors = listOf(
            GoldAccent,
            GoldAccent,
            GoldHighlight,
            GoldAccent,
            RoyalGoldDark
        )
    )

    val containerModifier = if (showPurpleStageCard) {
        modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .shadow(
                elevation = 24.dp,
                shape = cardShape,
                ambientColor = GoldAccent.copy(alpha = 0.42f),
                spotColor = GoldAccent.copy(alpha = 0.48f)
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        LiquidGlassTop,
                        LiquidGlassBottom
                    )
                )
            )
            .border(
                width = 1.8.dp,
                color = GoldAccent.copy(alpha = 0.85f),
                shape = cardShape
            )
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xE6FFFAEB),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.12f, 1.5.dp.toPx()),
                    end = Offset(size.width * 0.88f, 1.5.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            .testTag("home_glb_slot")
    } else {
        modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .background(Color.Transparent)
            .testTag("home_glb_slot")
    }

    Box(
        modifier = containerModifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.alpha_go_logo),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .size(12.dp)
                .alpha(0.05f)
                .testTag("alpha_go_home_watermark"),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (showPurpleStageCard) 12.dp else 0.dp,
                    vertical = if (showPurpleStageCard) 8.dp else 0.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Greeting + 159-Animations Studio Trigger (hidden without deletion when showAnimationControls = false)
            if (showAnimationControls) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = if (isArabic) "أهلاً بك! حرّك الشخصية أو اختر سنتك" else "Welcome! Interact or pick your grade",
                            style = TextStyle(
                                brush = goldMetallicTextBrush,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4E2A70), Color(0xFF34184E))
                                )
                            )
                            .border(1.4.dp, GoldAccent, RoundedCornerShape(50))
                            .clickable(onClick = onOpenAnimationLibrary)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("open_all_159_animations_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Animation,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isArabic) "${catalog.totalCount} حركة" else "${catalog.totalCount} Anims",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = GoldHighlight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Interactive 3D Character Stage (All 159 Animations) directly on primary background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
            ) {
                if (mountCharacterViewport) {
                    InteractiveCharacter3DView(
                        activeAnimation = activeAnimation,
                        facialProfile = facialProfile,
                        appLanguage = appLanguage,
                        speechLanguage = speechLanguage,
                        playbackSpeed = playbackSpeed,
                        isSpeaking = isSpeaking,
                        rmsDb = rmsDb,
                        spokenWord = spokenWord,
                        spokenPhrase = spokenPhrase,
                        transparentStage = !showPurpleStageCard,
                        showControlBar = showAnimationControls,
                        suppressOverlay = suppressOverlay,
                        onTapCharacter = onTapCharacter,
                        onDoubleTapCharacter = onDoubleTapCharacter,
                        onOneShotFinished = onOneShotFinished,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Active Animation Pill (hidden without deletion when showAnimationControls = false)
                if (showAnimationControls && activeAnimation != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xBA160A24))
                            .border(1.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable(onClick = onOpenAnimationLibrary)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = EgyptianCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${if (isArabic) activeAnimation.labelAr else activeAnimation.labelEn} • ${activeAnimation.glbIndex + 1}/${catalog.totalCount}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = GoldHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Interaction hint pill (hidden without deletion when showAnimationControls = false)
                if (showAnimationControls) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x99160A24))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isArabic) "اسحب للتدوير • اضغط للتفاعل" else "Drag to rotate • Tap to interact",
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            color = GoldAccent.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // 3 Grade Selection Pills (hidden without deletion when showGradeSection = false)
            if (showGradeSection) {
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    grades.forEachIndexed { idx, gradeLabel ->
                        val isSelected = selectedGrade == gradeLabel
                        val pillShape = RoundedCornerShape(50)
                        val pillBrush = if (isSelected) {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0x6BBA689E),
                                    Color(0xCC4C245C)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99482357),
                                    Color(0x99482357)
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.shadow(14.dp, pillShape, ambientColor = GoldAccent, spotColor = GoldAccent)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(pillShape)
                                .background(pillBrush)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.4.dp,
                                    color = if (isSelected) GoldAccent else GoldAccent.copy(alpha = 0.70f),
                                    shape = pillShape
                                )
                                .clickable { onSelectGrade(gradeLabel) }
                                .padding(horizontal = 6.dp, vertical = 9.dp)
                                .testTag("grade_chip_${idx + 1}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gradeLabel,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GoldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Quick-Action Animation Strip (hidden without deletion when showAnimationControls = false)
            if (showAnimationControls) {
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_animations_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(GoldAccent)
                                .clickable(onClick = onOpenAnimationLibrary)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("quick_all_159_chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "✨ كل الحركات (${catalog.totalCount})" else "✨ All (${catalog.totalCount})",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = Color(0xFF1E0D33),
                                maxLines = 1
                            )
                        }
                    }

                    items(quickAnimations, key = { it.glbIndex }) { entry ->
                        val isSelected = activeAnimation?.glbIndex == entry.glbIndex
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) Color(0xCC58317D) else Color(0x882E1747)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) EgyptianCyan else GoldAccent.copy(alpha = 0.50f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onSelectAnimation(entry) }
                                .padding(horizontal = 11.dp, vertical = 8.dp)
                                .testTag("quick_anim_${entry.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) entry.labelAr else entry.labelEn,
                                fontFamily = CairoFontFamily,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (isSelected) EgyptianCyan else GoldAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (showGradeSection) {
                Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (selectedGrade.isNotBlank()) {
                    if (isArabic) "تم اختيار منهج: $selectedGrade ✅" else "Selected curriculum: $selectedGrade ✅"
                } else {
                    if (isArabic) "سيتم عرض منهجك المختار" else "Your selected curriculum will appear here"
                },
                fontFamily = CairoFontFamily,
                fontWeight = if (selectedGrade.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
                color = GoldAccent.copy(alpha = if (selectedGrade.isNotBlank()) 1f else 0.85f),
                textAlign = TextAlign.Center
            )

            val isPrep1Selected = selectedGrade == "أولى إعدادي" || selectedGrade == "Prep 1"
            val isPrep2Selected = selectedGrade == "تانية إعدادي" || selectedGrade == "Prep 2"
            val isPrep3Selected = selectedGrade == "تالتة إعدادي" || selectedGrade == "Prep 3"
            if (isPrep1Selected && hasPrep1Curriculum) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GoldAccent.copy(alpha = 0.16f))
                        .border(1.2.dp, GoldAccent, RoundedCornerShape(50))
                        .clickable { onOpenPrep1Curriculum() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("open_prep1_curriculum_cta"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "📖 افتح كتاب التاريخ (نسخة RAG مقسمة لفقرات)" else "📖 Open History Textbook (RAG Study Edition)",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = GoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (isPrep2Selected) {
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(GoldAccent.copy(alpha = 0.22f))
                            .border(1.4.dp, GoldAccent, RoundedCornerShape(50))
                            .clickable { onOpenPrep2Game() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("open_prep2_game_cta"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "🎮 العب مغامرة التاريخ تانية إعدادي (Firebase)" else "🎮 Play Prep 2 History Game",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = GoldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (hasPrep2Curriculum) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF281942))
                                .border(1.2.dp, GoldAccent.copy(alpha = 0.72f), RoundedCornerShape(50))
                                .clickable { onOpenPrep2Curriculum() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("open_prep2_curriculum_cta"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "📖 كتاب تانية إعدادي (نسخة RAG مقسمة)" else "📖 Open Prep 2 Textbook (RAG Edition)",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = GoldHighlight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (isPrep3Selected && hasPrep3Curriculum) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GoldAccent.copy(alpha = 0.16f))
                        .border(1.2.dp, GoldAccent, RoundedCornerShape(50))
                        .clickable { onOpenPrep3Curriculum() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("open_prep3_curriculum_cta"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "📖 كتاب تالتة إعدادي (نسخة RAG مقسمة)" else "📖 Open Prep 3 Textbook (RAG Edition)",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = GoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            }
        }
    }
}
