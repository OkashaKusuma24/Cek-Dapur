package com.cekdapur.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class UpdateFoodItemRequest(

    @SerialName("name")
    val name: String,

    @SerialName("category")
    val category: String?,

    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("quantity")
    val quantity: BigDecimal,

    @SerialName("unit")
    val unit: String,

    @SerialName("expiry_date")
    val expiryDate: String?,

    @SerialName("storage_location")
    val storageLocation: String?,

    @SerialName("notes")
    val notes: String?,

    @SerialName("image_path")
    val imagePath: String?
)
