package hr.ferit.grillpizza.repository


import hr.ferit.grillpizza.model.Cart
import hr.ferit.grillpizza.model.CartItem
import hr.ferit.grillpizza.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartRepository {

    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()

    /**
     * Adds a product to the cart.
     * If it already exists, increases its quantity.
     */
    fun addProduct(product: Product, quantity: Int = 1) {
        if (!product.available || quantity <= 0) return

        val currentItems = _cart.value.items.toMutableList()

        val existingIndex = currentItems.indexOfFirst {
            it.productId == product.id
        }

        if (existingIndex >= 0) {
            val existingItem = currentItems[existingIndex]

            currentItems[existingIndex] = existingItem.copy(
                quantity = existingItem.quantity + quantity
            )
        } else {
            currentItems.add(
                CartItem.fromProduct(product, quantity)
            )
        }

        updateCart(currentItems)
    }

    /**
     * Increases the quantity of a cart item.
     */
    fun increaseQuantity(productId: String) {
        val updatedItems = _cart.value.items.map { item ->
            if (item.productId == productId) {
                item.copy(quantity = item.quantity + 1)
            } else {
                item
            }
        }

        updateCart(updatedItems)
    }

    /**
     * Decreases quantity or removes the item if quantity reaches zero.
     */
    fun decreaseQuantity(productId: String) {
        val updatedItems = _cart.value.items.mapNotNull { item ->
            if (item.productId == productId) {
                if (item.quantity > 1) {
                    item.copy(quantity = item.quantity - 1)
                } else {
                    null
                }
            } else {
                item
            }
        }

        updateCart(updatedItems)
    }

    /**
     * Removes a product completely from the cart.
     */
    fun removeProduct(productId: String) {
        val updatedItems = _cart.value.items.filterNot {
            it.productId == productId
        }

        updateCart(updatedItems)
    }

    /**
     * Clears all cart items.
     */
    fun clearCart() {
        _cart.value = Cart()
    }

    /**
     * Returns the current cart.
     */
    fun getCart(): Cart {
        return _cart.value
    }

    private fun updateCart(items: List<CartItem>) {
        _cart.value = Cart(items = items)
    }
}