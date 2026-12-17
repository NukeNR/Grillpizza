package hr.ferit.grillpizza.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private data class EditableProduct(
    val name: String,
    val description: String,
    val price: String,
    val category: String,
    val available: Boolean
)

private val editableSampleProducts = mapOf(
    "1" to EditableProduct(
        "Classic Burger",
        "Beef patty, lettuce, tomato and sauce",
        "6.50",
        "Burgers",
        true
    ),
    "2" to EditableProduct(
        "Cheeseburger",
        "Beef patty with melted cheddar cheese",
        "7.00",
        "Burgers",
        true
    ),
    "3" to EditableProduct(
        "Margherita Pizza",
        "Tomato sauce, mozzarella and basil",
        "8.00",
        "Pizza",
        true
    ),
    "4" to EditableProduct(
        "Pepperoni Pizza",
        "Tomato sauce, mozzarella and pepperoni",
        "9.50",
        "Pizza",
        true
    ),
    "5" to EditableProduct(
        "Grilled Chicken",
        "Grilled chicken with fresh vegetables",
        "8.50",
        "Grill",
        true
    ),
    "6" to EditableProduct(
        "French Fries",
        "Crispy golden potato fries",
        "3.00",
        "Sides",
        true
    ),
    "7" to EditableProduct(
        "Coca-Cola",
        "Cold refreshing soft drink",
        "2.50",
        "Drinks",
        false
    )
)

private val editableCategories = listOf(
    "Burgers",
    "Pizza",
    "Grill",
    "Sides",
    "Drinks"
)

@Composable
fun EditMenuItemScreen(
    productId: String,
    onBack: () -> Unit,
    onSave: (
        String,
        String,
        String,
        Double,
        String,
        Boolean
    ) -> Unit
) {
    val isNewProduct = productId == "new"
    val existingProduct = editableSampleProducts[productId]

    var name by rememberSaveable(productId) {
        mutableStateOf(existingProduct?.name ?: "")
    }
    var description by rememberSaveable(productId) {
        mutableStateOf(existingProduct?.description ?: "")
    }
    var price by rememberSaveable(productId) {
        mutableStateOf(existingProduct?.price ?: "")
    }
    var category by rememberSaveable(productId) {
        mutableStateOf(existingProduct?.category ?: "Burgers")
    }
    var available by rememberSaveable(productId) {
        mutableStateOf(existingProduct?.available ?: true)
    }
    var errorMessage by rememberSaveable(productId) {
        mutableStateOf<String?>(null)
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

                Column {
                    Text(
                        text = if (isNewProduct) "Add Product" else "Edit Product",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isNewProduct) {
                            "Create a new menu item"
                        } else {
                            "Update product information"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        val parsedPrice = price.trim()
                            .replace(',', '.')
                            .toDoubleOrNull()

                        when {
                            name.isBlank() -> {
                                errorMessage = "Please enter a product name."
                            }

                            description.isBlank() -> {
                                errorMessage = "Please enter a description."
                            }

                            parsedPrice == null || parsedPrice <= 0.0 -> {
                                errorMessage = "Please enter a valid price."
                            }

                            else -> {
                                errorMessage = null
                                onSave(
                                    productId,
                                    name.trim(),
                                    description.trim(),
                                    parsedPrice,
                                    category,
                                    available
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryRed
                    )
                ) {
                    Text(
                        text = if (isNewProduct) "Add Product" else "Save Changes"
                    )
                }

                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Product name") },
                placeholder = { Text("e.g. Classic Burger") },
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                placeholder = { Text("Describe the product...") },
                minLines = 3,
                maxLines = 4
            )

            OutlinedTextField(
                value = price,
                onValueChange = {
                    price = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Price (€)") },
                placeholder = { Text("e.g. 8.50") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    editableCategories.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Product availability",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (available) {
                            "Customers can order this product."
                        } else {
                            "This product is hidden from ordering."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = available,
                    onCheckedChange = { available = it }
                )
            }

            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}