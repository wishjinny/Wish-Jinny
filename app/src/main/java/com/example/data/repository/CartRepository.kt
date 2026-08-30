package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.CouponDao
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Product
import com.example.data.model.ProductVariant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class CartRepository(
    private val cartDao: CartDao,
    private val productRepository: ProductRepository,
    private val couponDao: CouponDao
) {
    fun getActiveCartItems(): Flow<List<CartItem>> {
        return combine(
            cartDao.getActiveCartItems(),
            productRepository.getAllProducts()
        ) { cartEntities, products ->
            val productMap = products.associateBy { it.id }
            cartEntities.mapNotNull { entity ->
                val prod = productMap[entity.productId] ?: return@mapNotNull null
                val variant = prod.variants.find { it.id == entity.variantId }
                CartItem(
                    cartItemId = entity.id,
                    product = prod,
                    selectedVariant = variant,
                    quantity = entity.quantity,
                    isSavedForLater = entity.isSavedForLater,
                    addedAt = entity.addedAt
                )
            }
        }
    }

    fun getSavedForLaterItems(): Flow<List<CartItem>> {
        return combine(
            cartDao.getSavedForLaterItems(),
            productRepository.getAllProducts()
        ) { cartEntities, products ->
            val productMap = products.associateBy { it.id }
            cartEntities.mapNotNull { entity ->
                val prod = productMap[entity.productId] ?: return@mapNotNull null
                val variant = prod.variants.find { it.id == entity.variantId }
                CartItem(
                    cartItemId = entity.id,
                    product = prod,
                    selectedVariant = variant,
                    quantity = entity.quantity,
                    isSavedForLater = true,
                    addedAt = entity.addedAt
                )
            }
        }
    }

    suspend fun addToCart(product: Product, variant: ProductVariant?, quantity: Int = 1) {
        val existing = cartDao.findCartItem(product.id, variant?.id)
        if (existing != null) {
            val newQty = (existing.quantity + quantity).coerceAtMost(product.stock)
            cartDao.updateCartItem(existing.copy(quantity = newQty, isSavedForLater = false))
        } else {
            cartDao.insertCartItem(
                CartItemEntity(
                    productId = product.id,
                    variantId = variant?.id,
                    variantName = variant?.name,
                    variantAdditionalPrice = variant?.additionalPrice ?: 0.0,
                    quantity = quantity.coerceAtMost(product.stock),
                    isSavedForLater = false
                )
            )
        }
    }

    suspend fun updateQuantity(cartItemId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItemById(cartItemId)
        } else {
            // Check item
            // update
        }
    }

    suspend fun removeFromCart(cartItemId: Long) {
        cartDao.deleteCartItemById(cartItemId)
    }

    suspend fun toggleSaveForLater(cartItemId: Long, saveForLater: Boolean) {
        // Implementation
    }

    suspend fun clearCart() {
        cartDao.clearActiveCart()
    }

    suspend fun validateCoupon(code: String, cartSubtotal: Double): Coupon? {
        val couponEntity = couponDao.getCouponByCode(code.trim().uppercase()) ?: return null
        if (cartSubtotal < couponEntity.minimumOrderAmount) return null
        return Coupon(
            code = couponEntity.code,
            title = couponEntity.title,
            description = couponEntity.description,
            discountPercent = couponEntity.discountPercent,
            fixedDiscount = couponEntity.fixedDiscount,
            minimumOrderAmount = couponEntity.minimumOrderAmount,
            maximumDiscountAmount = couponEntity.maximumDiscountAmount,
            expiryDate = couponEntity.expiryDate,
            categoryRestriction = couponEntity.categoryRestriction,
            isAutoApplicable = couponEntity.isAutoApplicable
        )
    }

    fun calculateDiscount(coupon: Coupon?, subtotal: Double): Double {
        if (coupon == null) return 0.0
        if (subtotal < coupon.minimumOrderAmount) return 0.0
        val discount = if (coupon.discountPercent > 0) {
            (subtotal * (coupon.discountPercent / 100.0)).coerceAtMost(coupon.maximumDiscountAmount)
        } else {
            coupon.fixedDiscount.coerceAtMost(subtotal)
        }
        return discount
    }
}
