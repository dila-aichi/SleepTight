package com.example.sleeptight.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptight.data.local.User
import com.example.sleeptight.data.repository.SleepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: SleepRepository) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun onEmailChange(value: String) {
        _email.value = value
        _error.value = null
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        _error.value = null
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.loginWithFirebase(_email.value, _password.value)
                repository.setLoggedIn(true, _email.value)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Invalid email or password"
            }
        }
    }

    fun signup(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.registerUser(User(_email.value, _password.value))
                repository.setLoggedIn(true, _email.value)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Signup failed"
            }
        }
    }

    fun resetFields() {
        _email.value = ""
        _password.value = ""
        _error.value = null
    }
}
