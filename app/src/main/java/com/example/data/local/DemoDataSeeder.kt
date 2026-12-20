package com.example.data.local

import com.example.domain.OfferChannel
import com.example.domain.OfferStatus
import com.example.domain.OfferType
import com.example.domain.TargetGender

object DemoDataSeeder {

    suspend fun seedIfEmpty(dao: SaleDao) {
        if (dao.countOffers() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3600_000L
        val day = 24 * hour

        // 1. Launch Areas in Cairo (Extensible to all Egypt)
        val areas = listOf(
            AreaEntity("new_cairo", "التجمع / القاهرة الجديدة", "New Cairo / Tagamoa", "القاهرة", "Cairo", 30.0252, 31.4913, isActive = true, isLaunchZone = true),
            AreaEntity("maadi", "المعادي", "Maadi", "القاهرة", "Cairo", 29.9602, 31.2569, isActive = true, isLaunchZone = true),
            AreaEntity("heliopolis", "مصر الجديدة", "Heliopolis", "القاهرة", "Cairo", 30.0910, 31.3257, isActive = true, isLaunchZone = true),
            AreaEntity("nasr_city", "مدينة نصر", "Nasr City", "القاهرة", "Cairo", 30.0511, 31.3656, isActive = true, isLaunchZone = true)
        )
        dao.insertAreas(areas)

        // 2. Dynamic Subcategories
        val subcategories = listOf(
            // Clothes
            SubcategoryEntity("c_men", "clothes", "ملابس رجالي", "Men's Wear", true, 1),
            SubcategoryEntity("c_women", "clothes", "ملابس حريمي", "Women's Wear", true, 2),
            SubcategoryEntity("c_kids", "clothes", "ملابس أطفال", "Kids' Wear", true, 3),
            SubcategoryEntity("c_casual", "clothes", "ملابس خروج", "Casual & Outing", true, 4),
            SubcategoryEntity("c_home", "clothes", "ملابس منزل", "Homewear", true, 5),
            SubcategoryEntity("c_sports", "clothes", "ملابس رياضية", "Sportswear", true, 6),
            SubcategoryEntity("c_formal", "clothes", "ملابس رسمية", "Formal Wear", true, 7),
            SubcategoryEntity("c_occasions", "clothes", "ملابس مناسبات", "Occasion Wear", true, 8),
            SubcategoryEntity("c_modest", "clothes", "ملابس محجبات", "Modest & Hijab", true, 9),
            SubcategoryEntity("c_infants", "clothes", "ملابس الرضع", "Infant Wear (3-24m)", true, 10),
            // Shoes
            SubcategoryEntity("s_men", "shoes", "أحذية رجالي", "Men's Shoes", true, 1),
            SubcategoryEntity("s_women", "shoes", "أحذية حريمي", "Women's Shoes", true, 2),
            SubcategoryEntity("s_kids", "shoes", "أحذية أطفال", "Kids' Shoes", true, 3),
            SubcategoryEntity("s_sneakers", "shoes", "Sneakers", "Sneakers", true, 4),
            SubcategoryEntity("s_sports", "shoes", "أحذية رياضية", "Athletic Shoes", true, 5),
            SubcategoryEntity("s_formal", "shoes", "أحذية رسمية", "Formal Shoes", true, 6),
            SubcategoryEntity("s_sandals", "shoes", "صنادل وأحذية صيفية", "Sandals & Summer", true, 7),
            // Beauty
            SubcategoryEntity("b_makeup", "beauty", "Makeup", "Makeup", true, 1),
            SubcategoryEntity("b_skincare", "beauty", "Skincare", "Skincare", true, 2),
            SubcategoryEntity("b_haircare", "beauty", "Haircare", "Haircare", true, 3),
            SubcategoryEntity("b_perfumes", "beauty", "Perfumes", "Perfumes", true, 4),
            SubcategoryEntity("b_body", "beauty", "Body Care", "Body Care", true, 5),
            SubcategoryEntity("b_personal", "beauty", "Personal Care", "Personal Care", true, 6)
        )
        dao.insertSubcategories(subcategories)

        // 3. Strictly 3 Subscription Plans (Free 0, Standard 300, VIP 500 EGP)
        val plans = listOf(
            MerchantPlanEntity(
                id = "free",
                nameAr = "الباقة المجانية (Free)",
                nameEn = "Free Plan",
                monthlyPriceEgp = 0,
                maxActiveOffers = 1,
                maxBranches = 1,
                featuresAr = "صفحة للمحل • عرض نشط واحد • الظهور في البحث والخريطة • صور العرض",
                featuresEn = "Store page • 1 active offer • Search & Map visibility • Offer photos",
                supportsAnalytics = false,
                supportsDetailedReports = false,
                supportsPromotedSlots = false,
                prioritySupport = false
            ),
            MerchantPlanEntity(
                id = "standard",
                nameAr = "الباقة العادية (Standard)",
                nameEn = "Standard Plan",
                monthlyPriceEgp = 300,
                maxActiveOffers = 10,
                maxBranches = 3,
                featuresAr = "حتى 10 عروض نشطة • صفحة متكاملة للمحل • إحصائيات المشاهدات والضغطات",
                featuresEn = "Up to 10 active offers • Full store profile • Views & clicks analytics",
                supportsAnalytics = true,
                supportsDetailedReports = false,
                supportsPromotedSlots = false,
                prioritySupport = false
            ),
            MerchantPlanEntity(
                id = "vip",
                nameAr = "باقة VIP",
                nameEn = "VIP Plan",
                monthlyPriceEgp = 500,
                maxActiveOffers = 30,
                maxBranches = 15,
                featuresAr = "حتى 30 عرضًا نشطًا • إدارة فروع متعددة • تقارير تفصيلية • مساحات ظهور مميزة • أولوية دعم",
                featuresEn = "Up to 30 active offers • Multi-branch tools • Detailed reports • Promoted slots • Priority support",
                supportsAnalytics = true,
                supportsDetailedReports = true,
                supportsPromotedSlots = true,
                prioritySupport = true
            )
        )
        dao.insertPlans(plans)

        // 4. Demo Merchants (Explicitly marked as Demo Preview)
        val merchants = listOf(
            MerchantEntity("m_1", "أتولييه كايرو لوفت (تجريبي)", "كريم منصور", "01001234561", "demo1@sale-egypt.example", "EG-TAX-00101", "CR-DEMO-901", "approved", "vip", isDemoData = true),
            MerchantEntity("m_2", "متجر خطوة ستوديو للأحذية (تجريبي)", "سارة الحناوي", "01112345672", "demo2@sale-egypt.example", "EG-TAX-00102", "CR-DEMO-902", "approved", "standard", isDemoData = true),
            MerchantEntity("m_3", "دار ندى للعطور والعناية (تجريبي)", "ندى الشريف", "01223456783", "demo3@sale-egypt.example", "EG-TAX-00103", "CR-DEMO-903", "approved", "vip", isDemoData = true),
            MerchantEntity("m_4", "بوتيك كيدز أند بيبي (تجريبي)", "أحمد فؤاد", "01553456784", "demo4@sale-egypt.example", "EG-TAX-00104", "CR-DEMO-904", "approved", "free", isDemoData = true),
            MerchantEntity("m_5", "سبورت لاين مصر (تجريبي)", "يوسف نبيل", "01093456785", "demo5@sale-egypt.example", "EG-TAX-00105", "CR-DEMO-905", "pending", "standard", isDemoData = true)
        )
        dao.insertMerchants(merchants)

        // 5. Demo Stores
        val stores = listOf(
            StoreEntity("st_1", "m_1", "كايرو لوفت للأزياء (تجريبي)", "Cairo Loft Fashion (Demo)", "تشكيلة ملابس كاجوال ورسمية للرجال والسيدات بتصميمات مصرية عصرية.", "Modern Egyptian casual & formal apparel for men and women.", "img_cat_clothes", null, "https://example.com/cairoloft-demo", "clothes", isVerifiedBySale = true, isDemoData = true),
            StoreEntity("st_2", "m_2", "خطوة ستوديو للأحذية (تجريبي)", "Khatwa Footwear Studio (Demo)", "أحذية جلد طبيعي وسنيكرز مريحة للاستخدام اليومي والرياضي.", "Genuine leather footwear and everyday sneakers.", "img_cat_shoes", null, "https://example.com/khatwa-demo", "shoes", isVerifiedBySale = true, isDemoData = true),
            StoreEntity("st_3", "m_3", "ندى بيوتي آند سكين (تجريبي)", "Nada Beauty & Skin (Demo)", "منتجات عناية بالبشرة والشعر وعطور أصلية مرخصة.", "Authentic skincare, haircare, and curated fragrances.", "img_cat_beauty", null, "https://example.com/nadabeauty-demo", "beauty", isVerifiedBySale = true, isDemoData = true),
            StoreEntity("st_4", "m_4", "ليتل ستبس للأطفال والرضع (تجريبي)", "Little Steps Kids (Demo)", "ملابس قطنية مصرية للرضع من 3 شهور والأطفال.", "Egyptian cotton wear for infants from 3 months and kids.", "img_cat_clothes", null, null, "clothes", isVerifiedBySale = false, isDemoData = true),
            StoreEntity("st_5", "m_5", "سبورت لاين للأحذية الرياضية (تجريبي)", "SportLine Active (Demo)", "أحذية وملابس جري وتمرين بأسعار مخفضة.", "Running shoes & activewear deals.", "img_cat_shoes", null, "https://example.com/sportline-demo", "shoes", isVerifiedBySale = false, isDemoData = true)
        )
        dao.insertStores(stores)

        // 6. Demo Branches across all 4 Cairo Launch Zones
        val branches = listOf(
            BranchEntity("br_1", "st_1", "new_cairo", "فرع التجمع الخامس", "5th Settlement Branch", "شارع التسعين الشمالي، مجمع داون تاون التجاري", "North 90th St, Downtown Mall Area, New Cairo", 30.0258, 31.4820, "01001234561"),
            BranchEntity("br_2", "st_1", "maadi", "فرع المعادي", "Maadi Branch", "شارع 9، ميدان الحرية، المعادي", "Street 9, El Horreya Sq, Maadi", 29.9615, 31.2585, "01001234562"),
            BranchEntity("br_3", "st_2", "heliopolis", "فرع مصر الجديدة", "Heliopolis Branch", "شارع بغداد، الكوربة، مصر الجديدة", "Baghdad St, Korba, Heliopolis", 30.0918, 31.3264, "01112345672"),
            BranchEntity("br_4", "st_2", "nasr_city", "فرع مدينة نصر", "Nasr City Branch", "شارع عباس العقاد، مدينة نصر", "Abbas El Akkad St, Nasr City", 30.0562, 31.3396, "01112345673"),
            BranchEntity("br_5", "st_3", "new_cairo", "فرع القاهرة الجديدة", "New Cairo Flagship", "بوينت 90 مول، أمام الجامعة الأمريكية", "Point 90 Mall, New Cairo", 30.0205, 31.4956, "01223456783"),
            BranchEntity("br_6", "st_3", "heliopolis", "فرع روكسي", "Roxy Branch", "ميدان روكسي، مصر الجديدة", "Roxy Square, Heliopolis", 30.0928, 31.3156, "01223456784"),
            BranchEntity("br_7", "st_4", "maadi", "فرع دجلة المعادي", "Degla Maadi Branch", "شارع 216، دجلة، المعادي", "Street 216, Degla, Maadi", 29.9565, 31.2740, "01553456784"),
            BranchEntity("br_8", "st_5", "nasr_city", "فرع سيتي ستارز", "City Stars Area", "شارع عمر بن الخطاب، مدينة نصر", "Omar Ibn El Khattab St, Nasr City", 30.0729, 31.3458, "01093456785")
        )
        dao.insertBranches(branches)

        // 7. Demo Offers covering all 10 OfferTypes, AgeBrackets (3m..60+), Genders, Channels, Verified & Promoted flags
        val offers = listOf(
            OfferEntity(
                id = "off_1",
                storeId = "st_1",
                titleAr = "بليزر كتان صيفي رجالي",
                titleEn = "Men's Summer Linen Blazer",
                productNameAr = "بليزر كتان طبيعي",
                productNameEn = "Pure Linen Blazer",
                mainCategoryId = "clothes",
                subcategoryId = "c_formal",
                targetGender = TargetGender.MALE.name,
                minAgeMonths = 216, // 18+ yrs
                maxAgeMonths = 731, // up to 60 yrs
                offerType = OfferType.PERCENTAGE.id,
                promoBadgeAr = "خصم 35%",
                promoBadgeEn = "35% OFF",
                originalPriceEgp = 2400.0,
                currentPriceEgp = 1560.0,
                sizesCsv = "M,L,XL,XXL",
                colorsCsv = "بيج,كحلي,زيتوني",
                termsAr = "ساري في فرعي التجمع والمعادي وأونلاين حتى نفاد الكمية (بيانات عرض تجريبية).",
                termsEn = "Valid in New Cairo, Maadi & Online while supplies last (Demo preview data).",
                isAvailable = true,
                channel = OfferChannel.BOTH.id,
                externalBuyUrl = "https://example.com/cairoloft-demo/linen-blazer",
                branchIdsCsv = "br_1,br_2",
                startMillis = now - 2 * day,
                endMillis = now + 10 * day,
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = true,
                isDemoData = true,
                imageKey = "img_cat_clothes",
                viewsCount = 412,
                directionsClicks = 48,
                onlineLinkClicks = 67,
                savesCount = 34,
                createdAt = now - 2 * hour
            ),
            OfferEntity(
                id = "off_2",
                storeId = "st_2",
                titleAr = "سنيكرز جلد طبيعي أبيض",
                titleEn = "Genuine Leather White Sneakers",
                productNameAr = "سنيكرز يومي مريح",
                productNameEn = "Comfort Everyday Sneakers",
                mainCategoryId = "shoes",
                subcategoryId = "s_sneakers",
                targetGender = TargetGender.UNISEX.name,
                minAgeMonths = 156, // 13+
                maxAgeMonths = 731,
                offerType = OfferType.FIXED_AMOUNT.id,
                promoBadgeAr = "وفر 450 ج.م",
                promoBadgeEn = "Save 450 EGP",
                originalPriceEgp = 1850.0,
                currentPriceEgp = 1400.0,
                sizesCsv = "38,39,40,41,42,43,44",
                colorsCsv = "أبيض,أوف وايت,رمادي",
                termsAr = "الاستبدال خلال 14 يومًا بالفاتورة في فروع مصر الجديدة ومدينة نصر.",
                termsEn = "14-day exchange with receipt at Heliopolis & Nasr City branches.",
                isAvailable = true,
                channel = OfferChannel.IN_STORE.id,
                externalBuyUrl = null,
                branchIdsCsv = "br_3,br_4",
                startMillis = now - 1 * day,
                endMillis = now + 5 * day,
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_shoes",
                viewsCount = 319,
                directionsClicks = 72,
                onlineLinkClicks = 0,
                savesCount = 29,
                createdAt = now - 4 * hour
            ),
            OfferEntity(
                id = "off_3",
                storeId = "st_3",
                titleAr = "مجموعة سيروم فيتامين سي + واقي شمس",
                titleEn = "Vitamin C Serum + SPF50 Bundle",
                productNameAr = "باكدج العناية الصباحية",
                productNameEn = "Morning Glow Skincare Bundle",
                mainCategoryId = "beauty",
                subcategoryId = "b_skincare",
                targetGender = TargetGender.FEMALE.name,
                minAgeMonths = 216,
                maxAgeMonths = 1440,
                offerType = OfferType.BUY_X_GET_Y.id,
                promoBadgeAr = "اشترِ قطعتين واحصل على الثالثة مجانًا",
                promoBadgeEn = "Buy 2 Get 1 Free",
                originalPriceEgp = null, // Non-price discount: NO fake % shown!
                currentPriceEgp = 1290.0,
                sizesCsv = "30ml + 50ml",
                colorsCsv = "مناسب للبشرة المختلطة والدهنية",
                termsAr = "منتجات مرخصة؛ الهدية تطبق تلقائيًا على أقل قطعة سعرًا في الفرع أو أونلاين.",
                termsEn = "Certified products; free item applies to lowest-priced item in-store or online.",
                isAvailable = true,
                channel = OfferChannel.BOTH.id,
                externalBuyUrl = "https://example.com/nadabeauty-demo/vitc-bundle",
                branchIdsCsv = "br_5,br_6",
                startMillis = now - 3 * day,
                endMillis = now + 18 * hour, // Ending soon!
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = true,
                isDemoData = true,
                imageKey = "img_cat_beauty",
                viewsCount = 580,
                directionsClicks = 64,
                onlineLinkClicks = 112,
                savesCount = 91,
                createdAt = now - 1 * hour
            ),
            OfferEntity(
                id = "off_4",
                storeId = "st_1",
                titleAr = "طقم خروج محجبات قطن ناعم",
                titleEn = "Soft Cotton Modest 2-Piece Set",
                productNameAr = "طقم خروج محتشم",
                productNameEn = "Modest Lounge & Outing Set",
                mainCategoryId = "clothes",
                subcategoryId = "c_modest",
                targetGender = TargetGender.FEMALE.name,
                minAgeMonths = 216,
                maxAgeMonths = 731,
                offerType = OfferType.SPECIAL_PRICE.id,
                promoBadgeAr = "سعر خاص 890 ج.م",
                promoBadgeEn = "Special 890 EGP",
                originalPriceEgp = 1350.0,
                currentPriceEgp = 890.0,
                sizesCsv = "S,M,L,XL",
                colorsCsv = "كشمير,أسود,سماوي",
                termsAr = "ساري لفترة محدودة في فرع المعادي والتجمع.",
                termsEn = "Limited time at Maadi & New Cairo branches.",
                isAvailable = true,
                channel = OfferChannel.IN_STORE.id,
                externalBuyUrl = null,
                branchIdsCsv = "br_1,br_2",
                startMillis = now - 4 * day,
                endMillis = now + 11 * hour, // Ending soon!
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_clothes",
                viewsCount = 265,
                directionsClicks = 41,
                onlineLinkClicks = 0,
                savesCount = 45,
                createdAt = now - 6 * hour
            ),
            OfferEntity(
                id = "off_5",
                storeId = "st_4",
                titleAr = "سالوبيت قطن مصري للرضع (3-24 شهر)",
                titleEn = "Egyptian Cotton Infant Romper (3-24m)",
                productNameAr = "سالوبيت أطفال رضع",
                productNameEn = "Soft Baby Cotton Romper",
                mainCategoryId = "clothes",
                subcategoryId = "c_infants",
                targetGender = TargetGender.UNISEX.name,
                minAgeMonths = 3,
                maxAgeMonths = 24,
                offerType = OfferType.BUNDLE.id,
                promoBadgeAr = "باكدج 3 قطع بـ 495 ج.م",
                promoBadgeEn = "3-Pack Bundle 495 EGP",
                originalPriceEgp = null,
                currentPriceEgp = 495.0,
                sizesCsv = "3-6m,6-12m,12-18m,18-24m",
                colorsCsv = "أبيض,أصفر فاتح,أزرق سماوي",
                termsAr = "مقدم من التاجر بانتظار المراجعة المستقلة من إدارة SALE.",
                termsEn = "Submitted by merchant; pending independent SALE verification.",
                isAvailable = true,
                channel = OfferChannel.IN_STORE.id,
                externalBuyUrl = null,
                branchIdsCsv = "br_7",
                startMillis = now - 1 * day,
                endMillis = now + 12 * day,
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = false, // Unverified distinction!
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_clothes",
                viewsCount = 148,
                directionsClicks = 19,
                onlineLinkClicks = 0,
                savesCount = 22,
                createdAt = now - 8 * hour
            ),
            OfferEntity(
                id = "off_6",
                storeId = "st_3",
                titleAr = "عطر شرقي فانيليا وعنبر 100 مل",
                titleEn = "Amber & Vanilla Eau de Parfum 100ml",
                productNameAr = "عطر سهرة فاخر",
                productNameEn = "Signature Amber EDP",
                mainCategoryId = "beauty",
                subcategoryId = "b_perfumes",
                targetGender = TargetGender.UNISEX.name,
                minAgeMonths = 216,
                maxAgeMonths = 1440,
                offerType = OfferType.GIFT_WITH_PURCHASE.id,
                promoBadgeAr = "هدية عبوة 15 مل مع الطلب",
                promoBadgeEn = "Free 15ml Travel Spray",
                originalPriceEgp = null,
                currentPriceEgp = 1650.0,
                sizesCsv = "100ml",
                colorsCsv = "ثبات 8 ساعات",
                termsAr = "ساري أونلاين وفي فرعي القاهرة الجديدة وروكسي.",
                termsEn = "Valid online and at New Cairo & Roxy stores.",
                isAvailable = true,
                channel = OfferChannel.ONLINE.id,
                externalBuyUrl = "https://example.com/nadabeauty-demo/amber-edp",
                branchIdsCsv = "br_5,br_6",
                startMillis = now - 2 * day,
                endMillis = now + 7 * day,
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_beauty",
                viewsCount = 290,
                directionsClicks = 0,
                onlineLinkClicks = 84,
                savesCount = 53,
                createdAt = now - 12 * hour
            ),
            OfferEntity(
                id = "off_7",
                storeId = "st_2",
                titleAr = "تصفية مقاسات أخيرة: حذاء جلد كلاسيك",
                titleEn = "Last Pieces: Classic Leather Derby",
                productNameAr = "حذاء رسمي رجالي",
                productNameEn = "Men's Formal Leather Derby",
                mainCategoryId = "shoes",
                subcategoryId = "s_formal",
                targetGender = TargetGender.MALE.name,
                minAgeMonths = 312, // 26+
                maxAgeMonths = 1440, // Seniors included
                offerType = OfferType.LAST_PIECES.id,
                promoBadgeAr = "تصفية 45%",
                promoBadgeEn = "45% Clearance",
                originalPriceEgp = 2200.0,
                currentPriceEgp = 1210.0,
                sizesCsv = "41,42,45",
                colorsCsv = "بني داكن,أسود",
                termsAr = "القطع الأخيرة فقط في فرع مدينة نصر ومصر الجديدة.",
                termsEn = "Last sizes available at Nasr City & Heliopolis.",
                isAvailable = true,
                channel = OfferChannel.IN_STORE.id,
                externalBuyUrl = null,
                branchIdsCsv = "br_3,br_4",
                startMillis = now - 5 * day,
                endMillis = now + 6 * hour, // Ending very soon!
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_shoes",
                viewsCount = 198,
                directionsClicks = 35,
                onlineLinkClicks = 0,
                savesCount = 19,
                createdAt = now - 18 * hour
            ),
            OfferEntity(
                id = "off_8",
                storeId = "st_1",
                titleAr = "كوبون خصم إضافي على تشكيلة الأطفال",
                titleEn = "Extra Coupon on Kids Collection",
                productNameAr = "هودي وجينز أطفال (3-12 سنة)",
                productNameEn = "Kids Hoodie & Denim Combo",
                mainCategoryId = "clothes",
                subcategoryId = "c_kids",
                targetGender = TargetGender.UNISEX.name,
                minAgeMonths = 25, // Toddlers + Kids (3-12 yrs)
                maxAgeMonths = 155,
                offerType = OfferType.COUPON.id,
                promoBadgeAr = "كود SALE15 — خصم إضافي",
                promoBadgeEn = "Code SALE15 Extra Off",
                originalPriceEgp = null,
                currentPriceEgp = 680.0,
                couponCode = "SALE15",
                sizesCsv = "3Y,5Y,7Y,9Y,11Y",
                colorsCsv = "رمادي,كحلي,وردي",
                termsAr = "أظهر كود SALE15 عند الكاشير أو أونلاين.",
                termsEn = "Show code SALE15 at checkout in-store or online.",
                isAvailable = true,
                channel = OfferChannel.BOTH.id,
                externalBuyUrl = "https://example.com/cairoloft-demo/kids",
                branchIdsCsv = "br_1,br_2",
                startMillis = now - 1 * day,
                endMillis = now + 9 * day,
                status = OfferStatus.PUBLISHED.id,
                isAdminVerified = true,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_clothes",
                viewsCount = 175,
                directionsClicks = 22,
                onlineLinkClicks = 31,
                savesCount = 27,
                createdAt = now - 20 * hour
            ),
            OfferEntity(
                id = "off_9",
                storeId = "st_5",
                titleAr = "حذاء جري خفيف للتمارين اليومية",
                titleEn = "Lightweight Daily Running Shoe",
                productNameAr = "حذاء جري رياضي",
                productNameEn = "AeroFit Running Sneaker",
                mainCategoryId = "shoes",
                subcategoryId = "s_sports",
                targetGender = TargetGender.UNISEX.name,
                minAgeMonths = 156,
                maxAgeMonths = 731,
                offerType = OfferType.SEASON_CLEARANCE.id,
                promoBadgeAr = "خصم 25%",
                promoBadgeEn = "25% OFF",
                originalPriceEgp = 2000.0,
                currentPriceEgp = 1500.0,
                sizesCsv = "39,40,41,42,43",
                colorsCsv = "أسود,أزرق",
                termsAr = "بانتظار مراجعة الإدارة قبل النشر.",
                termsEn = "Pending admin review before publishing.",
                isAvailable = true,
                channel = OfferChannel.BOTH.id,
                externalBuyUrl = "https://example.com/sportline-demo/aerofit",
                branchIdsCsv = "br_8",
                startMillis = now,
                endMillis = now + 15 * day,
                status = OfferStatus.PENDING_REVIEW.id,
                isAdminVerified = false,
                isPromoted = false,
                isDemoData = true,
                imageKey = "img_cat_shoes",
                viewsCount = 0,
                directionsClicks = 0,
                onlineLinkClicks = 0,
                savesCount = 0,
                createdAt = now - 1 * hour
            )
        )
        dao.insertOffers(offers)

        // 8. Seed initial Reports, Subscription Payments, Notifications, Staff, Audit Logs
        dao.insertReports(
            listOf(
                ReportEntity(
                    id = "rep_1",
                    offerId = "off_5",
                    offerTitle = "سالوبيت قطن مصري للرضع",
                    storeName = "ليتل ستبس للأطفال والرضع (تجريبي)",
                    reasonId = "wrong_location",
                    details = "يرجى التأكد من مواعيد عمل فرع دجلة المعادي مساءً.",
                    status = "OPEN",
                    createdAt = now - 5 * hour
                )
            )
        )

        dao.insertSubscriptionPayments(
            listOf(
                SubscriptionPaymentEntity(
                    id = "pay_1",
                    merchantId = "m_5",
                    merchantName = "سبورت لاين مصر (تجريبي)",
                    requestedPlanId = "standard",
                    amountEgp = 300,
                    paymentReference = "INSTA-EG-88412",
                    paymentMethod = "InstaPay",
                    status = "PENDING",
                    createdAt = now - 3 * hour
                ),
                SubscriptionPaymentEntity(
                    id = "pay_2",
                    merchantId = "m_1",
                    merchantName = "أتولييه كايرو لوفت (تجريبي)",
                    requestedPlanId = "vip",
                    amountEgp = 500,
                    paymentReference = "VF-CASH-44109",
                    paymentMethod = "Vodafone Cash",
                    status = "APPROVED",
                    createdAt = now - 10 * day
                )
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    id = "notif_1",
                    titleAr = "أهلًا بك في SALE",
                    titleEn = "Welcome to SALE",
                    bodyAr = "البيانات المعروضة حاليًا هي عروض تجريبية لمعاينة جميع أقسام الملابس والأحذية والتجميل في القاهرة.",
                    bodyEn = "Currently displayed listings are preview demo deals across Cairo's launch districts.",
                    createdAt = now - 1 * hour
                )
            )
        )

        dao.insertAdminStaff(
            listOf(
                AdminStaffEntity("adm_1", "ميشيل — مدير النظام", "mishomshmsh56@gmail.com", "Super Admin", "إدارة كاملة: التجار، العروض، الباقات، التقارير، الموظفين", true),
                AdminStaffEntity("adm_2", "سلمى — مراجعة الجودة", "quality@sale-egypt.example", "Content Moderator", "مراجعة العروض، توثيق المحلات، متابعة البلاغات", true)
            )
        )

        dao.insertAdminLogs(
            listOf(
                AdminLogEntity("log_1", "mishomshmsh56@gmail.com", "تفعيل باقة VIP لتاجر أتولييه كايرو لوفت (تجريبي)", "m_1", now - 10 * day),
                AdminLogEntity("log_2", "quality@sale-egypt.example", "اعتماد ومراجعة عرض بليزر كتان صيفي", "off_1", now - 2 * day)
            )
        )
    }

