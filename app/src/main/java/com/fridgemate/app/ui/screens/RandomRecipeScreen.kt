package com.fridgemate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.i18n.localizeRemembered
import com.fridgemate.app.ui.viewmodel.RecipeViewModel
import com.fridgemate.app.ui.utils.recipeEmoji
import com.fridgemate.app.ui.utils.recipeGradientColors
import coil.compose.SubcomposeAsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomRecipeScreen(
    onRecipeClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RecipeViewModel = viewModel()
) {
    val randomRecipe by viewModel.randomRecipe.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val s = LocalAppStrings.current

    val orange = Color(0xFFE85D04)
    val orangeLight = Color(0xFFFF8A3D)
    val bg = Color(0xFFF8F6F4)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)

    LaunchedEffect(Unit) {
        viewModel.loadRandom()
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = { Text(s.randomTitle, fontWeight = FontWeight.Bold, color = dark) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onNavigateBack) {
                        androidx.compose.material3.Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = dark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                Spacer(Modifier.height(24.dp))
                CircularProgressIndicator(color = orange, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text(s.findingRecipe, fontSize = 15.sp, color = gray)
                Spacer(Modifier.height(32.dp))
                return@Column
            }

            Text("🎲", fontSize = 44.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                s.randomTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = dark
            )
            Spacer(Modifier.height(4.dp))
            Text(s.pickedForYou, fontSize = 14.sp, color = gray)
            Spacer(Modifier.height(16.dp))

            if (randomRecipe == null) {
                Text(s.recipesNotFound, color = gray)
            } else {
                val r = randomRecipe!!.localizeRemembered()
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val fallbackContent = @Composable {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(orange.copy(alpha = 0.85f), orangeLight.copy(alpha = 0.7f))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(recipeEmoji(r.category), fontSize = 80.sp)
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
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(r.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = dark)
                                Spacer(Modifier.height(8.dp))
                                Text(r.description, fontSize = 14.sp, color = gray, lineHeight = 20.sp)
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    InfoPill("⏱ ${r.cookTime} ${s.minLabel}")
                                    InfoPill("🔥 ${r.calories} ${s.kcalLabel}")
                                    InfoPill("⭐ ${String.format("%.1f", r.rating)}")
                                }
                                Spacer(Modifier.height(20.dp))
                                Button(
                                    onClick = { onRecipeClick(r.id) },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                                ) {
                                    Text(s.cookThis, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.loadRandom() },
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0))
                                ) {
                                    Text("🎲 ${s.randomRecipeBtn}", fontSize = 15.sp, color = dark)
                                }
                            }
                        }
                    }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun InfoPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF0F0F0))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 12.sp, color = Color(0xFF444444), fontWeight = FontWeight.Medium)
    }
}
