package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.AreaEntity
import com.example.data.preferences.ShopperPreferences
import com.example.domain.AccountRole
import com.example.domain.AppLanguage
import com.example.domain.TargetGender
import com.example.domain.str
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingFlow(
    prefs: ShopperPreferences,
    areas: List<AreaEntity>,
    onLanguageChange: (AppLanguage) -> Unit,
    onCreateAccount: (
        name: String,
        username: String,
        address: String,
        work: String,
        phone: String,
        birthDate: String,
        accountGender: TargetGender,
        email: String,
        password: String,
        accountRole: AccountRole
    ) -> Unit,
    onContinueAsGuest: () -> Unit,
    onSelectGender: (TargetGender) -> Unit,
    onSelectArea: (AreaEntity) -> Unit,
    onGpsResolved: (Double, Double) -> Unit,
    onFinish: () -> Unit
) {
    val lang = prefs.language
    var step by remember { mutableIntStateOf(0) }
    var skippedAccountCreation by remember { mutableStateOf(false) }
    var showManualAreaInput by remember { mutableStateOf(false) }
    var areaSearch by remember { mutableStateOf("") }
    var locationLoading by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    // Hoisted account creation state so navigating between step 1 & step 2 preserves inputs
    var nameInput by remember(prefs.shopperName) { mutableStateOf(prefs.shopperName) }
    var usernameInput by remember(prefs.shopperUsername) { mutableStateOf(prefs.shopperUsername) }
    var addressInput by remember(prefs.shopperAddress) { mutableStateOf(prefs.shopperAddress) }
    var workInput by remember(prefs.shopperWork) { mutableStateOf(prefs.shopperWork) }
    var phoneInput by remember(prefs.shopperPhone) { mutableStateOf(prefs.shopperPhone) }
    var birthDateInput by remember(prefs.shopperBirthDate) { mutableStateOf(prefs.shopperBirthDate) }
    var accountGender by remember(prefs.shopperGender) {
        mutableStateOf(
            when (prefs.shopperGender) {
                TargetGender.FEMALE.name -> TargetGender.FEMALE
                else -> TargetGender.MALE
            }
        )
    }
    var emailInput by remember(prefs.shopperEmail) { mutableStateOf(prefs.shopperEmail) }
    var accountRole by remember(prefs.accountRole) { mutableStateOf(prefs.accountRole) }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }

    val context = LocalContext.current
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun fetchDeviceLocation() {
        locationLoading = true
        locationMessage = null
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                locationLoading = false
                if (loc != null) {
                    onGpsResolved(loc.latitude, loc.longitude)
                    onFinish()
                } else {
                    // Fallback gracefully to manual area selection
                    showManualAreaInput = true
                    locationMessage = str(
                        lang,
                        "تعذر الحصول على إحداثيات GPS حاليًا، يمكنك اختيار منطقتك يدويًا.",
                        "Unable to read GPS coordinates right now. Please select your area manually."
                    )
                }
            }
            .addOnFailureListener {
                locationLoading = false
                showManualAreaInput = true
                locationMessage = str(
                    lang,
                    "تعذر تحديد الموقع تلقائيًا، اختر منطقتك يدويًا للمتابعة.",
                    "Could not auto-detect location. Choose your area manually."
                )
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceLocation()
        } else {
            showManualAreaInput = true
            locationMessage = str(
                lang,
                "لم يتم منح إذن الموقع. يعمل التطبيق بشكل طبيعي عبر اختيار منطقتك يدويًا.",
                "Location permission declined. You can pick your district manually."
            )
        }
    }

    fun handleStepBack() {
        step = if (step == 3 && skippedAccountCreation) 0 else step - 1
    }

    BackHandler(enabled = step > 0) {
        handleStepBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Top bar: Back (when step > 0), Language Toggle & Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (step > 0) {
                        TextButton(
                            onClick = ::handleStepBack,
                            modifier = Modifier.testTag("onboarding_back_btn")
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
                    TextButton(
                        onClick = {
                            onLanguageChange(if (lang == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR)
                        },
                        modifier = Modifier.testTag("onboarding_lang_toggle")
                    ) {
                        Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (lang == AppLanguage.AR) "EN" else "عربي")
                    }
                }

                if (step > 0) {
                    TextButton(
                        onClick = {
                            if (prefs.shopperName.isBlank()) {
                                onContinueAsGuest()
                            }
                            onFinish()
                        },
                        modifier = Modifier.testTag("onboarding_skip_btn")
                    ) {
                        Text(str(lang, "تخطي والتصفح", "Skip & Browse"))
                    }
                }
            }

            if (step > 0) {
                LinearProgressIndicator(
                    progress = { step / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> {
                        // Screen 1: Brand Welcome
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(230.dp)
                                    .clip(MaterialTheme.shapes.large)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_promo),
                                    contentDescription = str(lang, "صورة واجهة SALE", "SALE boutique hero"),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                            )
                                        )
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = str(
                                            lang,
                                            "ملابس • أحذية • تجميل • أجهزة منزلية • إكسسوارات",
                                            "Clothes • Shoes • Beauty • Appliances • Accessories"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF075985),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 20.dp)
                            ) {
                                Text(
                                    text = "SALE",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 52.sp,
                                    letterSpacing = 7.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = str(lang, "كل العروض حواليك في مكان واحد", "All deals around you in one place"),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = str(lang, "«قبل ما تشتري... شوف SALE!»", "Before you buy... check SALE!"),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        skippedAccountCreation = false
                                        step = 1
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("onboarding_start_btn"),
                                    shape = MaterialTheme.shapes.small,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(
                                        text = str(lang, "إنشاء حساب جديد", "Create New Account"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                                OutlinedButton(
                                    onClick = {
                                        skippedAccountCreation = true
                                        onContinueAsGuest()
                                        step = 3
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("onboarding_guest_btn"),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = str(lang, "المتابعة كزائر", "Continue as Guest"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }

                    1 -> {
                        // Screen 2: Account Creation (Name, Username, Address, Work, Phone, Birth Date, Gender Male/Female, Email)
                        var formError by remember { mutableStateOf<String?>(null) }
                        var showDatePicker by remember { mutableStateOf(false) }

                        if (showDatePicker) {
                            val datePickerState = rememberDatePickerState()
                            DatePickerDialog(
                                onDismissRequest = { showDatePicker = false },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            datePickerState.selectedDateMillis?.let { millis ->
                                                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                                    timeZone = TimeZone.getTimeZone("UTC")
                                                }
                                                birthDateInput = fmt.format(Date(millis))
                                            }
                                            showDatePicker = false
                                        }
                                    ) {
                                        Text(str(lang, "تأكيد", "OK"))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDatePicker = false }) {
                                        Text(str(lang, "إلغاء", "Cancel"))
                                    }
                                }
                            ) {
                                DatePicker(state = datePickerState)
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = str(lang, "أنشئ حسابك على SALE", "Create Your SALE Account"),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = str(
                                        lang,
                                        "سجّل بياناتك واختر نوع حسابك: مشتري أو صاحب متجر.",
                                        "Register once and choose whether you are a Buyer or Store Owner."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = str(lang, "نوع الحساب", "Account Type"),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        FilterChip(
                                            selected = accountRole == AccountRole.BUYER,
                                            onClick = { accountRole = AccountRole.BUYER },
                                            label = {
                                                Text(str(lang, "مشتري", "Buyer"))
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (accountRole == AccountRole.BUYER) Icons.Filled.Check else Icons.Outlined.ShoppingBag,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("signup_role_buyer")
                                        )
                                        FilterChip(
                                            selected = accountRole == AccountRole.SELLER,
                                            onClick = { accountRole = AccountRole.SELLER },
                                            label = {
                                                Text(str(lang, "صاحب متجر", "Store Owner"))
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (accountRole == AccountRole.SELLER) Icons.Filled.Check else Icons.Outlined.Storefront,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("signup_role_seller")
                                        )
                                    }
                                    if (accountRole == AccountRole.SELLER) {
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = str(
                                                    lang,
                                                    "كحساب صاحب متجر، ستتمكن بعد التسجيل من رفع صور منتجاتك وكتابة أسعارها ونشر عروضك مباشرة.",
                                                    "As a Store Owner, you can upload product photos, set prices, and publish your deals right from the Store Owner Dashboard."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it; formError = null },
                                    label = { Text(str(lang, "الاسم الكامل", "Full Name")) },
                                    leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_name_input")
                                )

                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = { usernameInput = it.filterNot { ch -> ch.isWhitespace() }; formError = null },
                                    label = { Text(str(lang, "اسم المستخدم (User Name)", "Username")) },
                                    placeholder = { Text(str(lang, "مثال: ahmed_sale", "e.g. ahmed_sale")) },
                                    leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_username_input")
                                )

                                OutlinedTextField(
                                    value = addressInput,
                                    onValueChange = { addressInput = it; formError = null },
                                    label = { Text(str(lang, "العنوان", "Address")) },
                                    leadingIcon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_address_input")
                                )

                                OutlinedTextField(
                                    value = workInput,
                                    onValueChange = { workInput = it; formError = null },
                                    label = { Text(str(lang, "العمل", "Work / Occupation")) },
                                    leadingIcon = { Icon(Icons.Outlined.WorkOutline, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_work_input")
                                )

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }; formError = null },
                                    label = { Text(str(lang, "رقم التليفون", "Phone Number")) },
                                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_phone_input")
                                )

                                OutlinedTextField(
                                    value = birthDateInput,
                                    onValueChange = { birthDateInput = it; formError = null },
                                    label = { Text(str(lang, "تاريخ الميلاد (مثال: 1998-05-14)", "Birth Date (e.g. 1998-05-14)")) },
                                    leadingIcon = { Icon(Icons.Outlined.Cake, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showDatePicker = true },
                                            modifier = Modifier.testTag("signup_birthdate_picker_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarMonth,
                                                contentDescription = str(lang, "اختيار تاريخ الميلاد", "Pick birth date")
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_birthdate_input")
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = str(lang, "النوع", "Gender"),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        FilterChip(
                                            selected = accountGender == TargetGender.MALE,
                                            onClick = { accountGender = TargetGender.MALE },
                                            label = { Text(str(lang, "ذكر", "Male")) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (accountGender == TargetGender.MALE) Icons.Filled.Check else Icons.Outlined.Male,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("signup_gender_male")
                                        )
                                        FilterChip(
                                            selected = accountGender == TargetGender.FEMALE,
                                            onClick = { accountGender = TargetGender.FEMALE },
                                            label = { Text(str(lang, "أنثى", "Female")) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (accountGender == TargetGender.FEMALE) Icons.Filled.Check else Icons.Outlined.Female,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("signup_gender_female")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it; formError = null },
                                    label = { Text(str(lang, "البريد الإلكتروني", "Email")) },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_email_input")
                                )

                                if (formError != null) {
                                    Text(
                                        text = formError!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        val cleanName = nameInput.trim()
                                        val cleanUsername = usernameInput.trim()
                                        val cleanAddr = addressInput.trim()
                                        val cleanWork = workInput.trim()
                                        val cleanPhone = phoneInput.trim()
                                        val cleanBirth = birthDateInput.trim()
                                        val cleanEmail = emailInput.trim()

                                        when {
                                            cleanName.isEmpty() -> formError = str(lang, "يرجى إدخال الاسم", "Please enter your name")
                                            cleanUsername.length < 3 || cleanUsername.any { it.isWhitespace() } -> formError = str(
                                                lang,
                                                "يرجى إدخال اسم مستخدم من 3 أحرف على الأقل بدون مسافات",
                                                "Please enter a username (at least 3 characters, no spaces)"
                                            )
                                            cleanAddr.isEmpty() -> formError = str(lang, "يرجى إدخال العنوان", "Please enter your address")
                                            cleanWork.isEmpty() -> formError = str(lang, "يرجى كتابة العمل", "Please enter your work")
                                            cleanPhone.length < 8 -> formError = str(lang, "يرجى إدخال رقم تليفون صحيح", "Please enter a valid phone number")
                                            cleanBirth.isEmpty() -> formError = str(lang, "يرجى إدخال أو اختيار تاريخ الميلاد", "Please enter or pick your birth date")
                                            !cleanEmail.contains("@") || !cleanEmail.contains(".") -> formError = str(lang, "يرجى إدخال بريد إلكتروني صحيح", "Please enter a valid email address")
                                            else -> {
                                                skippedAccountCreation = false
                                                step = 2
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("signup_continue_btn"),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = str(lang, "إنشاء الحساب والمتابعة", "Create Account & Continue"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        skippedAccountCreation = true
                                        onContinueAsGuest()
                                        step = 3
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("signup_guest_btn"),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(str(lang, "أكمل كزائر بدون حساب", "Continue as Guest Without Account"))
                                }
                            }
                        }
                    }

                    2 -> {
                        // Screen 3: Create Password after pressing Create Account & Continue
                        var showPassword by remember { mutableStateOf(false) }
                        var showConfirmPassword by remember { mutableStateOf(false) }
                        var passwordError by remember { mutableStateOf<String?>(null) }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AlternateEmail,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = usernameInput.trim(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                Text(
                                    text = str(lang, "تعيين كلمة المرور", "Set Your Password"),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = str(
                                        lang,
                                        "أدخل كلمة مرور قوية لحماية حسابك على SALE.",
                                        "Choose a strong password to secure your SALE account."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it; passwordError = null },
                                    label = { Text(str(lang, "كلمة المرور", "Password")) },
                                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = str(lang, "إظهار أو إخفاء كلمة المرور", "Toggle password visibility")
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_password_input")
                                )

                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = { confirmPasswordInput = it; passwordError = null },
                                    label = { Text(str(lang, "تأكيد كلمة المرور", "Confirm Password")) },
                                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                            Icon(
                                                imageVector = if (showConfirmPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = str(lang, "إظهار أو إخفاء تأكيد كلمة المرور", "Toggle confirm password visibility")
                                            )
                                        }
                                    },
                                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_confirm_password_input")
                                )

                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val lengthOk = passwordInput.length >= 6
                                        val matchOk = confirmPasswordInput.isNotEmpty() && passwordInput == confirmPasswordInput
                                        Text(
                                            text = if (lengthOk) {
                                                str(lang, "✓ 6 أحرف أو أكثر", "✓ At least 6 characters")
                                            } else {
                                                str(lang, "• يجب أن تكون 6 أحرف على الأقل", "• Must be at least 6 characters")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (lengthOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (matchOk) {
                                                str(lang, "✓ كلمتا المرور متطابقتان", "✓ Passwords match")
                                            } else {
                                                str(lang, "• تطابق كلمة المرور مع التأكيد", "• Passwords must match")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (matchOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (passwordError != null) {
                                    Text(
                                        text = passwordError!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    when {
                                        passwordInput.length < 6 -> passwordError = str(
                                            lang,
                                            "كلمة المرور يجب أن تكون 6 أحرف على الأقل",
                                            "Password must be at least 6 characters"
                                        )
                                        passwordInput != confirmPasswordInput -> passwordError = str(
                                            lang,
                                            "كلمتا المرور غير متطابقتين",
                                            "Passwords do not match"
                                        )
                                        else -> {
                                            skippedAccountCreation = false
                                            onCreateAccount(
                                                nameInput.trim(),
                                                usernameInput.trim(),
                                                addressInput.trim(),
                                                workInput.trim(),
                                                phoneInput.trim(),
                                                birthDateInput.trim(),
                                                accountGender,
                                                emailInput.trim(),
                                                passwordInput,
                                                accountRole
                                            )
                                            step = 3
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("signup_password_continue_btn"),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = str(lang, "حفظ كلمة المرور والمتابعة", "Save Password & Continue"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    3 -> {
                        // Screen 4: Gender Selection
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = str(lang, "بتدور على عروض مين؟", "Who are you shopping for?"),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = str(
                                    lang,
                                    "تقدر تغيّر القسم أو تتصفح كل العروض في أي وقت.",
                                    "You can switch sections or browse all deals anytime."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(4.dp))

                            GenderOptionCard(
                                title = "Male — رجالي",
                                subtitle = str(lang, "عروض الملابس والأحذية والعناية للرجال", "Men's apparel, shoes & grooming deals"),
                                icon = Icons.Outlined.Male,
                                selected = prefs.selectedGender == TargetGender.MALE,
                                onClick = {
                                    onSelectGender(TargetGender.MALE)
                                    step = 4
                                },
                                modifier = Modifier.testTag("gender_male_card")
                            )

                            GenderOptionCard(
                                title = "Female — حريمي",
                                subtitle = str(lang, "عروض الملابس والأحذية ومستحضرات التجميل للسيدات", "Women's fashion, shoes & beauty deals"),
                                icon = Icons.Outlined.Female,
                                selected = prefs.selectedGender == TargetGender.FEMALE,
                                onClick = {
                                    onSelectGender(TargetGender.FEMALE)
                                    step = 4
                                },
                                modifier = Modifier.testTag("gender_female_card")
                            )

                            GenderOptionCard(
                                title = str(lang, "تصفح كل العروض", "Browse All Deals"),
                                subtitle = str(lang, "عرض كل أقسام الرجال والسيدات والأسرة", "Show all Men, Women & Family deals"),
                                icon = Icons.Outlined.Explore,
                                selected = prefs.selectedGender == TargetGender.ALL,
                                onClick = {
                                    onSelectGender(TargetGender.ALL)
                                    step = 4
                                },
                                modifier = Modifier.testTag("gender_all_card")
                            )
                        }
                    }

                    4 -> {
                        // Screen 5: Location
                        val filteredAreas = remember(areas, areaSearch) {
                            val q = areaSearch.trim().lowercase()
                            if (q.isBlank()) areas else areas.filter {
                                it.nameAr.lowercase().contains(q) || it.nameEn.lowercase().contains(q)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = str(lang, "تحب تشوف العروض القريبة منك؟", "Want to see deals near you?"),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = str(
                                    lang,
                                    "لا يتم تتبع موقعك باستمرار أو حفظ سجل تحركاتك. يمكنك تعديل أو حذف المنطقة في أي وقت.",
                                    "We never track your location continuously or store movement history. Edit or delete anytime."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        fetchDeviceLocation()
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                enabled = !locationLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("auto_location_btn"),
                                shape = MaterialTheme.shapes.small
                            ) {
                                if (locationLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Outlined.MyLocation, contentDescription = null)
                                    Spacer(Modifier.size(8.dp))
                                    Text(str(lang, "تحديد موقعي تلقائيًا", "Detect My Location Automatically"))
                                }
                            }

                            OutlinedButton(
                                onClick = { showManualAreaInput = !showManualAreaInput },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("manual_location_btn"),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(Icons.Outlined.EditLocationAlt, contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text(str(lang, "كتابة منطقتي بنفسي", "Enter My Area Manually"))
                            }

                            if (locationMessage != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = locationMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (showManualAreaInput || areas.isNotEmpty()) {
                                OutlinedTextField(
                                    value = areaSearch,
                                    onValueChange = { areaSearch = it },
                                    placeholder = { Text(str(lang, "ابحث: التجمع، المعادي، مصر الجديدة، مدينة نصر", "Search: New Cairo, Maadi, Heliopolis, Nasr City")) },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.small
                                )

                                filteredAreas.forEach { area ->
                                    val selected = prefs.selectedAreaId == area.id
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable {
                                                onSelectArea(area)
                                                onFinish()
                                            }
                                            .testTag("area_pick_${area.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = str(lang, area.nameAr, area.nameEn),
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = str(lang, area.governorateAr, area.governorateEn),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun GenderOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}
