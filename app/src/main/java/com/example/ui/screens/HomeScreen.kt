package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AreaEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferWithDetails
import com.example.data.preferences.ShopperPreferences
import com.example.domain.AccountRole
import com.example.domain.MainCategory
import com.example.domain.TargetGender
import com.example.domain.str
import com.example.ui.components.OfferCard
import com.example.ui.components.SaleBrandWordmark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    prefs: ShopperPreferences,
    areas: List<AreaEntity>,
    nearbyOffers: List<OfferWithDetails>,
    latestOffers: List<OfferWithDetails>,
    endingSoonOffers: List<OfferWithDetails>,
    promotedOffers: List<OfferWithDetails>,
    notifications: List<NotificationEntity>,
    onSelectArea: (AreaEntity) -> Unit,
    onClearArea: () -> Unit,
    onSelectGender: (TargetGender) -> Unit,
    onOpenDiscover: (String?) -> Unit,
    onOpenOfferDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onClearHomeSelections: () -> Unit,
    onBackToWelcome: () -> Unit,
    onOpenSellerDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = prefs.language
    var showAreaSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = prefs.isGuestMode) {
        onBackToWelcome()
    }

    val currentArea = remember(areas, prefs.selectedAreaId) {
        areas.firstOrNull { it.id == prefs.selectedAreaId }
    }
    val hasCustomSelection = prefs.selectedAreaId != null ||
        prefs.selectedGender != TargetGender.ALL
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Header: Back (when browsing as guest) + SALE Logo + Notifications
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (prefs.isGuestMode) {
                        TextButton(
                            onClick = onBackToWelcome,
                            modifier = Modifier.testTag("home_guest_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = str(lang, "رجوع", "Back"),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(str(lang, "رجوع", "Back"))
                        }
                    }
                    SaleBrandWordmark(lang = lang, showDemoBanner = !prefs.isGuestMode)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasCustomSelection) {
                        TextButton(
                            onClick = onClearHomeSelections,
                            modifier = Modifier.testTag("home_reset_selections_btn")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(str(lang, "عرض الكل", "Reset"))
                        }
                    }
                    IconButton(
                        onClick = {
                            showNotificationsSheet = true
                            onMarkNotificationsRead()
                        },
                        modifier = Modifier.testTag("home_notifications_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = str(lang, "الإشعارات", "Notifications")
                            )
                        }
                    }
                }
            }
        }

        // 2. Current Area Selector with quick change button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showAreaSheet = true }
                        .testTag("home_area_selector")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = currentArea?.let { str(lang, it.nameAr, it.nameEn) }
                                ?: str(lang, "كل مناطق القاهرة", "All Cairo Areas"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = str(lang, "تغيير", "Change"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // 3. Search Bar: "بتدور على إيه؟"
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenDiscover(null) }
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = str(lang, "بتدور على إيه؟", "What are you looking for?"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Gender Pill Switcher: الكل / Male / Female
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    TargetGender.ALL to str(lang, "الكل", "All"),
                    TargetGender.MALE to str(lang, "رجالي Male", "Male"),
                    TargetGender.FEMALE to str(lang, "حريمي Female", "Female")
                ).forEach { (gender, label) ->
                    val active = prefs.selectedGender == gender
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectGender(gender) }
                            .testTag("home_gender_${gender.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Seller Quick Action Banner (visible when signed in as Seller)
        if (prefs.accountRole == AccountRole.SELLER && !prefs.isGuestMode) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenSellerDashboard() }
                        .testTag("home_seller_upload_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = str(lang, "حساب صاحب متجر • أضف منتجك", "Store Owner • Upload Product"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = str(lang, "ارفع صور منتجاتك واكتب سعرها بسهولة", "Upload product photos and set prices"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 6. Five Main Categories: Clothes, Shoes, Beauty, Home Appliances, Accessories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = str(lang, "الأقسام الرئيسية", "Categories"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryTile(
                        title = "Clothes",
                        subtitle = str(lang, "الملابس", "Apparel"),
                        drawableRes = R.drawable.img_cat_clothes,
                        onClick = { onOpenDiscover(MainCategory.CLOTHES.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cat_card_clothes")
                    )
                    CategoryTile(
                        title = "Shoes",
                        subtitle = str(lang, "الأحذية", "Footwear"),
                        drawableRes = R.drawable.img_cat_shoes,
                        onClick = { onOpenDiscover(MainCategory.SHOES.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cat_card_shoes")
                    )
                    CategoryTile(
                        title = "Beauty",
                        subtitle = str(lang, "التجميل", "Skincare & Makeup"),
                        drawableRes = R.drawable.img_cat_beauty,
                        onClick = { onOpenDiscover(MainCategory.BEAUTY.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cat_card_beauty")
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryTile(
                        title = "Appliances",
                        subtitle = str(lang, "الأجهزة المنزلية", "Home Appliances"),
                        drawableRes = R.drawable.img_cat_appliances,
                        onClick = { onOpenDiscover(MainCategory.APPLIANCES.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cat_card_appliances")
                    )
                    CategoryTile(
                        title = "Accessories",
                        subtitle = str(lang, "الإكسسوارات", "Watches & More"),
                        drawableRes = R.drawable.img_cat_accessories,
                        onClick = { onOpenDiscover(MainCategory.ACCESSORIES.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cat_card_accessories")
                    )
                }
            }
        }

        // 7. Nearby Offers: عروض قريبة منك
        if (nearbyOffers.isNotEmpty()) {
            item {
                OfferHorizontalSection(
                    title = str(lang, "عروض قريبة منك", "Deals Near You"),
                    lang = lang,
                    offers = nearbyOffers,
                    onSeeAll = { onOpenDiscover(null) },
                    onOfferClick = onOpenOfferDetail,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }

        // 8. Latest Offers: أحدث العروض
        if (latestOffers.isNotEmpty()) {
            item {
                OfferHorizontalSection(
                    title = str(lang, "أحدث العروض", "Latest Deals"),
                    lang = lang,
                    offers = latestOffers,
                    onSeeAll = { onOpenDiscover(null) },
                    onOfferClick = onOpenOfferDetail,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }

        // 9. Ending Soon: عروض هتنتهي قريب
        if (endingSoonOffers.isNotEmpty()) {
            item {
                OfferHorizontalSection(
                    title = str(lang, "عروض هتنتهي قريب", "Ending Soon"),
                    lang = lang,
                    offers = endingSoonOffers,
                    onSeeAll = { onOpenDiscover(null) },
                    onOfferClick = onOpenOfferDetail,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }

        // 10. Limited Promoted Offers (clearly labeled "إعلان")
        if (promotedOffers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str(lang, "اختيارات مميزة • إعلان", "Featured • Ad"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(promotedOffers, key = { "promo_${it.offer.id}" }) { item ->
                            OfferCard(
                                item = item,
                                lang = lang,
                                onClick = { onOpenOfferDetail(item.offer.id) },
                                onToggleFavorite = { onToggleFavorite(item.offer.id, item.isFavorite) },
                                compact = true,
                                modifier = Modifier.width(248.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAreaSheet) {
        ModalBottomSheet(onDismissRequest = { showAreaSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = str(lang, "اختار منطقتك", "Choose Your District"),
                    style = MaterialTheme.typography.titleLarge
                )
                areas.forEach { area ->
                    val selected = area.id == prefs.selectedAreaId
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable {
                                onSelectArea(area)
                                showAreaSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(str(lang, area.nameAr, area.nameEn), style = MaterialTheme.typography.titleSmall)
                            Text(str(lang, area.governorateAr, area.governorateEn), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        onClearArea()
                        showAreaSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(str(lang, "عرض كل المناطق وحذف التفضيل", "Show All Areas & Clear Preference"))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(onDismissRequest = { showNotificationsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = str(lang, "الإشعارات", "Notifications"),
                    style = MaterialTheme.typography.titleLarge
                )
                if (notifications.isEmpty()) {
                    Text(
                        text = str(lang, "لا توجد إشعارات جديدة حاليًا", "No notifications right now"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    notifications.forEach { n ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(str(lang, n.titleAr, n.titleEn), style = MaterialTheme.typography.titleSmall)
                                Text(str(lang, n.bodyAr, n.bodyEn), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun CategoryTile(
    title: String,
    subtitle: String,
    drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(118.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "$title — $subtitle",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OfferHorizontalSection(
    title: String,
    lang: com.example.domain.AppLanguage,
    offers: List<OfferWithDetails>,
    onSeeAll: () -> Unit,
    onOfferClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onSeeAll) {
                Text(str(lang, "عرض الكل", "See All"))
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(offers, key = { it.offer.id }) { item ->
                OfferCard(
                    item = item,
                    lang = lang,
                    onClick = { onOfferClick(item.offer.id) },
                    onToggleFavorite = { onToggleFavorite(item.offer.id, item.isFavorite) },
                    compact = true,
                    modifier = Modifier.width(248.dp)
                )
            }
        }
    }
}
