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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private data class ProductDetailsUi(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val emoji: String,
    val available: Boolean = true
)

private val detailProducts = listOf(
    ProductDetailsUi(
        "1", "Classic Burger",
        "Juicy grilled beef patty served in a soft bun with fresh lettuce, tomato and our house sauce.",
        6.50, "Burgers", "🍔"
    ),
    ProductDetailsUi(
        "2", "Cheeseburger",
        "Grilled beef patty topped with melted cheese, fresh lettuce, tomato and our special sauce.",
        7.00, "Burgers", "🍔"
    ),
    ProductDetailsUi(
        "3", "Margherita Pizza",
        "Traditional pizza with tomato sauce, mozzarella cheese and fresh basil.",
        8.00, "Pizza", "🍕"
    ),
    ProductDetailsUi(
        "4", "Pepperoni Pizza",
        "Classic pizza topped with tomato sauce, mozzarella and spicy pepperoni.",
        9.50, "Pizza", "🍕"
    ),
    ProductDetailsUi(
        "5", "Grilled Chicken",
        "Tender grilled chicken served with a selection of fresh ingredients.",
        8.50, "Grill", "🍗"
    ),
    ProductDetailsUi(
        "6", "French Fries",
        "Golden and crispy fries, lightly salted and served hot.",
        3.00, "Sides", "🍟"
    ),
    ProductDetailsUi(
        "7", "Coca-Cola",
        "Refreshing chilled Coca-Cola.",
        2.50, "Drinks", "🥤"
    )
)

@Composable
fun ProductDetailsScreen(
    productId: String,
    onBack: () -> Unit,
    onAddToCart: (String, Int) -> Unit
) {
    val product = detailProducts.find { it.id == productId }
    var quantity by rememberSaveable(productId) {
        mutableIntStateOf(1)
    }

    if (product == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Product not found",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack) {
                Text("Go Back")
            }
        }
        return
    }

    val totalPrice = product.price * quantity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                text = "Product Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.emoji,
                    style = MaterialTheme.typography.displayLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = product.category.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelLarge,
                color = PrimaryRed,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = String.format(Locale.GERMANY, "%.2f €", product.price),
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryRed,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (product.available) "Available" else "Currently unavailable",
                color = if (product.available) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Quantity",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = {
                            if (quantity > 1) quantity--
                        },
                        enabled = quantity > 1
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease quantity"
                        )
                    }
                }

                Text(
                    text = quantity.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = { quantity++ }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase quantity"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = String.format(Locale.GERMANY, "%.2f €", totalPrice),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onAddToCart(product.id, quantity)
                    },
                    enabled = product.available,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (product.available) {
                            "Add to Cart"
                        } else {
                            "Unavailable"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}