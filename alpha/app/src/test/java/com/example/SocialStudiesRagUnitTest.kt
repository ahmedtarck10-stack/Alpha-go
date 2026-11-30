package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.FirestoreRagRepository
import com.example.service.BundledCurriculumRagProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SocialStudiesRagUnitTest {

    @Test
    fun `Prep 1 History PDF RAG bundle loads 8 folders and 18 valid paragraphs within Firestore limits`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundles = BundledCurriculumRagProvider.getCurriculumBundles(context)
        assertEquals(3, bundles.size)

        val bundle = bundles.first { it.book.bookId == BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID }
        val book = bundle.book
        assertEquals(BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID, book.bookId)
        assertFalse(book.bookId in FirestoreRagRepository.LEGACY_SEED_BOOK_IDS)
        assertEquals(8, bundle.folders.size)
        assertEquals(18, bundle.chunks.size)
        assertTrue(book.summary.length <= 3000)
        assertTrue(book.keywords.size <= 40)

        for (folder in bundle.folders) {
            assertTrue("Folder ${folder.folderId} title blank", folder.folderTitle.isNotBlank())
            assertTrue("Folder ${folder.folderId} topicSummary exceeds 4000", folder.topicSummary.length <= 4000)
            assertTrue("Folder ${folder.folderId} has 0 chunks", folder.chunkCount > 0)
            assertTrue("Folder ${folder.folderId} pageRange blank", folder.pageRange.isNotBlank())
            assertTrue("Folder ${folder.folderId} keywords > 50", folder.keywords.size <= 50)
        }

        for (chunk in bundle.chunks) {
            assertTrue("Chunk ${chunk.chunkId} title blank", chunk.title.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} content too short", chunk.content.length >= 100)
            assertTrue("Chunk ${chunk.chunkId} content exceeds 25000", chunk.content.length <= 25000)
            assertTrue("Chunk ${chunk.chunkId} pageRange blank", chunk.pageRange.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} keywords > 40", chunk.keywords.size <= 40)
        }
    }

    @Test
    fun `Prep 2 History PDF RAG bundle loads 8 folders and 23 valid paragraphs within Firestore limits`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundles = BundledCurriculumRagProvider.getCurriculumBundles(context)
        val prep2 = bundles.first { it.book.bookId == BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID }
        val book = prep2.book
        assertEquals(BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID, book.bookId)
        assertFalse(book.bookId in FirestoreRagRepository.LEGACY_SEED_BOOK_IDS)
        assertEquals(8, prep2.folders.size)
        assertEquals(23, prep2.chunks.size)
        assertTrue(book.summary.length <= 3000)
        assertTrue(book.keywords.size <= 40)

        for (folder in prep2.folders) {
            assertTrue("Folder ${folder.folderId} title blank", folder.folderTitle.isNotBlank())
            assertTrue("Folder ${folder.folderId} topicSummary exceeds 4000", folder.topicSummary.length <= 4000)
            assertTrue("Folder ${folder.folderId} has 0 chunks", folder.chunkCount > 0)
            assertTrue("Folder ${folder.folderId} pageRange blank", folder.pageRange.isNotBlank())
            assertTrue("Folder ${folder.folderId} keywords > 50", folder.keywords.size <= 50)
        }

        for (chunk in prep2.chunks) {
            assertTrue("Chunk ${chunk.chunkId} title blank", chunk.title.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} content too short", chunk.content.length >= 100)
            assertTrue("Chunk ${chunk.chunkId} content exceeds 25000", chunk.content.length <= 25000)
            assertTrue("Chunk ${chunk.chunkId} pageRange blank", chunk.pageRange.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} keywords > 40", chunk.keywords.size <= 40)
        }
    }

    @Test
    fun `Prep 3 History PDF RAG bundle loads 9 folders and 20 valid paragraphs within Firestore limits`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundles = BundledCurriculumRagProvider.getCurriculumBundles(context)
        val prep3 = bundles.first { it.book.bookId == BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID }
        val book = prep3.book
        assertEquals(BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID, book.bookId)
        assertFalse(book.bookId in FirestoreRagRepository.LEGACY_SEED_BOOK_IDS)
        assertEquals(9, prep3.folders.size)
        assertEquals(20, prep3.chunks.size)
        assertTrue(book.summary.length <= 3000)
        assertTrue(book.keywords.size <= 40)
        assertTrue(book.keywords.all { it.length in 1..100 && !it.contains("\u001F") })

        for (folder in prep3.folders) {
            assertTrue("Folder ${folder.folderId} title blank", folder.folderTitle.isNotBlank())
            assertTrue("Folder ${folder.folderId} topicSummary exceeds 4000", folder.topicSummary.length <= 4000)
            assertTrue("Folder ${folder.folderId} has 0 chunks", folder.chunkCount > 0)
            assertTrue("Folder ${folder.folderId} pageRange blank", folder.pageRange.isNotBlank())
            assertTrue("Folder ${folder.folderId} keywords > 50", folder.keywords.size <= 50)
            assertTrue(folder.keywords.all { it.length in 1..100 && !it.contains("\u001F") })
        }

        for (chunk in prep3.chunks) {
            assertTrue("Chunk ${chunk.chunkId} title blank", chunk.title.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} content too short", chunk.content.length >= 100)
            assertTrue("Chunk ${chunk.chunkId} content exceeds 25000", chunk.content.length <= 25000)
            assertTrue("Chunk ${chunk.chunkId} pageRange blank", chunk.pageRange.isNotBlank())
            assertTrue("Chunk ${chunk.chunkId} keywords > 40", chunk.keywords.size <= 40)
            assertTrue(chunk.keywords.all { it.length in 1..100 && !it.contains("\u001F") })
        }
    }

    @Test
    fun `Curriculum RAG retriever matches History units across all grades and rejects off-book queries`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = FirestoreRagRepository(
            db = null,
            appContext = context,
            authProvider = { null }
        )

        val u1Hits = repo.retrieveCurriculumPassages("ما أهم الحضارات الإفريقية القديمة مثل كوش وأكسوم وبونت؟")
        assertTrue("Expected Prep 1 Unit 1 History hits", u1Hits.isNotEmpty())
        assertTrue(u1Hits.any { it.chunk.folderId == "prep1_ss_f04_u1_l3" })

        val u2Hits = repo.retrieveCurriculumPassages("ما أهم أعمال الملك سنوسرت الثالث وقناة سيزوستريس وسد اللاهون؟")
        assertTrue("Expected Prep 1 Unit 2 History hits", u2Hits.isNotEmpty())
        assertTrue(u2Hits.any { it.chunk.chunkId == "prep1_ss_c16_middle_kingdom_kings" })

        val u4Hits = repo.retrieveCurriculumPassages("ما دور الأزهر الشريف ورواق الجبرتية والمغاربة في إفريقيا؟")
        assertTrue("Expected Prep 1 Unit 4 History hits", u4Hits.isNotEmpty())
        assertTrue(u4Hits.any { it.chunk.chunkId == "prep1_ss_c32_egypt_medieval_cultural_azhar" })

        // Prep 2 History RAG retrieval across units
        val prep2U2Hammurabi = repo.retrieveCurriculumPassages("من أصدر قوانين حمورابي في بلاد العراق القديم؟")
        assertTrue("Expected Prep 2 Unit 2 Iraq History hits", prep2U2Hammurabi.isNotEmpty())
        assertTrue(prep2U2Hammurabi.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID })

        val prep2U2Islamic = repo.retrieveCurriculumPassages("ما دور بيت الحكمة والخوارزمي وابن سينا في الحضارة الإسلامية؟")
        assertTrue("Expected Prep 2 Unit 2 Islamic History hits", prep2U2Islamic.isNotEmpty())
        assertTrue(prep2U2Islamic.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID })

        val prep2U4 = repo.retrieveCurriculumPassages("ما نتائج معركة أكتيوم البحرية عام 31 ق م؟")
        assertTrue("Expected Prep 2 Unit 4 Roman History hits", prep2U4.isNotEmpty())
        assertTrue(prep2U4.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID })

        // Prep 3 History RAG retrieval across units
        val prep3U1 = repo.retrieveCurriculumPassages("ما إنجازات حضارة المايا والإنكا ونظام الكيبو؟")
        assertTrue("Expected Prep 3 Unit 1 History hits", prep3U1.isNotEmpty())
        assertTrue(prep3U1.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID })

        val prep3U2 = repo.retrieveCurriculumPassages("ما شروط معاهدة لندن 1840 ومذبحة القلعة في عهد محمد علي؟")
        assertTrue("Expected Prep 3 Unit 2 History hits", prep3U2.isNotEmpty())
        assertTrue(prep3U2.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID })

        val prep3U4 = repo.retrieveCurriculumPassages("ماذا حدث في معركة التل الكبير عام 1882 وخيانة ديليسبس؟")
        assertTrue("Expected Prep 3 Unit 4 History hits", prep3U4.isNotEmpty())
        assertTrue(prep3U4.any { it.chunk.bookId == BundledCurriculumRagProvider.PREP3_SOCIAL_STUDIES_BOOK_ID })

        val offBookHits = repo.retrieveCurriculumPassages("ازاي اعمل كود بايثون او موديل في بلندر")
        assertTrue("Expected zero History RAG hits for Blender/Python query", offBookHits.isEmpty())

        val lessonQuizChunks = repo.getCurriculumPassagesForQuiz(
            bookId = BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID,
            folderId = "prep1_ss_f04_u1_l3",
            limit = 5
        )
        assertEquals(1, lessonQuizChunks.size)
        assertTrue(lessonQuizChunks.all { it.folderId == "prep1_ss_f04_u1_l3" })
    }

    @Test
    fun `Prep 2 Game content maps 1-to-1 to Prep 2 RAG chunks and progress merge preserves max stars`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prep2ChunkIds = BundledCurriculumRagProvider
            .getAllCurriculumChunks(context, BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID)
            .map { it.chunkId }
            .toSet()

        assertEquals(4, com.example.service.Prep2GameContentProvider.worlds.size)
        assertEquals(24, com.example.service.Prep2GameContentProvider.allQuestions.size)
        assertEquals(7, com.example.service.Prep2GameContentProvider.badgesCatalog.size)

        for (q in com.example.service.Prep2GameContentProvider.allQuestions) {
            assertTrue("Question ${q.id} options invalid", q.optionsAr.size >= 2 && q.correctIndex in q.optionsAr.indices)
            assertTrue("Missing RAG chunk ${q.ragHintChunkId} for question ${q.id}", q.ragHintChunkId in prep2ChunkIds)
            assertTrue("Hint snippet empty for ${q.id}", com.example.service.Prep2GameContentProvider.getHintSnippet(context, q.ragHintChunkId).isNotBlank())
        }

        val local = com.example.data.model.Prep2GameProgress(
            world1Stars = 3,
            world2Stars = 1,
            totalScore = 800,
            bestStreak = 4,
            completedWorlds = listOf("world_1"),
            earnedBadges = listOf("badge_first_star", "badge_eurasia_geographer")
        )
        val cloud = com.example.data.model.Prep2GameProgress(
            userId = "student_1",
            world1Stars = 2,
            world2Stars = 3,
            world3Stars = 2,
            totalScore = 1500,
            bestStreak = 6,
            completedWorlds = listOf("world_2", "world_3"),
            earnedBadges = listOf("badge_silk_road_scholar", "badge_streak_master")
        )
        val merged = local.mergeWith(cloud, targetUid = "student_1")
        assertEquals(3, merged.world1Stars)
        assertEquals(3, merged.world2Stars)
        assertEquals(2, merged.world3Stars)
        assertEquals(8, merged.totalStars)
        assertEquals(1500, merged.totalScore)
        assertEquals(6, merged.bestStreak)
        assertTrue(merged.completedWorlds.containsAll(listOf("world_1", "world_2", "world_3")))
        assertEquals("حارس الحضارات", merged.rankTitle)
    }

    @Test
    fun `Unit-filtered quiz passages and CloudVideoItem grade-unit resolution work across all 3 grades`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = FirestoreRagRepository(
            db = null,
            appContext = context,
            authProvider = { null }
        )

        val prep1Units = BundledCurriculumRagProvider.getCurriculumUnitCategories(
            context,
            BundledCurriculumRagProvider.PREP1_SOCIAL_STUDIES_BOOK_ID
        )
        assertEquals(3, prep1Units.size)

        val unit2Passages = repo.getCurriculumPassagesForQuiz(
            bookId = BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID,
            unitCategory = "الوحدة الثانية",
            limit = 10
        )
        assertTrue("Expected Prep 2 Unit 2 passages", unit2Passages.isNotEmpty())
        assertTrue(unit2Passages.all { it.bookId == BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID })

        val v1 = com.example.data.model.CloudVideoItem(
            videoId = "v1",
            title = "شرح قارة إفريقيا - أولى إعدادي - الوحدة الأولى",
            grade = "prep1",
            unit = "الوحدة الأولى"
        )
        assertEquals("prep1", v1.resolvedGradeKey())
        assertEquals("الوحدة الأولى", v1.resolvedUnitKey())

        val v2 = com.example.data.model.CloudVideoItem(
            videoId = "v2",
            title = "جغرافيا آسيا وأوروبا تانية إعدادي الوحدة 2"
        )
        assertEquals("prep2", v2.resolvedGradeKey())
        assertEquals("الوحدة الثانية", v2.resolvedUnitKey())
    }
}
