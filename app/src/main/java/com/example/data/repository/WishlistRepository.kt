package com.example.data.repository

import com.example.data.local.WishlistDao
import com.example.data.local.WishlistItemEntity
import com.example.data.model.Product
import com.example.data.model.WishlistItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class WishlistRepository(
    private val wishlistDao: WishlistDao,
    private val productRepository: ProductRepository
) {
    fun getAllWishlistItems(): Flow<List<WishlistItem>> {
        return combine(
            wishlistDao.getAllWishlistItems(),
            productRepository.getAllProducts()
        ) { wishlistEntities, products ->
            val productMap = products.associateBy { it.id }
            wishlistEntities.mapNotNull { entity ->
                val prod = productMap[entity.productId] ?: return@mapNotNull null
                WishlistItem(
                    id = entity.id,
                    product = prod,
                    priceWhenAdded = entity.priceWhenAdded,
                    priceDropAlert = entity.priceDropAlert,
                    backInStockAlert = entity.backInStockAlert,
                    addedAt = entity.addedAt
                )
            }
        }
    }

    fun isInWishlist(productId: String): Flow<Boolean> {
        return wishlistDao.isInWishlist(productId)
    }

    suspend fun isInWishlistSync(productId: String): Boolean {
        return wishlistDao.isInWishlistSync(productId)
    }

    suspend fun toggleWishlist(product: Product) {
        val inWishlist = wishlistDao.isInWishlistSync(product.id)
        if (inWishlist) {
            wishlistDao.deleteByProductId(product.id)
        } else {
            wishlistDao.insertWishlistItem(
                WishlistItemEntity(
                    productId = product.id,
                    priceWhenAdded = product.sellingPrice,
                    priceDropAlert = true,
                    backInStockAlert = true
                )
            )
        }
    }

    suspend fun removeFromWishlist(productId: String) {
        wishlistDao.deleteByProductId(productId)
    }
}
