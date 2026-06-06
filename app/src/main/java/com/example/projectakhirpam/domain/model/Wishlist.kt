package com.example.projectakhirpam.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Wishlist(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("item_name") val itemName: String = "",
    val description: String? = null,
    val price: Double? = null,
    @SerialName("store_name") val storeName: String? = null,
    val priority: String? = null,
    @SerialName("target_date") val targetDate: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_purchased") val isPurchased: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)