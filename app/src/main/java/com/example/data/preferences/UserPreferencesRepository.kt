package com.example.data.preferences

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AccountRole
import com.example.domain.AgeBracket
import com.example.domain.AppLanguage
import com.example.domain.TargetGender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sale_user_prefs")

data class ShopperPreferences(
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.AR,
    val selectedGender: TargetGender = TargetGender.ALL,
    val selectedAgeBrackets: Set<AgeBracket> = emptySet(),
    val selectedAreaId: String? = null,
    val userLat: Double? = null,
    val userLng: Double? = null,
    val isGpsLocation: Boolean = false,
    val marketingNotificationsConsent: Boolean = false,
    val shopperName: String = "",
    val shopperUsername: String = "",
    val shopperAddress: String = "",
    val shopperWork: String = "",
    val shopperPhone: String = "",
    val shopperBirthDate: String = "",
    val shopperGender: String = "",
    val shopperEmail: String = "",
    val hasPassword: Boolean = false,
    val accountRole: AccountRole = AccountRole.BUYER,
    val isGuestMode: Boolean = false,
    val activeMerchantId: String = "m_1"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE = stringPreferencesKey("language")
        val SELECTED_GENDER = stringPreferencesKey("selected_gender")
        val SELECTED_AGES = stringSetPreferencesKey("selected_ages")
        val SELECTED_AREA_ID = stringPreferencesKey("selected_area_id")
        val USER_LAT = doublePreferencesKey("user_lat")
        val USER_LNG = doublePreferencesKey("user_lng")
        val IS_GPS_LOCATION = booleanPreferencesKey("is_gps_location")
        val MARKETING_CONSENT = booleanPreferencesKey("marketing_consent")
        val SHOPPER_NAME = stringPreferencesKey("shopper_name")
        val SHOPPER_USERNAME = stringPreferencesKey("shopper_username")
        val SHOPPER_ADDRESS = stringPreferencesKey("shopper_address")
        val SHOPPER_WORK = stringPreferencesKey("shopper_work")
        val SHOPPER_PHONE = stringPreferencesKey("shopper_phone")
        val SHOPPER_BIRTH_DATE = stringPreferencesKey("shopper_birth_date")
        val SHOPPER_GENDER = stringPreferencesKey("shopper_gender")
        val SHOPPER_EMAIL = stringPreferencesKey("shopper_email")
        val SHOPPER_PASSWORD_HASH = stringPreferencesKey("shopper_password_hash")
        val SHOPPER_PASSWORD_SALT = stringPreferencesKey("shopper_password_salt")
        val ACCOUNT_ROLE = stringPreferencesKey("account_role")
        val IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        val ACTIVE_MERCHANT_ID = stringPreferencesKey("active_merchant_id")
    }

    val preferencesFlow: Flow<ShopperPreferences> = context.dataStore.data.map { prefs ->
        val lang = if (prefs[Keys.LANGUAGE] == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.AR
        val gender = TargetGender.entries.firstOrNull { it.name == prefs[Keys.SELECTED_GENDER] } ?: TargetGender.ALL
        val ages = (prefs[Keys.SELECTED_AGES] ?: emptySet())
            .mapNotNull { AgeBracket.fromId(it) }
            .toSet()

        ShopperPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            language = lang,
            selectedGender = gender,
            selectedAgeBrackets = ages,
            selectedAreaId = prefs[Keys.SELECTED_AREA_ID],
            userLat = prefs[Keys.USER_LAT],
            userLng = prefs[Keys.USER_LNG],
            isGpsLocation = prefs[Keys.IS_GPS_LOCATION] ?: false,
            marketingNotificationsConsent = prefs[Keys.MARKETING_CONSENT] ?: false,
            shopperName = prefs[Keys.SHOPPER_NAME] ?: "",
            shopperUsername = prefs[Keys.SHOPPER_USERNAME] ?: "",
            shopperAddress = prefs[Keys.SHOPPER_ADDRESS] ?: "",
            shopperWork = prefs[Keys.SHOPPER_WORK] ?: "",
            shopperPhone = prefs[Keys.SHOPPER_PHONE] ?: "",
            shopperBirthDate = prefs[Keys.SHOPPER_BIRTH_DATE] ?: "",
            shopperGender = prefs[Keys.SHOPPER_GENDER] ?: "",
            shopperEmail = prefs[Keys.SHOPPER_EMAIL] ?: "",
            hasPassword = !prefs[Keys.SHOPPER_PASSWORD_HASH].isNullOrBlank(),
            accountRole = AccountRole.fromId(prefs[Keys.ACCOUNT_ROLE]),
            isGuestMode = prefs[Keys.IS_GUEST_MODE] ?: false,
            activeMerchantId = prefs[Keys.ACTIVE_MERCHANT_ID] ?: "m_1"
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setGender(gender: TargetGender) {
        context.dataStore.edit { it[Keys.SELECTED_GENDER] = gender.name }
    }

    suspend fun toggleAgeBracket(bracket: AgeBracket) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.SELECTED_AGES] ?: emptySet()).toMutableSet()
            if (current.contains(bracket.id)) current.remove(bracket.id) else current.add(bracket.id)
            prefs[Keys.SELECTED_AGES] = current
        }
    }

    suspend fun setAgeBrackets(brackets: Set<AgeBracket>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_AGES] = brackets.map { it.id }.toSet()
        }
    }

    suspend fun setManualArea(areaId: String, lat: Double, lng: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_AREA_ID] = areaId
            prefs[Keys.USER_LAT] = lat
            prefs[Keys.USER_LNG] = lng
            prefs[Keys.IS_GPS_LOCATION] = false
        }
    }

    suspend fun setGpsLocation(areaId: String?, lat: Double, lng: Double) {
        context.dataStore.edit { prefs ->
            if (areaId != null) prefs[Keys.SELECTED_AREA_ID] = areaId
            prefs[Keys.USER_LAT] = lat
            prefs[Keys.USER_LNG] = lng
            prefs[Keys.IS_GPS_LOCATION] = true
        }
    }

    suspend fun clearLocationPreference() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SELECTED_AREA_ID)
            prefs.remove(Keys.USER_LAT)
            prefs.remove(Keys.USER_LNG)
            prefs[Keys.IS_GPS_LOCATION] = false
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    suspend fun setMarketingConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.MARKETING_CONSENT] = granted }
    }

    suspend fun setGuestMode(guest: Boolean) {
        context.dataStore.edit { it[Keys.IS_GUEST_MODE] = guest }
    }

    suspend fun setAccountRole(role: AccountRole) {
        context.dataStore.edit { it[Keys.ACCOUNT_ROLE] = role.name }
    }

    suspend fun updateShopperProfile(
        name: String,
        username: String,
        address: String,
        work: String,
        phone: String,
        birthDate: String,
        accountGender: String,
        email: String,
        accountRole: AccountRole = AccountRole.BUYER,
        password: String? = null
    ) {
        val hashed = password?.takeIf { it.isNotBlank() }?.let { createSaltedHash(it) }
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOPPER_NAME] = name.trim()
            prefs[Keys.SHOPPER_USERNAME] = username.trim()
            prefs[Keys.SHOPPER_ADDRESS] = address.trim()
            prefs[Keys.SHOPPER_WORK] = work.trim()
            prefs[Keys.SHOPPER_PHONE] = phone.trim()
            prefs[Keys.SHOPPER_BIRTH_DATE] = birthDate.trim()
            prefs[Keys.SHOPPER_GENDER] = accountGender.trim()
            prefs[Keys.SHOPPER_EMAIL] = email.trim()
            prefs[Keys.ACCOUNT_ROLE] = accountRole.name
            if (hashed != null) {
                prefs[Keys.SHOPPER_PASSWORD_SALT] = hashed.first
                prefs[Keys.SHOPPER_PASSWORD_HASH] = hashed.second
            }
            prefs[Keys.IS_GUEST_MODE] = false
        }
    }

    suspend fun updatePassword(password: String) {
        val clean = password.trim()
        if (clean.isEmpty()) return
        val (saltB64, hashB64) = createSaltedHash(clean)
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOPPER_PASSWORD_SALT] = saltB64
            prefs[Keys.SHOPPER_PASSWORD_HASH] = hashB64
            prefs[Keys.IS_GUEST_MODE] = false
        }
    }

    private fun createSaltedHash(password: String): Pair<String, String> {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val digest = MessageDigest.getInstance("SHA-256").apply {
            update(salt)
            update(password.toByteArray(Charsets.UTF_8))
        }.digest()
        return Base64.encodeToString(salt, Base64.NO_WRAP) to
            Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    suspend fun setActiveMerchantId(merchantId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_MERCHANT_ID] = merchantId }
    }

    suspend fun deleteAccountAndData() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SHOPPER_NAME)
            prefs.remove(Keys.SHOPPER_USERNAME)
            prefs.remove(Keys.SHOPPER_ADDRESS)
            prefs.remove(Keys.SHOPPER_WORK)
            prefs.remove(Keys.SHOPPER_PHONE)
            prefs.remove(Keys.SHOPPER_BIRTH_DATE)
            prefs.remove(Keys.SHOPPER_GENDER)
            prefs.remove(Keys.SHOPPER_EMAIL)
            prefs.remove(Keys.SHOPPER_PASSWORD_HASH)
            prefs.remove(Keys.SHOPPER_PASSWORD_SALT)
            prefs.remove(Keys.ACCOUNT_ROLE)
            prefs[Keys.IS_GUEST_MODE] = false
            prefs[Keys.MARKETING_CONSENT] = false
            prefs.remove(Keys.SELECTED_AREA_ID)
            prefs.remove(Keys.USER_LAT)
            prefs.remove(Keys.USER_LNG)
            prefs[Keys.IS_GPS_LOCATION] = false
            prefs.remove(Keys.SELECTED_AGES)
            prefs[Keys.SELECTED_GENDER] = TargetGender.ALL.name
        }
    }
}
