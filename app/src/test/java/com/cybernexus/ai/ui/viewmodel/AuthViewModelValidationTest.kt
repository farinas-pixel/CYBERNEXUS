package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.data.repository.AuthRepository
import com.cybernexus.ai.domain.usecase.GetCurrentUserUseCase
import com.cybernexus.ai.domain.usecase.SendPasswordResetUseCase
import com.cybernexus.ai.domain.usecase.SignInUseCase
import com.cybernexus.ai.domain.usecase.SignOutUseCase
import com.cybernexus.ai.domain.usecase.SignUpUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelValidationTest {

    private class FakeAuthRepository : AuthRepository {
        var user: UserProfile? = null

        override val currentUser: UserProfile?
            get() = user

        override val isAuthenticated: Boolean
            get() = user != null

        override fun observeAuthState(): Flow<UserProfile?> = flowOf(user)

        override suspend fun signIn(email: String, passkey: String): Result<UserProfile> =
            Result.success(UserProfile("u1", email, "Op"))

        override suspend fun signUp(email: String, passkey: String, displayName: String): Result<UserProfile> =
            Result.success(UserProfile("u1", email, displayName))

        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)

        override suspend fun signOut(): Result<Unit> = Result.success(Unit)
    }

    private fun createViewModel(): AuthViewModel {
        val repo = FakeAuthRepository()
        return AuthViewModel(
            signInUseCase = SignInUseCase(repo),
            signUpUseCase = SignUpUseCase(repo),
            signOutUseCase = SignOutUseCase(repo),
            sendPasswordResetUseCase = SendPasswordResetUseCase(repo),
            getCurrentUserUseCase = GetCurrentUserUseCase(repo),
            coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        )
    }

    @Test
    fun test_login_validation_emptyEmail() {
        val vm = createViewModel()
        vm.login("", "pass123") {}
        assertTrue(vm.loginState is AuthUiState.Error)
        assertEquals("Please enter your operator email address.", (vm.loginState as AuthUiState.Error).message)
    }

    @Test
    fun test_login_validation_emptyPasskey() {
        val vm = createViewModel()
        vm.login("admin@cybernexus.ai", "") {}
        assertTrue(vm.loginState is AuthUiState.Error)
        assertEquals("Please enter your security passkey.", (vm.loginState as AuthUiState.Error).message)
    }

    @Test
    fun test_register_validation_invalidEmail() {
        val vm = createViewModel()
        vm.register("notanemail", "Pass123!", "Pass123!", "Operator") {}
        assertTrue(vm.registerState is AuthUiState.Error)
        assertEquals("Please enter a valid email address.", (vm.registerState as AuthUiState.Error).message)
    }

    @Test
    fun test_register_validation_shortPasskey() {
        val vm = createViewModel()
        vm.register("operator@cybernexus.ai", "12345", "12345", "Operator") {}
        assertTrue(vm.registerState is AuthUiState.Error)
        assertEquals("Passkey must be at least 6 characters in length.", (vm.registerState as AuthUiState.Error).message)
    }

    @Test
    fun test_register_validation_mismatchedPasskey() {
        val vm = createViewModel()
        vm.register("operator@cybernexus.ai", "Pass123456", "PassMismatch", "Operator") {}
        assertTrue(vm.registerState is AuthUiState.Error)
        assertEquals("Passkeys do not match. Please verify.", (vm.registerState as AuthUiState.Error).message)
    }

    @Test
    fun test_resetPassword_validation_invalidEmail() {
        val vm = createViewModel()
        vm.sendPasswordReset("invalidemail")
        assertTrue(vm.resetState is PasswordResetUiState.Error)
        assertEquals("Please enter a valid email address.", (vm.resetState as PasswordResetUiState.Error).message)
    }

    @Test
    fun test_clearErrors() {
        val vm = createViewModel()
        vm.login("", "") {}
        assertTrue(vm.loginState is AuthUiState.Error)
        vm.clearLoginError()
        assertEquals(AuthUiState.Idle, vm.loginState)

        vm.register("", "", "", "") {}
        assertTrue(vm.registerState is AuthUiState.Error)
        vm.clearRegisterError()
        assertEquals(AuthUiState.Idle, vm.registerState)

        vm.sendPasswordReset("")
        assertTrue(vm.resetState is PasswordResetUiState.Error)
        vm.clearResetState()
        assertEquals(PasswordResetUiState.Idle, vm.resetState)
    }
}
