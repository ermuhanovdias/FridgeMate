package com.fridgemate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.data.Product
import com.fridgemate.app.ui.components.CookHelpCard
import com.fridgemate.app.ui.components.ExpirationStatus
import com.fridgemate.app.ui.components.ProductCardContent
import com.fridgemate.app.ui.viewmodel.ProductViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onAddProduct: () -> Unit,
    onProductClick: (String) -> Unit,
    onRecipesClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    val viewModel: ProductViewModel = viewModel(factory = ProductViewModel.Factory)

    val products by viewModel.allProducts.collectAsState(initial = emptyList())
    val expiringProducts by viewModel.expiringProducts.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text("FridgeMate", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    IconButton(onClick = onRecipesClick) {
                        Icon(Icons.Default.Restaurant, contentDescription = "Recipes")
                    }
                    IconButton(onClick = onNotificationsClick) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProduct,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add product")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (expiringProducts.isNotEmpty()) {
                item {
                    Text(
                        "Expiring soon",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(expiringProducts.take(5)) { product ->
                    CookHelpCard(onClick = { onProductClick(product.id) }) {
                        ProductCardContent(
                            name = product.name,
                            quantity = "${product.quantity} ${product.unit}",
                            expirationStatus = getExpirationStatus(product)
                        )
                    }
                }
            }
            item {
                Text(
                    "All products",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(products) { product ->
                CookHelpCard(onClick = { onProductClick(product.id) }) {
                    ProductCardContent(
                        name = product.name,
                        quantity = "${product.quantity} ${product.unit}",
                        expirationStatus = getExpirationStatus(product)
                    )
                }
            }
        }
    }
}

private fun getExpirationStatus(product: Product): ExpirationStatus {
    val now = System.currentTimeMillis()
    val daysUntilExpiry = (product.expirationDate - now) / TimeUnit.DAYS.toMillis(1)
    return when {
        daysUntilExpiry < 0 -> ExpirationStatus.Expired
        daysUntilExpiry <= 3 -> ExpirationStatus.Soon
        else -> ExpirationStatus.Ok
    }
}
