package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Product(
    val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val category: String,
    val subcategory: String = "",
    val description: String,
    val images: List<String> = emptyList(),
    val videoUrl: String? = null,
    val mrp: Double,
    val sellingPrice: Double,
    val discountPercent: Int = (((mrp - sellingPrice) / mrp) * 100).toInt().coerceAtLeast(0),
    val stock: Int = 10,
    val variants: List<ProductVariant> = emptyList(),
    val specifications: Map<String, String> = emptyMap(),
    val ingredients: String? = null,
    val rating: Double = 4.8,
    val reviewsCount: Int = 128,
    val vendorId: String = "v_official",
    val vendorName: String = "Wish Jinny Official",
    val deliveryInfo: String = "Free Delivery in 2-4 Business Days",
    val returnPolicy: String = "7-Day Hassle-Free Returns & Replacement",
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isBestSeller: Boolean = false,
    val isFlashSale: Boolean = false,
    val isNewArrival: Boolean = false,
    val tags: List<String> = emptyList(),
    val syncStatus: String = "SYNCHRONIZED" // SYNCHRONIZED, PENDING, LOCAL
)

@JsonClass(generateAdapter = true)
data class ProductVariant(
    val id: String,
    val name: String, // e.g. "50ml / Rose Gold", "Size M / Royal Blue"
    val size: String? = null,
    val color: String? = null,
    val weight: String? = null,
    val additionalPrice: Double = 0.0,
    val stock: Int = 15,
    val sku: String = ""
)

@JsonClass(generateAdapter = true)
data class Category(
    val id: String,
    val name: String,
    val iconName: String,
    val bannerUrl: String = "",
    val subcategories: List<String> = emptyList(),
    val itemCount: Int = 24
)

@JsonClass(generateAdapter = true)
data class CartItem(
    val cartItemId: Long = 0,
    val product: Product,
    val selectedVariant: ProductVariant? = null,
    val quantity: Int = 1,
    val isSavedForLater: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
) {
    val unitPrice: Double
        get() = product.sellingPrice + (selectedVariant?.additionalPrice ?: 0.0)

    val totalPrice: Double
        get() = unitPrice * quantity
}

@JsonClass(generateAdapter = true)
data class WishlistItem(
    val id: Long = 0,
    val product: Product,
    val priceWhenAdded: Double,
    val priceDropAlert: Boolean = true,
    val backInStockAlert: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)

enum class OrderStatus(val display: String, val stepIndex: Int) {
    PENDING("Pending", 0),
    PAYMENT_PENDING("Payment Pending", 0),
    PAID("Paid", 1),
    CONFIRMED("Confirmed", 1),
    PROCESSING("Processing", 2),
    PACKED("Packed", 2),
    SHIPPED("Shipped", 3),
    OUT_FOR_DELIVERY("Out for Delivery", 3),
    DELIVERED("Delivered", 4),
    CANCELLED("Cancelled", -1),
    RETURN_REQUESTED("Return Requested", -2),
    RETURNED("Returned", -2),
    REFUND_PROCESSING("Refund Processing", -3),
    REFUNDED("Refunded", -3)
}

@JsonClass(generateAdapter = true)
data class TrackingCheckpoint(
    val status: String,
    val title: String,
    val description: String,
    val location: String,
    val timestamp: Long,
    val isCompleted: Boolean = false
)

@JsonClass(generateAdapter = true)
data class OrderItem(
    val productId: String,
    val productName: String,
    val productImage: String,
    val variantName: String? = null,
    val unitPrice: Double,
    val quantity: Int,
    val totalPrice: Double = unitPrice * quantity
)

@JsonClass(generateAdapter = true)
data class Order(
    val orderId: String,
    val websiteSyncOrderId: String = "WJ-WEB-" + (100000..999999).random(),
    val items: List<OrderItem>,
    val shippingAddress: UserAddress,
    val status: OrderStatus = OrderStatus.CONFIRMED,
    val subtotal: Double,
    val discount: Double = 0.0,
    val couponCode: String? = null,
    val shippingFee: Double = 0.0,
    val tax: Double = 0.0,
    val totalAmount: Double,
    val paymentMethod: String = "Razorpay (UPI / Card)",
    val razorpayPaymentId: String? = null,
    val razorpayOrderId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val trackingCheckpoints: List<TrackingCheckpoint> = emptyList(),
    val invoiceUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class UserAddress(
    val id: Long = 0,
    val fullName: String,
    val phoneNumber: String,
    val streetAddress: String,
    val apartment: String = "",
    val city: String,
    val state: String,
    val pincode: String,
    val addressType: String = "Home", // Home, Work, Other
    val isDefault: Boolean = false
)

@JsonClass(generateAdapter = true)
data class Coupon(
    val code: String,
    val title: String,
    val description: String,
    val discountPercent: Double = 0.0,
    val fixedDiscount: Double = 0.0,
    val minimumOrderAmount: Double = 0.0,
    val maximumDiscountAmount: Double = 5000.0,
    val expiryDate: String = "2026-12-31",
    val categoryRestriction: String? = null,
    val isAutoApplicable: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ProductReview(
    val id: String,
    val productId: String,
    val userName: String,
    val rating: Float,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean = true,
    val images: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BannerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val highlightBadge: String = "EXCLUSIVE",
    val imageUrl: String = "",
    val targetCategory: String? = null,
    val targetProductId: String? = null,
    val discountText: String = "UP TO 50% OFF"
)

@JsonClass(generateAdapter = true)
data class HomepageSection(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val type: String, // HERO, CATEGORIES, FLASH_SALE, TRENDING, BEST_SELLERS, NEW_ARRIVALS, AI_RECOMMENDED, BRANDS, CUSTOM
    val orderIndex: Int,
    val isVisible: Boolean = true,
    val categoryFilter: String? = null
)

@JsonClass(generateAdapter = true)
data class Vendor(
    val id: String,
    val businessName: String,
    val ownerName: String,
    val email: String,
    val phone: String,
    val rating: Double = 4.9,
    val totalProducts: Int = 18,
    val isVerified: Boolean = true,
    val commissionPercent: Double = 8.5,
    val totalEarnings: Double = 142500.0,
    val payoutStatus: String = "Active",
    val joinedDate: String = "Jan 2026"
)

@JsonClass(generateAdapter = true)
data class AiChatMessage(
    val id: String,
    val sender: String, // "user", "assistant"
    val message: String,
    val recommendedProducts: List<Product> = emptyList(),
    val quickSuggestions: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class StoreAnalytics(
    val totalSales: Double = 482590.0,
    val totalRevenue: Double = 894200.0,
    val activeOrdersCount: Int = 42,
    val totalCustomersCount: Int = 3840,
    val lowStockCount: Int = 3,
    val abandonedCartsCount: Int = 18,
    val topCategories: List<Pair<String, Double>> = listOf(
        "Cosmetics & Skincare" to 42.0,
        "Luxury Jewellery" to 31.0,
        "Designer Fashion" to 18.0,
        "Home & Gadgets" to 9.0
    )
)
