package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.AreaEntity
import com.example.data.local.BranchEntity
import com.example.data.local.OfferWithDetails
import com.example.data.local.StoreWithBranches
import com.example.data.local.SubcategoryEntity
import com.example.domain.AppLanguage
import com.example.domain.GeoUtils
import com.example.domain.MainCategory
import com.example.domain.OfferChannel
import com.example.domain.SortOption
import com.example.domain.TargetGender
import com.example.domain.str
import com.example.ui.DiscoverFilterState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfferCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    lang: AppLanguage,
    filterState: DiscoverFilterState,
    filteredOffers: List<OfferWithDetails>,
    areas: List<AreaEntity>,
    subcategories: List<SubcategoryEntity>,
    storesWithBranches: List<StoreWithBranches>,
    userLat: Double?,
    userLng: Double?,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onSubcategoryChange: (String?) -> Unit,
    onAreaChange: (String?) -> Unit,
    onGenderChange: (TargetGender?) -> Unit,
    onChannelChange: (OfferChannel?) -> Unit,
    onMinDiscountChange: (Int) -> Unit,
    onMaxPriceChange: (Double?) -> Unit,
    onSizeChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onOpenOfferDetail: (String) -> Unit,
    onOpenStoreDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMapMode by remember { mutableStateOf(false) }
    var showFiltersSheet by remember { mutableStateOf(false) }

    val activeSubcategories = remember(subcategories, filterState.categoryId) {
        if (filterState.categoryId == null) emptyList()
        else subcategories.filter { it.mainCategoryId == filterState.categoryId && it.isActive }
    }
    val selectedCategory = remember(filterState.categoryId) {
        filterState.categoryId?.let { id -> MainCategory.entries.firstOrNull { it.id == id } }
    }
    val selectedSubcategory = remember(subcategories, filterState.subcategoryId) {
        filterState.subcategoryId?.let { id -> subcategories.firstOrNull { it.id == id } }
    }
    val hasActiveFilters = filterState.categoryId != null ||
        filterState.subcategoryId != null ||
        filterState.query.isNotBlank() ||
        filterState.areaId != null ||
        filterState.gender != null ||
        filterState.channel != null ||
        filterState.minDiscountPercent > 0 ||
        filterState.maxPriceEgp != null ||
        filterState.sizeQuery.isNotBlank() ||
        filterState.colorQuery.isNotBlank() ||
        filterState.sortOption != SortOption.RELEVANCE

    fun handleStepBack() {
        when {
            showMapMode -> showMapMode = false
            filterState.subcategoryId != null -> onSubcategoryChange(null)
            hasActiveFilters -> onResetFilters()
            else -> onBackToHome()
        }
    }

    BackHandler(enabled = true) {
        handleStepBack()
    }

    val headerTitle = when {
        showMapMode -> str(lang, "خريطة المحلات", "Stores Map")
        selectedSubcategory != null -> str(lang, selectedSubcategory.nameAr, selectedSubcategory.nameEn)
        selectedCategory != null -> "${selectedCategory.labelEn} — ${selectedCategory.labelAr}"
        else -> str(lang, "اكتشف العروض", "Discover Deals")
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Bar: Step Back + Active Section Title + Reset + 1-Tap Home
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = ::handleStepBack,
                modifier = Modifier.testTag("discover_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = str(lang, "رجوع", "Back")
                )
            }
            Text(
                text = headerTitle,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (hasActiveFilters) {
                TextButton(
                    onClick = onResetFilters,
                    modifier = Modifier.testTag("discover_clear_selection_btn")
                ) {
                    Text(str(lang, "مسح الكل", "Reset"))
                }
            }
            TextButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("discover_home_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = str(lang, "الرئيسية", "Home"),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(4.dp))
                Text(str(lang, "الرئيسية", "Home"))
            }
        }

        // Search Bar + Map/List Segmented Switch
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(str(lang, "ابحث بالمنتج، المحل، المنطقة...", "Search product, store, area...")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filterState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = str(lang, "مسح", "Clear"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("discover_search_input")
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(54.dp)
                ) {
                    IconButton(
                        onClick = { showFiltersSheet = true },
                        modifier = Modifier.testTag("discover_filters_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = str(lang, "فلاتر البحث", "Search filters")
                        )
                    }
                }
            }

            // List vs Map toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !showMapMode,
                    onClick = { showMapMode = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Outlined.FormatListBulleted, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text(str(lang, "قائمة العروض (${filteredOffers.size})", "Deals List (${filteredOffers.size})"))
                }
                SegmentedButton(
                    selected = showMapMode,
                    onClick = { showMapMode = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("discover_map_tab")
                ) {
                    Text(str(lang, "خريطة المحلات", "Stores Map"))
                }
            }

            // Quick Category Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterState.categoryId == null,
                        onClick = { onCategoryChange(null) },
                        label = { Text(str(lang, "كل الأقسام", "All Categories")) }
                    )
                }
                items(MainCategory.entries) { cat ->
                    FilterChip(
                        selected = filterState.categoryId == cat.id,
                        onClick = { onCategoryChange(cat.id) },
                        label = { Text(str(lang, cat.labelAr, cat.labelEn)) }
                    )
                }
            }

            if (activeSubcategories.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterState.subcategoryId == null,
                            onClick = { onSubcategoryChange(null) },
                            label = { Text(str(lang, "الكل", "All")) }
                        )
                    }
                    items(activeSubcategories, key = { it.id }) { sub ->
                        FilterChip(
                            selected = filterState.subcategoryId == sub.id,
                            onClick = { onSubcategoryChange(sub.id) },
                            label = { Text(str(lang, sub.nameAr, sub.nameEn)) }
                        )
                    }
                }
            }
        }

        if (showMapMode) {
            CairoInteractiveStoreMap(
                lang = lang,
                areas = areas,
                storesWithBranches = storesWithBranches,
                userLat = userLat,
                userLng = userLng,
                selectedAreaId = filterState.areaId,
                onOpenStore = onOpenStoreDetail,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            if (filteredOffers.isEmpty()) {
                EmptyStateView(
                    title = str(lang, "مفيش عروض مطابقة لبحثك دلوقتي", "No matching deals found"),
                    subtitle = str(lang, "جرب مسح بعض الفلاتر أو البحث في منطقة أخرى.", "Try clearing some filters or picking another district."),
                    icon = Icons.Outlined.SearchOff,
                    actionLabel = str(lang, "إعادة ضبط الفلاتر", "Reset Filters"),
                    onAction = onResetFilters,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredOffers, key = { it.offer.id }) { item ->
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
        }
    }

    if (showFiltersSheet) {
        DiscoverFiltersModal(
            lang = lang,
            state = filterState,
            areas = areas,
            onAreaChange = onAreaChange,
            onGenderChange = onGenderChange,
            onChannelChange = onChannelChange,
            onMinDiscountChange = onMinDiscountChange,
            onMaxPriceChange = onMaxPriceChange,
            onSizeChange = onSizeChange,
            onColorChange = onColorChange,
            onSortChange = onSortChange,
            onReset = {
                onResetFilters()
                showFiltersSheet = false
            },
            onDismiss = { showFiltersSheet = false }
        )
    }
}

@Composable
fun CairoInteractiveStoreMap(
    lang: AppLanguage,
    areas: List<AreaEntity>,
    storesWithBranches: List<StoreWithBranches>,
    userLat: Double?,
    userLng: Double?,
    selectedAreaId: String?,
    onOpenStore: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Only show stores with active offers
    val activeBranchPairs = remember(storesWithBranches, selectedAreaId) {
        storesWithBranches
            .filter { it.activeOffersCount > 0 }
            .flatMap { swb ->
                swb.branches
                    .filter { selectedAreaId == null || it.areaId == selectedAreaId }
                    .map { branch -> swb to branch }
            }
    }

    var selectedPair by remember(activeBranchPairs) {
        mutableStateOf(activeBranchPairs.firstOrNull())
    }

    // Geographic bounds for Cairo launch districts
    val minLat = 29.935
    val maxLat = 30.115
    val minLng = 31.225
    val maxLng = 31.525

    Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()

            fun projectLatLng(lat: Double, lng: Double): Offset {
                val nx = ((lng - minLng) / (maxLng - minLng)).coerceIn(0.08, 0.92)
                val ny = (1.0 - ((lat - minLat) / (maxLat - minLat))).coerceIn(0.10, 0.88)
                return Offset((nx * widthPx).toFloat(), (ny * heightPx).toFloat())
            }

            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            val riverColor = Color(0xFF93C5FD).copy(alpha = 0.45f)

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Nile river stylized curve on West side of Cairo
                drawLine(
                    color = riverColor,
                    start = Offset(size.width * 0.12f, size.height),
                    end = Offset(size.width * 0.16f, 0f),
                    strokeWidth = 22f
                )
                // Clean Cairo grid lines
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                for (i in 1..4) {
                    val y = size.height * (i / 5f)
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f, pathEffect = dash)
                    val x = size.width * (i / 5f)
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f, pathEffect = dash)
                }
            }

            // District labels
            areas.forEach { area ->
                val pos = projectLatLng(area.centerLat, area.centerLng)
                Text(
                    text = str(lang, area.nameAr, area.nameEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.offset {
                        IntOffset((pos.x - 45).roundToInt(), (pos.y + 22).roundToInt())
                    }
                )
            }

            // User location dot if available
            if (userLat != null && userLng != null) {
                val uPos = projectLatLng(userLat, userLng)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((uPos.x - 10).roundToInt(), (uPos.y - 10).roundToInt()) }
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB))
                )
            }

            // Store branch pins
            activeBranchPairs.forEach { (swb, branch) ->
                val pos = projectLatLng(branch.lat, branch.lng)
                val isSelected = selectedPair?.second?.id == branch.id
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .offset { IntOffset((pos.x - 42).roundToInt(), (pos.y - 24).roundToInt()) }
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedPair = swb to branch }
                        .testTag("map_pin_${branch.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${swb.activeOffersCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Selected store preview card -> opens Store Page -> offers
        selectedPair?.let { (swb, branch) ->
            val dist = if (userLat != null && userLng != null) {
                GeoUtils.calculateDistanceKm(userLat, userLng, branch.lat, branch.lng)
            } else null
            val distLabel = GeoUtils.formatDistance(dist, lang == AppLanguage.AR)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenStore(swb.store.id) }
                    .testTag("map_selected_store_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = str(lang, swb.store.nameAr, swb.store.nameEn),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${str(lang, branch.branchNameAr, branch.branchNameEn)} • ${str(lang, branch.addressAr, branch.addressEn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = listOfNotNull(
                                str(lang, "${swb.activeOffersCount} عروض سارية", "${swb.activeOffersCount} active deals"),
                                distLabel
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = str(lang, "فتح المحل", "Open store"))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DiscoverFiltersModal(
    lang: AppLanguage,
    state: DiscoverFilterState,
    areas: List<AreaEntity>,
    onAreaChange: (String?) -> Unit,
    onGenderChange: (TargetGender?) -> Unit,
    onChannelChange: (OfferChannel?) -> Unit,
    onMinDiscountChange: (Int) -> Unit,
    onMaxPriceChange: (Double?) -> Unit,
    onSizeChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var priceText by remember(state.maxPriceEgp) { mutableStateOf(state.maxPriceEgp?.toInt()?.toString() ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(str(lang, "فلاتر البحث والترتيب", "Search Filters & Sort"), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onReset) {
                    Text(str(lang, "إعادة ضبط", "Reset"))
                }
            }

            // Sort
            Text(str(lang, "ترتيب حسب", "Sort By"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SortOption.entries.forEach { sort ->
                    FilterChip(
                        selected = state.sortOption == sort,
                        onClick = { onSortChange(sort) },
                        label = { Text(str(lang, sort.labelAr, sort.labelEn)) }
                    )
                }
            }

            // Area
            Text(str(lang, "المنطقة", "Area"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = state.areaId == null,
                    onClick = { onAreaChange(null) },
                    label = { Text(str(lang, "كل المناطق", "All Areas")) }
                )
                areas.forEach { area ->
                    FilterChip(
                        selected = state.areaId == area.id,
                        onClick = { onAreaChange(area.id) },
                        label = { Text(str(lang, area.nameAr, area.nameEn)) }
                    )
                }
            }

            // Gender
            Text(str(lang, "القسم", "Gender"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null, TargetGender.MALE, TargetGender.FEMALE).forEach { g ->
                    FilterChip(
                        selected = state.gender == g,
                        onClick = { onGenderChange(g) },
                        label = { Text(g?.let { str(lang, it.labelAr, it.labelEn) } ?: str(lang, "الكل", "All")) }
                    )
                }
            }

            // Channel
            Text(str(lang, "قناة الشراء", "Channel"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.channel == null,
                    onClick = { onChannelChange(null) },
                    label = { Text(str(lang, "الكل", "All")) }
                )
                listOf(OfferChannel.IN_STORE, OfferChannel.ONLINE).forEach { ch ->
                    FilterChip(
                        selected = state.channel == ch,
                        onClick = { onChannelChange(ch) },
                        label = { Text(str(lang, ch.labelAr, ch.labelEn)) }
                    )
                }
            }

            // Min Discount
            Text(str(lang, "نسبة الخصم الدنيا", "Minimum Discount"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 15, 25, 35, 50).forEach { pct ->
                    FilterChip(
                        selected = state.minDiscountPercent == pct,
                        onClick = { onMinDiscountChange(pct) },
                        label = { Text(if (pct == 0) str(lang, "الكل", "Any") else "$pct%+") }
                    )
                }
            }

            // Max Price, Size, Color
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { txt ->
                        priceText = txt.filter { it.isDigit() }
                        onMaxPriceChange(priceText.toDoubleOrNull())
                    },
                    label = { Text(str(lang, "أقصى سعر (ج.م)", "Max EGP")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.sizeQuery,
                    onValueChange = onSizeChange,
                    label = { Text(str(lang, "المقاس", "Size")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.colorQuery,
                    onValueChange = onColorChange,
                    label = { Text(str(lang, "اللون", "Color")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(str(lang, "تطبيق الفلاتر", "Apply Filters"))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
