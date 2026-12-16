
package com.cekdapur.app.data.remote

import com.cekdapur.app.data.model.StockHistory
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers

interface RiwayatApiService {

    @GET("stock_histories")
    @Headers("Accept: application/json")
    suspend fun getRiwayat(): Response<List<StockHistory>>
}
