package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OfferWithDetails
import com.example.data.local.StoreWithBranches
import com.example.domain.AppLanguage
import com.example.domain.GeoUtils
import com.example.domain.UrlSecurityValidator
import com.example.domain.str
import com.example.ui.components.OfferCard
import com.example.ui.components.OfferImage
import com.example.ui.theme.VerifiedEmerald

@Composable
fun StoreDetailScreen(
    storeWithBranches: StoreWithBranches?,
    storeOffers: List<OfferWithDetails>,
    lang: AppLanguage,
    userLat: Double?,
    userLng: Double?,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onOpenOfferDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    if (storeWithBranches == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(str(lang, "المتجر غير موجود", "Store not found"))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onBack) { Text(str(lang, "رجوع", "Back")) }
                OutlinedButton(onClick = onGoHome) { Text(str(lang, "الرئيسية", "Home")) }
            }
        }
        return
    }

    val context = LocalContext.current
    val store = storeWithBranches.store

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("store_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
                }
                Text(
                    text = str(lang, store.nameAr, store.nameEn),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                if (store.isVerifiedBySale) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = VerifiedEmerald)
                }
                IconButton(onClick = onGoHome, modifier = Modifier.testTag("store_home_btn")) {
                    Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"))
                }
            }
        }

        item {
            OfferImage(
                imageKey = store.logoDrawableKey,
                customImageUri = store.customLogoUri,
                contentDescription = str(lang, store.nameAr, store.nameEn),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(MaterialTheme.shapes.large)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    storeWithBranches.plan?.let { plan ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = str(lang, plan.nameAr, plan.nameEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (store.isDemoData) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = str(lang, "متجر تجريبي", "Demo Store"),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = str(lang, store.descriptionAr, store.descriptionEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (UrlSecurityValidator.isSafeExternalUrl(store.websiteUrl)) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(store.websiteUrl)))
                            }
                        }
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(str(lang, "زيارة المتجر الإلكتروني", "Visit Online Store"))
                    }
                }
            }
        }

        item {
            Text(str(lang, "الفروع والعناوين", "Branches & Locations"), style = MaterialTheme.typography.titleMedium)
        }

        items(storeWithBranches.branches, key = { it.id }) { branch ->
            val dist = if (userLat != null && userLng != null) {
                GeoUtils.calculateDistanceKm(userLat, userLng, branch.lat, branch.lng)
            } else null
            val distText = GeoUtils.formatDistance(dist, lang == AppLanguage.AR)

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(str(lang, branch.branchNameAr, branch.branchNameEn), style = MaterialTheme.typography.titleSmall)
                        Text(str(lang, branch.addressAr, branch.addressEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (distText != null) {
                            Text(distText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    IconButton(onClick = {
                        val uri = Uri.parse("geo:${branch.lat},${branch.lng}?q=${branch.lat},${branch.lng}(${Uri.encode(str(lang, store.nameAr, store.nameEn))})")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    }) {
                        Icon(Icons.Outlined.Directions, contentDescription = str(lang, "روح للمحل", "Directions"))
                    }
                }
            }
        }

        item {
            Text(
                text = str(lang, "العروض السارية (${storeOffers.size})", "Active Offers (${storeOffers.size})"),
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(storeOffers, key = { it.offer.id }) { item ->
            OfferCard(
                item = item,
                lang = lang,
                onClick = { onOpenOfferDetail(item.offer.id) },
                onToggleFavorite = { onToggleFavorite(item.offer.id, item.isFavorite) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
