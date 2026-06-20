package com.fridgemate.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseFavoriteRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val favorites = db.collection("favorites")

    fun getFavorites(userId: String): Flow<List<Favorite>> = callbackFlow {
        val listener = favorites
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val list = snapshot?.documents?.mapNotNull { it.toObject(Favorite::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addFavorite(userId: String, recipeId: String): String {
        return try {
            val fav = hashMapOf("userId" to userId, "recipeId" to recipeId)
            val ref = favorites.add(fav).await()
            ref.id
        } catch (e: Exception) { "" }
    }

    suspend fun removeFavorite(favoriteId: String) {
        try {
            favorites.document(favoriteId).delete().await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun getFavoriteId(userId: String, recipeId: String): String? {
        return try {
            val snapshot = favorites
                .whereEqualTo("userId", userId)
                .whereEqualTo("recipeId", recipeId)
                .get().await()
            snapshot.documents.firstOrNull()?.id
        } catch (e: Exception) { null }
    }

    suspend fun isFavorite(userId: String, recipeId: String): Boolean {
        return getFavoriteId(userId, recipeId) != null
    }
}
