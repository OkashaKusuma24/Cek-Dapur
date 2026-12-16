
package com.cekdapur.app.data.repository

import com.cekdapur.app.data.model.StockHistory
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class RiwayatRepository {

    suspend fun getRiwayat(): List<StockHistory> {
        return SupabaseClient.client
            .from("stock_histories")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<StockHistory>()
    }
}
