package com.example.service

import android.content.Context
import android.util.Log
import com.example.data.model.CloudRagBook
import com.example.data.model.CloudRagChunk
import com.example.data.model.CloudRagFolder
import com.example.data.model.SeedRagBookBundle
import org.json.JSONArray
import org.json.JSONObject

/**
 * Loads the pre-converted curriculum RAG textbook asset(s) (e.g., Prep 1 Social Studies Term 1)
 * divided into structured thematic folders and cited study paragraphs so students can browse,
 * search, study, and quiz directly without needing to upload or parse raw PDFs at runtime.
 */
object BundledCurriculumRagProvider {

    private const val TAG = "CurriculumRagProvider"
    private const val PREP1_SOCIAL_STUDIES_ASSET = "rag/social_studies_prep1_t1.json"
    const val PREP1_SOCIAL_STUDIES_BOOK_ID = "book_prep1_t1_social_studies"
    private const val PREP2_SOCIAL_STUDIES_ASSET = "rag/social_studies_prep2_t1.json"
    const val PREP2_SOCIAL_STUDIES_BOOK_ID = "book_prep2_t1_social_studies"
    private const val PREP3_SOCIAL_STUDIES_ASSET = "rag/social_studies_prep3_t1.json"
    const val PREP3_SOCIAL_STUDIES_BOOK_ID = "book_prep3_t1_social_studies"

    @Volatile
    private var cachedBundles: List<SeedRagBookBundle>? = null

    fun getCurriculumBundles(context: Context): List<SeedRagBookBundle> {
        cachedBundles?.let { return it }
        synchronized(this) {
            cachedBundles?.let { return it }
            val appCtx = context.applicationContext ?: context
            val loaded = listOfNotNull(
                loadBundleFromAsset(appCtx, PREP1_SOCIAL_STUDIES_ASSET),
                loadBundleFromAsset(appCtx, PREP2_SOCIAL_STUDIES_ASSET),
                loadBundleFromAsset(appCtx, PREP3_SOCIAL_STUDIES_ASSET)
            )
            if (loaded.isNotEmpty()) {
                cachedBundles = loaded
            }
            return loaded
        }
    }

    fun getCurriculumBooks(context: Context): List<CloudRagBook> =
        getCurriculumBundles(context).map { it.book }

    fun getCurriculumFolders(context: Context, bookId: String? = null): List<CloudRagFolder> =
        getCurriculumBundles(context)
            .flatMap { it.folders }
            .let { list -> if (bookId.isNullOrBlank()) list else list.filter { it.bookId == bookId } }
            .sortedBy { it.folderIndex }

    fun getCurriculumChunksForFolder(context: Context, folderId: String): List<CloudRagChunk> =
        getCurriculumBundles(context)
            .flatMap { it.chunks }
            .filter { it.folderId == folderId }
            .sortedBy { it.chunkIndex }

    fun getAllCurriculumChunks(context: Context, bookId: String? = null): List<CloudRagChunk> =
        getCurriculumBundles(context)
            .flatMap { it.chunks }
            .let { list -> if (bookId.isNullOrBlank()) list else list.filter { it.bookId == bookId } }
            .sortedBy { it.chunkIndex }

    fun getCurriculumUnitCategories(context: Context, bookId: String): List<String> =
        getCurriculumFolders(context, bookId)
            .map { it.category.trim() }
            .filter { it.startsWith("الوحدة") }
            .distinct()

    fun getCurriculumChunksForUnit(
        context: Context,
        bookId: String,
        unitCategory: String
    ): List<CloudRagChunk> {
        val normUnit = unitCategory.trim()
        val matchingFolderIds = getCurriculumFolders(context, bookId)
            .filter { it.category.trim() == normUnit }
            .map { it.folderId }
            .toSet()
        if (matchingFolderIds.isEmpty()) return emptyList()
        return getAllCurriculumChunks(context, bookId)
            .filter { it.folderId in matchingFolderIds }
    }

    private fun loadBundleFromAsset(context: Context, assetPath: String): SeedRagBookBundle? {
        return runCatching {
            val rawJson = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseSeedRagBookBundle(rawJson)
        }.onFailure { err ->
            Log.e(TAG, "Failed loading curriculum RAG bundle from $assetPath: ${err.message}", err)
        }.getOrNull()
    }

    internal fun parseSeedRagBookBundle(rawJson: String): SeedRagBookBundle {
        val root = JSONObject(rawJson)
        val bookObj = root.getJSONObject("book")
        val foldersArr = root.getJSONArray("folders")
        val chunksArr = root.getJSONArray("chunks")

        val bookId = bookObj.getString("bookId")
        val bookTitle = bookObj.getString("title")

        val chunks = buildList {
            for (i in 0 until chunksArr.length()) {
                val c = chunksArr.getJSONObject(i)
                add(
                    CloudRagChunk(
                        docId = c.getString("chunkId"),
                        chunkId = c.getString("chunkId"),
                        bookId = c.optString("bookId", bookId),
                        bookTitle = c.optString("bookTitle", bookTitle),
                        folderId = c.getString("folderId"),
                        folderTitle = c.getString("folderTitle"),
                        ownerId = "curriculum_official",
                        isShared = true,
                        chunkIndex = c.optInt("chunkIndex", i + 1),
                        pageRange = c.optString("pageRange", "1"),
                        title = c.optString("title", ""),
                        content = c.optString("content", ""),
                        keywords = jsonArrayToStringList(c.optJSONArray("keywords"))
                    )
                )
            }
        }

        val chunkCountByFolder = chunks.groupingBy { it.folderId }.eachCount()

        val folders = buildList {
            for (i in 0 until foldersArr.length()) {
                val f = foldersArr.getJSONObject(i)
                val fId = f.getString("folderId")
                add(
                    CloudRagFolder(
                        docId = fId,
                        folderId = fId,
                        bookId = f.optString("bookId", bookId),
                        bookTitle = f.optString("bookTitle", bookTitle),
                        ownerId = "curriculum_official",
                        isShared = true,
                        folderIndex = f.optInt("folderIndex", i + 1),
                        folderTitle = f.optString("folderTitle", ""),
                        category = f.optString("category", "درس"),
                        pageRange = f.optString("pageRange", "1"),
                        topicSummary = f.optString("topicSummary", ""),
                        chunkCount = chunkCountByFolder[fId] ?: f.optInt("chunkCount", 0),
                        keywords = jsonArrayToStringList(f.optJSONArray("keywords"))
                    )
                )
            }
        }

        val book = CloudRagBook(
            docId = bookId,
            bookId = bookId,
            ownerId = "curriculum_official",
            isShared = bookObj.optBoolean("isShared", true),
            title = bookTitle,
            author = bookObj.optString("author", ""),
            eraCategory = bookObj.optString("eraCategory", "أولى إعدادي • الترم الأول"),
            summary = bookObj.optString("summary", ""),
            pageCount = bookObj.optInt("pageCount", 108),
            folderCount = folders.size,
            chunkCount = chunks.size,
            keywords = jsonArrayToStringList(bookObj.optJSONArray("keywords"))
        )

        return SeedRagBookBundle(
            book = book,
            folders = folders,
            chunks = chunks
        )
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }
}
