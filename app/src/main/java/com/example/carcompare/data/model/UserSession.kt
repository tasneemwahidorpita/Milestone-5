package com.example.carcompare.data.model

data class UserSession(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val authType: AuthType,
    val quickInterests: List<String> = emptyList(),
    val isAuthenticated: Boolean = false,
    val isAdmin: Boolean = false
)

enum class AuthType {
    EMAIL_PASSWORD,
    GOOGLE,
    GUEST
}
