package com.fridgemate.app.ui.utils

import androidx.compose.ui.graphics.Color

/**
 * Returns an emoji based on the recipe category.
 */
fun recipeEmoji(category: String): String = when {
    category.contains("Завтрак", ignoreCase = true) -> "🍳"
    category.contains("Суп", ignoreCase = true) -> "🍲"
    category.contains("Салат", ignoreCase = true) -> "🥗"
    category.contains("Закуск", ignoreCase = true) -> "🥐"
    category.contains("Десерт", ignoreCase = true) -> "🍰"
    category.contains("Паста", ignoreCase = true) || category.contains("Итал", ignoreCase = true) -> "🍝"
    else -> "🍽️"
}

/**
 * Returns a pair of gradient colors based on the recipe category.
 */
fun recipeGradientColors(category: String): List<Color> = when {
    category.contains("Завтрак", ignoreCase = true) -> listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))
    category.contains("Суп", ignoreCase = true) -> listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB))
    category.contains("Салат", ignoreCase = true) -> listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
    category.contains("Закуск", ignoreCase = true) -> listOf(Color(0xFFFCE4EC), Color(0xFFF8BBD9))
    category.contains("Десерт", ignoreCase = true) -> listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7))
    else -> listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3))
}
