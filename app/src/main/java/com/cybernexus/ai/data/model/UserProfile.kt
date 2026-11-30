package com.cybernexus.ai.data.model

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue

/**
 * Clean data model representing an authenticated user profile in CYBERNEXUS AI.
 * Stored in Firestore under the 'users' collection with documentId == Firebase Auth UID.
 */
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Converts the UserProfile into a map for Firestore persistence.
     * Passwords and sensitive local data are strictly excluded.
     */
    fun toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "uid" to uid,
            "email" to email,
            "displayName" to displayName,
            "createdAt" to createdAt,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    companion object {
        /**
         * Safely builds a UserProfile from a Firestore DocumentSnapshot.
         */
        fun fromDocument(doc: DocumentSnapshot): UserProfile? {
            if (!doc.exists()) return null
            return UserProfile(
                uid = doc.getString("uid") ?: doc.id,
                email = doc.getString("email") ?: "",
                displayName = doc.getString("displayName") ?: "",
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getTimestamp("updatedAt")?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
    }
}
