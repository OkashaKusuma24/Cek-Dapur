package com.cekdapur.app.ui.stok

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cekdapur.app.data.model.CreateFoodItemRequest
import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.model.UpdateFoodItemRequest
import com.cekdapur.app.data.repository.FoodImageRepository
import com.cekdapur.app.data.repository.FoodRepository
import com.cekdapur.app.util.ExpiryHelper
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

enum class StorageFilter(val label: String) {
    SEMUA("Semua"),
    KULKAS("Kulkas"),
    FREEZER("Freezer"),
    RAK("Rak")
}

data class StokUiState(
    val items: List<FoodItem> = emptyList(),
    val imageUrls: Map<String, String> = emptyMap(),
    val searchQuery: String = "",
    val selectedLocation: StorageFilter = StorageFilter.SEMUA,
    val showUrgentOnly: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val expiringSoonCount: Int
        get() = items.count { item ->
            val days = ExpiryHelper.daysUntilExpiry(item.expiryDate)
            days != null && days <= 7
        }

    val filteredItems: List<FoodItem>
        get() = items.filter { item ->
            val matchesLocation = selectedLocation == StorageFilter.SEMUA ||
                item.storageLocation.equals(selectedLocation.label, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery.trim(), ignoreCase = true)
            val matchesUrgency = !showUrgentOnly || run {
                val days = ExpiryHelper.daysUntilExpiry(item.expiryDate)
                days != null && days <= 7
            }
            matchesLocation && matchesQuery && matchesUrgency
        }
}

/**
 * ViewModel managing food stock state and Storage signed image URLs across configuration changes.
 */
