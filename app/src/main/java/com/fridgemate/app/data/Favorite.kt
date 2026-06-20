package com.fridgemate.app.data

import com.google.firebase.firestore.DocumentId

data class Favorite(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val recipeId: String = ""
)
