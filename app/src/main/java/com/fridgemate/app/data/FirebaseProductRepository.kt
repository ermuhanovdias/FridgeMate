package com.fridgemate.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseProductRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val collection = db.collection("products")

    fun getAllProducts(): Flow<List<Product>> = callbackFlow {
        val listener = collection
            .orderBy("expirationDate")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    fun getExpiringProducts(daysAhead: Int): Flow<List<Product>> = callbackFlow {
        val maxDate = System.currentTimeMillis() + (daysAhead * 24 * 60 * 60 * 1000L)
        val listener = collection
            .whereLessThanOrEqualTo("expirationDate", maxDate)
            .orderBy("expirationDate")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getProductById(id: String): Product? {
        return try {
            collection.document(id).get().await().toObject(Product::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun getProductsByCategory(category: String): Flow<List<Product>> = callbackFlow {
        val listener = collection
            .whereEqualTo("category", category)
            .orderBy("expirationDate")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    suspend fun insertProduct(product: Product): String {
        return try {
            val ref = collection.add(product).await()
            ref.id
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun updateProduct(product: Product) {
        if (product.id.isNotEmpty()) {
            collection.document(product.id).set(product).await()
        }
    }

    suspend fun deleteProduct(product: Product) {
        if (product.id.isNotEmpty()) {
            collection.document(product.id).delete().await()
        }
    }

    suspend fun deleteProductById(id: String) {
        if (id.isNotEmpty()) {
            collection.document(id).delete().await()
        }
    }
}
