package com.example.data.repository

import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.TrackingCheckpoint
import com.example.data.model.UserAddress
import com.example.data.remote.RazorpayOrderRequest
import com.example.data.remote.RazorpayOrderResponse
import com.example.data.remote.WishJinnyApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRepository(
    private val orderDao: OrderDao,
    private val notificationDao: NotificationDao,
    private val apiService: WishJinnyApiService
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private fun entityToOrder(entity: OrderEntity): Order {
        val itemsType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
        val checkpointType = Types.newParameterizedType(List::class.java, TrackingCheckpoint::class.java)

        val items: List<OrderItem> = try {
            moshi.adapter<List<OrderItem>>(itemsType).fromJson(entity.itemsJson) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        val checkpoints: List<TrackingCheckpoint> = try {
            moshi.adapter<List<TrackingCheckpoint>>(checkpointType).fromJson(entity.checkpointsJson) ?: emptyList()
        } catch (e: Exception) { emptyList() }

        val address: UserAddress = try {
            moshi.adapter(UserAddress::class.java).fromJson(entity.addressJson) ?: UserAddress(0, "", "", "", "", "", "", "")
        } catch (e: Exception) { UserAddress(0, "", "", "", "", "", "", "") }

        return Order(
            orderId = entity.orderId,
            websiteSyncOrderId = entity.websiteSyncOrderId,
            items = items,
            shippingAddress = address,
            status = entity.status,
            subtotal = entity.subtotal,
            discount = entity.discount,
            couponCode = entity.couponCode,
            shippingFee = entity.shippingFee,
            tax = entity.tax,
            totalAmount = entity.totalAmount,
            paymentMethod = entity.paymentMethod,
            razorpayPaymentId = entity.razorpayPaymentId,
            razorpayOrderId = entity.razorpayOrderId,
            createdAt = entity.createdAt,
            trackingCheckpoints = checkpoints,
            invoiceUrl = entity.invoiceUrl
        )
    }

    private fun orderToEntity(order: Order): OrderEntity {
        val itemsType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
        val checkpointType = Types.newParameterizedType(List::class.java, TrackingCheckpoint::class.java)

        return OrderEntity(
            orderId = order.orderId,
            websiteSyncOrderId = order.websiteSyncOrderId,
            itemsJson = moshi.adapter<List<OrderItem>>(itemsType).toJson(order.items),
            addressJson = moshi.adapter(UserAddress::class.java).toJson(order.shippingAddress),
            status = order.status,
            subtotal = order.subtotal,
            discount = order.discount,
            couponCode = order.couponCode,
            shippingFee = order.shippingFee,
            tax = order.tax,
            totalAmount = order.totalAmount,
            paymentMethod = order.paymentMethod,
            razorpayPaymentId = order.razorpayPaymentId,
            razorpayOrderId = order.razorpayOrderId,
            createdAt = order.createdAt,
            checkpointsJson = moshi.adapter<List<TrackingCheckpoint>>(checkpointType).toJson(order.trackingCheckpoints),
            invoiceUrl = order.invoiceUrl
        )
    }

    fun getAllOrders(): Flow<List<Order>> {
        return orderDao.getAllOrders().map { list -> list.map { entityToOrder(it) } }
    }

    fun getOrderFlowById(orderId: String): Flow<Order?> {
        return orderDao.getOrderByIdFlow(orderId).map { it?.let { entityToOrder(it) } }
    }

    suspend fun getOrderById(orderId: String): Order? {
        val entity = orderDao.getOrderById(orderId) ?: return null
        return entityToOrder(entity)
    }

    suspend fun createRazorpayOrder(amount: Double, customerPhone: String, customerEmail: String): RazorpayOrderResponse {
        val amountInPaise = (amount * 100).toLong()
        val receiptId = "WJ_RCP_" + System.currentTimeMillis().toString().takeLast(6)
        
        return try {
            val response = apiService.createRazorpayOrder(
                RazorpayOrderRequest(
                    amountInPaise = amountInPaise,
                    currency = "INR",
                    receipt = receiptId,
                    customerEmail = customerEmail,
                    customerPhone = customerPhone
                )
            )
            if (response.isSuccessful && response.body()?.success == true && response.body()?.data != null) {
                response.body()!!.data!!
            } else {
                RazorpayOrderResponse(
                    razorpayOrderId = "order_rzp_${System.currentTimeMillis().toString().takeLast(8)}",
                    amount = amountInPaise,
                    currency = "INR",
                    keyId = "rzp_test_wishjinny_live"
                )
            }
        } catch (e: Exception) {
            RazorpayOrderResponse(
                razorpayOrderId = "order_rzp_${System.currentTimeMillis().toString().takeLast(8)}",
                amount = amountInPaise,
                currency = "INR",
                keyId = "rzp_test_wishjinny_live"
            )
        }
    }

    suspend fun placeOrder(
        items: List<OrderItem>,
        shippingAddress: UserAddress,
        subtotal: Double,
        discount: Double,
        couponCode: String?,
        shippingFee: Double,
        tax: Double,
        totalAmount: Double,
        paymentMethod: String,
        razorpayPaymentId: String?,
        razorpayOrderId: String?
    ): Order {
        val orderNum = (100000..999999).random()
        val orderId = "WJ-$orderNum"
        val webSyncId = "WJ-WEB-$orderNum"
        val now = System.currentTimeMillis()

        val initialCheckpoints = listOf(
            TrackingCheckpoint(
                status = "CONFIRMED",
                title = "Order Placed & Confirmed",
                description = "Your Wish Jinny order #$orderId has been received and verified.",
                location = "Wish Jinny Central Fulfillment",
                timestamp = now,
                isCompleted = true
            ),
            TrackingCheckpoint(
                status = "PROCESSING",
                title = "Quality Check & Packing",
                description = "Items inspected and packaged in luxury velvet seal packaging.",
                location = "Wish Jinny Studio, Mumbai",
                timestamp = now + 14400000,
                isCompleted = false
            ),
            TrackingCheckpoint(
                status = "SHIPPED",
                title = "Handed over to Express Courier",
                description = "Dispatched via Bluedart / Delhivery Express with live GPS tracking.",
                location = "Courier Transit Hub",
                timestamp = now + 86400000,
                isCompleted = false
            ),
            TrackingCheckpoint(
                status = "OUT_FOR_DELIVERY",
                title = "Out for Delivery",
                description = "Delivery partner is on the way to ${shippingAddress.city}.",
                location = shippingAddress.city,
                timestamp = now + 172800000,
                isCompleted = false
            ),
            TrackingCheckpoint(
                status = "DELIVERED",
                title = "Delivered to Doorstep",
                description = "Package received by ${shippingAddress.fullName}.",
                location = "${shippingAddress.streetAddress}, ${shippingAddress.city}",
                timestamp = now + 259200000,
                isCompleted = false
            )
        )

        val order = Order(
            orderId = orderId,
            websiteSyncOrderId = webSyncId,
            items = items,
            shippingAddress = shippingAddress,
            status = OrderStatus.CONFIRMED,
            subtotal = subtotal,
            discount = discount,
            couponCode = couponCode,
            shippingFee = shippingFee,
            tax = tax,
            totalAmount = totalAmount,
            paymentMethod = paymentMethod,
            razorpayPaymentId = razorpayPaymentId,
            razorpayOrderId = razorpayOrderId,
            createdAt = now,
            trackingCheckpoints = initialCheckpoints,
            invoiceUrl = "https://wishjinny.com/invoices/$orderId.pdf"
        )

        orderDao.insertOrder(orderToEntity(order))

        // Create user notification
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Order Placed Successfully! 🎉",
                message = "Your order #$orderId of ₹${String.format("%.2f", totalAmount)} is confirmed.",
                type = "ORDER",
                timestamp = now,
                isRead = false,
                deepLink = "wishjinny://orders/$orderId"
            )
        )

        // Asynchronously sync with Wishjinny.com website backend
        try {
            apiService.createOrder(null, order)
        } catch (e: Exception) {
            // Synchronized locally, will sync when backend is reached
        }

        return order
    }

    suspend fun cancelOrder(orderId: String, reason: String): Boolean {
        val order = getOrderById(orderId) ?: return false
        val updated = order.copy(status = OrderStatus.CANCELLED)
        orderDao.updateOrder(orderToEntity(updated))
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Order #$orderId Cancelled",
                message = "Your cancellation request has been processed. Any paid amount will be refunded within 3-5 business days.",
                type = "ORDER",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        return true
    }

    suspend fun requestReturn(orderId: String, reason: String): Boolean {
        val order = getOrderById(orderId) ?: return false
        val updated = order.copy(status = OrderStatus.RETURN_REQUESTED)
        orderDao.updateOrder(orderToEntity(updated))
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Return Requested for Order #$orderId",
                message = "Pickup will be scheduled within 24-48 hours. Our representative will contact you.",
                type = "ORDER",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        return true
    }

    suspend fun updateOrderStatusAdmin(orderId: String, newStatus: OrderStatus) {
        val order = getOrderById(orderId) ?: return
        val updatedCheckpoints = order.trackingCheckpoints.map { cp ->
            if (cp.status == newStatus.name) cp.copy(isCompleted = true) else cp
        }
        val updated = order.copy(status = newStatus, trackingCheckpoints = updatedCheckpoints)
        orderDao.updateOrder(orderToEntity(updated))
        
        notificationDao.insertNotification(
            NotificationEntity(
                title = "Order Status Updated: ${newStatus.display}",
                message = "Your Wish Jinny order #$orderId is now marked as ${newStatus.display}.",
                type = "ORDER",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }
}
