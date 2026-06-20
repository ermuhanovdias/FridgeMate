package com.fridgemate.app.data

/**
 * Local recipe search: normalized text, token matching, ingredient AND-logic.
 */
object RecipeSearch {

    fun normalize(text: String): String =
        text.lowercase()
            .trim()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")

    private fun queryTokens(query: String): List<String> =
        normalize(query).split(" ").filter { it.isNotEmpty() }

    fun matchesName(recipe: Recipe, query: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return false

        val haystack = normalize(
            listOf(recipe.title, recipe.description, recipe.category, recipe.cuisine).joinToString(" ")
        )
        val tokens = queryTokens(query)
        if (tokens.isEmpty()) {
            return normalizedQuery.length >= 2 && haystack.contains(normalizedQuery)
        }
        return tokens.all { haystack.contains(it) }
    }

    fun titleScore(recipe: Recipe, query: String): Int {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return 0
        val title = normalize(recipe.title)
        var score = 0
        if (title == normalizedQuery) score += 100
        if (title.startsWith(normalizedQuery)) score += 50
        if (title.contains(normalizedQuery)) score += 25
        queryTokens(query).forEach { token ->
            if (title.contains(token)) score += 10
        }
        return score
    }

    fun filterByName(recipes: List<Recipe>, query: String, languageCode: String = "ru"): List<Recipe> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return recipes
            .forLanguage(languageCode)
            .filter { matchesName(it, trimmed) }
            .sortedByDescending { titleScore(it, trimmed) }
    }

    fun ingredientMatches(ingredientName: String, query: String): Boolean {
        val name = normalize(ingredientName)
        val q = normalize(query)
        if (q.isEmpty()) return false
        if (name.contains(q)) return true
        return name.split(" ").any { word ->
            word.isNotEmpty() && (word.startsWith(q) || q.startsWith(word))
        }
    }

    fun filterByIngredients(
        recipes: List<Recipe>,
        ingredientQueries: List<String>,
        languageCode: String = "ru"
    ): List<Recipe> {
        val terms = ingredientQueries.map { normalize(it) }.filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        return recipes
            .forLanguage(languageCode)
            .filter { recipe ->
                terms.all { term ->
                    recipe.ingredients.any { ingredient -> ingredientMatches(ingredient.name, term) }
                }
            }
            .sortedByDescending { recipe -> countMatchingIngredients(recipe, terms) }
    }

    private fun countMatchingIngredients(recipe: Recipe, terms: List<String>): Int =
        terms.count { term ->
            recipe.ingredients.any { ingredientMatches(it.name, term) }
        }

    fun suggestTitles(
        recipes: List<Recipe>,
        query: String,
        limit: Int = 8,
        languageCode: String = "ru"
    ): List<String> {
        val q = normalize(query)
        if (q.length < 1) return emptyList()
        return recipes
            .forLanguage(languageCode)
            .map { it.title }
            .distinct()
            .filter { normalize(it).contains(q) }
            .sortedWith(compareBy({ normalize(it).indexOf(q).let { if (it < 0) Int.MAX_VALUE else it } }, { it.length }))
            .take(limit)
    }

    fun suggestIngredients(
        recipes: List<Recipe>,
        query: String,
        limit: Int = 8,
        languageCode: String = "ru"
    ): List<String> {
        val q = normalize(query)
        if (q.length < 1) return emptyList()
        return recipes
            .forLanguage(languageCode)
            .flatMap { recipe -> recipe.ingredients.map { it.name } }
            .distinct()
            .filter { ingredientMatches(it, q) }
            .sortedBy { normalize(it).length }
            .take(limit)
    }
}
