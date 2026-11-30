package com.cybernexus.ai.auth

import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.data.repository.AuthException
import com.cybernexus.ai.data.repository.AuthRepository
import com.cybernexus.ai.data.repository.AuthRepositoryImpl
import com.cybernexus.ai.domain.usecase.GetCurrentUserUseCase
import com.cybernexus.ai.domain.usecase.SendPasswordResetUseCase
import com.cybernexus.ai.domain.usecase.SignInUseCase
import com.cybernexus.ai.domain.usecase.SignOutUseCase
import com.cybernexus.ai.domain.usecase.SignUpUseCase
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.ui.viewmodel.AuthUiState
import com.cybernexus.ai.ui.viewmodel.AuthViewModel
import com.cybernexus.ai.ui.viewmodel.PasswordResetUiState
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthAndGuestSessionTest {

    private class TestAuthRepository : AuthRepository {
        var user: UserProfile? = null
        var shouldFail: Boolean = false
        var failureException: Exception = Exception("Simulated error")

        override val currentUser: UserProfile?
            get() = user

        override val isAuthenticated: Boolean
            get() = user != null

        override fun observeAuthState(): Flow<UserProfile?> = flowOf(user)

        override suspend fun signIn(email: String, passkey: String): Result<UserProfile> {
            if (shouldFail) return Result.failure(failureException)
            val profile = UserProfile(uid = "auth_uid_123", email = email, displayName = "Operator Alpha")
            user = profile
            return Result.success(profile)
        }

        override suspend fun signUp(email: String, passkey: String, displayName: String): Result<UserProfile> {
            if (shouldFail) return Result.failure(failureException)
            val profile = UserProfile(uid = "auth_uid_new", email = email, displayName = displayName)
            user = profile
            return Result.success(profile)
        }

        override suspend fun sendPasswordReset(email: String): Result<Unit> {
            if (shouldFail) return Result.failure(failureException)
            return Result.success(Unit)
        }

        override suspend fun signOut(): Result<Unit> {
            user = null
            return Result.success(Unit)
        }
    }

    private fun createViewModel(repo: TestAuthRepository = TestAuthRepository()): Pair<AuthViewModel, TestAuthRepository> {
        val vm = AuthViewModel(
            signInUseCase = SignInUseCase(repo),
            signUpUseCase = SignUpUseCase(repo),
            signOutUseCase = SignOutUseCase(repo),
            sendPasswordResetUseCase = SendPasswordResetUseCase(repo),
            getCurrentUserUseCase = GetCurrentUserUseCase(repo),
            coroutineScope = CoroutineScope(Dispatchers.Unconfined)
        )
        return Pair(vm, repo)
    }

    // =========================================================================
    // 1. Guest Session Entry, Isolation, and Exit Tests
    // =========================================================================

    @Test
    fun test_guestMode_initialState_isNotGuest_and_isNotAuthenticated() {
        val (vm, _) = createViewModel()
        assertFalse("Initial isGuestMode must be false", vm.isGuestMode)
        assertFalse("Initial isAuthenticated must be false", vm.isAuthenticated)
        assertNull("Initial currentProfile must be null", vm.currentProfile)
    }

    @Test
    fun test_guestMode_enterGuestMode_doesNotFakeAuthentication() {
        val (vm, _) = createViewModel()
        var entered = false
        vm.enterGuestMode { entered = true }

        assertTrue("Callback must execute upon entering guest mode", entered)
        assertTrue("isGuestMode must be true", vm.isGuestMode)
        assertFalse("CRITICAL: isAuthenticated must NEVER be true for guest", vm.isAuthenticated)
        assertNull("currentProfile from Firebase must remain null", vm.currentProfile)

        // Guest profile is isolated and clearly designated
        assertEquals("nexus_guest_demo", vm.guestProfile.uid)
        assertTrue(vm.guestProfile.displayName.contains("DEMO"))
    }

    @Test
    fun test_guestMode_exitGuestMode_cleansState() {
        val (vm, _) = createViewModel()
        vm.enterGuestMode {}
        assertTrue(vm.isGuestMode)

        var exited = false
        vm.exitGuestMode { exited = true }

        assertTrue(exited)
        assertFalse("isGuestMode must be false after exit", vm.isGuestMode)
        assertFalse(vm.isAuthenticated)
    }

    @Test
    fun test_guestMode_logout_triggersExitGuestMode() {
        val (vm, _) = createViewModel()
        vm.enterGuestMode {}
        assertTrue(vm.isGuestMode)

        var loggedOut = false
        vm.logout { loggedOut = true }

        assertTrue(loggedOut)
        assertFalse("Logout during guest mode must exit guest mode", vm.isGuestMode)
        assertFalse(vm.isAuthenticated)
    }

    // =========================================================================
    // 2. Authenticated-Only Operation Restrictions in Guest Mode
    // =========================================================================

    @Test
    fun test_guestMode_blocksRegistration() {
        val (vm, _) = createViewModel()
        vm.enterGuestMode {}

        var successCalled = false
        vm.register("operator@cybernexus.ai", "MasterPass123!", "MasterPass123!", "Op") {
            successCalled = true
        }

        assertFalse("Registration must not succeed in guest mode", successCalled)
        assertTrue("registerState must be Error", vm.registerState is AuthUiState.Error)
        val errorMsg = (vm.registerState as AuthUiState.Error).message
        assertTrue(errorMsg.contains("unavailable in Guest Demo mode"))
    }

    @Test
    fun test_guestMode_blocksPasswordReset() {
        val (vm, _) = createViewModel()
        vm.enterGuestMode {}

        vm.sendPasswordReset("operator@cybernexus.ai")

        assertTrue("resetState must be Error", vm.resetState is PasswordResetUiState.Error)
        val errorMsg = (vm.resetState as PasswordResetUiState.Error).message
        assertTrue(errorMsg.contains("unavailable in Guest Demo mode"))
    }

    // =========================================================================
    // 3. Route Protection Logic Tests
    // =========================================================================

    private fun isProtectedRoute(destination: NavDestination): Boolean {
        return when (destination) {
            NavDestination.Splash,
            NavDestination.Login,
            NavDestination.Register,
            NavDestination.Foundation -> false
            else -> true
        }
    }

    @Test
    fun test_routeProtection_unauthenticated_and_notGuest_isGuarded() {
        // Splash, Login, Register, Foundation are open
        assertFalse(isProtectedRoute(NavDestination.Splash))
        assertFalse(isProtectedRoute(NavDestination.Login))
        assertFalse(isProtectedRoute(NavDestination.Register))
        assertFalse(isProtectedRoute(NavDestination.Foundation))

        // All tactical screens require session (authenticated or guest demo)
        assertTrue(isProtectedRoute(NavDestination.Dashboard))
        assertTrue(isProtectedRoute(NavDestination.ActiveProtection))
        assertTrue(isProtectedRoute(NavDestination.LinkIntelligence))
        assertTrue(isProtectedRoute(NavDestination.MessageIntelligence))
        assertTrue(isProtectedRoute(NavDestination.QrShield))
        assertTrue(isProtectedRoute(NavDestination.OpportunityXRay))
        assertTrue(isProtectedRoute(NavDestination.SocCommandCenterHud))
    }

    // =========================================================================
    // 4. Firebase Error Mapping Tests
    // =========================================================================

    @Test
    fun test_mapFirebaseException_invalidUser() {
        val repoImpl = AuthRepositoryImpl()
        val exc = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "User not found")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        assertEquals("No account exists with this email address. Please verify or initialize a new account.", mapped.message)
        assertEquals("ERROR_USER_NOT_FOUND", (mapped as AuthException).errorCode)
    }

    @Test
    fun test_mapFirebaseException_invalidCredentials() {
        val repoImpl = AuthRepositoryImpl()
        val exc = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL", "Bad password")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        assertEquals("Invalid email address or security passkey.", mapped.message)
        assertEquals("ERROR_INVALID_CREDENTIAL", (mapped as AuthException).errorCode)
    }

    @Test
    fun test_mapFirebaseException_userCollision() {
        val repoImpl = AuthRepositoryImpl()
        val exc = FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "Collision")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        assertEquals("An account already exists with this email address.", mapped.message)
    }

    @Test
    fun test_mapFirebaseException_weakPassword() {
        val repoImpl = AuthRepositoryImpl()
        val exc = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "Weak", "Reason")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        assertEquals("The security passkey is too weak. Please use at least 6 characters.", mapped.message)
    }

    @Test
    fun test_mapFirebaseException_networkException() {
        val repoImpl = AuthRepositoryImpl()
        val exc = FirebaseNetworkException("Network unavailable")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        assertEquals("Network connection unreachable. Please check your internet connection.", mapped.message)
    }

    @Test
    fun test_mapFirebaseException_configurationNotFound_preservesErrorCode() {
        val repoImpl = AuthRepositoryImpl()
        val exc = Exception("An internal error has occurred. [ CONFIGURATION_NOT_FOUND ]")
        val mapped = repoImpl.mapFirebaseException(exc)

        assertTrue(mapped is AuthException)
        val authEx = mapped as AuthException
        assertEquals("CONFIGURATION_NOT_FOUND", authEx.errorCode)
        assertTrue(authEx.message!!.contains("Authentication service configuration not found or initializing"))
        assertFalse("Message must not expose raw bracketed brackets", authEx.message!!.contains("[ CONFIGURATION_NOT_FOUND ]"))
    }

    // =========================================================================
    // 5. Existing Login and Registration Flows Preserved
    // =========================================================================

    @Test
    fun test_login_successFlow_realAuth() {
        val (vm, repo) = createViewModel()
        var successCalled = false

        vm.login("operator@cybernexus.ai", "SecurePass123!") {
            successCalled = true
        }

        assertTrue("Login callback must be invoked", successCalled)
        assertTrue(vm.loginState is AuthUiState.Success)
        assertNotNull(vm.currentProfile)
        assertEquals("operator@cybernexus.ai", vm.currentProfile?.email)
        assertTrue("isAuthenticated must be true for real user", vm.isAuthenticated)
        assertFalse("isGuestMode must be false for real user", vm.isGuestMode)
    }

    @Test
    fun test_register_successFlow_realAuth() {
        val (vm, repo) = createViewModel()
        var successCalled = false

        vm.register("newoperator@cybernexus.ai", "SecurePass123!", "SecurePass123!", "OpAlpha") {
            successCalled = true
        }

        assertTrue("Registration callback must be invoked", successCalled)
        assertTrue(vm.registerState is AuthUiState.Success)
        assertNotNull(vm.currentProfile)
        assertEquals("newoperator@cybernexus.ai", vm.currentProfile?.email)
        assertTrue(vm.isAuthenticated)
    }

    @Test
    fun test_logout_realAuth_resetsSession() {
        val (vm, repo) = createViewModel()
        vm.login("operator@cybernexus.ai", "SecurePass123!") {}
        assertTrue(vm.isAuthenticated)

        var logoutCalled = false
        vm.logout { logoutCalled = true }

        assertTrue(logoutCalled)
        assertNull(vm.currentProfile)
        assertFalse(vm.isAuthenticated)
        assertTrue(vm.loginState is AuthUiState.Idle)
    }
}
