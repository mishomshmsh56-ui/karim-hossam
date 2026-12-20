package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AreaEntity
import com.example.data.local.BranchEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.MerchantPlanEntity
import com.example.data.local.OfferEntity
import com.example.data.local.OfferWithDetails
import com.example.data.local.StoreEntity
import com.example.data.local.SubcategoryEntity
import com.example.data.local.SubscriptionPaymentEntity
import com.example.domain.AppLanguage
import com.example.domain.MainCategory
import com.example.domain.MerchantStatus
import com.example.domain.OfferChannel
import com.example.domain.OfferStatus
import com.example.domain.OfferType
import com.example.domain.TargetGender
import com.example.domain.str
import com.example.ui.components.OfferImage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MerchantDashboardScreen(
    lang: AppLanguage,
    activeMerchantId: String,
    merchants: List<MerchantEntity>,
    stores: List<StoreEntity>,
    branches: List<BranchEntity>,
    allOffers: List<OfferWithDetails>,
    plans: List<MerchantPlanEntity>,
    areas: List<AreaEntity>,
    subcategories: List<SubcategoryEntity>,
    payments: List<SubscriptionPaymentEntity>,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onSwitchMerchant: (String) -> Unit,
    onRegisterMerchant: (
        businessName: String,
        ownerName: String,
        phone: String,
        email: String,
        taxReg: String,
        docRef: String,
        storeName: String,
        description: String,
        categoryId: String,
        logoUri: String?,
        areaId: String,
        branchName: String,
        address: String
    ) -> Unit,
    onAddBranch: (storeId: String, areaId: String, nameAr: String, addressAr: String, phone: String) -> Unit,
    onSaveOffer: (
        merchant: MerchantEntity,
        storeId: String,
        existingOffer: OfferEntity?,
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
        customImageUri: String?
    ) -> Unit,
    onTogglePauseOffer: (OfferEntity) -> Unit,
    onSubmitUpgradePayment: (MerchantEntity, MerchantPlanEntity, String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val merchant = remember(merchants, activeMerchantId) {
        merchants.firstOrNull { it.id == activeMerchantId } ?: merchants.firstOrNull()
    }
    val store = remember(stores, merchant) {
        stores.firstOrNull { it.merchantId == merchant?.id }
    }
    val storeBranches = remember(branches, store) {
        branches.filter { it.storeId == store?.id }
    }
    val merchantOffers = remember(allOffers, store) {
        allOffers.filter { it.store.id == store?.id }
    }
    val currentPlan = remember(plans, merchant) {
        plans.firstOrNull { it.id == merchant?.planId }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showOfferEditor by remember { mutableStateOf(false) }
    var editingOffer by remember { mutableStateOf<OfferEntity?>(null) }
    var showAddBranchDialog by remember { mutableStateOf(false) }
    var upgradeTargetPlan by remember { mutableStateOf<MerchantPlanEntity?>(null) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("merchant_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
                        }
                        Column {
                            Text(str(lang, "لوحة تحكم التاجر", "Merchant Dashboard"), style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = store?.let { str(lang, it.nameAr, it.nameEn) } ?: str(lang, "تاجر جديد", "New Merchant"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { showRegisterDialog = true },
                            modifier = Modifier.testTag("merchant_register_new_btn")
                        ) {
                            Text(str(lang, "+ تسجيل محل", "+ Store"))
                        }
                        IconButton(onClick = onGoHome, modifier = Modifier.testTag("merchant_home_btn")) {
                            Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"))
                        }
                    }
                }

                // Merchant Switcher Row (to inspect/test any merchant easily)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(merchants, key = { it.id }) { m ->
                        FilterChip(
                            selected = m.id == merchant?.id,
                            onClick = { onSwitchMerchant(m.id) },
                            label = { Text(m.businessName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                val tabs = listOf(
                    str(lang, "العروض", "Offers"),
                    str(lang, "الفروع", "Branches"),
                    str(lang, "الاشتراك (3 باقات)", "Plan (3 Tiers)"),
                    str(lang, "الأداء", "Analytics")
                )
                ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 && merchant != null && store != null) {
                FloatingActionButton(
                    onClick = {
                        editingOffer = null
                        showOfferEditor = true
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("merchant_add_offer_fab")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = str(lang, "إضافة عرض", "Add Offer"))
                }
            }
        }
    ) { innerPadding ->
        if (merchant == null || store == null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(str(lang, "لا يوجد متجر محدد", "No store selected"))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { showRegisterDialog = true }) {
                    Text(str(lang, "تسجيل متجر جديد", "Register New Store"))
                }
            }
        } else {
            when (selectedTab) {
                0 -> {
                    val publishedCount = merchantOffers.count { it.offer.status == OfferStatus.PUBLISHED.id }
                    val maxAllowed = currentPlan?.maxActiveOffers ?: 1
                    LazyColumn(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            val mStatus = MerchantStatus.fromId(merchant.status)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${str(lang, "حالة الحساب:", "Status:")} ${str(lang, mStatus.labelAr, mStatus.labelEn)}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = "${str(lang, "العروض النشطة:", "Active:")} $publishedCount / $maxAllowed",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        items(merchantOffers, key = { it.offer.id }) { item ->
                            val o = item.offer
                            val st = OfferStatus.fromId(o.status)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(str(lang, o.titleAr, o.titleEn), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = str(lang, st.labelAr, st.labelEn),
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${str(lang, o.promoBadgeAr, o.promoBadgeEn)} • ${str(lang, "مشاهدات:", "Views:")} ${o.viewsCount} • ${str(lang, "اتجاهات:", "Dirs:")} ${o.directionsClicks} • ${str(lang, "روابط:", "Links:")} ${o.onlineLinkClicks}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            editingOffer = o
                                            showOfferEditor = true
                                        }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text(str(lang, "تعديل", "Edit"))
                                        }
                                        if (o.status == OfferStatus.PUBLISHED.id || o.status == OfferStatus.PAUSED.id) {
                                            OutlinedButton(onClick = { onTogglePauseOffer(o) }) {
                                                Icon(
                                                    if (o.status == OfferStatus.PAUSED.id) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.size(4.dp))
                                                Text(
                                                    if (o.status == OfferStatus.PAUSED.id) str(lang, "تفعيل", "Resume")
                                                    else str(lang, "إيقاف", "Pause")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Branches Tab
                    LazyColumn(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Button(
                                onClick = { showAddBranchDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(str(lang, "إضافة فرع جديد", "Add New Branch"))
                            }
                        }
                        items(storeBranches, key = { it.id }) { branch ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(str(lang, branch.branchNameAr, branch.branchNameEn), style = MaterialTheme.typography.titleSmall)
                                    Text(str(lang, branch.addressAr, branch.addressEn), style = MaterialTheme.typography.bodySmall)
                                    Text("GPS: ${branch.lat}, ${branch.lng} • ${branch.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Strictly 3 Subscription Plans: Free (0), Standard (300 EGP), VIP (500 EGP)
                    val merchantPayments = payments.filter { it.merchantId == merchant.id }
                    LazyColumn(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(plans, key = { it.id }) { plan ->
                            val isCurrent = merchant.planId == plan.id
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(str(lang, plan.nameAr, plan.nameEn), style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = if (plan.monthlyPriceEgp == 0) str(lang, "مجاني", "Free") else "${plan.monthlyPriceEgp} ${str(lang, "ج.م / شهر", "EGP / mo")}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Text(str(lang, plan.featuresAr, plan.featuresEn), style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = str(lang, "الحد الأقصى: ${plan.maxActiveOffers} عروض نشطة • ${plan.maxBranches} فروع", "Limits: ${plan.maxActiveOffers} active deals • ${plan.maxBranches} branches"),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    if (!isCurrent && plan.monthlyPriceEgp > 0) {
                                        Button(
                                            onClick = { upgradeTargetPlan = plan },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(str(lang, "طلب ترقية وتسجيل الدفع", "Request Upgrade & Submit Payment"))
                                        }
                                    } else if (isCurrent) {
                                        Text(str(lang, "باقتك الحالية", "Current Active Plan"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }

                        if (merchantPayments.isNotEmpty()) {
                            item {
                                Text(str(lang, "سجل طلبات الدفع والاشتراك", "Payment Requests"), style = MaterialTheme.typography.titleSmall)
                            }
                            items(merchantPayments, key = { it.id }) { pay ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${pay.requestedPlanId.uppercase()} (${pay.amountEgp} ج.م) • ${pay.paymentReference}", style = MaterialTheme.typography.bodySmall)
                                        Text(pay.status, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Performance Analytics
                    val views = merchantOffers.sumOf { it.offer.viewsCount }
                    val dirs = merchantOffers.sumOf { it.offer.directionsClicks }
                    val links = merchantOffers.sumOf { it.offer.onlineLinkClicks }
                    val saves = merchantOffers.sumOf { it.offer.savesCount }

                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Analytics, contentDescription = null)
                            Text(str(lang, "أداء العروض", "Offer Performance"), style = MaterialTheme.typography.titleLarge)
                        }
                        Text(
                            text = str(lang, "ملاحظة: الضغط على الاتجاهات أو رابط المتجر مؤشر اهتمام ولا يُحسب كعملية بيع مؤكدة.", "Note: Direction & link clicks measure intent and are not counted as confirmed purchases."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricBox(str(lang, "المشاهدات", "Views"), views.toString(), Modifier.weight(1f))
                            MetricBox(str(lang, "حفظ المفضلة", "Saves"), saves.toString(), Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricBox(str(lang, "ضغطات روح للمحل", "Direction Clicks"), dirs.toString(), Modifier.weight(1f))
                            MetricBox(str(lang, "ضغطات المتجر أونلاين", "Online Link Clicks"), links.toString(), Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        RegisterMerchantDialog(
            lang = lang,
            areas = areas,
            onDismiss = { showRegisterDialog = false },
            onSubmit = { bName, oName, phone, email, tax, doc, stName, desc, catId, logoUri, areaId, brName, addr ->
                onRegisterMerchant(bName, oName, phone, email, tax, doc, stName, desc, catId, logoUri, areaId, brName, addr)
                showRegisterDialog = false
            }
        )
    }

    if (showOfferEditor && merchant != null && store != null) {
        MerchantOfferEditorDialog(
            lang = lang,
            existingOffer = editingOffer,
            storeBranches = storeBranches,
            subcategories = subcategories,
            onDismiss = { showOfferEditor = false },
            onSave = { title, catId, subId, gender, minM, maxM, typeId, badge, orig, curr, coupon, sizes, colors, terms, channel, url, branchCsv, days, uri ->
                onSaveOffer(merchant, store.id, editingOffer, title, catId, subId, gender, minM, maxM, typeId, badge, orig, curr, coupon, sizes, colors, terms, channel, url, branchCsv, days, uri)
                showOfferEditor = false
            }
        )
    }

    if (showAddBranchDialog && store != null) {
        var brName by remember { mutableStateOf("") }
        var brAddr by remember { mutableStateOf("") }
        var brPhone by remember { mutableStateOf(merchant?.phone ?: "") }
        var selectedAreaId by remember { mutableStateOf(areas.firstOrNull()?.id ?: "new_cairo") }
        AlertDialog(
            onDismissRequest = { showAddBranchDialog = false },
            title = { Text(str(lang, "إضافة فرع", "Add Branch")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        areas.forEach { area ->
                            FilterChip(
                                selected = selectedAreaId == area.id,
                                onClick = { selectedAreaId = area.id },
                                label = { Text(str(lang, area.nameAr, area.nameEn)) }
                            )
                        }
                    }
                    OutlinedTextField(value = brName, onValueChange = { brName = it }, label = { Text(str(lang, "اسم الفرع", "Branch Name")) })
                    OutlinedTextField(value = brAddr, onValueChange = { brAddr = it }, label = { Text(str(lang, "العنوان بالتفصيل", "Full Address")) })
                    OutlinedTextField(value = brPhone, onValueChange = { brPhone = it }, label = { Text(str(lang, "هاتف الفرع", "Phone")) })
                }
            },
            confirmButton = {
                Button(
                    enabled = brName.isNotBlank() && brAddr.isNotBlank(),
                    onClick = {
                        onAddBranch(store.id, selectedAreaId, brName, brAddr, brPhone)
                        showAddBranchDialog = false
                    }
                ) { Text(str(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAddBranchDialog = false }) { Text(str(lang, "إلغاء", "Cancel")) } }
        )
    }

    upgradeTargetPlan?.let { targetPlan ->
        if (merchant != null) {
            var ref by remember { mutableStateOf("") }
            var method by remember { mutableStateOf("InstaPay") }
            AlertDialog(
                onDismissRequest = { upgradeTargetPlan = null },
                title = { Text(str(lang, "طلب ترقية إلى ${targetPlan.nameAr}", "Upgrade to ${targetPlan.nameEn}")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(str(lang, "القيمة الشهرية: ${targetPlan.monthlyPriceEgp} جنيه مصري. يتم تفعيل الاشتراك بعد مراجعة الإدارة.", "Monthly fee: ${targetPlan.monthlyPriceEgp} EGP. Activated after admin verification."))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("InstaPay", "Vodafone Cash", "Bank").forEach { m ->
                                FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                            }
                        }
                        OutlinedTextField(
                            value = ref,
                            onValueChange = { ref = it },
                            label = { Text(str(lang, "رقم مرجع التحويل", "Transfer Reference")) },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = ref.isNotBlank(),
                        onClick = {
                            onSubmitUpgradePayment(merchant, targetPlan, ref, method)
                            upgradeTargetPlan = null
                        }
                    ) { Text(str(lang, "إرسال للمراجعة", "Submit")) }
                },
                dismissButton = { TextButton(onClick = { upgradeTargetPlan = null }) { Text(str(lang, "إلغاء", "Cancel")) } }
            )
        }
    }
}

@Composable
fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegisterMerchantDialog(
    lang: AppLanguage,
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String, String, String, String?, String, String, String) -> Unit
) {
    var businessName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var taxReg by remember { mutableStateOf("") }
    var docRef by remember { mutableStateOf("CR-EG-2026") }
    var storeName by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var catId by remember { mutableStateOf("clothes") }
    var areaId by remember { mutableStateOf(areas.firstOrNull()?.id ?: "new_cairo") }
    var branchName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var logoUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        logoUri = uri?.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(str(lang, "تسجيل متجر جديد", "Register Store")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(if (logoUri == null) str(lang, "اختيار شعار المحل (من المعرض)", "Pick Store Logo") else str(lang, "تم اختيار الشعار", "Logo Selected"))
                }
                OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text(str(lang, "اسم المحل التجاري", "Store Name")) })
                OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text(str(lang, "اسم الشركة / النشاط", "Business Legal Name")) })
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text(str(lang, "اسم المسؤول", "Owner Name")) })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(str(lang, "رقم الموبايل", "Phone")) })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(str(lang, "البريد الإلكتروني", "Email")) })
                OutlinedTextField(value = taxReg, onValueChange = { taxReg = it }, label = { Text(str(lang, "رقم السجل التجاري / الضريبي", "Tax / Commercial Reg #")) })
                OutlinedTextField(value = docRef, onValueChange = { docRef = it }, label = { Text(str(lang, "مرجع مستند التحقق", "Verification Doc Ref")) })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(str(lang, "نبذة عن المحل", "Store Description")) })

                Text(str(lang, "التصنيف الرئيسي", "Primary Category"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MainCategory.entries.forEach { cat ->
                        FilterChip(selected = catId == cat.id, onClick = { catId = cat.id }, label = { Text(str(lang, cat.labelAr, cat.labelEn)) })
                    }
                }
                Text(str(lang, "منطقة الفرع الأول", "First Branch Area"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    areas.forEach { area ->
                        FilterChip(selected = areaId == area.id, onClick = { areaId = area.id }, label = { Text(str(lang, area.nameAr, area.nameEn)) })
                    }
                }
                OutlinedTextField(value = branchName, onValueChange = { branchName = it }, label = { Text(str(lang, "اسم الفرع", "Branch Name")) })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(str(lang, "العنوان", "Address")) })
            }
        },
        confirmButton = {
            Button(
                enabled = storeName.isNotBlank() && phone.isNotBlank() && address.isNotBlank(),
                onClick = {
                    onSubmit(
                        businessName.ifBlank { storeName },
                        ownerName.ifBlank { "التاجر" },
                        phone,
                        email,
                        taxReg,
                        docRef,
                        storeName,
                        desc.ifBlank { storeName },
                        catId,
                        logoUri,
                        areaId,
                        branchName.ifBlank { storeName },
                        address
                    )
                }
            ) { Text(str(lang, "تسجيل", "Submit")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(str(lang, "إلغاء", "Cancel")) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MerchantOfferEditorDialog(
    lang: AppLanguage,
    existingOffer: OfferEntity?,
    storeBranches: List<BranchEntity>,
    subcategories: List<SubcategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, TargetGender, Int, Int, String, String, Double?, Double?, String?, String, String, String, OfferChannel, String?, String, Int, String?) -> Unit
) {
    var title by remember { mutableStateOf(existingOffer?.titleAr ?: "") }
    var catId by remember { mutableStateOf(existingOffer?.mainCategoryId ?: "clothes") }
    val matchingSubs = remember(subcategories, catId) { subcategories.filter { it.mainCategoryId == catId && it.isActive } }
    var subId by remember(catId) { mutableStateOf(existingOffer?.subcategoryId ?: matchingSubs.firstOrNull()?.id ?: "") }
    var gender by remember { mutableStateOf(TargetGender.entries.firstOrNull { it.name == existingOffer?.targetGender } ?: TargetGender.UNISEX) }
    var offerType by remember { mutableStateOf(OfferType.fromId(existingOffer?.offerType ?: OfferType.PERCENTAGE.id)) }
    var promoBadge by remember { mutableStateOf(existingOffer?.promoBadgeAr ?: "خصم 25%") }
    var origPrice by remember { mutableStateOf(existingOffer?.originalPriceEgp?.toInt()?.toString() ?: "") }
    var currPrice by remember { mutableStateOf(existingOffer?.currentPriceEgp?.toInt()?.toString() ?: "") }
    var coupon by remember { mutableStateOf(existingOffer?.couponCode ?: "") }
    var sizes by remember { mutableStateOf(existingOffer?.sizesCsv ?: "S,M,L,XL") }
    var colors by remember { mutableStateOf(existingOffer?.colorsCsv ?: "أسود,أبيض") }
    var terms by remember { mutableStateOf(existingOffer?.termsAr ?: "ساري حتى نفاد الكمية") }
    var channel by remember { mutableStateOf(OfferChannel.fromId(existingOffer?.channel ?: OfferChannel.IN_STORE.id)) }
    var buyUrl by remember { mutableStateOf(existingOffer?.externalBuyUrl ?: "") }
    var durationDays by remember { mutableStateOf("7") }
    var pickedImageUri by remember { mutableStateOf(existingOffer?.customImageUri) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pickedImageUri = uri?.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingOffer == null) str(lang, "إضافة عرض جديد", "Create New Deal") else str(lang, "تعديل العرض", "Edit Deal")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pickedImageUri != null) {
                    OfferImage(
                        imageKey = "img_cat_$catId",
                        customImageUri = pickedImageUri,
                        contentDescription = "Selected offer photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                }
                OutlinedButton(
                    onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(str(lang, "اختيار صورة المنتج", "Pick Product Image"))
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(str(lang, "اسم المنتج / العرض", "Product / Deal Title")) })

                Text(str(lang, "الفئة الرئيسية والفرعية", "Category & Subcategory"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MainCategory.entries.forEach { cat ->
                        FilterChip(selected = catId == cat.id, onClick = { catId = cat.id }, label = { Text(str(lang, cat.labelAr, cat.labelEn)) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    matchingSubs.take(6).forEach { sub ->
                        FilterChip(selected = subId == sub.id, onClick = { subId = sub.id }, label = { Text(str(lang, sub.nameAr, sub.nameEn)) })
                    }
                }

                Text(str(lang, "القسم المستهدف", "Target Gender"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(TargetGender.MALE, TargetGender.FEMALE, TargetGender.UNISEX).forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(str(lang, g.labelAr, g.labelEn)) })
                    }
                }

                Text(str(lang, "نوع العرض", "Offer Type"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OfferType.entries.forEach { ot ->
                        FilterChip(selected = offerType == ot, onClick = { offerType = ot }, label = { Text(str(lang, ot.labelAr, ot.labelEn)) })
                    }
                }

                OutlinedTextField(value = promoBadge, onValueChange = { promoBadge = it }, label = { Text(str(lang, "نص شارة العرض (مثل خصم 30% أو اشترِ 2+1)", "Promo Badge Label")) })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = origPrice,
                        onValueChange = { origPrice = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(str(lang, "السعر الأصلي (ج.م)", "Original EGP")) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currPrice,
                        onValueChange = { currPrice = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(str(lang, "السعر الحالي (ج.م)", "Current EGP")) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (offerType == OfferType.COUPON) {
                    OutlinedTextField(value = coupon, onValueChange = { coupon = it }, label = { Text(str(lang, "كود الخصم", "Coupon Code")) })
                }
                OutlinedTextField(value = sizes, onValueChange = { sizes = it }, label = { Text(str(lang, "المقاسات (مفصولة بفاصلة)", "Sizes (CSV)")) })
                OutlinedTextField(value = colors, onValueChange = { colors = it }, label = { Text(str(lang, "الألوان", "Colors (CSV)")) })
                OutlinedTextField(value = durationDays, onValueChange = { durationDays = it.filter { c -> c.isDigit() } }, label = { Text(str(lang, "مدة العرض بالأيام", "Duration (Days)")) })
                OutlinedTextField(value = terms, onValueChange = { terms = it }, label = { Text(str(lang, "شروط العرض", "Terms")) })

                Text(str(lang, "قناة الشراء", "Channel"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OfferChannel.entries.forEach { ch ->
                        FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(str(lang, ch.labelAr, ch.labelEn)) })
                    }
                }
                if (channel == OfferChannel.ONLINE || channel == OfferChannel.BOTH) {
                    OutlinedTextField(
                        value = buyUrl,
                        onValueChange = { buyUrl = it },
                        label = { Text(str(lang, "رابط الشراء الرسمي (https://)", "Official https:// Store Link")) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && promoBadge.isNotBlank(),
                onClick = {
                    val brCsv = storeBranches.joinToString(",") { it.id }
                    onSave(
                        title,
                        catId,
                        subId,
                        gender,
                        0,
                        1440,
                        offerType.id,
                        promoBadge,
                        origPrice.toDoubleOrNull(),
                        currPrice.toDoubleOrNull(),
                        coupon.ifBlank { null },
                        sizes,
                        colors,
                        terms,
                        channel,
                        buyUrl.ifBlank { null },
                        brCsv,
                        durationDays.toIntOrNull() ?: 7,
                        pickedImageUri
                    )
                }
            ) { Text(str(lang, "نشر للمراجعة", "Submit for Review")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(str(lang, "إلغاء", "Cancel")) } }
    )
}
