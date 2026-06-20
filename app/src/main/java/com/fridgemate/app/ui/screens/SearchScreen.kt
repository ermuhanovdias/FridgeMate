package com.fridgemate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.data.Recipe
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.i18n.localizeRemembered
import com.fridgemate.app.ui.viewmodel.RecipeViewModel
import com.fridgemate.app.ui.utils.recipeEmoji
import com.fridgemate.app.ui.utils.recipeGradientColors
import coil.compose.SubcomposeAsyncImage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onRecipeClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RecipeViewModel = viewModel()
) {
    val searchResults by viewModel.searchResults.collectAsState()
    val allRecipes by viewModel.allRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val nameSuggestions by viewModel.nameSuggestions.collectAsState()
    val ingredientSuggestions by viewModel.ingredientSuggestions.collectAsState()

    var query by rememberSaveable { mutableStateOf("") }
    var ingredientInput by rememberSaveable { mutableStateOf("") }
    val ingredients = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) {
        mutableStateListOf<String>()
    }
    var isIngredientMode by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val s = LocalAppStrings.current
    val orange = Color(0xFFE85D04)
    val bg = Color(0xFFF8F6F4)
    val cardColor = Color(0xFFFFFFFF)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)
    val searchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = dark,
        unfocusedTextColor = dark,
        focusedPlaceholderColor = gray,
        unfocusedPlaceholderColor = gray,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = orange,
        unfocusedBorderColor = Color(0xFFDDDDDD),
        cursorColor = orange
    )

    val trimmedQuery = query.trim()
    val hasNameSearch = !isIngredientMode && trimmedQuery.length >= 2
    val hasIngredientSearch = isIngredientMode && ingredients.isNotEmpty()
    val displayRecipes = when {
        hasNameSearch || hasIngredientSearch -> searchResults
        else -> allRecipes
    }

    LaunchedEffect(query, isIngredientMode) {
        if (!isIngredientMode) {
            viewModel.updateNameSuggestions(query)
            if (trimmedQuery.length >= 2) {
                viewModel.searchByName(trimmedQuery, debounceMs = 300L)
            } else if (trimmedQuery.isEmpty()) {
                viewModel.clearSearch()
            }
        }
    }

    LaunchedEffect(ingredientInput, ingredients.size, isIngredientMode) {
        if (isIngredientMode) {
            viewModel.updateIngredientSuggestions(ingredientInput, ingredients.toList())
            if (ingredients.isNotEmpty()) {
                viewModel.searchByIngredients(ingredients.toList(), debounceMs = 300L)
            } else {
                viewModel.clearSearch()
            }
        }
    }

    fun addIngredientChip(name: String) {
        val value = name.trim()
        if (value.isEmpty()) return
        if (ingredients.none { it.equals(value, ignoreCase = true) }) {
            ingredients.add(value)
        }
        ingredientInput = ""
        viewModel.updateIngredientSuggestions("", ingredients.toList())
        viewModel.searchByIngredients(ingredients.toList())
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = { Text(s.searchTitle, fontWeight = FontWeight.Bold, color = dark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = dark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cardColor)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Mode toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeToggleButton(
                    label = s.searchByName,
                    selected = !isIngredientMode,
                    color = orange,
                    onClick = {
                        isIngredientMode = false
                        ingredients.clear()
                        ingredientInput = ""
                        viewModel.clearSearch()
                    }
                )
                ModeToggleButton(
                    label = s.searchByIngredients,
                    selected = isIngredientMode,
                    color = orange,
                    onClick = {
                        isIngredientMode = true
                        query = ""
                        viewModel.clearSearch()
                    }
                )
            }

            if (!isIngredientMode) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(s.searchPlaceholder, color = gray) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = orange) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (trimmedQuery.length >= 2) viewModel.searchByName(trimmedQuery)
                                focusManager.clearFocus()
                            }
                        ),
                        colors = searchFieldColors,
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = ""; viewModel.clearSearch() }) {
                                    Icon(Icons.Default.Close, null, tint = gray)
                                }
                            }
                        }
                    )
                    if (nameSuggestions.isNotEmpty() && query.isNotBlank()) {
                        SearchSuggestionsPanel(
                            suggestions = nameSuggestions,
                            orange = orange,
                            onSelect = { selected ->
                                query = selected
                                viewModel.updateNameSuggestions(selected)
                                viewModel.searchByName(selected)
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = ingredientInput,
                            onValueChange = { ingredientInput = it },
                            placeholder = { Text(s.addProduct, color = gray) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                addIngredientChip(ingredientInput)
                                focusManager.clearFocus()
                            }),
                            colors = searchFieldColors
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { addIngredientChip(ingredientInput) },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(orange)
                                .size(48.dp)
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                        }
                    }
                    if (ingredientSuggestions.isNotEmpty() && ingredientInput.isNotBlank()) {
                        SearchSuggestionsPanel(
                            suggestions = ingredientSuggestions,
                            orange = orange,
                            onSelect = { selected -> addIngredientChip(selected) }
                        )
                    }
                }

                if (ingredients.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ingredients.toList().forEach { ing ->
                            FilterChip(
                                selected = true,
                                onClick = {
                                    ingredients.remove(ing)
                                    viewModel.updateIngredientSuggestions(ingredientInput, ingredients.toList())
                                    if (ingredients.isEmpty()) {
                                        viewModel.clearSearch()
                                    } else {
                                        viewModel.searchByIngredients(ingredients.toList())
                                    }
                                },
                                label = { Text(ing, fontSize = 13.sp) },
                                trailingIcon = {
                                    Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = orange.copy(alpha = 0.12f),
                                    selectedLabelColor = orange
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }

            // Results count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when {
                        hasNameSearch || hasIngredientSearch -> s.found
                        else -> s.allRecipes
                    },
                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = dark
                )
                Text("${displayRecipes.size} ${s.recipesCount}", fontSize = 13.sp, color = gray)
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = orange)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayRecipes, key = { it.id }) { recipe ->
                        val countsAsSearch = hasNameSearch || hasIngredientSearch
                        SearchRecipeCard(
                            recipe = recipe,
                            onClick = {
                                if (countsAsSearch) viewModel.recordSearchResultClick(recipe)
                                onRecipeClick(recipe.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionsPanel(
    suggestions: List<String>,
    orange: Color,
    onSelect: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            suggestions.forEachIndexed { index, suggestion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(suggestion) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = orange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        suggestion,
                        fontSize = 14.sp,
                        color = Color(0xFF1A1A1A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index < suggestions.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = Color(0xFFF0F0F0)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeToggleButton(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    val bg = if (selected) color else Color(0xFFEEEEEE)
    val textColor = if (selected) Color.White else Color(0xFF555555)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = textColor)
    }
}

@Composable
private fun SearchRecipeCard(recipe: Recipe, onClick: () -> Unit) {
    val r = recipe.localizeRemembered()
    val s = LocalAppStrings.current
    val orange = Color(0xFFE85D04)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                val fallbackContent = @Composable {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(recipeGradientColors(r.category))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(recipeEmoji(r.category), fontSize = 42.sp)
                    }
                }

                if (r.image.isNotEmpty()) {
                    SubcomposeAsyncImage(
                        model = r.image,
                        contentDescription = r.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        loading = { fallbackContent() },
                        error = { fallbackContent() }
                    )
                } else {
                    fallbackContent()
                }

                Box(
                    Modifier.align(Alignment.BottomStart).padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(orange.copy(alpha = 0.85f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(r.category, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    r.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("⭐ ${String.format("%.1f", r.rating)}", fontSize = 11.sp, color = Color(0xFF6B6B6B))
                    Text("⏱ ${r.cookTime} ${s.minLabel}", fontSize = 11.sp, color = Color(0xFF6B6B6B))
                    Text("🔥 ${r.calories}", fontSize = 11.sp, color = Color(0xFF6B6B6B))
                }
            }
        }
    }
}
