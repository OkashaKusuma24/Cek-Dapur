package com.cekdapur.app.data.repository

import com.cekdapur.app.data.model.CreateFoodItemRequest
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.model.UpdateFoodItemRequest
import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.JsonUnquotedLiteral
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.math.BigDecimal

/**
 * Repository for CRUD operations on `food_items` and stock history RPCs via Supabase Postgrest.
 */
class FoodRepository {

    private val table = "food_items"

    suspend fun getFoodItems(): Result<List<FoodItem>> = runWithAuth {
        SupabaseClient.client
            .from(table)
            .select {
                filter {
                    gt("quantity", 0)
                }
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

    @OptIn(ExperimentalSerializationApi::class)
    suspend fun changeFoodStock(
        id: String,
        newQuantity: BigDecimal,
        action: String
    ): Result<Unit> = runWithAuth {
        val params = buildJsonObject {
            put("p_food_item_id", id)
            put("p_new_quantity", JsonUnquotedLiteral(newQuantity.toPlainString()))
            put("p_action", action)
        }
        SupabaseClient.client.postgrest.rpc(
            function = "change_food_stock",
            parameters = params
        )
        Unit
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
