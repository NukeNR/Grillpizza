package hr.ferit.grillpizza.model

import com.google.firebase.firestore.DocumentId

data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "Grill",
    val imageUrl: String = "",
    val available: Boolean = true
)