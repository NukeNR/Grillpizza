package hr.ferit.grillpizza.model

data class CartItem(
    val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val quantity: Int = 1
) {
    val subtotal: Double
        get() = price * quantity

    companion object {
        fun fromProduct(product: Product, quantity: Int = 1): CartItem = CartItem(
            productId = product.id,
            name = product.name,
            price = product.price,
            imageUrl = product.imageUrl,
            quantity = quantity
        )
    }
}