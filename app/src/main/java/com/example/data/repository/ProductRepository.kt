package com.example.data.repository

import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.model.Product
import com.example.data.model.ProductVariant
import com.example.data.remote.WishJinnyApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

class ProductRepository(
    private val productDao: ProductDao,
    private val apiService: WishJinnyApiService
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    fun entityToProduct(entity: ProductEntity): Product {
        val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
        val variantListType = Types.newParameterizedType(List::class.java, ProductVariant::class.java)
        val stringMapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)

        val images: List<String> = try {
            moshi.adapter<List<String>>(stringListType).fromJson(entity.imagesJson) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        val variants: List<ProductVariant> = try {
            moshi.adapter<List<ProductVariant>>(variantListType).fromJson(entity.variantsJson) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        val specs: Map<String, String> = try {
            moshi.adapter<Map<String, String>>(stringMapType).fromJson(entity.specificationsJson) ?: emptyMap()
        } catch (e: Exception) { emptyMap() }

        val tags: List<String> = try {
            moshi.adapter<List<String>>(stringListType).fromJson(entity.tagsJson) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        return Product(
            id = entity.id,
            sku = entity.sku,
            name = entity.name,
            brand = entity.brand,
            category = entity.category,
            subcategory = entity.subcategory,
            description = entity.description,
            images = images,
            videoUrl = entity.videoUrl,
            mrp = entity.mrp,
            sellingPrice = entity.sellingPrice,
            discountPercent = entity.discountPercent,
            stock = entity.stock,
            variants = variants,
            specifications = specs,
            ingredients = entity.ingredients,
            rating = entity.rating,
            reviewsCount = entity.reviewsCount,
            vendorId = entity.vendorId,
            vendorName = entity.vendorName,
            deliveryInfo = entity.deliveryInfo,
            returnPolicy = entity.returnPolicy,
            isFeatured = entity.isFeatured,
            isTrending = entity.isTrending,
            isBestSeller = entity.isBestSeller,
            isFlashSale = entity.isFlashSale,
            isNewArrival = entity.isNewArrival,
            tags = tags,
            syncStatus = entity.syncStatus
        )
    }

    fun productToEntity(product: Product): ProductEntity {
        val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
        val variantListType = Types.newParameterizedType(List::class.java, ProductVariant::class.java)
        val stringMapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)

        return ProductEntity(
            id = product.id,
            sku = product.sku,
            name = product.name,
            brand = product.brand,
            category = product.category,
            subcategory = product.subcategory,
            description = product.description,
            imagesJson = moshi.adapter<List<String>>(stringListType).toJson(product.images),
            videoUrl = product.videoUrl,
            mrp = product.mrp,
            sellingPrice = product.sellingPrice,
            discountPercent = product.discountPercent,
            stock = product.stock,
            variantsJson = moshi.adapter<List<ProductVariant>>(variantListType).toJson(product.variants),
            specificationsJson = moshi.adapter<Map<String, String>>(stringMapType).toJson(product.specifications),
            ingredients = product.ingredients,
            rating = product.rating,
            reviewsCount = product.reviewsCount,
            vendorId = product.vendorId,
            vendorName = product.vendorName,
            deliveryInfo = product.deliveryInfo,
            returnPolicy = product.returnPolicy,
            isFeatured = product.isFeatured,
            isTrending = product.isTrending,
            isBestSeller = product.isBestSeller,
            isFlashSale = product.isFlashSale,
            isNewArrival = product.isNewArrival,
            tagsJson = moshi.adapter<List<String>>(stringListType).toJson(product.tags),
            syncStatus = product.syncStatus
        )
    }

    suspend fun ensureDatabaseInitialized() {
        if (productDao.getProductCount() == 0) {
            productDao.insertProducts(InitialData.sampleProducts)
        }
    }

    fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProducts().map { list -> list.map { entityToProduct(it) } }
    }

    fun getProductsByCategory(category: String): Flow<List<Product>> {
        return if (category == "All Categories" || category.isEmpty()) {
            getAllProducts()
        } else {
            productDao.getProductsByCategory(category).map { list -> list.map { entityToProduct(it) } }
        }
    }

    fun getFeaturedProducts(): Flow<List<Product>> =
        productDao.getFeaturedProducts().map { list -> list.map { entityToProduct(it) } }

    fun getTrendingProducts(): Flow<List<Product>> =
        productDao.getTrendingProducts().map { list -> list.map { entityToProduct(it) } }

    fun getBestSellers(): Flow<List<Product>> =
        productDao.getBestSellers().map { list -> list.map { entityToProduct(it) } }

    fun getFlashSaleProducts(): Flow<List<Product>> =
        productDao.getFlashSaleProducts().map { list -> list.map { entityToProduct(it) } }

    fun getNewArrivals(): Flow<List<Product>> =
        productDao.getNewArrivals().map { list -> list.map { entityToProduct(it) } }

    fun searchProducts(query: String): Flow<List<Product>> =
        productDao.searchProducts(query).map { list -> list.map { entityToProduct(it) } }

    suspend fun getProductById(id: String): Product? {
        val entity = productDao.getProductById(id) ?: return null
        return entityToProduct(entity)
    }

    fun getProductFlowById(id: String): Flow<Product?> {
        return productDao.getProductFlowById(id).map { it?.let { entityToProduct(it) } }
    }

    suspend fun syncWithWebsite(): Result<Int> {
        return try {
            val response = apiService.getFullCatalogSync()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                if (data != null && data.products.isNotEmpty()) {
                    val entities = data.products.map { productToEntity(it.copy(syncStatus = "SYNCHRONIZED")) }
                    productDao.insertProducts(entities)
                    Result.success(entities.size)
                } else {
                    Result.success(0)
                }
            } else {
                // If API is connecting or unavailable, keep local cache intact
                Result.success(productDao.getProductCount())
            }
        } catch (e: Exception) {
            // Graceful fallback to verified local room catalog
            Result.success(productDao.getProductCount())
        }
    }

    suspend fun saveProduct(product: Product) {
        productDao.insertProduct(productToEntity(product))
    }

    suspend fun deleteProduct(id: String) {
        productDao.deleteProductById(id)
    }
}
