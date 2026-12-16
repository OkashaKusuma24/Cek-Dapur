package com.cekdapur.app.data.repository

import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.from

object FoodRepository {

    private val client = SupabaseClient.client

    // READ: makanan yang masih aktif
    suspend fun getFoodItems(userId: String): List<FoodItem> {
        return client
            .from("food_items")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("status", "active")
                }
            }
            .decodeList<FoodItem>()
    }

    // CREATE
    suspend fun addFoodItem(foodItem: FoodItem) {
        client
            .from("food_items")
            .insert(foodItem)
    }

    // UPDATE DATA MAKANAN
    suspend fun updateFoodItem(foodItem: FoodItem) {
        client
            .from("food_items")
            .update(foodItem) {
                filter {
                    eq("id", foodItem.id)
                    eq("user_id", foodItem.userId)
                }
            }
    }

    // UPDATE STATUS
    suspend fun updateFoodStatus(
        foodId: String,
        userId: String,
        newStatus: String
    ) {
        require(newStatus in listOf("active", "consumed", "discarded")) {
            "Status makanan tidak valid"
        }

        client
            .from("food_items")
            .update({
                set("status", newStatus)
            }) {
                filter {
                    eq("id", foodId)
                    eq("user_id", userId)
                }
            }
    }

    // TUNDA PENGINGAT
    suspend fun snoozeFoodItem(
        foodId: String,
        userId: String,
        snoozedUntil: String
    ) {
        client
            .from("food_items")
            .update({
                set("snoozed_until", snoozedUntil)
            }) {
                filter {
                    eq("id", foodId)
                    eq("user_id", userId)
                }
            }
    }

    // DELETE
    suspend fun deleteFoodItem(
        foodId: String,
        userId: String
    ) {
        client
            .from("food_items")
            .delete {
                filter {
                    eq("id", foodId)
                    eq("user_id", userId)
                }
            }
    }
}