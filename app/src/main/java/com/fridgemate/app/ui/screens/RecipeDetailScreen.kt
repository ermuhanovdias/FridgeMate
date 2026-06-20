package com.fridgemate.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.i18n.localizeRemembered
import com.fridgemate.app.ui.viewmodel.RecipeViewModel
import com.fridgemate.app.ui.viewmodel.ShoppingViewModel
import com.fridgemate.app.ui.utils.recipeEmoji
import com.fridgemate.app.ui.utils.recipeGradientColors
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onNavigateBack: () -> Unit,
    recipeViewModel: RecipeViewModel = viewModel(),
    shoppingViewModel: ShoppingViewModel = viewModel()
) {
    val recipe by recipeViewModel.currentRecipe.collectAsState()
    val isFavorite by recipeViewModel.isFavorite.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val userId = Firebase.auth.currentUser?.uid ?: ""
    val s = LocalAppStrings.current

    val orange = Color(0xFFE85D04)
    val bg = Color(0xFFF8F6F4)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)
    val cardColor = Color(0xFFFFFFFF)

    LaunchedEffect(recipeId) {
        recipeViewModel.loadRecipeById(recipeId)
        if (userId.isNotEmpty()) {
            recipeViewModel.checkIsFavorite(userId, recipeId)
        }
    }

    Scaffold(
        containerColor = bg,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.padding(16.dp))
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        recipe?.localizeRemembered()?.title ?: s.recipeFallback,
                        maxLines = 1,
                        fontWeight = FontWeight.Bold,
                        color = dark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = dark)
                    }
                },
                actions = {
                    if (userId.isNotEmpty()) {
                        IconButton(onClick = { recipeViewModel.toggleFavorite(userId, recipeId) }) {
                            Icon(
                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                null,
                                tint = if (isFavorite) orange else gray
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cardColor)
            )
        }
    ) { padding ->
        if (recipe == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orange)
            }
            return@Scaffold
        }

        val r = recipe!!.localizeRemembered()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Hero image
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val fallbackContent = @Composable {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        recipeGradientColors(r.category) + listOf(
                                            recipeGradientColors(r.category).last().copy(alpha = 0.5f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(recipeEmoji(r.category), fontSize = 90.sp)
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
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(orange.copy(alpha = 0.9f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(r.category, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(r.difficulty, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            // Info row
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Text(r.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = dark)
                    Spacer(Modifier.height(8.dp))
                    Text(r.description, fontSize = 14.sp, color = gray, lineHeight = 20.sp)
                    Spacer(Modifier.height(14.dp))

                    // Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(icon = "⭐", value = String.format("%.1f", r.rating), label = s.ratingLabel)
                        StatCard(icon = "⏱", value = "${r.cookTime}", label = s.minLabel)
                        StatCard(icon = "🔥", value = "${r.calories}", label = s.kcalLabel)
                        StatCard(icon = "🥘", value = r.cuisine.take(5), label = s.cuisineLabel)
                    }
                }
            }

            // Add to shopping list button
            item {
                Button(
                    onClick = {
                        if (userId.isNotEmpty()) {
                            shoppingViewModel.addIngredients(userId, r.title, r.ingredients)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = s.ingredientsAdded,
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
                ) {
                    Icon(Icons.Default.ShoppingCart, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.addToShoppingList, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(24.dp))
            }

            // Ingredients
            item {
                Text(
                    s.ingredientsSection,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = dark,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
            }

            items(r.ingredients.size) { index ->
                val ing = r.ingredients[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(orange)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(ing.name, fontSize = 14.sp, color = dark)
                    }
                    Text(ing.quantity, fontSize = 13.sp, color = gray, fontWeight = FontWeight.Medium)
                }
            }

            item { Spacer(Modifier.height(24.dp)) }

            // Steps
            item {
                Text(
                    s.cookingStepsSection,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = dark,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
            }

            itemsIndexed(r.steps) { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(orange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        step.description,
                        fontSize = 14.sp,
                        color = dark,
                        lineHeight = 21.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(icon: String, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(icon, fontSize = 18.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
        Text(label, fontSize = 10.sp, color = Color(0xFF6B6B6B))
    }
}
