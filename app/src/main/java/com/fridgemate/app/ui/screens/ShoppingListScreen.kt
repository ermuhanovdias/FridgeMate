package com.fridgemate.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.data.ShoppingItem
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.ui.viewmodel.ShoppingViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

private data class ShoppingRecipeGroup(
    val groupId: String,
    val recipeTitle: String,
    val items: List<ShoppingItem>
)

private fun splitShoppingList(items: List<ShoppingItem>): ShoppingListSections {
    val standalonePending = mutableListOf<ShoppingItem>()
    val standaloneDone = mutableListOf<ShoppingItem>()
    val groupsPending = mutableListOf<ShoppingRecipeGroup>()
    val groupsDone = mutableListOf<ShoppingRecipeGroup>()

    items.filter { !it.isFromRecipe }.forEach { item ->
        if (item.checked) standaloneDone += item else standalonePending += item
    }

    items.filter { it.isFromRecipe }
        .groupBy { it.groupId }
        .forEach { (groupId, groupItems) ->
            val title = groupItems.firstOrNull()?.recipeTitle?.ifBlank { "Блюдо" } ?: "Блюдо"
            val group = ShoppingRecipeGroup(groupId, title, groupItems.sortedBy { it.ingredient })
            if (groupItems.any { !it.checked }) groupsPending += group else groupsDone += group
        }

    groupsPending.sortBy { it.recipeTitle }
    groupsDone.sortBy { it.recipeTitle }

    return ShoppingListSections(
        pendingGroups = groupsPending,
        pendingStandalone = standalonePending,
        doneGroups = groupsDone,
        doneStandalone = standaloneDone
    )
}

