package com.example.data.repository

import com.example.data.local.HomepageSectionDao
import com.example.data.local.HomepageSectionEntity
import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.ProductDao
import com.example.data.local.VendorDao
import com.example.data.local.VendorEntity
import com.example.data.model.HomepageSection
import com.example.data.model.StoreAnalytics
import com.example.data.model.Vendor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AdminRepository(
    private val sectionDao: HomepageSectionDao,
    private val vendorDao: VendorDao,
    private val productDao: ProductDao,
    private val notificationDao: NotificationDao
) {
    suspend fun ensureInitialData() {
        sectionDao.insertSections(InitialData.sampleHomepageSections)
        vendorDao.insertVendors(InitialData.sampleVendors)
        InitialData.sampleNotifications.forEach { notificationDao.insertNotification(it) }
    }

    fun getAllSections(): Flow<List<HomepageSection>> {
        return sectionDao.getAllSections().map { list ->
            list.map {
                HomepageSection(
                    id = it.id,
                    title = it.title,
                    subtitle = it.subtitle,
                    type = it.type,
                    orderIndex = it.orderIndex,
                    isVisible = it.isVisible,
                    categoryFilter = it.categoryFilter
                )
            }
        }
    }

    suspend fun updateSectionVisibility(sectionId: String, isVisible: Boolean) {
        sectionDao.updateVisibility(sectionId, isVisible)
    }

    suspend fun updateSectionOrder(sectionId: String, orderIndex: Int) {
        sectionDao.updateOrderIndex(sectionId, orderIndex)
    }

    fun getAllVendors(): Flow<List<Vendor>> {
        return vendorDao.getAllVendors().map { list ->
            list.map {
                Vendor(
                    id = it.id,
                    businessName = it.businessName,
                    ownerName = it.ownerName,
                    email = it.email,
                    phone = it.phone,
                    rating = it.rating,
                    totalProducts = it.totalProducts,
                    isVerified = it.isVerified,
                    commissionPercent = it.commissionPercent,
                    totalEarnings = it.totalEarnings,
                    payoutStatus = it.payoutStatus,
                    joinedDate = it.joinedDate
                )
            }
        }
    }

    suspend fun updateVendorVerification(vendorId: String, isVerified: Boolean) {
        val v = vendorDao.getVendorById(vendorId) ?: return
        vendorDao.updateVendor(v.copy(isVerified = isVerified))
    }

    suspend fun sendBroadcastNotification(title: String, message: String, deepLink: String?) {
        notificationDao.insertNotification(
            NotificationEntity(
                title = title,
                message = message,
                type = "PROMO",
                timestamp = System.currentTimeMillis(),
                isRead = false,
                deepLink = deepLink
            )
        )
    }

    fun getStoreAnalytics(): StoreAnalytics {
        return StoreAnalytics(
            totalSales = 482590.0,
            totalRevenue = 894200.0,
            activeOrdersCount = 42,
            totalCustomersCount = 3840,
            lowStockCount = 3,
            abandonedCartsCount = 18
        )
    }
}
