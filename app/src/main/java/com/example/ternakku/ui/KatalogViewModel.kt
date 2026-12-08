package com.example.ternakku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.KatalogRepository
import com.example.ternakku.datamodel.Katalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

data class KatalogUiState(
    val isLoading: Boolean = false,
    val items: List<Katalog> = emptyList(),
    val error: String? = null
)

class KatalogViewModel(private val repository: KatalogRepository) : ViewModel() {
    private val _state = MutableStateFlow(KatalogUiState())
    val state: StateFlow<KatalogUiState> = _state

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getAll()
                .onSuccess { _state.value = KatalogUiState(items = it) }
                .onFailure {
                    _state.value = KatalogUiState(error = it.message ?: "Gagal memuat katalog")
                }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess {
                    _events.tryEmit("Data berhasil dihapus")
                    load()
                }
                .onFailure {
                    _events.tryEmit(it.message ?: "Gagal menghapus")
                }
        }
    }
}

class KatalogViewModelFactory(private val repository: KatalogRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        KatalogViewModel(repository) as T
}
