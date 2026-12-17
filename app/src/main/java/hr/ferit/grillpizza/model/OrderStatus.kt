package hr.ferit.grillpizza.model

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    PREPARING("Preparing"),
    READY("Ready"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromString(value: String): OrderStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}