package com.example

import android.content.Context
import com.example.data.local.WishJinnyDatabase
import com.example.data.remote.NetworkClient
import com.example.data.repository.AddressRepository
import com.example.data.repository.AdminRepository
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.CartRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.OrderRepository
import com.example.data.repository.ProductRepository
import com.example.data.repository.ThemeRepository
import com.example.data.repository.WishlistRepository

class WishJinnyAppContainer(context: Context) {
    val database = WishJinnyDatabase.getDatabase(context)

    val productRepository by lazy {
        ProductRepository(database.productDao(), NetworkClient.wishJinnyService)
    }

    val cartRepository by lazy {
        CartRepository(database.cartDao(), productRepository, database.couponDao())
    }

    val wishlistRepository by lazy {
        WishlistRepository(database.wishlistDao(), productRepository)
    }

    val orderRepository by lazy {
        OrderRepository(database.orderDao(), database.notificationDao(), NetworkClient.wishJinnyService)
    }

    val aiAssistantRepository by lazy {
        AiAssistantRepository(productRepository, NetworkClient.geminiService)
    }

    val adminRepository by lazy {
        AdminRepository(database.homepageSectionDao(), database.vendorDao(), database.productDao(), database.notificationDao())
    }

    val themeRepository by lazy {
        ThemeRepository(database.themeConfigDao())
    }

    val addressRepository by lazy {
        AddressRepository(database.addressDao())
    }

    val notificationRepository by lazy {
        NotificationRepository(database.notificationDao())
    }

    suspend fun initialize() {
        productRepository.ensureDatabaseInitialized()
        adminRepository.ensureInitialData()
        themeRepository.ensureDefaultTheme()
        addressRepository.ensureInitialAddresses()
    }
}
