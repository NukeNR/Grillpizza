package hr.ferit.grillpizza.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

data class Order(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val orderType: String = "Delivery",
    val paymentMethod: String = "Cash",
    val note: String = "",
    val items: List<CartItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val status: String = OrderStatus.PENDING.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    @get:Exclude
    val orderStatus: OrderStatus
        get() = OrderStatus.fromString(status)

    // Short, human-friendly order number derived from the Firestore ID
    @get:Exclude
    val shortId: String
        get() = id.take(6).uppercase()

    @get:Exclude
    val itemCount: Int
        get() = items.sumOf { it.quantity }
}
