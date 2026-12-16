
package com.cekdapur.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StockHistory(
    val id: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("food_item_id")
    val foodItemId: String? = null,

    @SerialName("item_name")
    val itemName: String,

    @SerialName("item_image_path")
    val itemImagePath: String? = null,

    val action: String,

    @SerialName("quantity_before")
    val quantityBefore: Double? = null,

    @SerialName("quantity_after")
    val quantityAfter: Double? = null,

    val unit: String,

    @SerialName("created_at")
    val createdAt: String
)
