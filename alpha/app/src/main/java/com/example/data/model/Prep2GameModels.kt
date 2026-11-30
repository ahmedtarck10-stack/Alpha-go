package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray
import org.json.JSONObject

enum class Prep2ChallengeType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    TIMELINE_MATCH
}

data class Prep2GameWorld(
    val worldId: String,
    val worldNumber: Int,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val bookUnitLabelAr: String,
    val bookUnitLabelEn: String,
    val folderIds: List<String>,
    val accentHex: Long
)

data class Prep2GameQuestion(
    val id: String,
    val worldId: String,
    val challengeType: Prep2ChallengeType,
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val explanationEn: String,
    val bookPageRange: String,
    val ragHintChunkId: String,
    val isAiGenerated: Boolean = false
)

data class Prep2Badge(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val emoji: String
)

/**
 * Persistent student progress for the Prep 2 Social Studies game stored in Firestore:
 * `/users/{uid}/prep2_game/main_progress`.
 */
@Keep
@IgnoreExtraProperties
data class Prep2GameProgress(
    @DocumentId val docId: String = "main_progress",
    val progressId: String = "main_progress",
    val userId: String = "",
    val totalScore: Int = 0,
    val bestRunScore: Int = 0,
    val totalStars: Int = 0,
    val bestStreak: Int = 0,
    val totalCorrect: Int = 0,
    val totalAnswered: Int = 0,
    val world1Stars: Int = 0,
    val world2Stars: Int = 0,
    val world3Stars: Int = 0,
    val world4Stars: Int = 0,
    val completedWorlds: List<String> = emptyList(),
    val earnedBadges: List<String> = emptyList(),
    val rankTitle: String = DEFAULT_RANK_TITLE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun starsForWorld(worldId: String): Int = when (worldId) {
        "world_1" -> world1Stars
        "world_2" -> world2Stars
        "world_3" -> world3Stars
        "world_4" -> world4Stars
        else -> 0
    }

    fun toCreateMap(authenticatedUid: String): Map<String, Any> = buildMap {
        put("progressId", "main_progress")
        put("userId", authenticatedUid)
        put("totalScore", totalScore.coerceIn(0, 1_000_000))
        put("bestRunScore", bestRunScore.coerceIn(0, 100_000))
        put("totalStars", recomputedTotalStars().coerceIn(0, 12))
        put("bestStreak", bestStreak.coerceIn(0, 500))
        put("totalCorrect", totalCorrect.coerceIn(0, 50_000))
        put("totalAnswered", totalAnswered.coerceIn(0, 50_000))
        put("world1Stars", world1Stars.coerceIn(0, 3))
        put("world2Stars", world2Stars.coerceIn(0, 3))
        put("world3Stars", world3Stars.coerceIn(0, 3))
        put("world4Stars", world4Stars.coerceIn(0, 3))
        put("completedWorlds", sanitizeStringList(completedWorlds, 10))
        put("earnedBadges", sanitizeStringList(earnedBadges, 20))
        put("rankTitle", rankTitle.ifBlank { DEFAULT_RANK_TITLE }.take(100))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(includeCreatedAtIfMissing: Boolean): Map<String, Any> = buildMap {
        put("totalScore", totalScore.coerceIn(0, 1_000_000))
        put("bestRunScore", bestRunScore.coerceIn(0, 100_000))
        put("totalStars", recomputedTotalStars().coerceIn(0, 12))
        put("bestStreak", bestStreak.coerceIn(0, 500))
        put("totalCorrect", totalCorrect.coerceIn(0, 50_000))
        put("totalAnswered", totalAnswered.coerceIn(0, 50_000))
        put("world1Stars", world1Stars.coerceIn(0, 3))
        put("world2Stars", world2Stars.coerceIn(0, 3))
        put("world3Stars", world3Stars.coerceIn(0, 3))
        put("world4Stars", world4Stars.coerceIn(0, 3))
        put("completedWorlds", sanitizeStringList(completedWorlds, 10))
        put("earnedBadges", sanitizeStringList(earnedBadges, 20))
        put("rankTitle", rankTitle.ifBlank { DEFAULT_RANK_TITLE }.take(100))
        if (includeCreatedAtIfMissing) {
            put("createdAt", FieldValue.serverTimestamp())
        }
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun recomputedTotalStars(): Int =
        world1Stars.coerceIn(0, 3) +
            world2Stars.coerceIn(0, 3) +
            world3Stars.coerceIn(0, 3) +
            world4Stars.coerceIn(0, 3)

    fun mergeWith(other: Prep2GameProgress, targetUid: String = userId.ifBlank { other.userId }): Prep2GameProgress {
        val w1 = maxOf(world1Stars, other.world1Stars).coerceIn(0, 3)
        val w2 = maxOf(world2Stars, other.world2Stars).coerceIn(0, 3)
        val w3 = maxOf(world3Stars, other.world3Stars).coerceIn(0, 3)
        val w4 = maxOf(world4Stars, other.world4Stars).coerceIn(0, 3)
        val starsSum = (w1 + w2 + w3 + w4).coerceIn(0, 12)
        val mergedScore = maxOf(totalScore, other.totalScore).coerceIn(0, 1_000_000)
        val mergedBestRun = maxOf(bestRunScore, other.bestRunScore).coerceIn(0, 100_000)
        val mergedStreak = maxOf(bestStreak, other.bestStreak).coerceIn(0, 500)
        val mergedCorrect = maxOf(totalCorrect, other.totalCorrect).coerceIn(0, 50_000)
        val mergedAnswered = maxOf(totalAnswered, other.totalAnswered).coerceIn(0, 50_000)
        val mergedWorlds = (completedWorlds + other.completedWorlds).distinct().take(10)
        val mergedBadges = (earnedBadges + other.earnedBadges).distinct().take(20)
        return copy(
            docId = "main_progress",
            progressId = "main_progress",
            userId = targetUid,
            totalScore = mergedScore,
            bestRunScore = mergedBestRun,
            totalStars = starsSum,
            bestStreak = mergedStreak,
            totalCorrect = mergedCorrect,
            totalAnswered = mergedAnswered,
            world1Stars = w1,
            world2Stars = w2,
            world3Stars = w3,
            world4Stars = w4,
            completedWorlds = mergedWorlds,
            earnedBadges = mergedBadges,
            rankTitle = resolveRankTitle(starsSum, mergedScore),
            createdAt = createdAt ?: other.createdAt,
            updatedAt = updatedAt ?: other.updatedAt
        )
    }

    fun toLocalJsonString(): String {
        return JSONObject().apply {
            put("userId", userId)
            put("totalScore", totalScore)
            put("bestRunScore", bestRunScore)
            put("totalStars", recomputedTotalStars())
            put("bestStreak", bestStreak)
            put("totalCorrect", totalCorrect)
            put("totalAnswered", totalAnswered)
            put("world1Stars", world1Stars)
            put("world2Stars", world2Stars)
            put("world3Stars", world3Stars)
            put("world4Stars", world4Stars)
            put("completedWorlds", JSONArray(completedWorlds))
            put("earnedBadges", JSONArray(earnedBadges))
            put("rankTitle", rankTitle)
        }.toString()
    }

    companion object {
        const val DEFAULT_RANK_TITLE = "مستكشف ناشئ"

        fun sanitizeStringList(items: List<String>, limit: Int): List<String> =
            items.map { it.replace('\u001F', ' ').replace(Regex("\\s+"), " ").trim().take(100) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(limit)

        fun resolveRankTitle(stars: Int, totalScore: Int): String = when {
            stars >= 11 || totalScore >= 2800 -> "بطل أوراسيا الذهبي"
            stars >= 8 || totalScore >= 1800 -> "حارس الحضارات"
            stars >= 4 || totalScore >= 900 -> "رحالة تانية إعدادي"
            stars >= 1 || totalScore > 0 -> "مكتشف المعرفة"
            else -> DEFAULT_RANK_TITLE
        }

        fun fromSnapshot(doc: DocumentSnapshot): Prep2GameProgress {
            val data = doc.data ?: return Prep2GameProgress()
            val w1 = (data["world1Stars"] as? Number)?.toInt()?.coerceIn(0, 3) ?: 0
            val w2 = (data["world2Stars"] as? Number)?.toInt()?.coerceIn(0, 3) ?: 0
            val w3 = (data["world3Stars"] as? Number)?.toInt()?.coerceIn(0, 3) ?: 0
            val w4 = (data["world4Stars"] as? Number)?.toInt()?.coerceIn(0, 3) ?: 0
            val computedStars = (w1 + w2 + w3 + w4).coerceIn(0, 12)
            val rawScore = (data["totalScore"] as? Number)?.toInt()?.coerceIn(0, 1_000_000) ?: 0
            val worlds = (data["completedWorlds"] as? List<*>)?.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } } ?: emptyList()
            val badges = (data["earnedBadges"] as? List<*>)?.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } } ?: emptyList()
            return Prep2GameProgress(
                docId = doc.id,
                progressId = doc.getString("progressId") ?: doc.id,
                userId = doc.getString("userId") ?: "",
                totalScore = rawScore,
                bestRunScore = (data["bestRunScore"] as? Number)?.toInt()?.coerceIn(0, 100_000) ?: 0,
                totalStars = (data["totalStars"] as? Number)?.toInt()?.coerceIn(0, 12) ?: computedStars,
                bestStreak = (data["bestStreak"] as? Number)?.toInt()?.coerceIn(0, 500) ?: 0,
                totalCorrect = (data["totalCorrect"] as? Number)?.toInt()?.coerceIn(0, 50_000) ?: 0,
                totalAnswered = (data["totalAnswered"] as? Number)?.toInt()?.coerceIn(0, 50_000) ?: 0,
                world1Stars = w1,
                world2Stars = w2,
                world3Stars = w3,
                world4Stars = w4,
                completedWorlds = worlds,
                earnedBadges = badges,
                rankTitle = doc.getString("rankTitle")?.ifBlank { null } ?: resolveRankTitle(computedStars, rawScore),
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }

        fun fromLocalJsonString(raw: String?): Prep2GameProgress {
            if (raw.isNullOrBlank()) return Prep2GameProgress()
            return runCatching {
                val obj = JSONObject(raw)
                val w1 = obj.optInt("world1Stars", 0).coerceIn(0, 3)
                val w2 = obj.optInt("world2Stars", 0).coerceIn(0, 3)
                val w3 = obj.optInt("world3Stars", 0).coerceIn(0, 3)
                val w4 = obj.optInt("world4Stars", 0).coerceIn(0, 3)
                val stars = (w1 + w2 + w3 + w4).coerceIn(0, 12)
                val score = obj.optInt("totalScore", 0).coerceIn(0, 1_000_000)
                val worldsArr = obj.optJSONArray("completedWorlds")
                val badgesArr = obj.optJSONArray("earnedBadges")
                val worlds = buildList {
                    if (worldsArr != null) {
                        for (i in 0 until worldsArr.length()) {
                            worldsArr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
                        }
                    }
                }
                val badges = buildList {
                    if (badgesArr != null) {
                        for (i in 0 until badgesArr.length()) {
                            badgesArr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
                        }
                    }
                }
                Prep2GameProgress(
                    userId = obj.optString("userId", ""),
                    totalScore = score,
                    bestRunScore = obj.optInt("bestRunScore", 0).coerceIn(0, 100_000),
                    totalStars = stars,
                    bestStreak = obj.optInt("bestStreak", 0).coerceIn(0, 500),
                    totalCorrect = obj.optInt("totalCorrect", 0).coerceIn(0, 50_000),
                    totalAnswered = obj.optInt("totalAnswered", 0).coerceIn(0, 50_000),
                    world1Stars = w1,
                    world2Stars = w2,
                    world3Stars = w3,
                    world4Stars = w4,
                    completedWorlds = worlds,
                    earnedBadges = badges,
                    rankTitle = obj.optString("rankTitle", "").ifBlank { resolveRankTitle(stars, score) }
                )
            }.getOrDefault(Prep2GameProgress())
        }
    }
}

