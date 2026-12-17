package hr.ferit.grillpizza.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import hr.ferit.grillpizza.model.Role
import hr.ferit.grillpizza.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val usersCollection = firestore.collection("users")

    // Register a new user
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

        usersCollection
            .document(firebaseUser.uid)
            .set(user)
            .await()

        return user
    }

    // Log in an existing user
    suspend fun login(
        email: String,
        password: String
    ): User {

        val authResult = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val firebaseUser = authResult.user
            ?: throw Exception("Login failed.")

        return getUserProfile(firebaseUser.uid)
            ?: throw Exception("User profile not found.")
    }

    // Get the currently logged-in user's profile
    suspend fun getCurrentUser(): User? {
        val firebaseUser = auth.currentUser ?: return null

        return getUserProfile(firebaseUser.uid)
    }

    // Get a user profile from Firestore
    suspend fun getUserProfile(userId: String): User? {
        val document = usersCollection
            .document(userId)
            .get()
            .await()

        return document.toObject(User::class.java)
    }

    // Observe authentication changes
    fun observeAuthState(): Flow<User?> = callbackFlow {

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->

            val firebaseUser = firebaseAuth.currentUser

            if (firebaseUser == null) {
                trySend(null)
            } else {
                launch {
                    try {
                        val user = getUserProfile(firebaseUser.uid)
                        trySend(user)
                    } catch (e: Exception) {
                        close(e)
                    }
                }
            }
        }

        auth.addAuthStateListener(listener)

        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    // Send a password reset email
    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    // Log out
    fun logout() {
        auth.signOut()
    }

    // Check whether a user is logged in
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}