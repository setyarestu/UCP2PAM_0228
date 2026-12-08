package com.example.ternakku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.KatalogRepository
import com.example.ternakku.datamodel.KatalogRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AddKatalogUiState(
    val isSaving: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AddKatalogViewModel(private val repository: KatalogRepository) : ViewModel() {
    private val _state = MutableStateFlow(AddKatalogUiState())
    val state: StateFlow<AddKatalogUiState> = _state

    fun save(nama: String, jenis: String, hargaText: String, deskripsi: String) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null) {
            _state.value = AddKatalogUiState(error = "Nama, jenis, dan harga (angka) wajib diisi")
            return
        }
        viewModelScope.launch {
            _state.value = AddKatalogUiState(isSaving = true)
            repository.create(KatalogRequest(nama.trim(), jenis.trim(), harga, deskripsi.trim()))
                .onSuccess { _state.value = AddKatalogUiState(success = true) }
                .onFailure {
                    _state.value = AddKatalogUiState(error = it.message ?: "Gagal menyimpan")
                }
        }
    }
}

class AddKatalogViewModelFactory(private val repository: KatalogRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AddKatalogViewModel(repository) as T
}
