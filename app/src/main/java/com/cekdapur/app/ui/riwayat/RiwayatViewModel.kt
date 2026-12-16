
package com.cekdapur.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cekdapur.app.data.model.StockHistory
import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.data.repository.RiwayatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RiwayatUiState(
    val isLoading: Boolean = false,
    val riwayat: List<StockHistory> = emptyList(),
    val error: String? = null
)

class RiwayatViewModel : ViewModel() {

    private val repository = RiwayatRepository()

    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    fun loadRiwayat() {
        viewModelScope.launch {
            _uiState.value = RiwayatUiState(isLoading = true)

            try {
                AnonymousAuth.ensureAnonymousUser()

                val data = repository.getRiwayat()

                _uiState.value = RiwayatUiState(
                    isLoading = false,
                    riwayat = data
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = RiwayatUiState(
                    isLoading = false,
                    error = e.message ?: "Gagal mengambil data riwayat"
                )
            }
        }
    }
}
