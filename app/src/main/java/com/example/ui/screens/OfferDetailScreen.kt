package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.OfferWithDetails
import com.example.domain.AppLanguage
import com.example.domain.GeoUtils
import com.example.domain.OfferChannel
import com.example.domain.OfferStatus
import com.example.domain.ReportReason
import com.example.domain.UrlSecurityValidator
import com.example.domain.formatEgp
import com.example.domain.formatTimeRemaining
import com.example.domain.str
import com.example.ui.components.OfferImage
import com.example.ui.components.VerificationStatusPill
import com.example.ui.theme.VerifiedEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfferDetailScreen(
    item: OfferWithDetails?,
    lang: AppLanguage,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onOpenStore: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onOfferViewed: (OfferWithDetails) -> Unit,
    onDirectionClick: (OfferWithDetails) -> Unit,
    onOnlineLinkClick: (OfferWithDetails) -> Unit,
    onSubmitReport: (OfferWithDetails, String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    if (item == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(str(lang, "هذا العرض غير متاح حاليًا.", "This deal is no longer available."))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onBack) { Text(str(lang, "رجوع", "Back")) }
                OutlinedButton(onClick = onGoHome) { Text(str(lang, "الرئيسية", "Home")) }
            }
        }
        return
    }

    val context = LocalContext.current
    val offer = item.offer
    val now = System.currentTimeMillis()
    val isExpired = offer.endMillis <= now || offer.status == OfferStatus.EXPIRED.id || offer.status == OfferStatus.SUSPENDED.id
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(offer.id) {
        onOfferViewed(item)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Hero Product Image with Floating Top Controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                OfferImage(
                    imageKey = offer.imageKey,
                    customImageUri = offer.customImageUri,
                    contentDescription = str(lang, offer.titleAr, offer.titleEn),
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            IconButton(onClick = onGoHome, modifier = Modifier.testTag("detail_home_btn")) {
                                Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"))
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            IconButton(
                                onClick = {
                                    val shareText = "${str(lang, offer.titleAr, offer.titleEn)} — ${str(lang, item.store.nameAr, item.store.nameEn)} | ${str(lang, offer.promoBadgeAr, offer.promoBadgeEn)} via SALE"
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, str(lang, "مشاركة العرض", "Share Deal")))
                                },
                                modifier = Modifier.testTag("detail_share_btn")
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = str(lang, "مشاركة", "Share"))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            IconButton(
                                onClick = { onToggleFavorite(offer.id, item.isFavorite) },
                                modifier = Modifier.testTag("detail_fav_btn")
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = str(lang, "حفظ في المفضلة", "Save"),
                                    tint = if (item.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isExpired) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = str(lang, "تنبيه: انتهت مدة هذا العرض أو تم إيقافه.", "Notice: This deal has expired or been paused."),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }

                // Badges Row: Offer Type + Admin Verification + Demo Preview
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            text = str(lang, offer.promoBadgeAr, offer.promoBadgeEn),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    VerificationStatusPill(isAdminVerified = offer.isAdminVerified, lang = lang)
                    if (offer.isDemoData) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = str(lang, "عرض تجريبي غير منشور", "Demo Preview Data"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // 2. Title & Product Name
                Text(
                    text = str(lang, offer.titleAr, offer.titleEn),
                    style = MaterialTheme.typography.headlineMedium
                )

                // 3. Store Header (Clickable to Store Page)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onOpenStore(item.store.id) }
                        .testTag("detail_store_link")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Storefront, contentDescription = null)
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(str(lang, item.store.nameAr, item.store.nameEn), style = MaterialTheme.typography.titleSmall)
                                    if (item.store.isVerifiedBySale) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(15.dp))
                                    }
                                }
                                Text(
                                    text = str(lang, "اضغط لعرض صفحة المحل وكل عروضه", "Tap to view store profile & deals"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 4. Price & Accurate Discount (EGP)
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (offer.currentPriceEgp != null) {
                        Text(
                            text = formatEgp(offer.currentPriceEgp, lang),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (offer.originalPriceEgp != null && item.discountPercent != null) {
                        Text(
                            text = formatEgp(offer.originalPriceEgp, lang),
                            style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "-${item.discountPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (!offer.couponCode.isNullOrBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text(str(lang, "كود الخصم:", "Promo Code:"), style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = offer.couponCode,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                HorizontalDivider()

                // 5. Sizes & Colors
                if (offer.sizesCsv.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(str(lang, "المقاسات / الأحجام المتاحة", "Available Sizes"), style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            offer.sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { sz ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(sz, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }

                if (offer.colorsCsv.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(str(lang, "الألوان / المواصفات", "Colors / Notes"), style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            offer.colorsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { clr ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(clr, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }

                // 6. Duration & 7. Terms
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${str(lang, "مدة العرض:", "Validity:")} ${formatTimeRemaining(offer.endMillis, now, lang)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(str(lang, "شروط العرض والتوافر", "Terms & Availability"), style = MaterialTheme.typography.titleSmall)
                        Text(str(lang, offer.termsAr, offer.termsEn), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // 8. Participating Branches
                if (item.branches.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(str(lang, "الفروع المشاركة", "Participating Branches"), style = MaterialTheme.typography.titleSmall)
                        item.branches.forEach { branch ->
                            val bDist = item.distanceKm?.takeIf { branch.id == item.nearestBranch?.id }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(str(lang, branch.branchNameAr, branch.branchNameEn), style = MaterialTheme.typography.titleSmall)
                                        GeoUtils.formatDistance(bDist, lang == AppLanguage.AR)?.let {
                                            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                    Text(
                                        text = str(lang, branch.addressAr, branch.addressEn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 11. Report Button
                TextButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.testTag("detail_report_btn")
                ) {
                    Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(str(lang, "إبلاغ عن مشكلة في هذا العرض", "Report an issue with this deal"))
                }
            }
        }

        // Sticky Bottom Action Bar: "روح للمحل" &/or "اشتري من المتجر" (NO checkout/cart in v1!)
        if (!isExpired) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val showInStore = item.channelEnum == OfferChannel.IN_STORE || item.channelEnum == OfferChannel.BOTH
                    val showOnline = (item.channelEnum == OfferChannel.ONLINE || item.channelEnum == OfferChannel.BOTH) &&
                        UrlSecurityValidator.isSafeExternalUrl(offer.externalBuyUrl)

                    if (showInStore && item.nearestBranch != null) {
                        Button(
                            onClick = {
                                onDirectionClick(item)
                                val b = item.nearestBranch
                                val uri = Uri.parse("geo:${b.lat},${b.lng}?q=${b.lat},${b.lng}(${Uri.encode(str(lang, item.store.nameAr, item.store.nameEn))})")
                                val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                runCatching { context.startActivity(mapIntent) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("go_to_store_btn"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Outlined.Directions, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text(str(lang, "روح للمحل", "Go to Store"))
                        }
                    }

                    if (showOnline) {
                        val buyAction = {
                            onOnlineLinkClick(item)
                            val safeUrl = offer.externalBuyUrl!!
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))) }
                            Unit
                        }
                        if (showInStore) {
                            OutlinedButton(
                                onClick = buyAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("buy_online_btn"),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(Icons.Outlined.OpenInBrowser, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(str(lang, "اشتري من المتجر", "Buy Online"))
                            }
                        } else {
                            Button(
                                onClick = buyAction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("buy_online_btn"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Outlined.OpenInBrowser, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(str(lang, "اشتري من المتجر", "Buy Online"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        var selectedReason by remember { mutableStateOf(ReportReason.WRONG_PRICE) }
        var detailsText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(str(lang, "إبلاغ عن عرض", "Report Deal")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportReason.entries.forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                        ) {
                            RadioButton(selected = selectedReason == reason, onClick = { selectedReason = reason })
                            Text(str(lang, reason.labelAr, reason.labelEn), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(
                        value = detailsText,
                        onValueChange = { detailsText = it },
                        label = { Text(str(lang, "تفاصيل إضافية (اختياري)", "Details (optional)")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReport(item, selectedReason.id, detailsText)
                    showReportDialog = false
                }) {
                    Text(str(lang, "إرسال البلاغ", "Submit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text(str(lang, "إلغاء", "Cancel"))
                }
            }
        )
    }
}
