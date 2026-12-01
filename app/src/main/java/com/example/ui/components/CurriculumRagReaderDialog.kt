package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.CloudRagBook
import com.example.data.model.CloudRagChunk
import com.example.data.model.CloudRagFolder
import com.example.data.repository.FirestoreRagRepository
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
import com.example.ui.theme.LiquidGlassBottom
import com.example.ui.theme.LiquidGlassTop
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumRagReaderDialog(
    appLanguage: AppLanguage,
    book: CloudRagBook,
    folders: List<CloudRagFolder>,
    getChunksForFolder: (String) -> List<CloudRagChunk>,
    allChunks: List<CloudRagChunk>,
    isAlreadySyncedToCloud: Boolean,
    isUserSignedIn: Boolean,
    onSyncToCloud: () -> Unit,
    onAskAlphaGo: (String) -> Unit,
    onStartLessonQuiz: (bookId: String, folderId: String?) -> Unit,
    onSpeakParagraph: (String) -> Unit,
    onDismiss: () -> Unit,
    showCloudSyncButton: Boolean = false
) {
    val isAr = appLanguage == AppLanguage.ARABIC
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("الكل") }
    var selectedFolderId by rememberSaveable { mutableStateOf<String?>(null) }

    val categories = remember(folders) {
        listOf("الكل") + folders.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filteredFolders = remember(folders, selectedCategory) {
        if (selectedCategory == "الكل") folders
        else folders.filter { it.category == selectedCategory }
    }

    val selectedFolder = remember(folders, selectedFolderId) {
        folders.firstOrNull { it.folderId == selectedFolderId }
    }

    val activeLessonChunks = remember(selectedFolderId, getChunksForFolder) {
        val fid = selectedFolderId
        if (fid.isNullOrBlank()) emptyList() else getChunksForFolder(fid)
    }

    val searchResults = remember(searchQuery, allChunks) {
        val normQ = FirestoreRagRepository.normalizeSearchText(searchQuery)
        if (normQ.length < 2) {
            emptyList()
        } else {
            val tokens = FirestoreRagRepository.extractSearchTokens(searchQuery)
            allChunks.filter { chunk ->
                val haystack = FirestoreRagRepository.normalizeSearchText(
                    "${chunk.folderTitle} ${chunk.title} ${chunk.content} ${chunk.keywords.joinToString(" ")}"
                )
                haystack.contains(normQ) || (tokens.isNotEmpty() && tokens.all { haystack.contains(it) }) ||
                    (tokens.size > 1 && tokens.count { haystack.contains(it) } >= 1)
            }.sortedByDescending { chunk ->
                val haystack = FirestoreRagRepository.normalizeSearchText("${chunk.title} ${chunk.content}")
                var s = if (haystack.contains(normQ)) 10 else 0
                for (t in tokens) {
                    if (haystack.contains(t)) s += 2
                }
                s
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .testTag("curriculum_reader_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = CosmicDark,
            border = BorderStroke(1.5.dp, GoldBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CosmicCard, CosmicBg, CosmicDark)
                        )
                    )
                    .padding(14.dp)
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
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = book.title,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GoldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isAr) {
                                    "الدروس والفقرات • ${folders.size} درس • ${allChunks.size} فقرة"
                                } else {
                                    "Lessons & Study • ${folders.size} Lessons • ${allChunks.size} Paragraphs"
                                },
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = EgyptianCyan
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("curriculum_reader_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isAr) "إغلاق" else "Close",
                            tint = GoldGlow
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search input across all RAG paragraphs
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isAr) "ابحث في فقرات المنهج (مثال: نهر النيل، سنوسرت، السافانا، الأزهر)..." else "Search curriculum paragraphs...",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = TextTertiary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = GoldAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = GoldAccent,
                        focusedContainerColor = CosmicBg.copy(alpha = 0.7f),
                        unfocusedContainerColor = CosmicBg.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("curriculum_reader_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Unit Filter Chips (hidden when deep inside a single lesson)
                if (selectedFolder == null && searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEachIndexed { idx, cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isSelected) GoldAccent else CosmicLight.copy(alpha = 0.65f))
                                    .border(
                                        1.dp,
                                        if (isSelected) GoldAccent else GoldBorderSubtle,
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("curriculum_unit_chip_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (isSelected) CosmicDark else GoldGlow
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Main Content Area: Search Results OR Selected Lesson Paragraphs OR Lesson Index
                when {
                    searchQuery.isNotBlank() -> {
                        Text(
                            text = if (isAr) {
                                "نتائج البحث (${searchResults.size} فقرة مطابقة)"
                            } else {
                                "Search Results (${searchResults.size} matching paragraphs)"
                            },
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = EgyptianCyan,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        if (searchResults.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isAr) "لم يتم العثور على فقرات مطابقة. جرّب كلمة مفتاحية أخرى مثل «إفريقيا» أو «المماليك»." else "No matching paragraphs found.",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("curriculum_chunks_list"),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(searchResults, key = { it.chunkId }) { chunk ->
                                    CurriculumRagParagraphCard(
                                        chunk = chunk,
                                        showFolderHeader = true,
                                        isAr = isAr,
                                        onAskAlphaGo = { onAskAlphaGo(it) },
                                        onSpeakParagraph = { onSpeakParagraph(it) },
                                        onQuizLesson = { onStartLessonQuiz(chunk.bookId, chunk.folderId) }
                                    )
                                }
                            }
                        }
                    }

                    selectedFolder != null -> {
                        val folder = selectedFolder
                        // Lesson breadcrumb + quiz CTA
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { selectedFolderId = null },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("curriculum_back_to_lessons")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isAr) "كل الدروس" else "All Lessons",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = { onStartLessonQuiz(book.bookId, folder.folderId) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = CosmicDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("curriculum_lesson_quiz_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "اختبرني في هذا الدرس" else "Quiz This Lesson",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CosmicCard.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${folder.category} • ص ${folder.pageRange}",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = EgyptianCyan
                                )
                                Text(
                                    text = folder.folderTitle,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GoldAccent
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("curriculum_chunks_list"),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(activeLessonChunks, key = { it.chunkId }) { chunk ->
                                CurriculumRagParagraphCard(
                                    chunk = chunk,
                                    showFolderHeader = false,
                                    isAr = isAr,
                                    onAskAlphaGo = { onAskAlphaGo(it) },
                                    onSpeakParagraph = { onSpeakParagraph(it) },
                                    onQuizLesson = { onStartLessonQuiz(book.bookId, folder.folderId) }
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("curriculum_folders_list"),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredFolders, key = { it.folderId }) { folder ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { selectedFolderId = folder.folderId }
                                        .testTag("curriculum_folder_${folder.folderId}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, GoldBorderSubtle)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(LiquidGlassTop, LiquidGlassBottom)
                                                )
                                            )
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = folder.category,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = GoldGlow
                                                )
                                            }
                                            Text(
                                                text = "ص ${folder.pageRange} • ${folder.chunkCount} فقرات",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = EgyptianCyan
                                            )
                                        }

                                        Text(
                                            text = folder.folderTitle,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextPrimary
                                        )

                                        Text(
                                            text = folder.topicSummary,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = TextSecondary,
                                            lineHeight = 19.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom action row: Full-Curriculum Quiz + Optional Cloud Sync
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onStartLessonQuiz(book.bookId, selectedFolder?.folderId) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = CosmicDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("curriculum_reader_quiz_all_button")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedFolder != null) {
                                if (isAr) "اختبار الدرس" else "Lesson Quiz"
                            } else {
                                if (isAr) "اختبار على المنهج" else "Curriculum Quiz"
                            },
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    if (showCloudSyncButton) {
                        if (isAlreadySyncedToCloud) {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(disabledContentColor = EmeraldSuccess),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isAr) "على السحابة" else "In Cloud",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSyncToCloud,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("curriculum_sync_cloud_button")
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isUserSignedIn) {
                                        if (isAr) "حفظ في Firebase" else "Save to Cloud"
                                    } else {
                                        if (isAr) "مزامنة السحابة" else "Cloud Sync"
                                    },
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CurriculumRagParagraphCard(
    chunk: CloudRagChunk,
    showFolderHeader: Boolean,
    isAr: Boolean,
    onAskAlphaGo: (String) -> Unit,
    onSpeakParagraph: (String) -> Unit,
    onQuizLesson: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("curriculum_chunk_${chunk.chunkId}"),
        shape = RoundedCornerShape(16.dp),
        color = CosmicCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showFolderHeader) {
                Text(
                    text = chunk.folderTitle,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = GoldGlow
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GoldAccent.copy(alpha = 0.18f))
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isAr) "فقرة #${chunk.chunkIndex}" else "Paragraph #${chunk.chunkIndex}",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = GoldAccent
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicLight.copy(alpha = 0.85f))
                        .border(1.dp, EgyptianCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "📖 ص ${chunk.formattedPageNumber()}",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = EgyptianCyan
                    )
                }
            }

            Text(
                text = chunk.title,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = GoldAccent
            )

            Text(
                text = chunk.content,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                color = TextPrimary,
                lineHeight = 22.sp
            )

            if (chunk.keywords.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    chunk.keywords.take(5).forEach { kw ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CosmicBg.copy(alpha = 0.7f))
                                .border(0.8.dp, GoldBorderSubtle, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "#$kw",
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val prompt = if (isAr) {
                            "اشرح لي بالعامية وبشكل مختصر هذه الفقرة من كتاب التاريخ: «${chunk.title}» (${chunk.folderTitle} - ص ${chunk.formattedPageNumber()})"
                        } else {
                            "Explain and summarize briefly this History paragraph: «${chunk.title}» (${chunk.folderTitle} - p.${chunk.formattedPageNumber()})"
                        }
                        onAskAlphaGo(prompt)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = CosmicDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ask_chunk_${chunk.chunkId}")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "اشرح لي مع ألفا جو" else "Explain with Alpha Go",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = { onSpeakParagraph("${chunk.title}. ${chunk.content}") },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CosmicLight.copy(alpha = 0.7f))
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
                        .testTag("speak_chunk_${chunk.chunkId}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isAr) "استماع للفقرة" else "Listen to paragraph",
                        tint = GoldAccent
                    )
                }

                IconButton(
                    onClick = onQuizLesson,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CosmicLight.copy(alpha = 0.7f))
                        .border(1.dp, EgyptianCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = if (isAr) "اختبار في الدرس" else "Lesson quiz",
                        tint = EgyptianCyan
                    )
                }
            }
        }
    }
}
