package com.fridgemate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgemate.app.data.FirebaseShoppingListRepository
import com.fridgemate.app.data.Ingredient
import com.fridgemate.app.data.ShoppingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ShoppingViewModel : ViewModel() {

    private val repo = FirebaseShoppingListRepository()

    private val _items = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val items: StateFlow<List<ShoppingItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private var loadItemsJob: Job? = null

    fun loadItems(userId: String) {
        loadItemsJob?.cancel()
        loadItemsJob = viewModelScope.launch {
            _isLoading.value = true
            repo.getItems(userId)
                .catch { e ->
                    _isLoading.value = false
                    // Можно залогировать ошибку e.printStackTrace()
                }
                .collect { list ->
                    _items.value = list
                    _isLoading.value = false
                }
        }
    }

    fun addItem(userId: String, ingredient: String, quantity: String) {
        viewModelScope.launch {
            repo.addItem(userId, ingredient, quantity)
        }
    }

    fun addIngredients(userId: String, recipeTitle: String, ingredients: List<Ingredient>) {
        viewModelScope.launch {
            repo.addIngredients(userId, recipeTitle, ingredients)
        }
    }

    fun removeGroup(groupId: String) {
        viewModelScope.launch {
            repo.removeGroup(groupId)
        }
    }

    fun toggleChecked(item: ShoppingItem) {
        viewModelScope.launch {
            repo.updateChecked(item.id, !item.checked)
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            repo.removeItem(itemId)
        }
    }

    fun clearAll(userId: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            repo.removeAllItems(userId)
        }
    }
}
