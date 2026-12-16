package com.cekdapur.app.data.repository

import com.cekdapur.app.data.model.CreateFoodItemRequest
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.model.UpdateFoodItemRequest
import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException

/**
 * Repository for CRUD operations on the `food_items` table via Supabase Postgrest.
 */
class FoodRepository {

    private val table = "food_items"

    suspend fun getFoodItems(): Result<List<FoodItem>> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .select {
                order("expiry_date", Order.ASCENDING, nullsFirst = false)
                order("created_at", Order.DESCENDING)
            }
            .decodeList<FoodItem>()
    }

    suspend fun getFoodItemById(id: String): Result<FoodItem> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeSingle<FoodItem>()
    }

    suspend fun createFoodItem(request: CreateFoodItemRequest): Result<FoodItem> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .insert(request) {
                select()
            }
            .decodeSingle<FoodItem>()
    }

    suspend fun updateFoodItem(
        id: String,
        request: UpdateFoodItemRequest
    ): Result<FoodItem> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .update(request) {
                select()
                filter {
                    eq("id", id)
                }
            }
            .decodeSingle<FoodItem>()
    }

    suspend fun deleteFoodItem(id: String): Result<Unit> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .delete {
                filter {
                    eq("id", id)
                }
            }
    }

    private suspend inline fun <T> runWithAuth(crossinline block: suspend () -> T): Result<T> {
        return try {
            AnonymousAuth.ensureAnonymousUser()
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
