package com.fridgemate.app.data

import kotlinx.coroutines.flow.Flow

class ProductRepository {

    private val firebaseRepo = FirebaseProductRepository()

    fun getAllProducts(): Flow<List<Product>> = firebaseRepo.getAllProducts()

    fun getExpiringProducts(daysAhead: Int): Flow<List<Product>> =
        firebaseRepo.getExpiringProducts(daysAhead)

    suspend fun getProductById(id: String): Product? = firebaseRepo.getProductById(id)

    fun getProductsByCategory(category: String): Flow<List<Product>> =
        firebaseRepo.getProductsByCategory(category)

    suspend fun insertProduct(product: Product): String = firebaseRepo.insertProduct(product)

    suspend fun updateProduct(product: Product) = firebaseRepo.updateProduct(product)

    suspend fun deleteProduct(product: Product) = firebaseRepo.deleteProduct(product)

    suspend fun deleteProductById(id: String) = firebaseRepo.deleteProductById(id)
}

