package com.example.data.repository

import com.example.data.local.AdminLogEntity
import com.example.data.local.AdminStaffEntity
import com.example.data.local.AnalyticsEventEntity
import com.example.data.local.AreaEntity
import com.example.data.local.BranchEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.FavoriteEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.MerchantPlanEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.ReportEntity
import com.example.data.local.SaleDao
import com.example.data.local.StoreEntity
import com.example.data.local.StoreWithBranches
import com.example.data.local.SubcategoryEntity
import com.example.data.local.SubscriptionPaymentEntity
import com.example.data.local.OfferWithDetails
import com.example.domain.AgeBracket
import com.example.domain.GeoUtils
import com.example.domain.OfferStatus
import com.example.domain.TargetGender
import com.example.domain.UrlSecurityValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class SaleRepository(private val dao: SaleDao) {

    suspend fun initializeDemoDataAndExpireStale() {
        DemoDataSeeder.seedIfEmpty(dao)
        DemoDataSeeder.ensureNewCategoriesSeeded(dao)
        dao.autoExpireOffers(System.currentTimeMillis())
    }

    val areasFlow: Flow<List<AreaEntity>> = dao.observeAllAreas()
    val activeAreasFlow: Flow<List<AreaEntity>> = dao.observeActiveAreas()
    val subcategoriesFlow: Flow<List<SubcategoryEntity>> = dao.observeAllSubcategories()
    val plansFlow: Flow<List<MerchantPlanEntity>> = dao.observePlans()
    val merchantsFlow: Flow<List<MerchantEntity>> = dao.observeMerchants()
    val storesFlow: Flow<List<StoreEntity>> = dao.observeStores()
    val branchesFlow: Flow<List<BranchEntity>> = dao.observeBranches()
    val offersFlow: Flow<List<OfferEntity>> = dao.observeAllOffers()
    val favoritesFlow: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val reportsFlow: Flow<List<ReportEntity>> = dao.observeReports()
    val subscriptionPaymentsFlow: Flow<List<SubscriptionPaymentEntity>> = dao.observeSubscriptionPayments()
    val notificationsFlow: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val analyticsEventsFlow: Flow<List<AnalyticsEventEntity>> = dao.observeAnalyticsEvents()
    val adminLogsFlow: Flow<List<AdminLogEntity>> = dao.observeAdminLogs()
    val adminStaffFlow: Flow<List<AdminStaffEntity>> = dao.observeAdminStaff()

    /**
     * Combines offers, stores, merchants, branches, areas, subcategories, and favorites into rich UI projections
     * with real Haversine distance calculation and smart relevance scoring.
     */
    fun observeAllOffersWithDetails(
        userLat: Double?,
        userLng: Double?,
        selectedAreaId: String?,
        genderFilter: TargetGender,
        ageBrackets: Set<AgeBracket>
    ): Flow<List<OfferWithDetails>> {
        val baseFlow = combine(
            offersFlow,
            storesFlow,
            merchantsFlow,
            branchesFlow,
            areasFlow
        ) { offers, stores, merchants, branches, areas ->
            Tuple5(offers, stores, merchants, branches, areas)
        }
        return combine(baseFlow, subcategoriesFlow, favoritesFlow) { tuple, subcats, favs ->
            val (offers, stores, merchants, branches, areas) = tuple
            val storeMap = stores.associateBy { it.id }
            val merchantMap = merchants.associateBy { it.id }
            val branchMap = branches.associateBy { it.id }
            val areaMap = areas.associateBy { it.id }
            val subcatMap = subcats.associateBy { it.id }
            val favIds = favs.map { it.offerId }.toSet()
            val now = System.currentTimeMillis()

            val effectiveOrigin = when {
                userLat != null && userLng != null -> userLat to userLng
                selectedAreaId != null -> areaMap[selectedAreaId]?.let { it.centerLat to it.centerLng }
                else -> null
            }

            offers.mapNotNull { offer ->
                val store = storeMap[offer.storeId] ?: return@mapNotNull null
                val merchant = merchantMap[store.merchantId]
                val offerBranches = offer.branchIdsCsv
                    .split(",")
                    .mapNotNull { branchMap[it.trim()] }

                val branchDistances = offerBranches.map { branch ->
                    val dist = effectiveOrigin?.let { (uLat, uLng) ->
                        GeoUtils.calculateDistanceKm(uLat, uLng, branch.lat, branch.lng)
                    }
                    branch to dist
                }
                val nearestPair = branchDistances.minByOrNull { it.second ?: Double.MAX_VALUE }
                val nearestBranch = nearestPair?.first ?: offerBranches.firstOrNull()
                val distanceKm = nearestPair?.second
                val area = nearestBranch?.let { areaMap[it.areaId] }

                val baseDetails = OfferWithDetails(
                    offer = offer,
                    store = store,
                    merchant = merchant,
                    branches = offerBranches,
                    nearestBranch = nearestBranch,
                    area = area,
                    subcategory = subcatMap[offer.subcategoryId],
                    distanceKm = distanceKm,
                    isFavorite = favIds.contains(offer.id)
                )

                val relevance = computeRelevanceScore(
                    details = baseDetails,
                    selectedAreaId = selectedAreaId,
                    genderFilter = genderFilter,
                    ageBrackets = ageBrackets,
                    nowMillis = now
                )
                baseDetails.copy(relevanceScore = relevance)
            }
        }
    }

    fun observeStoresWithBranches(): Flow<List<StoreWithBranches>> {
        return combine(storesFlow, merchantsFlow, plansFlow, branchesFlow, offersFlow) { stores, merchants, plans, branches, offers ->
            val merchantMap = merchants.associateBy { it.id }
            val planMap = plans.associateBy { it.id }
            val now = System.currentTimeMillis()
            stores.map { store ->
                val merchant = merchantMap[store.merchantId]
                val plan = merchant?.let { planMap[it.planId] }
                val storeBranches = branches.filter { it.storeId == store.id }
                val activeCount = offers.count {
                    it.storeId == store.id && it.status == OfferStatus.PUBLISHED.id && it.endMillis > now
                }
                StoreWithBranches(store, merchant, plan, storeBranches, activeCount)
            }
        }
    }

    /**
     * Smart ranking ensuring promoted offers never overpower core user relevance.
     */
    private fun computeRelevanceScore(
        details: OfferWithDetails,
        selectedAreaId: String?,
        genderFilter: TargetGender,
        ageBrackets: Set<AgeBracket>,
        nowMillis: Long
    ): Double {
        var score = 0.0
        if (details.matchesGender(genderFilter)) score += 30.0
        if (details.matchesAgeBrackets(ageBrackets)) score += 25.0
        if (selectedAreaId != null && details.branches.any { it.areaId == selectedAreaId }) score += 25.0
        if (details.distanceKm != null) {
            score += (20.0 - details.distanceKm.coerceAtMost(20.0))
        }
        if (details.offer.isAvailable) score += 10.0
        if (details.offer.isAdminVerified) score += 8.0
        val ageHours = ((nowMillis - details.offer.createdAt).coerceAtLeast(0L) / 3600_000.0)
        score += (12.0 - ageHours.coerceAtMost(12.0))
        if (details.offer.isPromoted) score += 4.0 // Small boost only; cannot overpower relevance
        return score
    }

    // Shopper Actions
    suspend fun toggleFavorite(offerId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(offerId)
            dao.updateOfferSavesCount(offerId, -1)
        } else {
            dao.addFavorite(FavoriteEntity(offerId))
            dao.updateOfferSavesCount(offerId, 1)
            logAnalytics("SAVE_FAVORITE", offerId = offerId)
        }
    }

    suspend fun clearAllFavorites() = dao.clearAllFavorites()

    suspend fun recordOfferView(offerId: String, storeId: String, areaId: String?) {
        dao.incrementOfferViews(offerId)
        logAnalytics("VIEW", offerId, storeId, areaId)
    }

    suspend fun recordDirectionClick(offerId: String, storeId: String, areaId: String?) {
        dao.incrementDirectionClicks(offerId)
        logAnalytics("DIRECTION_CLICK", offerId, storeId, areaId)
    }

    suspend fun recordOnlineLinkClick(offerId: String, storeId: String, areaId: String?) {
        dao.incrementOnlineLinkClicks(offerId)
        logAnalytics("ONLINE_LINK_CLICK", offerId, storeId, areaId)
    }

    suspend fun recordAppOpen() {
        logAnalytics("APP_OPEN")
    }

    private suspend fun logAnalytics(type: String, offerId: String? = null, storeId: String? = null, areaId: String? = null) {
        dao.insertAnalyticsEvent(
            AnalyticsEventEntity(
                id = "evt_${UUID.randomUUID().toString().take(8)}",
                eventType = type,
                offerId = offerId,
                storeId = storeId,
                areaId = areaId
            )
        )
    }

    suspend fun submitReport(offerId: String, offerTitle: String, storeName: String, reasonId: String, details: String) {
        dao.insertReport(
            ReportEntity(
                id = "rep_${UUID.randomUUID().toString().take(8)}",
                offerId = offerId,
                offerTitle = offerTitle,
                storeName = storeName,
                reasonId = reasonId,
                details = details.trim()
            )
        )
    }

    // Merchant Actions
    suspend fun canMerchantPublishMore(merchant: MerchantEntity, storeId: String): Boolean {
        val plan = dao.getPlanById(merchant.planId) ?: return false
        val currentPublished = dao.countPublishedOffersForStore(storeId)
        return currentPublished < plan.maxActiveOffers
    }

    suspend fun registerMerchantAndStore(
        businessName: String,
        ownerName: String,
        phone: String,
        email: String,
        taxRegNumber: String,
        commercialDocRef: String,
        storeNameAr: String,
        storeNameEn: String,
        descriptionAr: String,
        primaryCategoryId: String,
        customLogoUri: String?,
        areaId: String,
        branchNameAr: String,
        addressAr: String,
        lat: Double,
        lng: Double
    ): String {
        val merchantId = "m_${UUID.randomUUID().toString().take(6)}"
        val storeId = "st_${UUID.randomUUID().toString().take(6)}"
        val branchId = "br_${UUID.randomUUID().toString().take(6)}"

        dao.insertMerchant(
            MerchantEntity(
                id = merchantId,
                businessName = businessName.trim(),
                ownerName = ownerName.trim(),
                phone = phone.trim(),
                email = email.trim(),
                taxRegNumber = taxRegNumber.trim(),
                commercialRegDocRef = commercialDocRef.trim(),
                status = "pending",
                planId = "free",
                isDemoData = false
            )
        )
        dao.insertStore(
            StoreEntity(
                id = storeId,
                merchantId = merchantId,
                nameAr = storeNameAr.trim(),
                nameEn = storeNameEn.trim().ifBlank { storeNameAr.trim() },
                descriptionAr = descriptionAr.trim(),
                descriptionEn = descriptionAr.trim(),
                logoDrawableKey = "img_cat_$primaryCategoryId",
                customLogoUri = customLogoUri,
                primaryCategoryId = primaryCategoryId,
                isVerifiedBySale = false,
                isDemoData = false
            )
        )
        dao.insertBranch(
            BranchEntity(
                id = branchId,
                storeId = storeId,
                areaId = areaId,
                branchNameAr = branchNameAr.trim(),
                branchNameEn = branchNameAr.trim(),
                addressAr = addressAr.trim(),
                addressEn = addressAr.trim(),
                lat = lat,
                lng = lng,
                phone = phone.trim(),
                isActive = true
            )
        )
        return merchantId
    }

    suspend fun addBranch(branch: BranchEntity) {
        dao.insertBranch(branch)
    }

    suspend fun saveOffer(offer: OfferEntity): Result<Unit> {
        if (!offer.externalBuyUrl.isNullOrBlank() && !UrlSecurityValidator.isSafeExternalUrl(offer.externalBuyUrl)) {
            return Result.failure(IllegalArgumentException("رابط الشراء الخارجي يجب أن يبدأ بـ https:// ويكون نطاقًا صحيحًا"))
        }
        dao.insertOffer(offer)
        return Result.success(Unit)
    }

    suspend fun setOfferStatus(offerId: String, status: OfferStatus) {
        dao.updateOfferStatus(offerId, status.id)
    }

    suspend fun submitSubscriptionUpgradeRequest(
        merchantId: String,
        merchantName: String,
        planId: String,
        amountEgp: Int,
        paymentReference: String,
        paymentMethod: String
    ) {
        dao.insertSubscriptionPayment(
            SubscriptionPaymentEntity(
                id = "pay_${UUID.randomUUID().toString().take(8)}",
                merchantId = merchantId,
                merchantName = merchantName,
                requestedPlanId = planId,
                amountEgp = amountEgp,
                paymentReference = paymentReference.trim(),
                paymentMethod = paymentMethod,
                status = "PENDING"
            )
        )
    }

    // Admin Actions
    suspend fun adminReviewMerchant(merchantId: String, storeId: String?, approve: Boolean, actorEmail: String) {
        val status = if (approve) "approved" else "rejected"
        dao.updateMerchantStatus(merchantId, status)
        if (storeId != null) {
            dao.updateStoreVerified(storeId, approve)
        }
        logAdminAction(actorEmail, if (approve) "اعتماد التاجر والمتجر" else "رفض تسجيل التاجر", merchantId)
    }

    suspend fun adminReviewOffer(offerId: String, status: OfferStatus, verified: Boolean, actorEmail: String) {
        dao.updateOfferReview(offerId, status.id, verified)
        logAdminAction(actorEmail, "تحديث حالة العرض إلى ${status.labelAr} (توثيق: $verified)", offerId)
    }

    suspend fun adminToggleOfferPromoted(offerId: String, promoted: Boolean, actorEmail: String) {
        dao.updateOfferPromoted(offerId, promoted)
        logAdminAction(actorEmail, if (promoted) "تفعيل مساحة إعلانية للعرض" else "إلغاء الترويج الإعلاني", offerId)
    }

    suspend fun adminUpdatePlan(plan: MerchantPlanEntity, actorEmail: String) {
        dao.updatePlan(plan)
        logAdminAction(actorEmail, "تعديل حدود باقة ${plan.nameEn}", plan.id)
    }

    suspend fun adminApprovePayment(payment: SubscriptionPaymentEntity, approve: Boolean, actorEmail: String) {
        dao.updateSubscriptionPaymentStatus(payment.id, if (approve) "APPROVED" else "REJECTED")
        if (approve) {
            dao.updateMerchantPlan(payment.merchantId, payment.requestedPlanId)
        }
        logAdminAction(
            actorEmail,
            if (approve) "تفعيل اشتراك ${payment.requestedPlanId} بعد مراجعة الدفع" else "رفض إيصال اشتراك",
            payment.id
        )
    }

    suspend fun adminResolveReport(reportId: String, offerId: String, suspendOffer: Boolean, actorEmail: String) {
        dao.updateReportStatus(reportId, "RESOLVED")
        if (suspendOffer) {
            dao.updateOfferStatus(offerId, OfferStatus.SUSPENDED.id)
        }
        logAdminAction(
            actorEmail,
            if (suspendOffer) "إيقاف العرض المخالف بناءً على بلاغ" else "إغلاق البلاغ",
            reportId
        )
    }

    suspend fun adminAddSubcategory(mainCategoryId: String, nameAr: String, nameEn: String, actorEmail: String) {
        val id = "sub_${UUID.randomUUID().toString().take(6)}"
        dao.insertSubcategory(
            SubcategoryEntity(id, mainCategoryId, nameAr.trim(), nameEn.trim().ifBlank { nameAr.trim() }, true, 99)
        )
        logAdminAction(actorEmail, "إضافة قسم فرعي: $nameAr", id)
    }

    suspend fun adminAddArea(nameAr: String, nameEn: String, govAr: String, govEn: String, lat: Double, lng: Double, actorEmail: String) {
        val id = "area_${UUID.randomUUID().toString().take(6)}"
        dao.insertArea(
            AreaEntity(id, nameAr.trim(), nameEn.trim().ifBlank { nameAr.trim() }, govAr.trim(), govEn.trim(), lat, lng, isActive = true, isLaunchZone = false)
        )
        logAdminAction(actorEmail, "إضافة منطقة جغرافية: $nameAr", id)
    }

    suspend fun adminSendNotification(titleAr: String, bodyAr: String, areaId: String?, actorEmail: String) {
        val id = "notif_${UUID.randomUUID().toString().take(6)}"
        dao.insertNotification(
            NotificationEntity(id, titleAr.trim(), titleAr.trim(), bodyAr.trim(), bodyAr.trim(), targetAreaId = areaId)
        )
        logAdminAction(actorEmail, "إرسال إشعار موجه للمستخدمين الموافقين", id)
    }

    suspend fun adminAddStaff(name: String, email: String, roleTitle: String, permissions: String, actorEmail: String) {
        val id = "adm_${UUID.randomUUID().toString().take(6)}"
        dao.insertSingleAdminStaff(AdminStaffEntity(id, name.trim(), email.trim(), roleTitle.trim(), permissions.trim(), true))
        logAdminAction(actorEmail, "إضافة موظف إدارة: $name", id)
    }

    suspend fun markNotificationsRead() = dao.markAllNotificationsRead()

    private suspend fun logAdminAction(actorEmail: String, summary: String, targetId: String) {
        dao.insertAdminLog(
            AdminLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                actorEmail = actorEmail,
                actionSummary = summary,
                targetEntityId = targetId
            )
        )
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
