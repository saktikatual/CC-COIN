package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.toReadableFirestoreMessage
import com.example.data.model.AppConfig
import com.example.data.model.AuditLog
import com.example.data.model.DepositRequest
import com.example.data.model.JoinHistory
import com.example.data.model.Tournament
import com.example.data.model.UidRegistry
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.AdminRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
  private val adminRepo: AdminRepository,
) : ViewModel() {

  private val _isAuthorizedAdmin = MutableStateFlow(false)
  val isAuthorizedAdmin: StateFlow<Boolean> = _isAuthorizedAdmin.asStateFlow()

  private val _hasPinConfigured = MutableStateFlow(false)
  val hasPinConfigured: StateFlow<Boolean> = _hasPinConfigured.asStateFlow()

  private val _isPinUnlocked = MutableStateFlow(false)
  val isPinUnlocked: StateFlow<Boolean> = _isPinUnlocked.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _adminMessage = MutableStateFlow<String?>(null)
  val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

  val allUsers: StateFlow<List<UserProfile>> = adminRepo.observeAllUsers().toSafeList()
  val allDeposits: StateFlow<List<DepositRequest>> = adminRepo.observeAllDeposits().toSafeList()
  val allWithdrawals: StateFlow<List<WithdrawalRequest>> = adminRepo.observeAllWithdrawals().toSafeList()
  val allTransactions: StateFlow<List<WalletTransaction>> = adminRepo.observeAllTransactions().toSafeList()
  val allJoinHistory: StateFlow<List<JoinHistory>> = adminRepo.observeAllJoinHistory().toSafeList()
  val bannedUids: StateFlow<List<UidRegistry>> = adminRepo.observeBannedUids().toSafeList()
  val auditLogs: StateFlow<List<AuditLog>> = adminRepo.observeAuditLogs().toSafeList()

  fun refreshAdminAuthStatus() {
    viewModelScope.launch {
      val authorized = adminRepo.checkIsAuthorizedAdmin()
      _isAuthorizedAdmin.value = authorized
      if (authorized) {
        _hasPinConfigured.value = adminRepo.hasAdminPinConfigured()
      } else {
        _isPinUnlocked.value = false
      }
    }
  }

  fun verifyPin(pin: String, onUnlocked: () -> Unit) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = adminRepo.verifyOrSetAdminPin(pin)
      _isBusy.value = false
      res.onSuccess {
        _hasPinConfigured.value = true
        _isPinUnlocked.value = true
        _adminMessage.value = "Admin console unlocked."
        onUnlocked()
      }.onFailure { err ->
        _adminMessage.value = err.toReadableFirestoreMessage("PIN verification failed.")
      }
    }
  }

  fun lockAdmin() {
    _isPinUnlocked.value = false
  }

  fun clearMessage() {
    _adminMessage.value = null
  }

  fun approveDeposit(deposit: DepositRequest) = runAdminAction("Deposit approved & credited!") {
    adminRepo.approveDeposit(deposit)
  }

  fun rejectDeposit(deposit: DepositRequest, reason: String) = runAdminAction("Deposit rejected.") {
    adminRepo.rejectDeposit(deposit, reason)
  }

  fun updateWithdrawal(wd: WithdrawalRequest, status: String, note: String) =
    runAdminAction("Withdrawal marked $status.") {
      adminRepo.updateWithdrawalStatus(wd, status, note)
    }

  fun setBan(userId: String?, ffUid: String, ban: Boolean, reason: String) =
    runAdminAction(if (ban) "Account/UID banned." else "Ban lifted.") {
      adminRepo.setBanStatus(userId, ffUid, ban, reason)
    }

  fun adjustPromoCoins(userId: String, delta: Double, reason: String) =
    runAdminAction("Promotional coins adjusted.") {
      adminRepo.adjustPromoCoins(userId, delta, reason)
    }

  fun saveTournament(tournament: Tournament, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = adminRepo.saveTournament(tournament)
      _isBusy.value = false
      res.onSuccess {
        _adminMessage.value = "Tournament saved."
        onDone()
      }.onFailure { _adminMessage.value = it.toReadableFirestoreMessage("Failed to save tournament.") }
    }
  }

  fun deleteTournament(id: String) = runAdminAction("Tournament deleted.") {
    adminRepo.deleteTournament(id)
  }

  fun publishRoom(tId: String, title: String, roomId: String, roomPass: String, notes: String) =
    runAdminAction("Room credentials published to joined players!") {
      adminRepo.publishRoomCredentials(tId, title, roomId, roomPass, notes)
    }

  fun updateAppConfig(config: AppConfig) = runAdminAction("UPI & Platform settings saved.") {
    adminRepo.updateAppConfig(config)
  }

  fun publishAnnouncement(title: String, message: String, priority: String) =
    runAdminAction("Announcement published.") {
      adminRepo.publishAnnouncement(title, message, priority)
    }

  fun deleteAnnouncement(id: String) = runAdminAction("Announcement removed.") {
    adminRepo.deleteAnnouncement(id)
  }

  fun seedStarterTournaments() = runAdminAction("Starter Free Fire brackets published!") {
    adminRepo.seedStarterTournaments()
  }

  private fun runAdminAction(successMsg: String, block: suspend () -> Result<Any>) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = block()
      _isBusy.value = false
      res.onSuccess { _adminMessage.value = successMsg }
        .onFailure { _adminMessage.value = it.toReadableFirestoreMessage("Admin action failed.") }
    }
  }

  private fun <T> Flow<List<T>>.toSafeList(): StateFlow<List<T>> =
    catch { error ->
      val fe =
        generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
      if (fe == null && error is CancellationException) throw error
      emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
}
