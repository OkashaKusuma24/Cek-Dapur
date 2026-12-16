package com.cekdapur.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

/**
 * Represents a food item retrieved from the Supabase database.
 *
 * Property names are mapped to PostgreSQL column names
 * using kotlinx.serialization's SerialName annotation.
 */
@Serializable
data class FoodItem(

    @SerialName("id")
    val id: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("name")
    val name: String,

    @SerialName("category")
    val category: String? = null,

    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("quantity")
    val quantity: BigDecimal,

    @SerialName("unit")
    val unit: String,

    @SerialName("expiry_date")
    val expiryDate: String? = null,

    @SerialName("storage_location")
    val storageLocation: String? = null,

    @SerialName("notes")
    val notes: String? = null,

    @SerialName("image_path")
    val imagePath: String? = null,

    @SerialName("is_demo")
    val isDemo: Boolean = false,

    @SerialName("status")
    val status: String? = null,

    @SerialName("snoozed_until")
    val snoozedUntil: String? = null,

    @SerialName("created_at")
    val createdAt: String,

    @SerialName("updated_at")
    val updatedAt: String
)
