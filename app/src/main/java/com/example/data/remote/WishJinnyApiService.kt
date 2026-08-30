package com.example.data.remote

import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.model.Vendor
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class RazorpayOrderRequest(
    val amountInPaise: Long,
    val currency: String = "INR",
    val receipt: String,
    val customerEmail: String,
    val customerPhone: String
)

@JsonClass(generateAdapter = true)
data class RazorpayOrderResponse(
    val razorpayOrderId: String,
    val amount: Long,
    val currency: String,
    val keyId: String = "rzp_live_placeholder"
)

@JsonClass(generateAdapter = true)
data class RazorpayVerifyRequest(
    val razorpayOrderId: String,
    val razorpayPaymentId: String,
    val razorpaySignature: String,
    val orderDetails: Order
)

@JsonClass(generateAdapter = true)
data class SyncCatalogResponse(
    val products: List<Product>,
    val categories: List<String>,
    val coupons: List<Coupon>,
    val vendors: List<Vendor>,
    val serverTimestamp: Long
)

@JsonClass(generateAdapter = true)
data class SyncDeltaResponse(
    val updatedProducts: List<Product> = emptyList(),
    val deletedProductIds: List<String> = emptyList(),
    val activeCoupons: List<Coupon> = emptyList(),
    val serverTimestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class StockCheckResponse(
    val productId: String,
    val variantId: String? = null,
    val inStock: Boolean,
    val availableQuantity: Int,
    val currentPrice: Double
)

@JsonClass(generateAdapter = true)
data class ServerHealthStatus(
    val status: String,
    val version: String,
    val serverTime: Long
)

interface WishJinnyApiService {
    // ==========================================
    // Real-Time Synchronization Endpoints
    // ==========================================

    @GET("sync/catalog")
    suspend fun getFullCatalogSync(): Response<ApiResponse<SyncCatalogResponse>>

    @GET("sync/delta")
    suspend fun getDeltaSync(
        @Query("since") lastSyncTimestamp: Long
    ): Response<ApiResponse<SyncDeltaResponse>>

    @GET("health")
    suspend fun checkServerHealth(): Response<ApiResponse<ServerHealthStatus>>

    // ==========================================
    // Product Catalog & Inventory
    // ==========================================

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("category") category: String? = null
    ): Response<ApiResponse<List<Product>>>

    @GET("products/{id}")
    suspend fun getProductDetails(
        @Path("id") id: String
    ): Response<ApiResponse<Product>>

    @GET("products/{id}/stock")
    suspend fun checkProductStock(
        @Path("id") id: String,
        @Query("variantId") variantId: String? = null
    ): Response<ApiResponse<StockCheckResponse>>

    // ==========================================
    // Orders & Tracking
    // ==========================================

    @POST("orders")
    suspend fun createOrder(
        @Header("Authorization") authToken: String?,
        @Body order: Order
    ): Response<ApiResponse<Order>>

    @GET("orders/{orderId}/track")
    suspend fun getOrderTracking(
        @Path("orderId") orderId: String
    ): Response<ApiResponse<Order>>

    @GET("orders/user/{userId}")
    suspend fun getUserOrders(
        @Path("userId") userId: String
    ): Response<ApiResponse<List<Order>>>

    @PUT("orders/{orderId}/cancel")
    suspend fun cancelOrder(
        @Path("orderId") orderId: String,
        @Query("reason") reason: String
    ): Response<ApiResponse<Order>>

    // ==========================================
    // Razorpay Payments
    // ==========================================

    @POST("payments/razorpay/create-order")
    suspend fun createRazorpayOrder(
        @Body request: RazorpayOrderRequest
    ): Response<ApiResponse<RazorpayOrderResponse>>

    @POST("payments/razorpay/verify")
    suspend fun verifyRazorpayPayment(
        @Body request: RazorpayVerifyRequest
    ): Response<ApiResponse<Order>>

    // ==========================================
    // Promotions & Coupons
    // ==========================================

    @GET("coupons")
    suspend fun getActiveCoupons(): Response<ApiResponse<List<Coupon>>>
}
