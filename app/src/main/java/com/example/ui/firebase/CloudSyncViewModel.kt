package com.example.ui.firebase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CloudOfferDoc
import com.example.data.firebase.CloudReportDoc
import com.example.data.firebase.FavoriteDoc
import com.example.data.firebase.FirestoreErrorHandler
import com.example.data.firebase.OperationType
import com.example.data.firebase.SaleFirestoreRepository
import com.example.data.firebase.UserProfileDoc
import com.example.data.local.OfferEntity
import com.example.data.preferences.ShopperPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudSyncViewModel(
    private val userId: String,
    private val repository: SaleFirestoreRepository
) : ViewModel() {

    private val _syncStatusMessage = MutableStateFlow<String?>(null)
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage

    val profileState: StateFlow<CloudUiState<UserProfileDoc?>> = repository.observeUserProfile(userId)
        .map<UserProfileDoc?, CloudUiState<UserProfileDoc?>> { CloudUiState.Success(it) }
        .catch { err ->
            val fsEx = unwrapFirestoreException(err)
            FirestoreErrorHandler.handleFirestoreError(err, OperationType.GET, "users/$userId")
            emit(CloudUiState.Error(fsEx?.message ?: err.message ?: "Unable to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val favoritesState: StateFlow<CloudUiState<List<FavoriteDoc>>> = repository.observeFavorites(userId)
        .map<List<FavoriteDoc>, CloudUiState<List<FavoriteDoc>>> { CloudUiState.Success(it) }
        .catch { err ->
            val fsEx = unwrapFirestoreException(err)
            FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$userId/favorites")
            emit(CloudUiState.Error(fsEx?.message ?: err.message ?: "Unable to load saved deals"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val myOffersState: StateFlow<CloudUiState<List<CloudOfferDoc>>> = repository.observeMyOffers(userId)
        .map<List<CloudOfferDoc>, CloudUiState<List<CloudOfferDoc>>> { CloudUiState.Success(it) }
        .catch { err ->
            val fsEx = unwrapFirestoreException(err)
            FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "offers")
            emit(CloudUiState.Error(fsEx?.message ?: err.message ?: "Unable to load cloud offers"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val publishedOffersState: StateFlow<CloudUiState<List<CloudOfferDoc>>> = repository.observePublishedOffers()
        .map<List<CloudOfferDoc>, CloudUiState<List<CloudOfferDoc>>> { CloudUiState.Success(it) }
        .catch { err ->
            val fsEx = unwrapFirestoreException(err)
            FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "offers")
            emit(CloudUiState.Error(fsEx?.message ?: err.message ?: "Unable to load published deals"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val myReportsState: StateFlow<CloudUiState<List<CloudReportDoc>>> = repository.observeMyReports(userId)
        .map<List<CloudReportDoc>, CloudUiState<List<CloudReportDoc>>> { CloudUiState.Success(it) }
        .catch { err ->
            val fsEx = unwrapFirestoreException(err)
            FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "reports")
            emit(CloudUiState.Error(fsEx?.message ?: err.message ?: "Unable to load reports"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun syncProfileFromPreferences(prefs: ShopperPreferences, fallbackEmail: String?) {
        viewModelScope.launch {
            val doc = UserProfileDoc(
                userId = userId,
                name = prefs.shopperName,
                username = prefs.shopperUsername,
                address = prefs.shopperAddress,
                work = prefs.shopperWork,
                phone = prefs.shopperPhone,
                birthDate = prefs.shopperBirthDate,
                gender = prefs.shopperGender.ifBlank { prefs.selectedGender.name },
                email = prefs.shopperEmail.ifBlank { fallbackEmail.orEmpty() },
                accountRole = prefs.accountRole.id,
                selectedGender = prefs.selectedGender.name,
                selectedAreaId = prefs.selectedAreaId,
                marketingConsent = prefs.marketingNotificationsConsent
            )
            repository.saveUserProfile(doc)
                .onSuccess { _syncStatusMessage.value = "synced" }
                .onFailure { _syncStatusMessage.value = it.message }
        }
    }

    fun syncFavoriteToggle(offerId: String, title: String, storeName: String?, addFavorite: Boolean) {
        viewModelScope.launch {
            if (addFavorite) {
                repository.setFavorite(offerId, title, storeName)
            } else {
                repository.removeFavorite(offerId)
            }
        }
    }

    fun syncStoreOffer(offer: OfferEntity, storeName: String) {
        viewModelScope.launch {
            val doc = CloudOfferDoc(
                id = offer.id,
                ownerId = userId,
                storeName = storeName,
                title = offer.titleAr,
                mainCategoryId = offer.mainCategoryId,
                subcategoryId = offer.subcategoryId,
                targetGender = offer.targetGender,
                promoBadge = offer.promoBadgeAr,
                originalPriceEgp = offer.originalPriceEgp,
                currentPriceEgp = offer.currentPriceEgp,
                channel = offer.channel,
                externalBuyUrl = offer.externalBuyUrl,
                terms = offer.termsAr,
                sizesCsv = offer.sizesCsv,
                colorsCsv = offer.colorsCsv,
                imageKey = offer.imageKey,
                status = "pending_review"
            )
            repository.saveCloudOffer(doc)
        }
    }

    fun syncOfferPause(offerId: String, paused: Boolean) {
        viewModelScope.launch {
            repository.setCloudOfferPaused(offerId, paused)
        }
    }

    fun syncReport(offerId: String, offerTitle: String, storeName: String, reasonId: String, details: String) {
        viewModelScope.launch {
            repository.submitCloudReport(
                CloudReportDoc(
                    reporterUid = userId,
                    offerId = offerId,
                    offerTitle = offerTitle,
                    storeName = storeName,
                    reasonId = reasonId,
                    details = details
                )
            )
        }
    }

    fun deleteCloudAccountData() {
        viewModelScope.launch {
            repository.deleteUserProfile()
        }
    }

    fun clearSyncStatusMessage() {
        _syncStatusMessage.value = null
    }
}
