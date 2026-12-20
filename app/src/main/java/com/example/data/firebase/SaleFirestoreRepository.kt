package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SaleFirestoreRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google to access Cloud Firestore.")

    private fun sanitizeDocId(raw: String, prefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)
        return cleaned.ifBlank { "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot -> UserProfileDoc.fromSnapshot(snapshot) }
            .catch { err ->
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.GET, path)
                throw err
            }
    }

    suspend fun saveUserProfile(profile: UserProfileDoc): Result<Unit> = runFirestoreWrite(
        operationType = OperationType.WRITE,
        path = "users/${requireUserId()}"
    ) { uid ->
        val ref = db.collection("users").document(uid)
        val existing = ref.get().await()
        if (existing.exists()) {
            ref.update(profile.copy(userId = uid).toUpdateMap()).await()
        } else {
            ref.set(profile.copy(userId = uid).toCreateMap()).await()
        }
    }

    suspend fun deleteUserProfile(): Result<Unit> = runFirestoreWrite(
        operationType = OperationType.DELETE,
        path = "users/${requireUserId()}"
    ) { uid ->
        val favSnap = db.collection("users").document(uid).collection("favorites").get().await()
        val batch = db.batch()
        favSnap.documents.forEach { batch.delete(it.reference) }
        batch.delete(db.collection("users").document(uid))
        batch.commit().await()
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteDoc>> {
        val path = "users/$userId/favorites"
        return db.collection("users").document(userId).collection("favorites")
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { FavoriteDoc.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                throw err
            }
    }

    suspend fun setFavorite(offerId: String, title: String, storeName: String?): Result<Unit> {
        val safeId = sanitizeDocId(offerId, "fav")
        return runFirestoreWrite(
            operationType = OperationType.CREATE,
            path = "users/${Firebase.auth.currentUser?.uid.orEmpty()}/favorites/$safeId"
        ) { uid ->
            val doc = FavoriteDoc(offerId = safeId, title = title, storeName = storeName)
            db.collection("users").document(uid)
                .collection("favorites").document(safeId)
                .set(doc.toCreateMap())
                .await()
        }
    }

    suspend fun removeFavorite(offerId: String): Result<Unit> {
        val safeId = sanitizeDocId(offerId, "fav")
        return runFirestoreWrite(
            operationType = OperationType.DELETE,
            path = "users/${Firebase.auth.currentUser?.uid.orEmpty()}/favorites/$safeId"
        ) { uid ->
            db.collection("users").document(uid)
                .collection("favorites").document(safeId)
                .delete()
                .await()
        }
    }

    fun observePublishedOffers(): Flow<List<CloudOfferDoc>> {
        val path = "offers"
        return db.collection("offers")
            .whereEqualTo("status", "published")
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { CloudOfferDoc.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                throw err
            }
    }

    fun observeMyOffers(ownerId: String): Flow<List<CloudOfferDoc>> {
        val path = "offers"
        return db.collection("offers")
            .whereEqualTo("ownerId", ownerId)
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { CloudOfferDoc.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                throw err
            }
    }

    suspend fun saveCloudOffer(offer: CloudOfferDoc): Result<String> {
        val docId = sanitizeDocId(offer.id, "off")
        val path = "offers/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("offers").document(docId)
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(offer.copy(ownerId = uid).toOwnerUpdateMap("pending_review")).await()
            } else {
                ref.set(offer.copy(ownerId = uid, status = "pending_review").toCreateMap()).await()
            }
            Result.success(docId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setCloudOfferPaused(offerId: String, paused: Boolean): Result<Unit> {
        val docId = sanitizeDocId(offerId, "off")
        return runFirestoreWrite(
            operationType = OperationType.UPDATE,
            path = "offers/$docId"
        ) {
            val nextStatus = if (paused) "paused" else "pending_review"
            db.collection("offers").document(docId)
                .update(
                    mapOf(
                        "status" to nextStatus,
                        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    suspend fun deleteCloudOffer(offerId: String): Result<Unit> {
        val docId = sanitizeDocId(offerId, "off")
        return runFirestoreWrite(
            operationType = OperationType.DELETE,
            path = "offers/$docId"
        ) {
            db.collection("offers").document(docId).delete().await()
        }
    }

    fun observeMyReports(reporterUid: String): Flow<List<CloudReportDoc>> {
        val path = "reports"
        return db.collection("reports")
            .whereEqualTo("reporterUid", reporterUid)
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.documents
                    .mapNotNull { CloudReportDoc.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                throw err
            }
    }

    suspend fun submitCloudReport(report: CloudReportDoc): Result<String> {
        val docId = sanitizeDocId(report.id, "rep")
        val path = "reports/$docId"
        return try {
            val uid = requireUserId()
            db.collection("reports").document(docId)
                .set(report.copy(reporterUid = uid, status = "open").toCreateMap())
                .await()
            Result.success(docId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun runFirestoreWrite(
        operationType: OperationType,
        path: String,
        block: suspend (String) -> Unit
    ): Result<Unit> = try {
        val uid = requireUserId()
        block(uid)
        Result.success(Unit)
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, operationType, path)
        Result.failure(e)
    }
}
