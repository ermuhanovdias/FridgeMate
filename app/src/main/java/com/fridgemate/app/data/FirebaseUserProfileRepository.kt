package com.fridgemate.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseUserProfileRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val users = db.collection("users")

    fun observeProfile(userId: String, fallbackEmail: String): Flow<UserProfile> = callbackFlow {
        val listener = users.document(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val profile = snapshot?.toUserProfile(userId, fallbackEmail)
                ?: UserProfile(userId = userId, email = fallbackEmail)
            trySend(profile)
        }
        awaitClose { listener.remove() }
    }

    suspend fun ensureProfile(userId: String, email: String, displayName: String) {
        try {
            val ref = users.document(userId)
            val snapshot = ref.get().await()
            if (snapshot.exists()) return
            ref.set(
                mapOf(
                    "email" to email,
                    "displayName" to displayName.ifBlank { "Пользователь" },
                    "status" to "Кулинар",
                    "notificationsEnabled" to true,
                    "languageCode" to "ru",
                    "privacyLevel" to UserProfile.PRIVACY_STANDARD,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {
            // Profile bootstrap failed — UI still works with local defaults
        }
    }

    suspend fun updateProfileFields(userId: String, fields: Map<String, Any>) {
        try {
            val payload = fields.toMutableMap()
            payload["updatedAt"] = System.currentTimeMillis()
            users.document(userId).set(payload, SetOptions.merge()).await()
        } catch (_: Exception) {
            // Ignore — caller shows error message
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUserProfile(
        userId: String,
        fallbackEmail: String
    ): UserProfile = UserProfile(
        userId = userId,
        email = getString("email") ?: fallbackEmail,
        displayName = getString("displayName").orEmpty(),
        status = getString("status") ?: "Кулинар",
        notificationsEnabled = getBoolean("notificationsEnabled") ?: true,
        languageCode = getString("languageCode") ?: "ru",
        privacyLevel = getString("privacyLevel") ?: UserProfile.PRIVACY_STANDARD
    )
}
