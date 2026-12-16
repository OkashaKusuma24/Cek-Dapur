package com.cekdapur.app.data.remote

import com.cekdapur.app.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Singleton provider for the configured Supabase client.
 */
object SupabaseClient {

    val client by lazy {
        val url = BuildConfig.SUPABASE_URL.trim()
        val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
        require(url.isNotEmpty() && key.isNotEmpty()) {
            "SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY must be configured in secrets.properties"
        }

        createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
