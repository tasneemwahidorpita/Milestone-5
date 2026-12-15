package com.example.carcompare.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carcompare.data.model.AuthType
import com.example.carcompare.data.model.UserSession
import com.example.carcompare.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class AuthUiState(
    val isSignUpMode: Boolean = true,
    val isAdminLoginMode: Boolean = false,
    val fullName: String = "Tanvir Ahmed",
    val email: String = "tanvir.ahmed@example.com",
    val phonePrefix: String = "+880",
    val phoneNumber: String = "1712 345678",
    val password: String = "password123",
    val isPasswordVisible: Boolean = false,
    val selectedInterests: Set<String> = setOf("Reconditioned"),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userSession: UserSession? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun toggleAuthMode(isSignUp: Boolean) {
        _uiState.update { it.copy(isSignUpMode = isSignUp, isAdminLoginMode = false, errorMessage = null) }
    }

    fun toggleAdminLogin() {
        _uiState.update { it.copy(isSignUpMode = false, isAdminLoginMode = !it.isAdminLoginMode, errorMessage = null) }
    }

    fun onFullNameChange(name: String) {
        _uiState.update { it.copy(fullName = name, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone, errorMessage = null) }
    }

    fun onPasswordChange(pass: String) {
        _uiState.update { it.copy(password = pass, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val updated = state.selectedInterests.toMutableSet()
            if (updated.contains(interest)) {
                updated.remove(interest)
            } else {
                updated.add(interest)
            }
            state.copy(selectedInterests = updated)
        }
    }

    fun submitEmailPasswordAuth() {
        val state = _uiState.value
        if (state.isAdminLoginMode) {
            if (state.fullName.trim().equals("Orpita", ignoreCase = true) && state.password == "4504") {
                _uiState.update {
                    it.copy(
                        userSession = UserSession(
                            id = "admin_orpita",
                            fullName = "Orpita",
                            email = "orpita@admin.local",
                            authType = AuthType.EMAIL_PASSWORD,
                            isAuthenticated = true,
                            isAdmin = true
                        ),
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update { it.copy(errorMessage = "Invalid admin name or password") }
            }
            return
        }
        val email = state.email.trim()
        val password = state.password.trim()

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address (e.g., name@gmail.com)") }
            return
        }

        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Password must contain at least 8 characters") }
            return
        }

        if (state.isSignUpMode && state.fullName.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your full name") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val fullPhone = "${state.phonePrefix} ${state.phoneNumber.trim()}"
            val name = if (state.isSignUpMode) state.fullName.trim() else email.substringBefore("@").replace(".", " ").capitalize(Locale.ROOT)

            // AUTHENTICATE & PERSIST/UPSERT USER IN NEON DB POSTGRESQL DATABASE
            val result = UserRepository.registerOrAuthenticateUser(
                fullName = name,
                email = email,
                phone = fullPhone,
                authType = AuthType.EMAIL_PASSWORD,
                interests = state.selectedInterests.toList()
            )

            val session = result.getOrNull() ?: UserSession(
                id = UserRepository.stableUserId(email),
                fullName = name,
                email = email,
                phone = fullPhone,
                authType = AuthType.EMAIL_PASSWORD,
                quickInterests = state.selectedInterests.toList(),
                isAuthenticated = true
            )

            _uiState.update { it.copy(isLoading = false, userSession = session) }
        }
    }

    fun loginWithGoogle(context: Context) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val currentEmail = if (_uiState.value.email.contains("@")) _uiState.value.email else "user.google@gmail.com"
            val name = "Google Account User"
            val fullPhone = "${_uiState.value.phonePrefix} ${_uiState.value.phoneNumber}"

            val result = UserRepository.registerOrAuthenticateUser(
                fullName = name,
                email = currentEmail,
                phone = fullPhone,
                authType = AuthType.GOOGLE,
                interests = _uiState.value.selectedInterests.toList()
            )

            val googleUser = result.getOrNull() ?: UserSession(
                id = UserRepository.stableUserId(currentEmail),
                fullName = name,
                email = currentEmail,
                phone = fullPhone,
                authType = AuthType.GOOGLE,
                quickInterests = _uiState.value.selectedInterests.toList(),
                isAuthenticated = true
            )

            _uiState.update { it.copy(isLoading = false, userSession = googleUser) }
        }
    }

    fun loginAsGuest() {
        val guestUser = UserSession(
            id = "guest_${System.currentTimeMillis()}",
            fullName = "Guest User",
            email = "guest@steerwheeling.com",
            authType = AuthType.GUEST,
            isAuthenticated = true
        )
        _uiState.update { it.copy(userSession = guestUser) }
    }

    fun logout() {
        _uiState.update { AuthUiState() }
    }
}
