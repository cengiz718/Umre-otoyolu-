package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

@Keep
@IgnoreExtraProperties
data class TravelGroup(
    @DocumentId val id: String = "",
    val name: String = "",
    val creatorUid: String = "",
    val meetingNote: String = "",
    val memberUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupMemberLocation(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val statusNote: String = "",
    val sharingEnabled: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracyMeters: Double = 0.0,
    val updatedAt: Timestamp? = null
)

class GroupSafetyRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id)
    )

    private fun requireUserId(): String {
        val uid = Firebase.auth.currentUser?.uid
        require(!uid.isNullOrBlank()) { "Bu işlem için Google ile giriş yapmalısınız." }
        return uid
    }

    fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        return buildString {
            repeat(8) { append(chars[rnd.nextInt(chars.length)]) }
        }
    }

    fun normalizeCode(raw: String): String =
        raw.trim().uppercase().replace("-", "").replace(" ", "")

    fun observeMyGroups(uid: String): Flow<List<TravelGroup>> =
        db.collection("travelGroups")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(TravelGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { e ->
                if (e is CancellationException && e.cause !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.LIST, "travelGroups")
                throw e
            }

    fun observeGroupMembers(groupId: String): Flow<List<GroupMemberLocation>> =
        db.collection("travelGroups")
            .document(groupId)
            .collection("members")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    doc.toObject(GroupMemberLocation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { e ->
                if (e is CancellationException && e.cause !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.LIST, "travelGroups/$groupId/members")
                throw e
            }

    suspend fun createGroup(
        groupName: String,
        meetingNote: String,
        displayName: String
    ): Result<String> {
        val cleanName = groupName.trim()
        val cleanMeeting = meetingNote.trim().take(160)
        val cleanDisplay = displayName.trim().ifBlank { "Yolcu" }.take(60)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Grup adı en az 2 karakter olmalıdır."))
        }
        return try {
            val uid = requireUserId()
            val code = generateInviteCode()
            val ref = db.collection("travelGroups").document(code)
            val data = mapOf(
                "name" to cleanName.take(60),
                "creatorUid" to uid,
                "meetingNote" to cleanMeeting,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(data).await()

            val memberData = mapOf(
                "uid" to uid,
                "displayName" to cleanDisplay,
                "statusNote" to "Grubu oluşturdu",
                "sharingEnabled" to false,
                "latitude" to 0.0,
                "longitude" to 0.0,
                "accuracyMeters" to 0.0,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.collection("members").document(uid).set(memberData).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "travelGroups")
            Result.failure(e)
        }
    }

    suspend fun joinGroup(rawCode: String, displayName: String): Result<String> {
        val code = normalizeCode(rawCode)
        val cleanDisplay = displayName.trim().ifBlank { "Yolcu" }.take(60)
        if (!code.matches(Regex("^[A-Z0-9]{6,16}$"))) {
            return Result.failure(IllegalArgumentException("Geçerli bir 6-16 haneli davet kodu girin."))
        }
        return try {
            val uid = requireUserId()
            val ref = db.collection("travelGroups").document(code)
            val doc = ref.get().await()
            if (!doc.exists()) {
                return Result.failure(IllegalArgumentException("Bu davet koduna sahip bir grup bulunamadı."))
            }
            val currentMembers = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            if (uid !in currentMembers) {
                if (currentMembers.size >= 25) {
                    return Result.failure(IllegalStateException("Bu grup maksimum 25 üye kapasitesine ulaştı."))
                }
                val nextMembers = currentMembers + uid
                ref.update(
                    mapOf(
                        "memberUids" to nextMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val memberData = mapOf(
                "uid" to uid,
                "displayName" to cleanDisplay,
                "statusNote" to "Gruba katıldı",
                "sharingEnabled" to false,
                "latitude" to 0.0,
                "longitude" to 0.0,
                "accuracyMeters" to 0.0,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.collection("members").document(uid).set(memberData).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "travelGroups/$code")
            Result.failure(e)
        }
    }

    suspend fun updateMyLocation(
        groupId: String,
        displayName: String,
        statusNote: String,
        sharingEnabled: Boolean,
        latitude: Double,
        longitude: Double,
        accuracyMeters: Double
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val safeLat = latitude.coerceIn(-90.0, 90.0)
            val safeLon = longitude.coerceIn(-180.0, 180.0)
            val safeAcc = accuracyMeters.coerceAtLeast(0.0)
            val data = mapOf(
                "uid" to uid,
                "displayName" to displayName.trim().ifBlank { "Yolcu" }.take(60),
                "statusNote" to statusNote.trim().take(120),
                "sharingEnabled" to sharingEnabled,
                "latitude" to safeLat,
                "longitude" to safeLon,
                "accuracyMeters" to safeAcc,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("travelGroups")
                .document(groupId)
                .collection("members")
                .document(uid)
                .set(data)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "travelGroups/$groupId/members")
            Result.failure(e)
        }
    }

    suspend fun updateMeetingNote(groupId: String, meetingNote: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("travelGroups")
                .document(groupId)
                .update(
                    mapOf(
                        "meetingNote" to meetingNote.trim().take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "travelGroups/$groupId")
            Result.failure(e)
        }
    }

    suspend fun leaveGroup(group: TravelGroup): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = db.collection("travelGroups").document(group.id)
            runCatching { ref.collection("members").document(uid).delete().await() }
            if (group.creatorUid == uid && group.memberUids.size <= 1) {
                ref.delete().await()
            } else {
                val remaining = group.memberUids.filterNot { it == uid }
                if (remaining.isNotEmpty()) {
                    ref.update(
                        mapOf(
                            "memberUids" to remaining,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "travelGroups/${group.id}")
            Result.failure(e)
        }
    }
}
