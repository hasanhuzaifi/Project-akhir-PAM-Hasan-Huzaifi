package com.example.projectakhirpam.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.domain.model.Wishlist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val wishlist: Wishlist? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false
)

class DetailViewModel(private val repository: WishlistRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState

    fun loadWishlist(id: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)
            try {
                val item = repository.getWishlistById(id)
                _uiState.value = DetailUiState(wishlist = item)
            } catch (e: Exception) {
                _uiState.value = DetailUiState(errorMessage = e.message)
            }
        }
    }

    fun deleteWishlist(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteWishlist(id)
                _uiState.value = _uiState.value.copy(isDeleted = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }
}