private data class ShoppingListSections(
    val pendingGroups: List<ShoppingRecipeGroup>,
    val pendingStandalone: List<ShoppingItem>,
    val doneGroups: List<ShoppingRecipeGroup>,
    val doneStandalone: List<ShoppingItem>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingViewModel = viewModel()
) {
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val userId = Firebase.auth.currentUser?.uid ?: ""

    val s = LocalAppStrings.current
    val orange = Color(0xFFE85D04)
    val bg = Color(0xFFF8F6F4)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)

    var showAddDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var newIngredient by remember { mutableStateOf("") }
    var newQuantity by remember { mutableStateOf("") }
    val expandedGroups = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) viewModel.loadItems(userId)
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; newIngredient = ""; newQuantity = "" },
            title = { Text(s.addProductDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newIngredient,
                        onValueChange = { newIngredient = it },
                        label = { Text(s.productNameLabel) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orange, cursorColor = orange)
                    )
                    OutlinedTextField(
                        value = newQuantity,
                        onValueChange = { newQuantity = it },
                        label = { Text(s.productQtyLabel) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orange, cursorColor = orange)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newIngredient.isNotBlank()) {
                            viewModel.addItem(userId, newIngredient.trim(), newQuantity.trim())
                            showAddDialog = false
                            newIngredient = ""
                            newQuantity = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                ) { Text(s.addBtn, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(s.cancel, color = gray)
                }
            }
        )
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text(s.clearListTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(s.clearListMessage, color = gray)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAll(userId)
                        showClearAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC1121F))
                ) { Text(s.deleteAllBtn, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(s.cancel, color = gray)
                }
            }
        )
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = { Text(s.shoppingTitle, fontWeight = FontWeight.Bold, color = dark) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = orange,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = orange)
            }
            return@Scaffold
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(s.shoppingEmptyTitle, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = dark)
                    Spacer(Modifier.height(8.dp))
                    Text(s.shoppingEmptyHint, fontSize = 14.sp, color = gray)
                }
            }
            return@Scaffold
        }

        val sections = splitShoppingList(items)
        val hasPending = sections.pendingGroups.isNotEmpty() || sections.pendingStandalone.isNotEmpty()
        val hasDone = sections.doneGroups.isNotEmpty() || sections.doneStandalone.isNotEmpty()

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hasPending) {
                item {
                    Text(s.needToBuy, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = dark)
                    Spacer(Modifier.height(6.dp))
                }
                items(sections.pendingGroups, key = { "group_${it.groupId}" }) { group ->
                    val expanded = expandedGroups[group.groupId] ?: true
                    RecipeGroupCard(
                        group = group,
                        expanded = expanded,
                        orange = orange,
                        gray = gray,
                        onToggleExpand = {
                            expandedGroups[group.groupId] = !(expandedGroups[group.groupId] ?: true)
                        },
                        onToggleItem = { viewModel.toggleChecked(it) },
                        onDeleteItem = { viewModel.removeItem(it.id) },
                        onDeleteGroup = { viewModel.removeGroup(group.groupId) }
                    )
                }
                items(sections.pendingStandalone, key = { it.id }) { item ->
                    ShoppingItemCard(
                        item = item,
                        orange = orange,
                        onToggle = { viewModel.toggleChecked(item) },
                        onDelete = { viewModel.removeItem(item.id) }
                    )
                }
            }

            if (hasDone) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Text(s.bought, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = gray)
                    Spacer(Modifier.height(6.dp))
                }
                items(sections.doneGroups, key = { "done_group_${it.groupId}" }) { group ->
                    val expanded = expandedGroups["done_${group.groupId}"] ?: false
                    RecipeGroupCard(
                        group = group,
                        expanded = expanded,
                        orange = orange,
                        gray = gray,
                        onToggleExpand = {
                            expandedGroups["done_${group.groupId}"] =
                                !(expandedGroups["done_${group.groupId}"] ?: false)
                        },
                        onToggleItem = { viewModel.toggleChecked(it) },
                        onDeleteItem = { viewModel.removeItem(it.id) },
                        onDeleteGroup = { viewModel.removeGroup(group.groupId) }
                    )
                }
                items(sections.doneStandalone, key = { it.id }) { item ->
                    ShoppingItemCard(
                        item = item,
                        orange = orange,
                        onToggle = { viewModel.toggleChecked(item) },
                        onDelete = { viewModel.removeItem(item.id) }
                    )
                }
            }

            if (items.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showClearAllDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC1121F))
                    ) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.deleteAllBtn, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun RecipeGroupCard(
    group: ShoppingRecipeGroup,
    expanded: Boolean,
    orange: Color,
    gray: Color,
    onToggleExpand: () -> Unit,
    onToggleItem: (ShoppingItem) -> Unit,
    onDeleteItem: (ShoppingItem) -> Unit,
    onDeleteGroup: () -> Unit
) {
    val s = LocalAppStrings.current
    val displayTitle = group.recipeTitle.ifBlank { s.dishFallback }
    val allChecked = group.items.all { it.checked }
    val boughtCount = group.items.count { it.checked }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allChecked) Color(0xFFF5F5F5) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (allChecked) 0.dp else 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        displayTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (allChecked) Color(0xFF999999) else Color(0xFF1A1A1A),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${group.items.size} ${s.ingredientsWord} · ${s.boughtCountLabel} $boughtCount",
                        fontSize = 12.sp,
                        color = gray
                    )
                }
                IconButton(onClick = onDeleteGroup, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(18.dp))
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    tint = orange,
                    modifier = Modifier.size(28.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    group.items.forEachIndexed { index, item ->
                        GroupIngredientRow(
                            item = item,
                            orange = orange,
                            onToggle = { onToggleItem(item) },
                            onDelete = { onDeleteItem(item) }
                        )
                        if (index < group.items.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp),
                                color = Color(0xFFF0F0F0)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupIngredientRow(
    item: ShoppingItem,
    orange: Color,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = orange,
                uncheckedColor = Color(0xFFBBBBBB)
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.ingredient,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (item.checked) Color(0xFF999999) else Color(0xFF1A1A1A),
                textDecoration = if (item.checked) TextDecoration.LineThrough else null
            )
            if (item.quantity.isNotBlank()) {
                Text(
                    item.quantity,
                    fontSize = 12.sp,
                    color = Color(0xFF6B6B6B),
                    textDecoration = if (item.checked) TextDecoration.LineThrough else null
                )
            }
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Delete, null, tint = Color(0xFFDDDDDD), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    orange: Color,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.checked) Color(0xFFF5F5F5) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.checked) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = orange,
                    uncheckedColor = Color(0xFFBBBBBB)
                )
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.ingredient,
                    fontSize = 15.sp,
                    fontWeight = if (item.checked) FontWeight.Normal else FontWeight.Medium,
                    color = if (item.checked) Color(0xFF999999) else Color(0xFF1A1A1A),
                    textDecoration = if (item.checked) TextDecoration.LineThrough else null
                )
                if (item.quantity.isNotBlank()) {
                    Text(
                        item.quantity,
                        fontSize = 13.sp,
                        color = Color(0xFF6B6B6B),
                        textDecoration = if (item.checked) TextDecoration.LineThrough else null
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(18.dp))
            }
        }
    }
}
