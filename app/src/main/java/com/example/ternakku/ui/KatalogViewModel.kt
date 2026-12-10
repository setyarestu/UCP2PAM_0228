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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    // Daftar hewan yang sudah difilter berdasarkan kata kunci (nama atau jenis)
    val filtered: StateFlow<List<Katalog>> =
        combine(_state, _query) { s, q ->
            val kata = q.trim().lowercase()
            if (kata.isEmpty()) s.items
            else s.items.filter {
                it.nama.lowercase().contains(kata) || it.jenis.lowercase().contains(kata)
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setQuery(q: String) { _query.value = q }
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
