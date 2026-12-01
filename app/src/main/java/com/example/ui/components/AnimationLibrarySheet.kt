package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterAnimationCatalog
import com.example.data.model.CharacterAnimationEntry
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EgyptianCyan
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen Modal Catalog & Live Controller for all 159 character animations,
 * 10 categories (Core + A..I), 14 facial expressions, and playback speed.
 */
@Composable
fun AnimationLibraryDialog(
    catalog: CharacterAnimationCatalog,
    activeAnimation: CharacterAnimationEntry?,
    selectedFacialOverrideId: String?,
    playbackSpeed: Float,
    appLanguage: AppLanguage,
    onSelectAnimation: (CharacterAnimationEntry) -> Unit,
    onSelectFacialOverride: (String?) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val isArabic = appLanguage == AppLanguage.ARABIC
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val filteredAnimations = remember(catalog.animations, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        catalog.animations.filter { entry ->
            val catOk = selectedCategory == "ALL" || entry.category == selectedCategory
            val qOk = q.isEmpty() ||
                entry.labelAr.lowercase().contains(q) ||
                entry.labelEn.lowercase().contains(q) ||
                entry.id.lowercase().contains(q) ||
                entry.categoryLabelAr.lowercase().contains(q) ||
                entry.categoryLabelEn.lowercase().contains(q)
            catOk && qOk
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF150924),
                            Color(0xFF23113A),
                            Color(0xFF12071F)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("animations_159_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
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
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.16f))
                                .border(1.2.dp, GoldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Animation,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "مكتبة الحركات التفاعلية (${catalog.totalCount})" else "Interactive Animation Studio (${catalog.totalCount})",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = GoldHighlight
                            )
                            Text(
                                text = activeAnimation?.let {
                                    val label = if (isArabic) it.labelAr else it.labelEn
                                    if (isArabic) "النشطة الآن: $label (#${it.glbIndex + 1})" else "Active: $label (#${it.glbIndex + 1})"
                                } ?: "",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = EgyptianCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x28FFFFFF))
                            .testTag("animations_159_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث في الـ 159 حركة (مثل: تصفيق، شقلبة، شرح، تفكير...)" else "Search 159 animations (wave, backflip, explain, dance...)",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = GoldAccent
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "مسح البحث" else "Clear search",
                                    tint = TextSecondary
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = GoldAccent.copy(alpha = 0.4f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color(0x661C0E2E),
                        unfocusedContainerColor = Color(0x441C0E2E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("animations_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Speed & Facial Expression Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                        val active = kotlin.math.abs(playbackSpeed - spd) < 0.05f
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) GoldAccent else Color(0x552E1A47))
                                .border(1.dp, GoldAccent.copy(alpha = 0.65f), RoundedCornerShape(50))
                                .clickable { onSelectSpeed(spd) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${spd}x",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (active) Color(0xFF1A0C2E) else GoldAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Facial Expressions Strip (14 expressions + Auto)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        val isAuto = selectedFacialOverrideId == null
                        ExpressionChip(
                            label = if (isArabic) "تعبير تلقائي" else "Auto Face",
                            selected = isAuto,
                            onClick = { onSelectFacialOverride(null) }
                        )
                    }
                    items(catalog.facialExpressions, key = { it.id }) { expr ->
                        ExpressionChip(
                            label = if (isArabic) expr.labelAr else expr.label,
                            selected = selectedFacialOverrideId == expr.id,
                            onClick = { onSelectFacialOverride(expr.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Category Filter Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        CategoryFilterChip(
                            label = if (isArabic) "الكل (${catalog.totalCount})" else "All (${catalog.totalCount})",
                            selected = selectedCategory == "ALL",
                            onClick = { selectedCategory = "ALL" },
                            modifier = Modifier.testTag("anim_cat_ALL")
                        )
                    }
                    items(catalog.categories, key = { it.code }) { cat ->
                        val count = remember(catalog.animations, cat.code) {
                            catalog.animations.count { it.category == cat.code }
                        }
                        CategoryFilterChip(
                            label = "${if (isArabic) cat.labelAr else cat.labelEn} ($count)",
                            selected = selectedCategory == cat.code,
                            onClick = { selectedCategory = cat.code },
                            modifier = Modifier.testTag("anim_cat_${cat.code}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // All 159 Animations Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("animations_159_grid")
                ) {
                    items(filteredAnimations, key = { it.glbIndex }) { entry ->
                        val isActive = activeAnimation?.glbIndex == entry.glbIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) Color(0x66492B6E) else Color(0x881F1033),
                            border = BorderStroke(
                                width = if (isActive) 1.6.dp else 1.dp,
                                color = if (isActive) GoldAccent else GoldAccent.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onSelectAnimation(entry)
                                    onDismiss()
                                }
                                .testTag("anim_item_${entry.glbIndex}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${entry.glbIndex + 1} • ${entry.category}",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isActive) EgyptianCyan else GoldAccent.copy(alpha = 0.8f)
                                    )
                                    Icon(
                                        imageVector = if (entry.loop) Icons.Default.Repeat else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isActive) GoldHighlight else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isArabic) entry.labelAr else entry.labelEn,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isActive) GoldHighlight else TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) entry.labelEn else entry.id,
                                    fontFamily = InterFontFamily,
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) EgyptianCyan.copy(alpha = 0.25f) else Color(0x55221238))
            .border(
                1.dp,
                if (selected) EgyptianCyan else GoldAccent.copy(alpha = 0.35f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Face,
            contentDescription = null,
            tint = if (selected) EgyptianCyan else GoldAccent.copy(alpha = 0.75f),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            color = if (selected) EgyptianCyan else TextPrimary
        )
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GoldAccent else Color(0x66271340))
            .border(
                1.2.dp,
                if (selected) GoldAccent else GoldAccent.copy(alpha = 0.45f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = if (selected) Color(0xFF1A0C2E) else GoldAccent,
            maxLines = 1
        )
    }
}
