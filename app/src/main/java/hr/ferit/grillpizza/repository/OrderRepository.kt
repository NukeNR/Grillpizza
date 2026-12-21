package hr.ferit.grillpizza.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import hr.ferit.grillpizza.model.Order
import hr.ferit.grillpizza.model.OrderStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class OrderRepository(
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val orders = firestore.collection("orders")

    /** Saves the order and returns its Firestore document ID. */
    suspend fun placeOrder(order: Order): String =
        orders.add(order).await().id

    fun observeUserOrders(userId: String): Flow<List<Order>> = callbackFlow {
        val registration = orders
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(
                        snapshot.documents.mapNotNull {
                            try { it.toObject(Order::class.java) } catch (e: Exception) { null }
                        }.sortedByDescending { it.createdAt }
                    )
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeAllOrders(): Flow<List<Order>> = callbackFlow {
        val registration = orders
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull {
                        try { it.toObject(Order::class.java) } catch (e: Exception) { null }
                    })
                }
            }
        awaitClose { registration.remove() }
    }

    suspend fun updateStatus(orderId: String, status: OrderStatus) {
        orders.document(orderId).update(
            mapOf(
                "status" to status.name,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }
}
