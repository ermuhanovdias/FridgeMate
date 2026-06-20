package com.fridgemate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgemate.app.data.Favorite
import com.fridgemate.app.data.FirebaseFavoriteRepository
import com.fridgemate.app.data.FirebaseRecipeRepository
import com.fridgemate.app.data.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FavoriteViewModel : ViewModel() {

    private val favRepo = FirebaseFavoriteRepository()
    private val recipeRepo = FirebaseRecipeRepository()

    private val _favoriteRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val favoriteRecipes: StateFlow<List<Recipe>> = _favoriteRecipes.asStateFlow()

    private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private var loadFavoritesJob: Job? = null

    fun loadFavorites(userId: String) {
        loadFavoritesJob?.cancel()
        loadFavoritesJob = viewModelScope.launch {
            _isLoading.value = true
            favRepo.getFavorites(userId)
                .catch { e -> _isLoading.value = false }
                .collect { favs ->
                    _favorites.value = favs
                    // Fetch recipe details for each favorite
                val recipes = favs.mapNotNull { fav ->
                    recipeRepo.getRecipeById(fav.recipeId)
                }
                _favoriteRecipes.value = recipes
                _isLoading.value = false
            }
        }
    }

    fun removeFavorite(userId: String, recipeId: String) {
        viewModelScope.launch {
            val favId = favRepo.getFavoriteId(userId, recipeId)
            if (favId != null) {
                favRepo.removeFavorite(favId)
            }
        }
    }
}
