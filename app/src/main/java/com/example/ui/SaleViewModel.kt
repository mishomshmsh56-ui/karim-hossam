package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminLogEntity
import com.example.data.local.AdminStaffEntity
import com.example.data.local.AnalyticsEventEntity
import com.example.data.local.AreaEntity
import com.example.data.local.BranchEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.MerchantPlanEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.OfferWithDetails
import com.example.data.local.ReportEntity
import com.example.data.local.SaleDatabase
import com.example.data.local.StoreWithBranches
import com.example.data.local.SubcategoryEntity
import com.example.data.local.SubscriptionPaymentEntity
import com.example.data.preferences.ShopperPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.SaleRepository
import com.example.domain.AccountRole
import com.example.domain.AgeBracket
import com.example.domain.AppLanguage
import com.example.domain.GeoUtils
import com.example.domain.OfferChannel
import com.example.domain.OfferStatus
import com.example.domain.SortOption
import com.example.domain.TargetGender
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class DiscoverFilterState(
    val query: String = "",
    val categoryId: String? = null,
    val subcategoryId: String? = null,
    val areaId: String? = null,
    val gender: TargetGender? = null,
    val ageBrackets: Set<AgeBracket> = emptySet(),
    val channel: OfferChannel? = null,
    val minDiscountPercent: Int = 0,
    val maxPriceEgp: Double? = null,
    val sizeQuery: String = "",
    val colorQuery: String = "",
    val sortOption: SortOption = SortOption.RELEVANCE
)

data class PlatformKpiSummary(
    val registeredMerchants: Int = 0,
    val activeMerchants: Int = 0,
    val activeOffers: Int = 0,
    val totalViews: Int = 0,
    val directionClicks: Int = 0,
    val onlineLinkClicks: Int = 0,
    val totalSaves: Int = 0,
    val paidSubscriptionsCount: Int = 0,
    val monthlyRevenueEgp: Int = 0,
    val reportRatePercent: Double = 0.0
)

