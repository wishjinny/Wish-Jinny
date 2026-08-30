package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.OrderStatus

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val category: String,
    val subcategory: String,
    val description: String,
    val imagesJson: String, // JSON list of image URLs/drawables
    val videoUrl: String?,
    val mrp: Double,
    val sellingPrice: Double,
    val discountPercent: Int,
    val stock: Int,
    val variantsJson: String, // JSON list of ProductVariant
    val specificationsJson: String, // JSON map of specs
    val ingredients: String?,
    val rating: Double,
    val reviewsCount: Int,
    val vendorId: String,
    val vendorName: String,
    val deliveryInfo: String,
    val returnPolicy: String,
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val isBestSeller: Boolean,
    val isFlashSale: Boolean,
    val isNewArrival: Boolean,
    val tagsJson: String,
    val syncStatus: String
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val variantId: String?,
    val variantName: String?,
    val variantAdditionalPrice: Double = 0.0,
    val quantity: Int,
    val isSavedForLater: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val priceWhenAdded: Double,
    val priceDropAlert: Boolean = true,
    val backInStockAlert: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val websiteSyncOrderId: String,
    val itemsJson: String, // JSON list of OrderItem
    val addressJson: String, // JSON UserAddress
    val status: OrderStatus,
    val subtotal: Double,
    val discount: Double,
    val couponCode: String?,
    val shippingFee: Double,
    val tax: Double,
    val totalAmount: Double,
    val paymentMethod: String,
    val razorpayPaymentId: String?,
    val razorpayOrderId: String?,
    val createdAt: Long,
    val checkpointsJson: String,
    val invoiceUrl: String?
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phoneNumber: String,
    val streetAddress: String,
    val apartment: String,
    val city: String,
    val state: String,
    val pincode: String,
    val addressType: String,
    val isDefault: Boolean
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val title: String,
    val description: String,
    val discountPercent: Double,
    val fixedDiscount: Double,
    val minimumOrderAmount: Double,
    val maximumDiscountAmount: Double,
    val expiryDate: String,
    val categoryRestriction: String?,
    val isAutoApplicable: Boolean
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val userName: String,
    val rating: Float,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean,
    val imagesJson: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // ORDER, PROMO, PRICE_DROP, AI_SUGGESTION
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val deepLink: String? = null
)

@Entity(tableName = "homepage_sections")
data class HomepageSectionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val orderIndex: Int,
    val isVisible: Boolean,
    val categoryFilter: String?
)

@Entity(tableName = "theme_configs")
data class ThemeConfigEntity(
    @PrimaryKey val id: Int = 1,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val accentColorHex: String,
    val backgroundColorHex: String,
    val cardRadiusDp: Int,
    val themeMode: String
)

@Entity(tableName = "vendors")
data class VendorEntity(
    @PrimaryKey val id: String,
    val businessName: String,
    val ownerName: String,
    val email: String,
    val phone: String,
    val rating: Double,
    val totalProducts: Int,
    val isVerified: Boolean,
    val commissionPercent: Double,
    val totalEarnings: Double,
    val payoutStatus: String,
    val joinedDate: String
)
