package com.cekdapur.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoodItem(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val name: String,
    val category: String? = null,
    val quantity: Double,
    val unit: String,
    @SerialName("expiry_date")
    val expiryDate: String,
    @SerialName("storage_location")
    val storageLocation: String? = null,
    val notes: String? = null,
    @SerialName("is_demo")
    val isDemo: Boolean = false,
    val status: String = "active",
    @SerialName("snoozed_until")
    val snoozedUntil: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("image_path")
    val imagePath: String? = null
)