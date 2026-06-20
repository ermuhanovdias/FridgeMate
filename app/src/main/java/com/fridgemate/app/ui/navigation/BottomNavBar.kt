package com.fridgemate.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.fridgemate.app.i18n.LocalAppStrings

private data class BottomNavEntry(val route: String, val title: String, val icon: ImageVector)

@Composable
fun BottomNavBar(navController: NavHostController) {
    val s = LocalAppStrings.current
    val orange = Color(0xFFE85D04)
    val gray = Color(0xFF999999)

    val items = listOf(
        BottomNavEntry(BottomNavItem.Home, s.navHome, Icons.Default.Home),
        BottomNavEntry(BottomNavItem.Search, s.navSearch, Icons.Default.Search),
        BottomNavEntry(BottomNavItem.Favorites, s.navFavorites, Icons.Default.Favorite),
        BottomNavEntry(BottomNavItem.Shopping, s.navShopping, Icons.Default.ShoppingCart),
        BottomNavEntry(BottomNavItem.Profile, s.navProfile, Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(BottomNavItem.Home) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(item.icon, contentDescription = item.title)
                },
                label = {
                    Text(item.title, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = orange,
                    selectedTextColor = orange,
                    unselectedIconColor = gray,
                    unselectedTextColor = gray,
                    indicatorColor = orange.copy(alpha = 0.12f)
                )
            )
        }
    }
}

object BottomNavItem {
    const val Home = "home"
    const val Search = "search"
    const val Favorites = "favorites"
    const val Shopping = "shopping"
    const val Profile = "profile"
}
