package com.cekdapur.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.remote.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlin.time.Duration.Companion.hours

/**
 * Handles uploading, signing, and deleting food item photos in the private `food-images` bucket.
 */
class FoodImageRepository {

    private val bucketName = "food-images"
    private val maxBytes = 5 * 1024 * 1024 // 5 MB bucket limit

    suspend fun uploadFoodImage(context: Context, imageUri: Uri): Result<String> {
        return try {
            val userId = AnonymousAuth.ensureAnonymousUser()
            val bytes = withContext(Dispatchers.IO) {
                readAndCompressIfNeeded(context, imageUri)
            }
            val objectPath = "$userId/${UUID.randomUUID()}.jpg"

            SupabaseClient.client.storage
                .from(bucketName)
                .upload(objectPath, bytes) {
                    upsert = false
                    contentType = ContentType.Image.JPEG
                }

            Result.success(objectPath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createSignedUrl(imagePath: String): Result<String> {
        return try {
            AnonymousAuth.ensureAnonymousUser()
            val url = SupabaseClient.client.storage
                .from(bucketName)
                .createSignedUrl(path = imagePath, expiresIn = 1.hours)
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFoodImage(imagePath: String): Result<Unit> {
        return try {
            AnonymousAuth.ensureAnonymousUser()
            SupabaseClient.client.storage
                .from(bucketName)
                .delete(imagePath)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readAndCompressIfNeeded(context: Context, uri: Uri): ByteArray {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Tidak dapat membaca file gambar")

        if (rawBytes.size <= maxBytes) {
            val mime = context.contentResolver.getType(uri)
            if (mime == "image/jpeg" || mime == "image/png" || mime == "image/webp") {
                return rawBytes
            }
        }

        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: throw IllegalStateException("Format gambar tidak didukung")

        val output = ByteArrayOutputStream()
        var quality = 85
        do {
            output.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            quality -= 15
        } while (output.size() > maxBytes && quality >= 25)

        bitmap.recycle()
        return output.toByteArray()
    }
}
