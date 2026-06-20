package com.fridgemate.app.data

import com.google.firebase.firestore.DocumentId

data class ShoppingItem(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val ingredient: String = "",
    val quantity: String = "",
    val checked: Boolean = false,
    /** Empty for manually added items. */
    val recipeTitle: String = "",
    /** Shared id for ingredients added from one recipe. */
    val groupId: String = ""
) {
    val isFromRecipe: Boolean get() = groupId.isNotBlank()
}
