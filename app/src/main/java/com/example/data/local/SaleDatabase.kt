package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AreaEntity::class,
        SubcategoryEntity::class,
        MerchantPlanEntity::class,
        MerchantEntity::class,
        StoreEntity::class,
        BranchEntity::class,
        OfferEntity::class,
        FavoriteEntity::class,
        ReportEntity::class,
        SubscriptionPaymentEntity::class,
        NotificationEntity::class,
        AnalyticsEventEntity::class,
        AdminLogEntity::class,
        AdminStaffEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaleDatabase : RoomDatabase() {
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: SaleDatabase? = null

        fun getInstance(context: Context): SaleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaleDatabase::class.java,
                    "sale_egypt_platform.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
