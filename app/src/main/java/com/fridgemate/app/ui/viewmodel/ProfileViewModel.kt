package com.fridgemate.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgemate.app.data.FirebaseAuthRepository
import com.fridgemate.app.data.FirebaseUserProfileRepository
import com.fridgemate.app.data.UserProfile
import com.fridgemate.app.i18n.AppStrings
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val profileRepo = FirebaseUserProfileRepository()
    private val authRepo = FirebaseAuthRepository()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var observeJob: Job? = null

    fun loadProfile(userId: String, email: String, authDisplayName: String) {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            profileRepo.ensureProfile(
                userId = userId,
                email = email,
                displayName = authDisplayName.ifBlank {
                    com.fridgemate.app.i18n.AppStrings
                        .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
                        .defaultUser
                }
            )
            profileRepo.observeProfile(userId, email)
                .catch { _profile.value = UserProfile(userId = userId, email = email) }
                .collect { loaded ->
                    _profile.value = loaded.copy(
                        email = loaded.email.ifBlank { email },
                        displayName = loaded.displayName.ifBlank {
                            authDisplayName.ifBlank {
                                com.fridgemate.app.i18n.AppStrings
                                    .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
                                    .defaultUser
                            }
                        }
                    )
                }
        }
    }

    fun saveProfile(userId: String, displayName: String, status: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            _isSaving.value = true
            val strings = com.fridgemate.app.i18n.AppStrings
                .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
            val trimmedName = displayName.trim().ifBlank { strings.defaultUser }
            val trimmedStatus = status.trim().ifBlank { strings.defaultStatus }

            val authResult = authRepo.updateDisplayName(trimmedName)
            profileRepo.updateProfileFields(
                userId,
                mapOf(
                    "displayName" to trimmedName,
                    "status" to trimmedStatus
                )
            )

            _message.value = strings.profileSaved
            _isSaving.value = false
        }
    }

    fun setNotificationsEnabled(userId: String, enabled: Boolean) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            profileRepo.updateProfileFields(userId, mapOf("notificationsEnabled" to enabled))
            _profile.value = _profile.value?.copy(notificationsEnabled = enabled)
            val strings = AppStrings.forCode(_profile.value?.languageCode ?: "ru")
            _message.value = if (enabled) strings.notificationsOn else strings.notificationsOff
        }
    }

    fun setLanguage(userId: String, languageCode: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            profileRepo.updateProfileFields(userId, mapOf("languageCode" to languageCode))
            _profile.value = _profile.value?.copy(languageCode = languageCode)
            _message.value = AppStrings.forCode(languageCode).languageSaved
        }
    }

    fun setPrivacyLevel(userId: String, level: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            profileRepo.updateProfileFields(userId, mapOf("privacyLevel" to level))
            _profile.value = _profile.value?.copy(privacyLevel = level)
            _message.value = com.fridgemate.app.i18n.AppStrings
                .forCode(com.fridgemate.app.i18n.AppLocaleHelper.languageCodeState.value)
                .privacyUpdated
        }
    }

    fun sendPasswordReset(email: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(authRepo.sendPasswordReset(email))
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
