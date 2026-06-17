package com.example.sleeptight.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptight.data.repository.SleepRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: SleepRepository) : ViewModel() {

    val username: StateFlow<String> = repository.userEmail
        .map { it?.substringBefore("@") ?: "User" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "User"
        )

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.signOut()
            repository.clearSession()
            onSuccess()
        }
    }
}
