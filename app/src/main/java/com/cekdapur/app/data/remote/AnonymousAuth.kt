
package com.cekdapur.app.data.remote

import io.github.jan.supabase.auth.auth

object AnonymousAuth {

    suspend fun ensureAnonymousUser(): String {
        val auth = SupabaseClient.client.auth

        auth.awaitInitialization()

        val existingUser = auth.currentUserOrNull()

        if (existingUser != null) {
            return existingUser.id
        }

        auth.signInAnonymously()

        val newUser = auth.currentUserOrNull()
            ?: throw Exception("Gagal mendapatkan user ID")

        return newUser.id
    }
}
