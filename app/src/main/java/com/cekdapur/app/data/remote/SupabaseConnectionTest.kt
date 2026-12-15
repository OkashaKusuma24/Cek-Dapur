package com.cekdapur.app.data.remote

import io.github.jan.supabase.postgrest.from

suspend fun testSupabaseConnection(): String {
    return try {
        SupabaseClient.client
            .from("test_connection")
            .select()

        "Koneksi Supabase berhasil!"
    } catch (e: Exception) {
        "Koneksi gagal: ${e.message}"
    }
}