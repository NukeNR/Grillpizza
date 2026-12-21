package hr.ferit.grillpizza.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import hr.ferit.grillpizza.model.Role
import hr.ferit.grillpizza.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val usersCollection = firestore.collection("users")

    suspend fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        address: String
    ): User {
        val authResult = auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val firebaseUser = authResult.user
            ?: throw Exception("User registration failed.")

        val user = User(
            id = firebaseUser.uid,
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            address = address.trim(),
            role = Role.CUSTOMER.value
        )

        usersCollection.document(firebaseUser.uid).set(user).await()
        return user
    }

    suspend fun login(email: String, password: String): User {
        val authResult = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val firebaseUser = authResult.user
            ?: throw Exception("Login failed.")

        return getUserProfile(firebaseUser.uid)
            ?: throw Exception("User profile not found.")
    }

    suspend fun getCurrentUser(): User? {
        val firebaseUser = auth.currentUser ?: return null
        return getUserProfile(firebaseUser.uid)
    }

    suspend fun getUserProfile(userId: String): User? {
        val document = usersCollection.document(userId).get().await()
        return document.toObject(User::class.java)
    }

    /**
     * Emits the signed-in user's profile, or null when signed out.
     * If the profile can't be read yet (e.g. during registration, before the
     * document exists), nothing is emitted and the stream stays alive.
     */
    fun observeAuthState(): Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser

            if (firebaseUser == null) {
                trySend(null)
            } else {
                launch {
                    val user = try {
                        getUserProfile(firebaseUser.uid)
                    } catch (e: Exception) {
                        null
                    }
                    if (user != null) trySend(user)
                }
            }
        }

        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    fun logout() {
        auth.signOut()
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun updateProfile(
        userId: String,
        name: String,
        phone: String,
        address: String
    ): User {
        usersCollection.document(userId).update(
            mapOf(
                "name" to name.trim(),
                "phone" to phone.trim(),
                "address" to address.trim()
            )
        ).await()

        return getUserProfile(userId) ?: throw Exception("User profile not found.")
    }
}
