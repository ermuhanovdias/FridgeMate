package com.fridgemate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.fridgemate.app.data.FirebaseAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val authRepository = FirebaseAuthRepository()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(authRepository.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.signInWithEmail(email, password)
            result.fold(
                onSuccess = { user -> _currentUser.value = user },
                onFailure = { e ->
                    _error.value = e.message ?: com.fridgemate.app.i18n.AppStrings
                        .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
                        .signInError
                }
            )
            _isLoading.value = false
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.registerWithEmail(email, password)
            result.fold(
                onSuccess = { user -> _currentUser.value = user },
                onFailure = { e ->
                    _error.value = e.message ?: com.fridgemate.app.i18n.AppStrings
                        .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
                        .registerError
                }
            )
            _isLoading.value = false
        }
    }

    fun signOut() {
        authRepository.signOut()
        _currentUser.value = null
    }

    fun sendPasswordReset(email: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(authRepository.sendPasswordReset(email))
        }
    }

    fun clearError() {
        _error.value = null
    }
}
