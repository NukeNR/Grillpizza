package hr.ferit.grillpizza.ui.customer


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import hr.ferit.grillpizza.ui.components.StatusBadge
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private data class OrderDetailProductUi(
    val name: String,
    val quantity: Int,
    val price: Double
)

private data class OrderDetailUi(
    val id: String,
    val date: String,
    val status: String,
    val orderType: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val paymentMethod: String,
    val products: List<OrderDetailProductUi>
)

private val sampleOrderDetails = listOf(
    OrderDetailUi(
        id = "ORD-1001",
        date = "17 Dec 2026, 12:30",
        status = "PREPARING",
        orderType = "Delivery",
        customerName = "John Smith",
        phone = "+385 91 123 4567",
        address = "Example Street 10, Osijek",
        paymentMethod = "Cash",
        products = listOf(
            OrderDetailProductUi("Classic Burger", 2, 6.50),
            OrderDetailProductUi("Margherita Pizza", 1, 8.00),
            OrderDetailProductUi("French Fries", 1, 3.00)
        )
    ),
    OrderDetailUi(
        id = "ORD-1002",
        date = "15 Dec 2026, 18:15",
        status = "READY",
        orderType = "Pickup",
        customerName = "John Smith",
        phone = "+385 91 123 4567",
        address = "",
        paymentMethod = "Cash",
        products = listOf(
            OrderDetailProductUi("Pepperoni Pizza", 1, 9.50),
            OrderDetailProductUi("Coca-Cola", 1, 2.50),
            OrderDetailProductUi("French Fries", 2, 3.00)
        )
    )
)

@Composable
fun OrderDetailsScreen(
    orderId: String
) {
    val order = sampleOrderDetails.find { it.id == orderId }

    if (order == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Order not found",
                style = MaterialTheme.typography.titleLarge
            )
        }
        return
    }

    val totalPrice = order.products.sumOf {
        it.price * it.quantity
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Order Details",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = order.id,
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryRed,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = order.date,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Current status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Current Status",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                StatusBadge(status = order.status)

                Spacer(modifier = Modifier.height(16.dp))

                OrderProgressTracker(status = order.status)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Ordered products
        Text(
            text = "Your Items",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                order.products.forEachIndexed { index, product ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${product.quantity} × ${product.name}",
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = String.format(
                                    Locale.GERMANY,
                                    "%.2f € each",
                                    product.price
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = String.format(
                                Locale.GERMANY,
                                "%.2f €",
                                product.price * product.quantity
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (index < order.products.lastIndex) {
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDividerLine()

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = String.format(
                            Locale.GERMANY,
                            "%.2f €",
                            totalPrice
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Customer information
        Text(
            text = "Order Information",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                InformationRow("Customer", order.customerName)
                InformationRow("Phone", order.phone)
                InformationRow("Order Type", order.orderType)

                if (order.orderType == "Delivery") {
                    InformationRow("Address", order.address)
                }

                InformationRow("Payment", order.paymentMethod)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun OrderProgressTracker(
    status: String
) {
    val steps = listOf(
        "Pending",
        "Preparing",
        "Ready",
        "Completed"
    )

    val currentStep = when (status.uppercase()) {
        "PENDING" -> 0
        "PREPARING" -> 1
        "READY" -> 2
        "COMPLETED" -> 3
        else -> -1
    }

    if (status.uppercase() == "CANCELLED" ||
        status.uppercase() == "CANCELED"
    ) {
        Text(
            text = "This order has been cancelled.",
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Medium
        )
        return
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        steps.forEachIndexed { index, step ->
            val completed = index <= currentStep

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.height(30.dp),
                    shape = CircleShape,
                    color = if (completed) {
                        PrimaryRed
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (completed) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(2.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = step,
                    modifier = Modifier.padding(start = 12.dp),
                    fontWeight = if (index == currentStep) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    },
                    color = if (completed) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun InformationRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HorizontalDividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}