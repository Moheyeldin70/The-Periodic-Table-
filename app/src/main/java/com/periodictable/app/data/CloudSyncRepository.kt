package com.periodictable.app.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.periodictable.app.model.FirestoreElementCollection
import com.periodictable.app.model.FirestoreQuizAttempt
import com.periodictable.app.model.FirestoreUserProfile
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.LocalQuizAttempt
import com.periodictable.app.model.QuizDifficulty
import com.periodictable.app.model.QuizMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
) {
    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun collectionsRef(uid: String) = userDocRef(uid).collection("collections")
    private fun quizAttemptsRef(uid: String) = userDocRef(uid).collection("quizAttempts")

    fun observeUserProfile(uid: String): Flow<FirestoreUserProfile?> {
        val path = "users/$uid"
        return userDocRef(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
            }
            .catch { error ->
                throw handleFirestoreError(error, OperationType.GET, path)
            }
    }

    fun observeCollections(uid: String): Flow<List<LocalElementCollection>> {
        val path = "users/$uid/collections"
        return collectionsRef(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { querySnapshot ->
                querySnapshot.documents.mapNotNull { doc ->
                    val obj = doc.toObject(
                        FirestoreElementCollection::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ) ?: return@mapNotNull null
                    LocalElementCollection(
                        id = obj.id.ifBlank { doc.id },
                        name = obj.name,
                        description = obj.description,
                        elementNumbers = obj.elementNumbers,
                        colorHex = obj.colorHex,
                        updatedAtEpochMs = obj.updatedAt?.toDate()?.time ?: 0L,
                    )
                }
            }
            .catch { error ->
                throw handleFirestoreError(error, OperationType.LIST, path)
            }
    }

    fun observeQuizAttempts(uid: String): Flow<List<LocalQuizAttempt>> {
        val path = "users/$uid/quizAttempts"
        return quizAttemptsRef(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { querySnapshot ->
                querySnapshot.documents.mapNotNull { doc ->
                    val obj = doc.toObject(
                        FirestoreQuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ) ?: return@mapNotNull null
                    LocalQuizAttempt(
                        id = obj.id.ifBlank { doc.id },
                        mode = QuizMode.fromKey(obj.mode),
                        difficulty = QuizDifficulty.fromKey(obj.difficulty),
                        score = obj.score,
                        totalQuestions = obj.totalQuestions,
                        accuracyPercent = obj.accuracyPercent,
                        createdAtEpochMs = obj.createdAt?.toDate()?.time ?: 0L,
                    )
                }
            }
            .catch { error ->
                throw handleFirestoreError(error, OperationType.LIST, path)
            }
    }

    suspend fun ensureAndMergeProfile(
        uid: String,
        displayName: String,
        email: String?,
        localFavorites: Set<Int>,
        localRecent: List<Int>,
        localMastered: Set<Int>,
        localXp: Int,
        localQuizzesCount: Int,
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = userDocRef(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifEmpty { "Chemistry Explorer" }.take(80)
            val safeEmail = email?.trim()?.takeIf { it.isNotEmpty() }?.take(120)

            if (!snap.exists()) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "favoriteElements" to localFavorites.filter { it in 1..118 }.sorted(),
                    "recentElements" to localRecent.filter { it in 1..118 }.distinct().take(25),
                    "totalXp" to localXp.coerceIn(0, 10_000_000),
                    "quizzesCompleted" to localQuizzesCount.coerceIn(0, 100_000),
                    "flashcardsMastered" to localMastered.filter { it in 1..118 }.sorted(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val existing = snap.toObject(FirestoreUserProfile::class.java)
                val mergedFavorites = ((existing?.favoriteElements ?: emptyList()) + localFavorites)
                    .filter { it in 1..118 }
                    .distinct()
                    .sorted()
                val mergedMastered = ((existing?.flashcardsMastered ?: emptyList()) + localMastered)
                    .filter { it in 1..118 }
                    .distinct()
                    .sorted()
                val mergedRecent = (localRecent + (existing?.recentElements ?: emptyList()))
                    .filter { it in 1..118 }
                    .distinct()
                    .take(25)
                val mergedXp = maxOf(existing?.totalXp ?: 0, localXp).coerceIn(0, 10_000_000)
                val mergedQuizzes = maxOf(existing?.quizzesCompleted ?: 0, localQuizzesCount).coerceIn(0, 100_000)

                val updates = mapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "favoriteElements" to mergedFavorites,
                    "recentElements" to mergedRecent,
                    "totalXp" to mergedXp,
                    "quizzesCompleted" to mergedQuizzes,
                    "flashcardsMastered" to mergedMastered,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun updateFavorites(uid: String, favorites: Set<Int>): Result<Unit> {
        val path = "users/$uid"
        return try {
            userDocRef(uid).update(
                mapOf(
                    "favoriteElements" to favorites.filter { it in 1..118 }.sorted(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun updateRecent(uid: String, recent: List<Int>): Result<Unit> {
        val path = "users/$uid"
        return try {
            userDocRef(uid).update(
                mapOf(
                    "recentElements" to recent.filter { it in 1..118 }.distinct().take(25),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun updateFlashcardsMastered(uid: String, mastered: Set<Int>): Result<Unit> {
        val path = "users/$uid"
        return try {
            userDocRef(uid).update(
                mapOf(
                    "flashcardsMastered" to mastered.filter { it in 1..118 }.sorted(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun saveCollection(uid: String, collection: LocalElementCollection): Result<String> {
        val docId = sanitizeDocumentId(collection.id)
        val path = "users/$uid/collections/$docId"
        return try {
            val docRef = collectionsRef(uid).document(docId)
            val snap = docRef.get().await()
            val safeName = collection.name.trim().ifEmpty { "Study Collection" }.take(60)
            val safeDesc = collection.description.trim().take(200)
            val safeNums = collection.elementNumbers.filter { it in 1..118 }.distinct()
            val safeColor = collection.colorHex.take(16).ifEmpty { "#0284C7" }

            if (!snap.exists()) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "name" to safeName,
                    "description" to safeDesc,
                    "elementNumbers" to safeNums,
                    "colorHex" to safeColor,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf<String, Any?>(
                    "name" to safeName,
                    "description" to safeDesc,
                    "elementNumbers" to safeNums,
                    "colorHex" to safeColor,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun deleteCollection(uid: String, collectionId: String): Result<Unit> {
        val docId = sanitizeDocumentId(collectionId)
        val path = "users/$uid/collections/$docId"
        return try {
            collectionsRef(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
        }
    }

    suspend fun recordQuizAttempt(
        uid: String,
        attempt: LocalQuizAttempt,
        newTotalXp: Int,
        newQuizzesCompleted: Int,
    ): Result<Unit> {
        val docId = sanitizeDocumentId(attempt.id)
        val path = "users/$uid/quizAttempts/$docId"
        return try {
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "mode" to attempt.mode.firestoreKey,
                "difficulty" to attempt.difficulty.firestoreKey,
                "score" to attempt.score.coerceIn(0, 50),
                "totalQuestions" to attempt.totalQuestions.coerceIn(1, 50),
                "accuracyPercent" to attempt.accuracyPercent.coerceIn(0, 100),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            quizAttemptsRef(uid).document(docId).set(payload).await()

            userDocRef(uid).update(
                mapOf(
                    "totalXp" to newTotalXp.coerceIn(0, 10_000_000),
                    "quizzesCompleted" to newQuizzesCompleted.coerceIn(0, 100_000),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
        }
    }

    private fun sanitizeDocumentId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
        return cleaned.ifEmpty { "doc_${System.currentTimeMillis()}" }
    }
}
