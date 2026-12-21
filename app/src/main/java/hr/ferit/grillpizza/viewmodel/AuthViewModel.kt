package hr.ferit.grillpizza.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.grillpizza.model.User
import hr.ferit.grillpizza.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            repository.observeAuthState().collect { user ->
                _currentUser.value = user
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _currentUser.value = repository.login(email, password)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Login failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        address: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _currentUser.value = repository.register(
                    name = name,
                    email = email,
                    password = password,
                    phone = phone,
                    address = address
                )
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Registration failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _successMessage.value = null

            try {
                repository.resetPassword(email)
                _successMessage.value = "Password reset email sent."
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Password reset failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _error.value = null
        _successMessage.value = null
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    fun updateProfile(
        name: String,
        phone: String,
        address: String,
        onDone: () -> Unit = {}
    ) {
        val user = _currentUser.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _currentUser.value = repository.updateProfile(user.id, name, phone, address)
                onDone()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Could not update profile."
            } finally {
                _isLoading.value = false
            }
        }
    }
}