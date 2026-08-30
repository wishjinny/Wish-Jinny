package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.HomepageSection
import com.example.data.model.Product
import com.example.data.repository.AdminRepository
import com.example.data.repository.CartRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.ProductRepository
import com.example.data.repository.WishlistRepository
import com.example.ui.components.AiFloatingButton
import com.example.ui.components.CountdownTimer
import com.example.ui.components.ProductCard
import com.example.ui.components.WishJinnyTopBar
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.RoyalPurpleAccent
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary

@Composable
fun HomeScreen(
    productRepository: ProductRepository,
    cartRepository: CartRepository,
    wishlistRepository: WishlistRepository,
    adminRepository: AdminRepository,
    notificationRepository: NotificationRepository,
    onNavigateToProduct: (String) -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit
) {
    val products by productRepository.getAllProducts().collectAsState(initial = emptyList())
    val sections by adminRepository.getAllSections().collectAsState(initial = emptyList())
    val activeCartItems by cartRepository.getActiveCartItems().collectAsState(initial = emptyList())
    val unreadNotifications by notificationRepository.getUnreadCount().collectAsState(initial = 0)
    val wishlistItems by wishlistRepository.getAllWishlistItems().collectAsState(initial = emptyList())
    val wishlistProductIds = wishlistItems.map { it.product.id }.toSet()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            WishJinnyTopBar(
                title = "Wish Jinny",
                subtitle = "Deliver to Mumbai 400050",
                cartCount = activeCartItems.sumOf { it.quantity },
                unreadNotificationCount = unreadNotifications,
                onSearchClick = onNavigateToSearch,
                onCartClick = onNavigateToCart,
                onNotificationClick = onNavigateToNotifications
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_lazy_column"),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Top Brand Headline Bar matching brand slogan
                item(key = "brand_headline_banner") {
                    BrandHeadlineBanner()
                }

                // Render sections based on HomepageSection configurations
                val visibleSections = sections.filter { it.isVisible }.sortedBy { it.orderIndex }
                val displaySections = if (visibleSections.isNotEmpty()) visibleSections else getDefaultSections()

                items(displaySections, key = { it.id }) { section ->
                    when (section.type) {
                        "HERO" -> HeroBannerSection(
                            onBannerClick = { onNavigateToCategory("Skincare") }
                        )
                        "CATEGORIES" -> CategoryChipsSection(
                            onCategoryClick = onNavigateToCategory
                        )
                        "FLASH_SALE" -> FlashSaleSection(
                            products = products.filter { it.isFlashSale || it.discountPercent >= 40 },
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { onNavigateToProduct(it.id) },
                            onWishlistToggle = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                        "AI_RECOMMENDED" -> AiRecommendationsBanner(
                            onAskAiClick = onNavigateToAi
                        )
                        "TRENDING" -> ProductHorizontalSection(
                            title = section.title.ifEmpty { "Trending This Week" },
                            subtitle = section.subtitle.ifEmpty { "Curated high-demand picks" },
                            products = products.filter { it.isTrending },
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { onNavigateToProduct(it.id) },
                            onWishlistToggle = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                        "BEST_SELLERS" -> ProductHorizontalSection(
                            title = section.title.ifEmpty { "All-Time Best Sellers" },
                            subtitle = section.subtitle.ifEmpty { "Loved by 50,000+ shoppers" },
                            products = products.filter { it.isBestSeller },
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { onNavigateToProduct(it.id) },
                            onWishlistToggle = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                        "CUSTOM" -> {
                            val cat = section.categoryFilter ?: "Skincare"
                            val filtered = products.filter { it.category.equals(cat, ignoreCase = true) }
                            if (filtered.isNotEmpty()) {
                                ProductHorizontalSection(
                                    title = section.title,
                                    subtitle = section.subtitle,
                                    products = filtered,
                                    wishlistProductIds = wishlistProductIds,
                                    onProductClick = { onNavigateToProduct(it.id) },
                                    onWishlistToggle = onToggleWishlist,
                                    onAddToCart = onAddToCart
                                )
                            }
                        }
                        "BRANDS" -> BrandsSpotlightSection()
                    }
                }
            }
        }

        // Floating AI Assistant Button
        AiFloatingButton(
            onClick = onNavigateToAi,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun BrandHeadlineBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFFF3E5F5),
                        Color(0xFFEDE7F6),
                        Color(0xFFFAF5FF)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .border(1.dp, Color(0x337B1FA2), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("brand_headline_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFF7B1FA2),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Wish Jinny – Jinny will fulfill your every wish.\"",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                    lineHeight = 22.sp
                ),
                color = Color(0xFF6A1B9A)
            )
        }
    }
}

