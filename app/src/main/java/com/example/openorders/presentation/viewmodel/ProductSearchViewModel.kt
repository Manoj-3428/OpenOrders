package com.example.openorders.presentation.viewmodel

import android.graphics.Bitmap
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openorders.data.repository.ProductRepository
import kotlinx.coroutines.launch

sealed class ProductSearchState {
    object Idle : ProductSearchState()
    object Loading : ProductSearchState()
    data class Success(val result: String) : ProductSearchState()
    data class Error(val message: String) : ProductSearchState()
}

class ProductSearchViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _searchState = mutableStateOf<ProductSearchState>(ProductSearchState.Idle)
    val searchState: State<ProductSearchState> = _searchState

    private val _selectedImages = mutableStateOf<List<Bitmap>>(emptyList())
    val selectedImages: State<List<Bitmap>> = _selectedImages

    fun addImage(bitmap: Bitmap) {
        _selectedImages.value = _selectedImages.value + bitmap
    }

    fun removeImage(index: Int) {
        _selectedImages.value = _selectedImages.value.filterIndexed { i, _ -> i != index }
    }

    fun clearImages() {
        _selectedImages.value = emptyList()
    }

    fun searchProduct(query: String) {
        if (query.isBlank() && _selectedImages.value.isEmpty()) {
            _searchState.value = ProductSearchState.Error("Please provide text or select at least one image")
            return
        }

        viewModelScope.launch {
            _searchState.value = ProductSearchState.Loading
            
            val result = repository.analyzeProduct(
                textQuery = query.ifBlank { null },
                images = _selectedImages.value.ifEmpty { null }
            )

            _searchState.value = result.fold(
                onSuccess = { response ->
                    val content = response.choices.firstOrNull()?.message?.content
                    if (content.isNullOrBlank()) {
                        ProductSearchState.Error("No response from AI")
                    } else {
                        ProductSearchState.Success(content)
                    }
                },
                onFailure = { exception ->
                    ProductSearchState.Error(
                        exception.message ?: "An unknown error occurred"
                    )
                }
            )
        }
    }

    fun resetState() {
        _searchState.value = ProductSearchState.Idle
    }
}

