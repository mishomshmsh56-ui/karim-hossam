package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.SaleFirestoreRepository
import com.example.domain.OfferStatus
import com.example.domain.str
import com.example.ui.SaleViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.firebase.CloudSyncViewModel
import com.example.ui.firebase.CloudUiState
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MerchantDashboardScreen
import com.example.ui.screens.OfferDetailScreen
import com.example.ui.screens.OnboardingFlow
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.theme.SaleTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object SaleRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val FAVORITES = "favorites"
    const val ACCOUNT = "account"
    const val OFFER_DETAIL = "offer/{offerId}"
    const val STORE_DETAIL = "store/{storeId}"
    const val MERCHANT_DASHBOARD = "merchant_dashboard"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val CLOUD_AUTH = "cloud_auth"

    fun offerDetail(offerId: String) = "offer/$offerId"
    fun storeDetail(storeId: String) = "store/$storeId"
}

private data class BottomTab(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun SaleApp(viewModel: SaleViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val subcategories by viewModel.subcategories.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val merchants by viewModel.merchants.collectAsStateWithLifecycle()
    val storesWithBranches by viewModel.storesWithBranches.collectAsStateWithLifecycle()
    val branches by viewModel.branches.collectAsStateWithLifecycle()
    val allOffers by viewModel.allOffers.collectAsStateWithLifecycle()
    val activeOffers by viewModel.activeOffers.collectAsStateWithLifecycle()
    val nearbyOffers by viewModel.nearbyOffers.collectAsStateWithLifecycle()
    val latestOffers by viewModel.latestOffers.collectAsStateWithLifecycle()
    val endingSoonOffers by viewModel.endingSoonOffers.collectAsStateWithLifecycle()
    val promotedOffers by viewModel.promotedOffers.collectAsStateWithLifecycle()
    val favoriteOffers by viewModel.favoriteOffers.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val filteredDiscoverOffers by viewModel.filteredDiscoverOffers.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val subscriptionPayments by viewModel.subscriptionPayments.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val adminLogs by viewModel.adminLogs.collectAsStateWithLifecycle()
    val adminStaff by viewModel.adminStaff.collectAsStateWithLifecycle()
    val kpis by viewModel.platformKpis.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()

    var forceOnboarding by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(context)
        }
    }

    SaleTheme(language = prefs.language) {
        val lang = prefs.language
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiMessage) {
            uiMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearMessage()
            }
        }

        if (!prefs.onboardingCompleted || forceOnboarding) {
            OnboardingFlow(
                prefs = prefs,
                areas = areas,
                onLanguageChange = viewModel::setLanguage,
                onCreateAccount = viewModel::createShopperAccount,
                onContinueAsGuest = viewModel::continueAsGuest,
                onSelectGender = viewModel::setGender,
                onSelectArea = viewModel::selectManualArea,
                onGpsResolved = viewModel::resolveAndSaveGpsLocation,
                onFinish = {
                    forceOnboarding = false
                    viewModel.completeOnboarding()
                }
            )
            return@SaleTheme
        }

        val activeUid = currentUser?.uid
        val cloudViewModel: CloudSyncViewModel? = if (activeUid != null) {
            key(activeUid) {
                viewModel(
                    key = activeUid,
                    factory = viewModelFactory {
                        initializer {
                            CloudSyncViewModel(
                                userId = activeUid,
                                repository = SaleFirestoreRepository(context.applicationContext)
                            )
                        }
                    }
                )
            }
        } else {
            null
        }

        val cloudFavState = cloudViewModel?.favoritesState?.collectAsStateWithLifecycle()?.value
        val cloudOffersState = cloudViewModel?.myOffersState?.collectAsStateWithLifecycle()?.value
        val cloudReportsState = cloudViewModel?.myReportsState?.collectAsStateWithLifecycle()?.value
        val cloudSyncMessage = cloudViewModel?.syncStatusMessage?.collectAsStateWithLifecycle()?.value

        val cloudFavoritesCount = (cloudFavState as? CloudUiState.Success)?.data?.size ?: 0
        val cloudOffersCount = (cloudOffersState as? CloudUiState.Success)?.data?.size ?: 0
        val cloudReportsCount = (cloudReportsState as? CloudUiState.Success)?.data?.size ?: 0

        LaunchedEffect(cloudSyncMessage) {
            cloudSyncMessage?.let { msg ->
                if (msg == "synced") {
                    snackbarHostState.showSnackbar(str(lang, "تمت مزامنة البيانات مع Firebase بنجاح", "Synced with Firebase"))
                } else {
                    snackbarHostState.showSnackbar(str(lang, "تعذّرت المزامنة: $msg", "Sync failed: $msg"))
                }
                cloudViewModel?.clearSyncStatusMessage()
            }
        }

        fun toggleFavoriteWithSync(offerId: String, currentlyFav: Boolean) {
            viewModel.toggleFavorite(offerId, currentlyFav)
            val matched = allOffers.firstOrNull { it.offer.id == offerId }
            cloudViewModel?.syncFavoriteToggle(
                offerId = offerId,
                title = matched?.offer?.titleAr ?: offerId,
                storeName = matched?.store?.nameAr,
                addFavorite = !currentlyFav
            )
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val bottomTabs = remember {
            listOf(
                BottomTab(SaleRoutes.HOME, "الرئيسية", "Home", Icons.Filled.Home, Icons.Outlined.Home),
                BottomTab(SaleRoutes.DISCOVER, "اكتشف", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
                BottomTab(SaleRoutes.FAVORITES, "المفضلة", "Saved", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
                BottomTab(SaleRoutes.ACCOUNT, "حسابي", "Account", Icons.Filled.Person, Icons.Outlined.PersonOutline)
            )
        }

        val showMainNav = currentRoute in bottomTabs.map { it.route }

        fun navigateToTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun navigateToHome() {
            navigateToTab(SaleRoutes.HOME)
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showMainNav && !isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = str(lang, tab.labelAr, tab.labelEn)
                                        )
                                    },
                                    label = { Text(str(lang, tab.labelAr, tab.labelEn)) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showMainNav && isWideScreen) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = str(lang, tab.labelAr, tab.labelEn)
                                        )
                                    },
                                    label = { Text(str(lang, tab.labelAr, tab.labelEn)) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = SaleRoutes.HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            composable(SaleRoutes.HOME) {
                                HomeScreen(
                                    prefs = prefs,
                                    areas = areas,
                                    nearbyOffers = nearbyOffers,
                                    latestOffers = latestOffers,
                                    endingSoonOffers = endingSoonOffers,
                                    promotedOffers = promotedOffers,
                                    notifications = notifications,
                                    onSelectArea = viewModel::selectManualArea,
                                    onClearArea = viewModel::clearLocationPreference,
                                    onSelectGender = viewModel::setGender,
                                    onOpenDiscover = { categoryId ->
                                        viewModel.updateCategoryFilter(categoryId)
                                        navigateToTab(SaleRoutes.DISCOVER)
                                    },
                                    onOpenOfferDetail = { offerId ->
                                        navController.navigate(SaleRoutes.offerDetail(offerId))
                                    },
                                    onToggleFavorite = ::toggleFavoriteWithSync,
                                    onMarkNotificationsRead = viewModel::markNotificationsRead,
                                    onClearHomeSelections = viewModel::clearHomeSelections,
                                    onBackToWelcome = { forceOnboarding = true },
                                    onOpenSellerDashboard = { navController.navigate(SaleRoutes.MERCHANT_DASHBOARD) }
                                )
                            }

                            composable(SaleRoutes.DISCOVER) {
                                DiscoverScreen(
                                    lang = lang,
                                    filterState = filterState,
                                    filteredOffers = filteredDiscoverOffers,
                                    areas = areas,
                                    subcategories = subcategories,
                                    storesWithBranches = storesWithBranches,
                                    userLat = prefs.userLat,
                                    userLng = prefs.userLng,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onCategoryChange = viewModel::updateCategoryFilter,
                                    onSubcategoryChange = viewModel::updateSubcategoryFilter,
                                    onAreaChange = viewModel::updateAreaFilter,
                                    onGenderChange = viewModel::updateGenderFilter,
                                    onChannelChange = viewModel::updateChannelFilter,
                                    onMinDiscountChange = viewModel::updateMinDiscountFilter,
                                    onMaxPriceChange = viewModel::updateMaxPriceFilter,
                                    onSizeChange = viewModel::updateSizeFilter,
                                    onColorChange = viewModel::updateColorFilter,
                                    onSortChange = viewModel::updateSortOption,
                                    onResetFilters = viewModel::resetDiscoverFilters,
                                    onOpenOfferDetail = { offerId ->
                                        navController.navigate(SaleRoutes.offerDetail(offerId))
                                    },
                                    onOpenStoreDetail = { storeId ->
                                        navController.navigate(SaleRoutes.storeDetail(storeId))
                                    },
                                    onToggleFavorite = ::toggleFavoriteWithSync,
                                    onBackToHome = ::navigateToHome
                                )
                            }

                            composable(SaleRoutes.FAVORITES) {
                                FavoritesScreen(
                                    lang = lang,
                                    favoriteOffers = favoriteOffers,
                                    onOpenOfferDetail = { offerId ->
                                        navController.navigate(SaleRoutes.offerDetail(offerId))
                                    },
                                    onToggleFavorite = ::toggleFavoriteWithSync,
                                    onExploreDeals = { navigateToTab(SaleRoutes.DISCOVER) },
                                    onBackToHome = ::navigateToHome
                                )
                            }

                            composable(SaleRoutes.ACCOUNT) {
                                AccountScreen(
                                    prefs = prefs,
                                    onLanguageChange = viewModel::setLanguage,
                                    onSaveProfile = { name, username, address, work, phone, birthDate, gender, email, role ->
                                        viewModel.updateShopperProfile(name, username, address, work, phone, birthDate, gender, email, role)
                                        cloudViewModel?.syncProfileFromPreferences(
                                            prefs.copy(
                                                shopperName = name,
                                                shopperUsername = username,
                                                shopperAddress = address,
                                                shopperWork = work,
                                                shopperPhone = phone,
                                                shopperBirthDate = birthDate,
                                                shopperGender = gender,
                                                shopperEmail = email,
                                                accountRole = role
                                            ),
                                            fallbackEmail = currentUser?.email
                                        )
                                    },
                                    onSavePassword = viewModel::updateShopperPassword,
                                    onToggleMarketingConsent = viewModel::setMarketingConsent,
                                    onClearLocation = viewModel::clearLocationPreference,
                                    onDeleteAllData = {
                                        cloudViewModel?.deleteCloudAccountData()
                                        viewModel.deleteAccountAndAllUserData()
                                    },
                                    onRestartOnboarding = { forceOnboarding = true },
                                    onOpenMerchantDashboard = { navController.navigate(SaleRoutes.MERCHANT_DASHBOARD) },
                                    onOpenAdminDashboard = { navController.navigate(SaleRoutes.ADMIN_DASHBOARD) },
                                    onBackToHome = ::navigateToHome,
                                    cloudUserEmail = currentUser?.email,
                                    cloudFavoritesCount = cloudFavoritesCount,
                                    cloudOffersCount = cloudOffersCount,
                                    cloudReportsCount = cloudReportsCount,
                                    onOpenCloudAuth = { navController.navigate(SaleRoutes.CLOUD_AUTH) },
                                    onSyncNow = {
                                        cloudViewModel?.syncProfileFromPreferences(prefs, currentUser?.email)
                                    },
                                    onSignOutCloud = {
                                        coroutineScope.launch {
                                            GoogleAuthHelper.signOut(context)
                                        }
                                    }
                                )
                            }

                            composable(
                                route = SaleRoutes.OFFER_DETAIL,
                                arguments = listOf(navArgument("offerId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val offerId = backStackEntry.arguments?.getString("offerId") ?: ""
                                val item = allOffers.firstOrNull { it.offer.id == offerId }
                                OfferDetailScreen(
                                    item = item,
                                    lang = lang,
                                    onBack = { navController.popBackStack() },
                                    onGoHome = ::navigateToHome,
                                    onOpenStore = { storeId -> navController.navigate(SaleRoutes.storeDetail(storeId)) },
                                    onToggleFavorite = ::toggleFavoriteWithSync,
                                    onOfferViewed = viewModel::recordOfferView,
                                    onDirectionClick = viewModel::recordDirectionClick,
                                    onOnlineLinkClick = viewModel::recordOnlineLinkClick,
                                    onSubmitReport = { reportedItem, reasonId, details ->
                                        viewModel.submitReport(reportedItem, reasonId, details)
                                        cloudViewModel?.syncReport(
                                            offerId = reportedItem.offer.id,
                                            offerTitle = reportedItem.offer.titleAr,
                                            storeName = reportedItem.store.nameAr,
                                            reasonId = reasonId,
                                            details = details
                                        )
                                    }
                                )
                            }

                            composable(
                                route = SaleRoutes.STORE_DETAIL,
                                arguments = listOf(navArgument("storeId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val storeId = backStackEntry.arguments?.getString("storeId") ?: ""
                                val swb = storesWithBranches.firstOrNull { it.store.id == storeId }
                                val storeOffers = activeOffers.filter { it.store.id == storeId }
                                StoreDetailScreen(
                                    storeWithBranches = swb,
                                    storeOffers = storeOffers,
                                    lang = lang,
                                    userLat = prefs.userLat,
                                    userLng = prefs.userLng,
                                    onBack = { navController.popBackStack() },
                                    onGoHome = ::navigateToHome,
                                    onOpenOfferDetail = { offerId -> navController.navigate(SaleRoutes.offerDetail(offerId)) },
                                    onToggleFavorite = ::toggleFavoriteWithSync
                                )
                            }

                            composable(SaleRoutes.MERCHANT_DASHBOARD) {
                                MerchantDashboardScreen(
                                    lang = lang,
                                    activeMerchantId = prefs.activeMerchantId,
                                    merchants = merchants,
                                    stores = storesWithBranches.map { it.store },
                                    branches = branches,
                                    allOffers = allOffers,
                                    plans = plans,
                                    areas = areas,
                                    subcategories = subcategories,
                                    payments = subscriptionPayments,
                                    onBack = { navController.popBackStack() },
                                    onGoHome = ::navigateToHome,
                                    onSwitchMerchant = viewModel::switchActiveMerchant,
                                    onRegisterMerchant = viewModel::registerMerchant,
                                    onAddBranch = viewModel::addMerchantBranch,
                                    onSaveOffer = { merchant, storeId, existingOffer, titleAr, mainCategoryId, subcategoryId, targetGender, minAgeMonths, maxAgeMonths, offerTypeId, promoBadgeAr, originalPriceEgp, currentPriceEgp, couponCode, sizesCsv, colorsCsv, termsAr, channel, externalBuyUrl, branchIdsCsv, durationDays, customImageUri ->
                                        val storeName = storesWithBranches.firstOrNull { it.store.id == storeId }?.store?.nameAr ?: merchant.businessName
                                        viewModel.createOrUpdateMerchantOffer(
                                            merchant, storeId, existingOffer, titleAr, mainCategoryId, subcategoryId,
                                            targetGender, minAgeMonths, maxAgeMonths, offerTypeId, promoBadgeAr,
                                            originalPriceEgp, currentPriceEgp, couponCode, sizesCsv, colorsCsv,
                                            termsAr, channel, externalBuyUrl, branchIdsCsv, durationDays, customImageUri,
                                            onOfferSaved = { savedOffer ->
                                                cloudViewModel?.syncStoreOffer(savedOffer, storeName)
                                            }
                                        )
                                    },
                                    onTogglePauseOffer = { offer ->
                                        val willPause = offer.status != OfferStatus.PAUSED.id
                                        viewModel.toggleOfferPause(offer)
                                        cloudViewModel?.syncOfferPause(offer.id, willPause)
                                    },
                                    onSubmitUpgradePayment = viewModel::submitUpgradePayment
                                )
                            }

                            composable(SaleRoutes.ADMIN_DASHBOARD) {
                                AdminDashboardScreen(
                                    lang = lang,
                                    kpis = kpis,
                                    merchants = merchants,
                                    stores = storesWithBranches.map { it.store },
                                    allOffers = allOffers,
                                    plans = plans,
                                    payments = subscriptionPayments,
                                    subcategories = subcategories,
                                    areas = areas,
                                    reports = reports,
                                    adminStaff = adminStaff,
                                    adminLogs = adminLogs,
                                    onBack = { navController.popBackStack() },
                                    onGoHome = ::navigateToHome,
                                    onReviewMerchant = viewModel::adminReviewMerchant,
                                    onReviewOffer = viewModel::adminReviewOffer,
                                    onTogglePromoted = viewModel::adminTogglePromoted,
                                    onUpdatePlanLimits = viewModel::adminUpdatePlanLimits,
                                    onProcessPayment = viewModel::adminProcessPayment,
                                    onAddSubcategory = viewModel::adminAddSubcategory,
                                    onAddArea = viewModel::adminAddArea,
                                    onResolveReport = viewModel::adminResolveReport,
                                    onSendNotification = viewModel::adminSendNotification,
                                    onAddStaff = viewModel::adminAddStaff
                                )
                            }

                            composable(SaleRoutes.CLOUD_AUTH) {
                                AuthScreen(
                                    lang = lang,
                                    onSignedIn = {
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