@Composable
private fun HeroBannerSection(onBannerClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(200.dp)
            .clickable { onBannerClick() }
            .testTag("hero_banner"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=1000",
                contentDescription = "Wish Jinny Luxury Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xF2120422),
                                Color(0xCC2A0845),
                                Color(0x44120422)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(GoldPrimary, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "WISH JINNY EXCLUSIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = MidnightBlack
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Wish Jinny – Jinny will fulfill your every wish.\"",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Pure 24K Gold & Botanicals • Up to 50% Off",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldLight
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Explore Collection →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChipsSection(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        CategoryItem("Skincare", Icons.Default.Spa, "Skincare"),
        CategoryItem("Jewellery", Icons.Default.Diamond, "Jewellery"),
        CategoryItem("Cosmetics", Icons.Default.Face, "Cosmetics"),
        CategoryItem("Fashion", Icons.Default.ShoppingBag, "Fashion"),
        CategoryItem("Offers", Icons.Default.LocalOffer, "Offers")
    )

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(categories) { cat ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onCategoryClick(cat.name) }
                        .testTag("category_chip_${cat.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(RoyalPurpleDeep, RoyalPurplePrimary)
                                )
                            )
                            .border(1.5.dp, Color(0x55D4AF37), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = cat.name,
                            tint = GoldPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashSaleSection(
    products: List<Product>,
    wishlistProductIds: Set<String>,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x333B1066), Color.Transparent)
                )
            )
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Flash Sale",
                    tint = Color(0xFFFF5252),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "FLASH DEALS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Limited Time Golden Offers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            CountdownTimer()
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(products) { product ->
                ProductCard(
                    product = product,
                    isInWishlist = wishlistProductIds.contains(product.id),
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onAddToCart = onAddToCart,
                    modifier = Modifier.width(200.dp)
                )
            }
        }
    }
}

@Composable
private fun AiRecommendationsBanner(onAskAiClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clickable { onAskAiClick() }
            .testTag("ai_recommendation_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF2C0A4B),
                            Color(0xFF4A1578),
                            Color(0xFF6B21A8)
                        )
                    )
                )
                .border(1.dp, Color(0x66FFD700), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFD700)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = GoldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Wish Jinny AI Assistant",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Find budget gifts & skin elixirs instantly",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldLight
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(GoldPrimary, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Chat AI ✨",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MidnightBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductHorizontalSection(
    title: String,
    subtitle: String,
    products: List<Product>,
    wishlistProductIds: Set<String>,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(products) { product ->
                ProductCard(
                    product = product,
                    isInWishlist = wishlistProductIds.contains(product.id),
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onAddToCart = onAddToCart,
                    modifier = Modifier.width(200.dp)
                )
            }
        }
    }
}

@Composable
private fun BrandsSpotlightSection() {
    val brands = listOf("Wish Jinny Botanicals", "Wish Jinny Atelier", "Wish Jinny Couture", "Wish Jinny Parfums")
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = "Official Wish Jinny Ateliers",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(brands) { b ->
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0x33D4AF37), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = b,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun getDefaultSections() = listOf(
    HomepageSection("sec_hero", "Hero", "", "HERO", 0),
    HomepageSection("sec_categories", "Categories", "", "CATEGORIES", 1),
    HomepageSection("sec_flash_sale", "Flash Sale", "", "FLASH_SALE", 2),
    HomepageSection("sec_ai", "AI", "", "AI_RECOMMENDED", 3),
    HomepageSection("sec_trending", "Trending", "", "TRENDING", 4),
    HomepageSection("sec_bestsellers", "Best Sellers", "", "BEST_SELLERS", 5),
    HomepageSection("sec_brands", "Brands", "", "BRANDS", 6)
)

private data class CategoryItem(val name: String, val icon: ImageVector, val id: String)