    suspend fun ensureNewCategoriesSeeded(dao: SaleDao) {
        val now = System.currentTimeMillis()
        val hour = 3600_000L
        val day = 24 * hour

        val hasAppliances = dao.countOffersByCategory("appliances") > 0
        val hasAccessories = dao.countOffersByCategory("accessories") > 0
        if (hasAppliances && hasAccessories) return

        val newSubcategories = listOf(
            // Home Appliances
            SubcategoryEntity("ap_kitchen", "appliances", "أجهزة المطبخ", "Kitchen Appliances", true, 1),
            SubcategoryEntity("ap_coffee", "appliances", "ماكينات القهوة", "Coffee Makers", true, 2),
            SubcategoryEntity("ap_cleaning", "appliances", "التنظيف والمنزل", "Cleaning & Home", true, 3),
            SubcategoryEntity("ap_cooling", "appliances", "التكييف والتبريد", "Cooling & Air", true, 4),
            SubcategoryEntity("ap_small", "appliances", "أجهزة صغيرة", "Small Appliances", true, 5),
            // Accessories
            SubcategoryEntity("ac_watches", "accessories", "ساعات", "Watches", true, 1),
            SubcategoryEntity("ac_sunglasses", "accessories", "نظارات شمس", "Sunglasses", true, 2),
            SubcategoryEntity("ac_bags", "accessories", "حقائب ومحافظ", "Bags & Wallets", true, 3),
            SubcategoryEntity("ac_jewelry", "accessories", "مجوهرات وإكسسوارات", "Jewelry", true, 4),
            SubcategoryEntity("ac_tech", "accessories", "إكسسوارات موبايل", "Tech Accessories", true, 5)
        )
        dao.insertSubcategories(newSubcategories)

        val newMerchants = listOf(
            MerchantEntity("m_6", "بيتك للأجهزة المنزلية (تجريبي)", "طارق محمود", "01022334455", "appliances@sale-egypt.example", "EG-TAX-00106", "CR-DEMO-906", "approved", "vip", isDemoData = true),
            MerchantEntity("m_7", "لومينير للإكسسوارات (تجريبي)", "مريم عادل", "01133445566", "accessories@sale-egypt.example", "EG-TAX-00107", "CR-DEMO-907", "approved", "standard", isDemoData = true)
        )
        dao.insertMerchants(newMerchants)

        val newStores = listOf(
            StoreEntity("st_6", "m_6", "بيتك للأجهزة المنزلية (تجريبي)", "Baytak Home Appliances (Demo)", "أجهزة مطبخ وكهرباء منزلية بضمان رسمي وأسعار مخفضة.", "Modern kitchen & home appliances with warranty deals.", "img_cat_appliances", null, "https://example.com/baytak-demo", "appliances", isVerifiedBySale = true, isDemoData = true),
            StoreEntity("st_7", "m_7", "لومينير للإكسسوارات والساعات (تجريبي)", "Luminaire Accessories (Demo)", "ساعات عصرية، نظارات شمس، محافظ جلدية وإكسسوارات أنيقة.", "Watches, sunglasses, leather wallets & curated accessories.", "img_cat_accessories", null, "https://example.com/luminaire-demo", "accessories", isVerifiedBySale = true, isDemoData = true)
        )
        dao.insertStores(newStores)

        val newBranches = listOf(
            BranchEntity("br_9", "st_6", "nasr_city", "فرع مدينة نصر", "Nasr City Showroom", "شارع مكرم عبيد، مدينة نصر", "Makram Ebeid St, Nasr City", 30.0601, 31.3489, "01022334455"),
            BranchEntity("br_10", "st_6", "new_cairo", "فرع التجمع الخامس", "New Cairo Showroom", "شارع التسعين الجنوبي، التجمع الخامس", "South 90th St, New Cairo", 30.0175, 31.4712, "01022334456"),
            BranchEntity("br_11", "st_7", "heliopolis", "فرع الكوربة", "Korba Boutique", "شارع إبراهيم اللقاني، مصر الجديدة", "Ibrahim El Lakkany St, Heliopolis", 30.0901, 31.3248, "01133445566"),
            BranchEntity("br_12", "st_7", "maadi", "فرع المعادي", "Maadi Boutique", "شارع 9، المعادي", "Street 9, Maadi", 29.9610, 31.2572, "01133445567")
        )
        dao.insertBranches(newBranches)

        val newOffers = mutableListOf<OfferEntity>()
        if (!hasAppliances) {
            newOffers.add(
                OfferEntity(
                    id = "off_ap_1",
                    storeId = "st_6",
                    titleAr = "قلاية هوائية ديجيتال 6.5 لتر ستانلس",
                    titleEn = "Digital Air Fryer 6.5L Stainless",
                    productNameAr = "قلاية هوائية صحية",
                    productNameEn = "Smart Air Fryer 6.5L",
                    mainCategoryId = "appliances",
                    subcategoryId = "ap_kitchen",
                    targetGender = TargetGender.UNISEX.name,
                    minAgeMonths = 0,
                    maxAgeMonths = 1440,
                    offerType = OfferType.PERCENTAGE.id,
                    promoBadgeAr = "خصم 28%",
                    promoBadgeEn = "28% OFF",
                    originalPriceEgp = 5400.0,
                    currentPriceEgp = 3890.0,
                    sizesCsv = "6.5L",
                    colorsCsv = "ستانلس,أبيض",
                    termsAr = "ضمان الوكيل لمدة سنتين في فروع التجمع ومدينة نصر أو أونلاين.",
                    termsEn = "2-year official warranty in New Cairo, Nasr City or Online.",
                    isAvailable = true,
                    channel = OfferChannel.BOTH.id,
                    externalBuyUrl = "https://example.com/baytak-demo/air-fryer",
                    branchIdsCsv = "br_9,br_10",
                    startMillis = now - 1 * day,
                    endMillis = now + 14 * day,
                    status = OfferStatus.PUBLISHED.id,
                    isAdminVerified = true,
                    isPromoted = true,
                    isDemoData = true,
                    imageKey = "img_cat_appliances",
                    viewsCount = 342,
                    directionsClicks = 44,
                    onlineLinkClicks = 58,
                    savesCount = 63,
                    createdAt = now - 30 * 60_000L
                )
            )
            newOffers.add(
                OfferEntity(
                    id = "off_ap_2",
                    storeId = "st_6",
                    titleAr = "ماكينة قهوة إسبريسو منزلية 15 بار",
                    titleEn = "15-Bar Home Espresso Coffee Maker",
                    productNameAr = "ماكينة قهوة إسبريسو",
                    productNameEn = "Barista Espresso Machine",
                    mainCategoryId = "appliances",
                    subcategoryId = "ap_coffee",
                    targetGender = TargetGender.UNISEX.name,
                    minAgeMonths = 0,
                    maxAgeMonths = 1440,
                    offerType = OfferType.FIXED_AMOUNT.id,
                    promoBadgeAr = "وفر 1,200 ج.م",
                    promoBadgeEn = "Save 1,200 EGP",
                    originalPriceEgp = 8900.0,
                    currentPriceEgp = 7700.0,
                    sizesCsv = "1.5L",
                    colorsCsv = "أبيض مطفي,فضي",
                    termsAr = "شامل فلتر مزدوج ومبخر حليب بضمان رسمي.",
                    termsEn = "Includes dual filter & milk frother with official warranty.",
                    isAvailable = true,
                    channel = OfferChannel.IN_STORE.id,
                    externalBuyUrl = null,
                    branchIdsCsv = "br_9,br_10",
                    startMillis = now - 2 * day,
                    endMillis = now + 8 * day,
                    status = OfferStatus.PUBLISHED.id,
                    isAdminVerified = true,
                    isPromoted = false,
                    isDemoData = true,
                    imageKey = "img_cat_appliances",
                    viewsCount = 215,
                    directionsClicks = 33,
                    onlineLinkClicks = 0,
                    savesCount = 41,
                    createdAt = now - 2 * hour
                )
            )
        }
        if (!hasAccessories) {
            newOffers.add(
                OfferEntity(
                    id = "off_ac_1",
                    storeId = "st_7",
                    titleAr = "ساعة يد مينيمال بسوار جلد طبيعي",
                    titleEn = "Minimalist Genuine Leather Watch",
                    productNameAr = "ساعة يد أنيقة",
                    productNameEn = "Classic Minimalist Watch",
                    mainCategoryId = "accessories",
                    subcategoryId = "ac_watches",
                    targetGender = TargetGender.UNISEX.name,
                    minAgeMonths = 0,
                    maxAgeMonths = 1440,
                    offerType = OfferType.PERCENTAGE.id,
                    promoBadgeAr = "خصم 30%",
                    promoBadgeEn = "30% OFF",
                    originalPriceEgp = 2200.0,
                    currentPriceEgp = 1540.0,
                    sizesCsv = "40mm",
                    colorsCsv = "أسود,بني,فضي",
                    termsAr = "مقاومة للماء مع علبة هدية وضمان سنة على الماكينة.",
                    termsEn = "Water-resistant with gift box and 1-year movement warranty.",
                    isAvailable = true,
                    channel = OfferChannel.BOTH.id,
                    externalBuyUrl = "https://example.com/luminaire-demo/watch",
                    branchIdsCsv = "br_11,br_12",
                    startMillis = now - 1 * day,
                    endMillis = now + 11 * day,
                    status = OfferStatus.PUBLISHED.id,
                    isAdminVerified = true,
                    isPromoted = true,
                    isDemoData = true,
                    imageKey = "img_cat_accessories",
                    viewsCount = 289,
                    directionsClicks = 37,
                    onlineLinkClicks = 49,
                    savesCount = 52,
                    createdAt = now - 45 * 60_000L
                )
            )
            newOffers.add(
                OfferEntity(
                    id = "off_ac_2",
                    storeId = "st_7",
                    titleAr = "نظارة شمس بولارايزد UV400 + حافظة جلد",
                    titleEn = "Polarized UV400 Sunglasses + Leather Case",
                    productNameAr = "نظارة شمس عصرية",
                    productNameEn = "Polarized Classic Sunglasses",
                    mainCategoryId = "accessories",
                    subcategoryId = "ac_sunglasses",
                    targetGender = TargetGender.UNISEX.name,
                    minAgeMonths = 0,
                    maxAgeMonths = 1440,
                    offerType = OfferType.SPECIAL_PRICE.id,
                    promoBadgeAr = "سعر خاص 790 ج.م",
                    promoBadgeEn = "Special 790 EGP",
                    originalPriceEgp = 1250.0,
                    currentPriceEgp = 790.0,
                    sizesCsv = "Standard",
                    colorsCsv = "أسود,رمادي,هافان",
                    termsAr = "ساري في فرعي الكوربة والمعادي وأونلاين حتى نفاد الكمية.",
                    termsEn = "Valid at Korba, Maadi & Online while stocks last.",
                    isAvailable = true,
                    channel = OfferChannel.BOTH.id,
                    externalBuyUrl = "https://example.com/luminaire-demo/sunglasses",
                    branchIdsCsv = "br_11,br_12",
                    startMillis = now - 1 * day,
                    endMillis = now + 6 * day,
                    status = OfferStatus.PUBLISHED.id,
                    isAdminVerified = true,
                    isPromoted = false,
                    isDemoData = true,
                    imageKey = "img_cat_accessories",
                    viewsCount = 194,
                    directionsClicks = 26,
                    onlineLinkClicks = 31,
                    savesCount = 28,
                    createdAt = now - 3 * hour
                )
            )
        }
        if (newOffers.isNotEmpty()) {
            dao.insertOffers(newOffers)
        }
    }
}
