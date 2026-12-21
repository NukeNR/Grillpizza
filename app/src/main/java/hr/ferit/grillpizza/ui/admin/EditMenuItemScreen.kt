package hr.ferit.grillpizza.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hr.ferit.grillpizza.model.Product
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private val editableCategories = listOf("Burgers", "Pizza", "Grill", "Sides", "Drinks")

/**
 * product == null means "create a new product".
 * onSave receives the finished Product (id is blank for new products).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditMenuItemScreen(
    product: Product?,
    saving: Boolean,
    error: String?,
    onBack: () -> Unit,
    onSave: (Product) -> Unit
) {
    val isNewProduct = product == null
    val key = product?.id ?: "new"

    var name by rememberSaveable(key) { mutableStateOf(product?.name ?: "") }
    var description by rememberSaveable(key) { mutableStateOf(product?.description ?: "") }
    var price by rememberSaveable(key) {
        mutableStateOf(product?.let { String.format(java.util.Locale.US, "%.2f", it.price) } ?: "")
    }
    var category by rememberSaveable(key) { mutableStateOf(product?.category ?: "Burgers") }
    var available by rememberSaveable(key) { mutableStateOf(product?.available ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                }

                Column {
                    Text(
                        text = if (isNewProduct) "Add Product" else "Edit Product",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isNewProduct) "Create a new menu item"
                        else "Update product information",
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
                        val parsedPrice = price.trim().replace(',', '.').toDoubleOrNull()

                        when {
                            name.isBlank() -> formError = "Please enter a product name."
                            description.isBlank() -> formError = "Please enter a description."
                            parsedPrice == null || parsedPrice <= 0.0 ->
                                formError = "Please enter a valid price."

                            else -> {
                                formError = null
                                onSave(
                                    Product(
                                        id = product?.id ?: "",
                                        name = name.trim(),
                                        description = description.trim(),
                                        price = parsedPrice,
                                        category = category,
                                        imageUrl = product?.imageUrl ?: "",
                                        available = available
                                    )
                                )
                            }
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (isNewProduct) "Add Product" else "Save Changes")
                    }
                }

                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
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
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; formError = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Product name") },
                placeholder = { Text("e.g. Classic Burger") },
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; formError = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                placeholder = { Text("Describe the product...") },
                minLines = 3,
                maxLines = 4
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it; formError = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Price (€)") },
                placeholder = { Text("e.g. 8.50") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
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
                        text = if (available) "Customers can order this product."
                        else "This product is hidden from ordering.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(checked = available, onCheckedChange = { available = it })
            }

            (formError ?: error)?.let { message ->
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