class StokViewModel(
    private val repository: FoodRepository = FoodRepository(),
    private val imageRepository: FoodImageRepository = FoodImageRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StokUiState(isLoading = true))
    val uiState: StateFlow<StokUiState> = _uiState.asStateFlow()

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getFoodItems()
                .onSuccess { list ->
                    _uiState.update { it.copy(items = list, isLoading = false) }
                    resolveSignedUrls(list.mapNotNull { it.imagePath })
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Gagal memuat daftar stok"
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onLocationFilterChange(filter: StorageFilter) {
        _uiState.update { it.copy(selectedLocation = filter) }
    }

    fun onShowUrgentOnly(urgentOnly: Boolean) {
        _uiState.update { it.copy(showUrgentOnly = urgentOnly) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun getItemById(id: String): FoodItem? {
        return _uiState.value.items.firstOrNull { it.id == id }
    }

    fun createItem(
        context: Context,
        name: String,
        quantity: BigDecimal,
        unit: String,
        expiryDate: String?,
        storageLocation: String,
        notes: String?,
        localImageUri: Uri? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val uploadedPath = if (localImageUri != null) {
                val uploadResult = imageRepository.uploadFoodImage(context, localImageUri)
                if (uploadResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = uploadResult.exceptionOrNull()?.localizedMessage
                                ?: "Gagal mengunggah foto"
                        )
                    }
                    return@launch
                }
                uploadResult.getOrNull()
            } else {
                null
            }

            val request = CreateFoodItemRequest(
                name = name.trim(),
                quantity = quantity,
                unit = unit.trim().ifEmpty { "pcs" },
                expiryDate = expiryDate?.takeIf { it.isNotBlank() },
                storageLocation = storageLocation,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                imagePath = uploadedPath
            )

            repository.createFoodItem(request)
                .onSuccess { created ->
                    _uiState.update { state ->
                        state.copy(
                            items = sortItems(state.items + created),
                            isSubmitting = false,
                            successMessage = "${created.name} berhasil ditambahkan"
                        )
                    }
                    created.imagePath?.let { resolveSignedUrls(listOf(it)) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.localizedMessage ?: "Gagal menambah barang"
                        )
                    }
                }
        }
    }

    fun updateItem(
        context: Context,
        existingItem: FoodItem,
        name: String,
        quantity: BigDecimal,
        unit: String,
        expiryDate: String?,
        storageLocation: String,
        notes: String?,
        newLocalImageUri: Uri? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val newImagePath = if (newLocalImageUri != null) {
                val uploadResult = imageRepository.uploadFoodImage(context, newLocalImageUri)
                if (uploadResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = uploadResult.exceptionOrNull()?.localizedMessage
                                ?: "Gagal mengunggah foto baru"
                        )
                    }
                    return@launch
                }
                uploadResult.getOrNull()
            } else {
                existingItem.imagePath
            }

            val request = UpdateFoodItemRequest(
                name = name.trim(),
                category = existingItem.category,
                quantity = quantity,
                unit = unit.trim().ifEmpty { "pcs" },
                expiryDate = expiryDate?.takeIf { it.isNotBlank() },
                storageLocation = storageLocation,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                imagePath = newImagePath
            )

            repository.updateFoodItem(existingItem.id, request)
                .onSuccess { updated ->
                    if (newLocalImageUri != null && !existingItem.imagePath.isNullOrBlank()) {
                        imageRepository.deleteFoodImage(existingItem.imagePath)
                    }
                    _uiState.update { state ->
                        state.copy(
                            items = sortItems(state.items.map { if (it.id == existingItem.id) updated else it }),
                            isSubmitting = false,
                            successMessage = "${updated.name} berhasil diperbarui"
                        )
                    }
                    updated.imagePath?.let { resolveSignedUrls(listOf(it)) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.localizedMessage ?: "Gagal memperbarui barang"
                        )
                    }
                }
        }
    }

    fun deleteItem(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val oldImagePath = getItemById(id)?.imagePath
            repository.deleteFoodItem(id)
                .onSuccess {
                    if (!oldImagePath.isNullOrBlank()) {
                        imageRepository.deleteFoodImage(oldImagePath)
                    }
                    _uiState.update { state ->
                        state.copy(
                            items = state.items.filterNot { it.id == id },
                            isSubmitting = false,
                            successMessage = "Barang berhasil dihapus"
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.localizedMessage ?: "Gagal menghapus barang"
                        )
                    }
                }
        }
    }

    fun recordUsage(
        item: FoodItem,
        usedQuantity: BigDecimal,
        isWasted: Boolean,
        notes: String?,
        onSuccess: (deleted: Boolean) -> Unit
    ) {
        val remaining = item.quantity.subtract(usedQuantity).max(BigDecimal.ZERO)
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            deleteItem(item.id) {
                onSuccess(true)
            }
        } else {
            val updatedNotes = notes?.trim()?.takeIf { it.isNotEmpty() } ?: item.notes
            val actionLabel = if (isWasted) "dibuang" else "dipakai"
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
                val request = UpdateFoodItemRequest(
                    name = item.name,
                    category = item.category,
                    quantity = remaining,
                    unit = item.unit,
                    expiryDate = item.expiryDate,
                    storageLocation = item.storageLocation,
                    notes = updatedNotes,
                    imagePath = item.imagePath
                )
                repository.updateFoodItem(item.id, request)
                    .onSuccess { updated ->
                        _uiState.update { state ->
                            state.copy(
                                items = sortItems(state.items.map { if (it.id == item.id) updated else it }),
                                isSubmitting = false,
                                successMessage = "${ExpiryHelper.formatQuantity(usedQuantity, item.unit)} ${item.name} dicatat $actionLabel"
                            )
                        }
                        onSuccess(false)
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage = error.localizedMessage ?: "Gagal mencatat pemakaian"
                            )
                        }
                    }
            }
        }
    }

    private fun resolveSignedUrls(paths: List<String>) {
        val existing = _uiState.value.imageUrls
        val missing = paths.filter { it.isNotBlank() && it !in existing }.distinct()
        if (missing.isEmpty()) return

        viewModelScope.launch {
            val resolved = coroutineScope {
                missing.map { path ->
                    async {
                        imageRepository.createSignedUrl(path).getOrNull()?.let { url ->
                            path to url
                        }
                    }
                }.awaitAll().filterNotNull().toMap()
            }
            if (resolved.isNotEmpty()) {
                _uiState.update { state ->
                    state.copy(imageUrls = state.imageUrls + resolved)
                }
            }
        }
    }

    private fun sortItems(list: List<FoodItem>): List<FoodItem> {
        return list.sortedWith(
            compareBy<FoodItem>(
                { ExpiryHelper.parseIsoDate(it.expiryDate) == null },
                { ExpiryHelper.parseIsoDate(it.expiryDate) },
                { it.createdAt }
            )
        )
    }
}
