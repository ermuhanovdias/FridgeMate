package com.fridgemate.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.fridgemate.app.i18n.AppLocaleHelper
import com.fridgemate.app.i18n.AppStrings
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.notifications.NotificationHelper
import com.fridgemate.app.ui.navigation.FridgeMateNavGraph
import com.fridgemate.app.ui.theme.FridgeMateTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val pendingRecipeId = intent?.getStringExtra(NotificationHelper.EXTRA_RECIPE_ID)
        setContent {
            val strings = remember {
                AppStrings.forCode(AppLocaleHelper.getSavedLanguageCode(this))
            }
            CompositionLocalProvider(LocalAppStrings provides strings) {
                FridgeMateTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()
                        FridgeMateNavGraph(
                            navController = navController,
                            pendingRecipeId = pendingRecipeId
                        )
                    }
                }
            }
        }
        intent?.removeExtra(NotificationHelper.EXTRA_RECIPE_ID)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val recipeId = intent.getStringExtra(NotificationHelper.EXTRA_RECIPE_ID)?.trim().orEmpty()
        if (recipeId.isNotEmpty()) {
            recreate()
        }
    }
}
