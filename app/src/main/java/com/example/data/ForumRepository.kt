package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ForumRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Forum işlemleri için Google ile giriş yapmalısınız.")
    }

    fun observePosts(): Flow<List<ForumPost>> = flow {
        val uid = requireUserId()
        val path = "forumPosts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLikedPostIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/likedPosts"
        emitAll(
            db.collection("users").document(uid).collection("likedPosts")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeComments(postId: String): Flow<List<ForumComment>> = flow {
        val uid = requireUserId()
        val path = "forumPosts/$postId/comments"
        emitAll(
            db.collection("forumPosts").document(postId).collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPost(
        title: String,
        body: String,
        category: String,
        travelYear: String,
        vehicleType: String
    ): Result<Unit> {
        var docPath = "forumPosts"
        return try {
            val uid = requireUserId()
            val displayName = auth.currentUser?.displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: "Umre Yolcusu"
            val safeName = displayName.take(60).let { if (it.length < 2) "Yolcu" else it }
            val safeTitle = title.trim()
            val safeBody = body.trim()
            require(safeTitle.length in 5..100) { "Başlık 5-100 karakter arasında olmalıdır." }
            require(safeBody.length in 10..2000) { "Paylaşım metni 10-2000 karakter arasında olmalıdır." }

            val docRef = db.collection("forumPosts").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to safeName,
                "title" to safeTitle,
                "body" to safeBody,
                "category" to category,
                "visibility" to "PUBLIC",
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (travelYear.isNotBlank()) payload["travelYear"] = travelYear.trim().take(10)
            if (vehicleType.isNotBlank()) payload["vehicleType"] = vehicleType.trim().take(40)

            docRef.set(payload.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val docPath = "forumPosts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank())
            db.collection("forumPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(post: ForumPost, currentlyLiked: Boolean): Result<Unit> {
        val postId = post.id
        val docPath = "forumPosts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("forumPosts").document(postId)
            val likeRef = db.collection("users").document(uid).collection("likedPosts").document(postId)
            val batch = db.batch()
            if (currentlyLiked) {
                if (post.likesCount > 0) {
                    batch.update(
                        postRef,
                        mapOf(
                            "likesCount" to FieldValue.increment(-1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.delete(likeRef)
            } else {
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    likeRef,
                    mapOf(
                        "postId" to postId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addComment(postId: String, body: String): Result<Unit> {
        val docPath = "forumPosts/$postId/comments"
        return try {
            val uid = requireUserId()
            val displayName = auth.currentUser?.displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: "Umre Yolcusu"
            val safeName = displayName.take(60).let { if (it.length < 2) "Yolcu" else it }
            val safeBody = body.trim()
            require(safeBody.length in 2..800) { "Yorum 2-800 karakter arasında olmalıdır." }

            val postRef = db.collection("forumPosts").document(postId)
            val commentRef = postRef.collection("comments").document()
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to safeName,
                    "body" to safeBody,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String, currentCommentsCount: Long): Result<Unit> {
        val docPath = "forumPosts/$postId/comments/$commentId"
        return try {
            requireUserId()
            val postRef = db.collection("forumPosts").document(postId)
            val commentRef = postRef.collection("comments").document(commentId)
            val batch = db.batch()
            batch.delete(commentRef)
            if (currentCommentsCount > 0) {
                batch.update(
                    postRef,
                    mapOf(
                        "commentsCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
