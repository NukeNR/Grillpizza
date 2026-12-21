package hr.ferit.grillpizza.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.grillpizza.model.Product
import hr.ferit.grillpizza.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** Adds the product if its id is blank, otherwise updates it. */
    fun saveProduct(product: Product, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _saving.value = true
            _error.value = null
            try {
                if (product.id.isBlank()) repository.addProduct(product)
                else repository.updateProduct(product)
                onDone()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Could not save product."
            } finally {
                _saving.value = false
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _error.value = null
            try {
                repository.deleteProduct(productId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Could not delete product."
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
