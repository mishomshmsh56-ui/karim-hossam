package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    // Areas
    @Query("SELECT * FROM areas ORDER BY isLaunchZone DESC, nameAr ASC")
    fun observeAllAreas(): Flow<List<AreaEntity>>

    @Query("SELECT * FROM areas WHERE isActive = 1 ORDER BY isLaunchZone DESC, nameAr ASC")
    fun observeActiveAreas(): Flow<List<AreaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArea(area: AreaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAreas(areas: List<AreaEntity>)

    // Subcategories
    @Query("SELECT * FROM subcategories ORDER BY mainCategoryId, sortOrder ASC")
    fun observeAllSubcategories(): Flow<List<SubcategoryEntity>>

    @Query("SELECT * FROM subcategories WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun observeActiveSubcategories(): Flow<List<SubcategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategory(subcategory: SubcategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategories(subcategories: List<SubcategoryEntity>)

    // Merchant Plans (Fixed 3 tiers)
    @Query("SELECT * FROM merchant_plans ORDER BY monthlyPriceEgp ASC")
    fun observePlans(): Flow<List<MerchantPlanEntity>>

    @Query("SELECT * FROM merchant_plans WHERE id = :planId")
    suspend fun getPlanById(planId: String): MerchantPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<MerchantPlanEntity>)

    @Update
    suspend fun updatePlan(plan: MerchantPlanEntity)

    // Merchants & Stores & Branches
    @Query("SELECT * FROM merchants ORDER BY createdAt DESC")
    fun observeMerchants(): Flow<List<MerchantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMerchant(merchant: MerchantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMerchants(merchants: List<MerchantEntity>)

    @Query("UPDATE merchants SET status = :status WHERE id = :merchantId")
    suspend fun updateMerchantStatus(merchantId: String, status: String)

    @Query("UPDATE merchants SET planId = :planId WHERE id = :merchantId")
    suspend fun updateMerchantPlan(merchantId: String, planId: String)

    @Query("SELECT * FROM stores")
    fun observeStores(): Flow<List<StoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreEntity>)

    @Query("UPDATE stores SET isVerifiedBySale = :verified WHERE id = :storeId")
    suspend fun updateStoreVerified(storeId: String, verified: Boolean)

    @Query("SELECT * FROM branches WHERE isActive = 1")
    fun observeBranches(): Flow<List<BranchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranch(branch: BranchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<BranchEntity>)

    // Offers
    @Query("SELECT * FROM offers ORDER BY createdAt DESC")
    fun observeAllOffers(): Flow<List<OfferEntity>>

    @Query("SELECT COUNT(*) FROM offers")
    suspend fun countOffers(): Int

    @Query("SELECT COUNT(*) FROM offers WHERE mainCategoryId = :categoryId")
    suspend fun countOffersByCategory(categoryId: String): Int

    @Query("SELECT COUNT(*) FROM offers WHERE storeId = :storeId AND status = 'published'")
    suspend fun countPublishedOffersForStore(storeId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: OfferEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<OfferEntity>)

    @Query("UPDATE offers SET status = :status, isAdminVerified = :verified WHERE id = :offerId")
    suspend fun updateOfferReview(offerId: String, status: String, verified: Boolean)

    @Query("UPDATE offers SET status = :status WHERE id = :offerId")
    suspend fun updateOfferStatus(offerId: String, status: String)

    @Query("UPDATE offers SET isPromoted = :promoted WHERE id = :offerId")
    suspend fun updateOfferPromoted(offerId: String, promoted: Boolean)

    @Query("UPDATE offers SET status = 'expired' WHERE status = 'published' AND endMillis < :nowMillis")
    suspend fun autoExpireOffers(nowMillis: Long)

    @Query("UPDATE offers SET viewsCount = viewsCount + 1 WHERE id = :offerId")
    suspend fun incrementOfferViews(offerId: String)

    @Query("UPDATE offers SET directionsClicks = directionsClicks + 1 WHERE id = :offerId")
    suspend fun incrementDirectionClicks(offerId: String)

    @Query("UPDATE offers SET onlineLinkClicks = onlineLinkClicks + 1 WHERE id = :offerId")
    suspend fun incrementOnlineLinkClicks(offerId: String)

    @Query("UPDATE offers SET savesCount = MAX(0, savesCount + :delta) WHERE id = :offerId")
    suspend fun updateOfferSavesCount(offerId: String, delta: Int)

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE offerId = :offerId")
    suspend fun removeFavorite(offerId: String)

    @Query("DELETE FROM favorites")
    suspend fun clearAllFavorites()

    // Reports
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<ReportEntity>)

    @Query("UPDATE reports SET status = :status WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, status: String)

    // Subscription Payments
    @Query("SELECT * FROM subscription_payments ORDER BY createdAt DESC")
    fun observeSubscriptionPayments(): Flow<List<SubscriptionPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptionPayment(payment: SubscriptionPaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptionPayments(payments: List<SubscriptionPaymentEntity>)

    @Query("UPDATE subscription_payments SET status = :status WHERE id = :paymentId")
    suspend fun updateSubscriptionPaymentStatus(paymentId: String, status: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Analytics & Logs & Staff
    @Query("SELECT * FROM analytics_events ORDER BY createdAt DESC")
    fun observeAnalyticsEvents(): Flow<List<AnalyticsEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalyticsEvent(event: AnalyticsEventEntity)

    @Query("SELECT * FROM admin_logs ORDER BY createdAt DESC")
    fun observeAdminLogs(): Flow<List<AdminLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminLog(log: AdminLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminLogs(logs: List<AdminLogEntity>)

    @Query("SELECT * FROM admin_staff ORDER BY name ASC")
    fun observeAdminStaff(): Flow<List<AdminStaffEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminStaff(staff: List<AdminStaffEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleAdminStaff(staff: AdminStaffEntity)
}
