package com.fridgemate.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

private val OrangePrimary = Color(0xFFFF6B35)
private val OrangeLight = Color(0xFFFF8C5A)
private val OrangeDark = Color(0xFFE5522A)
private val BackgroundGray = Color(0xFFF8F8F8)
private val CardWhite = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF222222)
private val TextGray = Color(0xFF888888)
private val DividerColor = Color(0xFFEEEEEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    onRecipeClick: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val viewModel: RecipeViewModel = viewModel()

    val allRecipes by viewModel.allRecipes.collectAsState()
    val s = LocalAppStrings.current

    var isFilterOpen by remember { mutableStateOf(false) }
    val selectedDishTypes = remember { mutableStateListOf<String>() }
    val selectedCuisines = remember { mutableStateListOf<String>() }

    val dishTypes = listOf("Завтраки", "Супы", "Салаты", "Закуски", "Основные блюда")
    val cuisines = listOf("Русская", "Американская", "Итальянская", "Японская", "Средиземноморская", "Европейская")

    val filteredRecipes = remember(allRecipes, selectedDishTypes.toList(), selectedCuisines.toList()) {
        allRecipes.filter { recipe ->
            (selectedDishTypes.isEmpty() || recipe.category in selectedDishTypes) &&
            (selectedCuisines.isEmpty() || recipe.cuisine in selectedCuisines)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        Scaffold(
            containerColor = BackgroundGray,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            s.recipesScreenTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = OrangePrimary
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back, tint = TextDark)
                        }
                    },
                    actions = {
                        IconButton(onClick = { isFilterOpen = !isFilterOpen }) {
                            Box {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = s.filters,
                                    tint = if (isFilterOpen) OrangePrimary else TextDark
                                )
                                if (selectedDishTypes.isNotEmpty() || selectedCuisines.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(OrangePrimary, CircleShape)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite, titleContentColor = TextDark)
                )
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.allRecipes, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp))
                        Text("${filteredRecipes.size} ${s.recipesCount}", style = MaterialTheme.typography.bodySmall.copy(color = TextGray))
                    }

                    if (filteredRecipes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LocalDining, null, modifier = Modifier.size(64.dp), tint = OrangePrimary.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(s.recipesNotFound, style = MaterialTheme.typography.bodyLarge.copy(color = TextGray))
                                TextButton(onClick = { selectedDishTypes.clear(); selectedCuisines.clear() }) {
                                    Text(s.resetFilters, color = OrangePrimary)
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredRecipes, key = { it.id }) { recipe ->
                                RecipeGridCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isFilterOpen,
                    enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)),
                    exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(250))
                ) {
                    FilterSidebar(
                        dishTypes = dishTypes,
                        cuisines = cuisines,
                        selectedDishTypes = selectedDishTypes,
                        selectedCuisines = selectedCuisines,
                        onDishTypeToggle = { if (it in selectedDishTypes) selectedDishTypes.remove(it) else selectedDishTypes.add(it) },
                        onCuisineToggle = { if (it in selectedCuisines) selectedCuisines.remove(it) else selectedCuisines.add(it) },
                        onClear = { selectedDishTypes.clear(); selectedCuisines.clear() },
                        onApply = { isFilterOpen = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeGridCard(recipe: Recipe, onClick: () -> Unit) {
    val r = recipe.localizeRemembered()
    val s = LocalAppStrings.current
    var isFavorite by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                val fallbackContent = @Composable {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(brush = Brush.linearGradient(colors = recipeGradientColors(r.category))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = recipeEmoji(r.category), fontSize = 42.sp)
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
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                        .background(color = OrangePrimary.copy(alpha = 0.85f), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = r.category, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
                IconButton(
                    onClick = { isFavorite = !isFavorite },
                    modifier = Modifier.align(Alignment.TopEnd).size(32.dp)
                ) {
                    Icon(Icons.Default.Favorite, null, tint = if (isFavorite) OrangePrimary else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(r.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 13.sp), maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { Text("★", fontSize = 10.sp, color = Color(0xFFFFD700)) }
                    Text(" ${String.format("%.1f", r.rating)}", fontSize = 10.sp, color = TextGray)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧂", fontSize = 12.sp); Text("${r.ingredients.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark); Text(s.ingredientsAbbr, fontSize = 9.sp, color = TextGray)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏱", fontSize = 12.sp); Text("${r.cookTime}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark); Text(s.minLabel, fontSize = 9.sp, color = TextGray)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔥", fontSize = 12.sp); Text("${r.calories}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark); Text(s.kcalLabel, fontSize = 9.sp, color = TextGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSidebar(
    dishTypes: List<String>, cuisines: List<String>,
    selectedDishTypes: List<String>, selectedCuisines: List<String>,
    onDishTypeToggle: (String) -> Unit, onCuisineToggle: (String) -> Unit,
    onClear: () -> Unit, onApply: () -> Unit
) {
    val s = LocalAppStrings.current
    Surface(modifier = Modifier.widthIn(min = 220.dp, max = 260.dp).fillMaxHeight(), color = CardWhite, shadowElevation = 8.dp, shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().background(brush = Brush.horizontalGradient(listOf(OrangeDark, OrangePrimary))).padding(16.dp)) {
                Text(s.filterParamsTitle, style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
            }
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                item { Text(s.dishType, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = TextDark), modifier = Modifier.padding(bottom = 4.dp)) }
                items(dishTypes.size) { index ->
                    val type = dishTypes[index]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onDishTypeToggle(type) }.padding(vertical = 2.dp)) {
                        Checkbox(checked = type in selectedDishTypes, onCheckedChange = { onDishTypeToggle(type) }, colors = CheckboxDefaults.colors(checkedColor = OrangePrimary, uncheckedColor = TextGray), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(type, style = MaterialTheme.typography.bodyMedium.copy(color = TextDark), fontSize = 13.sp)
                    }
                }
                item { HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp)) }
                item { Text(s.cuisineType, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = TextDark), modifier = Modifier.padding(bottom = 4.dp)) }
                items(cuisines.size) { index ->
                    val cuisine = cuisines[index]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onCuisineToggle(cuisine) }.padding(vertical = 2.dp)) {
                        Checkbox(checked = cuisine in selectedCuisines, onCheckedChange = { onCuisineToggle(cuisine) }, colors = CheckboxDefaults.colors(checkedColor = OrangePrimary, uncheckedColor = TextGray), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(cuisine, style = MaterialTheme.typography.bodyMedium.copy(color = TextDark), fontSize = 13.sp)
                    }
                }
            }
            HorizontalDivider(color = DividerColor)
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onClear, modifier = Modifier.weight(1f)) { Text(s.clearBtn, color = TextGray, fontSize = 13.sp) }
                Card(onClick = onApply, modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = OrangePrimary), shape = RoundedCornerShape(8.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(s.applyBtn, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
