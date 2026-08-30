package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.OrderStatus
import com.example.data.model.ProductVariant
import com.example.data.model.TrackingCheckpoint
import com.example.data.model.UserAddress
import com.example.data.model.OrderItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = try {
        OrderStatus.valueOf(value)
    } catch (e: Exception) {
        OrderStatus.CONFIRMED
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        if (list == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return moshi.adapter<List<String>>(type).toJson(list)
    }

    @TypeConverter
    fun toStringList(json: String?): List<String> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return moshi.adapter<List<String>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromStringMap(map: Map<String, String>?): String {
        if (map == null) return "{}"
        val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return moshi.adapter<Map<String, String>>(type).toJson(map)
    }

    @TypeConverter
    fun toStringMap(json: String?): Map<String, String> {
        if (json.isNullOrEmpty()) return emptyMap()
        val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return moshi.adapter<Map<String, String>>(type).fromJson(json) ?: emptyMap()
    }

    @TypeConverter
    fun fromVariantList(list: List<ProductVariant>?): String {
        if (list == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, ProductVariant::class.java)
        return moshi.adapter<List<ProductVariant>>(type).toJson(list)
    }

    @TypeConverter
    fun toVariantList(json: String?): List<ProductVariant> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, ProductVariant::class.java)
        return moshi.adapter<List<ProductVariant>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromOrderItemList(list: List<OrderItem>?): String {
        if (list == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, OrderItem::class.java)
        return moshi.adapter<List<OrderItem>>(type).toJson(list)
    }

    @TypeConverter
    fun toOrderItemList(json: String?): List<OrderItem> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, OrderItem::class.java)
        return moshi.adapter<List<OrderItem>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromCheckpointList(list: List<TrackingCheckpoint>?): String {
        if (list == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, TrackingCheckpoint::class.java)
        return moshi.adapter<List<TrackingCheckpoint>>(type).toJson(list)
    }

    @TypeConverter
    fun toCheckpointList(json: String?): List<TrackingCheckpoint> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, TrackingCheckpoint::class.java)
        return moshi.adapter<List<TrackingCheckpoint>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromUserAddress(address: UserAddress?): String {
        if (address == null) return "{}"
        return moshi.adapter(UserAddress::class.java).toJson(address)
    }

    @TypeConverter
    fun toUserAddress(json: String?): UserAddress {
        if (json.isNullOrEmpty()) return UserAddress(0, "", "", "", "", "", "", "")
        return moshi.adapter(UserAddress::class.java).fromJson(json) ?: UserAddress(0, "", "", "", "", "", "", "")
    }
}