class SaleViewModel(
    private val repository: SaleRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<ShopperPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ShopperPreferences())

    private val _filterState = MutableStateFlow(DiscoverFilterState())
    val filterState: StateFlow<DiscoverFilterState> = _filterState

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage

    val areas: StateFlow<List<AreaEntity>> = repository.areasFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val subcategories: StateFlow<List<SubcategoryEntity>> = repository.subcategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val plans: StateFlow<List<MerchantPlanEntity>> = repository.plansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val merchants: StateFlow<List<MerchantEntity>> = repository.merchantsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val branches: StateFlow<List<BranchEntity>> = repository.branchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val storesWithBranches: StateFlow<List<StoreWithBranches>> = repository.observeStoresWithBranches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reports: StateFlow<List<ReportEntity>> = repository.reportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val subscriptionPayments: StateFlow<List<SubscriptionPaymentEntity>> = repository.subscriptionPaymentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val analyticsEvents: StateFlow<List<AnalyticsEventEntity>> = repository.analyticsEventsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminLogs: StateFlow<List<AdminLogEntity>> = repository.adminLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminStaff: StateFlow<List<AdminStaffEntity>> = repository.adminStaffFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val allOffers: StateFlow<List<OfferWithDetails>> = preferences
        .flatMapLatest { prefs ->
            repository.observeAllOffersWithDetails(
                userLat = prefs.userLat,
                userLng = prefs.userLng,
                selectedAreaId = prefs.selectedAreaId,
                genderFilter = prefs.selectedGender,
                ageBrackets = emptySet()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeOffers: StateFlow<List<OfferWithDetails>> = allOffers
        .map { list ->
            val now = System.currentTimeMillis()
            list.filter {
                it.offer.status == OfferStatus.PUBLISHED.id &&
                    it.offer.endMillis > now &&
                    it.offer.isAvailable
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val personalizedHomeOffers: StateFlow<List<OfferWithDetails>> = combine(activeOffers, preferences) { offers, prefs ->
        offers.filter {
            it.matchesGender(prefs.selectedGender)
        }.ifEmpty { offers }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val nearbyOffers: StateFlow<List<OfferWithDetails>> = combine(personalizedHomeOffers, preferences) { offers, prefs ->
        val areaFiltered = if (prefs.selectedAreaId != null) {
            val inArea = offers.filter { o -> o.branches.any { it.areaId == prefs.selectedAreaId } }
            inArea.ifEmpty { offers }
        } else offers
        areaFiltered.sortedWith(
            compareBy<OfferWithDetails> { it.distanceKm ?: Double.MAX_VALUE }
                .thenByDescending { it.relevanceScore }
        ).take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val latestOffers: StateFlow<List<OfferWithDetails>> = personalizedHomeOffers
        .map { offers -> offers.sortedByDescending { it.offer.createdAt }.take(8) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val endingSoonOffers: StateFlow<List<OfferWithDetails>> = personalizedHomeOffers
        .map { offers ->
            val now = System.currentTimeMillis()
            offers.filter { it.offer.endMillis - now <= 48L * 3600_000L }
                .sortedBy { it.offer.endMillis }
                .ifEmpty { offers.sortedBy { it.offer.endMillis }.take(4) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val promotedOffers: StateFlow<List<OfferWithDetails>> = personalizedHomeOffers
        .map { offers ->
            offers.filter { it.offer.isPromoted }
                .sortedByDescending { it.relevanceScore }
                .take(3)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteOffers: StateFlow<List<OfferWithDetails>> = allOffers
        .map { offers -> offers.filter { it.isFavorite } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredDiscoverOffers: StateFlow<List<OfferWithDetails>> = combine(
        activeOffers,
        _filterState,
        preferences
    ) { offers, f, prefs ->
        val effectiveGender = f.gender ?: prefs.selectedGender

        val matched = offers.filter { item ->
            val o = item.offer
            val q = f.query.trim().lowercase()
            val matchesQ = q.isBlank() ||
                o.titleAr.lowercase().contains(q) ||
                o.titleEn.lowercase().contains(q) ||
                o.productNameAr.lowercase().contains(q) ||
                o.productNameEn.lowercase().contains(q) ||
                item.store.nameAr.lowercase().contains(q) ||
                item.store.nameEn.lowercase().contains(q) ||
                (item.area?.nameAr?.lowercase()?.contains(q) == true) ||
                (item.area?.nameEn?.lowercase()?.contains(q) == true)

            val matchesCat = f.categoryId == null || o.mainCategoryId == f.categoryId
            val matchesSub = f.subcategoryId == null || o.subcategoryId == f.subcategoryId
            val matchesArea = f.areaId == null || item.branches.any { it.areaId == f.areaId }
            val matchesG = item.matchesGender(effectiveGender)
            val matchesCh = f.channel == null ||
                o.channel == f.channel.id ||
                o.channel == OfferChannel.BOTH.id
            val matchesDisc = f.minDiscountPercent <= 0 || (item.discountPercent ?: 0) >= f.minDiscountPercent
            val matchesMaxPrice = f.maxPriceEgp == null || (o.currentPriceEgp ?: 0.0) <= f.maxPriceEgp
            val matchesSize = f.sizeQuery.isBlank() || o.sizesCsv.lowercase().contains(f.sizeQuery.trim().lowercase())
            val matchesColor = f.colorQuery.isBlank() || o.colorsCsv.lowercase().contains(f.colorQuery.trim().lowercase())

            matchesQ && matchesCat && matchesSub && matchesArea && matchesG &&
                matchesCh && matchesDisc && matchesMaxPrice && matchesSize && matchesColor
        }

        when (f.sortOption) {
            SortOption.RELEVANCE -> matched.sortedByDescending { it.relevanceScore }
            SortOption.NEAREST -> matched.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
            SortOption.LATEST -> matched.sortedByDescending { it.offer.createdAt }
            SortOption.ENDING_SOON -> matched.sortedBy { it.offer.endMillis }
            SortOption.HIGHEST_DISCOUNT -> matched.sortedByDescending { it.discountPercent ?: 0 }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val platformKpis: StateFlow<PlatformKpiSummary> = combine(
        merchants,
        offersFlowSafe(),
        plans,
        reports
    ) { merchantList, offerList, planList, reportList ->
        val now = System.currentTimeMillis()
        val planPriceMap = planList.associate { it.id to it.monthlyPriceEgp }
        val activeMerchants = merchantList.count { it.status == "approved" }
        val activeOffersCount = offerList.count { it.status == OfferStatus.PUBLISHED.id && it.endMillis > now }
        val paidMerchants = merchantList.filter { it.status == "approved" && it.planId != "free" }
        val mrr = paidMerchants.sumOf { planPriceMap[it.planId] ?: 0 }
        val totalViews = offerList.sumOf { it.viewsCount }
        val dirClicks = offerList.sumOf { it.directionsClicks }
        val linkClicks = offerList.sumOf { it.onlineLinkClicks }
        val saves = offerList.sumOf { it.savesCount }
        val reportRate = if (offerList.isEmpty()) 0.0 else (reportList.size.toDouble() / offerList.size.toDouble()) * 100.0

        PlatformKpiSummary(
            registeredMerchants = merchantList.size,
            activeMerchants = activeMerchants,
            activeOffers = activeOffersCount,
            totalViews = totalViews,
            directionClicks = dirClicks,
            onlineLinkClicks = linkClicks,
            totalSaves = saves,
            paidSubscriptionsCount = paidMerchants.size,
            monthlyRevenueEgp = mrr,
            reportRatePercent = reportRate
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformKpiSummary())

    private fun offersFlowSafe() = repository.offersFlow

    init {
        viewModelScope.launch {
            repository.initializeDemoDataAndExpireStale()
            repository.recordAppOpen()
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    private fun emitMessage(msg: String) {
        _uiMessage.value = msg
    }

    // Onboarding & Preferences Actions
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(lang) }
    fun setGender(gender: TargetGender) = viewModelScope.launch { prefsRepo.setGender(gender) }
    fun toggleAgeBracket(bracket: AgeBracket) = viewModelScope.launch { prefsRepo.toggleAgeBracket(bracket) }
    fun setAgeBrackets(brackets: Set<AgeBracket>) = viewModelScope.launch { prefsRepo.setAgeBrackets(brackets) }
    fun completeOnboarding() = viewModelScope.launch { prefsRepo.completeOnboarding() }

    fun selectManualArea(area: AreaEntity) = viewModelScope.launch {
        prefsRepo.setManualArea(area.id, area.centerLat, area.centerLng)
    }

    fun resolveAndSaveGpsLocation(lat: Double, lng: Double) = viewModelScope.launch {
        val nearestArea = areas.value.minByOrNull {
            GeoUtils.calculateDistanceKm(lat, lng, it.centerLat, it.centerLng)
        }
        prefsRepo.setGpsLocation(nearestArea?.id, lat, lng)
    }

    fun clearLocationPreference() = viewModelScope.launch {
        prefsRepo.clearLocationPreference()
        emitMessage("تم حذف تفضيل الموقع الجغرافي")
    }

    fun clearHomeSelections() = viewModelScope.launch {
        prefsRepo.setGender(TargetGender.ALL)
        prefsRepo.setAgeBrackets(emptySet())
        prefsRepo.clearLocationPreference()
    }

    fun setMarketingConsent(granted: Boolean) = viewModelScope.launch {
        prefsRepo.setMarketingConsent(granted)
    }

    fun continueAsGuest() = viewModelScope.launch {
        prefsRepo.setGuestMode(true)
    }

    fun setAccountRole(role: AccountRole) = viewModelScope.launch {
        prefsRepo.setAccountRole(role)
    }

    fun createShopperAccount(
        name: String,
        username: String,
        address: String,
        work: String,
        phone: String,
        birthDate: String,
        accountGender: TargetGender,
        email: String,
        password: String,
        accountRole: AccountRole
    ) = viewModelScope.launch {
        prefsRepo.updateShopperProfile(
            name = name,
            username = username,
            address = address,
            work = work,
            phone = phone,
            birthDate = birthDate,
            accountGender = accountGender.name,
            email = email,
            accountRole = accountRole,
            password = password
        )
        prefsRepo.setGender(accountGender)
    }

    fun updateShopperProfile(
        name: String,
        username: String,
        address: String,
        work: String,
        phone: String,
        birthDate: String,
        accountGender: String,
        email: String,
        accountRole: AccountRole
    ) = viewModelScope.launch {
        prefsRepo.updateShopperProfile(
            name = name,
            username = username,
            address = address,
            work = work,
            phone = phone,
            birthDate = birthDate,
            accountGender = accountGender,
            email = email,
            accountRole = accountRole
        )
        emitMessage("تم حفظ بيانات الحساب بنجاح")
    }

    fun updateShopperPassword(password: String) = viewModelScope.launch {
        prefsRepo.updatePassword(password)
        emitMessage("تم حفظ كلمة المرور بنجاح")
    }

    fun deleteAccountAndAllUserData() = viewModelScope.launch {
        prefsRepo.deleteAccountAndData()
        repository.clearAllFavorites()
        emitMessage("تم حذف حسابك وبياناتك المفضلة بنجاح")
    }

    // Filter Actions
    fun updateSearchQuery(q: String) { _filterState.update { it.copy(query = q) } }
    fun updateCategoryFilter(catId: String?) { _filterState.update { it.copy(categoryId = catId, subcategoryId = null) } }
    fun updateSubcategoryFilter(subId: String?) { _filterState.update { it.copy(subcategoryId = subId) } }
    fun updateAreaFilter(areaId: String?) { _filterState.update { it.copy(areaId = areaId) } }
    fun updateGenderFilter(g: TargetGender?) { _filterState.update { it.copy(gender = g) } }
    fun updateChannelFilter(ch: OfferChannel?) { _filterState.update { it.copy(channel = ch) } }
    fun updateMinDiscountFilter(pct: Int) { _filterState.update { it.copy(minDiscountPercent = pct) } }
    fun updateMaxPriceFilter(max: Double?) { _filterState.update { it.copy(maxPriceEgp = max) } }
    fun updateSizeFilter(sz: String) { _filterState.update { it.copy(sizeQuery = sz) } }
    fun updateColorFilter(clr: String) { _filterState.update { it.copy(colorQuery = clr) } }
    fun updateSortOption(sort: SortOption) { _filterState.update { it.copy(sortOption = sort) } }
    fun resetDiscoverFilters() { _filterState.value = DiscoverFilterState() }

    // Shopper Offer Actions
    fun toggleFavorite(offerId: String, currentlyFav: Boolean) = viewModelScope.launch {
        repository.toggleFavorite(offerId, currentlyFav)
    }

    fun recordOfferView(item: OfferWithDetails) = viewModelScope.launch {
        repository.recordOfferView(item.offer.id, item.store.id, item.area?.id)
    }

    fun recordDirectionClick(item: OfferWithDetails) = viewModelScope.launch {
        repository.recordDirectionClick(item.offer.id, item.store.id, item.area?.id)
    }

    fun recordOnlineLinkClick(item: OfferWithDetails) = viewModelScope.launch {
        repository.recordOnlineLinkClick(item.offer.id, item.store.id, item.area?.id)
    }

    fun submitReport(item: OfferWithDetails, reasonId: String, details: String) = viewModelScope.launch {
        repository.submitReport(item.offer.id, item.offer.titleAr, item.store.nameAr, reasonId, details)
        emitMessage("شكرًا لك! تم استلام البلاغ وسيراجعه فريق SALE.")
    }

    // Merchant Actions
    fun switchActiveMerchant(merchantId: String) = viewModelScope.launch {
        prefsRepo.setActiveMerchantId(merchantId)
    }

    fun registerMerchant(
        businessName: String,
        ownerName: String,
        phone: String,
        email: String,
        taxReg: String,
        docRef: String,
        storeNameAr: String,
        descriptionAr: String,
        categoryId: String,
        logoUri: String?,
        areaId: String,
        branchName: String,
        address: String
    ) = viewModelScope.launch {
        val area = areas.value.firstOrNull { it.id == areaId }
        val newMerchantId = repository.registerMerchantAndStore(
            businessName = businessName,
            ownerName = ownerName,
            phone = phone,
            email = email,
            taxRegNumber = taxReg,
            commercialDocRef = docRef,
            storeNameAr = storeNameAr,
            storeNameEn = storeNameAr,
            descriptionAr = descriptionAr,
            primaryCategoryId = categoryId,
            customLogoUri = logoUri,
            areaId = areaId,
            branchNameAr = branchName,
            addressAr = address,
            lat = area?.centerLat ?: 30.0444,
            lng = area?.centerLng ?: 31.2357
        )
        prefsRepo.setActiveMerchantId(newMerchantId)
        emitMessage("تم تسجيل متجرك بنجاح وإرساله لمراجعة الإدارة")
    }

    fun addMerchantBranch(storeId: String, areaId: String, nameAr: String, addressAr: String, phone: String) = viewModelScope.launch {
        val area = areas.value.firstOrNull { it.id == areaId }
        repository.addBranch(
            BranchEntity(
                id = "br_${UUID.randomUUID().toString().take(6)}",
                storeId = storeId,
                areaId = areaId,
                branchNameAr = nameAr.trim(),
                branchNameEn = nameAr.trim(),
                addressAr = addressAr.trim(),
                addressEn = addressAr.trim(),
                lat = (area?.centerLat ?: 30.0444) + 0.004,
                lng = (area?.centerLng ?: 31.2357) + 0.004,
                phone = phone.trim(),
                isActive = true
            )
        )
        emitMessage("تمت إضافة الفرع الجديد بنجاح")
    }

    fun createOrUpdateMerchantOffer(
        merchant: MerchantEntity,
        storeId: String,
        existingOffer: OfferEntity? = null,
        titleAr: String,
        mainCategoryId: String,
        subcategoryId: String,
        targetGender: TargetGender,
        minAgeMonths: Int,
        maxAgeMonths: Int,
        offerTypeId: String,
        promoBadgeAr: String,
        originalPriceEgp: Double?,
        currentPriceEgp: Double?,
        couponCode: String?,
        sizesCsv: String,
        colorsCsv: String,
        termsAr: String,
        channel: OfferChannel,
        externalBuyUrl: String?,
        branchIdsCsv: String,
        durationDays: Int,
        customImageUri: String?,
        onOfferSaved: ((OfferEntity) -> Unit)? = null
    ) = viewModelScope.launch {
        if (existingOffer == null && !repository.canMerchantPublishMore(merchant, storeId)) {
            emitMessage("لقد وصلت للحد الأقصى للعروض النشطة في باقتك الحالية")
            return@launch
        }
        val now = System.currentTimeMillis()
        val offer = OfferEntity(
            id = existingOffer?.id ?: "off_${UUID.randomUUID().toString().take(6)}",
            storeId = storeId,
            titleAr = titleAr.trim(),
            titleEn = titleAr.trim(),
            productNameAr = titleAr.trim(),
            productNameEn = titleAr.trim(),
            mainCategoryId = mainCategoryId,
            subcategoryId = subcategoryId,
            targetGender = targetGender.name,
            minAgeMonths = minAgeMonths,
            maxAgeMonths = maxAgeMonths,
            offerType = offerTypeId,
            promoBadgeAr = promoBadgeAr.trim(),
            promoBadgeEn = promoBadgeAr.trim(),
            originalPriceEgp = originalPriceEgp,
            currentPriceEgp = currentPriceEgp,
            couponCode = couponCode?.trim()?.ifBlank { null },
            sizesCsv = sizesCsv.trim(),
            colorsCsv = colorsCsv.trim(),
            termsAr = termsAr.trim(),
            termsEn = termsAr.trim(),
            isAvailable = true,
            channel = channel.id,
            externalBuyUrl = externalBuyUrl?.trim()?.ifBlank { null },
            branchIdsCsv = branchIdsCsv,
            startMillis = existingOffer?.startMillis ?: now,
            endMillis = now + durationDays.coerceAtLeast(1) * 24L * 3600_000L,
            status = OfferStatus.PENDING_REVIEW.id,
            isAdminVerified = false,
            isPromoted = existingOffer?.isPromoted ?: false,
            isDemoData = false,
            imageKey = "img_cat_$mainCategoryId",
            customImageUri = customImageUri ?: existingOffer?.customImageUri,
            viewsCount = existingOffer?.viewsCount ?: 0,
            directionsClicks = existingOffer?.directionsClicks ?: 0,
            onlineLinkClicks = existingOffer?.onlineLinkClicks ?: 0,
            savesCount = existingOffer?.savesCount ?: 0,
            createdAt = existingOffer?.createdAt ?: now
        )
        val res = repository.saveOffer(offer)
        res.onSuccess {
            onOfferSaved?.invoke(offer)
            emitMessage("تم حفظ العرض وإرساله لمراجعة إدارة SALE")
        }.onFailure { err ->
            emitMessage(err.message ?: "تعذر حفظ العرض")
        }
    }

    fun toggleOfferPause(offer: OfferEntity) = viewModelScope.launch {
        val nextStatus = if (offer.status == OfferStatus.PAUSED.id) OfferStatus.PUBLISHED else OfferStatus.PAUSED
        repository.setOfferStatus(offer.id, nextStatus)
        emitMessage(if (nextStatus == OfferStatus.PAUSED) "تم إيقاف العرض مؤقتًا" else "تم إعادة تفعيل العرض")
    }

    fun submitUpgradePayment(merchant: MerchantEntity, plan: MerchantPlanEntity, ref: String, method: String) = viewModelScope.launch {
        repository.submitSubscriptionUpgradeRequest(
            merchantId = merchant.id,
            merchantName = merchant.businessName,
            planId = plan.id,
            amountEgp = plan.monthlyPriceEgp,
            paymentReference = ref,
            paymentMethod = method
        )
        emitMessage("تم تسجيل طلب الترقية وسيتم تفعيل الباقة بعد مراجعة الدفع")
    }

    // Admin Actions
    private val currentAdminEmail: String
        get() = preferences.value.shopperEmail.ifBlank { "mishomshmsh56@gmail.com" }

    fun adminReviewMerchant(merchantId: String, storeId: String?, approve: Boolean) = viewModelScope.launch {
        repository.adminReviewMerchant(merchantId, storeId, approve, currentAdminEmail)
        emitMessage(if (approve) "تم قبول وتوثيق التاجر" else "تم رفض التاجر")
    }

    fun adminReviewOffer(offerId: String, status: OfferStatus, verified: Boolean) = viewModelScope.launch {
        repository.adminReviewOffer(offerId, status, verified, currentAdminEmail)
        emitMessage("تم تحديث حالة ومراجعة العرض")
    }

    fun adminTogglePromoted(offerId: String, promoted: Boolean) = viewModelScope.launch {
        repository.adminToggleOfferPromoted(offerId, promoted, currentAdminEmail)
    }

    fun adminUpdatePlanLimits(plan: MerchantPlanEntity, maxOffers: Int, maxBranches: Int) = viewModelScope.launch {
        repository.adminUpdatePlan(plan.copy(maxActiveOffers = maxOffers, maxBranches = maxBranches), currentAdminEmail)
        emitMessage("تم تحديث حدود ${plan.nameAr}")
    }

    fun adminProcessPayment(payment: SubscriptionPaymentEntity, approve: Boolean) = viewModelScope.launch {
        repository.adminApprovePayment(payment, approve, currentAdminEmail)
        emitMessage(if (approve) "تم تفعيل الاشتراك بنجاح" else "تم رفض إيصال الدفع")
    }

    fun adminResolveReport(report: ReportEntity, suspendOffer: Boolean) = viewModelScope.launch {
        repository.adminResolveReport(report.id, report.offerId, suspendOffer, currentAdminEmail)
        emitMessage(if (suspendOffer) "تم إيقاف العرض المخالف" else "تم إغلاق البلاغ")
    }

    fun adminAddSubcategory(mainCatId: String, nameAr: String, nameEn: String) = viewModelScope.launch {
        if (nameAr.isBlank()) return@launch
        repository.adminAddSubcategory(mainCatId, nameAr, nameEn, currentAdminEmail)
        emitMessage("تمت إضافة القسم الفرعي: $nameAr")
    }

    fun adminAddArea(nameAr: String, nameEn: String, govAr: String, lat: Double, lng: Double) = viewModelScope.launch {
        if (nameAr.isBlank()) return@launch
        repository.adminAddArea(nameAr, nameEn, govAr, govAr, lat, lng, currentAdminEmail)
        emitMessage("تمت إضافة المنطقة الجغرافية: $nameAr")
    }

    fun adminSendNotification(title: String, body: String, areaId: String?) = viewModelScope.launch {
        if (title.isBlank() || body.isBlank()) return@launch
        repository.adminSendNotification(title, body, areaId, currentAdminEmail)
        emitMessage("تم إرسال الإشعار للمستخدمين الموافقين فقط")
    }

    fun adminAddStaff(name: String, email: String, role: String, perms: String) = viewModelScope.launch {
        if (name.isBlank() || email.isBlank()) return@launch
        repository.adminAddStaff(name, email, role, perms, currentAdminEmail)
        emitMessage("تمت إضافة الموظف للوحة الإدارة")
    }

    fun markNotificationsRead() = viewModelScope.launch {
        repository.markNotificationsRead()
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            val db = SaleDatabase.getInstance(appCtx)
            val repo = SaleRepository(db.saleDao())
            val prefs = UserPreferencesRepository(appCtx)
            return SaleViewModel(repo, prefs) as T
        }
    }
}
