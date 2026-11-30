package com.cybernexus.ai.data.repository

import com.cybernexus.ai.core.util.await
import com.cybernexus.ai.data.model.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Authentication and User Profile Repository contract.
 */
interface AuthRepository {
    val currentUser: UserProfile?
    val isAuthenticated: Boolean
    fun observeAuthState(): Flow<UserProfile?>
    suspend fun signIn(email: String, passkey: String): Result<UserProfile>
    suspend fun signUp(email: String, passkey: String, displayName: String): Result<UserProfile>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
}

/**
 * Production implementation of [AuthRepository] integrating Firebase Authentication
 * and Cloud Firestore.
 */
class AuthRepositoryImpl(
    auth: FirebaseAuth? = null,
    store: FirebaseFirestore? = null
) : AuthRepository {
    private val firebaseAuth: FirebaseAuth by lazy { auth ?: FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { store ?: FirebaseFirestore.getInstance() }

    override val currentUser: UserProfile?
        get() {
            val user = firebaseAuth.currentUser ?: return null
            return UserProfile(
                uid = user.uid,
                email = user.email ?: "",
                displayName = user.displayName ?: ""
            )
        }

    override val isAuthenticated: Boolean
        get() = firebaseAuth.currentUser != null

    override fun observeAuthState(): Flow<UserProfile?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                trySend(
                    UserProfile(
                        uid = user.uid,
                        email = user.email ?: "",
                        displayName = user.displayName ?: ""
                    )
                )
            } else {
                trySend(null)
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, passkey: String): Result<UserProfile> {
        val cleanEmail = email.trim()
        val cleanPasskey = passkey.trim()

        if (cleanEmail.isEmpty()) {
            return Result.failure(IllegalArgumentException("Email address cannot be empty."))
        }
        if (cleanPasskey.isEmpty()) {
            return Result.failure(IllegalArgumentException("Security passkey cannot be empty."))
        }

        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(cleanEmail, cleanPasskey).await()
            val user = authResult.user ?: throw IllegalStateException("Firebase user was null after successful sign in.")

            // Fetch or construct profile from Firestore
            val profileDoc = try {
                firestore.collection(USERS_COLLECTION).document(user.uid).get().await()
            } catch (e: Exception) {
                null
            }

            val profile = profileDoc?.let { UserProfile.fromDocument(it) } ?: UserProfile(
                uid = user.uid,
                email = user.email ?: cleanEmail,
                displayName = user.displayName ?: cleanEmail.substringBefore("@")
            )

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(mapFirebaseException(e))
        }
    }

    override suspend fun signUp(
        email: String,
        passkey: String,
        displayName: String
    ): Result<UserProfile> {
        val cleanEmail = email.trim()
        val cleanPasskey = passkey.trim()
        val cleanName = displayName.trim().ifEmpty { cleanEmail.substringBefore("@") }

        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanPasskey.length < 6) {
            return Result.failure(IllegalArgumentException("Passkey must be at least 6 characters in length."))
        }

        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, cleanPasskey).await()
            val user = authResult.user ?: throw IllegalStateException("Firebase user was null after creation.")

            // Update Firebase Auth display name
            try {
                val profileUpdates = userProfileChangeRequest {
                    this.displayName = cleanName
                }
                user.updateProfile(profileUpdates).await()
            } catch (_: Exception) {
                // Non-critical if Auth profile update fails; Firestore profile will hold it
            }

            // Create initial Firestore user profile document
            val userProfile = UserProfile(
                uid = user.uid,
                email = cleanEmail,
                displayName = cleanName,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Persist document using authenticated UID as Document ID (R3 compliance)
            firestore.collection(USERS_COLLECTION)
                .document(user.uid)
                .set(userProfile.toFirestoreMap())
                .await()

            Result.success(userProfile)
        } catch (e: Exception) {
            Result.failure(mapFirebaseException(e))
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }

        return try {
            firebaseAuth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(mapFirebaseException(e))
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    internal fun mapFirebaseException(e: Exception): Exception {
        val errorCode = (e as? FirebaseAuthException)?.errorCode
        val rawMsg = e.message ?: e.localizedMessage ?: ""

        val userFriendlyMessage = when {
            e is FirebaseAuthWeakPasswordException ->
                "The security passkey is too weak. Please use at least 6 characters."
            e is FirebaseAuthInvalidUserException ->
                "No account exists with this email address. Please verify or initialize a new account."
            e is FirebaseAuthInvalidCredentialsException ->
                "Invalid email address or security passkey."
            e is FirebaseAuthUserCollisionException ->
                "An account already exists with this email address."
            e is FirebaseNetworkException ->
                "Network connection unreachable. Please check your internet connection."
            errorCode == "ERROR_OPERATION_NOT_ALLOWED" ->
                "Email/Password sign-in is disabled or pending activation in Firebase Console."
            errorCode == "ERROR_TOO_MANY_REQUESTS" ->
                "Too many failed login attempts. Session temporarily rate-limited for security."
            errorCode == "ERROR_USER_DISABLED" ->
                "This operator account has been administratively disabled."
            errorCode == "ERROR_CONFIGURATION_NOT_FOUND" || rawMsg.contains("CONFIGURATION_NOT_FOUND") ->
                "Authentication service configuration not found or initializing. If Email/Password was recently enabled in Firebase Console, propagation may take a few minutes."
            rawMsg.contains("app-check", ignoreCase = true) || rawMsg.contains("attestation", ignoreCase = true) ->
                "Security attestation verification failed. Please verify device integrity and network connectivity."
            else ->
                e.localizedMessage ?: "Authentication operation failed."
        }

        return AuthException(
            message = userFriendlyMessage,
            errorCode = errorCode ?: if (rawMsg.contains("CONFIGURATION_NOT_FOUND")) "CONFIGURATION_NOT_FOUND" else null,
            cause = e
        )
    }

    companion object {
        const val USERS_COLLECTION = "users"
    }
}

/**
 * Structured exception for authentication failures, capturing a user-facing error message
 * while preserving the internal Firebase error code for diagnostics without exposing sensitive data.
 */
class AuthException(
    message: String,
    val errorCode: String? = null,
    cause: Throwable? = null
) : Exception(message, cause)
