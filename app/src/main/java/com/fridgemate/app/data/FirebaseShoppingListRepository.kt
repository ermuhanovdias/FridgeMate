package com.fridgemate.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseShoppingListRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val shoppingList = db.collection("shopping_list")

    fun getItems(userId: String): Flow<List<ShoppingItem>> = callbackFlow {
        val listener = shoppingList
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val list = snapshot?.documents?.mapNotNull { it.toObject(ShoppingItem::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addItem(userId: String, ingredient: String, quantity: String) {
        try {
            val item = hashMapOf(
                "userId" to userId,
                "ingredient" to ingredient,
                "quantity" to quantity,
                "checked" to false,
                "recipeTitle" to "",
                "groupId" to ""
            )
            shoppingList.add(item).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun updateChecked(itemId: String, checked: Boolean) {
        try {
            shoppingList.document(itemId).update("checked", checked).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun removeItem(itemId: String) {
        try {
            shoppingList.document(itemId).delete().await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun addIngredients(
        userId: String,
        recipeTitle: String,
        ingredients: List<Ingredient>
    ) {
        if (ingredients.isEmpty()) return
        val groupId = java.util.UUID.randomUUID().toString()
        try {
            for (ing in ingredients) {
                val item = hashMapOf(
                    "userId" to userId,
                    "ingredient" to ing.name,
                    "quantity" to ing.quantity,
                    "checked" to false,
                    "recipeTitle" to recipeTitle,
                    "groupId" to groupId
                )
                shoppingList.add(item).await()
            }
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun removeGroup(groupId: String) {
        try {
            val snapshot = shoppingList.whereEqualTo("groupId", groupId).get().await()
            if (snapshot.isEmpty) return
            val batch = db.batch()
            snapshot.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun removeAllItems(userId: String) {
        try {
            while (true) {
                val page = shoppingList.whereEqualTo("userId", userId).limit(450).get().await()
                if (page.isEmpty) break
                val batch = db.batch()
                page.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
        } catch (e: Exception) { /* ignore */ }
    }
}
