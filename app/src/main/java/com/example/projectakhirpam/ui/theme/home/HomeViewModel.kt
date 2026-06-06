package com.example.projectakhirpam.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.domain.model.Wishlist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val wishlists: List<Wishlist> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(private val repository: WishlistRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    // FIX: hapus init { loadWishlists() }
    // loadWishlists() sekarang HANYA dipanggil dari HomeScreen via LaunchedEffect
    // sehingga dipastikan sesi sudah aktif saat data di-fetch

    fun loadWishlists() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val userId = repository.currentUserId()
                Log.d("HomeViewModel", "currentUserId = $userId")
                Log.d("HomeViewModel", "isLoggedIn = ${repository.isLoggedIn()}")

                if (userId == null) {
                    // Sesi belum siap, coba lagi sebentar
                    Log.w("HomeViewModel", "userId null, skip loading")
                    _uiState.value = HomeUiState()
                    return@launch
                }

                val list = repository.getWishlists()
                Log.d("HomeViewModel", "wishlists loaded: ${list.size} items")
                _uiState.value = HomeUiState(wishlists = list)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error loading wishlists: ${e.message}", e)
                _uiState.value = HomeUiState(errorMessage = e.message)
            }
        }
    }

    fun deleteWishlist(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteWishlist(id)
                loadWishlists()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }
}
