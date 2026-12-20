package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.AgeBracket
import com.example.domain.DiscountCalculator
import com.example.domain.MainCategory
import com.example.domain.MerchantStatus
import com.example.domain.OfferChannel
import com.example.domain.OfferStatus
import com.example.domain.OfferType
import com.example.domain.PlanTier
import com.example.domain.TargetGender

@Entity(tableName = "areas")
data class AreaEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val governorateAr: String = "القاهرة",
    val governorateEn: String = "Cairo",
    val centerLat: Double,
    val centerLng: Double,
    val isActive: Boolean = true,
    val isLaunchZone: Boolean = true
)

@Entity(tableName = "subcategories")
data class SubcategoryEntity(
    @PrimaryKey val id: String,
    val mainCategoryId: String,
    val nameAr: String,
    val nameEn: String,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "merchant_plans")
data class MerchantPlanEntity(
    @PrimaryKey val id: String, // "free", "standard", "vip"
    val nameAr: String,
    val nameEn: String,
    val monthlyPriceEgp: Int, // Fixed: 0, 300, 500
    val maxActiveOffers: Int, // Editable by Admin
    val maxBranches: Int,
    val featuresAr: String,
    val featuresEn: String,
    val supportsAnalytics: Boolean,
    val supportsDetailedReports: Boolean,
    val supportsPromotedSlots: Boolean,
    val prioritySupport: Boolean
)

@Entity(tableName = "merchants")
data class MerchantEntity(
    @PrimaryKey val id: String,
    val businessName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val taxRegNumber: String,
    val commercialRegDocRef: String,
    val status: String, // MerchantStatus.id
    val planId: String, // PlanTier.id
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val merchantId: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val logoDrawableKey: String,
    val customLogoUri: String? = null,
    val websiteUrl: String? = null,
    val primaryCategoryId: String,
    val isVerifiedBySale: Boolean = false,
    val isDemoData: Boolean = true
)

@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey val id: String,
    val storeId: String,
    val areaId: String,
    val branchNameAr: String,
    val branchNameEn: String,
    val addressAr: String,
    val addressEn: String,
    val lat: Double,
    val lng: Double,
    val phone: String,
    val isActive: Boolean = true
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey val id: String,
    val storeId: String,
    val titleAr: String,
    val titleEn: String,
    val productNameAr: String,
    val productNameEn: String,
    val mainCategoryId: String,
    val subcategoryId: String,
    val targetGender: String, // TargetGender.name
    val minAgeMonths: Int,
    val maxAgeMonths: Int,
    val offerType: String, // OfferType.id
    val promoBadgeAr: String, // e.g., "خصم 40%" or "اشترِ 2 واحصل على 1 مجانًا"
    val promoBadgeEn: String,
    val originalPriceEgp: Double?, // Null when non-price offer
    val currentPriceEgp: Double?,
    val couponCode: String? = null,
    val sizesCsv: String, // e.g., "S,M,L,XL"
    val colorsCsv: String, // e.g., "أسود,أبيض,بيج"
    val termsAr: String,
    val termsEn: String,
    val isAvailable: Boolean = true,
    val channel: String, // OfferChannel.id
    val externalBuyUrl: String? = null,
    val branchIdsCsv: String, // comma-separated branch IDs participating
    val startMillis: Long,
    val endMillis: Long,
    val status: String, // OfferStatus.id
    val isAdminVerified: Boolean = false,
    val isPromoted: Boolean = false,
    val isDemoData: Boolean = true,
    val imageKey: String, // bundled drawable key or custom URI
    val customImageUri: String? = null,
    val viewsCount: Int = 0,
    val directionsClicks: Int = 0,
    val onlineLinkClicks: Int = 0,
    val savesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val offerId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val offerId: String,
    val offerTitle: String,
    val storeName: String,
    val reasonId: String,
    val details: String,
    val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscription_payments")
data class SubscriptionPaymentEntity(
    @PrimaryKey val id: String,
    val merchantId: String,
    val merchantName: String,
    val requestedPlanId: String,
    val amountEgp: Int,
    val paymentReference: String,
    val paymentMethod: String, // InstaPay, Vodafone Cash, Bank Transfer
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val targetAreaId: String? = null,
    val targetCategoryId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "analytics_events")
data class AnalyticsEventEntity(
    @PrimaryKey val id: String,
    val eventType: String, // VIEW, DIRECTION_CLICK, ONLINE_LINK_CLICK, SAVE_FAVORITE, APP_OPEN
    val offerId: String? = null,
    val storeId: String? = null,
    val areaId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_logs")
data class AdminLogEntity(
    @PrimaryKey val id: String,
    val actorEmail: String,
    val actionSummary: String,
    val targetEntityId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_staff")
data class AdminStaffEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val roleTitle: String, // Super Admin, Content Moderator, Merchant Support
    val permissionsSummary: String,
    val isActive: Boolean = true
)

/**
 * Rich UI-ready domain model combining an offer with its store, branches, area, and distance.
 */
data class OfferWithDetails(
    val offer: OfferEntity,
    val store: StoreEntity,
    val merchant: MerchantEntity?,
    val branches: List<BranchEntity>,
    val nearestBranch: BranchEntity?,
    val area: AreaEntity?,
    val subcategory: SubcategoryEntity?,
    val distanceKm: Double?,
    val isFavorite: Boolean,
    val relevanceScore: Double = 0.0
) {
    val offerTypeEnum: OfferType get() = OfferType.fromId(offer.offerType)
    val statusEnum: OfferStatus get() = OfferStatus.fromId(offer.status)
    val channelEnum: OfferChannel get() = OfferChannel.fromId(offer.channel)
    val genderEnum: TargetGender get() = TargetGender.entries.firstOrNull { it.name == offer.targetGender } ?: TargetGender.UNISEX
    val categoryEnum: MainCategory get() = MainCategory.fromId(offer.mainCategoryId)

    val discountPercent: Int?
        get() = DiscountCalculator.computeDiscountPercent(
            offerType = offerTypeEnum,
            originalPriceEgp = offer.originalPriceEgp,
            currentPriceEgp = offer.currentPriceEgp
        )

    fun matchesAgeBrackets(selectedBrackets: Set<AgeBracket>): Boolean {
        if (selectedBrackets.isEmpty()) return true
        return selectedBrackets.any { it.overlaps(offer.minAgeMonths, offer.maxAgeMonths) }
    }

    fun matchesGender(filter: TargetGender): Boolean {
        if (filter == TargetGender.ALL || filter == TargetGender.UNISEX) return true
        val offerGender = genderEnum
        return offerGender == TargetGender.UNISEX || offerGender == TargetGender.ALL || offerGender == filter
    }
}

data class StoreWithBranches(
    val store: StoreEntity,
    val merchant: MerchantEntity?,
    val plan: MerchantPlanEntity?,
    val branches: List<BranchEntity>,
    val activeOffersCount: Int
)
