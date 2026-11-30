package com.cybernexus.ai.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.domain.usecase.GetCurrentUserUseCase
import com.cybernexus.ai.domain.usecase.SendPasswordResetUseCase
import com.cybernexus.ai.domain.usecase.SignInUseCase
import com.cybernexus.ai.domain.usecase.SignOutUseCase
import com.cybernexus.ai.domain.usecase.SignUpUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val profile: UserProfile) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

sealed interface PasswordResetUiState {
    data object Idle : PasswordResetUiState
    data object Loading : PasswordResetUiState
    data class Success(val message: String) : PasswordResetUiState
    data class Error(val message: String) : PasswordResetUiState
}

/**
 * ViewModel managing Firebase Authentication state, input validation,
 * session status, and password reset flows.
 */
class AuthViewModel(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    var loginState by mutableStateOf<AuthUiState>(AuthUiState.Idle)
        private set

    var registerState by mutableStateOf<AuthUiState>(AuthUiState.Idle)
        private set

    var resetState by mutableStateOf<PasswordResetUiState>(PasswordResetUiState.Idle)
        private set

    var currentProfile by mutableStateOf<UserProfile?>(getCurrentUserUseCase())
        private set

    var isGuestMode by mutableStateOf(false)
        private set

    val guestProfile: UserProfile = UserProfile(
        uid = "nexus_guest_demo",
        email = "demo.operator@cybernexus.ai",
        displayName = "Guest Operator [DEMO]"
    )

    val isAuthenticated: Boolean
        get() = currentProfile != null

    fun enterGuestMode(onSuccess: () -> Unit) {
        isGuestMode = true
        loginState = AuthUiState.Idle
        registerState = AuthUiState.Idle
        onSuccess()
    }

    fun exitGuestMode(onExit: () -> Unit) {
        isGuestMode = false
        loginState = AuthUiState.Idle
        registerState = AuthUiState.Idle
        onExit()
    }

    init {
        scope.launch {
            getCurrentUserUseCase.observeAuthState().collect { profile ->
                currentProfile = profile
            }
        }
    }

    fun login(email: String, passkey: String, onSuccess: () -> Unit) {
        if (loginState is AuthUiState.Loading) return

        val cleanEmail = email.trim()
        val cleanPasskey = passkey.trim()

        if (cleanEmail.isEmpty()) {
            loginState = AuthUiState.Error("Please enter your operator email address.")
            return
        }
        if (cleanPasskey.isEmpty()) {
            loginState = AuthUiState.Error("Please enter your security passkey.")
            return
        }

        loginState = AuthUiState.Loading
        scope.launch {
            val result = signInUseCase(cleanEmail, cleanPasskey)
            result.onSuccess { profile ->
                currentProfile = profile
                loginState = AuthUiState.Success(profile)
                onSuccess()
            }.onFailure { error ->
                loginState = AuthUiState.Error(error.message ?: "Authentication failed.")
            }
        }
    }

    fun register(
        email: String,
        passkey: String,
        confirmPasskey: String,
        handle: String,
        onSuccess: () -> Unit
    ) {
        if (registerState is AuthUiState.Loading) return

        val cleanEmail = email.trim()
        val cleanPasskey = passkey.trim()
        val cleanConfirm = confirmPasskey.trim()
        val cleanHandle = handle.trim()

        if (isGuestMode) {
            registerState = AuthUiState.Error("Registration is unavailable in Guest Demo mode. Please exit demo to create a real account.")
            return
        }

        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            registerState = AuthUiState.Error("Please enter a valid email address.")
            return
        }
        if (cleanPasskey.length < 6) {
            registerState = AuthUiState.Error("Passkey must be at least 6 characters in length.")
            return
        }
        if (cleanPasskey != cleanConfirm) {
            registerState = AuthUiState.Error("Passkeys do not match. Please verify.")
            return
        }

        registerState = AuthUiState.Loading
        scope.launch {
            val result = signUpUseCase(cleanEmail, cleanPasskey, cleanHandle)
            result.onSuccess { profile ->
                currentProfile = profile
                registerState = AuthUiState.Success(profile)
                onSuccess()
            }.onFailure { error ->
                registerState = AuthUiState.Error(error.message ?: "Registration failed.")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (resetState is PasswordResetUiState.Loading) return

        val cleanEmail = email.trim()
        if (isGuestMode) {
            resetState = PasswordResetUiState.Error("Password reset is unavailable in Guest Demo mode.")
            return
        }

        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            resetState = PasswordResetUiState.Error("Please enter a valid email address.")
            return
        }

        resetState = PasswordResetUiState.Loading
        scope.launch {
            val result = sendPasswordResetUseCase(cleanEmail)
            result.onSuccess {
                resetState = PasswordResetUiState.Success(
                    "Password reset email sent to $cleanEmail. Check your inbox."
                )
            }.onFailure { error ->
                resetState = PasswordResetUiState.Error(error.message ?: "Failed to send reset email.")
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        if (isGuestMode) {
            exitGuestMode(onLoggedOut)
            return
        }
        scope.launch {
            signOutUseCase()
            currentProfile = null
            loginState = AuthUiState.Idle
            registerState = AuthUiState.Idle
            resetState = PasswordResetUiState.Idle
            onLoggedOut()
        }
    }

    fun clearLoginError() {
        if (loginState is AuthUiState.Error) loginState = AuthUiState.Idle
    }

    fun clearRegisterError() {
        if (registerState is AuthUiState.Error) registerState = AuthUiState.Idle
    }

    fun clearResetState() {
        resetState = PasswordResetUiState.Idle
    }
}
