package com.cybernexus.ai.domain.usecase

import com.cybernexus.ai.data.model.UserProfile
import com.cybernexus.ai.data.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, passkey: String): Result<UserProfile> {
        return repository.signIn(email, passkey)
    }
}

class SignUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        email: String,
        passkey: String,
        displayName: String
    ): Result<UserProfile> {
        return repository.signUp(email, passkey, displayName)
    }
}

class SendPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): Result<Unit> {
        return repository.sendPasswordReset(email)
    }
}

class SignOutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.signOut()
    }
}

class GetCurrentUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(): UserProfile? {
        return repository.currentUser
    }

    fun observeAuthState(): Flow<UserProfile?> {
        return repository.observeAuthState()
    }
}
