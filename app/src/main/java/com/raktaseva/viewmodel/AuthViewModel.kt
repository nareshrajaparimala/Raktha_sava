package com.raktaseva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.User
import com.raktaseva.data.model.UserRole
import com.raktaseva.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val jsonFileManager = JsonFileManager(application)
    private val userRepository = UserRepository(jsonFileManager)

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState

    init {
        checkSession()
    }

    private fun checkSession() {
        val user = userRepository.getCurrentUser()
        if (user != null) {
            _authState.value = AuthState(isLoggedIn = true, currentUser = user)
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = userRepository.login(email, password)
            result.fold(
                onSuccess = { user ->
                    _authState.value = AuthState(isLoggedIn = true, currentUser = user)
                },
                onFailure = { e ->
                    _authState.value = _authState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun register(name: String, email: String, password: String, role: UserRole = UserRole.DONOR) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = userRepository.register(name, email, password, role)
            result.fold(
                onSuccess = { user ->
                    _authState.value = AuthState(isLoggedIn = true, currentUser = user)
                },
                onFailure = { e ->
                    _authState.value = _authState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun logout() {
        userRepository.logout()
        _authState.value = AuthState()
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}
