package com.fridgemate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgemate.app.data.FirebaseRecipeRepository
import com.fridgemate.app.data.FirebaseFavoriteRepository
import com.fridgemate.app.data.Recipe
import com.fridgemate.app.data.Ingredient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import com.fridgemate.app.data.RecipeSearch
import com.fridgemate.app.i18n.AppLocaleHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {

    private val recipeRepo = FirebaseRecipeRepository()
    private val favRepo = FirebaseFavoriteRepository()

    private val _allRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val allRecipes: StateFlow<List<Recipe>> = _allRecipes.asStateFlow()

    private val _displayAllRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val displayAllRecipes: StateFlow<List<Recipe>> = _displayAllRecipes.asStateFlow()

    private val _popularRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val popularRecipes: StateFlow<List<Recipe>> = _popularRecipes.asStateFlow()

    private val _dailyRecipe = MutableStateFlow<Recipe?>(null)
    val dailyRecipe: StateFlow<Recipe?> = _dailyRecipe.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Recipe>>(emptyList())
    val searchResults: StateFlow<List<Recipe>> = _searchResults.asStateFlow()

    private val _nameSuggestions = MutableStateFlow<List<String>>(emptyList())
    val nameSuggestions: StateFlow<List<String>> = _nameSuggestions.asStateFlow()

    private val _ingredientSuggestions = MutableStateFlow<List<String>>(emptyList())
    val ingredientSuggestions: StateFlow<List<String>> = _ingredientSuggestions.asStateFlow()

    private val _randomRecipe = MutableStateFlow<Recipe?>(null)
    val randomRecipe: StateFlow<Recipe?> = _randomRecipe.asStateFlow()

    private val _currentRecipe = MutableStateFlow<Recipe?>(null)
    val currentRecipe: StateFlow<Recipe?> = _currentRecipe.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private var loadAllJob: Job? = null
    private var loadPopularJob: Job? = null
    private var searchJob: Job? = null
    private var seedJob: Job? = null
    private var hasSeeded = false

    init {
        loadAll()
        loadPopular()
        loadDaily()
        seedDataIfEmpty()
    }

    fun loadAll() {
        if (loadAllJob?.isActive == true) return
        loadAllJob = viewModelScope.launch {
            _isLoading.value = true
            recipeRepo.getRecipes()
                .catch { e -> _isLoading.value = false }
                .collect { recipes ->
                    _allRecipes.value = recipes
                    if (_displayAllRecipes.value.isEmpty()) {
                        _displayAllRecipes.value = recipes.shuffled().take(25)
                    }
                    _isLoading.value = false
                }
        }
    }

    fun refreshDisplayAllRecipes() {
        _displayAllRecipes.value = _allRecipes.value.shuffled().take(25)
    }

    fun loadPopular() {
        if (loadPopularJob?.isActive == true) return
        loadPopularJob = viewModelScope.launch {
            recipeRepo.getPopularRecipes()
                .catch { e -> }
                .collect { recipes ->
                    _popularRecipes.value = recipes.shuffled().take(25)
                }
        }
    }

    fun loadDaily() {
        viewModelScope.launch {
            _dailyRecipe.value = recipeRepo.getDailyRecipe()
        }
    }

    fun loadRecipeById(id: String) {
        viewModelScope.launch {
            _currentRecipe.value = recipeRepo.getRecipeById(id)
        }
    }

    fun loadRandom() {
        viewModelScope.launch {
            _isLoading.value = true
            _randomRecipe.value = recipeRepo.getRandomRecipe()
            _isLoading.value = false
        }
    }

    fun updateNameSuggestions(query: String) {
        val lang = AppLocaleHelper.languageCodeState.value
        _nameSuggestions.value = RecipeSearch.suggestTitles(_allRecipes.value, query, languageCode = lang)
    }

    fun updateIngredientSuggestions(query: String, alreadySelected: List<String> = emptyList()) {
        val lang = AppLocaleHelper.languageCodeState.value
        val excluded = alreadySelected.map { RecipeSearch.normalize(it) }.toSet()
        _ingredientSuggestions.value = RecipeSearch
            .suggestIngredients(_allRecipes.value, query, languageCode = lang)
            .filter { RecipeSearch.normalize(it) !in excluded }
    }

    fun searchByName(query: String, debounceMs: Long = 0L) {
        val trimmed = query.trim()
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            if (trimmed.isEmpty()) {
                clearSearch()
                return@launch
            }
            _isLoading.value = true
            val lang = AppLocaleHelper.languageCodeState.value
            val catalog = _allRecipes.value
            val results = if (catalog.isNotEmpty()) {
                RecipeSearch.filterByName(catalog, trimmed, lang)
            } else {
                recipeRepo.searchRecipes(trimmed)
            }
            _searchResults.value = results
            _isLoading.value = false
        }
    }

    fun searchByIngredients(ingredients: List<String>, debounceMs: Long = 0L) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            if (ingredients.isEmpty()) {
                clearSearch()
                return@launch
            }
            _isLoading.value = true
            val lang = AppLocaleHelper.languageCodeState.value
            val catalog = _allRecipes.value
            val results = if (catalog.isNotEmpty()) {
                RecipeSearch.filterByIngredients(catalog, ingredients, lang)
            } else {
                recipeRepo.searchByIngredients(ingredients)
            }
            _searchResults.value = results
            _isLoading.value = false
        }
    }

    fun recordSearchResultClick(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepo.recordSearchResultClick(recipe)
        }
    }

    fun checkIsFavorite(userId: String, recipeId: String) {
        viewModelScope.launch {
            _isFavorite.value = favRepo.isFavorite(userId, recipeId)
        }
    }

    fun toggleFavorite(userId: String, recipeId: String) {
        viewModelScope.launch {
            val favId = favRepo.getFavoriteId(userId, recipeId)
            if (favId != null) {
                favRepo.removeFavorite(favId)
                _isFavorite.value = false
            } else {
                favRepo.addFavorite(userId, recipeId)
                _isFavorite.value = true
            }
        }
    }

    fun seedDataIfEmpty() {
        if (hasSeeded || seedJob?.isActive == true) return
        hasSeeded = true
        seedJob = viewModelScope.launch {
            recipeRepo.syncRecipeCatalog()
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
        _nameSuggestions.value = emptyList()
        _ingredientSuggestions.value = emptyList()
    }
}
