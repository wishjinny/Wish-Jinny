package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.WishJinnyAppContainer
import com.example.data.model.Product
import com.example.data.model.ProductVariant
import com.example.ui.screens.address.AddressBookScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.ai.WishJinnyAiScreen
import com.example.ui.screens.cart.CartScreen
import com.example.ui.screens.checkout.CheckoutScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.notifications.NotificationsScreen
import com.example.ui.screens.orders.OrderSuccessScreen
import com.example.ui.screens.orders.OrderTrackingScreen
import com.example.ui.screens.orders.OrdersScreen
import com.example.ui.screens.product.ProductDetailScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.search.SearchScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.screens.wishlist.WishlistScreen
import com.example.ui.theme.MidnightBlack
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Search : Screen("search?category={category}") {
        fun createRoute(category: String = "") = "search?category=$category"
    }
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout?productId={productId}&couponCode={couponCode}") {
        fun createRoute(productId: String? = null, couponCode: String? = null): String {
            return "checkout?productId=${productId ?: ""}&couponCode=${couponCode ?: ""}"
        }
    }
    object OrderSuccess : Screen("order_success/{orderId}") {
        fun createRoute(orderId: String) = "order_success/$orderId"
    }
    object Orders : Screen("orders")
    object OrderTracking : Screen("order_tracking/{orderId}") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }
    object Wishlist : Screen("wishlist")
    object AiAssistant : Screen("ai_assistant")
    object Profile : Screen("profile")
    object AddressBook : Screen("address_book")
    object Notifications : Screen("notifications")
    object AdminDashboard : Screen("admin_dashboard")
}

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun WishJinnyApp(
    appContainer: WishJinnyAppContainer,
    navController: NavHostController
) {
    val coroutineScope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val activeCartItems by appContainer.cartRepository.getActiveCartItems().collectAsState(initial = emptyList())
    val cartCount = activeCartItems.sumOf { it.quantity }
    val wishlistItems by appContainer.wishlistRepository.getAllWishlistItems().collectAsState(initial = emptyList())
    val wishlistCount = wishlistItems.size

    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home, "bottom_nav_home"),
        BottomNavItem(Screen.Search.createRoute(), "Search", Icons.Default.AutoAwesome, "bottom_nav_search"),
        BottomNavItem(Screen.Wishlist.route, "Wishlist", Icons.Default.Favorite, "bottom_nav_wishlist"),
        BottomNavItem(Screen.Cart.route, "Bag", Icons.Default.ShoppingBag, "bottom_nav_cart"),
        BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person, "bottom_nav_profile")
    )

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Wishlist.route,
        Screen.Profile.route
    )

    var buyNowProductState by remember { mutableStateOf<Product?>(null) }
    var buyNowVariantState by remember { mutableStateOf<ProductVariant?>(null) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute?.startsWith(item.route.substringBefore("?")) == true

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (item.route == Screen.Cart.route && cartCount > 0) {
                                    BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                        Icon(imageVector = item.icon, contentDescription = item.title)
                                    }
                                } else if (item.route == Screen.Wishlist.route && wishlistCount > 0) {
                                    BadgedBox(badge = { Badge { Text(wishlistCount.toString()) } }) {
                                        Icon(imageVector = item.icon, contentDescription = item.title)
                                    }
                                } else {
                                    Icon(imageVector = item.icon, contentDescription = item.title)
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MidnightBlack,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onSplashFinished = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Home.route) {
                    HomeScreen(
                        productRepository = appContainer.productRepository,
                        cartRepository = appContainer.cartRepository,
                        wishlistRepository = appContainer.wishlistRepository,
                        adminRepository = appContainer.adminRepository,
                        notificationRepository = appContainer.notificationRepository,
                        onNavigateToProduct = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) },
                        onNavigateToCategory = { cat -> navController.navigate(Screen.Search.createRoute(cat)) },
                        onNavigateToSearch = { navController.navigate(Screen.Search.createRoute()) },
                        onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                        onNavigateToAi = { navController.navigate(Screen.AiAssistant.route) },
                        onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                        onAddToCart = { p ->
                            coroutineScope.launch {
                                appContainer.cartRepository.addToCart(p, null, 1)
                            }
                        },
                        onToggleWishlist = { p ->
                            coroutineScope.launch {
                                appContainer.wishlistRepository.toggleWishlist(p)
                            }
                        }
                    )
                }

                composable(
                    route = Screen.Search.route,
                    arguments = listOf(navArgument("category") {
                        type = NavType.StringType
                        defaultValue = ""
                    })
                ) { backStackEntry ->
                    val category = backStackEntry.arguments?.getString("category") ?: ""
                    SearchScreen(
                        productRepository = appContainer.productRepository,
                        cartRepository = appContainer.cartRepository,
                        wishlistRepository = appContainer.wishlistRepository,
                        initialCategory = category,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToProduct = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) },
                        onNavigateToAi = { navController.navigate(Screen.AiAssistant.route) },
                        onAddToCart = { p ->
                            coroutineScope.launch {
                                appContainer.cartRepository.addToCart(p, null, 1)
                            }
                        },
                        onToggleWishlist = { p ->
                            coroutineScope.launch {
                                appContainer.wishlistRepository.toggleWishlist(p)
                            }
                        }
                    )
                }

                composable(
                    route = Screen.ProductDetail.route,
                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getString("productId") ?: ""
                    ProductDetailScreen(
                        productId = productId,
                        productRepository = appContainer.productRepository,
                        cartRepository = appContainer.cartRepository,
                        wishlistRepository = appContainer.wishlistRepository,
                        aiRepository = appContainer.aiAssistantRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onBuyNowClick = { prod, variant ->
                            buyNowProductState = prod
                            buyNowVariantState = variant
                            navController.navigate(Screen.Checkout.createRoute(prod.id))
                        },
                        onNavigateToCart = { navController.navigate(Screen.Cart.route) }
                    )
                }

                composable(Screen.Cart.route) {
                    CartScreen(
                        cartRepository = appContainer.cartRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToCheckout = { coupon ->
                            buyNowProductState = null
                            buyNowVariantState = null
                            navController.navigate(Screen.Checkout.createRoute(couponCode = coupon))
                        },
                        onNavigateToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = Screen.Checkout.route,
                    arguments = listOf(
                        navArgument("productId") { type = NavType.StringType; defaultValue = "" },
                        navArgument("couponCode") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val couponCode = backStackEntry.arguments?.getString("couponCode")
                    CheckoutScreen(
                        buyNowProduct = buyNowProductState,
                        buyNowVariant = buyNowVariantState,
                        appliedCouponCode = if (couponCode.isNullOrBlank()) null else couponCode,
                        cartRepository = appContainer.cartRepository,
                        orderRepository = appContainer.orderRepository,
                        addressRepository = appContainer.addressRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onOrderPlacedSuccess = { orderId ->
                            navController.navigate(Screen.OrderSuccess.createRoute(orderId)) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    )
                }

                composable(
                    route = Screen.OrderSuccess.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                    OrderSuccessScreen(
                        orderId = orderId,
                        onTrackOrderClick = { oid -> navController.navigate(Screen.OrderTracking.createRoute(oid)) },
                        onContinueShoppingClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Orders.route) {
                    OrdersScreen(
                        orderRepository = appContainer.orderRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToOrderTracking = { oid -> navController.navigate(Screen.OrderTracking.createRoute(oid)) },
                        onNavigateToHome = { navController.navigate(Screen.Home.route) }
                    )
                }

                composable(
                    route = Screen.OrderTracking.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                    OrderTrackingScreen(
                        orderId = orderId,
                        orderRepository = appContainer.orderRepository,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Wishlist.route) {
                    WishlistScreen(
                        wishlistRepository = appContainer.wishlistRepository,
                        cartRepository = appContainer.cartRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToProduct = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) },
                        onNavigateToHome = { navController.navigate(Screen.Home.route) }
                    )
                }

                composable(Screen.AiAssistant.route) {
                    WishJinnyAiScreen(
                        aiRepository = appContainer.aiAssistantRepository,
                        productRepository = appContainer.productRepository,
                        cartRepository = appContainer.cartRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToProduct = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onNavigateToOrders = { navController.navigate(Screen.Orders.route) },
                        onNavigateToWishlist = { navController.navigate(Screen.Wishlist.route) },
                        onNavigateToAddresses = { navController.navigate(Screen.AddressBook.route) },
                        onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                        onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) },
                        onNavigateToThemeBuilder = { navController.navigate(Screen.AdminDashboard.route) }
                    )
                }

                composable(Screen.AddressBook.route) {
                    AddressBookScreen(
                        addressRepository = appContainer.addressRepository,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        notificationRepository = appContainer.notificationRepository,
                        onNavigateBack = { navController.popBackStack() },
                        onNotificationAction = { link ->
                            when {
                                link.contains("order_tracking") -> {
                                    val oid = link.substringAfter("orderId=")
                                    navController.navigate(Screen.OrderTracking.createRoute(oid))
                                }
                                link.contains("search") -> navController.navigate(Screen.Search.createRoute())
                                else -> navController.navigate(Screen.Home.route)
                            }
                        }
                    )
                }

                composable(Screen.AdminDashboard.route) {
                    AdminDashboardScreen(
                        adminRepository = appContainer.adminRepository,
                        productRepository = appContainer.productRepository,
                        themeRepository = appContainer.themeRepository,
                        aiRepository = appContainer.aiAssistantRepository,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
