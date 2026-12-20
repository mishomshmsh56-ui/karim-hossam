package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.example.data.local.AdminLogEntity
import com.example.data.local.AdminStaffEntity
import com.example.data.local.AreaEntity
import com.example.data.local.MerchantEntity
import com.example.data.local.MerchantPlanEntity
import com.example.data.local.OfferWithDetails
import com.example.data.local.ReportEntity
import com.example.data.local.StoreEntity
import com.example.data.local.SubcategoryEntity
import com.example.data.local.SubscriptionPaymentEntity
import com.example.domain.AppLanguage
import com.example.domain.MainCategory
import com.example.domain.MerchantStatus
import com.example.domain.OfferStatus
import com.example.domain.str
import com.example.ui.PlatformKpiSummary
import com.example.ui.components.VerificationStatusPill
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    lang: AppLanguage,
    kpis: PlatformKpiSummary,
    merchants: List<MerchantEntity>,
    stores: List<StoreEntity>,
    allOffers: List<OfferWithDetails>,
    plans: List<MerchantPlanEntity>,
    payments: List<SubscriptionPaymentEntity>,
    subcategories: List<SubcategoryEntity>,
    areas: List<AreaEntity>,
    reports: List<ReportEntity>,
    adminStaff: List<AdminStaffEntity>,
    adminLogs: List<AdminLogEntity>,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onReviewMerchant: (String, String?, Boolean) -> Unit,
    onReviewOffer: (String, OfferStatus, Boolean) -> Unit,
    onTogglePromoted: (String, Boolean) -> Unit,
    onUpdatePlanLimits: (MerchantPlanEntity, Int, Int) -> Unit,
    onProcessPayment: (SubscriptionPaymentEntity, Boolean) -> Unit,
    onAddSubcategory: (String, String, String) -> Unit,
    onAddArea: (String, String, String, Double, Double) -> Unit,
    onResolveReport: (ReportEntity, Boolean) -> Unit,
    onSendNotification: (String, String, String?) -> Unit,
    onAddStaff: (String, String, String, String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingPlan by remember { mutableStateOf<MerchantPlanEntity?>(null) }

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(str(lang, "لوحة إدارة SALE", "SALE Admin Console"), style = MaterialTheme.typography.titleLarge)
                        Text(str(lang, "حوكمة المنصة، المراجعة، الباقات، والتقارير", "Governance, Moderation, Plans & KPIs"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onGoHome, modifier = Modifier.testTag("admin_home_btn")) {
                        Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"))
                    }
                }

                val tabs = listOf(
                    str(lang, "المؤشرات", "KPIs"),
                    str(lang, "التجار والعروض", "Review"),
                    str(lang, "الباقات والدفع", "Plans & Pay"),
                    str(lang, "الأقسام والمناطق", "Taxon & Areas"),
                    str(lang, "البلاغات والسجل", "Reports & Logs")
                )
                ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
                    }
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                // KPIs & Revenue Report
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(str(lang, "مؤشرات الأداء والإيرادات", "Platform KPIs & Revenue"), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricBox(str(lang, "إجمالي التجار", "Merchants"), kpis.registeredMerchants.toString(), Modifier.weight(1f))
                        MetricBox(str(lang, "المحلات النشطة", "Active Stores"), kpis.activeMerchants.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricBox(str(lang, "العروض النشطة", "Active Deals"), kpis.activeOffers.toString(), Modifier.weight(1f))
                        MetricBox(str(lang, "الاشتراكات المدفوعة", "Paid Subs"), kpis.paidSubscriptionsCount.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricBox(str(lang, "الإيراد الشهري (ج.م)", "Monthly Rev EGP"), "${kpis.monthlyRevenueEgp}", Modifier.weight(1f))
                        MetricBox(str(lang, "نسبة البلاغات", "Report Rate"), String.format(Locale.US, "%.1f%%", kpis.reportRatePercent), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricBox(str(lang, "إجمالي المشاهدات", "Total Views"), kpis.totalViews.toString(), Modifier.weight(1f))
                        MetricBox(str(lang, "ضغطات الحفظ", "Saves"), kpis.totalSaves.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricBox(str(lang, "ضغطات الاتجاهات", "Direction Clicks"), kpis.directionClicks.toString(), Modifier.weight(1f))
                        MetricBox(str(lang, "ضغطات الروابط", "Link Clicks"), kpis.onlineLinkClicks.toString(), Modifier.weight(1f))
                    }
                }
            }

            1 -> {
                // Merchant Approval & Offer Moderation
                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(str(lang, "مراجعة المحلات والمستندات", "Merchants & Document Verification"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(merchants, key = { it.id }) { m ->
                        val st = stores.firstOrNull { it.merchantId == m.id }
                        val mStatus = MerchantStatus.fromId(m.status)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.businessName, style = MaterialTheme.typography.titleSmall)
                                    Text(str(lang, mStatus.labelAr, mStatus.labelEn), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(
                                    text = "${str(lang, "الوثائق:", "Docs:")} ${m.taxRegNumber} / ${m.commercialRegDocRef} • ${str(lang, "الباقة:", "Plan:")} ${m.planId.uppercase()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onReviewMerchant(m.id, st?.id, true) }) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(str(lang, "قبول وتوثيق", "Approve"))
                                    }
                                    OutlinedButton(onClick = { onReviewMerchant(m.id, st?.id, false) }) {
                                        Text(str(lang, "رفض", "Reject"))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(str(lang, "مراجعة العروض وتمييز الموثق", "Offer Moderation & Verification"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(allOffers, key = { it.offer.id }) { item ->
                        val o = item.offer
                        val status = OfferStatus.fromId(o.status)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(str(lang, o.titleAr, o.titleEn), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Text(str(lang, status.labelAr, status.labelEn), style = MaterialTheme.typography.labelSmall)
                                }
                                VerificationStatusPill(isAdminVerified = o.isAdminVerified, lang = lang)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(onClick = { onReviewOffer(o.id, OfferStatus.PUBLISHED, true) }) {
                                        Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(str(lang, "نشر + توثيق SALE", "Publish & Verify"))
                                    }
                                    OutlinedButton(onClick = { onReviewOffer(o.id, OfferStatus.PUBLISHED, false) }) {
                                        Text(str(lang, "نشر بدون توثيق", "Publish Unverified"))
                                    }
                                    OutlinedButton(onClick = { onTogglePromoted(o.id, !o.isPromoted) }) {
                                        Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(if (o.isPromoted) str(lang, "إلغاء إعلان", "Unfeature") else str(lang, "ترقية لإعلان", "Promote Ad"))
                                    }
                                    OutlinedButton(
                                        onClick = { onReviewOffer(o.id, OfferStatus.SUSPENDED, false) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(str(lang, "إيقاف لمخالفة", "Suspend"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Plans Limits Editor & Subscription Payments Queue
                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(str(lang, "مراجعة مدفوعات الاشتراكات", "Subscription Payment Verification"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(payments, key = { it.id }) { pay ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pay.merchantName, style = MaterialTheme.typography.titleSmall)
                                    Text(pay.status, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Text("${pay.requestedPlanId.uppercase()} • ${pay.amountEgp} ج.م • ${pay.paymentMethod} (${pay.paymentReference})", style = MaterialTheme.typography.bodySmall)
                                if (pay.status == "PENDING") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onProcessPayment(pay, true) }) { Text(str(lang, "تأكيد الدفع وتفعيل الباقة", "Approve & Activate")) }
                                        OutlinedButton(onClick = { onProcessPayment(pay, false) }) { Text(str(lang, "رفض", "Reject")) }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(str(lang, "تعديل حدود الباقات الثلاث الثابتة", "Configure Fixed 3-Tier Plan Limits"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(plans, key = { it.id }) { plan ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${str(lang, plan.nameAr, plan.nameEn)} (${plan.monthlyPriceEgp} ج.م)", style = MaterialTheme.typography.titleSmall)
                                    Text(str(lang, "الحد: ${plan.maxActiveOffers} عرض • ${plan.maxBranches} فروع", "Max: ${plan.maxActiveOffers} deals • ${plan.maxBranches} branches"), style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedButton(onClick = { editingPlan = plan }) {
                                    Text(str(lang, "تعديل الحدود", "Edit Limits"))
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // Dynamic Subcategories & Extensible Areas Manager
                var newSubCatMain by remember { mutableStateOf("clothes") }
                var newSubAr by remember { mutableStateOf("") }
                var newSubEn by remember { mutableStateOf("") }

                var newAreaAr by remember { mutableStateOf("") }
                var newAreaGov by remember { mutableStateOf("الجيزة") }
                var newAreaLat by remember { mutableStateOf("30.0131") }
                var newAreaLng by remember { mutableStateOf("31.2089") }

                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(str(lang, "إضافة قسم فرعي ديناميكيًا", "Add Dynamic Subcategory"), style = MaterialTheme.typography.titleSmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MainCategory.entries.forEach { cat ->
                                        FilterChip(selected = newSubCatMain == cat.id, onClick = { newSubCatMain = cat.id }, label = { Text(str(lang, cat.labelAr, cat.labelEn)) })
                                    }
                                }
                                OutlinedTextField(value = newSubAr, onValueChange = { newSubAr = it }, label = { Text(str(lang, "اسم القسم بالعربية", "Arabic Name")) }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = newSubEn, onValueChange = { newSubEn = it }, label = { Text(str(lang, "اسم القسم بالإنجليزية", "English Name")) }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onAddSubcategory(newSubCatMain, newSubAr, newSubEn)
                                        newSubAr = ""
                                        newSubEn = ""
                                    },
                                    enabled = newSubAr.isNotBlank()
                                ) { Text(str(lang, "إضافة القسم الفرعي", "Add Subcategory")) }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(str(lang, "توسيع المناطق والمحافظات", "Add New District / Governorate"), style = MaterialTheme.typography.titleSmall)
                                OutlinedTextField(value = newAreaAr, onValueChange = { newAreaAr = it }, label = { Text(str(lang, "اسم المنطقة (مثال: الشيخ زايد / الزمالك)", "Area Name")) }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = newAreaGov, onValueChange = { newAreaGov = it }, label = { Text(str(lang, "المحافظة", "Governorate")) }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = newAreaLat, onValueChange = { newAreaLat = it }, label = { Text("Lat") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = newAreaLng, onValueChange = { newAreaLng = it }, label = { Text("Lng") }, modifier = Modifier.weight(1f))
                                }
                                Button(
                                    onClick = {
                                        onAddArea(
                                            newAreaAr,
                                            newAreaAr,
                                            newAreaGov,
                                            newAreaLat.toDoubleOrNull() ?: 30.0444,
                                            newAreaLng.toDoubleOrNull() ?: 31.2357
                                        )
                                        newAreaAr = ""
                                    },
                                    enabled = newAreaAr.isNotBlank()
                                ) { Text(str(lang, "إضافة المنطقة", "Add Area")) }
                            }
                        }
                    }

                    item {
                        Text(str(lang, "المناطق المفعّلة حاليًا (${areas.size})", "Active Areas (${areas.size})"), style = MaterialTheme.typography.titleSmall)
                    }
                    items(areas, key = { it.id }) { area ->
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Text("${str(lang, area.nameAr, area.nameEn)} — ${str(lang, area.governorateAr, area.governorateEn)}", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            4 -> {
                // Reports, Targeted Notifications, Staff & Audit Logs
                var notifTitle by remember { mutableStateOf("") }
                var notifBody by remember { mutableStateOf("") }
                var staffName by remember { mutableStateOf("") }
                var staffEmail by remember { mutableStateOf("") }

                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(str(lang, "بلاغات العروض (${reports.size})", "Deal Reports (${reports.size})"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(reports, key = { it.id }) { rep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${rep.offerTitle} — ${rep.storeName}", style = MaterialTheme.typography.titleSmall)
                                Text("${rep.reasonId}: ${rep.details} (${rep.status})", style = MaterialTheme.typography.bodySmall)
                                if (rep.status == "OPEN") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onResolveReport(rep, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) { Text(str(lang, "إيقاف العرض المخالف", "Suspend Offer")) }
                                        OutlinedButton(onClick = { onResolveReport(rep, false) }) { Text(str(lang, "إغلاق البلاغ", "Dismiss")) }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(str(lang, "إرسال إشعار (للمستخدمين الموافقين فقط)", "Send Opt-In Notification"), style = MaterialTheme.typography.titleSmall)
                                OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text(str(lang, "عنوان الإشعار", "Title")) }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text(str(lang, "نص الإشعار", "Message")) }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onSendNotification(notifTitle, notifBody, null)
                                        notifTitle = ""
                                        notifBody = ""
                                    },
                                    enabled = notifTitle.isNotBlank() && notifBody.isNotBlank()
                                ) {
                                    Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(str(lang, "إرسال", "Send"))
                                }
                            }
                        }
                    }

                    item {
                        Text(str(lang, "موظفو المنصة والصلاحيات", "Admin Staff & Roles"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(adminStaff, key = { it.id }) { st ->
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${st.name} — ${st.roleTitle}", style = MaterialTheme.typography.titleSmall)
                                Text("${st.email} • ${st.permissionsSummary}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = staffName, onValueChange = { staffName = it }, label = { Text(str(lang, "اسم الموظف", "Name")) }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = staffEmail, onValueChange = { staffEmail = it }, label = { Text(str(lang, "البريد", "Email")) }, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.size(6.dp))
                        OutlinedButton(
                            onClick = {
                                onAddStaff(staffName, staffEmail, "Moderator", "مراجعة العروض والبلاغات")
                                staffName = ""
                                staffEmail = ""
                            },
                            enabled = staffName.isNotBlank() && staffEmail.isNotBlank()
                        ) { Text(str(lang, "إضافة موظف مراجعة", "Add Moderator")) }
                    }

                    item {
                        Text(str(lang, "سجل العمليات والتعديلات (Audit Logs)", "Audit Logs"), style = MaterialTheme.typography.titleMedium)
                    }
                    items(adminLogs, key = { it.id }) { log ->
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface, border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(log.actionSummary, style = MaterialTheme.typography.bodySmall)
                                Text("${log.actorEmail} • ID: ${log.targetEntityId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    editingPlan?.let { plan ->
        var maxOffers by remember { mutableStateOf(plan.maxActiveOffers.toString()) }
        var maxBranches by remember { mutableStateOf(plan.maxBranches.toString()) }
        AlertDialog(
            onDismissRequest = { editingPlan = null },
            title = { Text(str(lang, "تعديل حدود ${plan.nameAr}", "Edit Limits: ${plan.nameEn}")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(str(lang, "الأسعار وعدد الباقات ثابتة (مجاني / 300 / 500 ج.م)، ويمكن تعديل حدود العروض والفروع.", "Plan count and prices are fixed; offer & branch quotas are editable."))
                    OutlinedTextField(value = maxOffers, onValueChange = { maxOffers = it.filter { c -> c.isDigit() } }, label = { Text(str(lang, "أقصى عدد عروض نشطة", "Max Active Deals")) })
                    OutlinedTextField(value = maxBranches, onValueChange = { maxBranches = it.filter { c -> c.isDigit() } }, label = { Text(str(lang, "أقصى عدد فروع", "Max Branches")) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePlanLimits(plan, maxOffers.toIntOrNull() ?: plan.maxActiveOffers, maxBranches.toIntOrNull() ?: plan.maxBranches)
                    editingPlan = null
                }) { Text(str(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { editingPlan = null }) { Text(str(lang, "إلغاء", "Cancel")) } }
        )
    }
}
