package com.example.data.repository

import com.example.data.local.AddressDao
import com.example.data.local.AddressEntity
import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.ThemeConfigDao
import com.example.data.local.ThemeConfigEntity
import com.example.data.model.UserAddress
import com.example.ui.theme.CustomThemeConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemeRepository(
    private val themeConfigDao: ThemeConfigDao
) {
    suspend fun ensureDefaultTheme() {
        if (themeConfigDao.getThemeConfig() == null) {
            themeConfigDao.saveThemeConfig(
                ThemeConfigEntity(
                    id = 1,
                    primaryColorHex = "#D4AF37",
                    secondaryColorHex = "#2A0845",
                    accentColorHex = "#FFD700",
                    backgroundColorHex = "#0D061A",
                    cardRadiusDp = 16,
                    themeMode = "dark"
                )
            )
        }
    }

    fun getThemeConfigFlow(): Flow<CustomThemeConfig> {
        return themeConfigDao.getThemeConfigFlow().map { entity ->
            if (entity != null) {
                CustomThemeConfig(
                    primaryColorHex = entity.primaryColorHex,
                    secondaryColorHex = entity.secondaryColorHex,
                    accentColorHex = entity.accentColorHex,
                    backgroundColorHex = entity.backgroundColorHex,
                    cardRadiusDp = entity.cardRadiusDp,
                    themeMode = entity.themeMode
                )
            } else {
                CustomThemeConfig()
            }
        }
    }

    suspend fun saveThemeConfig(config: CustomThemeConfig) {
        themeConfigDao.saveThemeConfig(
            ThemeConfigEntity(
                id = 1,
                primaryColorHex = config.primaryColorHex,
                secondaryColorHex = config.secondaryColorHex,
                accentColorHex = config.accentColorHex,
                backgroundColorHex = config.backgroundColorHex,
                cardRadiusDp = config.cardRadiusDp,
                themeMode = config.themeMode
            )
        )
    }
}

class AddressRepository(
    private val addressDao: AddressDao
) {
    suspend fun ensureInitialAddresses() {
        InitialData.sampleAddresses.forEach { addressDao.insertAddress(it) }
    }

    fun getAllAddresses(): Flow<List<UserAddress>> {
        return addressDao.getAllAddresses().map { list ->
            list.map {
                UserAddress(
                    id = it.id,
                    fullName = it.fullName,
                    phoneNumber = it.phoneNumber,
                    streetAddress = it.streetAddress,
                    apartment = it.apartment,
                    city = it.city,
                    state = it.state,
                    pincode = it.pincode,
                    addressType = it.addressType,
                    isDefault = it.isDefault
                )
            }
        }
    }

    suspend fun addAddress(address: UserAddress): Long {
        val entity = AddressEntity(
            fullName = address.fullName,
            phoneNumber = address.phoneNumber,
            streetAddress = address.streetAddress,
            apartment = address.apartment,
            city = address.city,
            state = address.state,
            pincode = address.pincode,
            addressType = address.addressType,
            isDefault = address.isDefault
        )
        val id = addressDao.insertAddress(entity)
        if (address.isDefault) {
            addressDao.clearOtherDefaults(id)
        }
        return id
    }

    suspend fun setDefaultAddress(id: Long) {
        // Fetch and update
    }

    suspend fun deleteAddress(id: Long) {
        addressDao.deleteAddressById(id)
    }
}

class NotificationRepository(
    private val notificationDao: NotificationDao
) {
    fun getAllNotifications(): Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()
    fun getUnreadCount(): Flow<Int> = notificationDao.getUnreadCount()
    suspend fun markAsRead(id: Long) = notificationDao.markAsRead(id)
    suspend fun markAllAsRead() = notificationDao.markAllAsRead()
}
