package hr.ferit.grillpizza.model

enum class Role(val value: String) {
    CUSTOMER("customer"),
    ADMIN("admin");

    companion object {
        fun fromString(value: String): Role =
            entries.find { it.value.equals(value, ignoreCase = true) } ?: CUSTOMER
    }
}