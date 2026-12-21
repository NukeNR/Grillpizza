package hr.ferit.grillpizza.model

import com.google.firebase.firestore.Exclude

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val role: String = Role.CUSTOMER.value,
    val createdAt: Long = System.currentTimeMillis()
) {
    @get:Exclude
    val userRole: Role
        get() = Role.fromString(role)

    @get:Exclude
    val isAdmin: Boolean
        get() = userRole == Role.ADMIN
}
