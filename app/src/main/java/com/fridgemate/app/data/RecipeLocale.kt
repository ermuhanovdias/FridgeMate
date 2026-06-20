package com.fridgemate.app.data

/**
 * Picks localized recipe fields from Firestore (titleEn, titleKk, …).
 * Falls back to Russian base fields when a translation is missing.
 */
fun Recipe.forLanguage(languageCode: String): Recipe = when (normalizeLanguage(languageCode)) {
    "en" -> copy(
        title = titleEn.ifBlank { title },
        description = descriptionEn.ifBlank { description },
        category = categoryEn.ifBlank { category },
        cuisine = cuisineEn.ifBlank { cuisine },
        difficulty = difficultyEn.ifBlank { difficulty },
        ingredients = ingredientsEn.ifEmpty { ingredients },
        steps = stepsEn.ifEmpty { steps }
    )
    "kk" -> copy(
        title = titleKk.ifBlank { title },
        description = descriptionKk.ifBlank { description },
        category = categoryKk.ifBlank { category },
        cuisine = cuisineKk.ifBlank { cuisine },
        difficulty = difficultyKk.ifBlank { difficulty },
        ingredients = ingredientsKk.ifEmpty { ingredients },
        steps = stepsKk.ifEmpty { steps }
    )
    else -> this
}

fun List<Recipe>.forLanguage(languageCode: String): List<Recipe> =
    map { it.forLanguage(languageCode) }

private fun normalizeLanguage(code: String): String = when (code.lowercase()) {
    "kk", "kz" -> "kk"
    "en" -> "en"
    else -> "ru"
}
