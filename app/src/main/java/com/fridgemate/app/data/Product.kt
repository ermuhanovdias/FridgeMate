package com.fridgemate.app.data

import com.google.firebase.firestore.DocumentId

data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val quantity: Double = 0.0,
    val unit: String = "",
    val expirationDate: Long = 0L,
    val category: String = "",
    val notes: String = "",
    val addedDate: Long = System.currentTimeMillis()
)

