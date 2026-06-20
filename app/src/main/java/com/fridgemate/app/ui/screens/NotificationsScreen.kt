package com.fridgemate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.ui.components.CookHelpCard
import com.fridgemate.app.ui.components.ExpirationStatus
import com.fridgemate.app.ui.components.ProductCardContent
import com.fridgemate.app.ui.viewmodel.ProductViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigateBack: () -> Unit,
    onProductClick: (String) -> Unit = {}
) {
    val viewModel: ProductViewModel = viewModel(factory = ProductViewModel.Factory)

    val expiringProducts by viewModel.expiringProducts.collectAsState(initial = emptyList())
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Expiring Soon") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        if (expiringProducts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No products expiring in the next 7 days.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(expiringProducts) { product ->
                    val daysUntil = (product.expirationDate - System.currentTimeMillis()) / TimeUnit.DAYS.toMillis(1)
                    CookHelpCard(onClick = { onProductClick(product.id) }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ProductCardContent(
                                name = product.name,
                                quantity = "${product.quantity} ${product.unit}",
                                expirationStatus = when {
                                    daysUntil < 0 -> ExpirationStatus.Expired
                                    daysUntil <= 3 -> ExpirationStatus.Soon
                                    else -> ExpirationStatus.Ok
                                }
                            )
                            Text(
                                text = "Expires: ${dateFormat.format(Date(product.expirationDate))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


