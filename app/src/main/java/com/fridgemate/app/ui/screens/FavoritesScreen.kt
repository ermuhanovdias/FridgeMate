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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.fridgemate.app.ui.viewmodel.FavoriteViewModel
import com.fridgemate.app.ui.utils.recipeEmoji
import com.fridgemate.app.ui.utils.recipeGradientColors
import coil.compose.SubcomposeAsyncImage
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onRecipeClick: (String) -> Unit,
    viewModel: FavoriteViewModel = viewModel()
) {
    val favoriteRecipes by viewModel.favoriteRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val userId = Firebase.auth.currentUser?.uid ?: ""
    val s = LocalAppStrings.current

    val orange = Color(0xFFE85D04)
    val bg = Color(0xFFF8F6F4)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) viewModel.loadFavorites(userId)
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(s.favoritesTitle, fontWeight = FontWeight.Bold, color = dark)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orange)
            }
            return@Scaffold
        }

        if (favoriteRecipes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("❤️", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(s.favoritesEmptyTitle, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = dark)
                    Spacer(Modifier.height(8.dp))
                    Text(s.favoritesEmptyHint, fontSize = 14.sp, color = gray)
                }
            }
            return@Scaffold
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(favoriteRecipes, key = { it.id }) { recipe ->
                FavoriteRecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) },
                    onRemove = { viewModel.removeFavorite(userId, recipe.id) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteRecipeCard(recipe: Recipe, onClick: () -> Unit, onRemove: () -> Unit) {
    val r = recipe.localizeRemembered()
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

                androidx.compose.material3.IconButton(
                    onClick = onRemove,
                    modifier = Modifier.align(Alignment.TopEnd).size(36.dp)
                ) {
                    Icon(Icons.Default.Favorite, null, tint = orange, modifier = Modifier.size(20.dp))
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
                    Text("⏱ ${r.cookTime}м", fontSize = 11.sp, color = Color(0xFF6B6B6B))
                }
            }
        }
    }
}