/**
 * Public leaderboard entry (no PII) stored in `/prep2_game_scores/{userId}`.
 */
@Keep
@IgnoreExtraProperties
data class Prep2LeaderboardEntry(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val totalScore: Int = 0,
    val totalStars: Int = 0,
    val bestStreak: Int = 0,
    val completedWorldsCount: Int = 0,
    val rankTitle: String = Prep2GameProgress.DEFAULT_RANK_TITLE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(authenticatedUid: String, safeDisplayName: String): Map<String, Any> = mapOf(
        "userId" to authenticatedUid,
        "displayName" to safeDisplayName.ifBlank { "بطل Alpha Go" }.take(100),
        "totalScore" to totalScore.coerceIn(0, 1_000_000),
        "totalStars" to totalStars.coerceIn(0, 12),
        "bestStreak" to bestStreak.coerceIn(0, 500),
        "completedWorldsCount" to completedWorldsCount.coerceIn(0, 4),
        "rankTitle" to rankTitle.ifBlank { Prep2GameProgress.DEFAULT_RANK_TITLE }.take(100),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(safeDisplayName: String, includeCreatedAtIfMissing: Boolean): Map<String, Any> = buildMap {
        put("displayName", safeDisplayName.ifBlank { "بطل Alpha Go" }.take(100))
        put("totalScore", totalScore.coerceIn(0, 1_000_000))
        put("totalStars", totalStars.coerceIn(0, 12))
        put("bestStreak", bestStreak.coerceIn(0, 500))
        put("completedWorldsCount", completedWorldsCount.coerceIn(0, 4))
        put("rankTitle", rankTitle.ifBlank { Prep2GameProgress.DEFAULT_RANK_TITLE }.take(100))
        if (includeCreatedAtIfMissing) {
            put("createdAt", FieldValue.serverTimestamp())
        }
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): Prep2LeaderboardEntry {
            val data = doc.data ?: return Prep2LeaderboardEntry(docId = doc.id, userId = doc.id)
            return Prep2LeaderboardEntry(
                docId = doc.id,
                userId = doc.getString("userId") ?: doc.id,
                displayName = doc.getString("displayName") ?: "بطل Alpha Go",
                totalScore = (data["totalScore"] as? Number)?.toInt()?.coerceIn(0, 1_000_000) ?: 0,
                totalStars = (data["totalStars"] as? Number)?.toInt()?.coerceIn(0, 12) ?: 0,
                bestStreak = (data["bestStreak"] as? Number)?.toInt()?.coerceIn(0, 500) ?: 0,
                completedWorldsCount = (data["completedWorldsCount"] as? Number)?.toInt()?.coerceIn(0, 4) ?: 0,
                rankTitle = doc.getString("rankTitle") ?: Prep2GameProgress.DEFAULT_RANK_TITLE,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}
