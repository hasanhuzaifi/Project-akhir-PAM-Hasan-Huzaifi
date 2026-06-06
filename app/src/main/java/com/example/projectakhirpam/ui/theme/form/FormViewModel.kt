package com.example.projectakhirpam.ui.form

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.domain.model.Category
import com.example.projectakhirpam.domain.model.Wishlist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class FormUiState(
    val wishlist: Wishlist? = null,
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class FormViewModel(private val repository: WishlistRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val cats = repository.getCategories()
                _uiState.value = _uiState.value.copy(categories = cats)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun loadWishlist(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val item = repository.getWishlistById(id)
                _uiState.value = _uiState.value.copy(wishlist = item, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message,
                    isLoading = false
                )
            }
        }
    }

    fun saveWishlist(
        context: Context,
        wishlistId: String?,
        itemName: String,
        price: String,
        storeName: String,
        description: String,
        categoryId: String,
        priority: String,
        targetDate: String,
        imageUri: Uri?,
        existingImageUrl: String?
    ) {
        if (itemName.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama barang tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                val imageUrl = if (imageUri != null) {
                    repository.uploadImage(context, imageUri)
                } else {
                    existingImageUrl
                }

                // FIX: id dikosongkan saat insert agar repository yang isi UUID-nya
                val item = Wishlist(
                    id = wishlistId ?: "",   // kosong = insert baru, repository akan buat UUID
                    itemName = itemName.trim(),
                    price = price.replace(",", "").replace(".", "").toDoubleOrNull(),
                    storeName = storeName.trim().takeIf { it.isNotEmpty() },
                    description = description.trim().takeIf { it.isNotEmpty() },
                    categoryId = categoryId,
                    priority = priority,
                    targetDate = targetDate.trim().takeIf { it.isNotEmpty() },
                    imageUrl = imageUrl
                )

                if (wishlistId == null) {
                    // INSERT — repository akan set id dan userId
                    repository.insertWishlist(item)
                } else {
                    // UPDATE — pertahankan id yang ada
                    repository.updateWishlist(item)
                }
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "Gagal menyimpan"
                )
            }
        }
    }
}
