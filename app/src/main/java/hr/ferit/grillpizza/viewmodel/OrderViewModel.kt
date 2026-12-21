package hr.ferit.grillpizza.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.grillpizza.model.Order
import hr.ferit.grillpizza.model.OrderStatus
import hr.ferit.grillpizza.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrderViewModel(
    private val repository: OrderRepository = OrderRepository()
) : ViewModel() {

    private val _placing = MutableStateFlow(false)
    val placing: StateFlow<Boolean> = _placing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Only starts listening when an admin screen collects it.
    val allOrders: StateFlow<List<Order>> = repository.observeAllOrders()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun myOrders(userId: String): Flow<List<Order>> =
        if (userId.isBlank()) flowOf(emptyList())
        else repository.observeUserOrders(userId).catch { emit(emptyList()) }

    fun placeOrder(order: Order, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _placing.value = true
            _error.value = null
            try {
                val id = repository.placeOrder(order)
                onSuccess(id)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Could not place order."
            } finally {
                _placing.value = false
            }
        }
    }

    fun updateStatus(orderId: String, status: String) {
        viewModelScope.launch {
            try {
                repository.updateStatus(orderId, OrderStatus.fromString(status))
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Could not update order."
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
