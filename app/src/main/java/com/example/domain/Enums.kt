package com.example.domain

enum class AppLanguage(val code: String, val labelAr: String, val labelEn: String) {
    AR("ar", "العربية", "Arabic"),
    EN("en", "English", "English")
}

enum class TargetGender(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    MALE("رجالي", "Male"),
    FEMALE("حريمي", "Female"),
    UNISEX("للجنسين", "Unisex")
}

enum class AccountRole(val id: String, val labelAr: String, val labelEn: String) {
    BUYER("buyer", "مشتري", "Buyer"),
    SELLER("seller", "صاحب متجر", "Store Owner");

    companion object {
        fun fromId(id: String?): AccountRole =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
                ?: BUYER
    }
}

/**
 * Gapless age bracket system covering infants in months up to seniors.
 * Notice contiguous month ranges: 3..24, 25..71, 72..155, 156..215, 216..311, 312..491, 492..731, 732..1440.
 * Zero technical gaps between brackets!
 */
enum class AgeBracket(
    val id: String,
    val labelAr: String,
    val rangeAr: String,
    val labelEn: String,
    val rangeEn: String,
    val minMonths: Int,
    val maxMonths: Int
) {
    INFANTS("infants", "الرضع", "3 شهور - سنتين", "Infants", "3m - 2y", 3, 24),
    TODDLERS("toddlers", "الأطفال الصغار", "3 - 5 سنوات", "Toddlers", "3 - 5 yrs", 25, 71),
    KIDS("kids", "الأطفال", "6 - 12 سنة", "Kids", "6 - 12 yrs", 72, 155),
    TEENS("teens", "المراهقون", "13 - 17 سنة", "Teens", "13 - 17 yrs", 156, 215),
    YOUTH("youth", "الشباب", "18 - 25 سنة", "Youth", "18 - 25 yrs", 216, 311),
    ADULTS("adults", "البالغون", "26 - 40 سنة", "Adults", "26 - 40 yrs", 312, 491),
    MATURE("mature", "الكبار", "41 - 60 سنة", "Mature", "41 - 60 yrs", 492, 731),
    SENIORS("seniors", "كبار السن", "فوق 60 سنة", "Seniors", "60+ yrs", 732, 1440);

    fun overlaps(minM: Int, maxM: Int): Boolean {
        return minMonths <= maxM && maxMonths >= minM
    }

    companion object {
        fun fromId(id: String): AgeBracket? = entries.firstOrNull { it.id == id }
    }
}

enum class MainCategory(val id: String, val labelAr: String, val labelEn: String) {
    CLOTHES("clothes", "الملابس", "Clothes"),
    SHOES("shoes", "الأحذية", "Shoes"),
    BEAUTY("beauty", "التجميل والعناية", "Beauty"),
    APPLIANCES("appliances", "الأجهزة المنزلية", "Home Appliances"),
    ACCESSORIES("accessories", "الإكسسوارات", "Accessories");

    companion object {
        fun fromId(id: String): MainCategory = entries.firstOrNull { it.id == id } ?: CLOTHES
    }
}

enum class OfferType(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val isDirectPriceReduction: Boolean
) {
    PERCENTAGE("percentage", "خصم %", "% Discount", true),
    FIXED_AMOUNT("fixed_amount", "خصم مبلغ", "Fixed Off", true),
    SPECIAL_PRICE("special_price", "سعر خاص", "Special Price", true),
    BUY_X_GET_Y("buy_x_get_y", "اشترِ واحصل على هدية/قطعة", "Buy X Get Y", false),
    BUNDLE("bundle", "عرض باكدج", "Bundle Deal", false),
    GIFT_WITH_PURCHASE("gift", "هدية مع المشتريات", "Gift w/ Purchase", false),
    SEASON_CLEARANCE("clearance", "تصفية نهاية الموسم", "Season Clearance", true),
    LAST_PIECES("last_pieces", "القطع والمقاسات الأخيرة", "Last Pieces", true),
    COUPON("coupon", "كوبون خصم", "Promo Coupon", false),
    LIMITED_TIME("limited_time", "عرض لفترة محدودة", "Limited Time", true);

    companion object {
        fun fromId(id: String): OfferType = entries.firstOrNull { it.id == id } ?: PERCENTAGE
    }
}

enum class OfferStatus(val id: String, val labelAr: String, val labelEn: String) {
    DRAFT("draft", "مسودة", "Draft"),
    PENDING_REVIEW("pending_review", "قيد المراجعة", "Pending Review"),
    APPROVED("approved", "موافق عليه", "Approved"),
    PUBLISHED("published", "منشور", "Published"),
    REJECTED("rejected", "مرفوض", "Rejected"),
    PAUSED("paused", "متوقف مؤقتًا", "Paused"),
    EXPIRED("expired", "منتهي", "Expired"),
    SUSPENDED("suspended", "موقوف لمخالفة", "Suspended");

    companion object {
        fun fromId(id: String): OfferStatus = entries.firstOrNull { it.id == id } ?: DRAFT
    }
}

enum class OfferChannel(val id: String, val labelAr: String, val labelEn: String) {
    IN_STORE("in_store", "داخل المحل", "In-Store"),
    ONLINE("online", "أونلاين", "Online"),
    BOTH("both", "في المحل وأونلاين", "In-Store & Online");

    companion object {
        fun fromId(id: String): OfferChannel = entries.firstOrNull { it.id == id } ?: IN_STORE
    }
}

enum class PlanTier(val id: String, val labelAr: String, val labelEn: String, val monthlyPriceEgp: Int) {
    FREE("free", "الباقة المجانية", "Free", 0),
    STANDARD("standard", "الباقة العادية", "Standard", 300),
    VIP("vip", "باقة VIP", "VIP", 500);

    companion object {
        fun fromId(id: String): PlanTier = entries.firstOrNull { it.id == id } ?: FREE
    }
}

enum class MerchantStatus(val id: String, val labelAr: String, val labelEn: String) {
    PENDING_REVIEW("pending", "قيد المراجعة", "Pending Review"),
    APPROVED("approved", "مُعتمد", "Approved"),
    REJECTED("rejected", "مرفوض", "Rejected"),
    SUSPENDED("suspended", "موقوف", "Suspended");

    companion object {
        fun fromId(id: String): MerchantStatus = entries.firstOrNull { it.id == id } ?: PENDING_REVIEW
    }
}

enum class SortOption(val labelAr: String, val labelEn: String) {
    RELEVANCE("الأكثر صلة", "Most Relevant"),
    NEAREST("الأقرب إليك", "Nearest"),
    LATEST("الأحدث", "Latest"),
    ENDING_SOON("ينتهي قريبًا", "Ending Soon"),
    HIGHEST_DISCOUNT("أعلى خصم", "Highest Discount")
}

enum class ReportReason(val id: String, val labelAr: String, val labelEn: String) {
    WRONG_PRICE("wrong_price", "السعر أو الخصم غير صحيح", "Incorrect price or discount"),
    EXPIRED_OFFER("expired", "العرض منتهي في المحل", "Offer expired in store"),
    OUT_OF_STOCK("out_of_stock", "المنتج غير متوفر", "Product unavailable"),
    MISLEADING_COSMETIC("cosmetic_claim", "ادعاء تجميلي غير دقيق", "Misleading beauty/cosmetic claim"),
    WRONG_LOCATION("wrong_location", "عنوان الفرع غير دقيق", "Incorrect branch address"),
    OTHER("other", "سبب آخر", "Other issue")
}
