package com.cekdapur.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class CreateFoodItemRequest(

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
    val isDemo: Boolean = false
)
