package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.Prep2GameProgress
import com.example.data.model.Prep2LeaderboardEntry
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Cloud persistence repository for the Prep 2 Social Studies Game:
 * - Student progress at `/users/{uid}/prep2_game/main_progress`
 * - Public leaderboard (signed-in users, zero PII) at `/prep2_game_scores/{uid}`
 */
class FirestorePrep2GameRepository(
    private val db: FirebaseFirestore?,
    private val authProvider: () -> String? = {
        runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    }
) {
    constructor(context: Context) : this(
        db = resolveDefaultFirestore(context)
    )

    companion object {
        private const val TAG = "Prep2GameRepo"
        const val PROGRESS_DOC_ID = "main_progress"

        private fun resolveDefaultFirestore(context: Context): FirebaseFirestore? {
            val appCtx = context.applicationContext ?: context
            if (!com.example.firebase.ensureFirebaseInitialized(appCtx)) return null
            return runCatching {
                FirebaseFirestore.getInstance(
                    appCtx.getString(R.string.firestore_database_id)
                )
            }.getOrNull()
        }
    }

    private fun requireUserId(): String =
        authProvider()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يرجى تسجيل الدخول بحساب Google لحفظ تقدم اللعبة على Firebase.")

    fun observeUserProgress(uid: String?): Flow<Prep2GameProgress?> {
        val firestore = db ?: return flowOf(null)
        val safeUid = uid?.takeIf { it.isNotBlank() } ?: return flowOf(null)
        return firestore.collection("users")
            .document(safeUid)
            .collection("prep2_game")
            .document(PROGRESS_DOC_ID)
            .snapshots()
            .map { snap ->
                if (snap.exists()) Prep2GameProgress.fromSnapshot(snap) else null
            }
            .catch { err ->
                if (err is CancellationException) throw err
                Log.w(TAG, "observeUserProgress notice: ${err.message}", err)
                emit(null)
            }
    }

    fun observeLeaderboard(isSignedIn: Boolean, limit: Long = 20L): Flow<List<Prep2LeaderboardEntry>> {
        val firestore = db ?: return flowOf(emptyList())
        if (!isSignedIn) return flowOf(emptyList())
        return firestore.collection("prep2_game_scores")
            .orderBy("totalScore", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 50L))
            .snapshots()
            .map { snapshot ->
                snapshot.documents.map { Prep2LeaderboardEntry.fromSnapshot(it) }
            }
            .catch { err ->
                if (err is CancellationException) throw err
                Log.w(TAG, "observeLeaderboard notice: ${err.message}", err)
                emit(emptyList())
            }
    }

    suspend fun getUserProgress(uid: String): Result<Prep2GameProgress?> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext Result.success(null)
        try {
            val snap = firestore.collection("users")
                .document(uid)
                .collection("prep2_game")
                .document(PROGRESS_DOC_ID)
                .get()
                .await()
            Result.success(if (snap.exists()) Prep2GameProgress.fromSnapshot(snap) else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid/prep2_game/$PROGRESS_DOC_ID")
            Result.failure(e)
        }
    }

    /**
     * Merges local progress with any existing cloud document and atomically saves both
     * `/users/{uid}/prep2_game/main_progress` and `/prep2_game_scores/{uid}` while preserving `createdAt`.
     */
    suspend fun saveProgressAndLeaderboard(
        localProgress: Prep2GameProgress,
        displayName: String
    ): Result<Prep2GameProgress> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext Result.failure(
            IllegalStateException("خدمة Firebase غير مفعلة حالياً.")
        )
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return@withContext Result.failure(e)
        }

        val progressRef = firestore.collection("users")
            .document(uid)
            .collection("prep2_game")
            .document(PROGRESS_DOC_ID)
        val leaderboardRef = firestore.collection("prep2_game_scores").document(uid)

        try {
            val merged = firestore.runTransaction { tx ->
                val existingProgressSnap = tx.get(progressRef)
                val existingBoardSnap = tx.get(leaderboardRef)

                val cloudProgress = if (existingProgressSnap.exists()) {
                    Prep2GameProgress.fromSnapshot(existingProgressSnap)
                } else null

                val combined = if (cloudProgress != null) {
                    localProgress.mergeWith(cloudProgress, targetUid = uid)
                } else {
                    localProgress.copy(
                        docId = PROGRESS_DOC_ID,
                        progressId = PROGRESS_DOC_ID,
                        userId = uid
                    )
                }

                if (existingProgressSnap.exists()) {
                    val missingCreated = existingProgressSnap.getTimestamp("createdAt") == null
                    tx.update(progressRef, combined.toUpdateMap(includeCreatedAtIfMissing = missingCreated))
                } else {
                    tx.set(progressRef, combined.toCreateMap(uid))
                }

                val safeName = displayName.replace('\u001F', ' ').trim().ifBlank { "بطل تانية إعدادي" }.take(100)
                val boardEntry = Prep2LeaderboardEntry(
                    docId = uid,
                    userId = uid,
                    displayName = safeName,
                    totalScore = combined.totalScore,
                    totalStars = combined.recomputedTotalStars(),
                    bestStreak = combined.bestStreak,
                    completedWorldsCount = combined.completedWorlds.size.coerceIn(0, 4),
                    rankTitle = combined.rankTitle
                )
                if (existingBoardSnap.exists()) {
                    val missingCreated = existingBoardSnap.getTimestamp("createdAt") == null
                    tx.update(leaderboardRef, boardEntry.toUpdateMap(safeName, includeCreatedAtIfMissing = missingCreated))
                } else {
                    tx.set(leaderboardRef, boardEntry.toCreateMap(uid, safeName))
                }
                combined
            }.await()

            Result.success(merged)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/prep2_game/$PROGRESS_DOC_ID")
            Result.failure(e)
        }
    }
}
