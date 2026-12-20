package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val username: String = "",
    val address: String = "",
    val work: String = "",
    val phone: String = "",
    val birthDate: String = "",
    val gender: String = "ALL",
    val email: String = "",
    val accountRole: String = "buyer",
    val selectedGender: String = "ALL",
    val selectedAreaId: String? = null,
    val marketingConsent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId.take(128))
        put("name", name.take(100))
        put("username", username.take(60))
        put("address", address.take(200))
        put("work", work.take(100))
        put("phone", phone.take(30))
        put("birthDate", birthDate.take(30))
        put("gender", gender.take(20))
        put("email", email.take(120))
        put("accountRole", if (accountRole == "seller") "seller" else "buyer")
        put("selectedGender", selectedGender.takeIf { it in VALID_GENDERS } ?: "ALL")
        selectedAreaId?.takeIf { it.isNotBlank() }?.let { put("selectedAreaId", it.take(60)) }
        put("marketingConsent", marketingConsent)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { true }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("name", name.take(100))
        put("username", username.take(60))
        put("address", address.take(200))
        put("work", work.take(100))
        put("phone", phone.take(30))
        put("birthDate", birthDate.take(30))
        put("gender", gender.take(20))
        put("email", email.take(120))
        put("accountRole", if (accountRole == "seller") "seller" else "buyer")
        put("selectedGender", selectedGender.takeIf { it in VALID_GENDERS } ?: "ALL")
        selectedAreaId?.takeIf { it.isNotBlank() }?.let { put("selectedAreaId", it.take(60)) }
        put("marketingConsent", marketingConsent)
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        private val VALID_GENDERS = setOf("ALL", "MALE", "FEMALE", "UNISEX")

        fun fromSnapshot(doc: DocumentSnapshot): UserProfileDoc? {
            if (!doc.exists()) return null
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
            return UserProfileDoc(
                id = doc.id,
                userId = data["userId"] as? String ?: doc.id,
                name = data["name"] as? String ?: "",
                username = data["username"] as? String ?: "",
                address = data["address"] as? String ?: "",
                work = data["work"] as? String ?: "",
                phone = data["phone"] as? String ?: "",
                birthDate = data["birthDate"] as? String ?: "",
                gender = data["gender"] as? String ?: "ALL",
                email = data["email"] as? String ?: "",
                accountRole = data["accountRole"] as? String ?: "buyer",
                selectedGender = data["selectedGender"] as? String ?: "ALL",
                selectedAreaId = data["selectedAreaId"] as? String,
                marketingConsent = data["marketingConsent"] as? Boolean ?: false,
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FavoriteDoc(
    @DocumentId val id: String = "",
    val offerId: String = "",
    val title: String = "",
    val storeName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("offerId", offerId.take(80))
        put("title", title.take(140))
        storeName?.takeIf { it.isNotBlank() }?.let { put("storeName", it.take(120)) }
        put("createdAt", FieldValue.serverTimestamp())
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FavoriteDoc? {
            if (!doc.exists()) return null
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
            return FavoriteDoc(
                id = doc.id,
                offerId = data["offerId"] as? String ?: doc.id,
                title = data["title"] as? String ?: "",
                storeName = data["storeName"] as? String,
                createdAt = data["createdAt"] as? Timestamp
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CloudOfferDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val storeName: String = "",
    val title: String = "",
    val mainCategoryId: String = "clothes",
    val subcategoryId: String = "",
    val targetGender: String = "UNISEX",
    val promoBadge: String = "",
    val originalPriceEgp: Double? = null,
    val currentPriceEgp: Double? = null,
    val channel: String = "in_store",
    val externalBuyUrl: String? = null,
    val terms: String = "",
    val sizesCsv: String = "",
    val colorsCsv: String = "",
    val imageKey: String = "img_cat_clothes",
    val status: String = "pending_review",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("ownerId", ownerId.take(128))
        put("storeName", storeName.ifBlank { "SALE Store" }.take(120))
        put("title", title.ifBlank { "New Offer" }.take(140))
        put("mainCategoryId", mainCategoryId.takeIf { it in VALID_CATEGORIES } ?: "clothes")
        put("subcategoryId", subcategoryId.take(80))
        put("targetGender", targetGender.takeIf { it in VALID_GENDERS } ?: "UNISEX")
        put("promoBadge", promoBadge.take(60))
        originalPriceEgp?.takeIf { it >= 0.0 }?.let { put("originalPriceEgp", it.coerceAtMost(100_000_000.0)) }
        currentPriceEgp?.takeIf { it >= 0.0 }?.let { put("currentPriceEgp", it.coerceAtMost(100_000_000.0)) }
        put("channel", channel.takeIf { it in VALID_CHANNELS } ?: "in_store")
        externalBuyUrl?.takeIf { it.isNotBlank() }?.let { put("externalBuyUrl", it.take(300)) }
        put("terms", terms.take(500))
        put("sizesCsv", sizesCsv.take(120))
        put("colorsCsv", colorsCsv.take(120))
        put("imageKey", imageKey.take(80))
        put("status", status.takeIf { it in VALID_STATUSES } ?: "pending_review")
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toOwnerUpdateMap(nextStatus: String): Map<String, Any> = buildMap {
        put("storeName", storeName.ifBlank { "SALE Store" }.take(120))
        put("title", title.ifBlank { "New Offer" }.take(140))
        put("mainCategoryId", mainCategoryId.takeIf { it in VALID_CATEGORIES } ?: "clothes")
        put("subcategoryId", subcategoryId.take(80))
        put("targetGender", targetGender.takeIf { it in VALID_GENDERS } ?: "UNISEX")
        put("promoBadge", promoBadge.take(60))
        originalPriceEgp?.takeIf { it >= 0.0 }?.let { put("originalPriceEgp", it.coerceAtMost(100_000_000.0)) }
        currentPriceEgp?.takeIf { it >= 0.0 }?.let { put("currentPriceEgp", it.coerceAtMost(100_000_000.0)) }
        put("channel", channel.takeIf { it in VALID_CHANNELS } ?: "in_store")
        externalBuyUrl?.takeIf { it.isNotBlank() }?.let { put("externalBuyUrl", it.take(300)) }
        put("terms", terms.take(500))
        put("sizesCsv", sizesCsv.take(120))
        put("colorsCsv", colorsCsv.take(120))
        put("imageKey", imageKey.take(80))
        put("status", if (nextStatus in setOf("draft", "pending_review", "paused")) nextStatus else "pending_review")
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        private val VALID_CATEGORIES = setOf("clothes", "shoes", "beauty", "appliances", "accessories")
        private val VALID_GENDERS = setOf("ALL", "MALE", "FEMALE", "UNISEX")
        private val VALID_CHANNELS = setOf("in_store", "online", "both")
        private val VALID_STATUSES = setOf(
            "draft", "pending_review", "approved", "published",
            "rejected", "paused", "expired", "suspended"
        )

        fun fromSnapshot(doc: DocumentSnapshot): CloudOfferDoc? {
            if (!doc.exists()) return null
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
            return CloudOfferDoc(
                id = doc.id,
                ownerId = data["ownerId"] as? String ?: "",
                storeName = data["storeName"] as? String ?: "",
                title = data["title"] as? String ?: "",
                mainCategoryId = data["mainCategoryId"] as? String ?: "clothes",
                subcategoryId = data["subcategoryId"] as? String ?: "",
                targetGender = data["targetGender"] as? String ?: "UNISEX",
                promoBadge = data["promoBadge"] as? String ?: "",
                originalPriceEgp = (data["originalPriceEgp"] as? Number)?.toDouble(),
                currentPriceEgp = (data["currentPriceEgp"] as? Number)?.toDouble(),
                channel = data["channel"] as? String ?: "in_store",
                externalBuyUrl = data["externalBuyUrl"] as? String,
                terms = data["terms"] as? String ?: "",
                sizesCsv = data["sizesCsv"] as? String ?: "",
                colorsCsv = data["colorsCsv"] as? String ?: "",
                imageKey = data["imageKey"] as? String ?: "img_cat_clothes",
                status = data["status"] as? String ?: "pending_review",
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CloudReportDoc(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val offerId: String = "",
    val offerTitle: String = "",
    val storeName: String = "",
    val reasonId: String = "",
    val details: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("reporterUid", reporterUid.take(128))
        put("offerId", offerId.take(80))
        put("offerTitle", offerTitle.take(140))
        put("storeName", storeName.take(120))
        put("reasonId", reasonId.ifBlank { "other" }.take(40))
        put("details", details.take(500))
        put("status", "open")
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): CloudReportDoc? {
            if (!doc.exists()) return null
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
            return CloudReportDoc(
                id = doc.id,
                reporterUid = data["reporterUid"] as? String ?: "",
                offerId = data["offerId"] as? String ?: "",
                offerTitle = data["offerTitle"] as? String ?: "",
                storeName = data["storeName"] as? String ?: "",
                reasonId = data["reasonId"] as? String ?: "other",
                details = data["details"] as? String ?: "",
                status = data["status"] as? String ?: "open",
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}
