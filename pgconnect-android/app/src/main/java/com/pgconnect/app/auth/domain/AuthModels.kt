package com.pgconnect.app.auth.domain

import kotlinx.serialization.Serializable

@Serializable
data class UserMe(
    val id: String,
    val email: String,
    val role: String,
    val status: String,
    val pgId: String = "",
    val pgIds: List<String> = emptyList(),
    val phone: String = "",
)

@Serializable
data class RegisterRequest(
    val mode: String,
    val email: String,
    val pgJoinCode: String? = null,
    val inviteCode: String? = null,
)

@Serializable
data class LoginRequest(
    val email: String,
)

@Serializable
data class LoginWithCodeRequest(
    val code: String,
    val role: String,
)

@Serializable
data class VerifyOtpRequest(
    val email: String,
    val otp: String,
)

@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

@Serializable
data class CreatePgRequest(
    val name: String,
)

@Serializable
data class AuthResponse(
    val accessToken: String = "",
    val refreshToken: String = "",
    val message: String = "",
    val userId: String = "",
)

@Serializable
data class PgResponse(
    val id: String,
    val name: String,
    val joinCode: String,
)

enum class AuthRole(
    val displayName: String,
) {
    RESIDENT("Resident"),
    CARETAKER("Caretaker"),
    OWNER("Owner"),
}

enum class UserStatus {
    ACTIVE,
    PENDING_ALLOCATION,
    PENDING_ONBOARDING,
}
