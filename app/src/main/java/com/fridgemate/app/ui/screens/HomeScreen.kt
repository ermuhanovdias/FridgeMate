package com.fridgemate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

private val OrangePrimary = Color(0xFFE85D04)
private val OrangeLight = Color(0xFFFF8A3D)
private val BackgroundColor = Color(0xFFF8F6F4)
private val CardColor = Color(0xFFFFFFFF)
private val Dark = Color(0xFF1A1A1A)
private val Gray = Color(0xFF6B6B6B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onRecipeClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onRandomClick: () -> Unit,
    viewModel: RecipeViewModel = viewModel()
) {
    val popularRecipes by viewModel.popularRecipes.collectAsState()
    val dailyRecipe by viewModel.dailyRecipe.collectAsState()
    val allRecipes by viewModel.allRecipes.collectAsState()
    val displayAllRecipes by viewModel.displayAllRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val s = LocalAppStrings.current

    val categories = listOf(
        s.homeCatBreakfast to "Завтраки",
        s.homeCatSalads to "Салаты",
        s.homeCatSoups to "Супы",
        s.homeCatMain to "Основные блюда",
        s.homeCatSnacks to "Закуски"
    )

    val basePopular = if (popularRecipes.isEmpty()) allRecipes.take(5) else popularRecipes
    val filteredPopular = if (selectedCategory == null) {
        basePopular
    } else {
        basePopular.filter { it.category == selectedCategory }
    }
    val filteredDisplayAll = if (selectedCategory == null) {
        displayAllRecipes
    } else {
        displayAllRecipes.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "FridgeMate",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = OrangePrimary,
                        maxLines = 1
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardColor)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Text(
                    s.homeSubtitle,
                    fontSize = 13.sp,
                    color = Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            // Search bar
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardColor)
                        .clickable { onSearchClick() }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, tint = OrangePrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(s.homeSearchHint, color = Gray, fontSize = 15.sp)
                    }
                }
            }

            // Categories
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { category ->
                        CategoryChip(
                            label = category.first,
                            selected = selectedCategory == category.second,
                            onClick = {
                                selectedCategory = if (selectedCategory == category.second) null else category.second
                            }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Recipe of the day
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.recipeOfDay, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Dark)
                }
                Spacer(Modifier.height(8.dp))

                if (isLoading || dailyRecipe == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2)))),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = OrangePrimary)
                        } else {
                            Text(s.loadingDaily, color = Gray)
                        }
                    }
                } else {
                    DailyRecipeCard(
                        recipe = dailyRecipe!!,
                        onClick = { onRecipeClick(dailyRecipe!!.id) }
                    )
                }
                Spacer(Modifier.height(24.dp))
            }

            // Random recipe button
            item {
                Button(
                    onClick = onRandomClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangePrimary
                    )
                ) {
                    Icon(Icons.Default.Casino, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.randomRecipeBtn, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                }
                Spacer(Modifier.height(24.dp))
            }

            // Popular recipes header
            item {
                Text(
                    s.popularRecipesTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Dark,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
            }

            // Popular recipes horizontal scroll
            item {
                if (filteredPopular.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(s.noPopularInCategory, color = Gray, fontSize = 13.sp)
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredPopular) { recipe ->
                            RecipeSmallCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // All recipes header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (selectedCategory == null) "📋 ${s.allRecipes}" else "📋 $selectedCategory",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Dark
                    )
                    IconButton(onClick = { viewModel.refreshDisplayAllRecipes() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = OrangePrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // All recipes list
            items(filteredDisplayAll) { recipe ->
                RecipeListCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) OrangePrimary else CardColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else Dark
        )
    }
}

@Composable
private fun DailyRecipeCard(recipe: Recipe, onClick: () -> Unit) {
    val r = recipe.localizeRemembered()
    val s = LocalAppStrings.current
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(180.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val fallbackContent = @Composable {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFE85D04).copy(alpha = 0.9f), Color(0xFFFF8A3D).copy(alpha = 0.8f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = recipeEmoji(r.category),
                        fontSize = 72.sp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 20.dp)
                    )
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

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    r.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoBadge("⏱ ${r.cookTime} ${s.minLabel}")
                    InfoBadge("🔥 ${r.calories} ${s.kcalLabel}")
                    InfoBadge("⭐ ${String.format("%.1f", r.rating)}")
                }
            }
        }
    }
}

@Composable
private fun InfoBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RecipeSmallCard(recipe: Recipe, onClick: () -> Unit) {
    val r = recipe.localizeRemembered()
    val s = LocalAppStrings.current
    Card(
        onClick = onClick,
        modifier = Modifier.width(150.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentAlignment = Alignment.Center
            ) {
                val fallbackContent = @Composable {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(recipeGradientColors(r.category))
                            ),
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
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OrangePrimary.copy(alpha = 0.85f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(r.category, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    r.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(12.dp))
                    Text(" ${String.format("%.1f", r.rating)}", fontSize = 11.sp, color = Gray)
                    Text(" · ${r.cookTime} ${s.minLabel}", fontSize = 11.sp, color = Gray)
                }
            }
        }
    }
}

@Composable
private fun RecipeListCard(recipe: Recipe, onClick: () -> Unit) {
    val r = recipe.localizeRemembered()
    val s = LocalAppStrings.current
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                val fallbackContent = @Composable {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(recipeGradientColors(r.category))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(recipeEmoji(r.category), fontSize = 32.sp)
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
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    r.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(r.cuisine, fontSize = 12.sp, color = Gray)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(12.dp))
                        Text(" ${String.format("%.1f", r.rating)}", fontSize = 11.sp, color = Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, null, tint = OrangePrimary, modifier = Modifier.size(12.dp))
                        Text(" ${r.cookTime} ${s.minLabel}", fontSize = 11.sp, color = Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFEF4444), modifier = Modifier.size(12.dp))
                        Text(" ${r.calories} ${s.kcalLabel}", fontSize = 11.sp, color = Gray)
                    }
                }
            }
        }
    }
}
