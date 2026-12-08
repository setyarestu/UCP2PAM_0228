package com.example.ternakku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.KatalogRepository
import com.example.ternakku.datamodel.Katalog
import com.example.ternakku.datamodel.KatalogRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class EditKatalogUiState(
    val isLoading: Boolean = true,
    val item: Katalog? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class EditKatalogViewModel(
    private val repository: KatalogRepository,
    private val id: Int
) : ViewModel() {
    private val _state = MutableStateFlow(EditKatalogUiState())
    val state: StateFlow<EditKatalogUiState> = _state

    init {
        loadItem()
    }

    fun loadItem() {
        viewModelScope.launch {
            _state.value = EditKatalogUiState(isLoading = true)
            repository.getById(id)
                .onSuccess { _state.value = EditKatalogUiState(isLoading = false, item = it) }
                .onFailure {
                    _state.value = EditKatalogUiState(
                        isLoading = false,
                        error = it.message ?: "Gagal memuat data"
                    )
                }
        }
    }

    fun save(nama: String, jenis: String, hargaText: String, deskripsi: String) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null) {
            _state.value = _state.value.copy(error = "Nama, jenis, dan harga (angka) wajib diisi")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true, error = null)
            repository.update(id, KatalogRequest(nama.trim(), jenis.trim(), harga, deskripsi.trim()))
                .onSuccess { _state.value = _state.value.copy(isSaving = false, success = true) }
                .onFailure {
                    _state.value = _state.value.copy(
                        isSaving = false,
                        error = it.message ?: "Gagal menyimpan"
                    )
                }
        }
    }
}

class EditKatalogViewModelFactory(
    private val repository: KatalogRepository,
    private val id: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        EditKatalogViewModel(repository, id) as T
}
