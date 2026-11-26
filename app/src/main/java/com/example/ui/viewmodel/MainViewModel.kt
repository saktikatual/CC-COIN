package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.OnboardingPreferences
import com.example.data.firebase.toReadableFirestoreMessage
import com.example.data.model.Announcement
import com.example.data.model.AppConfig
import com.example.data.model.DepositRequest
import com.example.data.model.JoinHistory
import com.example.data.model.ReferralRecord
import com.example.data.model.RoomCredentials
import com.example.data.model.Tournament
import com.example.data.model.TournamentSlot
import com.example.data.model.UiState
import com.example.data.model.UidRegistry
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.TournamentRepository
import com.example.data.repository.UserRepository
import com.example.data.repository.WalletRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
  private val currentUserId: String,
  private val userRepo: UserRepository,
  private val tournamentRepo: TournamentRepository,
  private val walletRepo: WalletRepository,
  private val prefs: OnboardingPreferences,
) : ViewModel() {

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  val hasSeenOnboarding: StateFlow<Boolean> =
    prefs.hasSeenOnboarding.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

  val autoTickerEnabled: StateFlow<Boolean> =
    prefs.autoTickerEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

  val userProfileState: StateFlow<UiState<UserProfile?>> =
    userRepo.observeUserProfile(currentUserId).toUiStateFlow("observeUserProfile")

  val uidBanState: StateFlow<UidRegistry?> =
    userProfileState
      .flatMapLatest { state ->
        val ffUid = (state as? UiState.Success)?.data?.freeFireUid.orEmpty()
        if (ffUid.isBlank()) flowOf(null) else userRepo.observeUidBan(ffUid)
      }
      .catch { error ->
        val fe =
          generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fe == null && error is CancellationException) throw error
        emit(null)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

  val appConfig: StateFlow<AppConfig> =
    userRepo
      .observeAppConfig()
      .catch { error ->
        val fe =
          generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fe == null && error is CancellationException) throw error
        emit(AppConfig())
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppConfig())

  val tournamentsState: StateFlow<UiState<List<Tournament>>> =
    tournamentRepo.observeTournaments().toUiStateFlow("observeTournaments")

  val myJoinHistory: StateFlow<List<JoinHistory>> =
    tournamentRepo.observeMyJoinHistory(currentUserId).toSafeListFlow()

  val myTransactions: StateFlow<List<WalletTransaction>> =
    walletRepo.observeMyTransactions(currentUserId).toSafeListFlow()

  val myDeposits: StateFlow<List<DepositRequest>> =
    walletRepo.observeMyDeposits(currentUserId).toSafeListFlow()

  val myWithdrawals: StateFlow<List<WithdrawalRequest>> =
    walletRepo.observeMyWithdrawals(currentUserId).toSafeListFlow()

  val myReferrals: StateFlow<List<ReferralRecord>> =
    userRepo.observeMyReferrals(currentUserId).toSafeListFlow()

  val myNotifications: StateFlow<List<UserNotification>> =
    userRepo.observeMyNotifications(currentUserId).toSafeListFlow()

  val announcements: StateFlow<List<Announcement>> =
    userRepo.observeAnnouncements().toSafeListFlow()

  fun observeTournament(id: String): Flow<Tournament?> =
    tournamentRepo.observeTournament(id).catch { error ->
      val fe =
        generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fe == null && error is CancellationException) throw error
      emit(null)
    }

  fun observeTournamentSlots(id: String): Flow<List<TournamentSlot>> =
    tournamentRepo.observeTournamentSlots(id).catch { error ->
      val fe =
        generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fe == null && error is CancellationException) throw error
      emit(emptyList())
    }

  fun observeRoomCredentials(id: String): Flow<RoomCredentials?> =
    tournamentRepo.observeRoomCredentials(id).catch { error ->
      val fe =
        generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fe == null && error is CancellationException) throw error
      emit(null)
    }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun showFeedback(msg: String) {
    _feedbackMessage.value = msg
  }

  fun markOnboardingSeen() {
    viewModelScope.launch { prefs.markOnboardingSeen() }
  }

  fun setAutoTickerEnabled(enabled: Boolean) {
    viewModelScope.launch { prefs.setAutoTickerEnabled(enabled) }
  }

  fun registerProfile(
    username: String,
    freeFireUid: String,
    phone: String,
    upiId: String,
    referralCode: String,
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = userRepo.registerPlayerProfile(username, freeFireUid, phone, upiId, referralCode)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Player profile verified & registered!"
        onSuccess()
      }.onFailure { err ->
        _feedbackMessage.value = err.toReadableFirestoreMessage("Registration failed.")
      }
    }
  }

  fun updateProfile(username: String, phone: String, upiId: String, avatarUri: String?) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = userRepo.updatePlayerProfile(username, phone, upiId, avatarUri)
      _isBusy.value = false
      res.onSuccess { _feedbackMessage.value = "Profile updated successfully." }
        .onFailure { _feedbackMessage.value = it.toReadableFirestoreMessage("Profile update failed.") }
    }
  }

  fun joinTournament(tournamentId: String, slotNumber: Int, onSuccess: () -> Unit) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = tournamentRepo.joinTournament(tournamentId, slotNumber)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Slot #$slotNumber confirmed! Room details unlock before match start."
        onSuccess()
      }.onFailure { err ->
        _feedbackMessage.value = err.toReadableFirestoreMessage("Could not join tournament.")
      }
    }
  }

  fun submitDeposit(
    username: String,
    amount: Double,
    utrNumber: String,
    adminUpiId: String,
    upiUri: String,
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = walletRepo.submitDepositRequest(username, amount, utrNumber, adminUpiId, upiUri)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "UTR submitted! Pending admin verification (up to 24h)."
        onSuccess()
      }.onFailure { err ->
        _feedbackMessage.value = err.toReadableFirestoreMessage("Deposit submission failed.")
      }
    }
  }

  fun submitWithdrawal(amount: Double, upiId: String, onSuccess: () -> Unit) {
    val cfg = appConfig.value
    viewModelScope.launch {
      _isBusy.value = true
      val res = walletRepo.submitWithdrawalRequest(amount, upiId, cfg.minWithdrawal, cfg.maxWithdrawal)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Withdrawal request submitted! Track status in Wallet."
        onSuccess()
      }.onFailure { err ->
        _feedbackMessage.value = err.toReadableFirestoreMessage("Withdrawal request failed.")
      }
    }
  }

  fun markNotificationRead(id: String) {
    viewModelScope.launch { userRepo.markNotificationRead(id) }
  }

  private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w("MainViewModel", "Error in $tag", root)
        emit(UiState.Error(root.message ?: "Failed to sync data"))
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

  private fun <T> Flow<List<T>>.toSafeListFlow(): StateFlow<List<T>> =
    catch { error ->
      val fe =
        generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
      if (fe == null && error is CancellationException) throw error
      emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
}
