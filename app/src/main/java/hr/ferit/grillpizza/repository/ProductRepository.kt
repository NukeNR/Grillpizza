package hr.ferit.grillpizza.repository


import com.google.firebase.firestore.FirebaseFirestore
import hr.ferit.grillpizza.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val productsCollection =
        firestore.collection("products")

    /**
     * Observes all products in real time.
     */
    fun observeProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection.addSnapshotListener { snapshot, error ->

            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val products = snapshot.documents.mapNotNull { document ->
                    try {
                        document.toObject(Product::class.java)?.copy(id = document.id)
                    } catch (e: Exception) {
                        android.util.Log.e("ProductRepository", "Skipping bad product ${document.id}", e)
                        null
                    }
                }

                trySend(products)
            }
        }

        awaitClose {
            listener.remove()
        }
    }

    /**
     * Adds a new product and returns its Firestore document ID.
     */
    suspend fun addProduct(product: Product): String {
        val document = productsCollection.add(product).await()
        return document.id
    }

    /**
     * Updates an existing product.
     */
    suspend fun updateProduct(product: Product) {
        require(product.id.isNotBlank()) {
            "Product ID cannot be empty."
        }

        productsCollection
            .document(product.id)
            .set(product.copy(id = ""))
            .await()
    }

    /**
     * Deletes a product.
     */
    suspend fun deleteProduct(productId: String) {
        require(productId.isNotBlank()) {
            "Product ID cannot be empty."
        }

        productsCollection
            .document(productId)
            .delete()
            .await()
    }

    /**
     * Retrieves one product by its ID.
     */
    suspend fun getProduct(productId: String): Product? {
        val document = productsCollection
            .document(productId)
            .get()
            .await()

        return document.toObject(Product::class.java)
            ?.copy(id = document.id)
    }
}