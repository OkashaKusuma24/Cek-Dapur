package com.cekdapur.app.data.remote

import io.github.jan.supabase.auth.auth

/**
 * Ensures an anonymous Supabase user session exists and returns the user ID.
 */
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
            ?: throw IllegalStateException("Gagal mendapatkan user ID")

        return newUser.id
    }
}
