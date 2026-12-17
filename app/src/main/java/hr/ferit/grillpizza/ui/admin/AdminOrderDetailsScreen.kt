package hr.ferit.grillpizza.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hr.ferit.grillpizza.ui.components.StatusBadge
import hr.ferit.grillpizza.ui.theme.PrimaryRed
import java.util.Locale

private data class AdminOrderProduct(
    val name: String,
    val quantity: Int,
    val unitPrice: Double
) {
    val subtotal: Double
        get() = quantity * unitPrice
}

private data class AdminOrderDetails(
    val id: String,
    val customerName: String,
    val phone: String,
    val date: String,
    val orderType: String,
    val address: String,
    val status: String,
    val products: List<AdminOrderProduct>,
    val totalPrice: Double
)

private val adminOrderDetails = listOf(
    AdminOrderDetails(
        id = "ORD-1001",
        customerName = "John Smith",
        phone = "+385 91 123 4567",
        date = "17 December 2026, 12:30",
        orderType = "Delivery",
        address = "Vukovarska 25, Osijek",
        status = "PENDING",
        products = listOf(
            AdminOrderProduct("Pepperoni Pizza", 1, 9.50),
            AdminOrderProduct("Cheeseburger", 1, 7.00),
            AdminOrderProduct("Classic Burger", 1, 6.50),
            AdminOrderProduct("Coca-Cola", 1, 2.50)
        ),
        totalPrice = 25.50
    ),
    AdminOrderDetails(
        id = "ORD-1002",
        customerName = "Emma Wilson",
        phone = "+385 98 222 3344",
        date = "17 December 2026, 11:45",
        orderType = "Pickup",
        address = "Restaurant pickup",
        status = "PREPARING",
        products = listOf(
            AdminOrderProduct("Grilled Chicken", 1, 8.50),
            AdminOrderProduct("Classic Burger", 1, 6.50),
            AdminOrderProduct("French Fries", 1, 3.00)
        ),
        totalPrice = 18.00
    ),
    AdminOrderDetails(
        id = "ORD-1003",
        customerName = "Michael Brown",
        phone = "+385 99 555 6677",
        date = "16 December 2026, 19:20",
        orderType = "Delivery",
        address = "Europska avenija 10, Osijek",
        status = "READY",
        products = listOf(
            AdminOrderProduct("Grilled Chicken", 2, 8.50),
            AdminOrderProduct("Pepperoni Pizza", 1, 9.50),
            AdminOrderProduct("French Fries", 2, 3.00)
        ),
        totalPrice = 32.50
    ),
    AdminOrderDetails(
        id = "ORD-1004",
        customerName = "Sarah Johnson",
        phone = "+385 91 444 5566",
        date = "16 December 2026, 18:10",
        orderType = "Pickup",
        address = "Restaurant pickup",
        status = "COMPLETED",
        products = listOf(
            AdminOrderProduct("Cheeseburger", 2, 7.00)
        ),
        totalPrice = 14.00
    ),
    AdminOrderDetails(
        id = "ORD-1005",
        customerName = "David Miller",
        phone = "+385 95 111 2233",
        date = "15 December 2026, 14:05",
        orderType = "Delivery",
        address = "Strossmayerova 8, Osijek",
        status = "CANCELLED",
        products = listOf(
            AdminOrderProduct("Burger Combo", 2, 8.25)
        ),
        totalPrice = 16.50
    )
)

@Composable
fun AdminOrderDetailsScreen(
    orderId: String,
    onBack: () -> Unit,
    onStatusChange: (String, String) -> Unit
) {
    val order = adminOrderDetails.find { it.id == orderId }

    var currentStatus by rememberSaveable(orderId) {
        mutableStateOf(order?.status ?: "PENDING")
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go back"
                    )
                }

                Text(
                    text = "Order Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        if (order == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Order not found",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onBack) {
                    Text("Go Back")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = order.id,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = order.date,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StatusBadge(status = currentStatus)
                    }
                }

                item {
                    DetailsCard(title = "Customer information") {
                        DetailRow("Customer", order.customerName)
                        DetailRow("Phone", order.phone)
                    }
                }

                item {
                    DetailsCard(title = "Order information") {
                        DetailRow("Order type", order.orderType)
                        DetailRow("Address", order.address)
                        DetailRow("Payment", "Cash")
                    }
                }

                item {
                    DetailsCard(title = "Ordered products") {
                        order.products.forEach { product ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${product.quantity} × ${product.name}",
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = formatPrice(product.unitPrice) + " each",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatPrice(product.subtotal),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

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
                                text = formatPrice(order.totalPrice),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryRed
                            )
                        }
                    }
                }

                item {
                    DetailsCard(title = "Update order status") {
                        when (currentStatus) {
                            "PENDING" -> {
                                StatusActionButton(
                                    text = "Start Preparing",
                                    onClick = {
                                        updateStatus(order.id, "PREPARING") {
                                            currentStatus = it
                                            onStatusChange(order.id, it)
                                        }
                                    }
                                )
                                CancelOrderButton {
                                    updateStatus(order.id, "CANCELLED") {
                                        currentStatus = it
                                        onStatusChange(order.id, it)
                                    }
                                }
                            }

                            "PREPARING" -> {
                                StatusActionButton(
                                    text = "Mark as Ready",
                                    onClick = {
                                        updateStatus(order.id, "READY") {
                                            currentStatus = it
                                            onStatusChange(order.id, it)
                                        }
                                    }
                                )
                                CancelOrderButton {
                                    updateStatus(order.id, "CANCELLED") {
                                        currentStatus = it
                                        onStatusChange(order.id, it)
                                    }
                                }
                            }

                            "READY" -> {
                                StatusActionButton(
                                    text = "Complete Order",
                                    onClick = {
                                        updateStatus(order.id, "COMPLETED") {
                                            currentStatus = it
                                            onStatusChange(order.id, it)
                                        }
                                    }
                                )
                            }

                            "COMPLETED" -> {
                                Text(
                                    text = "This order has been completed.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            "CANCELLED" -> {
                                Text(
                                    text = "This order has been cancelled.",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StatusActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryRed
        )
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Text(text)
    }
}

@Composable
private fun CancelOrderButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Text("Cancel Order")
    }
}

private fun updateStatus(
    orderId: String,
    newStatus: String,
    onUpdated: (String) -> Unit
) {
    onUpdated(newStatus)
}

private fun formatPrice(price: Double): String {
    return String.format(Locale.GERMANY, "%.2f €", price)
}