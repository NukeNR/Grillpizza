package hr.ferit.grillpizza.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatEuro(price: Double): String =
    String.format(Locale.GERMANY, "%.2f €", price)

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))

fun categoryEmoji(category: String): String = when (category) {
    "Burgers" -> "🍔"
    "Pizza" -> "🍕"
    "Grill" -> "🍗"
    "Sides" -> "🍟"
    "Drinks" -> "🥤"
    else -> "🍽️"
}
