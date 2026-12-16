package com.cekdapur.app.data.repository

import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException

/**
 * Repository wrapping anonymous Supabase authentication for ViewModels.
 */
class AuthRepository {

    /**
     * Ensures an active anonymous user session exists and returns the user ID.
     */
    suspend fun ensureAnonymousSession(): Result<String> {
        return try {
            Result.success(AnonymousAuth.ensureAnonymousUser())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Returns the currently cached user ID if a session is loaded, or null otherwise.
     */
    fun getCurrentUserId(): String? {
        return SupabaseClient.client.auth.currentUserOrNull()?.id
    }
}
