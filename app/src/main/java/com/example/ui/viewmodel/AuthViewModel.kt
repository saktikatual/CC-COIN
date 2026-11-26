package com.example.ui.viewmodel

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AuthCancelledException
import com.example.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
  data object Unauthenticated : AuthSessionState
  data class Authenticated(val user: FirebaseUser) : AuthSessionState
}

data class RegistrationDraft(
  val username: String = "",
  val freeFireUid: String = "",
  val phone: String = "",
  val upiId: String = "",
  val referralCode: String = "",
  val pendingAutoSubmit: Boolean = false,
)

class AuthViewModel(
  private val authRepository: AuthRepository,
) : ViewModel() {

  val sessionState: StateFlow<AuthSessionState> =
    authRepository.authState
      .map { user ->
        if (user == null) AuthSessionState.Unauthenticated
        else AuthSessionState.Authenticated(user)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue =
          authRepository.currentUser()?.let { AuthSessionState.Authenticated(it) }
            ?: AuthSessionState.Unauthenticated,
      )

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  private val _showRegisterScreen = MutableStateFlow(false)
  val showRegisterScreen: StateFlow<Boolean> = _showRegisterScreen.asStateFlow()

  private val _registrationDraft = MutableStateFlow(RegistrationDraft())
  val registrationDraft: StateFlow<RegistrationDraft> = _registrationDraft.asStateFlow()

  private var autoSignInAttempted = false

  fun attemptSilentAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
  ) {
    if (autoSignInAttempted) return
    autoSignInAttempted = true
    viewModelScope.launch {
      authRepository.attemptAutoSignIn(context, credentialManager)
    }
  }

  fun signInWithGoogle(
    context: Context,
    credentialManager: CredentialManager,
  ) {
    val activity = context as? Activity
    if (activity == null) {
      _errorMessage.value = "Activity context required for Google Sign-In."
      return
    }
    viewModelScope.launch {
      _errorMessage.value = null
      _isLoading.value = true
      val res = authRepository.signInWithGoogle(activity, credentialManager)
      _isLoading.value = false
      res.onFailure { err ->
        if (err !is AuthCancelledException) {
          _errorMessage.value = err.localizedMessage ?: "Authentication failed."
        }
      }
    }
  }

  fun submitPreAuthRegistration(
    context: Context,
    credentialManager: CredentialManager,
    username: String,
    ffUid: String,
    phone: String,
    upiId: String,
    referralCode: String,
  ) {
    val activity = context as? Activity
    if (activity == null) {
      _errorMessage.value = "Activity context required for Google Sign-In."
      return
    }
    _registrationDraft.value =
      RegistrationDraft(
        username = username,
        freeFireUid = ffUid,
        phone = phone,
        upiId = upiId,
        referralCode = referralCode,
        pendingAutoSubmit = true,
      )
    viewModelScope.launch {
      _errorMessage.value = null
      _isLoading.value = true
      val res = authRepository.signInWithGoogle(activity, credentialManager)
      _isLoading.value = false
      res.onFailure { err ->
        _registrationDraft.value = _registrationDraft.value.copy(pendingAutoSubmit = false)
        if (err !is AuthCancelledException) {
          _errorMessage.value = err.localizedMessage ?: "Authentication failed."
        }
      }
    }
  }

  fun updateRegistrationDraft(
    username: String = _registrationDraft.value.username,
    freeFireUid: String = _registrationDraft.value.freeFireUid,
    phone: String = _registrationDraft.value.phone,
    upiId: String = _registrationDraft.value.upiId,
    referralCode: String = _registrationDraft.value.referralCode,
  ) {
    _registrationDraft.value =
      _registrationDraft.value.copy(
        username = username,
        freeFireUid = freeFireUid,
        phone = phone,
        upiId = upiId,
        referralCode = referralCode,
      )
  }

  fun openRegisterScreen() {
    _errorMessage.value = null
    _showRegisterScreen.value = true
  }

  fun backToLoginScreen() {
    _errorMessage.value = null
    _showRegisterScreen.value = false
  }

  fun consumePendingAutoSubmit(): RegistrationDraft? {
    val current = _registrationDraft.value
    if (!current.pendingAutoSubmit) return null
    _registrationDraft.value = current.copy(pendingAutoSubmit = false)
    return current
  }

  fun clearRegistrationFlowState() {
    _showRegisterScreen.value = false
    _registrationDraft.value = RegistrationDraft()
    _errorMessage.value = null
  }

  fun showMessage(msg: String) {
    _errorMessage.value = msg
  }

  fun clearError() {
    _errorMessage.value = null
  }

  fun signOut(
    credentialManager: CredentialManager,
    onComplete: () -> Unit = {},
  ) {
    viewModelScope.launch {
      clearRegistrationFlowState()
      authRepository.signOut(credentialManager)
      onComplete()
    }
  }
}
