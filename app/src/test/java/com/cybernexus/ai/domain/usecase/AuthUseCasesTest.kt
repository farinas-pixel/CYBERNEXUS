package com.cybernexus.ai.domain.usecase

import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.data.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {

    private class FakeAuthRepository : AuthRepository {
        var user: UserProfile? = null
        var shouldFail: Boolean = false
        var failureMessage: String = "Simulated error"

        override val currentUser: UserProfile?
            get() = user

        override val isAuthenticated: Boolean
            get() = user != null

        override fun observeAuthState(): Flow<UserProfile?> = flowOf(user)

        override suspend fun signIn(email: String, passkey: String): Result<UserProfile> {
            if (shouldFail) return Result.failure(Exception(failureMessage))
            val profile = UserProfile(uid = "fake_uid", email = email, displayName = "Operator")
            user = profile
            return Result.success(profile)
        }

        override suspend fun signUp(email: String, passkey: String, displayName: String): Result<UserProfile> {
            if (shouldFail) return Result.failure(Exception(failureMessage))
            val profile = UserProfile(uid = "fake_uid", email = email, displayName = displayName)
            user = profile
            return Result.success(profile)
        }

        override suspend fun sendPasswordReset(email: String): Result<Unit> {
            if (shouldFail) return Result.failure(Exception(failureMessage))
            return Result.success(Unit)
        }

        override suspend fun signOut(): Result<Unit> {
            user = null
            return Result.success(Unit)
        }
    }

    @Test
    fun test_signInUseCase_success() = runBlocking {
        val repo = FakeAuthRepository()
        val useCase = SignInUseCase(repo)

        val result = useCase("operator@cybernexus.ai", "MasterPass123!")

        assertTrue(result.isSuccess)
        assertEquals("operator@cybernexus.ai", result.getOrNull()?.email)
        assertEquals(result.getOrNull(), repo.currentUser)
    }

    @Test
    fun test_signInUseCase_failure() = runBlocking {
        val repo = FakeAuthRepository().apply {
            shouldFail = true
            failureMessage = "Invalid credentials"
        }
        val useCase = SignInUseCase(repo)

        val result = useCase("bad@cybernexus.ai", "wrongpass")

        assertTrue(result.isFailure)
        assertEquals("Invalid credentials", result.exceptionOrNull()?.message)
    }

    @Test
    fun test_signUpUseCase_success() = runBlocking {
        val repo = FakeAuthRepository()
        val useCase = SignUpUseCase(repo)

        val result = useCase("newuser@cybernexus.ai", "Pass12345", "CyberAgent")

        assertTrue(result.isSuccess)
        assertEquals("newuser@cybernexus.ai", result.getOrNull()?.email)
        assertEquals("CyberAgent", result.getOrNull()?.displayName)
    }

    @Test
    fun test_sendPasswordResetUseCase_success() = runBlocking {
        val repo = FakeAuthRepository()
        val useCase = SendPasswordResetUseCase(repo)

        val result = useCase("reset@cybernexus.ai")

        assertTrue(result.isSuccess)
    }

    @Test
    fun test_signOutUseCase_clearsCurrentUser() = runBlocking {
        val repo = FakeAuthRepository().apply {
            user = UserProfile(uid = "123", email = "active@cybernexus.ai", displayName = "Active")
        }
        val useCase = SignOutUseCase(repo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertNull(repo.currentUser)
    }

    @Test
    fun test_getCurrentUserUseCase_returnsCurrentProfile() {
        val expected = UserProfile(uid = "u1", email = "lead@cybernexus.ai", displayName = "Lead")
        val repo = FakeAuthRepository().apply { user = expected }
        val useCase = GetCurrentUserUseCase(repo)

        val result = useCase()

        assertEquals(expected, result)
    }
}
