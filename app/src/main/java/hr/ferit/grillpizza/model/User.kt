package hr.ferit.grillpizza.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val role: String = Role.CUSTOMER.value,
    val createdAt: Long = System.currentTimeMillis()
) {
    val userRole: Role
        get() = Role.fromString(role)

    val isAdmin: Boolean
        get() = userRole == Role.ADMIN
}

