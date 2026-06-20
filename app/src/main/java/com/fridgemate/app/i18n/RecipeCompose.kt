package com.fridgemate.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.fridgemate.app.data.Recipe
import com.fridgemate.app.data.forLanguage

@Composable
fun Recipe.localizeRemembered(): Recipe {
    val lang = LocalAppStrings.current.languageCode
    return remember(
        id,
        lang,
        title,
        titleEn,
        titleKk,
        description,
        descriptionEn,
        descriptionKk,
        category,
        categoryEn,
        categoryKk,
        cuisine,
        cuisineEn,
        cuisineKk,
        difficulty,
        difficultyEn,
        difficultyKk,
        ingredients,
        ingredientsEn,
        ingredientsKk,
        steps,
        stepsEn,
        stepsKk
    ) {
        forLanguage(lang)
    }
}
