package hr.ferit.grillpizza.ui.admin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import hr.ferit.grillpizza.ui.components.StatusBadge
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private data class AdminOrderUi(
    val id: String,
    val customerName: String,
    val date: String,
    val itemCount: Int,
    val totalPrice: Double,
    val status: String
)

private val sampleAdminOrders = listOf(
    AdminOrderUi(
        "ORD-1001",
        "John Smith",
        "17 Dec 2026, 12:30",
        4,
        25.50,
        "PENDING"
    ),
    AdminOrderUi(
        "ORD-1002",
        "Emma Johnson",
        "17 Dec 2026, 12:15",
        3,
        18.00,
        "PREPARING"
    ),
    AdminOrderUi(
        "ORD-1003",
        "Michael Brown",
        "17 Dec 2026, 11:50",
        5,
        32.50,
        "READY"
    ),
    AdminOrderUi(
        "ORD-1004",
        "Olivia Wilson",
        "17 Dec 2026, 11:20",
        2,
        14.00,
        "COMPLETED"
    ),
    AdminOrderUi(
        "ORD-1005",
        "James Taylor",
        "17 Dec 2026, 10:45",
        2,
        16.50,
        "CANCELLED"
    )
)

@Composable
fun AdminOrdersScreen(
    onOrderClick: (String) -> Unit
) {
    var selectedFilter by remember {
        mutableStateOf("All")
    }

    val filters = listOf(
        "All",
        "Pending",
        "Preparing",
        "Ready",
        "Completed",
        "Cancelled"
    )

    val filteredOrders = remember(selectedFilter) {
        if (selectedFilter == "All") {
            sampleAdminOrders
        } else {
            sampleAdminOrders.filter {
                it.status.equals(selectedFilter, ignoreCase = true)
            }
        }
    }

    val pendingCount = sampleAdminOrders.count {
        it.status == "PENDING"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 20.dp
            )
        ) {
            Text(
                text = "Order Management",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Manage incoming customer orders.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Pending orders summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pending Orders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Orders waiting for preparation",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = pendingCount.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Filter Orders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                        },
                        label = {
                            Text(filter)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${filteredOrders.size} orders",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (filteredOrders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No orders found",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "There are no orders in this category.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredOrders,
                    key = { it.id }
                ) { order ->
                    AdminOrderCard(
                        order = order,
                        onClick = {
                            onOrderClick(order.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: AdminOrderUi,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.id,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = order.customerName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = order.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.itemCount} items",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = String.format(
                            Locale.GERMANY,
                            "%.2f €",
                            order.totalPrice
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed
                    )
                }

                TextButton(onClick = onClick) {
                    Text("View Order")
                }
            }
        }
    }
}