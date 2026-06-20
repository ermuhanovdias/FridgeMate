package com.fridgemate.app.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class FirebaseRecipeRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val recipes = db.collection("recipes")
    private val daily = db.collection("daily_recipe")
    private val searchMetrics = db.collection("recipe_search_metrics")
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private fun todayDateKey(): String = LocalDate.now().format(dateFormatter)

    private fun DocumentSnapshot.toRecipeWithId(): Recipe? {
        val recipe = toObject(Recipe::class.java) ?: return null
        return recipe.copy(id = id)
    }

    fun getRecipes(): Flow<List<Recipe>> = callbackFlow {
        val listener = recipes.addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val list = snapshot?.documents?.mapNotNull { doc -> doc.toRecipeWithId() } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    fun getPopularRecipes(): Flow<List<Recipe>> = callbackFlow {
        val listener = recipes.whereEqualTo("popular", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val list = snapshot?.documents?.mapNotNull { it.toRecipeWithId() } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getRecipeById(id: String): Recipe? {
        return try {
            recipes.document(id).get().await().toRecipeWithId()
        } catch (e: Exception) { null }
    }

    suspend fun searchRecipes(query: String): List<Recipe> {
        return try {
            val snapshot = recipes.get().await()
            val all = snapshot.documents.mapNotNull { it.toRecipeWithId() }
            RecipeSearch.filterByName(all, query)
        } catch (e: Exception) { emptyList() }
    }

    suspend fun searchByIngredients(ingredientNames: List<String>): List<Recipe> {
        return try {
            val snapshot = recipes.get().await()
            val all = snapshot.documents.mapNotNull { it.toRecipeWithId() }
            RecipeSearch.filterByIngredients(all, ingredientNames)
        } catch (e: Exception) { emptyList() }
    }

    /**
     * User opened this recipe from the search screen after running a search (text or ingredients).
     * Stored in [recipe_search_metrics] as [clickCount]; catalog [recipes] documents are unchanged.
     */
    suspend fun recordSearchResultClick(recipe: Recipe) {
        if (recipe.id.isBlank()) return
        try {
            searchMetrics.document(recipe.id).set(
                mapOf(
                    "clickCount" to FieldValue.increment(1),
                    "title" to recipe.title
                ),
                SetOptions.merge()
            ).await()
        } catch (_: Exception) {
            // Best-effort analytics
        }
    }

    suspend fun getRandomRecipe(): Recipe? {
        return try {
            val snapshot = recipes.get().await()
            val all = snapshot.documents.mapNotNull { it.toRecipeWithId() }
            if (all.isEmpty()) null else all[Random.nextInt(all.size)]
        } catch (e: Exception) { null }
    }

    suspend fun getDailyRecipe(): Recipe? = refreshDailyRecipeForToday()

    /**
     * Ensures the daily recipe document matches today's date.
     * Picks a new recipe at 00:00 or on first access after the date changes.
     */
    suspend fun refreshDailyRecipeForToday(): Recipe? {
        return try {
            val todayKey = todayDateKey()
            val docRef = daily.document("today")
            val doc = docRef.get().await()
            val storedDate = doc.getString("date")
            val storedId = doc.getString("recipeId")

            if (storedDate == todayKey && !storedId.isNullOrBlank()) {
                getRecipeById(storedId)?.let { return it }
            }

            val snapshot = recipes.get().await()
            val all = snapshot.documents.mapNotNull { it.toRecipeWithId() }
            if (all.isEmpty()) return null

            val picked = pickRecipeForDate(all, todayKey)
            docRef.set(
                mapOf(
                    "recipeId" to picked.id,
                    "date" to todayKey,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            picked
        } catch (e: Exception) {
            getRandomRecipe()
        }
    }

    private fun pickRecipeForDate(all: List<Recipe>, dateKey: String): Recipe {
        val random = Random(dateKey.hashCode().toLong())
        return all[random.nextInt(all.size)]
    }

    /**
     * Replaces the entire `recipes` collection when [RecipeCatalogSeed.VERSION] is newer than
     * `app_config/recipes.catalogVersion`. Uses stable document IDs so content updates stay predictable.
     */
    suspend fun syncRecipeCatalog() {
        try {
            val metaRef = db.collection("app_config").document("recipes")
            val metaSnap = metaRef.get().await()
            val current = metaSnap.getLong("catalogVersion") ?: 0L
            if (current >= RecipeCatalogSeed.VERSION) return

            while (true) {
                val page = recipes.limit(450).get().await()
                if (page.isEmpty) break
                val batch = db.batch()
                page.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }

            RecipeCatalogSeed.recipes.chunked(450).forEach { chunk ->
                val writeBatch = db.batch()
                chunk.forEach { (id, data) ->
                    @Suppress("UNCHECKED_CAST")
                    writeBatch.set(recipes.document(id), data as Map<String, Any>)
                }
                writeBatch.commit().await()
            }

            metaRef.set(
                mapOf(
                    "catalogVersion" to RecipeCatalogSeed.VERSION,
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()

            daily.document("today").set(
                mapOf(
                    "recipeId" to RecipeCatalogSeed.DEFAULT_DAILY_RECIPE_ID,
                    "date" to todayDateKey(),
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()
        } catch (_: Exception) {
            // Catalog sync failed — app continues with existing remote data
        }
    }
}
