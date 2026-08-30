package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.navigation.WishJinnyApp
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.WishJinnyTheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: WishJinnyAppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appContainer = WishJinnyAppContainer(applicationContext)

        setContent {
            val themeConfig by appContainer.themeRepository.getThemeConfigFlow().collectAsState(initial = CustomThemeConfig())
            val navController = rememberNavController()

            WishJinnyTheme(customConfig = themeConfig) {
                WishJinnyApp(
                    appContainer = appContainer,
                    navController = navController
                )
            }

            // Handle Deep Links (Wishjinny.com)
            intent?.data?.let { uri ->
                handleDeepLink(uri, navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun handleDeepLink(uri: Uri, navController: androidx.navigation.NavController) {
        val path = uri.path ?: return
        when {
            path.startsWith("/product/") -> {
                val productId = path.substringAfter("/product/")
                if (productId.isNotEmpty()) {
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                }
            }
            path.startsWith("/orders") -> {
                navController.navigate(Screen.Orders.route)
            }
            path.startsWith("/track/") -> {
                val orderId = path.substringAfter("/track/")
                if (orderId.isNotEmpty()) {
                    navController.navigate(Screen.OrderTracking.createRoute(orderId))
                }
            }
            path.startsWith("/cart") -> {
                navController.navigate(Screen.Cart.route)
            }
            path.startsWith("/search") -> {
                val cat = uri.getQueryParameter("category") ?: ""
                navController.navigate(Screen.Search.createRoute(cat))
            }
        }
    }
}
