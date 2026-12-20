package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.OfferWithDetails
import com.example.data.preferences.ShopperPreferences
import com.example.domain.AccountRole
import com.example.domain.AppLanguage
import com.example.domain.OfferStatus
import com.example.domain.TargetGender
import com.example.domain.str
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfferCard

@Composable
fun FavoritesScreen(
    lang: AppLanguage,
    favoriteOffers: List<OfferWithDetails>,
    onOpenOfferDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onExploreDeals: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)
    val now = System.currentTimeMillis()
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("favorites_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
            }
            Text(
                text = str(lang, "المفضلة", "Saved Deals"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("favorites_home_btn")
            ) {
                Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"), modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(str(lang, "الرئيسية", "Home"))
            }
        }

        if (favoriteOffers.isEmpty()) {
            EmptyStateView(
                title = str(lang, "مفيش عروض محفوظة لسه", "No saved deals yet"),
                subtitle = str(lang, "احفظ أي عرض يعجبك للرجوع له بسرعة ومقارنة الأسعار قبل الشراء.", "Save any deal you like to compare before buying."),
                icon = Icons.Outlined.FavoriteBorder,
                actionLabel = str(lang, "تصفح العروض", "Explore Deals"),
                onAction = onExploreDeals,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(favoriteOffers, key = { it.offer.id }) { item ->
                    val expired = item.offer.endMillis <= now || item.offer.status != OfferStatus.PUBLISHED.id
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (expired) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = str(lang, "انتهت صلاحية هذا العرض المحفوظ", "This saved deal has expired"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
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
}

@Composable
fun AccountScreen(
    prefs: ShopperPreferences,
    onLanguageChange: (AppLanguage) -> Unit,
    onSaveProfile: (String, String, String, String, String, String, String, String, AccountRole) -> Unit,
    onSavePassword: (String) -> Unit,
    onToggleMarketingConsent: (Boolean) -> Unit,
    onClearLocation: () -> Unit,
    onDeleteAllData: () -> Unit,
    onRestartOnboarding: () -> Unit,
    onOpenMerchantDashboard: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onBackToHome: () -> Unit,
    cloudUserEmail: String? = null,
    cloudFavoritesCount: Int = 0,
    cloudOffersCount: Int = 0,
    cloudReportsCount: Int = 0,
    onOpenCloudAuth: () -> Unit = {},
    onSyncNow: () -> Unit = {},
    onSignOutCloud: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)
    val lang = prefs.language
    var nameInput by remember(prefs.shopperName) { mutableStateOf(prefs.shopperName) }
    var usernameInput by remember(prefs.shopperUsername) { mutableStateOf(prefs.shopperUsername) }
    var addressInput by remember(prefs.shopperAddress) { mutableStateOf(prefs.shopperAddress) }
    var workInput by remember(prefs.shopperWork) { mutableStateOf(prefs.shopperWork) }
    var phoneInput by remember(prefs.shopperPhone) { mutableStateOf(prefs.shopperPhone) }
    var birthDateInput by remember(prefs.shopperBirthDate) { mutableStateOf(prefs.shopperBirthDate) }
    var genderInput by remember(prefs.shopperGender) {
        mutableStateOf(prefs.shopperGender.ifBlank { TargetGender.MALE.name })
    }
    var emailInput by remember(prefs.shopperEmail) { mutableStateOf(prefs.shopperEmail) }
    var roleInput by remember(prefs.accountRole) { mutableStateOf(prefs.accountRole) }
    var confirmDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("account_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = str(lang, "رجوع", "Back"))
            }
            Text(
                text = str(lang, "حسابي والإعدادات", "Account & Portals"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onBackToHome,
                modifier = Modifier.testTag("account_home_btn")
            ) {
                Icon(Icons.Outlined.Home, contentDescription = str(lang, "الرئيسية", "Home"), modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(str(lang, "الرئيسية", "Home"))
            }
        }

        // Portals Section: Merchant Dashboard & SALE Admin Dashboard
        Text(
            text = str(lang, "لوحات الأعمال والإدارة", "Business & Operations Portals"),
            style = MaterialTheme.typography.titleMedium
        )

        PortalActionCard(
            title = if (prefs.accountRole == AccountRole.SELLER) {
                str(lang, "لوحة صاحب المتجر — ارفع صور منتجاتك وأسعارها", "Store Owner Dashboard — Upload Products & Prices")
            } else {
                str(lang, "لوحة تحكم صاحب المتجر / التاجر", "Store Owner / Merchant Dashboard")
            },
            subtitle = str(
                lang,
                "رفع صور المنتجات، كتابة السعر، إضافة الفروع والعروض، باقات Free / 300 / 500 ج.م، والإحصائيات",
                "Upload product photos, set prices, manage branches & deals, Free / 300 / 500 EGP plans"
            ),
            icon = Icons.Outlined.Storefront,
            onClick = onOpenMerchantDashboard,
            modifier = Modifier.testTag("open_merchant_dashboard_btn")
        )

        PortalActionCard(
            title = str(lang, "لوحة إدارة SALE (Admin Dashboard)", "SALE Admin Dashboard"),
            subtitle = str(lang, "مراجعة التجار والعروض، إدارة الفئات والمناطق، الاشتراكات، البلاغات، والتقارير", "Verify merchants & offers, manage categories/areas, plans, reports & KPIs"),
            icon = Icons.Outlined.AdminPanelSettings,
            onClick = onOpenAdminDashboard,
            modifier = Modifier.testTag("open_admin_dashboard_btn")
        )

        // Firebase Cloud Firestore Sync Card
        CloudSyncStatusCard(
            lang = lang,
            userEmail = cloudUserEmail,
            favoritesCount = cloudFavoritesCount,
            offersCount = cloudOffersCount,
            reportsCount = cloudReportsCount,
            onSignInClick = onOpenCloudAuth,
            onSyncNowClick = onSyncNow,
            onSignOutClick = onSignOutCloud
        )

        // Language & Onboarding
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Language, contentDescription = null)
                        Text(str(lang, "لغة التطبيق (RTL / LTR)", "App Language"), style = MaterialTheme.typography.titleSmall)
                    }
                    OutlinedButton(onClick = {
                        onLanguageChange(if (lang == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR)
                    }) {
                        Text(if (lang == AppLanguage.AR) "Switch to English" else "التبديل للعربية")
                    }
                }

                OutlinedButton(
                    onClick = onRestartOnboarding,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(str(lang, "تعديل تفضيلات القسم والمنطقة", "Update Gender & Area Setup"))
                }
            }
        }

        // Shopper Account Details
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = null)
                    Text(
                        text = if (prefs.isGuestMode || prefs.shopperName.isBlank()) {
                            str(lang, "وضع الزائر — إنشاء حساب", "Guest Mode — Create Account")
                        } else {
                            str(lang, "بيانات حسابي", "My Account Profile")
                        },
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                if (prefs.isGuestMode || prefs.shopperName.isBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = str(
                                lang,
                                "أنت تتصفح كزائر حاليًا. يمكنك إكمال بياناتك أدناه لإنشاء حسابك في أي وقت.",
                                "You are currently browsing as a guest. Fill in your details below anytime to create an account."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(str(lang, "الاسم", "Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it.filterNot { ch -> ch.isWhitespace() } },
                    label = { Text(str(lang, "اسم المستخدم (User Name)", "Username")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_username_input")
                )
                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    label = { Text(str(lang, "العنوان", "Address")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = workInput,
                    onValueChange = { workInput = it },
                    label = { Text(str(lang, "العمل", "Work / Occupation")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text(str(lang, "رقم التليفون", "Phone Number")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = birthDateInput,
                    onValueChange = { birthDateInput = it },
                    label = { Text(str(lang, "تاريخ الميلاد", "Birth Date")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = genderInput == TargetGender.MALE.name,
                        onClick = { genderInput = TargetGender.MALE.name },
                        label = { Text(str(lang, "ذكر", "Male")) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = genderInput == TargetGender.FEMALE.name,
                        onClick = { genderInput = TargetGender.FEMALE.name },
                        label = { Text(str(lang, "أنثى", "Female")) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = str(lang, "نوع الحساب (مشتري / صاحب متجر)", "Account Type"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = roleInput == AccountRole.BUYER,
                        onClick = { roleInput = AccountRole.BUYER },
                        label = { Text(str(lang, "مشتري (Buyer)", "Buyer")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("account_role_buyer")
                    )
                    FilterChip(
                        selected = roleInput == AccountRole.SELLER,
                        onClick = { roleInput = AccountRole.SELLER },
                        label = { Text(str(lang, "صاحب متجر", "Store Owner")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("account_role_seller")
                    )
                }
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text(str(lang, "البريد الإلكتروني", "Email")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveProfile(
                            nameInput,
                            usernameInput,
                            addressInput,
                            workInput,
                            phoneInput,
                            birthDateInput,
                            genderInput,
                            emailInput,
                            roleInput
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(str(lang, "حفظ بيانات الحساب", "Save Account Details"))
                }

                OutlinedButton(
                    onClick = { showPasswordDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_password_btn")
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        if (prefs.hasPassword) {
                            str(lang, "تغيير كلمة المرور", "Change Password")
                        } else {
                            str(lang, "تعيين كلمة مرور", "Set Password")
                        }
                    )
                }
            }
        }

        // Privacy & Consent Controls (Section 15 Compliance)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(str(lang, "الخصوصية وحماية البيانات", "Privacy & Data Controls"), style = MaterialTheme.typography.titleSmall)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                        Column {
                            Text(str(lang, "موافقة الإشعارات التسويقية", "Marketing Notifications Consent"), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                str(lang, "لا نستخدم بياناتك للإعلانات بدون موافقتك الصريحة.", "Your data is never used for ads without explicit opt-in."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = prefs.marketingNotificationsConsent,
                        onCheckedChange = onToggleMarketingConsent
                    )
                }

                OutlinedButton(
                    onClick = onClearLocation,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.LocationOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(str(lang, "حذف تفضيل المنطقة والموقع", "Delete Saved Location Preference"))
                }

                OutlinedButton(
                    onClick = { confirmDeleteDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(str(lang, "طلب حذف الحساب والبيانات", "Delete Account & Saved Data"))
                }
            }
        }
    }

    if (showPasswordDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var showNew by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = {
                Text(
                    if (prefs.hasPassword) {
                        str(lang, "تغيير كلمة المرور", "Change Password")
                    } else {
                        str(lang, "تعيين كلمة مرور", "Set Password")
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it; dialogError = null },
                        label = { Text(str(lang, "كلمة المرور الجديدة", "New Password")) },
                        trailingIcon = {
                            IconButton(onClick = { showNew = !showNew }) {
                                Icon(
                                    imageVector = if (showNew) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = str(lang, "إظهار أو إخفاء كلمة المرور", "Toggle password visibility")
                                )
                            }
                        },
                        visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it; dialogError = null },
                        label = { Text(str(lang, "تأكيد كلمة المرور", "Confirm Password")) },
                        visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Text(
                            text = dialogError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            newPass.length < 6 -> dialogError = str(lang, "كلمة المرور يجب أن تكون 6 أحرف على الأقل", "At least 6 characters required")
                            newPass != confirmPass -> dialogError = str(lang, "كلمتا المرور غير متطابقتين", "Passwords do not match")
                            else -> {
                                onSavePassword(newPass)
                                showPasswordDialog = false
                            }
                        }
                    }
                ) {
                    Text(str(lang, "حفظ", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text(str(lang, "إلغاء", "Cancel"))
                }
            }
        )
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text(str(lang, "حذف البيانات؟", "Delete All Data?")) },
            text = { Text(str(lang, "سيتم مسح بيانات حسابك الاختيارية والمفضلة وتفضيلات الموقع من الجهاز.", "This clears your optional profile, saved favorites, and location preferences.")) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        confirmDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(str(lang, "حذف نهائي", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteDialog = false }) { Text(str(lang, "إلغاء", "Cancel")) }
            }
        )
    }
}

@Composable
private fun PortalActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun CloudSyncStatusCard(
    lang: AppLanguage,
    userEmail: String?,
    favoritesCount: Int,
    offersCount: Int,
    reportsCount: Int,
    onSignInClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (userEmail != null) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = if (userEmail != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str(lang, "قاعدة البيانات السحابية (Firebase)", "Cloud Database (Firebase)"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = if (userEmail != null) {
                            str(lang, "متصل بحساب: $userEmail", "Connected: $userEmail")
                        } else {
                            str(
                                lang,
                                "سجّل الدخول بحساب Google لمزامنة ملفك، المفضلة، ومنتجاتك",
                                "Sign in with Google to sync your profile, favorites & uploads"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (userEmail != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = str(lang, "المفضلة: $favoritesCount", "Saved: $favoritesCount"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = str(lang, "عروضي: $offersCount", "My Offers: $offersCount"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = str(lang, "البلاغات: $reportsCount", "Reports: $reportsCount"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSyncNowClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cloud_sync_now_btn")
                    ) {
                        Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(str(lang, "مزامنة الآن", "Sync Now"))
                    }
                    OutlinedButton(
                        onClick = onSignOutClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cloud_sign_out_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(str(lang, "خروج", "Sign Out"))
                    }
                }
            } else {
                Button(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_cloud_auth_btn")
                ) {
                    Icon(Icons.Outlined.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(str(lang, "ربط الحساب بـ Google و Firebase", "Connect Google & Firebase"))
                }
            }
        }
    }
}

