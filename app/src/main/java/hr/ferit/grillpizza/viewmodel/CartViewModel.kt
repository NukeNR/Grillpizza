package hr.ferit.grillpizza.viewmodel

import androidx.lifecycle.ViewModel
import hr.ferit.grillpizza.model.Cart
import hr.ferit.grillpizza.model.Product
import hr.ferit.grillpizza.repository.CartRepository
import kotlinx.coroutines.flow.StateFlow

class CartViewModel(
    private val repository: CartRepository = CartRepository()
) : ViewModel() {

    val cart: StateFlow<Cart> = repository.cart

    fun add(product: Product, quantity: Int = 1) = repository.addProduct(product, quantity)
    fun increase(productId: String) = repository.increaseQuantity(productId)
    fun decrease(productId: String) = repository.decreaseQuantity(productId)
    fun remove(productId: String) = repository.removeProduct(productId)
    fun clear() = repository.clearCart()
}
