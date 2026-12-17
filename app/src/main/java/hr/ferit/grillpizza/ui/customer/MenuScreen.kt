package hr.ferit.grillpizza.ui.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hr.ferit.grillpizza.ui.components.ProductCard

private data class MenuProduct(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val available: Boolean = true
)

private val sampleProducts = listOf(
    MenuProduct(
        "1", "Classic Burger",
        "Juicy beef patty, lettuce, tomato and house sauce.",
        6.50, "Burgers"
    ),
    MenuProduct(
        "2", "Cheeseburger",
        "Beef patty, cheddar cheese, lettuce and special sauce.",
        7.00, "Burgers"
    ),
    MenuProduct(
        "3", "Margherita Pizza",
        "Tomato sauce, mozzarella and fresh basil.",
        8.00, "Pizza"
    ),
    MenuProduct(
        "4", "Pepperoni Pizza",
        "Tomato sauce, mozzarella and pepperoni.",
        9.50, "Pizza"
    ),
    MenuProduct(
        "5", "Grilled Chicken",
        "Grilled chicken breast served with a side dish.",
        8.50, "Grill"
    ),
    MenuProduct(
        "6", "French Fries",
        "Crispy golden fries with a pinch of salt.",
        3.00, "Sides"
    ),
    MenuProduct(
        "7", "Coca-Cola",
        "Refreshing soft drink.",
        2.50, "Drinks"
    )
)

@Composable
fun MenuScreen(
    onProductClick: (String) -> Unit,
    onAddToCart: (String) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val categories = listOf(
        "All",
        "Burgers",
        "Pizza",
        "Grill",
        "Sides",
        "Drinks"
    )

    val filteredProducts = sampleProducts.filter { product ->
        val matchesCategory =
            selectedCategory == "All" ||
                    product.category == selectedCategory

        val matchesSearch =
            product.name.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true)

        matchesCategory && matchesSearch
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 20.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Header
            item {
                Column {
                    Text(
                        text = "GRILL & PIZZA",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "What are you craving?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Freshly prepared, just for you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Search field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search food...")
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large
                )
            }

            // Category filters
            item {
                Column {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = category
                                },
                                label = {
                                    Text(category)
                                }
                            )
                        }
                    }
                }
            }

            // Product section heading
            item {
                Text(
                    text = "Our Menu",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // Products
            if (filteredProducts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No products found",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Try another search or category.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = "All"
                            }
                        ) {
                            Text("Clear filters")
                        }
                    }
                }
            } else {
                items(
                    items = filteredProducts,
                    key = { it.id }
                ) { product ->

                    ProductCard(
                        name = product.name,
                        description = product.description,
                        priceText = String.format(
                            java.util.Locale.GERMANY,
                            "%.2f €",
                            product.price
                        ),
                        isAvailable = product.available,
                        onClick = {
                            onProductClick(product.id)
                        },
                        onAddClick = {
                            onAddToCart(product.id)
                        }
                    )
                }
            }
        }
    }
}